package app.anynear.ui

/**
 * Hands a place to the maps app of the phone, on an explicit button only: the place leaves anynear there.
 * `false` if no app takes it.
 */
internal expect fun openInMaps(latitude: Double, longitude: Double, label: String): Boolean
