package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.core.DateFormatters
import com.example.core.Pricing
import com.example.ui.components.BrandGradientButton
import com.example.ui.components.BrandGradientText
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.CharcoalSurfaceElevated
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.PosterSoftGray
import com.example.ui.theme.PosterWhite
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private enum class CheckoutMode {
    LISTING,
    SUBSCRIPTION
}

private enum class DateTimeTarget {
    START_DATE,
    START_TIME,
    END_DATE,
    END_TIME
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(
    onCompleteListingCheckout: suspend (
        email: String,
        title: String,
        location: String,
        startsAt: Long,
        endsAt: Long
    ) -> Result<String>,
    onCompleteSubscriptionCheckout: suspend (email: String) -> Result<String>,
    onNavigateToSuccess: (listingId: String) -> Unit,
    onNavigateToCancel: () -> Unit,
    onNavigateToAccount: (email: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var mode by rememberSaveable { mutableStateOf(CheckoutMode.LISTING) }
    var email by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("Garage Sale") }
    var location by rememberSaveable { mutableStateOf("") }
    var startsAtMillis by rememberSaveable { mutableLongStateOf(DateFormatters.defaultStartMillis()) }
    var endsAtMillis by rememberSaveable {
        mutableLongStateOf(DateFormatters.defaultEndMillis(DateFormatters.defaultStartMillis()))
    }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showCheckoutSheet by rememberSaveable { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var activePicker by remember { mutableStateOf<DateTimeTarget?>(null) }

    val errInvalidEmail = stringResource(R.string.error_invalid_email)
    val errFillFields = stringResource(R.string.error_fill_all_fields)
    val errStartBeforeEnd = stringResource(R.string.error_start_before_end)
    val errThreeDay = stringResource(R.string.error_three_day_window)

    val windowHours = remember(startsAtMillis, endsAtMillis) {
        Pricing.windowHours(startsAtMillis, endsAtMillis)
    }
    val windowValid = windowHours > 0.0 && windowHours <= Pricing.MAX_WINDOW_HOURS

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Full-bleed atmospheric hero header matching SaleTAGr poster aesthetic
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_hero_banner,
                contentDescription = stringResource(R.string.content_desc_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                CharcoalDark.copy(alpha = 0.25f),
                                CharcoalDark.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                BrandGradientText(
                    text = stringResource(R.string.brand_wordmark),
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE0E0E0)
                )
            }
        }

        // Iconic high-contrast white form card mirroring src/app/page.tsx
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PosterWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode toggle pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModeToggleButton(
                            label = stringResource(R.string.mode_listing_label),
                            price = stringResource(R.string.mode_listing_price),
                            selected = mode == CheckoutMode.LISTING,
                            enabled = !isSubmitting,
                            testTag = "mode_listing_button",
                            onClick = {
                                mode = CheckoutMode.LISTING
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ModeToggleButton(
                            label = stringResource(R.string.mode_subscription_label),
                            price = stringResource(R.string.mode_subscription_price),
                            selected = mode == CheckoutMode.SUBSCRIPTION,
                            enabled = !isSubmitting,
                            testTag = "mode_subscription_button",
                            onClick = {
                                mode = CheckoutMode.SUBSCRIPTION
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Helper notice
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(PosterSoftGray)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (mode == CheckoutMode.LISTING) {
                                stringResource(R.string.mode_listing_helper)
                            } else {
                                stringResource(R.string.mode_subscription_helper)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = InkMuted
                        )
                    }

                    val lightFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack,
                        focusedBorderColor = InkBlack,
                        unfocusedBorderColor = Color(0xFFBDBDBD),
                        focusedLabelColor = InkBlack,
                        unfocusedLabelColor = InkMuted,
                        cursorColor = InkBlack,
                        focusedLeadingIconColor = InkBlack,
                        unfocusedLeadingIconColor = InkMuted
                    )

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = null
                        },
                        label = { Text(stringResource(R.string.label_email)) },
                        placeholder = { Text(stringResource(R.string.hint_email), color = Color(0xFF9E9E9E)) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Email, contentDescription = null)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = lightFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input")
                    )

                    if (mode == CheckoutMode.LISTING) {
                        // Title
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                errorMessage = null
                            },
                            label = { Text(stringResource(R.string.label_title)) },
                            placeholder = { Text(stringResource(R.string.hint_title), color = Color(0xFF9E9E9E)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Sell, contentDescription = null)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            colors = lightFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("title_input")
                        )

