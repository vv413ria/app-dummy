package edu.marinValeria.appdummy.data.datasource.remote

import edu.marinValeria.appdummy.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://openlibrary.org/"

    // R10: User-Agent identificativo de la app. PON AQUÍ TU EMAIL REAL
    private const val USER_AGENT = "AppDummy/3.0 (NIA 10640502; contacto: tu-email@ejemplo.com)"

    // R10: OkHttpClient con interceptor de User-Agent, HttpLoggingInterceptor y timeouts de 30 s.
    // R13: este mismo cliente lo comparte Coil (ver AppDummyApplication)
    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // El de User-Agent va ANTES que el de logs para que el Logcat muestre la cabecera
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder().header("User-Agent", USER_AGENT).build()
                )
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.HEADERS
                else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val api: OpenLibraryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenLibraryApiService::class.java)
    }
}