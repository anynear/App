package app.anynear.ui

import platform.Foundation.NSCharacterSet
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.URLQueryAllowedCharacterSet
import platform.Foundation.stringByAddingPercentEncodingWithAllowedCharacters
import platform.UIKit.UIApplication

internal actual fun openInMaps(latitude: Double, longitude: Double, label: String): Boolean {
    @Suppress("CAST_NEVER_SUCCEEDS")
    val name = (label as NSString).stringByAddingPercentEncodingWithAllowedCharacters(NSCharacterSet.URLQueryAllowedCharacterSet).orEmpty()
        .replace("&", "%26")
    // Apple Maps takes this link on every iPhone; `q` names the pin at `ll`.
    val url = NSURL.URLWithString("https://maps.apple.com/?ll=$latitude,$longitude&q=$name") ?: return false
    UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    return true
}