                        // Location
                        OutlinedTextField(
                            value = location,
                            onValueChange = {
                                location = it
                                errorMessage = null
                            },
                            label = { Text(stringResource(R.string.label_location)) },
                            placeholder = { Text(stringResource(R.string.hint_location), color = Color(0xFF9E9E9E)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            colors = lightFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("location_input")
                        )

                        // Starts At picker row
                        DateTimeSelectorGroup(
                            label = stringResource(R.string.label_starts_at),
                            millis = startsAtMillis,
                            onDateClick = { activePicker = DateTimeTarget.START_DATE },
                            onTimeClick = { activePicker = DateTimeTarget.START_TIME },
                            testTagPrefix = "start"
                        )

                        // Ends At picker row
                        DateTimeSelectorGroup(
                            label = stringResource(R.string.label_ends_at),
                            millis = endsAtMillis,
                            onDateClick = { activePicker = DateTimeTarget.END_DATE },
                            onTimeClick = { activePicker = DateTimeTarget.END_TIME },
                            testTagPrefix = "end"
                        )

                        // Live window duration badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (windowValid) Color(0xFFE8FDE9) else Color(0xFFFEE2E2))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Event window",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkBlack
                            )
                            Text(
                                text = if (windowHours <= 0) {
                                    "End must be after start"
                                } else {
                                    String.format(Locale.US, "%.1fh / 72h max", windowHours)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (windowValid) Color(0xFF15803D) else ErrorRed
                            )
                        }
                    }

