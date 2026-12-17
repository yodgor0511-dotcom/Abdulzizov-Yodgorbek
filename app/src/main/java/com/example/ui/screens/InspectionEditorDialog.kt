package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CheckStatus
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.EmployeeEntity
import com.example.data.local.InspectionCheckEntity
import com.example.ui.components.SelectorDropdownField
import com.example.ui.theme.FaultCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.WorkshopEmerald

private data class DraftInspectionCheck(
    val systemGroup: String,
    val itemName: String,
    val status: String = CheckStatus.OK,
    val note: String = "",
    val estimatedCostText: String = ""
)

private val defaultInspectionChecklist = listOf(
    DraftInspectionCheck("Tormoz tizimi", "Old va orqa tormoz kolodkalari / disklari"),
    DraftInspectionCheck("Tormoz tizimi", "Qo‘l tormozi (ruchnik) va shlanglar"),
    DraftInspectionCheck("Rul boshqaruvi", "Rul reyka, tyaga va nakonechniklar"),
    DraftInspectionCheck("Osma (Xodovoy)", "Amortizatorlar, sharovoy va saylentbloklar"),
    DraftInspectionCheck("Shinalar", "Shina protektori va bosimi"),
    DraftInspectionCheck("Yoritish tizimi", "Bosh faralar, burilish va stop chiroqlari"),
    DraftInspectionCheck("Dvigatel", "Moy va antifriz sizishi (utechka)"),
    DraftInspectionCheck("Dvigatel", "Chiqindi gaz (CO2) va katalizator holati"),
    DraftInspectionCheck("Gaz / Yoqilg‘i", "Metan/Propan reduktor va quvurlar germetikligi"),
    DraftInspectionCheck("Elektronika", "Akkumulyator, generator va OBD xatolari"),
    DraftInspectionCheck("Kuzov va Oynalar", "Old oyna, oyna artgichlar va signal")
)

