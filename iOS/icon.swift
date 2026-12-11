import AppKit
let image = NSImage(size: NSSize(width: 1024, height: 1024))
image.lockFocus()
NSColor(srgbRed: 0.09, green: 0.09, blue: 0.09, alpha: 1).setFill()
NSBezierPath(rect: NSRect(x:0,y:0,width:1024,height:1024)).fill()
let gold = NSColor(srgbRed:0.85,green:0.74,blue:0.57,alpha:1)
gold.setStroke()
let border = NSBezierPath(rect:NSRect(x:90,y:90,width:844,height:844)); border.lineWidth=8; border.stroke()
let attrs:[NSAttributedString.Key:Any] = [.font:NSFont.systemFont(ofSize:300,weight:.light),.foregroundColor:gold]
let text = "HC" as NSString
let size = text.size(withAttributes:attrs)
text.draw(at:NSPoint(x:(1024-size.width)/2,y:340),withAttributes:attrs)
let small:[NSAttributedString.Key:Any] = [.font:NSFont.systemFont(ofSize:53,weight:.medium),.foregroundColor:gold]
let name = "HOUSE CHIC" as NSString
name.draw(at:NSPoint(x:(1024-name.size(withAttributes:small).width)/2,y:260),withAttributes:small)
image.unlockFocus()
let bitmap = NSBitmapImageRep(data:image.tiffRepresentation!)!
try bitmap.representation(using:.png,properties:[:])!.write(to:URL(fileURLWithPath:CommandLine.arguments[1]))
