package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.DateFormatters
import com.example.core.Pricing
import com.example.ui.AdminDashboardState
import com.example.ui.components.BrandGradientText
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.CharcoalSurfaceElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnDarkMuted
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.PosterWhite

private enum class AdminTab {
    LISTINGS,
    SUBSCRIPTIONS,
    PAYMENTS,
    AUDIT
}

@Composable
fun AdminDashboardScreen(
    state: AdminDashboardState,
    onExpireListing: (listingId: String) -> Unit,
    onExtendListing3d: (listingId: String) -> Unit,
    onOpenSale: (slug: String) -> Unit,
    onOpenPosters: (listingId: String) -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(AdminTab.LISTINGS) }
    val now = System.currentTimeMillis()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            BrandGradientText(
                text = stringResource(R.string.admin_title).uppercase(),
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.admin_local_note),
                style = MaterialTheme.typography.bodyMedium,
                color = InkOnDarkMuted
            )

            Spacer(Modifier.height(14.dp))

            // KPI Summary Cards mirroring src/app/admin/page.tsx
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminKpiCard(
                    title = stringResource(R.string.admin_kpi_revenue),
                    value = Pricing.formatUsdFromCents(state.totalRevenueCents),
                    accent = NeonGreen,
                    modifier = Modifier.weight(1.2f)
                )
                AdminKpiCard(
                    title = stringResource(R.string.admin_kpi_active),
                    value = state.activeListingsCount.toString(),
                    accent = NeonOrange,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = stringResource(R.string.admin_kpi_expiring),
                    value = state.expiringSoonCount.toString(),
                    accent = NeonYellow,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Tab chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val labelRes = when (tab) {
                        AdminTab.LISTINGS -> R.string.admin_tab_listings
                        AdminTab.SUBSCRIPTIONS -> R.string.admin_tab_subscriptions
                        AdminTab.PAYMENTS -> R.string.admin_tab_payments
                        AdminTab.AUDIT -> R.string.admin_tab_audit
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) PosterWhite else CharcoalSurfaceElevated)
                            .border(
                                width = 1.dp,
                                color = if (selected) NeonOrange else CharcoalOutline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { activeTab = tab }
                            .testTag("admin_tab_${tab.name.lowercase()}")
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = if (selected) InkBlack else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTab) {
                    AdminTab.LISTINGS -> {
                        if (state.listings.isEmpty()) {
                            item {
                                AdminEmptyMessage(stringResource(R.string.admin_empty_listings))
                            }
                        } else {
                            items(state.listings, key = { it.id }) { listing ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PosterWhite,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = listing.title,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkBlack,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            StatusBadge(
                                                status = listing.status,
                                                isExpiredByTime = now > listing.endsAt
                                            )
                                        }
                                        Text(
                                            text = listing.location,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${DateFormatters.formatDateTimeShort(listing.startsAt)} → ${DateFormatters.formatDateTimeShort(listing.endsAt)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = InkBlack
                                        )
                                        Text(
                                            text = "Slug: /s/${listing.qrSlug} · ${listing.email}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { onExpireListing(listing.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = InkBlack,
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("admin_expire_${listing.qrSlug}")
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.action_expire),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                                                )
                                            }
                                            Button(
                                                onClick = { onExtendListing3d(listing.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = InkBlack,
                                                    contentColor = NeonGreen
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("admin_extend_${listing.qrSlug}")
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.action_extend_3d),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onOpenSale(listing.qrSlug) },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("admin_open_sale_${listing.qrSlug}")
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.action_open_link),
                                                    color = InkBlack,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { onOpenPosters(listing.id) },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("admin_posters_${listing.qrSlug}")
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.action_posters),
                                                    color = InkBlack,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AdminTab.SUBSCRIPTIONS -> {
                        if (state.subscriptions.isEmpty()) {
                            item { AdminEmptyMessage(stringResource(R.string.admin_empty_subs)) }
                        } else {
                            items(state.subscriptions, key = { it.id }) { sub ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PosterWhite,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = sub.userEmail,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkBlack
                                        )
                                        Text(
                                            text = "ID: ${sub.stripeSubId} · Status: ${sub.status.uppercase()}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                        Text(
                                            text = "Period end: ${DateFormatters.formatDateTimeShort(sub.currentPeriodEnd)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkBlack
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AdminTab.PAYMENTS -> {
                        if (state.payments.isEmpty()) {
                            item { AdminEmptyMessage(stringResource(R.string.admin_empty_payments)) }
                        } else {
                            items(state.payments, key = { it.id }) { payment ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PosterWhite,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = payment.type.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkBlack
                                            )
                                            Text(
                                                text = payment.stripeIntent,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                                color = InkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = DateFormatters.formatDateTimeShort(payment.createdAt),
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                                color = InkMuted
                                            )
                                        }
                                        Text(
                                            text = Pricing.formatUsdFromCents(payment.amount),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AdminTab.AUDIT -> {
                        if (state.auditLogs.isEmpty()) {
                            item { AdminEmptyMessage(stringResource(R.string.admin_empty_audit)) }
                        } else {
                            items(state.auditLogs, key = { it.id }) { log ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CharcoalSurfaceElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CharcoalOutline, RoundedCornerShape(12.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = log.action,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NeonYellow
                                        )
                                        Text(
                                            text = "Actor: ${log.actor}${log.meta?.let { " · $it" } ?: ""}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = DateFormatters.formatDateTimeShort(log.createdAt),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = InkOnDarkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PosterWhite,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = InkBlack,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminEmptyMessage(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = InkOnDarkMuted
        )
    }
}
