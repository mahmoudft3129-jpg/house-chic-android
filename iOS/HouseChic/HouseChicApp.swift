import SwiftUI
import WebKit
import UIKit

@main struct HouseChicApp: App {
    var body: some Scene { WindowGroup { StoreScreen() } }
}
final class StoreModel: NSObject, ObservableObject, WKNavigationDelegate, WKUIDelegate {
    static let home = URL(string: "https://www.housechic.ir/")!
    @Published var current = home
    @Published var loading = false
    @Published var canBack = false
    @Published var failed = false
    @Published var saved: [URL] = []
    @Published var progress = 0.0
    private var observation: NSKeyValueObservation?
    let web: WKWebView
    override init() {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .default()
        web = WKWebView(frame: .zero, configuration: config)
        super.init()
        saved = (UserDefaults.standard.stringArray(forKey: "savedStorePages") ?? []).compactMap { URL(string: $0) }.filter(isStore)
        web.navigationDelegate = self
        web.uiDelegate = self
        web.allowsBackForwardNavigationGestures = true
        observation = web.observe(\.estimatedProgress, options: [.new]) { [weak self] view, _ in
            DispatchQueue.main.async { self?.progress = view.estimatedProgress }
        }
        open(Self.home)
    }
    func isStore(_ url: URL) -> Bool { url.scheme == "https" && ["housechic.ir","www.housechic.ir"].contains(url.host?.lowercased() ?? "") }
    func open(_ url: URL) { guard isStore(url) else { return }; failed = false; web.load(URLRequest(url: url)) }
    func refresh() { if failed { open(Self.home) } else { web.reload() } }
    var bookmark: URL? {
        guard isStore(current), var parts = URLComponents(url: current, resolvingAgainstBaseURL: false) else { return nil }
        let path = parts.path.lowercased()
        guard !["cart","checkout","account","login","order","payment","profile","register","user","basket","wallet","token","callback","password","سبد","پرداخت","سفارش","حساب"].contains(where: { path.contains($0) }) else { return nil }
        parts.query = nil; parts.fragment = nil
        return parts.url
    }
    func toggleSaved() { guard let url = bookmark else { return }; if saved.contains(url) { saved.removeAll { $0 == url } } else if saved.count < 100 { saved.insert(url, at: 0) }; persist() }
    func deleteSaved(_ offsets: IndexSet) { saved.remove(atOffsets: offsets); persist() }
    private func persist() { UserDefaults.standard.set(saved.map(\.absoluteString), forKey: "savedStorePages") }
    private func update(_ view: WKWebView) { current = view.url ?? Self.home; canBack = view.canGoBack }
    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) { loading = true; failed = false; update(webView) }
    func webView(_ webView: WKWebView, didCommit navigation: WKNavigation!) { update(webView) }
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) { loading = false; update(webView) }
    private func fail(_ error: Error) { if (error as NSError).code == NSURLErrorCancelled { return }; loading = false; failed = true }
    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) { fail(error) }
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) { fail(error) }
    func webViewWebContentProcessDidTerminate(_ webView: WKWebView) { loading = false; failed = true }
    func webView(_ webView: WKWebView, decidePolicyFor action: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let url = action.request.url else { decisionHandler(.cancel); return }
        let scheme = url.scheme?.lowercased() ?? ""
        let social = ["wa.me","api.whatsapp.com","t.me","www.instagram.com","instagram.com"].contains(url.host?.lowercased() ?? "")
        if ["tel","mailto","whatsapp","tg"].contains(scheme) || (scheme == "https" && social) { UIApplication.shared.open(url); decisionHandler(.cancel); return }
        decisionHandler(scheme == "https" || url.absoluteString == "about:blank" ? .allow : .cancel)
    }
    func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration, for action: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
        if action.targetFrame == nil, action.request.url?.scheme == "https" { webView.load(action.request) }; return nil
    }
}
struct StoreWeb: UIViewRepresentable {
    let model: StoreModel
    func makeUIView(context: Context) -> WKWebView { model.web }
    func updateUIView(_ uiView: WKWebView, context: Context) {}
}
struct StoreScreen: View {
    @StateObject private var model = StoreModel()
    @State private var showSaved = false
    @State private var showPrivacy = false
    @State private var confirmRefresh = false
    private let gold = Color(red: 0.85, green: 0.74, blue: 0.57)
    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button { model.open(StoreModel.home) } label: { Image(systemName: "house") }.accessibilityLabel("خانه")
                Spacer()
                VStack(spacing: 2) { Text("HOUSE CHIC").font(.headline).tracking(2); Text(model.current.host ?? "housechic.ir").font(.caption2).lineLimit(1) }
                Spacer()
                Menu { Button("علاقه‌مندی‌ها") { showSaved = true }; Button("حریم خصوصی") { showPrivacy = true }; Link("باز کردن در Safari", destination: StoreModel.home) } label: { Image(systemName: "ellipsis.circle") }.accessibilityLabel("منو")
            }.padding().foregroundStyle(gold).background(Color.black)
            if model.loading { ProgressView(value: model.progress).tint(gold) }
            ZStack {
                StoreWeb(model: model)
                if model.failed {
                    VStack(spacing: 16) { Image(systemName: "wifi.slash").font(.largeTitle); Text("ارتباط با فروشگاه برقرار نشد"); Button("بازگشت به فروشگاه") { model.open(StoreModel.home) }.buttonStyle(.borderedProminent) }.frame(maxWidth: .infinity, maxHeight: .infinity).background(Color(uiColor: .systemBackground))
                }
            }
            HStack {
                Button { model.web.goBack() } label: { Image(systemName: "chevron.backward") }.disabled(!model.canBack).accessibilityLabel("بازگشت")
                Spacer(); Button { confirmRefresh = true } label: { Image(systemName: "arrow.clockwise") }.accessibilityLabel("بارگذاری مجدد")
                Spacer(); Button { model.toggleSaved() } label: { Image(systemName: model.saved.contains(model.bookmark ?? StoreModel.home) ? "heart.fill" : "heart") }.disabled(model.bookmark == nil).accessibilityLabel("ذخیره صفحه")
                Spacer(); ShareLink(item: model.bookmark ?? StoreModel.home).accessibilityLabel("اشتراک‌گذاری")
            }.font(.title3).padding(.horizontal, 26).padding(.vertical, 13).background(.regularMaterial)
        }.sheet(isPresented: $showSaved) {
            NavigationStack {
                List { ForEach(model.saved, id: \.self) { url in Button { showSaved = false; model.open(url) } label: { Text(url.lastPathComponent.isEmpty ? "فروشگاه هاوس شیک" : url.lastPathComponent).lineLimit(2) } }.onDelete(perform: model.deleteSaved) }
                    .overlay { if model.saved.isEmpty { Text("هنوز صفحه‌ای ذخیره نشده است").foregroundStyle(.secondary) } }
                    .navigationTitle("علاقه‌مندی‌ها").toolbar { ToolbarItem(placement: .confirmationAction) { Button("بستن") { showSaved = false } } }
            }.environment(\.layoutDirection, .rightToLeft)
        }.alert("حریم خصوصی", isPresented: $showPrivacy) { Button("بستن", role: .cancel) {} } message: { Text("اطلاعات حساب، سفارش و پرداخت توسط سایت فروشگاه پردازش می‌شود. صفحات ذخیره‌شده روی گوشی نگهداری می‌شوند. برای سیاست کامل با صاحب فروشگاه تماس بگیرید.") }
        .confirmationDialog("بارگذاری مجدد ممکن است خرید جاری را قطع کند.", isPresented: $confirmRefresh, titleVisibility: .visible) { Button("بارگذاری مجدد") { model.refresh() }; Button("انصراف", role: .cancel) {} }
    }
}
