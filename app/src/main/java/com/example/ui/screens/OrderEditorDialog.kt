package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.EmployeeEntity
import com.example.data.local.OrderPartLineEntity
import com.example.data.local.OrderServiceLineEntity
import com.example.data.local.OrderStatus
import com.example.data.local.ServiceCatalogEntity
import com.example.data.local.VoucherEntity
import com.example.data.repository.VoucherValidationResult
import com.example.ui.components.SelectorDropdownField
import com.example.ui.theme.WorkshopEmerald
import com.example.util.formatUzs
import kotlinx.coroutines.launch

@Composable
fun OrderEditorDialog(
    clients: List<ClientWithVehiclesAndOrders>,
    employees: List<EmployeeEntity>,
    serviceCatalog: List<ServiceCatalogEntity>,
    vouchers: List<VoucherEntity>,
    initialClientId: Long? = null,
    initialVehicleId: Long? = null,
    onValidateVoucher: suspend (String, Long) -> VoucherValidationResult,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedClientId by remember {
        mutableStateOf(initialClientId ?: clients.firstOrNull()?.client?.id)
    }
    val selectedClient = clients.firstOrNull { it.client.id == selectedClientId }
    val availableVehicles = selectedClient?.vehicles ?: emptyList()

    var selectedVehicleId by remember(selectedClientId) {
        mutableStateOf(
            if (initialVehicleId != null && availableVehicles.any { it.id == initialVehicleId }) {
                initialVehicleId
            } else {
                availableVehicles.firstOrNull()?.id
            }
        )
    }
    val selectedVehicle = availableVehicles.firstOrNull { it.id == selectedVehicleId }

    var selectedEmployeeId by remember { mutableStateOf(employees.firstOrNull { it.isActive }?.id) }
    val selectedEmployee = employees.firstOrNull { it.id == selectedEmployeeId }

    var status by remember { mutableStateOf(OrderStatus.IN_PROGRESS) }
    var mileageText by remember(selectedVehicleId) {
        mutableStateOf(
            selectedVehicle?.mileageKm?.takeIf { it > 0 }?.toString() ?: ""
        )
    }
    var notes by remember { mutableStateOf("") }

    val selectedServices = remember { mutableStateListOf<OrderServiceLineEntity>() }
    val selectedParts = remember { mutableStateListOf<OrderPartLineEntity>() }

    // Custom service inline state
    var showAddServiceSection by remember { mutableStateOf(false) }
    var customServiceName by remember { mutableStateOf("") }
    var customServicePrice by remember { mutableStateOf("") }

    // Part inline state
    var showAddPartSection by remember { mutableStateOf(false) }
    var partName by remember { mutableStateOf("") }
    var partCode by remember { mutableStateOf("") }
    var partQty by remember { mutableStateOf("1") }
    var partPrice by remember { mutableStateOf("") }
    var partWarranty by remember { mutableStateOf("") }

    // Voucher state
    var voucherCodeInput by remember { mutableStateOf("") }
    var appliedVoucherCode by remember { mutableStateOf("") }
    var appliedDiscountUzs by remember { mutableStateOf(0L) }
    var voucherFeedback by remember { mutableStateOf<String?>(null) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val subtotalUzs = selectedServices.sumOf { it.unitPriceUzs * it.quantity } +
        selectedParts.sumOf { it.unitPriceUzs * it.quantity }
    val finalTotalUzs = (subtotalUzs - appliedDiscountUzs).coerceAtLeast(0L)

    val statusOptions = listOf(
        OrderStatus.ACCEPTED,
        OrderStatus.IN_PROGRESS,
        OrderStatus.READY,
        OrderStatus.DELIVERED
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yangi ta’mirlash buyurtmasi") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectorDropdownField(
                    label = "Korxona yoki mijoz *",
                    selectedText = selectedClient?.client?.name ?: "Tanlang...",
                    items = clients,
                    itemLabel = { "${it.client.name} (${it.vehicles.size} ta mashina)" },
                    onSelect = {
                        selectedClientId = it.client.id
                        errorMessage = null
                    },
                    emptyText = "Avval Korxonalar bo‘limidan mijoz qo‘shing"
                )

                SelectorDropdownField(
                    label = "Avtomobil *",
                    selectedText = selectedVehicle?.let { "${it.plateNumber} — ${it.brandModel}" } ?: "Tanlang...",
                    items = availableVehicles,
                    itemLabel = { "${it.plateNumber} — ${it.brandModel}" },
                    onSelect = {
                        selectedVehicleId = it.id
                        errorMessage = null
                    },
                    emptyText = "Bu mijozda mashina yo‘q"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectorDropdownField(
                        label = "Mas’ul usta",
                        selectedText = selectedEmployee?.fullName ?: "Tanlanmagan",
                        items = employees.filter { it.isActive },
                        itemLabel = { "${it.fullName} (${it.specialty})" },
                        onSelect = { selectedEmployeeId = it.id },
                        emptyText = "Jamoa bo‘limidan xodim qo‘shing",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mileageText,
                        onValueChange = { mileageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Probeg (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }

                SelectorDropdownField(
                    label = "Buyurtma holati",
                    selectedText = OrderStatus.labelUz(status),
                    items = statusOptions,
                    itemLabel = { OrderStatus.labelUz(it) },
                    onSelect = { status = it }
                )

                HorizontalDivider()

                // Services from Price List or Custom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Xizmat turlari (${selectedServices.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showAddServiceSection = !showAddServiceSection }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showAddServiceSection) "Yopish" else "Xizmat qo‘shish")
                    }
                }

                if (showAddServiceSection) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (serviceCatalog.isNotEmpty()) {
                                SelectorDropdownField(
                                    label = "Prays-listdan tanlash",
                                    selectedText = "Xizmat tanlang...",
                                    items = serviceCatalog.filter { it.isActive },
                                    itemLabel = { "${it.name} — ${formatUzs(it.priceUzs)}" },
                                    onSelect = { item ->
                                        selectedServices.add(
                                            OrderServiceLineEntity(
                                                orderId = 0L,
                                                serviceName = item.name,
                                                category = item.category,
                                                unitPriceUzs = item.priceUzs,
                                                quantity = 1
                                            )
                                        )
                                        showAddServiceSection = false
                                    }
                                )
                            }
                            OutlinedTextField(
                                value = customServiceName,
                                onValueChange = { customServiceName = it },
                                label = { Text("Yoki qo‘lda xizmat nomi") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customServicePrice,
                                    onValueChange = { customServicePrice = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Narxi (so‘m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalButton(
                                    onClick = {
                                        val sName = customServiceName.trim()
                                        val sPrice = customServicePrice.toLongOrNull() ?: 0L
                                        if (sName.isNotEmpty()) {
                                            selectedServices.add(
                                                OrderServiceLineEntity(
                                                    orderId = 0L,
                                                    serviceName = sName,
                                                    category = "Boshqa",
                                                    unitPriceUzs = sPrice,
                                                    quantity = 1
                                                )
                                            )
                                            customServiceName = ""
                                            customServicePrice = ""
                                            showAddServiceSection = false
                                        }
                                    }
                                ) {
                                    Text("Qo‘shish")
                                }
                            }
                        }
                    }
                }

                selectedServices.forEachIndexed { index, line ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.serviceName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(formatUzs(line.unitPriceUzs), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { selectedServices.removeAt(index) }) {
                                Icon(Icons.Default.Close, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Installed Spare Parts (Zapchastlar)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Qo‘yilgan zapchastlar (${selectedParts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showAddPartSection = !showAddPartSection }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showAddPartSection) "Yopish" else "Zapchast qo‘shish")
                    }
                }

                if (showAddPartSection) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = partName,
                                onValueChange = { partName = it },
                                label = { Text("Zapchast nomi *") },
                                placeholder = { Text("Masalan: Moy filtri Mann") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = partCode,
                                    onValueChange = { partCode = it },
                                    label = { Text("Artikul / Brend") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = partWarranty,
                                    onValueChange = { partWarranty = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Kafolat (oy)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.7f)
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = partQty,
                                    onValueChange = { partQty = it.filter { ch -> ch.isDigit() }.ifEmpty { "1" } },
                                    label = { Text("Soni") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.55f)
                                )
                                OutlinedTextField(
                                    value = partPrice,
                                    onValueChange = { partPrice = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Dona narxi (so‘m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = {
                                    val pName = partName.trim()
                                    if (pName.isNotEmpty()) {
                                        selectedParts.add(
                                            OrderPartLineEntity(
                                                orderId = 0L,
                                                partName = pName,
                                                partCode = partCode.trim(),
                                                quantity = (partQty.toIntOrNull() ?: 1).coerceAtLeast(1),
                                                unitPriceUzs = partPrice.toLongOrNull() ?: 0L,
                                                warrantyMonths = partWarranty.toIntOrNull() ?: 0
                                            )
                                        )
                                        partName = ""
                                        partCode = ""
                                        partQty = "1"
                                        partPrice = ""
                                        partWarranty = ""
                                        showAddPartSection = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Zapchastni qo‘shish")
                            }
                        }
                    }
                }

                selectedParts.forEachIndexed { index, part ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${part.partName} (${part.quantity} dona)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(formatUzs(part.unitPriceUzs * part.quantity), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { selectedParts.removeAt(index) }) {
                                Icon(Icons.Default.Close, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Discount Voucher Section
                if (vouchers.any { it.isActive }) {
                    SelectorDropdownField(
                        label = "Faol vaucherlardan tanlash (ixtiyoriy)",
                        selectedText = appliedVoucherCode.ifBlank { "Tanlash..." },
                        items = vouchers.filter { it.isActive },
                        itemLabel = { "${it.code} — ${it.title}" },
                        onSelect = { v -> voucherCodeInput = v.code }
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = voucherCodeInput,
                        onValueChange = { voucherCodeInput = it.uppercase() },
                        label = { Text("Vaucher kodi") },
                        leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                when (val res = onValidateVoucher(voucherCodeInput, subtotalUzs)) {
                                    is VoucherValidationResult.Valid -> {
                                        appliedVoucherCode = res.voucher.code
                                        appliedDiscountUzs = res.discountUzs
                                        voucherFeedback = "Chegirma qo‘llandi: -${formatUzs(res.discountUzs)}"
                                    }
                                    is VoucherValidationResult.Invalid -> {
                                        appliedVoucherCode = ""
                                        appliedDiscountUzs = 0L
                                        voucherFeedback = res.reasonUz
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Qo‘llash")
                    }
                }
                voucherFeedback?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (appliedDiscountUzs > 0) WorkshopEmerald else MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Izoh") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Jami hisob: ${formatUzs(subtotalUzs)}", style = MaterialTheme.typography.bodySmall)
                        if (appliedDiscountUzs > 0) {
                            Text("Chegirma: -${formatUzs(appliedDiscountUzs)}", style = MaterialTheme.typography.bodySmall, color = WorkshopEmerald)
                        }
                        Text(
                            "Yakuniy summa: ${formatUzs(finalTotalUzs)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cId = selectedClientId
                    val vId = selectedVehicleId
                    if (cId == null || vId == null) {
                        errorMessage = "Mijoz va avtomobilni tanlash majburiy"
                        return@TextButton
                    }
                    onSave(
                        cId,
                        vId,
                        selectedEmployeeId,
                        status,
                        mileageText.toIntOrNull() ?: 0,
                        appliedVoucherCode,
                        appliedDiscountUzs,
                        notes,
                        selectedServices.toList(),
                        selectedParts.toList()
                    )
                },
                modifier = Modifier.testTag("save_order_button")
            ) {
                Text("Buyurtmani saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}
