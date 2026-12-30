package com.example.myloveapp.islam

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

sealed class LocationRead {
    data class Found(val point: GeoPoint) : LocationRead()
    data object PermissionDenied : LocationRead()
    data object ServicesDisabled : LocationRead()
    data object Unavailable : LocationRead()
}

interface DeviceLocationReader {
    fun hasPermission(): Boolean
    fun lastKnown(): GeoPoint?
    suspend fun resolve(): LocationRead
}

class AndroidDeviceLocationReader(
    private val context: Context
) : DeviceLocationReader {
    @Volatile
    private var cached: GeoPoint? = null

    override fun hasPermission(): Boolean {
        return granted(Manifest.permission.ACCESS_COARSE_LOCATION) ||
            granted(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    override fun lastKnown(): GeoPoint? {
        val fresh = readLastKnown()
        if (fresh != null) cached = fresh
        return fresh ?: cached
    }

    override suspend fun resolve(): LocationRead {
        if (!hasPermission()) return LocationRead.PermissionDenied
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = enabledProviders(manager)
        if (providers.isEmpty()) return LocationRead.ServicesDisabled
        readLastKnown()?.let {
            cached = it
            return LocationRead.Found(it)
        }
        val fresh = requestFresh(manager, providers)
        if (fresh != null) {
            cached = fresh
            return LocationRead.Found(fresh)
        }
        return LocationRead.Unavailable
    }

    private fun granted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun enabledProviders(manager: LocationManager): List<String> {
        val names = mutableListOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            names.add(0, LocationManager.FUSED_PROVIDER)
        }
        return names.filter { provider ->
            runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    @SuppressLint("MissingPermission")
    private fun readLastKnown(): GeoPoint? {
        if (!hasPermission()) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        for (provider in enabledProviders(manager)) {
            val location = try {
                manager.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            }
            if (location != null) return GeoPoint(location.latitude, location.longitude)
        }
        return null
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFresh(manager: LocationManager, providers: List<String>): GeoPoint? {
        for (provider in providers) {
            val point = withTimeoutOrNull(12_000) {
                suspendCancellableCoroutine { continuation ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            runCatching { manager.removeUpdates(this) }
                            if (continuation.isActive) {
                                continuation.resume(GeoPoint(location.latitude, location.longitude))
                            }
                        }
                    }
                    try {
                        manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    } catch (_: SecurityException) {
                        if (continuation.isActive) continuation.resume(null)
                        return@suspendCancellableCoroutine
                    } catch (_: IllegalArgumentException) {
                        if (continuation.isActive) continuation.resume(null)
                        return@suspendCancellableCoroutine
                    }
                    continuation.invokeOnCancellation { runCatching { manager.removeUpdates(listener) } }
                }
            }
            if (point != null) return point
        }
        return null
    }
}
