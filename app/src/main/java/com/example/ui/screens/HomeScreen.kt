package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CouponAlertRule
import com.example.data.LiveCoupon
import com.example.data.StoreBrand
import com.example.ui.components.ActiveCouponCard
import com.example.ui.components.AlertRuleRowCard
import com.example.ui.components.CupomAlertaWordmark
import com.example.ui.components.DashedCreateAlertButton
import com.example.ui.components.StoreBadgeIcon
import com.example.ui.components.UrgentHeroCouponCard
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberTintBg
import com.example.ui.theme.AmberTintBorder
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldTintBg
import com.example.ui.theme.EmeraldTintBorder
import com.example.ui.theme.InputSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentCoral
import com.example.viewmodel.AdvancedFilters
import com.example.viewmodel.QuickFilterChip

@Composable
fun HomeScreen(
    searchQuery: String,
    selectedChip: QuickFilterChip,
    advancedFilters: AdvancedFilters,
    filteredCoupons: List<LiveCoupon>,
    alerts: List<CouponAlertRule>,
    savedCouponIds: Set<String>,
    unreadNotificationCount: Int,
    lastUpdatedLabel: String,
    isScanningRadar: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectChip: (QuickFilterChip) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSavedTab: () -> Unit,
    onCopyHeroCode: (LiveCoupon) -> Unit,
    onCopyAndGoStore: (LiveCoupon) -> Unit,
    onToggleSaveCoupon: (LiveCoupon) -> Unit,
    onClickCouponDetail: (LiveCoupon) -> Unit,
    onScanLiveRadar: () -> Unit,
    onToggleAlertRule: (String, Boolean) -> Unit,
    onOpenCreateAlert: () -> Unit,
    onResetFilters: () -> Unit
) {
    val activeAlertCount = alerts.count { it.active }
    val heroCoupon = filteredCoupons.firstOrNull { it.urgent } ?: filteredCoupons.firstOrNull()
    val feedCoupons = if (heroCoupon != null) {
        filteredCoupons.filterNot { it.id == heroCoupon.id }
    } else {
        emptyList()
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val liveAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_feed_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header: Logo + Subtitle + Bell Badge + Bookmark
        item(key = "header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CupomAlertaWordmark()

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("header_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            if (unreadNotificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-6).dp, y = 6.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(UrgentCoral),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenSavedTab,
                            modifier = Modifier.testTag("header_saved_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_saved),
                                tint = TextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // 2. Search Bar + Filter Tune Button
        item(key = "search_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = InputSurface,
                    border = BorderStroke(1.dp, BorderSubtle)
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
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                                    .testTag("home_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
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

                // Filter tune square button (48dp touch target)
                Box {
                    Surface(
                        onClick = onOpenFilters,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_filters_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (advancedFilters.activeCount > 0) AmberTintBg else InputSurface,
                        border = BorderStroke(
                            1.dp,
                            if (advancedFilters.activeCount > 0) AmberPrimary else BorderSubtle
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = stringResource(R.string.cd_filter_options),
                                tint = if (advancedFilters.activeCount > 0) AmberLight else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (advancedFilters.activeCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(AmberPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = advancedFilters.activeCount.toString(),
                                color = Color(0xFF0F1115),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // 3. Horizontal Quick Filter Chips
        item(key = "quick_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val alertsSelected = selectedChip == QuickFilterChip.MyAlerts
                Surface(
                    onClick = { onSelectChip(QuickFilterChip.MyAlerts) },
                    modifier = Modifier.testTag("chip_my_alerts"),
                    shape = CircleShape,
                    color = if (alertsSelected) AmberTintBg else AmberTintBg.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        if (alertsSelected) AmberPrimary else AmberTintBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Meus Alertas (${activeAlertCount.coerceAtLeast(unreadNotificationCount)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberLight
                        )
                    }
                }

                StoreBrand.entries.forEach { brand ->
                    val isSelected = selectedChip == QuickFilterChip.Store(brand)
                    Surface(
                        onClick = { onSelectChip(QuickFilterChip.Store(brand)) },
                        modifier = Modifier.testTag("chip_store_${brand.name}"),
                        shape = CircleShape,
                        color = if (isSelected) AmberTintBg else CardSurface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) AmberPrimary else BorderSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StoreBadgeIcon(brand = brand, size = 18.dp, cornerRadius = 5.dp)
                            Text(
                                text = brand.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) AmberLight else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // 4. Urgent Alert Hero Banner
        if (heroCoupon != null) {
            item(key = "hero_${heroCoupon.id}") {
                UrgentHeroCouponCard(
                    coupon = heroCoupon,
                    isSaved = savedCouponIds.contains(heroCoupon.id),
                    onCopyCode = { onCopyHeroCode(heroCoupon) },
                    onToggleSave = { onToggleSaveCoupon(heroCoupon) },
                    onClickCard = { onClickCouponDetail(heroCoupon) }
                )
            }
        }

        // 5. Recent Active Coupons Header + AO VIVO pill
        item(key = "recent_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cupons Recentes Ativos ($lastUpdatedLabel)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onScanLiveRadar,
                    modifier = Modifier.testTag("live_radar_scan_pill"),
                    shape = CircleShape,
                    color = EmeraldTintBg,
                    border = BorderStroke(1.dp, EmeraldTintBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isScanningRadar) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(10.dp),
                                color = EmeraldSuccess,
                                strokeWidth = 1.8.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(liveAlpha)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess)
                            )
                        }
                        Text(
                            text = stringResource(R.string.live_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldSuccess
                        )
                    }
                }
            }
        }

        // 6. Active Coupon Cards or Empty Filter State
        if (feedCoupons.isEmpty() && heroCoupon == null) {
            item(key = "empty_coupons") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nenhum cupom encontrado com esses filtros",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tente buscar outra loja, categoria ou limpe os filtros ativos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(onClick = onResetFilters) {
                            Text("Limpar filtros", color = AmberLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(feedCoupons, key = { it.id }) { coupon ->
                ActiveCouponCard(
                    coupon = coupon,
                    isSaved = savedCouponIds.contains(coupon.id),
                    onCopyAndGo = { onCopyAndGoStore(coupon) },
                    onToggleSave = { onToggleSaveCoupon(coupon) },
                    onClickCard = { onClickCouponDetail(coupon) }
                )
            }
        }

        // 7. Meus Alertas de Notificação Section
        item(key = "my_alerts_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.my_notification_alerts),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = AmberPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        items(alerts.take(4), key = { "home_alert_${it.id.ifEmpty { it.title }}" }) { rule ->
            AlertRuleRowCard(
                rule = rule,
                onToggle = { checked ->
                    if (rule.id.isNotBlank()) onToggleAlertRule(rule.id, checked)
                }
            )
        }

        item(key = "create_alert_cta") {
            DashedCreateAlertButton(onClick = onOpenCreateAlert)
        }
    }
}
