/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.battery

import android.content.Context
import android.os.RemoteException
import android.os.ServiceManager
import android.util.Log
import google.hardware.power.extension.pixel.IPowerExt
import org.lineageos.settings.utils.PreferenceUtils
import vendor.oplus.hardware.charger.ICharger

/** Smart rapid charging switch backed by OPlus charger HAL hyper mode. */
object RapidCharging {
    private const val TAG = "RapidCharging"
    private const val CHARGER_HAL = "vendor.oplus.hardware.charger.ICharger/default"
    private const val POWER_HAL = "android.hardware.power.IPower/default"
    private const val HINT_RAPID_CHARGING = "RAPID_CHARGING"
    private const val MODE_SPEED_CHARGE = 3

    const val KEY_RAPID_CHARGING = "rapid_charging"

    private fun charger() =
        ICharger.Stub.asInterface(ServiceManager.checkService(CHARGER_HAL))

    private fun powerExt() =
        IPowerExt.Stub.asInterface(ServiceManager.checkService(POWER_HAL)?.getExtension())

    fun isSupported() = try {
        charger() != null && (powerExt()?.isModeSupported(HINT_RAPID_CHARGING) == true)
    } catch (e: RemoteException) {
        Log.e(TAG, "Failed to query rapid charging support", e)
        false
    }

    fun isEnabled(context: Context) =
        PreferenceUtils.getSharedPreferences(context).getBoolean(KEY_RAPID_CHARGING, false)

    fun setEnabled(context: Context, enabled: Boolean): Boolean {
        val hal = charger() ?: return false
        try {
            hal.setCustomSelectChgMode(MODE_SPEED_CHARGE, enabled)
        } catch (e: RemoteException) {
            Log.e(TAG, "Failed to set rapid charging to $enabled", e)
            return false
        }
        setPowerHint(enabled)
        PreferenceUtils.getSharedPreferences(context).edit()
            .putBoolean(KEY_RAPID_CHARGING, enabled).apply()
        return true
    }

    @JvmStatic
    fun restore(context: Context) {
        if (!isSupported() || !isEnabled(context)) return
        try {
            charger()?.setCustomSelectChgMode(MODE_SPEED_CHARGE, true)
            setPowerHint(true)
        } catch (e: RemoteException) {
            Log.e(TAG, "Failed to restore rapid charging", e)
        }
    }

    private fun setPowerHint(enabled: Boolean) {
        try {
            val ext = powerExt() ?: return
            if (ext.isModeSupported(HINT_RAPID_CHARGING)) {
                ext.setMode(HINT_RAPID_CHARGING, enabled)
            }
        } catch (e: RemoteException) {
            Log.w(TAG, "Failed to update power HAL rapid charging hint", e)
        }
    }
}
