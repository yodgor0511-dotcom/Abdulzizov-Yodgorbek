package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CheckStatus
import com.example.data.local.InspectionFull
import com.example.data.local.InspectionResult
import com.example.data.local.OrderStatus
import com.example.data.local.RepairOrderFull
import com.example.ui.AvtoServisViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LicensePlateBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.FaultCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelBluePrimary
import com.example.ui.theme.WorkshopEmerald
import com.example.util.buildInspectionTelegramReport
import com.example.util.buildOrderTelegramReport
import com.example.util.copyToClipboard
import com.example.util.formatDateTime
import com.example.util.formatUzs
import com.example.util.shareViaTelegram

@Composable
fun OrdersAndInspectionScreen(
    viewModel: AvtoServisViewModel,
    initialTab: Int = 0,
    pendingOrderVehicle: Pair<Long, Long>? = null,
    pendingInspectionVehicle: Pair<Long, Long>? = null,
    onConsumePendingActions: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val orders by viewModel.repairOrders.collectAsStateWithLifecycle()
    val inspections by viewModel.inspections.collectAsStateWithLifecycle()
    val clients by viewModel.clientsWithDetails.collectAsStateWithLifecycle()
    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val serviceCatalog by viewModel.serviceCatalog.collectAsStateWithLifecycle()
    val vouchers by viewModel.vouchers.collectAsStateWithLifecycle()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var statusFilter by remember { mutableStateOf("ALL") }

    var showOrderDialog by remember { mutableStateOf(false) }
    var prefillOrderIds by remember { mutableStateOf<Pair<Long?, Long?>>(null to null) }

    var showInspectionDialog by remember { mutableStateOf(false) }
    var prefillInspectionIds by remember { mutableStateOf<Pair<Long?, Long?>>(null to null) }

    var previewInspection by remember { mutableStateOf<InspectionFull?>(null) }

    LaunchedEffect(pendingOrderVehicle, pendingInspectionVehicle) {
        if (pendingOrderVehicle != null) {
            selectedTab = 0
            prefillOrderIds = pendingOrderVehicle
            showOrderDialog = true
            onConsumePendingActions()
        } else if (pendingInspectionVehicle != null) {
            selectedTab = 1
            prefillInspectionIds = pendingInspectionVehicle
            showInspectionDialog = true
            onConsumePendingActions()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        prefillOrderIds = null to null
                        showOrderDialog = true
                    } else {
                        prefillInspectionIds = null to null
                        showInspectionDialog = true
                    }
                },
                containerColor = SteelBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("orders_inspection_fab")
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = if (selectedTab == 0) "Yangi buyurtma" else "Yangi texosmotr"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tab_repair_orders")
                ) {
                    Text("Ta’mirlash (${orders.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tab_inspections")
                ) {
                    Text("Texosmotr (${inspections.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (selectedTab == 0) {
                val filterChips = listOf(
                    "ALL" to "Hammasi",
                    OrderStatus.ACCEPTED to "Qabul qilindi",
                    OrderStatus.IN_PROGRESS to "Ta’mirda",
                    OrderStatus.READY to "Tayyor",
                    OrderStatus.DELIVERED to "Topshirildi"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filterChips.forEach { (key, label) ->
                        FilterChip(
                            selected = statusFilter == key,
                            onClick = { statusFilter = key },
                            label = { Text(label) }
                        )
                    }
                }

                val filteredOrders = remember(orders, statusFilter) {
                    if (statusFilter == "ALL") orders
                    else orders.filter { it.order.status == statusFilter }
                }

                if (filteredOrders.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            EmptyStateCard(
                                title = "Ta’mirlash buyurtmalari yo‘q",
                                subtitle = "Mijoz yoki korxona avtomobili uchun xizmat turlari, zapchastlar va mas’ul ustani biriktiring.",
                                actionLabel = "+ Yangi buyurtma",
                                testTag = "empty_add_order_btn",
                                onAction = {
                                    prefillOrderIds = null to null
                                    showOrderDialog = true
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredOrders, key = { it.order.id }) { orderFull ->
                            RepairOrderCard(
                                orderFull = orderFull,
                                onAdvanceStatus = { nextStatus ->
                                    viewModel.updateOrderStatus(orderFull.order.id, nextStatus)
                                },
                                onSendTelegram = {
                                    val report = buildOrderTelegramReport(orderFull)
                                    shareViaTelegram(
                                        context,
                                        report,
                                        orderFull.client?.telegramHandle ?: ""
                                    )
                                },
                                onDelete = { viewModel.deleteRepairOrder(orderFull) }
                            )
                        }
                    }
                }
            } else {
                if (inspections.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            EmptyStateCard(
                                title = "Texosmotr xulosalari yo‘q",
                                subtitle = "Avtomobilni texosmotrdan o‘tkazing, aniqlangan nosozliklarni belgilang va mijozga Telegram orqali yuboring.",
                                actionLabel = "+ Texosmotr o‘tkazish",
                                testTag = "empty_add_inspection_btn",
                                onAction = {
                                    prefillInspectionIds = null to null
                                    showInspectionDialog = true
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(inspections, key = { it.inspection.id }) { insp ->
                            InspectionCard(
                                item = insp,
                                onPreview = { previewInspection = insp },
                                onSendTelegram = {
                                    val text = buildInspectionTelegramReport(insp)
                                    shareViaTelegram(
                                        context,
                                        text,
                                        insp.client?.telegramHandle ?: ""
                                    )
                                    viewModel.markInspectionSent(insp.inspection.id)
                                },
                                onDelete = { viewModel.deleteInspection(insp) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showOrderDialog) {
        OrderEditorDialog(
            clients = clients,
            employees = employees,
            serviceCatalog = serviceCatalog,
            vouchers = vouchers,
            initialClientId = prefillOrderIds.first,
            initialVehicleId = prefillOrderIds.second,
            onValidateVoucher = { code, subtotal -> viewModel.validateVoucher(code, subtotal) },
            onDismiss = { showOrderDialog = false },
            onSave = { clientId, vehicleId, employeeId, status, mileage, voucherCode, discountUzs, notes, services, parts ->
                viewModel.createRepairOrder(
                    clientId = clientId,
                    vehicleId = vehicleId,
                    employeeId = employeeId,
                    status = status,
                    mileageAtVisit = mileage,
                    voucherCode = voucherCode,
                    discountUzs = discountUzs,
                    notes = notes,
                    services = services,
                    parts = parts
                )
                showOrderDialog = false
            }
        )
    }

    if (showInspectionDialog) {
        InspectionEditorDialog(
            clients = clients,
            employees = employees,
            initialClientId = prefillInspectionIds.first,
            initialVehicleId = prefillInspectionIds.second,
            onDismiss = { showInspectionDialog = false },
            onSave = { clientId, vehicleId, employeeId, mileage, recommendation, checks, sendImmediately ->
                viewModel.createInspection(
                    clientId = clientId,
                    vehicleId = vehicleId,
                    employeeId = employeeId,
                    mileageKm = mileage,
                    recommendation = recommendation,
                    checks = checks,
                    onCreated = { createdId ->
                        if (sendImmediately) {
                            val clientObj = clients.firstOrNull { it.client.id == clientId }
                            val vehicleObj = clientObj?.vehicles?.firstOrNull { it.id == vehicleId }
                            val empObj = employees.firstOrNull { it.id == employeeId }
                            val tempFull = InspectionFull(
                                inspection = com.example.data.local.InspectionEntity(
                                    id = createdId,
                                    clientId = clientId,
                                    vehicleId = vehicleId,
                                    employeeId = employeeId,
                                    mileageKm = mileage,
                                    overallResult = when {
                                        checks.any { it.status == CheckStatus.FAULT } -> InspectionResult.CRITICAL_FAULTS
                                        checks.any { it.status == CheckStatus.WARNING } -> InspectionResult.MINOR_ISSUES
                                        else -> InspectionResult.PASSED
                                    },
                                    recommendation = recommendation
                                ),
                                client = clientObj?.client,
                                vehicle = vehicleObj,
                                employee = empObj,
                                checks = checks
                            )
                            shareViaTelegram(
                                context,
                                buildInspectionTelegramReport(tempFull),
                                clientObj?.client?.telegramHandle ?: ""
                            )
                            viewModel.markInspectionSent(createdId)
                        }
                    }
                )
                showInspectionDialog = false
            }
        )
    }

    previewInspection?.let { insp ->
        val reportText = remember(insp) { buildInspectionTelegramReport(insp) }
        AlertDialog(
            onDismissRequest = { previewInspection = null },
            title = { Text("Texosmotr hisoboti") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(reportText, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shareViaTelegram(context, reportText, insp.client?.telegramHandle ?: "")
                        viewModel.markInspectionSent(insp.inspection.id)
                        previewInspection = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0088CC),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Telegramga yuborish")
                }
            },
            dismissButton = {
                Row {
                    IconButton(onClick = { copyToClipboard(context, reportText) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Nusxalash")
                    }
                    TextButton(onClick = { previewInspection = null }) {
                        Text("Yopish")
                    }
                }
            }
        )
    }
}

@Composable
private fun RepairOrderCard(
    orderFull: RepairOrderFull,
    onAdvanceStatus: (String) -> Unit,
    onSendTelegram: () -> Unit,
    onDelete: () -> Unit
) {
    val nextStatus = when (orderFull.order.status) {
        OrderStatus.ACCEPTED -> OrderStatus.IN_PROGRESS
        OrderStatus.IN_PROGRESS -> OrderStatus.READY
        OrderStatus.READY -> OrderStatus.DELIVERED
        else -> null
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Column {
                    Text(
                        text = "${orderFull.order.orderNumber} • ${formatDateTime(orderFull.order.createdAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = orderFull.client?.name ?: "Noma’lum mijoz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (bg, fg) = when (orderFull.order.status) {
                        OrderStatus.DELIVERED, OrderStatus.READY ->
                            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                        OrderStatus.IN_PROGRESS ->
                            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                        else ->
                            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                    }
                    StatusPill(OrderStatus.labelUz(orderFull.order.status), bg, fg)
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                orderFull.vehicle?.let { v ->
                    LicensePlateBadge(plateNumber = v.plateNumber)
                    Text(
                        text = v.brandModel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            orderFull.employee?.let { emp ->
                Text(
                    text = "Usta: ${emp.fullName} (${emp.specialty})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (orderFull.services.isNotEmpty()) {
                Text(
                    text = "Xizmatlar: ${orderFull.services.joinToString { it.serviceName }}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (orderFull.parts.isNotEmpty()) {
                Text(
                    text = "Zapchastlar: ${orderFull.parts.joinToString { "${it.partName} (${it.quantity}x)" }}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (orderFull.order.discountUzs > 0) {
                        Text(
                            text = "Vaucher (${orderFull.order.voucherCode}): -${formatUzs(orderFull.order.discountUzs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WorkshopEmerald
                        )
                    }
                    Text(
                        text = formatUzs(orderFull.totalUzs),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SteelBluePrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = onSendTelegram) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Telegram", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Telegram")
                    }
                    if (nextStatus != null) {
                        Button(onClick = { onAdvanceStatus(nextStatus) }) {
                            Text(OrderStatus.labelUz(nextStatus), maxLines = 1)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectionCard(
    item: InspectionFull,
    onPreview: () -> Unit,
    onSendTelegram: () -> Unit,
    onDelete: () -> Unit
) {
    val (resBg, resFg) = when (item.inspection.overallResult) {
        InspectionResult.CRITICAL_FAULTS -> FaultCrimson.copy(alpha = 0.15f) to FaultCrimson
        InspectionResult.MINOR_ISSUES -> SignalAmber.copy(alpha = 0.18f) to SignalAmber
        else -> WorkshopEmerald.copy(alpha = 0.16f) to WorkshopEmerald
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatDateTime(item.inspection.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = item.client?.name ?: "Mijoz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = InspectionResult.labelUz(item.inspection.overallResult),
                        containerColor = resBg,
                        contentColor = resFg
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item.vehicle?.let { v ->
                    LicensePlateBadge(plateNumber = v.plateNumber)
                    Text(v.brandModel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
            }

            val problemChecks = item.checks.filter { it.status != CheckStatus.OK }
            if (problemChecks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    problemChecks.take(4).forEach { chk ->
                        val prefix = if (chk.status == CheckStatus.FAULT) "[NOSOZ]" else "[DIQQAT]"
                        val color = if (chk.status == CheckStatus.FAULT) FaultCrimson else SignalAmber
                        Text(
                            text = "$prefix ${chk.itemName}${if (chk.note.isNotBlank()) " — ${chk.note}" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = color,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (problemChecks.size > 4) {
                        Text(
                            text = "+ yana ${problemChecks.size - 4} ta kamchilik...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    text = "Barcha ${item.checks.size} ta tekshiruv bandi soz holatda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopEmerald
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = if (item.inspection.sentViaTelegram) "Telegramga yuborilgan" else "Yuborilmagan",
                    containerColor = if (item.inspection.sentViaTelegram)
                        MaterialTheme.colorScheme.tertiaryContainer
                    else
                        MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (item.inspection.sentViaTelegram)
                        MaterialTheme.colorScheme.onTertiaryContainer
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onPreview) {
                        Text("Ko‘rish")
                    }
                    Button(
                        onClick = onSendTelegram,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0088CC),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("send_inspection_telegram_${item.inspection.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Telegram")
                    }
                }
            }
        }
    }
}
