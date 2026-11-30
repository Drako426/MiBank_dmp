package com.example.mibank.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.mibank.R

data class ExtraColors(
    val success: Color,
    val successContainer: Color
)

object MiBankTheme {
    val extraColors: ExtraColors
        @Composable
        get() {
            if (darkThemeState.value) {
                return ExtraColors(
                    success = colorResource(id = R.color.success_dark),
                    successContainer = colorResource(id = R.color.success_container_dark)
                )
            } else {
                return ExtraColors(
                    success = colorResource(id = R.color.success_light),
                    successContainer = colorResource(id = R.color.success_container_light)
                )
            }
        }
}

@Composable
fun MiBankTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colorResource(id = R.color.primary_dark),
            onPrimary = colorResource(id = R.color.on_primary_dark),
            primaryContainer = colorResource(id = R.color.primary_container_dark),
            onPrimaryContainer = colorResource(id = R.color.on_primary_container_dark),
            secondary = colorResource(id = R.color.secondary_dark),
            onSecondary = colorResource(id = R.color.on_secondary_dark),
            secondaryContainer = colorResource(id = R.color.secondary_container_dark),
            onSecondaryContainer = colorResource(id = R.color.on_secondary_container_dark),
            background = colorResource(id = R.color.background_dark),
            onBackground = colorResource(id = R.color.on_background_dark),
            surface = colorResource(id = R.color.surface_dark),
            onSurface = colorResource(id = R.color.on_surface_dark),
            onSurfaceVariant = colorResource(id = R.color.on_surface_variant_dark),
            outline = colorResource(id = R.color.outline_dark),
            outlineVariant = colorResource(id = R.color.outline_variant_dark),
            error = colorResource(id = R.color.error_dark)
        )
    } else {
        lightColorScheme(
            primary = colorResource(id = R.color.primary_light),
            onPrimary = colorResource(id = R.color.on_primary_light),
            primaryContainer = colorResource(id = R.color.primary_container_light),
            onPrimaryContainer = colorResource(id = R.color.on_primary_container_light),
            secondary = colorResource(id = R.color.secondary_light),
            onSecondary = colorResource(id = R.color.on_secondary_light),
            secondaryContainer = colorResource(id = R.color.secondary_container_light),
            onSecondaryContainer = colorResource(id = R.color.on_secondary_container_light),
            background = colorResource(id = R.color.background_light),
            onBackground = colorResource(id = R.color.on_background_light),
            surface = colorResource(id = R.color.surface_light),
            onSurface = colorResource(id = R.color.on_surface_light),
            onSurfaceVariant = colorResource(id = R.color.on_surface_variant_light),
            outline = colorResource(id = R.color.outline_light),
            outlineVariant = colorResource(id = R.color.outline_variant_light),
            error = colorResource(id = R.color.error_light)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}