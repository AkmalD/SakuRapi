package com.sakurapi.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sakurapi.app.R
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens

data class CategoryBadgeColors(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
)

@DrawableRes
fun resolveCategoryIcon(iconKey: String): Int = when (iconKey) {
    "restaurant" -> R.drawable.ic_restaurant
    "shopping_bag" -> R.drawable.ic_shopping_bag
    "favorite" -> R.drawable.ic_favorite
    "local_cafe" -> R.drawable.ic_local_cafe
    "payments" -> R.drawable.ic_payments
    "account_balance_wallet" -> R.drawable.ic_account_balance_wallet
    else -> R.drawable.ic_label
}

@Composable
fun resolveCategoryColors(role: CategoryColorRole): CategoryBadgeColors {
    val scheme = MaterialTheme.colorScheme
    val extended = SakuRapiThemeTokens.extendedColors
    return when (role) {
        CategoryColorRole.PRIMARY -> CategoryBadgeColors(
            accent = scheme.primary,
            container = extended.primarySoft,
            onContainer = extended.onPrimarySoft,
        )
        CategoryColorRole.SECONDARY -> CategoryBadgeColors(
            accent = scheme.secondary,
            container = scheme.secondaryContainer,
            onContainer = scheme.onSecondaryContainer,
        )
        CategoryColorRole.TERTIARY -> CategoryBadgeColors(
            accent = scheme.tertiary,
            container = scheme.tertiaryContainer,
            onContainer = scheme.onTertiaryContainer,
        )
        CategoryColorRole.SUCCESS -> CategoryBadgeColors(
            accent = extended.success,
            container = extended.successContainer,
            onContainer = extended.onSuccessContainer,
        )
    }
}
