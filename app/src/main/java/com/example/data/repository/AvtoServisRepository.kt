package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AvtoServisDatabase
import com.example.data.local.CheckStatus
import com.example.data.local.ClientEntity
import com.example.data.local.ClientType
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.DiscountType
import com.example.data.local.EmployeeEntity
import com.example.data.local.EmployeeStats
import com.example.data.local.InspectionCheckEntity
import com.example.data.local.InspectionEntity
import com.example.data.local.InspectionFull
import com.example.data.local.InspectionResult
import com.example.data.local.OrderPartLineEntity
import com.example.data.local.OrderServiceLineEntity
import com.example.data.local.OrderStatus
import com.example.data.local.RepairOrderEntity
import com.example.data.local.RepairOrderFull
import com.example.data.local.ServiceCatalogEntity
import com.example.data.local.VehicleEntity
import com.example.data.local.VoucherEntity
import com.example.data.local.WorkshopAnalytics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

sealed interface VoucherValidationResult {
    data class Valid(val voucher: VoucherEntity, val discountUzs: Long) : VoucherValidationResult
    data class Invalid(val reasonUz: String) : VoucherValidationResult
}

class AvtoServisRepository(private val database: AvtoServisDatabase) {
    private val dao = database.avtoServisDao()

    val employees: Flow<List<EmployeeEntity>> = dao.observeEmployees()
    val clientsWithDetails: Flow<List<ClientWithVehiclesAndOrders>> = dao.observeClientsWithDetails()
    val clients: Flow<List<ClientEntity>> = dao.observeClients()
    val vehicles: Flow<List<VehicleEntity>> = dao.observeAllVehicles()
    val serviceCatalog: Flow<List<ServiceCatalogEntity>> = dao.observeServiceCatalog()
    val vouchers: Flow<List<VoucherEntity>> = dao.observeVouchers()
    val repairOrders: Flow<List<RepairOrderFull>> = dao.observeRepairOrdersFull()
    val inspections: Flow<List<InspectionFull>> = dao.observeInspectionsFull()

    val employeeStats: Flow<List<EmployeeStats>> = combine(employees, repairOrders) { empList, orderList ->
        empList.map { employee ->
            val empOrders = orderList.filter { it.order.employeeId == employee.id }
            val completedOrders = empOrders.filter {
                it.order.status == OrderStatus.READY || it.order.status == OrderStatus.DELIVERED
            }
            val inProgressOrders = empOrders.filter {
                it.order.status == OrderStatus.ACCEPTED || it.order.status == OrderStatus.IN_PROGRESS
            }
            EmployeeStats(
                employee = employee,
                completedCarsCount = completedOrders.size,
                inProgressCarsCount = inProgressOrders.size,
                distinctVehiclesRepaired = completedOrders.map { it.order.vehicleId }.distinct().size,
                totalOrdersCount = empOrders.size,
                totalRevenueUzs = completedOrders.sumOf { it.totalUzs }
            )
        }
    }

    val analytics: Flow<WorkshopAnalytics> = combine(
        clientsWithDetails,
        vehicles,
        repairOrders,
        inspections
    ) { clientList, vehicleList, orderList, inspectionList ->
        val visitedClients = clientList.filter { it.visitCount >= 1 }
        val returningClients = clientList.filter { it.visitCount >= 2 }
        val rate = if (visitedClients.isNotEmpty()) {
            (returningClients.size * 100) / visitedClients.size
        } else {
            0
        }
        val activeOrders = orderList.count {
            it.order.status == OrderStatus.ACCEPTED || it.order.status == OrderStatus.IN_PROGRESS
        }
        val completedOrders = orderList.filter {
            it.order.status == OrderStatus.READY || it.order.status == OrderStatus.DELIVERED
        }
        WorkshopAnalytics(
            totalRegisteredClients = clientList.size,
            totalVisitedClients = visitedClients.size,
            returningClientsCount = returningClients.size,
            returningRatePercent = rate,
            stateEnterprisesCount = clientList.count { it.client.clientType == ClientType.STATE_ENTERPRISE },
            totalVehiclesCount = vehicleList.size,
            activeOrdersCount = activeOrders,
            completedOrdersCount = completedOrders.size,
            totalRevenueUzs = completedOrders.sumOf { it.totalUzs },
            inspectionsCount = inspectionList.size,
            faultsPendingSendCount = inspectionList.count {
                !it.inspection.sentViaTelegram && (it.faultCount > 0 || it.warningCount > 0)
            }
        )
    }

