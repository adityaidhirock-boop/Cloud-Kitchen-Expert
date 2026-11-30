package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      OpsStateEntity::class,
      BatchPrepEntity::class,
      Auto86Entity::class,
      OrderEntity::class,
      PosDishEntity::class,
      BomYieldEntity::class,
      CarryoverEntity::class,
      AuditItemEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class KitchenDatabase : RoomDatabase() {
  abstract fun kitchenDao(): KitchenDao

  companion object {
    @Volatile private var INSTANCE: KitchenDatabase? = null

    fun getInstance(context: Context): KitchenDatabase =
      INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                KitchenDatabase::class.java,
                "kitchen_sync_ops.db",
              )
              .build()
              .also { INSTANCE = it }
        }
  }
}
