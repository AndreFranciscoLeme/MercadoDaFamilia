package com.lemefamilia.mercado

import android.app.Application
import com.lemefamilia.mercado.data.MercadoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MercadoApp : Application() {
    val database: MercadoDatabase by lazy { MercadoDatabase.get(this) }
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            MercadoDatabase.seedIfEmpty(database.dao())
        }
    }
}
