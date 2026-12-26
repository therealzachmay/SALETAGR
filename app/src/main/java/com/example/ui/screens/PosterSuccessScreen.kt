package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.core.PosterPdfGenerator
import com.example.data.local.ListingEntity
import com.example.data.local.PosterStyle
import com.example.ui.components.BrandGradientButton
import com.example.ui.components.BrandGradientText
import com.example.ui.components.PosterLivePreviewCard
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.CharcoalSurfaceElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkOnDarkMuted
import com.example.ui.theme.NeonOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PosterSuccessScreen(
    listingFlow: Flow<ListingEntity?>,
    onBack: () -> Unit,
    onReturnHome: () -> Unit,
    onViewPublicSale: (slug: String) -> Unit,
    onPosterGenerated: (listingId: String, style: PosterStyle, filePath: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listing by listingFlow.collectAsStateWithLifecycle(initialValue = null)
    var selectedStyle by rememberSaveable { mutableStateOf(PosterStyle.MINIMAL) }
    var isExporting by remember { mutableStateOf(false) }

    val savedMsg = stringResource(R.string.poster_saved_msg)

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val currentListing = listing
        if (uri != null && currentListing != null) {
            isExporting = true
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        PosterPdfGenerator.savePosterToUri(context, uri, currentListing, selectedStyle)
                    }
                }
                isExporting = false
                result.onSuccess {
                    onPosterGenerated(currentListing.id, selectedStyle, uri.toString())
                    Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Failed to save PDF", Toast.LENGTH_SHORT).show()
                }
            }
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
                    modifier = Modifier.testTag("poster_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.content_desc_back),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "POSTER STUDIO",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(8.dp))

            val currentListing = listing
            if (currentListing == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrandGradientText(
                        text = stringResource(R.string.success_no_listing_heading),
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = stringResource(R.string.success_no_listing_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkOnDarkMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    BrandGradientButton(
                        text = stringResource(R.string.action_return_home),
                        onClick = onReturnHome,
                        testTag = "success_return_home_button"
                    )
                }
            } else {
                BrandGradientText(
                    text = stringResource(R.string.success_heading),
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.success_subheading),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkOnDarkMuted
                )

                Spacer(Modifier.height(16.dp))

                // Poster Style selector: MINIMAL / BOLD / NEWS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PosterStyle.entries.forEach { style ->
                        val selected = style == selectedStyle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color.White else CharcoalSurfaceElevated)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) NeonOrange else CharcoalOutline,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedStyle = style }
                                .testTag("style_chip_${style.name.lowercase()}")
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = style.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (selected) InkBlack else Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Live WYSIWYG poster preview with real ZXing QR code
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PosterLivePreviewCard(
                        listing = currentListing,
                        style = selectedStyle,
                        modifier = Modifier.widthIn(max = 360.dp)
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Download PDF via zero-permission SAF CreateDocument
                BrandGradientButton(
                    text = stringResource(R.string.action_download_poster, selectedStyle.name),
                    loading = isExporting,
                    testTag = "download_poster_button",
                    onClick = {
                        val fileName = "saletagr_${currentListing.qrSlug}_${selectedStyle.name.lowercase()}.pdf"
                        savePdfLauncher.launch(fileName)
                    }
                )

                Spacer(Modifier.height(10.dp))

                // Secondary actions: Share PDF & Print
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isExporting = true
                            scope.launch {
                                val file = withContext(Dispatchers.IO) {
                                    PosterPdfGenerator.generatePosterFile(context, currentListing, selectedStyle)
                                }
                                isExporting = false
                                onPosterGenerated(currentListing.id, selectedStyle, file.absolutePath)
                                PosterPdfGenerator.sharePosterPdf(context, file, currentListing.title)
                            }
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("share_poster_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_share_pdf),
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            isExporting = true
                            scope.launch {
                                val file = withContext(Dispatchers.IO) {
                                    PosterPdfGenerator.generatePosterFile(context, currentListing, selectedStyle)
                                }
                                isExporting = false
                                onPosterGenerated(currentListing.id, selectedStyle, file.absolutePath)
                                PosterPdfGenerator.printPosterPdf(context, file, "${currentListing.title} Poster")
                            }
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("print_poster_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_print_poster),
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { onViewPublicSale(currentListing.qrSlug) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("view_public_sale_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_view_sale_page),
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.success_tip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkOnDarkMuted
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
