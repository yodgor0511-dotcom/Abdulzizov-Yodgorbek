package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ClientEntity
import com.example.data.local.ClientType
import com.example.data.local.VehicleEntity
import com.example.ui.components.SelectorDropdownField

@Composable
fun ClientEditorDialog(
    initial: ClientEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ClientEntity) -> Unit
) {
    var clientType by remember { mutableStateOf(initial?.clientType ?: ClientType.STATE_ENTERPRISE) }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var inn by remember { mutableStateOf(initial?.inn ?: "") }
    var contractNumber by remember { mutableStateOf(initial?.contractNumber ?: "") }
    var contactPerson by remember { mutableStateOf(initial?.contactPerson ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var telegramHandle by remember { mutableStateOf(initial?.telegramHandle ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Yangi mijoz / korxona" else "Tahrirlash"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = clientType == ClientType.STATE_ENTERPRISE,
                        onClick = { clientType = ClientType.STATE_ENTERPRISE },
                        label = { Text("Davlat korxonasi") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = clientType == ClientType.INDIVIDUAL,
                        onClick = { clientType = ClientType.INDIVIDUAL },
                        label = { Text("Jismoniy shaxs") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = {
                        Text(
                            if (clientType == ClientType.STATE_ENTERPRISE) "Korxona nomi *"
                            else "Mijoz F.I.Sh. *"
                        )
                    },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_name_input")
                )

                if (clientType == ClientType.STATE_ENTERPRISE) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = inn,
                            onValueChange = { inn = it },
                            label = { Text("STIR (INN)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = contractNumber,
                            onValueChange = { contractNumber = it },
                            label = { Text("Shartnoma №") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = contactPerson,
                        onValueChange = { contactPerson = it },
                        label = { Text("Mas’ul shaxs / Haydovchi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefon raqami") },
                    placeholder = { Text("+998 90 123 45 67") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_phone_input")
                )

                OutlinedTextField(
                    value = telegramHandle,
                    onValueChange = { telegramHandle = it },
                    label = { Text("Telegram (@username yoki raqam)") },
                    placeholder = { Text("@korxona_logistika") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Qo‘shimcha izoh") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        errorMsg = "Nomini kiritish majburiy"
                        return@TextButton
                    }
                    onSave(
                        ClientEntity(
                            id = initial?.id ?: 0L,
                            name = trimmedName,
                            clientType = clientType,
                            inn = inn.trim(),
                            contractNumber = contractNumber.trim(),
                            contactPerson = contactPerson.trim(),
                            phone = phone.trim(),
                            telegramHandle = telegramHandle.trim(),
                            notes = notes.trim(),
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("save_client_button")
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}

@Composable
fun VehicleEditorDialog(
    clientId: Long,
    initial: VehicleEntity? = null,
    onDismiss: () -> Unit,
    onSave: (VehicleEntity) -> Unit
) {
    var plateNumber by remember { mutableStateOf(initial?.plateNumber ?: "") }
    var brandModel by remember { mutableStateOf(initial?.brandModel ?: "") }
    var yearText by remember { mutableStateOf((initial?.year ?: 2023).toString()) }
    var mileageText by remember { mutableStateOf(if (initial != null && initial.mileageKm > 0) initial.mileageKm.toString() else "") }
    var vin by remember { mutableStateOf(initial?.vin ?: "") }
    var fuelType by remember { mutableStateOf(initial?.fuelType ?: "Benzin") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fuelOptions = listOf("Benzin", "Metan (CNG)", "Propan (LPG)", "Dizel", "Gibrid / Elektro")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Avtomobil qo‘shish" else "Avtomobilni tahrirlash") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = plateNumber,
                    onValueChange = { plateNumber = it.uppercase(); errorMsg = null },
                    label = { Text("Davlat raqami *") },
                    placeholder = { Text("01 123 AAA") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_plate_input")
                )

                OutlinedTextField(
                    value = brandModel,
                    onValueChange = { brandModel = it; errorMsg = null },
                    label = { Text("Marka va modeli *") },
                    placeholder = { Text("Chevrolet Cobalt / Isuzu NPR") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_model_input")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Yili") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mileageText,
                        onValueChange = { mileageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Probeg (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                SelectorDropdownField(
                    label = "Yoqilg‘i turi",
                    selectedText = fuelType,
                    items = fuelOptions,
                    itemLabel = { it },
                    onSelect = { fuelType = it }
                )

                OutlinedTextField(
                    value = vin,
                    onValueChange = { vin = it.uppercase() },
                    label = { Text("VIN / Kuzov raqami (ixtiyoriy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanPlate = plateNumber.trim().uppercase()
                    val cleanModel = brandModel.trim()
                    if (cleanPlate.isEmpty() || cleanModel.isEmpty()) {
                        errorMsg = "Davlat raqami va modelni kiriting"
                        return@TextButton
                    }
                    onSave(
                        VehicleEntity(
                            id = initial?.id ?: 0L,
                            clientId = clientId,
                            plateNumber = cleanPlate,
                            brandModel = cleanModel,
                            year = yearText.toIntOrNull() ?: 2023,
                            vin = vin.trim().uppercase(),
                            mileageKm = mileageText.toIntOrNull() ?: 0,
                            fuelType = fuelType,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("save_vehicle_button")
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}
