package app.anynear

import app.anynear.alerts.GeoPoint
import app.anynear.location.Place
import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLAccuracyAuthorization
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLLocationAccuracyBest
import platform.CoreLocation.kCLLocationAccuracyReduced
import platform.Foundation.NSError
import platform.Foundation.timeIntervalSince1970
import platform.darwin.NSObject

/**
 * Approximate location for official warnings (district, only on the iPhone): „Beim Verwenden der App“, reduced
 * accuracy suffices. Asks only when official warnings are switched on. With [place] also the place that goes along when
 * nobody confirms a check-in (ADR 0121 §10), as exact as iOS allows. Lives on the main thread.
 */
internal class IosApproximateLocation(private val openSettings: () -> Unit) : NSObject(), CLLocationManagerDelegateProtocol {
    private val manager = CLLocationManager()
    private var waiting: CancellableContinuation<CLLocation?>? = null

    val allowed = MutableStateFlow(false)

    /** Allowed with „Genauer Standort“ (ADR 0121 §10). Without it iOS gives a place a few kilometres wide. */
    val precise = MutableStateFlow(false)

    /** „Immer“ (ADR 0121 §13): the levels that share all the time continue after a restart of the iPhone with it. */
    val always = MutableStateFlow(false)

    /** Places while a place is shared ([share]), also with the app in the background. */
    val updates = kotlinx.coroutines.flow.MutableSharedFlow<Place>(extraBufferCapacity = 4, onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST)

    private var sharing = false
    private var watching = false

    // What iOS said last. Asking iOS itself waits for its location service, and when that did not answer the main
    // thread stood still until iOS ended the app (0.9.0-pre.10058). So the answers are kept here: the permission
    // comes with [locationManagerDidChangeAuthorization], which iOS also calls once right after the manager is made.
    private var status = kCLAuthorizationStatusNotDetermined
    private var services = true
    private var checkingServices = false

    // Everything [refresh] and the delegate touch is declared above this block: a property declared below it does not
    // exist yet while `init` runs, and the app crashed at the start on that (0.9.0-pre.10042).
    init {
        manager.delegate = this
        manager.desiredAccuracy = kCLLocationAccuracyReduced
        checkServices()
    }

    /** Only from a callback of iOS: there the manager has the answer at hand and does not wait for it. */
    private fun refresh() {
        val was = isAllowed()
        status = manager.authorizationStatus
        allowed.value = isAllowed()
        precise.value = isAllowed() && manager.accuracyAuthorization == CLAccuracyAuthorization.CLAccuracyAuthorizationFullAccuracy
        always.value = status == kCLAuthorizationStatusAuthorizedAlways
        // Sharing asked for before iOS had told the permission (right after the start) begins now.
        if (sharing && !was && isAllowed()) startSharing()
        checkServices()
    }

    private fun isAllowed(): Boolean = status == kCLAuthorizationStatusAuthorizedWhenInUse || status == kCLAuthorizationStatusAuthorizedAlways

    /**
     * Location services of the whole iPhone (Settings → Privacy → Location Services), as last seen; looks again in
     * the background. Until the first answer they count as on.
     */
    fun servicesOn(): Boolean {
        checkServices()
        return services
    }

    // Apple: `locationServicesEnabled` can block, never on the main thread.
    private fun checkServices() {
        if (checkingServices) return
        checkingServices = true
        CoroutineScope(Dispatchers.Default).launch {
            val on = CLLocationManager.locationServicesEnabled()
            withContext(Dispatchers.Main) {
                services = on
                checkingServices = false
            }
        }
    }

    /** Not asked yet: iOS asks. Denied: iOS never asks again, then the app's settings. */
    fun request() {
        when (status) {
            kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways -> Unit
            else -> openSettings()
        }
    }

    /**
     * For the exact location (ADR 0121 §3): not asked yet, iOS asks, with „Genau“ switched on. Allowed only
     * approximately: iOS asks whether the app may have the exact location this time (the purpose `Share` from
     * Info.plist); for good it is the switch „Genauer Standort“ in the app's settings. Denied: the settings.
     */
    fun requestPrecise() {
        when (status) {
            kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways ->
                if (precise.value) refresh() else manager.requestTemporaryFullAccuracyAuthorizationWithPurposeKey("Share") { refresh() }
            else -> openSettings()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    suspend fun read(): GeoPoint? = locate(kCLLocationAccuracyReduced)?.coordinate?.useContents { GeoPoint(latitude, longitude) }

    /** Where the iPhone is, as exact as iOS allows, with time and accuracy; `null` if not allowed or not obtainable. */
    @OptIn(ExperimentalForeignApi::class)
    suspend fun place(): Place? = locate(kCLLocationAccuracyBest)?.let(::placeOf)

    @OptIn(ExperimentalForeignApi::class)
    private fun placeOf(location: CLLocation): Place {
        val accuracy = location.horizontalAccuracy.takeIf { it >= 0 }?.toInt()
        val at = (location.timestamp.timeIntervalSince1970 * 1000).toLong()
        return location.coordinate.useContents { Place(latitude, longitude, at, accuracy) }
    }

    private suspend fun locate(accuracy: Double): CLLocation? = withContext(Dispatchers.Main) {
        if (!isAllowed()) return@withContext null
        withTimeoutOrNull(TIMEOUT_MILLIS) {
            suspendCancellableCoroutine { cont ->
                waiting?.let { if (it.isActive) it.resume(null) }
                waiting = cont
                manager.desiredAccuracy = accuracy
                manager.requestLocation()
            }
        }
    }

    private fun finish(location: CLLocation?) {
        val cont = waiting ?: return
        waiting = null
        if (cont.isActive) cont.resume(location)
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        val location = didUpdateLocations.lastOrNull() as? CLLocation
        finish(location)
        if ((sharing || watching) && location != null) placeOf(location).let { updates.tryEmit(it) }
    }

    /**
     * Has iOS report when the iPhone has clearly moved (about 500 m; ADR 0121 §24), from the mobile
     * and Wi-Fi networks and at next to no cost. With „Immer“ iOS starts the app for it, also after it was closed;
     * with „Beim Verwenden der App“ it only reports while the app is open.
     */
    fun watchMoves(on: Boolean) {
        if (on == watching) return
        watching = on
        if (on) {
            manager.startMonitoringSignificantLocationChanges()
        } else {
            manager.stopMonitoringSignificantLocationChanges()
        }
    }

    fun requestAlways() {
        when (status) {
            kCLAuthorizationStatusAuthorizedAlways -> Unit
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusNotDetermined -> manager.requestAlwaysAuthorization()
            else -> openSettings()
        }
    }

    /**
     * While a place leaves the iPhone (sharing for a time, a level that shares all the time, a call for the helpers):
     * the iPhone keeps locating with the app in the background and shows its own sign for it (the blue pill). Started
     * while the app is open, „Beim Verwenden der App“ is enough.
     */
    fun share(on: Boolean) {
        if (on == sharing) return
        sharing = on
        if (on && isAllowed()) {
            startSharing()
        } else {
            manager.stopUpdatingLocation()
            manager.allowsBackgroundLocationUpdates = false
        }
    }

    private fun startSharing() {
        manager.allowsBackgroundLocationUpdates = true
        manager.pausesLocationUpdatesAutomatically = false
        manager.showsBackgroundLocationIndicator = true
        manager.desiredAccuracy = kCLLocationAccuracyBest
        manager.distanceFilter = 30.0
        manager.startUpdatingLocation()
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
        finish(null)
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        refresh()
    }
}

private const val TIMEOUT_MILLIS = 20_000L
