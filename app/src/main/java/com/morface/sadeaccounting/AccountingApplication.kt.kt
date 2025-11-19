package com.morface.sadeaccounting

import android.app.Application
import com.morface.sadeaccounting.data.AppDatabase
import com.morface.sadeaccounting.repository.AccountingRepository

class AccountingApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { AccountingRepository(database) }
}