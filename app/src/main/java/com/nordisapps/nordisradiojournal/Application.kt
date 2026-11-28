package com.nordisapps.nordisradiojournal

import android.app.Application
import coil.ImageLoader
import coil.decode.SvgDecoder
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize
import com.nordisapps.nordisradiojournal.viewmodel.SharedStateHolder
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class MyApp : Application() {
    lateinit var imageLoader: ImageLoader
        private set

    val sharedState = SharedStateHolder()

    override fun onCreate() {
        super.onCreate()

        Firebase.initialize(this)

        val appCheck = Firebase.appCheck
        if (BuildConfig.DEBUG) {
            appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } else {
            appCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }

        val imageClient = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()

        imageLoader = ImageLoader.Builder(this)
            .okHttpClient(imageClient)
            .components {
                add(SvgDecoder.Factory())
            }
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }
}