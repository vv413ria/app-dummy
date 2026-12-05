package edu.marinValeria.appdummy.data.di

import android.content.Context
import edu.marinValeria.appdummy.data.datasource.local.AppDatabase
import edu.marinValeria.appdummy.data.datasource.local.LocalDataSource
import edu.marinValeria.appdummy.data.datasource.remote.RemoteDataSource
import edu.marinValeria.appdummy.data.datasource.remote.RetrofitClient
import edu.marinValeria.appdummy.data.repository.LibrosRepository

// R6: AppContainer (interfaz) + DefaultAppContainer. Inyección de dependencias manual, sin Hilt ni Koin
interface AppContainer {
    val librosRepository: LibrosRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // R6: todo se crea con by lazy (una sola vez, la primera vez que se usa)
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
}