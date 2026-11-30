// 역할: 설치된 앱 선택 및 목록 컴포넌트
package com.example.deckphonephone.deck.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.deckphonephone.deck.application.InstalledApp

@Composable
internal fun InstalledAppSelector(
    apps: List<InstalledApp>,
    selectedApp: InstalledApp?,
    isLoading: Boolean,
    onAppSelected: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectableApps = if (
        selectedApp != null && apps.none { it.packageName == selectedApp.packageName }
    ) {
        listOf(selectedApp) + apps
    } else {
        apps
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "설치된 앱",
            style = MaterialTheme.typography.bodyMedium,
            color = DeckUiColors.cardTitle,
        )
        when {
            isLoading -> InstalledAppStatusText("설치된 앱 목록을 불러오는 중입니다.")
            selectableApps.isEmpty() -> InstalledAppStatusText("실행할 수 있는 설치된 앱이 없습니다.")
            else -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                selectableApps.forEach { app ->
                    InstalledAppRow(
                        app = app,
                        selected = selectedApp?.packageName == app.packageName,
                        onClick = { onAppSelected(app) },
                    )
                }
            }
        }
    }
}

@Composable
private fun InstalledAppStatusText(text: String) {
    Surface(
        shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
        color = DeckUiColors.emptyCardContainer,
        border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = DeckUiColors.emptyCardText,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Composable
private fun InstalledAppRow(
    app: InstalledApp,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val iconSizePx = with(LocalDensity.current) { 28.dp.roundToPx() }
    val appIcon: ImageBitmap? = remember(app.packageName, iconSizePx) {
        runCatching {
            context.packageManager
                .getApplicationIcon(app.packageName)
                .toBitmap(width = iconSizePx, height = iconSizePx)
                .asImageBitmap()
        }.getOrNull()
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
        color = if (selected) {
            DeckUiColors.connectedBadgeContainer
        } else {
            DeckUiColors.actionCardContainer
        },
        border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = DeckUiColors.cardBorder,
                    unselectedColor = DeckUiColors.categoryLabel,
                ),
            )
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
            } else {
                Box(modifier = Modifier.size(28.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeckUiColors.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = DeckUiColors.categoryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
