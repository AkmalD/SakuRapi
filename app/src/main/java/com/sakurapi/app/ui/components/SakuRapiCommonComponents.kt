package com.sakurapi.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sakurapi.app.R
import com.sakurapi.app.ui.theme.SakuRapiMotion
import com.sakurapi.app.ui.theme.SakuRapiThemeTokens

data class SegmentedTabOption(
    val label: String,
    @DrawableRes val iconRes: Int? = null,
)

@Composable
fun SegmentedTabBar(
    options: List<SegmentedTabOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    verticalItemPadding: Dp = 8.dp,
) {
    val spacing = SakuRapiThemeTokens.spacing

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.gutterXs),
            horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == selectedIndex
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(durationMillis = SakuRapiMotion.StateChangeDurationMs),
                    label = "segment_bg_$index",
                )
                val fgColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(durationMillis = SakuRapiMotion.StateChangeDurationMs),
                    label = "segment_fg_$index",
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(bgColor)
                        .clickable { onSelect(index) }
                        .padding(horizontal = spacing.gutterXs, vertical = verticalItemPadding),
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (option.iconRes != null) {
                        Icon(
                            painter = painterResource(id = option.iconRes),
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = option.label,
                        style = textStyle,
                        color = fgColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int = R.drawable.ic_savings,
    modifier: Modifier = Modifier,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.gutterXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.gutterSm),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(extended.primarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = extended.onPrimarySoft,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun StatusToastBanner(
    visible: Boolean,
    message: String,
    isError: Boolean = false,
    @DrawableRes iconRes: Int = R.drawable.ic_check_circle,
    modifier: Modifier = Modifier,
) {
    val spacing = SakuRapiThemeTokens.spacing
    val extended = SakuRapiThemeTokens.extendedColors

    val containerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        extended.successContainer
    }
    val contentColor = if (isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        extended.onSuccessContainer
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(SakuRapiMotion.SurfaceEnterDurationMs)),
        exit = fadeOut(animationSpec = tween(SakuRapiMotion.SurfaceExitDurationMs)),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = containerColor,
            contentColor = contentColor,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.gutterLg, vertical = spacing.gutterMd),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