@Composable
fun InspectionEditorDialog(
    clients: List<ClientWithVehiclesAndOrders>,
    employees: List<EmployeeEntity>,
    initialClientId: Long? = null,
    initialVehicleId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (
        clientId: Long,
        vehicleId: Long,
        employeeId: Long?,
        mileageKm: Int,
        recommendation: String,
        checks: List<InspectionCheckEntity>,
        sendImmediately: Boolean
    ) -> Unit
) {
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

    var mileageText by remember(selectedVehicleId) {
        mutableStateOf(selectedVehicle?.mileageKm?.takeIf { it > 0 }?.toString() ?: "")
    }
    var recommendation by remember { mutableStateOf("") }

    val checks = remember {
        mutableStateListOf<DraftInspectionCheck>().apply { addAll(defaultInspectionChecklist) }
    }

    var customFaultGroup by remember { mutableStateOf("Boshqa") }
    var customFaultName by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Texosmotr — Nosozliklarni belgilash") },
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
                    itemLabel = { it.client.name },
                    onSelect = { selectedClientId = it.client.id; errorMsg = null },
                    emptyText = "Avval Korxonalar bo‘limidan mijoz qo‘shing"
                )

                SelectorDropdownField(
                    label = "Avtomobil *",
                    selectedText = selectedVehicle?.let { "${it.plateNumber} — ${it.brandModel}" } ?: "Tanlang...",
                    items = availableVehicles,
                    itemLabel = { "${it.plateNumber} — ${it.brandModel}" },
                    onSelect = { selectedVehicleId = it.id; errorMsg = null },
                    emptyText = "Avtomobil qo‘shilmagan"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectorDropdownField(
                        label = "Tekshiruvchi usta",
                        selectedText = selectedEmployee?.fullName ?: "Tanlanmagan",
                        items = employees.filter { it.isActive },
                        itemLabel = { it.fullName },
                        onSelect = { selectedEmployeeId = it.id },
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

                HorizontalDivider()

                Text(
                    text = "Tekshiruv ro‘yxati (nosozliklarni belgilang):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                checks.forEachIndexed { index, item ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(
                            1.dp,
                            when (item.status) {
                                CheckStatus.FAULT -> FaultCrimson.copy(alpha = 0.5f)
                                CheckStatus.WARNING -> SignalAmber.copy(alpha = 0.5f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.systemGroup,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = item.itemName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FilterChip(
                                    selected = item.status == CheckStatus.OK,
                                    onClick = { checks[index] = item.copy(status = CheckStatus.OK) },
                                    label = { Text("Soz") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WorkshopEmerald.copy(alpha = 0.18f),
                                        selectedLabelColor = WorkshopEmerald
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = item.status == CheckStatus.WARNING,
                                    onClick = { checks[index] = item.copy(status = CheckStatus.WARNING) },
                                    label = { Text("Diqqat") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SignalAmber.copy(alpha = 0.2f),
                                        selectedLabelColor = SignalAmber
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = item.status == CheckStatus.FAULT,
                                    onClick = { checks[index] = item.copy(status = CheckStatus.FAULT) },
                                    label = { Text("Nosoz") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FaultCrimson.copy(alpha = 0.18f),
                                        selectedLabelColor = FaultCrimson
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (item.status != CheckStatus.OK) {
                                OutlinedTextField(
                                    value = item.note,
                                    onValueChange = { checks[index] = item.copy(note = it) },
                                    label = { Text("Nosozlik izohi") },
                                    placeholder = { Text("Masalan: Old chap kolodka yemirilgan") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = item.estimatedCostText,
                                    onValueChange = {
                                        checks[index] = item.copy(
                                            estimatedCostText = it.filter { ch -> ch.isDigit() }
                                        )
                                    },
                                    label = { Text("Taxminiy ta’mir narxi (so‘m)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Add custom fault item
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customFaultName,
                        onValueChange = { customFaultName = it },
                        label = { Text("Qo‘shimcha nosozlik bandi") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            val clean = customFaultName.trim()
                            if (clean.isNotEmpty()) {
                                checks.add(
                                    DraftInspectionCheck(
                                        systemGroup = customFaultGroup,
                                        itemName = clean,
                                        status = CheckStatus.FAULT
                                    )
                                )
                                customFaultName = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Qo‘shish")
                    }
                }

                OutlinedTextField(
                    value = recommendation,
                    onValueChange = { recommendation = it },
                    label = { Text("Umumiy usta tavsiyasi") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        val cId = selectedClientId
                        val vId = selectedVehicleId
                        if (cId == null || vId == null) {
                            errorMsg = "Mijoz va avtomobilni tanlang"
                            return@Button
                        }
                        onSave(
                            cId,
                            vId,
                            selectedEmployeeId,
                            mileageText.toIntOrNull() ?: 0,
                            recommendation,
                            checks.map {
                                InspectionCheckEntity(
                                    inspectionId = 0L,
                                    systemGroup = it.systemGroup,
                                    itemName = it.itemName,
                                    status = it.status,
                                    note = it.note.trim(),
                                    estimatedCostUzs = it.estimatedCostText.toLongOrNull() ?: 0L
                                )
                            },
                            true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0088CC),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_and_send_telegram_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saqlash va Telegramga yuborish")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cId = selectedClientId
                    val vId = selectedVehicleId
                    if (cId == null || vId == null) {
                        errorMsg = "Mijoz va avtomobilni tanlang"
                        return@TextButton
                    }
                    onSave(
                        cId,
                        vId,
                        selectedEmployeeId,
                        mileageText.toIntOrNull() ?: 0,
                        recommendation,
                        checks.map {
                            InspectionCheckEntity(
                                inspectionId = 0L,
                                systemGroup = it.systemGroup,
                                itemName = it.itemName,
                                status = it.status,
                                note = it.note.trim(),
                                estimatedCostUzs = it.estimatedCostText.toLongOrNull() ?: 0L
                            )
                        },
                        false
                    )
                },
                modifier = Modifier.testTag("save_inspection_only_btn")
            ) {
                Text("Faqat saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}
