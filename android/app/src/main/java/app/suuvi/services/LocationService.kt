package app.suuvi.services

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import app.suuvi.domain.LocationRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/** Lugar atual: uma leitura de localizacao e o nome pelo geocoder do sistema (so quando o usuario toca no botao). */
data class CurrentPlace(val name: String, val lat: Double, val lon: Double)

object LocationService {
    private const val TIMEOUT_MS = 10_000L

    /** null se nao houver permissao, localizacao ou coordenada valida. O nome cai para as coordenadas sem geocoder. */
    @SuppressLint("MissingPermission")
    suspend fun current(context: Context): CurrentPlace? {
        val loc = withTimeoutOrNull(TIMEOUT_MS) { read(context) } ?: return null
        if (!LocationRules.isValidCoordinate(loc.latitude, loc.longitude)) return null
        val name = withTimeoutOrNull(TIMEOUT_MS) { geocode(context, loc) }.orEmpty()
        return CurrentPlace(name.ifEmpty { LocationRules.coordinateText(loc.latitude, loc.longitude) }, loc.latitude, loc.longitude)
    }

    @SuppressLint("MissingPermission")
    private suspend fun read(context: Context): Location? = try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = lm.getProviders(true).filter { it != LocationManager.PASSIVE_PROVIDER }
        val last = providers.mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
        if (last != null) last
        else if (Build.VERSION.SDK_INT >= 30 && providers.isNotEmpty()) {
            suspendCancellableCoroutine { cont ->
                val cancel = CancellationSignal()
                cont.invokeOnCancellation { cancel.cancel() }
                lm.getCurrentLocation(providers.first(), cancel, context.mainExecutor) { cont.resume(it) }
            }
        } else null
    } catch (_: SecurityException) { null }

    private suspend fun geocode(context: Context, loc: Location): String? = try {
        if (!Geocoder.isPresent()) null
        else {
            val g = Geocoder(context, Locale.getDefault())
            val a: Address? = if (Build.VERSION.SDK_INT >= 33) {
                suspendCancellableCoroutine { cont ->
                    g.getFromLocation(loc.latitude, loc.longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) { cont.resume(addresses.firstOrNull()) }
                        override fun onError(errorMessage: String?) { cont.resume(null) }
                    })
                }
            } else withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION") g.getFromLocation(loc.latitude, loc.longitude, 1)?.firstOrNull()
            }
            a?.let { LocationRules.placeName(it.locality, it.adminArea, it.countryName) }
        }
    } catch (_: Exception) { null }
}
