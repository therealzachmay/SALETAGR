package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.DateFormatters
import com.example.core.Pricing
import com.example.core.QrGenerator
import com.example.data.local.ListingEntity
import com.example.data.local.ListingStatus
import com.example.data.local.PosterStyle
import com.example.ui.theme.BrandAccentBrush
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PosterWhite

@Composable
fun BrandGradientText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = 2
) {
    Text(
        text = text,
        style = style.copy(brush = BrandAccentBrush),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun BrandGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    testTag: String = "brand_gradient_button"
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .then(
                if (enabled && !loading) {
                    Modifier.background(BrandAccentBrush)
                } else {
                    Modifier.background(Color(0xFF525252))
                }
            )
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = InkBlack,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (enabled) InkBlack else Color(0xFFD4D4D4)
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: ListingStatus,
    isExpiredByTime: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (label, bg, fg) = when {
        status == ListingStatus.ACTIVE && !isExpiredByTime -> Triple("ACTIVE", NeonGreen, InkBlack)
        status == ListingStatus.EXPIRED || isExpiredByTime -> Triple("EXPIRED", Color(0xFF3F3F46), Color(0xFFE4E4E7))
        else -> Triple("DRAFT", NeonYellow, InkBlack)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = fg
        )
    }
}

@Composable
fun QrCodeImage(
    url: String,
    modifier: Modifier = Modifier,
    sizePx: Int = 512
) {
    val bitmap = remember(url, sizePx) {
        QrGenerator.generateQrBitmap(content = url, sizePx = sizePx).asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = stringResource(R.string.content_desc_qr_code),
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.None,
        modifier = modifier
    )
}

@Composable
fun PosterLivePreviewCard(
    listing: ListingEntity,
    style: PosterStyle,
    modifier: Modifier = Modifier
) {
    val qrUrl = remember(listing.qrSlug) {
        Pricing.salePublicUrl(listing.qrSlug, refFlyer = true)
    }
    val whenText = remember(listing.startsAt, listing.endsAt) {
        DateFormatters.formatPosterWhen(listing.startsAt, listing.endsAt)
    }

    val isBold = style == PosterStyle.BOLD
    val isNews = style == PosterStyle.NEWS
    val cardBg = if (isBold) CharcoalDark else PosterWhite

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = cardBg,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(612f / 792f)
            .border(1.dp, CharcoalOutline, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            when (style) {
                PosterStyle.MINIMAL -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .background(NeonGreen)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = listing.title.uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = OswaldFontFamily,
                                    fontSize = 28.sp,
                                    lineHeight = 32.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = InkBlack,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = listing.location,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = whenText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                        PosterFooterWithQr(
                            qrUrl = qrUrl,
                            slug = listing.qrSlug,
                            darkSurface = false,
                            scanColor = InkBlack,
                            showBorder = false
                        )
                    }
                }

                PosterStyle.BOLD -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.40f)
                            .background(NeonOrange)
                            .padding(20.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = listing.title.uppercase(),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = OswaldFontFamily,
                                fontSize = 30.sp,
                                lineHeight = 34.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(NeonYellow)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.60f)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = listing.location,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonYellow,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = whenText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                        PosterFooterWithQr(
                            qrUrl = qrUrl,
                            slug = listing.qrSlug,
                            darkSurface = true,
                            scanColor = NeonGreen,
                            showBorder = false
                        )
                    }
                }

                PosterStyle.NEWS -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InkBlack)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "THE NEIGHBORHOOD EDITION",
                            style = MaterialTheme.typography.labelLarge.copy(
                                letterSpacing = 1.8.sp,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(NeonYellow)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = listing.title.uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = OswaldFontFamily,
                                    fontSize = 27.sp,
                                    lineHeight = 31.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = InkBlack,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(InkBlack)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = listing.location,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = whenText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                        PosterFooterWithQr(
                            qrUrl = qrUrl,
                            slug = listing.qrSlug,
                            darkSurface = false,
                            scanColor = InkBlack,
                            showBorder = isNews
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterFooterWithQr(
    qrUrl: String,
    slug: String,
    darkSurface: Boolean,
    scanColor: Color,
    showBorder: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = "saleTAGr",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = if (darkSurface) Color.White else InkBlack
            )
            Text(
                text = "/s/$slug",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = if (darkSurface) Color(0xFFB4B4B4) else InkMuted
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .then(
                        if (showBorder) Modifier.border(2.dp, InkBlack, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .padding(6.dp)
            ) {
                QrCodeImage(
                    url = qrUrl,
                    modifier = Modifier.fillMaxSize(),
                    sizePx = 384
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.poster_scan_label),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = scanColor
            )
        }
    }
}
