package com.example.myloveapp.islam

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat

interface DeviceLocationReader {
    fun hasPermission(): Boolean
    fun lastKnown(): GeoPoint?
}

class AndroidDeviceLocationReader(
    private val context: Context
) : DeviceLocationReader {
    override fun hasPermission(): Boolean = locationPermitted()

    override fun lastKnown(): GeoPoint? {
        if (!locationPermitted()) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        for (provider in providers) {
            val enabled = runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
            if (!enabled || !locationPermitted()) continue
            val location = try {
                manager.getLastKnownLocation(provider)
            } catch (security: SecurityException) {
                null
            }
            if (location != null) return GeoPoint(location.latitude, location.longitude)
        }
        return null
    }

    private fun locationPermitted(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}