    fun observeOrdersForClient(clientId: Long): Flow<List<RepairOrderFull>> =
        dao.observeRepairOrdersForClient(clientId)

    fun observeOrdersForVehicle(vehicleId: Long): Flow<List<RepairOrderFull>> =
        dao.observeRepairOrdersForVehicle(vehicleId)

    suspend fun saveEmployee(employee: EmployeeEntity): Long =
        if (employee.id == 0L) dao.insertEmployee(employee)
        else {
            dao.updateEmployee(employee)
            employee.id
        }

    suspend fun deleteEmployee(employee: EmployeeEntity) = dao.deleteEmployee(employee)

    suspend fun saveClient(client: ClientEntity): Long =
        if (client.id == 0L) dao.insertClient(client)
        else {
            dao.updateClient(client)
            client.id
        }

    suspend fun deleteClient(client: ClientEntity) = dao.deleteClient(client)

    suspend fun saveVehicle(vehicle: VehicleEntity): Long =
        if (vehicle.id == 0L) dao.insertVehicle(vehicle)
        else {
            dao.updateVehicle(vehicle)
            vehicle.id
        }

    suspend fun deleteVehicle(vehicle: VehicleEntity) = dao.deleteVehicle(vehicle)

    suspend fun saveServiceItem(item: ServiceCatalogEntity): Long =
        if (item.id == 0L) dao.insertServiceItem(item)
        else {
            dao.updateServiceItem(item)
            item.id
        }

    suspend fun deleteServiceItem(item: ServiceCatalogEntity) = dao.deleteServiceItem(item)

    suspend fun saveVoucher(voucher: VoucherEntity): Long =
        if (voucher.id == 0L) dao.insertVoucher(voucher.copy(code = voucher.code.trim().uppercase()))
        else {
            dao.updateVoucher(voucher.copy(code = voucher.code.trim().uppercase()))
            voucher.id
        }

    suspend fun deleteVoucher(voucher: VoucherEntity) = dao.deleteVoucher(voucher)

    suspend fun validateVoucher(code: String, subtotalUzs: Long): VoucherValidationResult {
        val clean = code.trim().uppercase()
        if (clean.isEmpty()) return VoucherValidationResult.Invalid("Vaucher kodini kiriting")
        val voucher = dao.findVoucherByCode(clean)
            ?: return VoucherValidationResult.Invalid("Bunday vaucher topilmadi")
        if (!voucher.isActive) return VoucherValidationResult.Invalid("Vaucher faol emas")
        if (voucher.expiresAt < System.currentTimeMillis()) {
            return VoucherValidationResult.Invalid("Vaucher muddati tugagan")
        }
        if (voucher.usedCount >= voucher.maxUses) {
            return VoucherValidationResult.Invalid("Vaucher limiti tugagan")
        }
        if (subtotalUzs < voucher.minOrderUzs) {
            return VoucherValidationResult.Invalid("Minimal buyurtma summasi: ${voucher.minOrderUzs} so‘m")
        }
        val discount = when (voucher.discountType) {
            DiscountType.PERCENT -> (subtotalUzs * voucher.discountValue.coerceIn(0L, 100L)) / 100L
            else -> voucher.discountValue.coerceAtMost(subtotalUzs)
        }
        return VoucherValidationResult.Valid(voucher, discount)
    }