                    // Inline error
                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ErrorRed,
                            modifier = Modifier.testTag("checkout_error_text")
                        )
                    }

                    // Primary gradient CTA
                    BrandGradientButton(
                        text = stringResource(R.string.action_continue_checkout),
                        loading = isSubmitting,
                        testTag = "continue_checkout_button",
                        onClick = {
                            errorMessage = null
                            if (!Pricing.isValidEmail(email)) {
                                errorMessage = errInvalidEmail
                                return@BrandGradientButton
                            }
                            if (mode == CheckoutMode.LISTING) {
                                if (title.isBlank() || location.isBlank()) {
                                    errorMessage = errFillFields
                                    return@BrandGradientButton
                                }
                                if (startsAtMillis >= endsAtMillis) {
                                    errorMessage = errStartBeforeEnd
                                    return@BrandGradientButton
                                }
                                if (windowHours > Pricing.MAX_WINDOW_HOURS) {
                                    errorMessage = errThreeDay
                                    return@BrandGradientButton
                                }
                            }
                            showCheckoutSheet = true
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // Date & Time Pickers
    when (activePicker) {
        DateTimeTarget.START_DATE -> {
            val state = rememberDatePickerState(initialSelectedDateMillis = localToUtcDateMillis(startsAtMillis))
            DatePickerDialog(
                onDismissRequest = { activePicker = null },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { selectedUtc ->
                            startsAtMillis = mergeUtcDateIntoLocalMillis(startsAtMillis, selectedUtc)
                            if (endsAtMillis <= startsAtMillis) {
                                endsAtMillis = DateFormatters.defaultEndMillis(startsAtMillis)
                            }
                            errorMessage = null
                        }
                        activePicker = null
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { activePicker = null }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = state)
            }
        }

        DateTimeTarget.END_DATE -> {
            val state = rememberDatePickerState(initialSelectedDateMillis = localToUtcDateMillis(endsAtMillis))
            DatePickerDialog(
                onDismissRequest = { activePicker = null },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { selectedUtc ->
                            endsAtMillis = mergeUtcDateIntoLocalMillis(endsAtMillis, selectedUtc)
                            errorMessage = null
                        }
                        activePicker = null
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { activePicker = null }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = state)
            }
        }

        DateTimeTarget.START_TIME -> {
            val cal = remember(startsAtMillis) {
                Calendar.getInstance().apply { timeInMillis = startsAtMillis }
            }
            val state = rememberTimePickerState(
                initialHour = cal.get(Calendar.HOUR_OF_DAY),
                initialMinute = cal.get(Calendar.MINUTE)
            )
            AlertDialog(
                onDismissRequest = { activePicker = null },
                confirmButton = {
                    TextButton(onClick = {
                        startsAtMillis = mergeTimeIntoMillis(startsAtMillis, state.hour, state.minute)
                        if (endsAtMillis <= startsAtMillis) {
                            endsAtMillis = DateFormatters.defaultEndMillis(startsAtMillis)
                        }
                        errorMessage = null
                        activePicker = null
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { activePicker = null }) { Text("Cancel") }
                },
                text = { TimePicker(state = state) }
            )
        }

        DateTimeTarget.END_TIME -> {
            val cal = remember(endsAtMillis) {
                Calendar.getInstance().apply { timeInMillis = endsAtMillis }
            }
            val state = rememberTimePickerState(
                initialHour = cal.get(Calendar.HOUR_OF_DAY),
                initialMinute = cal.get(Calendar.MINUTE)
            )
            AlertDialog(
                onDismissRequest = { activePicker = null },
                confirmButton = {
                    TextButton(onClick = {
                        endsAtMillis = mergeTimeIntoMillis(endsAtMillis, state.hour, state.minute)
                        errorMessage = null
                        activePicker = null
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { activePicker = null }) { Text("Cancel") }
                },
                text = { TimePicker(state = state) }
            )
        }

        null -> Unit
    }

    // Simulated Checkout Sheet (Stripe TODO placeholder)
    if (showCheckoutSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { if (!isSubmitting) showCheckoutSheet = false },
            sheetState = sheetState,
            containerColor = CharcoalSurfaceElevated,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = NeonGreen
                    )
                    Text(
                        text = stringResource(R.string.checkout_sheet_title).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonYellow)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.checkout_demo_badge),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkBlack
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CharcoalDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CharcoalOutline, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (mode == CheckoutMode.LISTING) "3-Day Sale Listing" else "Monthly Subscription",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = if (mode == CheckoutMode.LISTING) {
                                    Pricing.formatUsdFromCents(Pricing.LISTING_PRICE_CENTS)
                                } else {
                                    Pricing.formatUsdFromCents(Pricing.SUBSCRIPTION_PRICE_MONTHLY_CENTS) + "/mo"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonGreen
                            )
                        }
                        Text(
                            text = email.trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB4B4B4)
                        )
                        if (mode == CheckoutMode.LISTING) {
                            Text(
                                text = "$title · $location",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = DateFormatters.formatPosterWhen(startsAtMillis, endsAtMillis),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonYellow
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.checkout_demo_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB4B4B4)
                )

                BrandGradientButton(
                    text = stringResource(R.string.action_complete_checkout),
                    loading = isSubmitting,
                    testTag = "complete_checkout_button",
                    onClick = {
                        isSubmitting = true
                        scope.launch {
                            if (mode == CheckoutMode.LISTING) {
                                val result = onCompleteListingCheckout(
                                    email.trim(),
                                    title.trim(),
                                    location.trim(),
                                    startsAtMillis,
                                    endsAtMillis
                                )
                                isSubmitting = false
                                showCheckoutSheet = false
                                result.onSuccess { listingId ->
                                    onNavigateToSuccess(listingId)
                                }.onFailure { err ->
                                    errorMessage = err.message ?: "Checkout failed"
                                }
                            } else {
                                val result = onCompleteSubscriptionCheckout(email.trim())
                                isSubmitting = false
                                showCheckoutSheet = false
                                result.onSuccess { subEmail ->
                                    onNavigateToAccount(subEmail)
                                }.onFailure { err ->
                                    errorMessage = err.message ?: "Checkout failed"
                                }
                            }
                        }
                    }
                )

                OutlinedButton(
                    onClick = {
                        showCheckoutSheet = false
                        onNavigateToCancel()
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cancel_checkout_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel_checkout),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeToggleButton(
    label: String,
    price: String,
    selected: Boolean,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) InkBlack else PosterSoftGray
    val fg = if (selected) Color.White else InkBlack
    val accent = if (selected) NeonGreen else InkMuted
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NeonOrange else Color(0xFFD4D4D4),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = price,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun DateTimeSelectorGroup(
    label: String,
    millis: Long,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    testTagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = InkBlack
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1.2f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(8.dp))
                    .clickable(onClick = onDateClick)
                    .testTag("${testTagPrefix}_date_button")
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = DateFormatters.formatDateOnly(millis),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = InkBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(0.9f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(8.dp))
                    .clickable(onClick = onTimeClick)
                    .testTag("${testTagPrefix}_time_button")
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = DateFormatters.formatTimeOnly(millis),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = InkBlack,
                    maxLines = 1
                )
            }
        }
    }
}

private fun localToUtcDateMillis(localMillis: Long): Long {
    val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH)
        )
    }
    return utcCal.timeInMillis
}

private fun mergeUtcDateIntoLocalMillis(existingLocalMillis: Long, utcDateMillis: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcDateMillis }
    return Calendar.getInstance().apply {
        timeInMillis = existingLocalMillis
        set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
        set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

private fun mergeTimeIntoMillis(existingMillis: Long, hour: Int, minute: Int): Long {
    return Calendar.getInstance().apply {
        timeInMillis = existingMillis
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
