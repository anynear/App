package app.anynear.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import app.anynear.AndroidPlatform

internal actual fun openInMaps(latitude: Double, longitude: Double, label: String): Boolean {
    val context = AndroidPlatform.requireContext()
    // `geo:0,0?q=lat,lon(label)` sets a pin with a name in every maps app that knows the scheme.
    val uri = Uri.parse("geo:0,0?q=" + Uri.encode("$latitude,$longitude($label)"))
    return try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
