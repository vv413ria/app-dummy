package edu.marinValeria.appdummy

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import edu.marinValeria.appdummy.data.datasource.remote.RetrofitClient
import edu.marinValeria.appdummy.data.di.AppContainer
import edu.marinValeria.appdummy.data.di.DefaultAppContainer

// R6: instancia el contenedor en onCreate() (y está declarada en el manifiesto con android:name)
// R13: implementa SingletonImageLoader.Factory para que Coil use el OkHttpClient de Retrofit
class AppDummyApplication : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }

    // R13: Coil comparte el OkHttpClient de Retrofit (mismo User-Agent y logs)
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { RetrofitClient.okHttpClient }))
            }
            .build()
}