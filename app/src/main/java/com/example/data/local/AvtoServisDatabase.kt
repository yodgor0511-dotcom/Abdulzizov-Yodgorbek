package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EmployeeEntity::class,
        ClientEntity::class,
        VehicleEntity::class,
        ServiceCatalogEntity::class,
        VoucherEntity::class,
        RepairOrderEntity::class,
        OrderServiceLineEntity::class,
        OrderPartLineEntity::class,
        InspectionEntity::class,
        InspectionCheckEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AvtoServisDatabase : RoomDatabase() {
    abstract fun avtoServisDao(): AvtoServisDao

    companion object {
        @Volatile
        private var INSTANCE: AvtoServisDatabase? = null

        fun getInstance(context: Context): AvtoServisDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AvtoServisDatabase::class.java,
                    "avtoservis_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
