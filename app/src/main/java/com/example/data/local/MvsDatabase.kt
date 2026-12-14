package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        WishlistEntity::class,
        OrderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MvsDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: MvsDatabase? = null

        fun getInstance(context: Context): MvsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MvsDatabase::class.java,
                    "mvs_healthcare_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
