// 역할: 설치된 앱 선택 및 앱 서랍형 목록 컴포넌트
package com.example.deckphonephone.deck.ui

import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.deckphonephone.deck.application.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class AppIconCacheKey(
    val packageName: String,
    val sizePx: Int,
)

private val AppIconMemoryCache = LruCache<AppIconCacheKey, ImageBitmap>(128)
private val AppFallbackIconShape = RoundedCornerShape(12.dp)

@Composable
internal fun InstalledAppSelector(
    apps: List<InstalledApp>,
    selectedApp: InstalledApp?,
    isLoading: Boolean,
    onAppSelected: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val selectableApps = remember(apps, selectedApp) {
        if (selectedApp != null && apps.none { it.packageName == selectedApp.packageName }) {
            listOf(selectedApp) + apps
        } else {
            apps
        }
    }
    val matchingApps = remember(selectableApps, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            selectableApps
        } else {
            selectableApps.filter { app -> app.label.contains(query, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "설치된 앱",
            style = MaterialTheme.typography.bodyMedium,
            color = DeckUiColors.cardTitle,
            fontWeight = FontWeight.SemiBold,
        )
        when {
            isLoading -> InstalledAppStatusText("설치된 앱 목록을 불러오는 중입니다.")
            selectableApps.isEmpty() -> InstalledAppStatusText("실행할 수 있는 설치된 앱이 없습니다.")
            else -> {
                DeckTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "앱 이름 검색",
                    placeholder = "앱 이름을 입력하세요",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
                if (matchingApps.isEmpty()) {
                    InstalledAppStatusText("검색 결과가 없습니다.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 80.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                    ) {
                        items(
                            items = matchingApps,
                            key = InstalledApp::packageName,
                            contentType = { "installed_app" },
                        ) { app ->
                            InstalledAppTile(
                                app = app,
                                selected = selectedApp?.packageName == app.packageName,
                                onClick = { onAppSelected(app) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledAppStatusText(text: String) {
    Surface(
        shape = DeckUiColors.cardShape,
        color = DeckUiColors.emptyCardContainer,
        border = DeckUiColors.cardBorderStroke,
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
private fun InstalledAppTile(
    app: InstalledApp,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = DeckUiColors.cardShape,
        color = if (selected) {
            DeckUiColors.connectedBadgeContainer
        } else {
            DeckUiColors.actionCardContainer
        },
        border = DeckUiColors.cardBorderStroke,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .semantics { this.selected = selected },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InstalledAppIcon(app = app, modifier = Modifier.size(48.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = DeckUiColors.cardTitle,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .background(DeckUiColors.cardBorder, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun InstalledAppIcon(
    app: InstalledApp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current.applicationContext
    val iconSizePx = with(LocalDensity.current) { 48.dp.roundToPx() }
    val cacheKey = remember(app.packageName, iconSizePx) {
        AppIconCacheKey(packageName = app.packageName, sizePx = iconSizePx)
    }
    val cachedIcon = remember(cacheKey) { AppIconMemoryCache.get(cacheKey) }
    val appIcon by produceState<ImageBitmap?>(
        initialValue = cachedIcon,
        context,
        cacheKey,
    ) {
        if (value != null) return@produceState
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                context.packageManager
                    .getApplicationIcon(app.packageName)
                    .toBitmap(width = iconSizePx, height = iconSizePx)
                    .asImageBitmap()
            }.getOrNull()
        }
        if (loaded != null) {
            AppIconMemoryCache.put(cacheKey, loaded)
            value = loaded
        }
    }

    if (appIcon != null) {
        Image(
            bitmap = appIcon!!,
            contentDescription = null,
            modifier = modifier,
        )
    } else {
        Box(
            modifier = modifier.background(
                color = DeckUiColors.categoryScreenBackground,
                shape = AppFallbackIconShape,
            ),
        ) {
            ActionCardTypeIcon(
                type = ActionCardType.LaunchApp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(26.dp),
                tint = DeckUiColors.categoryLabel,
            )
        }
    }
}
