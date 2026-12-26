package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BrandGradientButton
import com.example.ui.components.BrandGradientText
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalOutline
import com.example.ui.theme.CharcoalSurfaceElevated
import com.example.ui.theme.InkOnDarkMuted
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange

@Composable
fun CheckoutCancelScreen(onReturnHome: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CharcoalSurfaceElevated,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .border(1.dp, CharcoalOutline, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = NeonOrange,
                    modifier = Modifier.size(48.dp)
                )
                BrandGradientText(
                    text = stringResource(R.string.cancel_heading).uppercase(),
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = stringResource(R.string.cancel_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkOnDarkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                BrandGradientButton(
                    text = stringResource(R.string.action_return_home),
                    onClick = onReturnHome,
                    testTag = "cancel_return_home_button"
                )
            }
        }
    }
}

@Composable
fun AccountScreen(
    email: String,
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CharcoalSurfaceElevated,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .border(1.dp, CharcoalOutline, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(48.dp)
                )
                BrandGradientText(
                    text = stringResource(R.string.account_heading).uppercase(),
                    style = MaterialTheme.typography.headlineLarge
                )
                if (email.isNotBlank()) {
                    Text(
                        text = email,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Text(
                    text = stringResource(R.string.account_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkOnDarkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                BrandGradientButton(
                    text = stringResource(R.string.action_return_home),
                    onClick = onReturnHome,
                    testTag = "account_return_home_button"
                )
            }
        }
    }
}
