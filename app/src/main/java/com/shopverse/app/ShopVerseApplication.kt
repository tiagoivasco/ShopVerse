package com.shopverse.app

import android.app.Application
import com.shopverse.app.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * ShopVerseApplication - Classe Application
 * 
 * DECISÃO: Inicializa Koin aqui
 * - Único ponto de inicialização
 * - Disponível para toda aplicação
 * - Logs em ERROR (produção seria NONE)
 */
class ShopVerseApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@ShopVerseApplication)
            modules(appModules)
        }
    }
}
