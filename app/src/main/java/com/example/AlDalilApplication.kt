package com.example

import android.app.Application
import com.example.data.AlDalilDatabase
import com.example.data.DirectoryRepository

class AlDalilApplication : Application() {
    val database: AlDalilDatabase by lazy {
        AlDalilDatabase.getInstance(this)
    }

    val repository: DirectoryRepository by lazy {
        DirectoryRepository(this, database)
    }
}
