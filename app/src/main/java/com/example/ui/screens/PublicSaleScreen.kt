package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.CalendarAndShareUtils
import com.example.core.DateFormatters
import com.example.core.Pricing
import com.example.data.local.ListingEntity
import com.example.data.local.ListingStatus
import com.example.ui.components.BrandGradientButton
import com.example.ui.components.BrandGradientText
import com.example.ui.components.QrCodeImage
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.CharcoalSurfaceElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnDarkMuted
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.PosterWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicSaleScreen(
    listingFlow: Flow<ListingEntity?>,
    onBack: () -> Unit,
    onOpenPosters: (listingId: String) -> Unit
) {
    val context = LocalContext.current
    val listing by listingFlow.collectAsStateWithLifecycle(initialValue = null)
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2_000L)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("public_sale_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.content_desc_back),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "SALE PAGE",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            val current = listing
            if (current == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.sale_not_found),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkOnDarkMuted
                    )
                }
                return@Column
            }

            val isActive = current.status == ListingStatus.ACTIVE && nowMillis <= current.endsAt
            if (!isActive) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CharcoalSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CharcoalOutline, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatusBadge(status = current.status, isExpiredByTime = nowMillis > current.endsAt)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.sale_ended_heading).uppercase(),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.sale_ended_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkOnDarkMuted
                        )
                    }
                }
                return@Column
            }

            val shareUrl = remember(current.qrSlug) { Pricing.salePublicUrl(current.qrSlug) }
            val remainingMillis = maxOf(0L, current.endsAt - nowMillis)

            // Active sale header
            StatusBadge(status = current.status, isExpiredByTime = false)
            Spacer(Modifier.height(10.dp))
            BrandGradientText(
                text = current.title.uppercase(),
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = NeonYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = current.location,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = DateFormatters.formatPosterWhen(current.startsAt, current.endsAt),
                style = MaterialTheme.typography.bodyMedium,
                color = InkOnDarkMuted
            )

            Spacer(Modifier.height(16.dp))

            // Live ticking Countdown banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CharcoalSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ENDS IN",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonGreen
                    )
                    Text(
                        text = DateFormatters.formatCountdown(remainingMillis),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            letterSpacing = 1.5.sp
                        ),
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Primary Directions button
            BrandGradientButton(
                text = stringResource(R.string.action_open_maps),
                testTag = "open_maps_button",
                onClick = {
                    CalendarAndShareUtils.openGoogleMaps(context, current.location)
                }
            )

            Spacer(Modifier.height(12.dp))

            // Calendar buttons (Google Calendar URL & native Calendar/ICS)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val url = CalendarAndShareUtils.googleCalendarUrl(
                            title = current.title,
                            startMillis = current.startsAt,
                            endMillis = current.endsAt,
                            location = current.location,
                            details = "View sale details: $shareUrl"
                        )
                        CalendarAndShareUtils.openUrl(context, url)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PosterWhite,
                        contentColor = InkBlack
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_google_cal_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Event,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_add_google_cal),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.4.sp)
                    )
                }

                Button(
                    onClick = {
                        CalendarAndShareUtils.shareIcsFile(
                            context = context,
                            slug = current.qrSlug,
                            title = current.title,
                            location = current.location,
                            startMillis = current.startsAt,
                            endMillis = current.endsAt,
                            description = "View sale details: $shareUrl"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PosterWhite,
                        contentColor = InkBlack
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_ics_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Event,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_add_ics),
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.4.sp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Share section mirroring src/components/Share.tsx
            Text(
                text = "SHARE",
                style = MaterialTheme.typography.labelLarge,
                color = InkOnDarkMuted
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ShareChip(
                    label = stringResource(R.string.share_facebook),
                    testTag = "share_facebook_button",
                    onClick = {
                        CalendarAndShareUtils.openUrl(context, CalendarAndShareUtils.facebookShareUrl(shareUrl))
                    }
                )
                ShareChip(
                    label = stringResource(R.string.share_whatsapp),
                    testTag = "share_whatsapp_button",
                    onClick = {
                        CalendarAndShareUtils.openUrl(context, CalendarAndShareUtils.whatsappShareUrl(shareUrl))
                    }
                )
                ShareChip(
                    label = stringResource(R.string.share_nextdoor),
                    testTag = "share_nextdoor_button",
                    onClick = {
                        CalendarAndShareUtils.openUrl(context, CalendarAndShareUtils.nextdoorShareUrl(shareUrl))
                    }
                )
                ShareChip(
                    label = stringResource(R.string.share_x),
                    testTag = "share_x_button",
                    onClick = {
                        CalendarAndShareUtils.openUrl(context, CalendarAndShareUtils.xShareUrl(shareUrl))
                    }
                )
                ShareChip(
                    label = if (copied) stringResource(R.string.action_copied) else stringResource(R.string.action_copy_link),
                    testTag = "copy_link_button",
                    highlighted = copied,
                    onClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("SaleTAGr Link", shareUrl))
                        copied = true
                    }
                )
                ShareChip(
                    label = stringResource(R.string.action_share_native),
                    testTag = "share_native_button",
                    onClick = {
                        CalendarAndShareUtils.shareText(context, current.title, shareUrl)
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            // Scannable QR card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PosterWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QrCodeImage(
                        url = shareUrl,
                        sizePx = 384,
                        modifier = Modifier.size(104.dp)
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "/s/${current.qrSlug}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }
                        Text(
                            text = "Buyers scanning this QR code open directions & sale info instantly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = { onOpenPosters(current.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("sale_open_posters_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Directions,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Open Poster Studio",
                    color = Color.White
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ShareChip(
    label: String,
    testTag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlighted) NeonGreen else PosterWhite)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                letterSpacing = 0.5.sp
            ),
            color = InkBlack
        )
    }
}
