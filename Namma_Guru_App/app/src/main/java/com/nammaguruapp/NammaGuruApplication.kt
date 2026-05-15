package com.nammaguruapp

import android.app.Application
import com.nammaguruapp.data.AppDatabase

class NammaGuruApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
