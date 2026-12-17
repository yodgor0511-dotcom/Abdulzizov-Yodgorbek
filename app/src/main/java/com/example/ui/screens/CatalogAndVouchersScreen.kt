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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DiscountType
import com.example.data.local.ServiceCatalogEntity
import com.example.data.local.VoucherEntity
import com.example.ui.AvtoServisViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SelectorDropdownField
import com.example.ui.components.StatusPill
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SteelBluePrimary
import com.example.ui.theme.WorkshopEmerald
import com.example.util.buildVoucherTelegramText
import com.example.util.formatDate
import com.example.util.formatUzs
import com.example.util.shareViaTelegram
import java.util.concurrent.TimeUnit

private val serviceCategories = listOf(
    "Moy va Filtrlar",
    "Dvigatel",
    "Xodovoy",
    "Tormoz tizimi",
    "Elektronika",
    "Texosmotr",
    "Kuzov",
    "Boshqa"
)

@Composable
fun CatalogAndVouchersScreen(
    viewModel: AvtoServisViewModel,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val services by viewModel.serviceCatalog.collectAsStateWithLifecycle()
    val vouchers by viewModel.vouchers.collectAsStateWithLifecycle()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Hammasi") }

    var showServiceDialog by remember { mutableStateOf(false) }
    var editingService by remember { mutableStateOf<ServiceCatalogEntity?>(null) }

    var showVoucherDialog by remember { mutableStateOf(false) }
    var editingVoucher by remember { mutableStateOf<VoucherEntity?>(null) }

    androidx.compose.material3.Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingService = null
                        showServiceDialog = true
                    } else {
                        editingVoucher = null
                        showVoucherDialog = true
                    }
                },
                containerColor = SteelBluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("catalog_vouchers_fab")
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = if (selectedTab == 0) "Xizmat qo‘shish" else "Vaucher yaratish"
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
                    modifier = Modifier.testTag("tab_price_list")
                ) {
                    Text("Prays-list (${services.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tab_vouchers")
                ) {
                    Text("Vaucherlar (${vouchers.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Xizmat turini qidirish...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == "Hammasi",
                            onClick = { selectedCategory = "Hammasi" },
                            label = { Text("Hammasi") }
                        )
                        serviceCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                val filteredServices = remember(services, searchQuery, selectedCategory) {
                    val q = searchQuery.trim().lowercase()
                    services.filter { item ->
                        (selectedCategory == "Hammasi" || item.category == selectedCategory) &&
                            (q.isEmpty() || item.name.lowercase().contains(q) || item.category.lowercase().contains(q))
                    }
                }

                if (filteredServices.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            EmptyStateCard(
                                title = "Prays-list bo‘sh",
                                subtitle = "Avtoservis xizmat turlari va narxlarini qo‘shing. Buyurtma ochishda ular darhol ro‘yxatda chiqadi.",
                                actionLabel = "+ Xizmat turi qo‘shish",
                                testTag = "empty_add_service_btn",
                                onAction = {
                                    editingService = null
                                    showServiceDialog = true
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredServices, key = { it.id }) { item ->
                            ServicePriceCard(
                                item = item,
                                onToggleActive = { active ->
                                    viewModel.saveServiceItem(item.copy(isActive = active))
                                },
                                onEdit = {
                                    editingService = item
                                    showServiceDialog = true
                                },
                                onDelete = { viewModel.deleteServiceItem(item) }
                            )
                        }
                    }
                }
            } else {
                if (vouchers.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            EmptyStateCard(
                                title = "Chegirmali vaucherlar yo‘q",
                                subtitle = "Doimiy mijozlar yoki korxonalar uchun chegirmali vaucher kodi yarating va Telegramda ulashing.",
                                actionLabel = "+ Vaucher yaratish",
                                testTag = "empty_add_voucher_btn",
                                onAction = {
                                    editingVoucher = null
                                    showVoucherDialog = true
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(vouchers, key = { it.id }) { voucher ->
                            VoucherCard(
                                voucher = voucher,
                                onToggleActive = { active ->
                                    viewModel.saveVoucher(voucher.copy(isActive = active))
                                },
                                onShareTelegram = {
                                    shareViaTelegram(context, buildVoucherTelegramText(voucher))
                                },
                                onDelete = { viewModel.deleteVoucher(voucher) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showServiceDialog) {
        ServiceEditorDialog(
            initial = editingService,
            onDismiss = { showServiceDialog = false },
            onSave = { saved ->
                viewModel.saveServiceItem(saved)
                showServiceDialog = false
            }
        )
    }

    if (showVoucherDialog) {
        VoucherEditorDialog(
            initial = editingVoucher,
            onDismiss = { showVoucherDialog = false },
            onSave = { saved ->
                viewModel.saveVoucher(saved)
                showVoucherDialog = false
            }
        )
    }
}

@Composable
private fun ServicePriceCard(
    item: ServiceCatalogEntity,
    onToggleActive: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StatusPill(
                    text = item.category,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatUzs(item.priceUzs),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = WorkshopEmerald
                    )
                    Text(
                        text = "~${item.estimatedMinutes} daq",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Switch(
                    checked = item.isActive,
                    onCheckedChange = onToggleActive
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Tahrirlash", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VoucherCard(
    voucher: VoucherEntity,
    onToggleActive: (Boolean) -> Unit,
    onShareTelegram: () -> Unit,
    onDelete: () -> Unit
) {
    val isExpired = voucher.expiresAt < System.currentTimeMillis()
    val discountLabel = if (voucher.discountType == DiscountType.PERCENT) {
        "${voucher.discountValue}% CHEGIRMA"
    } else {
        "${formatUzs(voucher.discountValue)} CHEGIRMA"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (voucher.isActive && !isExpired) SignalAmber else MaterialTheme.colorScheme.outlineVariant),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = SignalAmber,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = voucher.code,
                        fontFamily = SpaceGroteskFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = discountLabel,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "O‘chirish", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Text(
                text = voucher.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ishlatildi: ${voucher.usedCount} / ${voucher.maxUses}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isExpired) "Muddati tugagan" else "Muddati: ${formatDate(voucher.expiresAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (voucher.minOrderUzs > 0) {
                Text(
                    text = "Minimal buyurtma: ${formatUzs(voucher.minOrderUzs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(checked = voucher.isActive, onCheckedChange = onToggleActive)
                    Text(
                        text = if (voucher.isActive) "Faol" else "O‘chiq",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                OutlinedButton(onClick = onShareTelegram) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Telegramda ulashish")
                }
            }
        }
    }
}

@Composable
private fun ServiceEditorDialog(
    initial: ServiceCatalogEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ServiceCatalogEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: serviceCategories.first()) }
    var priceText by remember { mutableStateOf(initial?.priceUzs?.toString() ?: "") }
    var durationText by remember { mutableStateOf((initial?.estimatedMinutes ?: 30).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Yangi xizmat turi" else "Xizmatni tahrirlash") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Xizmat nomi *") },
                    placeholder = { Text("Masalan: Kompyuter diagnostikasi") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_name_input")
                )

                SelectorDropdownField(
                    label = "Yo‘nalish / Kategoriya",
                    selectedText = category,
                    items = serviceCategories,
                    itemLabel = { it },
                    onSelect = { category = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Narxi (so‘m) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("service_price_input")
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Vaqt (daq)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanName = name.trim()
                    val price = priceText.toLongOrNull()
                    if (cleanName.isEmpty() || price == null) {
                        errorMsg = "Xizmat nomi va narxini kiriting"
                        return@TextButton
                    }
                    onSave(
                        ServiceCatalogEntity(
                            id = initial?.id ?: 0L,
                            name = cleanName,
                            category = category,
                            priceUzs = price,
                            estimatedMinutes = durationText.toIntOrNull() ?: 30,
                            isActive = initial?.isActive ?: true
                        )
                    )
                },
                modifier = Modifier.testTag("save_service_button")
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}

@Composable
private fun VoucherEditorDialog(
    initial: VoucherEntity? = null,
    onDismiss: () -> Unit,
    onSave: (VoucherEntity) -> Unit
) {
    var code by remember {
        mutableStateOf(initial?.code ?: "AVTO${(100..999).random()}")
    }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var discountType by remember { mutableStateOf(initial?.discountType ?: DiscountType.PERCENT) }
    var discountValueText by remember { mutableStateOf(initial?.discountValue?.toString() ?: "10") }
    var minOrderText by remember { mutableStateOf(initial?.minOrderUzs?.takeIf { it > 0 }?.toString() ?: "") }
    var maxUsesText by remember { mutableStateOf((initial?.maxUses ?: 50).toString()) }
    var validityDays by remember { mutableStateOf(30L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val dayOptions = listOf(7L to "7 kun", 30L to "30 kun", 90L to "90 kun", 365L to "1 yil")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yangi chegirma vaucheri") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }; errorMsg = null },
                        label = { Text("Vaucher kodi *") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("voucher_code_input")
                    )
                    IconButton(onClick = { code = "SERVIS${(10..99).random()}" }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Kod yaratish")
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Nomi / Tavsifi *") },
                    placeholder = { Text("Masalan: Qaytgan mijozlar uchun chegirma") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voucher_title_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = discountType == DiscountType.PERCENT,
                        onClick = { discountType = DiscountType.PERCENT },
                        label = { Text("Foiz (%)") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = discountType == DiscountType.FIXED,
                        onClick = { discountType = DiscountType.FIXED },
                        label = { Text("So‘m") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountValueText,
                        onValueChange = { discountValueText = it.filter { ch -> ch.isDigit() } },
                        label = {
                            Text(if (discountType == DiscountType.PERCENT) "Chegirma (%) *" else "Chegirma (so‘m) *")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxUsesText,
                        onValueChange = { maxUsesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Limit (marta)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                OutlinedTextField(
                    value = minOrderText,
                    onValueChange = { minOrderText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Minimal buyurtma (so‘m, ixtiyoriy)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                SelectorDropdownField(
                    label = "Amal qilish muddati",
                    selectedText = dayOptions.firstOrNull { it.first == validityDays }?.second ?: "30 kun",
                    items = dayOptions,
                    itemLabel = { it.second },
                    onSelect = { validityDays = it.first }
                )

                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanCode = code.trim().uppercase()
                    val cleanTitle = title.trim()
                    val value = discountValueText.toLongOrNull()
                    if (cleanCode.isEmpty() || cleanTitle.isEmpty() || value == null || value <= 0L) {
                        errorMsg = "Kod, nom va chegirma qiymatini kiriting"
                        return@TextButton
                    }
                    onSave(
                        VoucherEntity(
                            id = initial?.id ?: 0L,
                            code = cleanCode,
                            title = cleanTitle,
                            discountType = discountType,
                            discountValue = value,
                            minOrderUzs = minOrderText.toLongOrNull() ?: 0L,
                            maxUses = (maxUsesText.toIntOrNull() ?: 50).coerceAtLeast(1),
                            usedCount = initial?.usedCount ?: 0,
                            expiresAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(validityDays),
                            isActive = initial?.isActive ?: true,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("save_voucher_button")
            ) {
                Text("Yaratish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Bekor qilish") }
        }
    )
}
