package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AvtoServisDao {

    // Employees
    @Query("SELECT * FROM employees ORDER BY isActive DESC, fullName ASC")
    fun observeEmployees(): Flow<List<EmployeeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity): Long

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Delete
    suspend fun deleteEmployee(employee: EmployeeEntity)

    // Clients & State Enterprises
    @Transaction
    @Query("SELECT * FROM clients ORDER BY createdAt DESC")
    fun observeClientsWithDetails(): Flow<List<ClientWithVehiclesAndOrders>>

    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun observeClients(): Flow<List<ClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    // Vehicles
    @Query("SELECT * FROM vehicles ORDER BY createdAt DESC")
    fun observeAllVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun observeVehiclesForClient(clientId: Long): Flow<List<VehicleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)

    // Service Price List Catalog
    @Query("SELECT * FROM service_catalog ORDER BY category ASC, name ASC")
    fun observeServiceCatalog(): Flow<List<ServiceCatalogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceItem(item: ServiceCatalogEntity): Long

    @Update
    suspend fun updateServiceItem(item: ServiceCatalogEntity)

    @Delete
    suspend fun deleteServiceItem(item: ServiceCatalogEntity)

    // Vouchers
    @Query("SELECT * FROM vouchers ORDER BY isActive DESC, createdAt DESC")
    fun observeVouchers(): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun findVoucherByCode(code: String): VoucherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: VoucherEntity): Long

    @Update
    suspend fun updateVoucher(voucher: VoucherEntity)

    @Delete
    suspend fun deleteVoucher(voucher: VoucherEntity)

    @Query("UPDATE vouchers SET usedCount = usedCount + 1 WHERE UPPER(code) = UPPER(:code)")
    suspend fun incrementVoucherUsage(code: String)

    // Repair Orders
    @Transaction
    @Query("SELECT * FROM repair_orders ORDER BY createdAt DESC")
    fun observeRepairOrdersFull(): Flow<List<RepairOrderFull>>

    @Transaction
    @Query("SELECT * FROM repair_orders WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun observeRepairOrdersForClient(clientId: Long): Flow<List<RepairOrderFull>>

    @Transaction
    @Query("SELECT * FROM repair_orders WHERE vehicleId = :vehicleId ORDER BY createdAt DESC")
    fun observeRepairOrdersForVehicle(vehicleId: Long): Flow<List<RepairOrderFull>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairOrder(order: RepairOrderEntity): Long

    @Update
    suspend fun updateRepairOrder(order: RepairOrderEntity)

    @Delete
    suspend fun deleteRepairOrder(order: RepairOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderServiceLines(lines: List<OrderServiceLineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderPartLines(lines: List<OrderPartLineEntity>)

    @Query("DELETE FROM order_service_lines WHERE orderId = :orderId")
    suspend fun deleteServiceLinesForOrder(orderId: Long)

    @Query("DELETE FROM order_part_lines WHERE orderId = :orderId")
    suspend fun deletePartLinesForOrder(orderId: Long)

    @Query("UPDATE repair_orders SET status = :status, completedAt = :completedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String, completedAt: Long?)

    @Query("UPDATE vehicles SET mileageKm = :mileage WHERE id = :vehicleId AND mileageKm < :mileage")
    suspend fun updateVehicleMileageIfGreater(vehicleId: Long, mileage: Int)

    // Inspections (Texosmotr)
    @Transaction
    @Query("SELECT * FROM inspections ORDER BY createdAt DESC")
    fun observeInspectionsFull(): Flow<List<InspectionFull>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspection(inspection: InspectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspectionChecks(checks: List<InspectionCheckEntity>)

    @Query("UPDATE inspections SET sentViaTelegram = 1 WHERE id = :inspectionId")
    suspend fun markInspectionSent(inspectionId: Long)

    @Delete
    suspend fun deleteInspection(inspection: InspectionEntity)
}
