package com.medcore.app

import android.app.Application
import com.medcore.app.data.MedCoreDatabase
import com.medcore.app.data.MedCoreRepository

class MedCoreApplication : Application() {
    val database: MedCoreDatabase by lazy { MedCoreDatabase.getInstance(this) }
    val repository: MedCoreRepository by lazy {
        MedCoreRepository(this, database.medCoreDao())
    }
}
