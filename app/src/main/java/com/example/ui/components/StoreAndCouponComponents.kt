package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CouponAlertRule
import com.example.data.LiveCoupon
import com.example.data.StoreBrand
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.AmberTintBg
import com.example.ui.theme.AmberTintBorder
import com.example.ui.theme.BorderDashed
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StoreAliExpressBg
import com.example.ui.theme.StoreAliExpressFg
import com.example.ui.theme.StoreAmazonBg
import com.example.ui.theme.StoreAmazonFg
import com.example.ui.theme.StoreCasasBahiaBg
import com.example.ui.theme.StoreCasasBahiaFg
import com.example.ui.theme.StoreIFoodBg
import com.example.ui.theme.StoreIFoodFg
import com.example.ui.theme.StoreMagaluBg
import com.example.ui.theme.StoreMagaluFg
import com.example.ui.theme.StoreMeliBg
import com.example.ui.theme.StoreMeliFg
import com.example.ui.theme.StoreShopeeBg
import com.example.ui.theme.StoreShopeeFg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrgentCoral
import com.example.ui.theme.UrgentOrange

@Composable
fun CupomAlertaWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(colors = listOf(AmberLight, AmberPrimary, AmberDeep))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ConfirmationNumber,
                contentDescription = stringResource(R.string.app_name),
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                    append("Cupom")
                }
                withStyle(SpanStyle(color = AmberPrimary, fontWeight = FontWeight.ExtraBold)) {
                    append("Alerta")
                }
            },
            fontSize = 22.sp,
            letterSpacing = (-0.4).sp
        )
    }
}

fun storeColors(brand: StoreBrand): Pair<Color, Color> = when (brand) {
    StoreBrand.MERCADO_LIVRE -> StoreMeliBg to StoreMeliFg
    StoreBrand.AMAZON -> StoreAmazonBg to StoreAmazonFg
    StoreBrand.SHOPEE -> StoreShopeeBg to StoreShopeeFg
    StoreBrand.ALIEXPRESS -> StoreAliExpressBg to StoreAliExpressFg
    StoreBrand.IFOOD -> StoreIFoodBg to StoreIFoodFg
    StoreBrand.CASAS_BAHIA -> StoreCasasBahiaBg to StoreCasasBahiaFg
    StoreBrand.MAGALU -> StoreMagaluBg to StoreMagaluFg
}

@Composable
fun StoreBadgeIcon(
    brand: StoreBrand,
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp
) {
    val (bg, fg) = storeColors(brand)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        if (brand == StoreBrand.SHOPEE && size >= 36.dp) {
            Icon(
                imageVector = Icons.Filled.ShoppingBag,
                contentDescription = brand.displayName,
                tint = fg,
                modifier = Modifier.size(size * 0.56f)
            )
        } else {
            Text(
                text = brand.shortBadge,
                color = fg,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (size >= 36.dp) 15.sp else 9.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun UrgentHeroCouponCard(
    coupon: LiveCoupon,
    isSaved: Boolean,
    onCopyCode: () -> Unit,
    onToggleSave: () -> Unit,
    onClickCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClickCard)
            .testTag("urgent_hero_card"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF21242E),
                            CardSurface
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = UrgentOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.urgent_alert_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = UrgentCoral
                    )
                    Text(
                        text = "• Há ${coupon.notifiedMinutesAgo} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("hero_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark_coupon),
                        tint = if (isSaved) AmberPrimary else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = "CUPOM ${coupon.store.displayName.uppercase()}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = coupon.heroTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dashed coupon code pill with inline Copy action
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBg)
                        .drawBehind {
                            drawRoundRect(
                                color = BorderDashed,
                                style = Stroke(
                                    width = 1.2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                ),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                        }
                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = coupon.code,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Surface(
                        onClick = onCopyCode,
                        shape = RoundedCornerShape(7.dp),
                        color = CardSurfaceElevated,
                        modifier = Modifier
                            .testTag("hero_copy_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.copy_action),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                // Favorite store alert pill
                Surface(
                    modifier = Modifier.weight(1f, fill = false),
                    shape = RoundedCornerShape(10.dp),
                    color = AmberTintBg,
                    border = BorderStroke(1.dp, AmberTintBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = coupon.favoriteAlertTag
                                ?: stringResource(R.string.favorite_store_alert_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AmberLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${coupon.category} & Geral  •  ${coupon.expiresLabel}  •  ${coupon.successRate}% de sucesso",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ActiveCouponCard(
    coupon: LiveCoupon,
    isSaved: Boolean,
    onCopyAndGo: () -> Unit,
    onToggleSave: () -> Unit,
    onClickCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClickCard)
            .testTag("coupon_card_${coupon.code}"),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                StoreBadgeIcon(brand = coupon.store, size = 44.dp, cornerRadius = 11.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
                                append("${coupon.store.displayName} • ")
                            }
                            withStyle(SpanStyle(color = EmeraldSuccess, fontWeight = FontWeight.ExtraBold)) {
                                append(coupon.discountHighlight)
                            }
                            if (coupon.headlineSuffix.isNotEmpty()) {
                                withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
                                    append(" ${coupon.headlineSuffix}")
                                }
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${coupon.conditionText} • Cupom: ${coupon.code}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("bookmark_${coupon.code}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark_coupon),
                        tint = if (isSaved) AmberPrimary else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AmberTintBg,
                    border = BorderStroke(1.dp, AmberTintBorder.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = AmberPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Notificado há ${coupon.notifiedMinutesAgo} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberLight,
                            maxLines = 1
                        )
                    }
                }

                Button(
                    onClick = onCopyAndGo,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_and_go_${coupon.code}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPrimary,
                        contentColor = TextOnAmber
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.copy_and_go_store),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun AlertRuleRowCard(
    rule: CouponAlertRule,
    onToggle: (Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val matchedBrand = StoreBrand.fromName(rule.store)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("alert_rule_${rule.id}"),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (matchedBrand != null) {
                StoreBadgeIcon(brand = matchedBrand, size = 38.dp, cornerRadius = 10.dp)
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (rule.category.contains("Notebook", ignoreCase = true)) {
                            Icons.Filled.Laptop
                        } else {
                            Icons.Filled.Storefront
                        },
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rule.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = if (rule.active) EmeraldSuccess else TextMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(if (rule.active) "Ativo " else "Pausado ")
                        }
                        withStyle(SpanStyle(color = TextSecondary)) {
                            append(rule.ruleSummary())
                            if (!rule.keyword.isNullOrBlank()) {
                                append(" • \"${rule.keyword}\"")
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_alert_${rule.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_alert),
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Switch(
                checked = rule.active,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("switch_alert_${rule.id}"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AmberPrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = CardSurfaceElevated,
                    uncheckedBorderColor = BorderSubtle
                )
            )
        }
    }
}

@Composable
fun DashedCreateAlertButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface.copy(alpha = 0.7f))
            .drawBehind {
                drawRoundRect(
                    color = BorderDashed,
                    style = Stroke(
                        width = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    ),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("create_new_alert_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Criar Novo Alerta de Cupom",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }
    }
}
