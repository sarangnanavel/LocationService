package com.cvs.findlocation.ui.utils

import android.content.Context
import android.os.BatteryManager

object BatteryUtils {

    fun getBatteryPercentage(context: Context): Int {

        val batteryManager =
            context.getSystemService(Context.BATTERY_SERVICE)
                    as BatteryManager

        return batteryManager.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        )
    }
}