package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.CheckStatus
import com.example.data.local.ClientType
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.DiscountType
import com.example.data.local.EmployeeStats
import com.example.data.local.InspectionFull
import com.example.data.local.InspectionResult
import com.example.data.local.OrderStatus
import com.example.data.local.RepairOrderFull
import com.example.data.local.VoucherEntity
import com.example.data.local.WorkshopAnalytics
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val uzsFormat = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US).apply {
    groupingSeparator = ' '
})

private val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
private val dateOnlyFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

fun formatUzs(amount: Long): String = "${uzsFormat.format(amount)} so‘m"

fun formatDateTime(millis: Long): String = dateTimeFormat.format(Date(millis))

fun formatDate(millis: Long): String = dateOnlyFormat.format(Date(millis))

fun buildInspectionTelegramReport(item: InspectionFull): String {
    val sb = StringBuilder()
    sb.appendLine("AVTOSERVIS PRO — TEXOSMOTR XULOSASI")
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine("Sana: ${formatDateTime(item.inspection.createdAt)}")
    item.client?.let { c ->
        val label = if (c.clientType == ClientType.STATE_ENTERPRISE) "Korxona" else "Mijoz"
        sb.appendLine("$label: ${c.name}")
        if (c.contactPerson.isNotBlank()) sb.appendLine("Mas’ul: ${c.contactPerson}")
    }
    item.vehicle?.let { v ->
        sb.appendLine("Avtomobil: ${v.brandModel} (${v.year})")
        sb.appendLine("Davlat raqami: ${v.plateNumber}")
    }
    if (item.inspection.mileageKm > 0) {
        sb.appendLine("Probeg: ${uzsFormat.format(item.inspection.mileageKm.toLong())} km")
    }
    item.employee?.let { e ->
        sb.appendLine("Texnik mutaxassis: ${e.fullName} (${e.specialty})")
    }
    sb.appendLine("Umumiy holat: ${InspectionResult.labelUz(item.inspection.overallResult)}")
    sb.appendLine()

    val faults = item.checks.filter { it.status == CheckStatus.FAULT }
    val warnings = item.checks.filter { it.status == CheckStatus.WARNING }
    val okCount = item.checks.count { it.status == CheckStatus.OK }

    if (faults.isNotEmpty()) {
        sb.appendLine("ANIQLANGAN NOSOZLIKLAR (${faults.size}):")
        faults.forEachIndexed { idx, check ->
            sb.append("${idx + 1}. [NOSOZ] ${check.systemGroup} — ${check.itemName}")
            if (check.estimatedCostUzs > 0) sb.append(" (~${formatUzs(check.estimatedCostUzs)})")
            sb.appendLine()
            if (check.note.isNotBlank()) sb.appendLine("   Izoh: ${check.note}")
        }
        sb.appendLine()
    }

    if (warnings.isNotEmpty()) {
        sb.appendLine("E’TIBOR TALAB QILADIGAN JOYLAR (${warnings.size}):")
        warnings.forEachIndexed { idx, check ->
            sb.append("${idx + 1}. [DIQQAT] ${check.systemGroup} — ${check.itemName}")
            if (check.estimatedCostUzs > 0) sb.append(" (~${formatUzs(check.estimatedCostUzs)})")
            sb.appendLine()
            if (check.note.isNotBlank()) sb.appendLine("   Izoh: ${check.note}")
        }
        sb.appendLine()
    }

    if (faults.isEmpty() && warnings.isEmpty()) {
        sb.appendLine("Barcha tekshirilgan $okCount ta tizim soz holatda.")
        sb.appendLine()
    } else {
        sb.appendLine("Soz tizimlar soni: $okCount ta")
        if (item.estimatedRepairTotalUzs > 0) {
            sb.appendLine("Taxminiy ta’mirlash qiymati: ${formatUzs(item.estimatedRepairTotalUzs)}")
        }
        sb.appendLine()
    }

    if (item.inspection.recommendation.isNotBlank()) {
        sb.appendLine("Usta tavsiyasi: ${item.inspection.recommendation}")
    }
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
    sb.append("AvtoServis Pro xizmat markazi")
    return sb.toString()
}

fun buildOrderTelegramReport(orderFull: RepairOrderFull): String {
    val sb = StringBuilder()
    sb.appendLine("AVTOSERVIS PRO — BUYURTMA ${orderFull.order.orderNumber}")
    sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
    sb.appendLine("Holati: ${OrderStatus.labelUz(orderFull.order.status)}")
    sb.appendLine("Sana: ${formatDateTime(orderFull.order.createdAt)}")
    orderFull.client?.let { c ->
        val label = if (c.clientType == ClientType.STATE_ENTERPRISE) "Korxona" else "Mijoz"
        sb.appendLine("$label: ${c.name}")
        if (c.contractNumber.isNotBlank()) sb.appendLine("Shartnoma: ${c.contractNumber}")
    }
    orderFull.vehicle?.let { v ->
        sb.appendLine("Avtomobil: ${v.brandModel} — ${v.plateNumber}")
    }
    orderFull.employee?.let { e ->
        sb.appendLine("Mas’ul usta: ${e.fullName}")
    }
    if (orderFull.services.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("Bajarilgan xizmatlar:")
        orderFull.services.forEach { s ->
            sb.appendLine("• ${s.serviceName} (${s.quantity} x ${formatUzs(s.unitPriceUzs)})")
        }
    }
    if (orderFull.parts.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("Qo‘yilgan zapchastlar:")
        orderFull.parts.forEach { p ->
            val codePart = if (p.partCode.isNotBlank()) " [${p.partCode}]" else ""
            sb.appendLine("• ${p.partName}$codePart (${p.quantity} x ${formatUzs(p.unitPriceUzs)})")
        }
    }
    sb.appendLine()
    sb.appendLine("Jami hisob: ${formatUzs(orderFull.subtotalUzs)}")
    if (orderFull.order.discountUzs > 0) {
        sb.appendLine("Vaucher chegirmasi (${orderFull.order.voucherCode}): -${formatUzs(orderFull.order.discountUzs)}")
    }
    sb.appendLine("To‘lovga: ${formatUzs(orderFull.totalUzs)}")
    return sb.toString()
}

