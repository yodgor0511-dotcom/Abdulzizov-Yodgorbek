package com.example.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class RepairOrderFull(
    @Embedded val order: RepairOrderEntity,
    @Relation(
        parentColumn = "clientId",
        entityColumn = "id"
    )
    val client: ClientEntity?,
    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "id"
    )
    val vehicle: VehicleEntity?,
    @Relation(
        parentColumn = "employeeId",
        entityColumn = "id"
    )
    val employee: EmployeeEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val services: List<OrderServiceLineEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val parts: List<OrderPartLineEntity>
) {
    val servicesSubtotal: Long
        get() = services.sumOf { it.unitPriceUzs * it.quantity }

    val partsSubtotal: Long
        get() = parts.sumOf { it.unitPriceUzs * it.quantity }

    val subtotalUzs: Long
        get() = servicesSubtotal + partsSubtotal

    val totalUzs: Long
        get() = (subtotalUzs - order.discountUzs).coerceAtLeast(0L)
}

data class InspectionFull(
    @Embedded val inspection: InspectionEntity,
    @Relation(
        parentColumn = "clientId",
        entityColumn = "id"
    )
    val client: ClientEntity?,
    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "id"
    )
    val vehicle: VehicleEntity?,
    @Relation(
        parentColumn = "employeeId",
        entityColumn = "id"
    )
    val employee: EmployeeEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "inspectionId"
    )
    val checks: List<InspectionCheckEntity>
) {
    val faultCount: Int
        get() = checks.count { it.status == CheckStatus.FAULT }

    val warningCount: Int
        get() = checks.count { it.status == CheckStatus.WARNING }

    val estimatedRepairTotalUzs: Long
        get() = checks
            .filter { it.status != CheckStatus.OK }
            .sumOf { it.estimatedCostUzs }
}

data class ClientWithVehiclesAndOrders(
    @Embedded val client: ClientEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "clientId"
    )
    val vehicles: List<VehicleEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "clientId"
    )
    val orders: List<RepairOrderEntity>
) {
    val visitCount: Int
        get() = orders.size

    val isReturningClient: Boolean
        get() = orders.size >= 2
}

data class EmployeeStats(
    val employee: EmployeeEntity,
    val completedCarsCount: Int,
    val inProgressCarsCount: Int,
    val distinctVehiclesRepaired: Int,
    val totalOrdersCount: Int,
    val totalRevenueUzs: Long
)

data class WorkshopAnalytics(
    val totalRegisteredClients: Int = 0,
    val totalVisitedClients: Int = 0,
    val returningClientsCount: Int = 0,
    val returningRatePercent: Int = 0,
    val stateEnterprisesCount: Int = 0,
    val totalVehiclesCount: Int = 0,
    val activeOrdersCount: Int = 0,
    val completedOrdersCount: Int = 0,
    val totalRevenueUzs: Long = 0L,
    val inspectionsCount: Int = 0,
    val faultsPendingSendCount: Int = 0
)
