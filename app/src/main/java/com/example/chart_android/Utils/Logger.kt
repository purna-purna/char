package com.example.chart_android.Utils

import android.util.Log
import com.example.chart_android.BuildConfig

class LOG {

    private fun isDebugBuild(): Boolean {
        return BuildConfig.DEBUG
    }

    fun e(tag: String, message: String) {
        if(isDebugBuild()) {
            Log.e("Healthe: $tag", message)
        }
    }

    fun d(tag: String, message: String) {
        if(isDebugBuild()) {
            Log.d(tag, message)
        }
    }
}

