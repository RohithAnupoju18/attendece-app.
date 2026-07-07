package com.example.data.database

import android.content.Context
import androidx.room.Room
import com.example.data.repository.ErpRepository

object DatabaseProvider {
    @Volatile
    private var database: AppDatabase? = null
    private var repository: ErpRepository? = null

    fun getDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "campus_erp_db"
            )
            .fallbackToDestructiveMigration()
            .build()
            database = instance
            instance
        }
    }

    fun getRepository(context: Context): ErpRepository {
        return repository ?: synchronized(this) {
            val repo = ErpRepository(getDatabase(context).appDao())
            repository = repo
            repo
        }
    }
}
