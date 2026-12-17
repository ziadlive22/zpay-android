package com.zpay.wallet

import android.app.Application
import com.zpay.wallet.data.local.PreferencesManager
import com.zpay.wallet.data.local.ZPayDatabase
import com.zpay.wallet.data.repository.ZPayRepository

class ZPayApplication : Application() {
    val database: ZPayDatabase by lazy { ZPayDatabase.getInstance(this) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
    val repository: ZPayRepository by lazy { ZPayRepository(database, preferencesManager) }
}
