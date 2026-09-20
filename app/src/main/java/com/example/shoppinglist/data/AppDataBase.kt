package com.example.shoppinglist.data

import android.app.Application
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ShopItemDBModel::class], version = 1, exportSchema = false)
abstract class AppDataBase : RoomDatabase() {

    abstract fun shopListDAO(): ShopListDAO

    companion object {
        private var instant: AppDataBase? = null
        private val lock = Any()
        private const val DB_NAME = "shop_item.db"

        fun getInstance(application: Application): AppDataBase {
            instant?.let {
                return it
            }
            synchronized(lock) {
                instant?.let {
                    return it
                }
                val db = Room.databaseBuilder(
                    application,
                    AppDataBase::class.java,
                    DB_NAME
                )
                    .allowMainThreadQueries()
                    .build()
                instant = db
                return db
            }

        }
    }
}