package com.zbankmobile

import android.app.Application
import com.zbankmobile.data.ZBankRepository
import java.util.Properties

class ZBankApp: Application() {
    override fun onCreate() {
        super.onCreate()
        val props = Properties()
        try {
            assets.open("secrets.properties").use { props.load(it) }
        } catch (_: Throwable) {}
        val url = props.getProperty("SUPABASE_URL", BuildConfig.SUPABASE_URL)
        val key = props.getProperty("SUPABASE_ANON_KEY", BuildConfig.SUPABASE_ANON_KEY)
        ZBankRepository.init(this, url, key)
    }
}