package com.nexgo.wayapos.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext


private val DarkColorScheme = darkColorScheme(
    primary = WayaOrange,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = WayaOrange,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun WayaPOSTheme(
    darkTheme: Boolean = false,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

val primaryButtonColors: ButtonColors
    @Composable
    get() = ButtonDefaults.buttonColors(
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary,
        disabledContainerColor = MaterialTheme.colorScheme.background,
        disabledContentColor = MaterialTheme.colorScheme.primary
    )

val transparentButtonColors: ButtonColors
    @Composable
    get() = ButtonDefaults.buttonColors(
        contentColor = MaterialTheme.colorScheme.onBackground,
        containerColor = transparent,
        disabledContainerColor = transparent,
        disabledContentColor = MaterialTheme.colorScheme.secondary
    )

val transparentPrimaryButtonColors: ButtonColors
    @Composable
    get() = ButtonDefaults.buttonColors(
        contentColor = MaterialTheme.colorScheme.primary,
        containerColor = transparent,
        disabledContainerColor = transparent,
        disabledContentColor = MaterialTheme.colorScheme.secondary
    )


@OptIn(ExperimentalMaterial3Api::class)
val defaultWayaAppbarColors: TopAppBarColors
    @Composable
    get() = TopAppBarDefaults.topAppBarColors(
        titleContentColor = WayaBlack,
        containerColor = White,
        navigationIconContentColor = WayaOrange,
        scrolledContainerColor = White,
        actionIconContentColor = WayaOrange
    )