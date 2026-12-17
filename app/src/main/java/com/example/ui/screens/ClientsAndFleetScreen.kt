package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ClientEntity
import com.example.data.local.ClientType
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.OrderStatus
import com.example.data.local.RepairOrderFull
import com.example.data.local.VehicleEntity
import com.example.ui.AvtoServisViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LicensePlateBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelBluePrimary
import com.example.ui.theme.WorkshopEmerald
import com.example.util.formatDateTime
import com.example.util.formatUzs

private enum class ClientFilter(val label: String) {
    ALL("Hammasi"),
    ENTERPRISES("Davlat korxonalari"),
    INDIVIDUALS("Jismoniy shaxslar"),
    RETURNING("Qaytgan mijozlar")
}

@Composable
fun ClientsAndFleetScreen(
    viewModel: AvtoServisViewModel,
    onStartOrderForVehicle: (clientId: Long, vehicleId: Long) -> Unit,
    onStartInspectionForVehicle: (clientId: Long, vehicleId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val clients by viewModel.clientsWithDetails.collectAsStateWithLifecycle()
    var selectedClientId by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ClientFilter.ALL) }
    var showClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }

    val selectedClient = remember(clients, selectedClientId) {
        clients.firstOrNull { it.client.id == selectedClientId }
    }

    if (selectedClient != null) {
        BackHandler { selectedClientId = null }
        ClientDetailScreen(
            clientDetails = selectedClient,
            viewModel = viewModel,
            onBack = { selectedClientId = null },
            onEditClient = {
                editingClient = selectedClient.client
                showClientDialog = true
            },
            onDeleteClient = {
                viewModel.deleteClient(selectedClient.client)
                selectedClientId = null
            },
            onStartOrderForVehicle = onStartOrderForVehicle,
            onStartInspectionForVehicle = onStartInspectionForVehicle,
            modifier = modifier
        )
    } else {
        val filtered = remember(clients, searchQuery, filter) {
            val q = searchQuery.trim().lowercase()
            clients.filter { item ->
                val matchesFilter = when (filter) {
                    ClientFilter.ALL -> true
                    ClientFilter.ENTERPRISES -> item.client.clientType == ClientType.STATE_ENTERPRISE
                    ClientFilter.INDIVIDUALS -> item.client.clientType == ClientType.INDIVIDUAL
                    ClientFilter.RETURNING -> item.isReturningClient
                }
                val matchesQuery = q.isEmpty() ||
                    item.client.name.lowercase().contains(q) ||
                    item.client.inn.lowercase().contains(q) ||
                    item.client.phone.lowercase().contains(q) ||
                    item.vehicles.any {
                        it.plateNumber.lowercase().contains(q) ||
                            it.brandModel.lowercase().contains(q)
                    }
                matchesFilter && matchesQuery
            }
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editingClient = null
                        showClientDialog = true
                    },
                    containerColor = SteelBluePrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_client_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Mijoz yoki korxona qo‘shish")
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Korxona nomi, STIR, telefon yoki davlat raqami...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClientFilter.entries.forEach { option ->
                            FilterChip(
                                selected = filter == option,
                                onClick = { filter = option },
                                label = { Text(option.label) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            EmptyStateCard(
                                title = "Korxona va mijozlar topilmadi",
                                subtitle = "Davlat korxonasi yoki jismoniy shaxsni qo‘shing, so‘ng ularning avtomobillarini ro‘yxatga oling.",
                                actionLabel = "+ Korxona / Mijoz qo‘shish",
                                testTag = "empty_add_client_btn",
                                onAction = {
                                    editingClient = null
                                    showClientDialog = true
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.client.id }) { item ->
                            ClientListCard(
                                item = item,
                                onClick = { selectedClientId = item.client.id }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClientDialog) {
        ClientEditorDialog(
            initial = editingClient,
            onDismiss = { showClientDialog = false },
            onSave = { saved ->
                viewModel.saveClient(saved)
                showClientDialog = false
            }
        )
    }
}

@Composable
private fun ClientListCard(
    item: ClientWithVehiclesAndOrders,
    onClick: () -> Unit
) {
    val isEnterprise = item.client.clientType == ClientType.STATE_ENTERPRISE
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("client_card_${item.client.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isEnterprise) Icons.Default.AccountBalance else Icons.Default.Person,
                    contentDescription = null,
                    tint = if (isEnterprise) SignalAmber else SteelBluePrimary,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.client.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildList {
                        add(if (isEnterprise) "Davlat korxonasi" else "Jismoniy shaxs")
                        if (item.client.inn.isNotBlank()) add("STIR: ${item.client.inn}")
                        if (item.client.contractNumber.isNotBlank()) add("Shartnoma: ${item.client.contractNumber}")
                    }.joinToString(" • ")
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                StatusPill(
                    text = "${item.vehicles.size} ta avtomobil",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                StatusPill(
                    text = "${item.visitCount} marta kelgan",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.isReturningClient) {
                    StatusPill(
                        text = "Qaytgan mijoz",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            if (item.vehicles.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    item.vehicles.take(4).forEach { vehicle ->
                        LicensePlateBadge(plateNumber = vehicle.plateNumber)
                    }
                    if (item.vehicles.size > 4) {
                        StatusPill(
                            text = "+${item.vehicles.size - 4}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClientDetailScreen(
    clientDetails: ClientWithVehiclesAndOrders,
    viewModel: AvtoServisViewModel,
    onBack: () -> Unit,
    onEditClient: () -> Unit,
    onDeleteClient: () -> Unit,
    onStartOrderForVehicle: (clientId: Long, vehicleId: Long) -> Unit,
    onStartInspectionForVehicle: (clientId: Long, vehicleId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val clientOrders by viewModel.observeOrdersForClient(clientDetails.client.id)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var showVehicleDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = clientDetails.client.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(onClick = onEditClient) {
                        Icon(Icons.Default.Edit, contentDescription = "Tahrirlash")
                    }
                    IconButton(onClick = onDeleteClient) {
                        Icon(Icons.Default.Delete, contentDescription = "O‘chirish")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingVehicle = null
                    showVehicleDialog = true
                },
                containerColor = SteelBluePrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_vehicle_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Avtomobil qo‘shish")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Enterprise / Client Summary Card
            item {
                val c = clientDetails.client
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (c.clientType == ClientType.STATE_ENTERPRISE) "Davlat korxonasi" else "Jismoniy shaxs",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (clientDetails.isReturningClient) {
                                StatusPill(
                                    text = "Qaytgan mijoz (${clientDetails.visitCount}x)",
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            } else {
                                StatusPill(
                                    text = "Tashriflar: ${clientDetails.visitCount}",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (c.inn.isNotBlank() || c.contractNumber.isNotBlank()) {
                            Text(
                                text = "STIR: ${c.inn.ifBlank { "-" }}  |  Shartnoma: ${c.contractNumber.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (c.contactPerson.isNotBlank()) {
                            Text("Mas’ul shaxs: ${c.contactPerson}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (c.phone.isNotBlank() || c.telegramHandle.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = listOf(c.phone, c.telegramHandle).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        val totalSpend = clientOrders.sumOf { it.totalUzs }
                        Text(
                            text = "Jami buyurtmalar qiymati: ${formatUzs(totalSpend)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = WorkshopEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ro‘yxatdagi avtomobillar (${clientDetails.vehicles.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalButton(
                        onClick = {
                            editingVehicle = null
                            showVehicleDialog = true
                        },
                        modifier = Modifier.testTag("client_detail_add_vehicle_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mashina")
                    }
                }
            }

            if (clientDetails.vehicles.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Avtomobillar kiritilmagan",
                        subtitle = "Korxona yoki mijozga tegishli avtomobil davlat raqami va modelini qo‘shing.",
                        actionLabel = "+ Avtomobil qo‘shish",
                        testTag = "empty_add_vehicle_btn",
                        onAction = {
                            editingVehicle = null
                            showVehicleDialog = true
                        }
                    )
                }
            } else {
                items(clientDetails.vehicles, key = { it.id }) { vehicle ->
                    val vehicleOrders = remember(clientOrders, vehicle.id) {
                        clientOrders.filter { it.order.vehicleId == vehicle.id }
                    }
                    VehicleHistoryCard(
                        vehicle = vehicle,
                        orders = vehicleOrders,
                        onEdit = {
                            editingVehicle = vehicle
                            showVehicleDialog = true
                        },
                        onDelete = { viewModel.deleteVehicle(vehicle) },
                        onNewOrder = { onStartOrderForVehicle(clientDetails.client.id, vehicle.id) },
                        onNewInspection = { onStartInspectionForVehicle(clientDetails.client.id, vehicle.id) }
                    )
                }
            }
        }
    }

    if (showVehicleDialog) {
        VehicleEditorDialog(
            clientId = clientDetails.client.id,
            initial = editingVehicle,
            onDismiss = { showVehicleDialog = false },
            onSave = { saved ->
                viewModel.saveVehicle(saved)
                showVehicleDialog = false
            }
        )
    }
}

@Composable
private fun VehicleHistoryCard(
    vehicle: VehicleEntity,
    orders: List<RepairOrderFull>,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onNewOrder: () -> Unit,
    onNewInspection: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val allParts = remember(orders) { orders.flatMap { it.parts } }
    val allServices = remember(orders) { orders.flatMap { it.services } }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    LicensePlateBadge(plateNumber = vehicle.plateNumber)
                    Text(
                        text = "${vehicle.brandModel} (${vehicle.year})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${vehicle.fuelType} • Probeg: ${vehicle.mileageKm} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Mashinani tahrirlash", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Mashinani o‘chirish", modifier = Modifier.size(20.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = "${orders.size} ta tashrif",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusPill(
                    text = "${allServices.size} ta xizmat",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                StatusPill(
                    text = "${allParts.size} ta zapchast",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onNewOrder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vehicle_new_order_${vehicle.id}")
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Zapchast / Xizmat", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onNewInspection,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vehicle_inspection_${vehicle.id}")
                ) {
                    Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Texosmotr", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (orders.isNotEmpty()) {
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "O‘rnatilgan zapchast va xizmatlar tarixi",
                        style = MaterialTheme.typography.labelLarge,
                        color = SteelBluePrimary
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Tarixni ochish/yopish",
                        tint = SteelBluePrimary
                    )
                }

                if (expanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        orders.forEach { orderFull ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${orderFull.order.orderNumber} • ${formatDateTime(orderFull.order.createdAt)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = OrderStatus.labelUz(orderFull.order.status),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelBluePrimary
                                    )
                                }
                                orderFull.employee?.let { emp ->
                                    Text(
                                        text = "Usta: ${emp.fullName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                orderFull.services.forEach { s ->
                                    Text(
                                        text = "  • Xizmat: ${s.serviceName} (${s.quantity}x) — ${formatUzs(s.unitPriceUzs * s.quantity)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                orderFull.parts.forEach { p ->
                                    val warranty = if (p.warrantyMonths > 0) " • ${p.warrantyMonths} oy kafolat" else ""
                                    Text(
                                        text = "  • Zapchast: ${p.partName} (${p.quantity}x) — ${formatUzs(p.unitPriceUzs * p.quantity)}$warranty",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}
