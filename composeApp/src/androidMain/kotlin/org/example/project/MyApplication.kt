package org.example.project


import android.app.Application

import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.example.project.data.data_source.locale.AppDatabase
import org.example.project.di.appModule

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val androidModule = module {
            single { getDatabaseBuilder(this@MyApplication) }
        }

        startKoin {
            androidLogger()
            androidContext(this@MyApplication)

            modules(appModule, androidModule)
        }
    }
}


// You might need to change this import to point to where your AppDatabase is located in commonMain
// import org.example.project.data.local.AppDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<AppDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("my_clean_app.db")

    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}