    suspend fun createRepairOrder(
        clientId: Long,
        vehicleId: Long,
        employeeId: Long?,
        status: String,
        mileageAtVisit: Int,
        voucherCode: String,
        discountUzs: Long,
        notes: String,
        services: List<OrderServiceLineEntity>,
        parts: List<OrderPartLineEntity>
    ): Long = database.withTransaction {
        val orderNum = "AS-${(System.currentTimeMillis() % 90000L) + 10000L}"
        val completedAt = if (status == OrderStatus.READY || status == OrderStatus.DELIVERED) {
            System.currentTimeMillis()
        } else null
        val orderId = dao.insertRepairOrder(
            RepairOrderEntity(
                orderNumber = orderNum,
                clientId = clientId,
                vehicleId = vehicleId,
                employeeId = employeeId,
                status = status,
                mileageAtVisit = mileageAtVisit,
                voucherCode = voucherCode.trim().uppercase(),
                discountUzs = discountUzs,
                notes = notes.trim(),
                completedAt = completedAt
            )
        )
        if (services.isNotEmpty()) {
            dao.insertOrderServiceLines(services.map { it.copy(id = 0, orderId = orderId) })
        }
        if (parts.isNotEmpty()) {
            dao.insertOrderPartLines(parts.map { it.copy(id = 0, orderId = orderId) })
        }
        if (mileageAtVisit > 0) {
            dao.updateVehicleMileageIfGreater(vehicleId, mileageAtVisit)
        }
        if (voucherCode.isNotBlank() && discountUzs > 0L) {
            dao.incrementVoucherUsage(voucherCode.trim().uppercase())
        }
        orderId
    }

    suspend fun appendItemsToOrder(
        orderId: Long,
        newServices: List<OrderServiceLineEntity>,
        newParts: List<OrderPartLineEntity>
    ) = database.withTransaction {
        if (newServices.isNotEmpty()) {
            dao.insertOrderServiceLines(newServices.map { it.copy(id = 0, orderId = orderId) })
        }
        if (newParts.isNotEmpty()) {
            dao.insertOrderPartLines(newParts.map { it.copy(id = 0, orderId = orderId) })
        }
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) {
        val completedAt = if (status == OrderStatus.READY || status == OrderStatus.DELIVERED) {
            System.currentTimeMillis()
        } else null
        dao.updateOrderStatus(orderId, status, completedAt)
    }

    suspend fun deleteRepairOrder(order: RepairOrderEntity) = dao.deleteRepairOrder(order)

    suspend fun createInspection(
        clientId: Long,
        vehicleId: Long,
        employeeId: Long?,
        mileageKm: Int,
        recommendation: String,
        checks: List<InspectionCheckEntity>
    ): Long = database.withTransaction {
        val hasFaults = checks.any { it.status == CheckStatus.FAULT }
        val hasWarnings = checks.any { it.status == CheckStatus.WARNING }
        val overall = when {
            hasFaults -> InspectionResult.CRITICAL_FAULTS
            hasWarnings -> InspectionResult.MINOR_ISSUES
            else -> InspectionResult.PASSED
        }
        val inspectionId = dao.insertInspection(
            InspectionEntity(
                clientId = clientId,
                vehicleId = vehicleId,
                employeeId = employeeId,
                mileageKm = mileageKm,
                overallResult = overall,
                recommendation = recommendation.trim()
            )
        )
        if (checks.isNotEmpty()) {
            dao.insertInspectionChecks(checks.map { it.copy(id = 0, inspectionId = inspectionId) })
        }
        if (mileageKm > 0) {
            dao.updateVehicleMileageIfGreater(vehicleId, mileageKm)
        }
        inspectionId
    }

    suspend fun markInspectionSent(inspectionId: Long) = dao.markInspectionSent(inspectionId)

    suspend fun deleteInspection(inspection: InspectionEntity) = dao.deleteInspection(inspection)
}
