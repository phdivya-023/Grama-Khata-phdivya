package com.mindmatrix.gramakhata

import android.app.Application
import com.mindmatrix.gramakhata.data.GramaKhataDatabase
import com.mindmatrix.gramakhata.data.LedgerRepository

class GramaKhataApplication : Application() {
    val database: GramaKhataDatabase by lazy {
        GramaKhataDatabase.create(this)
    }

    val repository: LedgerRepository by lazy {
        LedgerRepository(database.ledgerDao())
    }
}
