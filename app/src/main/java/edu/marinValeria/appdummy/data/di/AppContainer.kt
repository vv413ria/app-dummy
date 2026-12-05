package edu.marinValeria.appdummy.data.di

import android.content.Context
import edu.marinValeria.appdummy.data.ObservadorConectividad
import edu.marinValeria.appdummy.data.datasource.local.AppDatabase
import edu.marinValeria.appdummy.data.datasource.local.LocalDataSource
import edu.marinValeria.appdummy.data.datasource.remote.RemoteDataSource
import edu.marinValeria.appdummy.data.datasource.remote.RetrofitClient
import edu.marinValeria.appdummy.data.repository.LibrosRepository

// R6: inyección de dependencias manual, sin Hilt ni Koin
interface AppContainer {
    val librosRepository: LibrosRepository
    val observadorConectividad: ObservadorConectividad   // R19
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    private val database by lazy { AppDatabase.getDatabase(context) }

    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(database.librosDao())
    }

    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.api)
    }

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource, remoteDataSource)
    }

    // R19: se registra aquí, en el contenedor
    override val observadorConectividad: ObservadorConectividad by lazy {
        ObservadorConectividad(context)
    }
}