fun buildVoucherTelegramText(voucher: VoucherEntity): String {
    val discountLabel = if (voucher.discountType == DiscountType.PERCENT) {
        "${voucher.discountValue}% chegirma"
    } else {
        "${formatUzs(voucher.discountValue)} chegirma"
    }
    return buildString {
        appendLine("AVTOSERVIS PRO — CHEGIRMA VAUCHERI")
        appendLine("Kod: ${voucher.code}")
        appendLine("Taklif: ${voucher.title}")
        appendLine("Chegirma: $discountLabel")
        if (voucher.minOrderUzs > 0) {
            appendLine("Minimal buyurtma: ${formatUzs(voucher.minOrderUzs)}")
        }
        appendLine("Amal qilish muddati: ${formatDate(voucher.expiresAt)} gacha")
    }
}

fun buildWorkshopTeamSummary(
    analytics: WorkshopAnalytics,
    employeeStats: List<EmployeeStats>,
    clients: List<ClientWithVehiclesAndOrders>
): String {
    return buildString {
        appendLine("AVTOSERVIS PRO — JAMOA VA MIJOZLAR HISOBOTI")
        appendLine("Sana: ${formatDateTime(System.currentTimeMillis())}")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("Kelgan mijozlar: ${analytics.totalVisitedClients} ta")
        appendLine("Qaytadan kelganlar: ${analytics.returningClientsCount} ta (${analytics.returningRatePercent}%)")
        appendLine("Davlat korxonalari: ${analytics.stateEnterprisesCount} ta")
        appendLine("Ro‘yxatdagi avtomobillar: ${analytics.totalVehiclesCount} ta")
        appendLine("Faol / Yakunlangan buyurtmalar: ${analytics.activeOrdersCount} / ${analytics.completedOrdersCount}")
        appendLine("Umumiy tushum: ${formatUzs(analytics.totalRevenueUzs)}")
        appendLine()
        if (employeeStats.isNotEmpty()) {
            appendLine("XODIMLAR NATIJALARI:")
            employeeStats.forEach { stat ->
                appendLine("• ${stat.employee.fullName} (${stat.employee.specialty}): ${stat.completedCarsCount} ta tamirlagan, ${stat.inProgressCarsCount} ta jarayonda")
            }
            appendLine()
        }
        val enterprises = clients.filter { it.client.clientType == ClientType.STATE_ENTERPRISE }
        if (enterprises.isNotEmpty()) {
            appendLine("DAVLAT KORXONALARI AVTOPARKI:")
            enterprises.forEach { item ->
                appendLine("• ${item.client.name}: ${item.vehicles.size} ta mashina, ${item.visitCount} ta tashrif")
            }
        }
    }
}

fun shareViaTelegram(
    context: Context,
    text: String,
    telegramHandle: String = ""
) {
    copyToClipboard(context, text)

    val telegramPackages = listOf(
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thunderdog.challegram"
    )
    val pm = context.packageManager
    val installedTelegramPkg = telegramPackages.firstOrNull { pkg ->
        runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
    }

    val cleanHandle = telegramHandle.trim()
    if (cleanHandle.isNotBlank() && installedTelegramPkg != null) {
        val targetUri = when {
            cleanHandle.startsWith("http") -> cleanHandle
            cleanHandle.startsWith("@") -> "https://t.me/${cleanHandle.removePrefix("@")}"
            cleanHandle.startsWith("+") || cleanHandle.all { it.isDigit() || it == ' ' || it == '-' } -> {
                val digits = cleanHandle.filter { it.isDigit() || it == '+' }
                "https://t.me/$digits"
            }
            else -> "https://t.me/$cleanHandle"
        }
        val chatIntent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUri)).apply {
            setPackage(installedTelegramPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val sendFallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage(installedTelegramPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        // Always launch ACTION_SEND to Telegram so the full report text is prefilled,
        // while notifying the user the text is also copied for quick paste into the client chat.
        try {
            context.startActivity(sendFallbackIntent)
            Toast.makeText(
                context,
                "Hisobot Telegramga uzatildi (buferga ham nusxalandi)",
                Toast.LENGTH_SHORT
            ).show()
            return
        } catch (_: Exception) {
            runCatching { context.startActivity(chatIntent); return }
        }
    }

    if (installedTelegramPkg != null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage(installedTelegramPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
            return
        } catch (_: Exception) {
            // Fall through to chooser
        }
    }

    val chooser = Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        },
        "Telegram orqali jo‘natish"
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(chooser)
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "Matn buferga nusxalandi. Telegramga joylab yuborishingiz mumkin.",
            Toast.LENGTH_LONG
        ).show()
    }
}

fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("AvtoServis Pro", text))
}
