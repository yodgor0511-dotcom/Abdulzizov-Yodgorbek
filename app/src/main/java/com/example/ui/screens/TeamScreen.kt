package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.EmployeeEntity
import com.example.data.local.EmployeeStats
import com.example.data.local.OrderStatus
import com.example.ui.AvtoServisViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LicensePlateBadge
import com.example.ui.components.SelectorDropdownField
import com.example.ui.components.StatusPill
import com.example.ui.theme.SteelBluePrimary
import com.example.ui.theme.WorkshopEmerald
import com.example.util.buildWorkshopTeamSummary
import com.example.util.formatDateTime
import com.example.util.formatUzs
import com.example.util.shareViaTelegram

private val mechanicSpecialties = listOf(
    "Motorist",
    "Xodovoychi",
    "Avtoelektrik",
    "Diagnost",
    "Moy va filtr ustasi",
    "Tormoz va rul ustasi",
    "Kuzovchi / Bo‘yoqchi",
    "Texosmotr mutaxassisi"
)

@Composable
fun TeamScreen(
    viewModel: AvtoServisViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val employeeStats by viewModel.employeeStats.collectAsStateWithLifecycle()
    val repairOrders by viewModel.repairOrders.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val clients by viewModel.clientsWithDetails.collectAsStateWithLifecycle()

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var selectedEmployeeForDetail by remember { mutableStateOf<EmployeeStats?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEmployee = null
                    showEditorDialog = true
                },
                containerColor = SteelBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_employee_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Xodim qo‘shish")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Jamoa va ustalar samaradorligi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Har bir xodim nechta avtomobil ta’mirlaganini, faol ishlarini va tushumini real vaqtda kuzating.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                val summary = buildWorkshopTeamSummary(analytics, employeeStats, clients)
                                shareViaTelegram(context, summary)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Jamoa hisobotini Telegramga yuborish")
                        }
                    }
                }
            }

            if (employeeStats.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Ustalar va xodimlar qo‘shilmagan",
                        subtitle = "Avtoservis jamoasini kiriting va har bir buyurtmaga mas’ul ustani biriktiring.",
                        actionLabel = "+ Xodim qo‘shish",
                        testTag = "empty_add_employee_btn",
                        onAction = {
                            editingEmployee = null
                            showEditorDialog = true
                        }
                    )
                }
            } else {
                items(employeeStats, key = { it.employee.id }) { stat ->
                    EmployeeStatCard(
                        stat = stat,
                        onClick = { selectedEmployeeForDetail = stat },
                        onToggleActive = { active ->
                            viewModel.saveEmployee(stat.employee.copy(isActive = active))
                        },
                        onEdit = {
                            editingEmployee = stat.employee
                            showEditorDialog = true
                        },
                        onDelete = { viewModel.deleteEmployee(stat.employee) }
                    )
                }
            }
        }
    }

    if (showEditorDialog) {
        EmployeeEditorDialog(
            initial = editingEmployee,
            onDismiss = { showEditorDialog = false },
            onSave = { saved ->
                viewModel.saveEmployee(saved)
                showEditorDialog = false
            }
        )
    }

    selectedEmployeeForDetail?.let { stat ->
        val empOrders = remember(repairOrders, stat.employee.id) {
            repairOrders.filter { it.order.employeeId == stat.employee.id }
        }
        AlertDialog(
            onDismissRequest = { selectedEmployeeForDetail = null },
            title = { Text("${stat.employee.fullName} — Ta’mirlar tarixi") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${stat.employee.specialty} • Ta’mirlagan: ${stat.completedCarsCount} ta (${stat.distinctVehiclesRepaired} xil mashina)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SteelBluePrimary
                    )
                    HorizontalDivider()
                    if (empOrders.isEmpty()) {
                        Text(
                            text = "Bu xodimga hali buyurtmalar biriktirilmagan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        empOrders.forEach { orderFull ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    orderFull.vehicle?.let { v ->
                                        LicensePlateBadge(plateNumber = v.plateNumber)
                                    }
                                    StatusPill(
                                        text = OrderStatus.labelUz(orderFull.order.status),
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = "${orderFull.vehicle?.brandModel ?: "Avto"} • ${orderFull.client?.name ?: "Mijoz"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${formatDateTime(orderFull.order.createdAt)} • ${formatUzs(orderFull.totalUzs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedEmployeeForDetail = null }) {
                    Text("Yopish")
                }
            }
        )
    }
}

@Composable
private fun EmployeeStatCard(
    stat: EmployeeStats,
    onClick: () -> Unit,
    onToggleActive: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Engineering,
                        contentDescription = null,
                        tint = SteelBluePrimary,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = stat.employee.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = listOf(stat.employee.specialty, stat.employee.phone)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = stat.employee.isActive, onCheckedChange = onToggleActive)
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Tahrirlash", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "Ta’mirlagan: ${stat.completedCarsCount} ta",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                StatusPill(
                    text = "Jarayonda: ${stat.inProgressCarsCount} ta",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp), tint = SteelBluePrimary)
                    Text(
                        text = "${stat.distinctVehiclesRepaired} xil avtomobil",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatUzs(stat.totalRevenueUzs),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = WorkshopEmerald
                )
            }
        }
    }
}

@Composable
private fun EmployeeEditorDialog(
    initial: EmployeeEntity? = null,
    onDismiss: () -> Unit,
    onSave: (EmployeeEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var specialty by remember { mutableStateOf(initial?.specialty ?: mechanicSpecialties.first()) }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Yangi xodim qo‘shish" else "Xodimni tahrirlash") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMsg = null },
                    label = { Text("Xodim F.I.Sh. *") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("employee_name_input")
                )
                SelectorDropdownField(
                    label = "Mutaxassisligi",
                    selectedText = specialty,
                    items = mechanicSpecialties,
                    itemLabel = { it },
                    onSelect = { specialty = it }
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefon raqami") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val clean = fullName.trim()
                    if (clean.isEmpty()) {
                        errorMsg = "Xodim ismini kiriting"
                        return@TextButton
                    }
                    onSave(
                        EmployeeEntity(
                            id = initial?.id ?: 0L,
                            fullName = clean,
                            specialty = specialty,
                            phone = phone.trim(),
                            isActive = initial?.isActive ?: true,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("save_employee_button")
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}
