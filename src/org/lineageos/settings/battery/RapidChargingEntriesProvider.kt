/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.battery

import android.content.Context
import com.android.settingslib.drawer.CategoryKey
import com.android.settingslib.drawer.EntriesProvider
import com.android.settingslib.drawer.EntryController
import com.android.settingslib.drawer.ProviderSwitch
import org.lineageos.settings.R

/** Smart rapid charging switch in Settings > Battery. */
class RapidChargingEntriesProvider : EntriesProvider() {
    override fun createEntryControllers(): List<EntryController> =
        listOf(RapidChargingSwitch(getContext()!!))

    private class RapidChargingSwitch(private val context: Context) : EntryController(),
        ProviderSwitch {
        override fun getKey() = RapidCharging.KEY_RAPID_CHARGING

        override fun getMetaData() = MetaData(CategoryKey.CATEGORY_BATTERY)
            .setTitle(R.string.rapid_charging_title)
            .setSummary(R.string.rapid_charging_summary)

        override fun isSwitchChecked() = RapidCharging.isEnabled(context)

        override fun onSwitchCheckedChanged(checked: Boolean) =
            RapidCharging.setEnabled(context, checked)

        override fun getSwitchErrorMessage(attemptedChecked: Boolean): String =
            context.getString(R.string.rapid_charging_error)
    }
}
