package ir.housechic.mobile;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.*;
import org.json.JSONArray;

public class MainActivity extends Activity {
 private static final String HOME="https://www.housechic.ir/";
 private WebView web; private ProgressBar progress; private TextView title; private LinearLayout error;
 private ValueCallback<Uri[]> fileCallback;
 private boolean clearing;
 private boolean isStore(Uri u) { return "https".equalsIgnoreCase(u.getScheme()) && ("www.housechic.ir".equalsIgnoreCase(u.getHost()) || "housechic.ir".equalsIgnoreCase(u.getHost())); }
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void external(Uri u){try { startActivity(new Intent(Intent.ACTION_VIEW,u).addCategory(Intent.CATEGORY_BROWSABLE)); } catch(Exception e){toast("برنامه مناسب پیدا نشد");}}
 private boolean route(Uri u){
 String scheme=u.getScheme(),host=u.getHost();
 if("https".equalsIgnoreCase(scheme)){
 if("wa.me".equalsIgnoreCase(host)||"api.whatsapp.com".equalsIgnoreCase(host)||"t.me".equalsIgnoreCase(host)||"www.instagram.com".equalsIgnoreCase(host)){external(u);return true;}
 return false;
 }
 if("tel".equalsIgnoreCase(scheme)||"mailto".equalsIgnoreCase(scheme)||"tg".equalsIgnoreCase(scheme)||"whatsapp".equalsIgnoreCase(scheme)) external(u);
 return true;
 }
 private JSONArray saved(){try{return new JSONArray(getPreferences(MODE_PRIVATE).getString("saved","[]"));}catch(Exception e){return new JSONArray();}}
 private void save(){
 String url=web.getUrl(); if(url==null||!isStore(Uri.parse(url))){toast("فقط صفحات فروشگاه قابل ذخیره هستند");return;}
 Uri u=Uri.parse(url); String path=u.getPath()==null?"":u.getPath();
 if(path.toLowerCase(java.util.Locale.ROOT).matches(".*(cart|checkout|payment|account|order|login|register|profile|basket|invoice|callback|token|verify|auth|password|reset|user|سبد|پرداخت|سفارش|حساب).*")){toast("صفحات خرید و حساب ذخیره نمی‌شوند");return;}
 String clean=u.buildUpon().clearQuery().fragment(null).build().toString();JSONArray a=saved();
 for(int i=0;i<a.length();i++)if(clean.equals(a.optString(i))){toast("قبلا ذخیره شده");return;}
 if(a.length()>=100){toast("فهرست پر است");return;}
 a.put(clean);getPreferences(MODE_PRIVATE).edit().putString("saved",a.toString()).apply();toast("صفحه ذخیره شد");
 }
 private void showSaved(){JSONArray a=saved();String[] list=new String[a.length()];for(int i=0;i<list.length;i++)list[i]=a.optString(i);
 new AlertDialog.Builder(this).setTitle("صفحات ذخیره‌شده").setItems(list,(d,i)->{if(isStore(Uri.parse(list[i])))web.loadUrl(list[i]);}).setNegativeButton("بستن",null).setNeutralButton("پاک کردن",(d,i)->getPreferences(MODE_PRIVATE).edit().remove("saved").apply()).show();}
 private void menu(){
 String[] items={"تازه‌سازی","ذخیره صفحه","صفحات ذخیره‌شده","اشتراک فروشگاه","باز کردن در مرورگر","حریم خصوصی","پاک کردن داده‌های محلی"};
 new AlertDialog.Builder(this).setTitle("هاوس شیک").setItems(items,(d,i)->{
 switch(i){
 case 0:new AlertDialog.Builder(this).setMessage("بارگذاری مجدد ممکن است خرید جاری را قطع کند.").setNegativeButton("انصراف",null).setPositiveButton("تازه‌سازی",(x,y)->{if(error.getVisibility()==View.VISIBLE)web.loadUrl(HOME);else web.reload();}).show();break;
 case 1:save();break;case 2:showSaved();break;
 case 3:Intent s=new Intent(Intent.ACTION_SEND);s.setType("text/plain");s.putExtra(Intent.EXTRA_TEXT,HOME);startActivity(Intent.createChooser(s,"اشتراک فروشگاه"));break;
 case 4:external(Uri.parse(HOME));break;
 case 5:new AlertDialog.Builder(this).setTitle("حریم خصوصی").setMessage("برنامه از اینترنت، کوکی و فضای ذخیره وب برای نمایش فروشگاه استفاده می‌کند. اطلاعات خرید و پرداخت توسط سایت و ارائه‌دهنده پرداخت پردازش می‌شود. صفحات ذخیره‌شده روی گوشی هستند. پاک کردن داده محلی حساب یا سفارش سایت را حذف نمی‌کند. برای سیاست کامل به صاحب فروشگاه مراجعه کنید.").setPositiveButton("بستن",null).show();break;
 case 6:if(!clearing)new AlertDialog.Builder(this).setMessage("کوکی‌ها، ورود، سبد محلی و صفحات ذخیره‌شده ممکن است پاک شوند.").setNegativeButton("انصراف",null).setPositiveButton("پاک کردن",(x,y)->{clearing=true;web.stopLoading();web.clearCache(true);web.clearHistory();WebStorage.getInstance().deleteAllData();getPreferences(MODE_PRIVATE).edit().clear().apply();CookieManager.getInstance().removeAllCookies(v->{CookieManager.getInstance().flush();clearing=false;if(!isFinishing()&&web!=null)web.loadUrl(HOME);});}).show();break;
 }
 }).show();}
 private Button button(String name,View.OnClickListener click){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundColor(Color.TRANSPARENT);b.setOnClickListener(click);return b;}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.WHITE);
 LinearLayout bar=new LinearLayout(this);bar.setGravity(android.view.Gravity.CENTER_VERTICAL);bar.setBackgroundColor(Color.rgb(25,25,25));
 title=new TextView(this);title.setText("HOUSE CHIC");title.setTextColor(Color.WHITE);title.setGravity(android.view.Gravity.CENTER);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);
 bar.addView(button("خانه",v->web.loadUrl(HOME)),new LinearLayout.LayoutParams(dp(68),dp(48)));
 bar.addView(title,new LinearLayout.LayoutParams(0,dp(48),1));bar.addView(button("منو",v->menu()),new LinearLayout.LayoutParams(dp(70),dp(48)));root.addView(bar);
 progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
 FrameLayout frame=new FrameLayout(this);root.addView(frame,new LinearLayout.LayoutParams(-1,0,1));
 web=new WebView(this);frame.addView(web,new FrameLayout.LayoutParams(-1,-1));
 error=new LinearLayout(this);error.setOrientation(LinearLayout.VERTICAL);error.setGravity(android.view.Gravity.CENTER);error.setBackgroundColor(Color.WHITE);error.setVisibility(View.GONE);
 TextView msg=new TextView(this);msg.setText("ارتباط با فروشگاه برقرار نشد.\nاینترنت را بررسی کنید.");msg.setGravity(android.view.Gravity.CENTER);error.addView(msg);
 Button retry=new Button(this);retry.setText("بازگشت به فروشگاه");retry.setOnClickListener(v->web.loadUrl(HOME));error.addView(retry);frame.addView(error,new FrameLayout.LayoutParams(-1,-1));setContentView(root);
 if(android.os.Build.VERSION.SDK_INT>=35){root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets sys=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(sys.left,sys.top,sys.right,sys.bottom);return WindowInsets.CONSUMED;});root.requestApplyInsets();}
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);
 if(android.os.Build.VERSION.SDK_INT>=26)s.setSafeBrowsingEnabled(true);
 CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return r.isForMainFrame()&&route(r.getUrl());}
 @Override public boolean shouldOverrideUrlLoading(WebView v,String url){return route(Uri.parse(url));}
 @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){error.setVisibility(View.GONE);Uri u=Uri.parse(url);title.setText(isStore(u)?"HOUSE CHIC":u.getHost());}
 @Override public void onPageFinished(WebView v,String url){CookieManager.getInstance().flush();}
 @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())error.setVisibility(View.VISIBLE);}
 @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse e){if(r.isForMainFrame()&&e.getStatusCode()>=400)error.setVisibility(View.VISIBLE);}
 @Override public void onReceivedSslError(WebView v,SslErrorHandler h,android.net.http.SslError e){h.cancel();error.setVisibility(View.VISIBLE);}
 @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){if(fileCallback!=null){fileCallback.onReceiveValue(null);fileCallback=null;}((android.view.ViewGroup)v.getParent()).removeView(v);v.destroy();web=null;toast("نمایشگر بسته شد؛ وضعیت سفارش را در حساب بررسی کنید.");recreate();return true;}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public void onProgressChanged(WebView v,int n){progress.setProgress(n);progress.setVisibility(n==100?View.GONE:View.VISIBLE);}
 @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){if(v.getUrl()==null||!isStore(Uri.parse(v.getUrl()))){cb.onReceiveValue(null);return true;}if(fileCallback!=null)fileCallback.onReceiveValue(null);fileCallback=cb;try{startActivityForResult(params.createIntent(),40);}catch(Exception e){fileCallback.onReceiveValue(null);fileCallback=null;}return true;}
 });
 web.setDownloadListener((url,a,b,c,d)->{Uri u=Uri.parse(url);if("https".equalsIgnoreCase(u.getScheme()))external(u);});
 if(state==null||web.restoreState(state)==null)web.loadUrl(HOME);
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==40&&fileCallback!=null){fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));fileCallback=null;}}
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onSaveInstanceState(Bundle out){if(web!=null)web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onPause(){super.onPause();CookieManager.getInstance().flush();}
 @Override protected void onDestroy(){if(fileCallback!=null){fileCallback.onReceiveValue(null);fileCallback=null;}if(web!=null){web.stopLoading();((android.view.ViewGroup)web.getParent()).removeView(web);web.destroy();}super.onDestroy();}
}
