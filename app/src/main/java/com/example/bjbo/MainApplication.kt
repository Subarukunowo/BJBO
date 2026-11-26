package com.example.bjbo

import android.app.Application
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.data.remote.ApiClient
import com.midtrans.sdk.uikit.SdkUIFlowBuilder

class MainApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Hydrate auth token from local preferences so Retrofit always attaches active session
        ApiClient.authToken = SharedPreferencesHelper.getAuthToken(this)

        // Initialize Midtrans Sandbox SDK with backend API URL
        SdkUIFlowBuilder.init()
            .setClientKey("SB-Mid-client-i2KazIjy.Lf3N8YN85JBKfOq")
            .setContext(this)
            .setMerchantBaseUrl(ApiClient.BASE_URL)
            .enableLog(false)
            .buildSDK()
    }
}
