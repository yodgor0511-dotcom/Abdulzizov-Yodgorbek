package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ClientWithVehiclesAndOrders
import com.example.data.local.EmployeeStats
import com.example.data.local.WorkshopAnalytics
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.FaultCrimson
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SteelBluePrimary
import com.example.ui.theme.WorkshopEmerald
import com.example.util.buildWorkshopTeamSummary
import com.example.util.formatUzs
import com.example.util.shareViaTelegram

@Composable
fun DashboardScreen(
    analytics: WorkshopAnalytics,
    employeeStats: List<EmployeeStats>,
    clients: List<ClientWithVehiclesAndOrders>,
    onQuickNewOrder: () -> Unit,
    onQuickNewInspection: () -> Unit,
    onOpenVouchers: () -> Unit,
    onOpenEnterprises: () -> Unit,
    onOpenInspections: () -> Unit,
    onOpenTeam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = SteelBluePrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_workshop_banner),
                        contentDescription = "AvtoServis Pro ustaxona",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0A2239).copy(alpha = 0.55f),
                                        Color(0xFF0A2239).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = "Faol ishlar: ${analytics.activeOrdersCount} ta",
                                containerColor = SignalAmber.copy(alpha = 0.92f),
                                contentColor = Color.White
                            )
                            StatusPill(
                                text = "Avtopark: ${analytics.totalVehiclesCount} ta",
                                containerColor = Color.White.copy(alpha = 0.18f),
                                contentColor = Color.White
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "AvtoServis Pro Boshqaruvi",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = onQuickNewOrder,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SignalAmber,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_new_order_button")
                                ) {
                                    Icon(
                                        Icons.Default.AddCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Buyurtma", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                FilledTonalButton(
                                    onClick = onQuickNewInspection,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f),
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_new_inspection_button")
                                ) {
                                    Icon(
                                        Icons.Default.FactCheck,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Texosmotr", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pending Telegram inspection alert
        if (analytics.faultsPendingSendCount > 0) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    border = BorderStroke(1.dp, SignalAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Yuborilmagan nosozliklar",
                            tint = SignalAmber,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${analytics.faultsPendingSendCount} ta texosmotr xulosasi yuborilmagan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Aniqlangan nosozliklarni Telegram orqali mijozga yuboring.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenInspections,
                            modifier = Modifier.testTag("dashboard_open_inspections_btn")
                        ) {
                            Text("Ochish")
                        }
                    }
                }
            }
        }

        // KPI Grid: Clients, Returning Clients, Enterprises, Revenue
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Mijozlar va Tushum Statistikasi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KpiMetricCard(
                        title = "Kelgan mijozlar",
                        value = "${analytics.totalVisitedClients} ta",
                        subtitle = "Jami ro‘yxatda: ${analytics.totalRegisteredClients}",
                        icon = Icons.Default.Groups,
                        accentColor = SteelBluePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Qaytadan kelganlar",
                        value = "${analytics.returningClientsCount} ta",
                        subtitle = "${analytics.returningRatePercent}% qaytish ko‘rsatkichi",
                        icon = Icons.Default.Repeat,
                        accentColor = WorkshopEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KpiMetricCard(
                        title = "Davlat korxonalari",
                        value = "${analytics.stateEnterprisesCount} ta",
                        subtitle = "${analytics.totalVehiclesCount} ta avtomobil",
                        icon = Icons.Default.AccountBalance,
                        accentColor = SignalAmber,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Yakunlangan tushum",
                        value = formatUzs(analytics.totalRevenueUzs),
                        subtitle = "${analytics.completedOrdersCount} ta tamir yakunlandi",
                        icon = Icons.Default.Payments,
                        accentColor = WorkshopEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Shortcut Row
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onOpenEnterprises,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_enterprises_btn")
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Korxonalar", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenVouchers,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_vouchers_btn")
                ) {
                    Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Vaucherlar", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Employee Performance Leaderboard
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icons.Default.Engineering,
                                contentDescription = null,
                                tint = SteelBluePrimary
                            )
                            Text(
                                text = "Xodimlar natijalari",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenTeam,
                            modifier = Modifier.testTag("dashboard_open_team_btn")
                        ) {
                            Text("Barchasi")
                        }
                    }

                    if (employeeStats.isEmpty()) {
                        Text(
                            text = "Hozircha xodimlar kiritilmagan. Jamoa bo‘limidan ustalar va mutaxassislarni qo‘shing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val maxCompleted = (employeeStats.maxOfOrNull { it.completedCarsCount } ?: 1).coerceAtLeast(1)
                        employeeStats.sortedByDescending { it.completedCarsCount }.take(5).forEach { stat ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stat.employee.fullName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stat.employee.specialty,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = "${stat.completedCarsCount} ta tamir",
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        if (stat.inProgressCarsCount > 0) {
                                            StatusPill(
                                                text = "${stat.inProgressCarsCount} faol",
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { stat.completedCarsCount.toFloat() / maxCompleted.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = SteelBluePrimary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Local Storage & Team Telegram Share Banner
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Build,
                            contentDescription = null,
                            tint = SteelBluePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Qurilma xotirasi va Telegram hisobot",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Ma’lumotlar qurilma bazasida saqlanadi. Jamoa bilan almashish uchun kunlik umumiy hisobotni bir tugma bilan Telegramga yuboring.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            val summary = buildWorkshopTeamSummary(analytics, employeeStats, clients)
                            shareViaTelegram(context, summary)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_share_team_summary_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Jamoa hisobotini Telegramga yuborish")
                    }
                }
            }
        }
    }
}
