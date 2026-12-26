/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.battery

import android.content.SharedPreferences
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import org.lineageos.settings.utils.PreferenceUtils

class RapidChargingTileService : TileService() {
    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == RapidCharging.KEY_RAPID_CHARGING) refresh()
    }

    override fun onStartListening() {
        PreferenceUtils.getSharedPreferences(this)
            .registerOnSharedPreferenceChangeListener(prefListener)
        refresh()
    }

    override fun onStopListening() {
        PreferenceUtils.getSharedPreferences(this)
            .unregisterOnSharedPreferenceChangeListener(prefListener)
    }

    override fun onClick() {
        RapidCharging.setEnabled(this, !RapidCharging.isEnabled(this))
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        tile.state =
            if (RapidCharging.isEnabled(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
