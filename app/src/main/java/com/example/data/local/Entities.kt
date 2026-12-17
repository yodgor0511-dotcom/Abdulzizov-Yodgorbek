package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object ClientType {
    const val STATE_ENTERPRISE = "STATE_ENTERPRISE"
    const val INDIVIDUAL = "INDIVIDUAL"
}

object OrderStatus {
    const val ACCEPTED = "ACCEPTED"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val READY = "READY"
    const val DELIVERED = "DELIVERED"

    fun labelUz(status: String): String = when (status) {
        ACCEPTED -> "Qabul qilindi"
        IN_PROGRESS -> "Ta’mirda"
        READY -> "Tayyor"
        DELIVERED -> "Topshirildi"
        else -> status
    }
}

object DiscountType {
    const val PERCENT = "PERCENT"
    const val FIXED = "FIXED"
}

object CheckStatus {
    const val OK = "OK"
    const val WARNING = "WARNING"
    const val FAULT = "FAULT"

    fun labelUz(status: String): String = when (status) {
        OK -> "Soz"
        WARNING -> "Diqqat"
        FAULT -> "Nosoz"
        else -> status
    }
}

object InspectionResult {
    const val PASSED = "PASSED"
    const val MINOR_ISSUES = "MINOR_ISSUES"
    const val CRITICAL_FAULTS = "CRITICAL_FAULTS"

    fun labelUz(result: String): String = when (result) {
        PASSED -> "Soz (O‘tdi)"
        MINOR_ISSUES -> "Kichik kamchiliklar"
        CRITICAL_FAULTS -> "Nosozlik aniqlandi"
        else -> result
    }
}

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val specialty: String,
    val phone: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val clientType: String = ClientType.STATE_ENTERPRISE,
    val inn: String = "",
    val contractNumber: String = "",
    val contactPerson: String = "",
    val phone: String = "",
    val telegramHandle: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clientId"), Index("plateNumber")]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val plateNumber: String,
    val brandModel: String,
    val year: Int = 2023,
    val vin: String = "",
    val mileageKm: Int = 0,
    val fuelType: String = "Benzin",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_catalog")
data class ServiceCatalogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val priceUzs: Long,
    val estimatedMinutes: Int = 30,
    val isActive: Boolean = true
)

@Entity(tableName = "vouchers", indices = [Index(value = ["code"], unique = true)])
data class VoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val discountType: String = DiscountType.PERCENT,
    val discountValue: Long,
    val minOrderUzs: Long = 0,
    val maxUses: Int = 100,
    val usedCount: Int = 0,
    val expiresAt: Long,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "repair_orders",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["id"],
            childColumns = ["employeeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("clientId"), Index("vehicleId"), Index("employeeId")]
)
data class RepairOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val clientId: Long,
    val vehicleId: Long,
    val employeeId: Long? = null,
    val status: String = OrderStatus.ACCEPTED,
    val mileageAtVisit: Int = 0,
    val voucherCode: String = "",
    val discountUzs: Long = 0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(
    tableName = "order_service_lines",
    foreignKeys = [
        ForeignKey(
            entity = RepairOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderServiceLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val serviceName: String,
    val category: String,
    val unitPriceUzs: Long,
    val quantity: Int = 1
)

@Entity(
    tableName = "order_part_lines",
    foreignKeys = [
        ForeignKey(
            entity = RepairOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderPartLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val partName: String,
    val partCode: String = "",
    val quantity: Int = 1,
    val unitPriceUzs: Long,
    val warrantyMonths: Int = 0
)

@Entity(
    tableName = "inspections",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["id"],
            childColumns = ["employeeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("clientId"), Index("vehicleId"), Index("employeeId")]
)
data class InspectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val vehicleId: Long,
    val employeeId: Long? = null,
    val mileageKm: Int = 0,
    val overallResult: String = InspectionResult.PASSED,
    val recommendation: String = "",
    val sentViaTelegram: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "inspection_checks",
    foreignKeys = [
        ForeignKey(
            entity = InspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("inspectionId")]
)
data class InspectionCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inspectionId: Long,
    val systemGroup: String,
    val itemName: String,
    val status: String = CheckStatus.OK,
    val note: String = "",
    val estimatedCostUzs: Long = 0
)
