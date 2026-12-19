package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AlertNotification
import com.example.data.CouponAlertRule
import com.example.data.LiveCoupon
import com.example.data.SavedCoupon
import com.example.data.StoreBrand
import com.example.data.UserProfile
import com.example.notifications.CouponNotificationHelper
import com.example.ui.components.ActiveCouponCard
import com.example.ui.components.AlertRuleRowCard
import com.example.ui.components.DashedCreateAlertButton
import com.example.ui.components.StoreBadgeIcon
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberTintBg
import com.example.ui.theme.AmberTintBorder
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldTintBg
import com.example.ui.theme.EmeraldTintBorder
import com.example.ui.theme.InputSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentCoral
import com.example.ui.theme.UrgentOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    searchQuery: String,
    allCoupons: List<LiveCoupon>,
    filteredCoupons: List<LiveCoupon>,
    savedCouponIds: Set<String>,
    onSearchQueryChange: (String) -> Unit,
    onSelectStoreFilter: (StoreBrand) -> Unit,
    onCopyAndGoStore: (LiveCoupon) -> Unit,
    onToggleSaveCoupon: (LiveCoupon) -> Unit,
    onClickCouponDetail: (LiveCoupon) -> Unit
) {
    val trendingTags = remember {
        listOf("Mercado Livre", "Notebook", "Eletrônicos", "Shopee", "Air Fryer", "iFood", "PS5", "Hardware")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Buscar Cupons",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pesquise por loja, marca, produto ou código promocional",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                color = InputSurface,
                border = BorderStroke(1.dp, AmberTintBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = AmberPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            cursorBrush = SolidColor(AmberPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_tab_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Buscas em alta no Brasil",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                trendingTags.forEach { tag ->
                    Surface(
                        onClick = { onSearchQueryChange(tag) },
                        shape = CircleShape,
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text(
                            text = tag,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Explorar por Loja",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StoreBrand.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { brand ->
                            val count = allCoupons.count { it.store == brand }
                            Surface(
                                onClick = { onSelectStoreFilter(brand) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    StoreBadgeIcon(brand = brand, size = 34.dp, cornerRadius = 9.dp)
                                    Column {
                                        Text(
                                            text = brand.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "$count ativos",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSuccess
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Text(
                text = "Resultados (${filteredCoupons.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        items(filteredCoupons, key = { "search_${it.id}" }) { coupon ->
            ActiveCouponCard(
                coupon = coupon,
                isSaved = savedCouponIds.contains(coupon.id),
                onCopyAndGo = { onCopyAndGoStore(coupon) },
                onToggleSave = { onToggleSaveCoupon(coupon) },
                onClickCard = { onClickCouponDetail(coupon) }
            )
        }
    }
}

@Composable
fun AlertsScreen(
    alerts: List<CouponAlertRule>,
    notifications: List<AlertNotification>,
    isScanningRadar: Boolean,
    onToggleAlertRule: (String, Boolean) -> Unit,
    onDeleteAlertRule: (String) -> Unit,
    onOpenCreateAlert: () -> Unit,
    onScanLiveRadar: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onCopyNotificationCode: (AlertNotification) -> Unit,
    onDeleteNotification: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Radar de Alertas",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "${alerts.count { it.active }} regras ativas monitorando lojas",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onScanLiveRadar,
                    enabled = !isScanningRadar,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldTintBg,
                        contentColor = EmeraldSuccess
                    ),
                    border = BorderStroke(1.dp, EmeraldTintBorder),
                    modifier = Modifier.testTag("alerts_scan_radar_button")
                ) {
                    if (isScanningRadar) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = EmeraldSuccess,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Radar,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Escanear", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text(
                text = "Minhas Regras de Monitoramento",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        if (alerts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = "Você ainda não tem alertas cadastrados. Crie um alerta abaixo para receber avisos quando sair cupom da sua loja favorita.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(alerts, key = { "rule_${it.id.ifEmpty { it.title }}" }) { rule ->
                AlertRuleRowCard(
                    rule = rule,
                    onToggle = { checked ->
                        if (rule.id.isNotBlank()) onToggleAlertRule(rule.id, checked)
                    },
                    onDelete = {
                        if (rule.id.isNotBlank()) onDeleteAlertRule(rule.id)
                    }
                )
            }
        }

        item {
            DashedCreateAlertButton(onClick = onOpenCreateAlert)
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alertas Disparados (${notifications.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (notifications.any { !it.read }) {
                    TextButton(onClick = onMarkAllNotificationsRead) {
                        Text("Marcar lidas", color = AmberLight)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = "Toque em \"Escanear\" acima para verificar novos cupons relâmpago compatíveis com seus alertas.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(notifications, key = { "inbox_${it.id.ifEmpty { it.code + it.headline }}" }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (!item.read && item.id.isNotBlank()) onMarkNotificationRead(item.id)
                            onCopyNotificationCode(item)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (!item.read) CardSurfaceElevated else CardSurface,
                    border = BorderStroke(1.dp, if (!item.read) AmberTintBorder else BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (item.urgent) Color(0xFF2D1617) else AmberTintBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (item.urgent) {
                                    Icons.Filled.LocalFireDepartment
                                } else {
                                    Icons.Filled.NotificationsActive
                                },
                                contentDescription = null,
                                tint = if (item.urgent) UrgentOrange else AmberPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${item.store} • ${item.code}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (!item.read) AmberLight else TextPrimary
                                )
                                if (!item.read) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(UrgentCoral)
                                    )
                                }
                            }
                            Text(
                                text = item.headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                            Text(
                                text = "Regra: ${item.alertRuleTitle} • Toque para copiar",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        if (item.id.isNotBlank()) {
                            IconButton(onClick = { onDeleteNotification(item.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_alert),
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedScreen(
    savedCoupons: List<SavedCoupon>,
    onCopyAndOpen: (SavedCoupon) -> Unit,
    onCopyCodeOnly: (SavedCoupon) -> Unit,
    onRemoveSaved: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Cupons Salvos",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Text(
                text = "Sincronizados na sua conta Google (${savedCoupons.size})",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        if (savedCoupons.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(AmberTintBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint = AmberPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Nenhum cupom salvo ainda",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Toque no ícone de marcador em qualquer cupom para guardá-lo aqui para usar depois.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(savedCoupons, key = { it.id.ifEmpty { it.couponId } }) { item ->
                val brand = StoreBrand.fromName(item.store)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (brand != null) {
                                StoreBadgeIcon(brand = brand, size = 42.dp, cornerRadius = 11.dp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.store} • ${item.discountLabel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSuccess
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.subtitle} • ${item.expiresLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (item.id.isNotBlank()) {
                                IconButton(onClick = { onRemoveSaved(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_bookmark_coupon),
                                        tint = TextMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { onCopyCodeOnly(item) },
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianBg,
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.code,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = AmberLight
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { onCopyAndOpen(item) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberPrimary,
                                    contentColor = TextOnAmber
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ir para Loja", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    displayName: String,
    email: String?,
    profile: UserProfile?,
    activeAlertsCount: Int,
    savedCount: Int,
    onUpdatePreferences: (pushEnabled: Boolean, urgentOnly: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var hasNotificationPerm by remember {
        mutableStateOf(CouponNotificationHelper.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPerm = granted
    }

    val pushEnabled = profile?.pushEnabled ?: true
    val urgentOnly = profile?.urgentOnly ?: false
    val copiedCount = profile?.totalCopiedCount ?: 0L
    val savingsBrl = profile?.estimatedSavingsBrl ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Meu Perfil",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        }

        // Account Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(AmberTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.firstOrNull()?.uppercase() ?: "C",
                            style = MaterialTheme.typography.titleLarge,
                            color = AmberLight
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        if (!email.isNullOrBlank()) {
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Conta Google sincronizada",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }
        }

        // Savings Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Savings,
                    accent = EmeraldSuccess,
                    value = "R$ ${savingsBrl.toInt()}",
                    label = "Economia estimada"
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.ContentCopy,
                    accent = AmberPrimary,
                    value = copiedCount.toString(),
                    label = "Cupons copiados"
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Notifications,
                    accent = AmberLight,
                    value = activeAlertsCount.toString(),
                    label = "Alertas ativos"
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Bookmark,
                    accent = TextPrimary,
                    value = savedCount.toString(),
                    label = "Cupons salvos"
                )
            }
        }

        // Android 13+ Notification Permission Card
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPerm) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AmberTintBg,
                    border = BorderStroke(1.dp, AmberTintBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ativar Notificações do Android",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Permita avisos push para receber alertas instantâneos de cupons relâmpago.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberPrimary,
                                contentColor = TextOnAmber
                            ),
                            modifier = Modifier.testTag("grant_notifications_button")
                        ) {
                            Text("Permitir Notificações", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Preferences
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Preferências do Radar",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alertas em tempo real", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Receber notificações quando um cupom bater com suas regras", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = pushEnabled,
                            onCheckedChange = { onUpdatePreferences(it, urgentOnly) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AmberPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Somente Alertas Urgentes", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Notificar apenas cupons relâmpago de alto desconto", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = urgentOnly,
                            onCheckedChange = { onUpdatePreferences(pushEnabled, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AmberPrimary
                            )
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, UrgentCoral.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null,
                    tint = UrgentCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sair da Conta", color = UrgentCoral, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    value: String,
    label: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
