package org.example.project.di

import AppRepositoryImpl
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.example.project.data.data_source.locale.AppDatabase
import org.example.project.data.data_source.remote.httpClient
import org.example.project.domain.repository.AppRepository
import org.example.project.presentation.favourite.FavoritesScreenModel
import org.example.project.presentation.post_detail.PostDetailScreenModel
import org.example.project.presentation.post_list.PostListScreenModel
import org.example.project.presentation.user_list.UserListScreenModel
import org.koin.dsl.module

val appModule = module {
    single { httpClient }
    single<AppDatabase> {
        val builder = get<RoomDatabase.Builder<AppDatabase>>()

        builder
            .setDriver(BundledSQLiteDriver())
            .build()
    }
    single { get<AppDatabase>().appDao() }
    single<AppRepository> { AppRepositoryImpl(get(), get()) }
    factory { UserListScreenModel(get()) }
    factory { (userId: Int) -> PostListScreenModel(get(), userId) }
    factory { PostDetailScreenModel(get()) }
    factory { FavoritesScreenModel(get()) }
}