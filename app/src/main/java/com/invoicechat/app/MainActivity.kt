package com.invoicechat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.invoicechat.app.ui.navigation.AppNavigation
import com.invoicechat.app.ui.theme.EmeraldPrimary
import com.invoicechat.app.ui.theme.InvoiceChatTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as InvoiceChatApp
        val db = app.database
        val repository = app.repository

        setContent {
            val profile by repository.businessProfileFlow.collectAsState(initial = null)

            val accentColor = rememberAccentColor(profile?.accentColorHex)

            InvoiceChatTheme(
                darkTheme = isSystemInDarkTheme(),
                accentColor = accentColor
            ) {
                AppNavigation(db = db, repository = repository)
            }
        }
    }
}

private fun rememberAccentColor(hex: String?): Color {
    return try {
        if (!hex.isNullOrEmpty()) {
            Color(android.graphics.Color.parseColor(hex))
        } else {
            EmeraldPrimary
        }
    } catch (e: Exception) {
        EmeraldPrimary
    }
}
