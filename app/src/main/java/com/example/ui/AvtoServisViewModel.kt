package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AvtoServisDatabase
import com.example.data.local.ClientEntity
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.EmployeeEntity
import com.example.data.local.EmployeeStats
import com.example.data.local.InspectionCheckEntity
import com.example.data.local.InspectionFull
import com.example.data.local.OrderPartLineEntity
import com.example.data.local.OrderServiceLineEntity
import com.example.data.local.RepairOrderFull
import com.example.data.local.ServiceCatalogEntity
import com.example.data.local.VehicleEntity
import com.example.data.local.VoucherEntity
import com.example.data.local.WorkshopAnalytics
import com.example.data.repository.AvtoServisRepository
import com.example.data.repository.VoucherValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AvtoServisViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AvtoServisRepository(AvtoServisDatabase.getInstance(application))

    val analytics: StateFlow<WorkshopAnalytics> = repository.analytics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkshopAnalytics())

    val employees: StateFlow<List<EmployeeEntity>> = repository.employees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val employeeStats: StateFlow<List<EmployeeStats>> = repository.employeeStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clientsWithDetails: StateFlow<List<ClientWithVehiclesAndOrders>> = repository.clientsWithDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vehicles: StateFlow<List<VehicleEntity>> = repository.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceCatalog: StateFlow<List<ServiceCatalogEntity>> = repository.serviceCatalog
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vouchers: StateFlow<List<VoucherEntity>> = repository.vouchers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repairOrders: StateFlow<List<RepairOrderFull>> = repository.repairOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inspections: StateFlow<List<InspectionFull>> = repository.inspections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeOrdersForClient(clientId: Long): Flow<List<RepairOrderFull>> =
        repository.observeOrdersForClient(clientId)

    fun observeOrdersForVehicle(vehicleId: Long): Flow<List<RepairOrderFull>> =
        repository.observeOrdersForVehicle(vehicleId)

    fun saveEmployee(employee: EmployeeEntity) {
        viewModelScope.launch { repository.saveEmployee(employee) }
    }

    fun deleteEmployee(employee: EmployeeEntity) {
        viewModelScope.launch { repository.deleteEmployee(employee) }
    }

    fun saveClient(client: ClientEntity) {
        viewModelScope.launch { repository.saveClient(client) }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch { repository.deleteClient(client) }
    }

    fun saveVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch { repository.saveVehicle(vehicle) }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch { repository.deleteVehicle(vehicle) }
    }

    fun saveServiceItem(item: ServiceCatalogEntity) {
        viewModelScope.launch { repository.saveServiceItem(item) }
    }

    fun deleteServiceItem(item: ServiceCatalogEntity) {
        viewModelScope.launch { repository.deleteServiceItem(item) }
    }

    fun saveVoucher(voucher: VoucherEntity) {
        viewModelScope.launch { repository.saveVoucher(voucher) }
    }

    fun deleteVoucher(voucher: VoucherEntity) {
        viewModelScope.launch { repository.deleteVoucher(voucher) }
    }

    suspend fun validateVoucher(code: String, subtotalUzs: Long): VoucherValidationResult =
        repository.validateVoucher(code, subtotalUzs)

    fun createRepairOrder(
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
    ) {
        viewModelScope.launch {
            repository.createRepairOrder(
                clientId = clientId,
                vehicleId = vehicleId,
                employeeId = employeeId,
                status = status,
                mileageAtVisit = mileageAtVisit,
                voucherCode = voucherCode,
                discountUzs = discountUzs,
                notes = notes,
                services = services,
                parts = parts
            )
        }
    }

    fun appendItemsToOrder(
        orderId: Long,
        newServices: List<OrderServiceLineEntity>,
        newParts: List<OrderPartLineEntity>
    ) {
        viewModelScope.launch {
            repository.appendItemsToOrder(orderId, newServices, newParts)
        }
    }

    fun updateOrderStatus(orderId: Long, status: String) {
        viewModelScope.launch { repository.updateOrderStatus(orderId, status) }
    }

    fun deleteRepairOrder(orderFull: RepairOrderFull) {
        viewModelScope.launch { repository.deleteRepairOrder(orderFull.order) }
    }

    fun createInspection(
        clientId: Long,
        vehicleId: Long,
        employeeId: Long?,
        mileageKm: Int,
        recommendation: String,
        checks: List<InspectionCheckEntity>,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.createInspection(
                clientId = clientId,
                vehicleId = vehicleId,
                employeeId = employeeId,
                mileageKm = mileageKm,
                recommendation = recommendation,
                checks = checks
            )
            onCreated(id)
        }
    }

    fun markInspectionSent(inspectionId: Long) {
        viewModelScope.launch { repository.markInspectionSent(inspectionId) }
    }

    fun deleteInspection(inspectionFull: InspectionFull) {
        viewModelScope.launch { repository.deleteInspection(inspectionFull.inspection) }
    }
}
