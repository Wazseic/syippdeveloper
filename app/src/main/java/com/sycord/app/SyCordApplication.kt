package com.sycord.app

import android.app.Application
import com.sycord.app.data.security.EncryptedTokenStore

class SyCordApplication : Application() {
    lateinit var tokenStore: EncryptedTokenStore
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = EncryptedTokenStore(this)
    }
}
