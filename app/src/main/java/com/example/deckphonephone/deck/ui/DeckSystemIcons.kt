// 역할: 앱 전반에서 사용하는 공용 시스템 정밀 벡터 아이콘(설정, 닫기, 뒤로가기, 추가, 메뉴 점 세 개, 수정 연필, 폴더) 컴포넌트
package com.example.deckphonephone.deck.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 정밀 톱니바퀴 설정 아이콘 (조약돌 키캡 테마 맞춤형 8-Gear)
 */
@Composable
internal fun SettingsGearIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.5.dp.toPx()
        val center = Offset(w * 0.50f, h * 0.50f)

        // 8개 방사형 라운드 톱니 (Teeth)
        val innerR = w * 0.28f
        val outerR = w * 0.44f
        for (i in 0 until 8) {
            val angle = (i * 45f) * (PI.toFloat() / 180f)
            val dirX = cos(angle)
            val dirY = sin(angle)
            drawLine(
                color = tint,
                start = Offset(center.x + dirX * innerR, center.y + dirY * innerR),
                end = Offset(center.x + dirX * outerR, center.y + dirY * outerR),
                strokeWidth = strokeWidth * 1.4f,
                cap = StrokeCap.Round,
            )
        }

        // 중앙 기어 바디 원 (Outer Rim)
        drawCircle(
            color = tint,
            radius = innerR,
            center = center,
            style = Stroke(width = strokeWidth),
        )

        // 중앙 홀 원 (Inner Hole)
        drawCircle(
            color = tint,
            radius = w * 0.13f,
            center = center,
            style = Stroke(width = strokeWidth),
        )
    }
}

/**
 * 정밀 닫기 (X) 아이콘
 */
@Composable
internal fun CloseIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val pad = w * 0.22f

        drawLine(
            color = tint,
            start = Offset(pad, pad),
            end = Offset(w - pad, h - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w - pad, pad),
            end = Offset(pad, h - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * 정밀 뒤로가기 화살표 아이콘 (45도 대칭 날개)
 */
@Composable
internal fun BackArrowIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Spacer(
        modifier = modifier
            .size(18.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokeWidth = 1.8.dp.toPx()
                val startX = w * 0.24f
                val endX = w * 0.76f
                val centerY = h * 0.50f
                val arrowSpanX = w * 0.24f
                val arrowSpanY = h * 0.24f
                val lineStart = Offset(startX, centerY)
                val lineEnd = Offset(endX, centerY)
                val path = Path().apply {
                    moveTo(startX + arrowSpanX, centerY - arrowSpanY)
                    lineTo(startX, centerY)
                    lineTo(startX + arrowSpanX, centerY + arrowSpanY)
                }
                val pathStroke = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )

                onDrawBehind {
                    drawLine(
                        color = tint,
                        start = lineStart,
                        end = lineEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                    drawPath(path = path, color = tint, style = pathStroke)
                }
            },
    )
}

/**
 * 정밀 추가 (+) 아이콘
 */
@Composable
internal fun AddIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()
        val pad = w * 0.20f

        // 가로선
        drawLine(
            color = tint,
            start = Offset(pad, h * 0.50f),
            end = Offset(w - pad, h * 0.50f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        // 세로선
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, pad),
            end = Offset(w * 0.50f, h - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * 정밀 세로 점 세 개 (⋮) 더보기 메뉴 아이콘
 */
@Composable
internal fun MoreVertIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val dotRadius = 1.6.dp.toPx()
        val cx = w * 0.50f

        drawCircle(color = tint, radius = dotRadius, center = Offset(cx, h * 0.22f))
        drawCircle(color = tint, radius = dotRadius, center = Offset(cx, h * 0.50f))
        drawCircle(color = tint, radius = dotRadius, center = Offset(cx, h * 0.78f))
    }
}

/**
 * 정밀 수정/연필 아이콘 (45도 대칭 펜)
 */
@Composable
internal fun EditPencilIcon(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val strokeWidth = 1.5.dp.toPx()
                val stroke = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
                val bodyPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.66f)
                    lineTo(w * 0.66f, h * 0.22f)
                    lineTo(w * 0.78f, h * 0.34f)
                    lineTo(w * 0.34f, h * 0.78f)
                    close()
                }
                val tipPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.66f)
                    lineTo(w * 0.14f, h * 0.86f)
                    lineTo(w * 0.34f, h * 0.78f)
                }
                val capLineStart = Offset(w * 0.56f, h * 0.32f)
                val capLineEnd = Offset(w * 0.68f, h * 0.44f)
                val capStrokeWidth = strokeWidth * 0.8f

                onDrawBehind {
                    drawPath(path = bodyPath, color = tint, style = stroke)
                    drawPath(path = tipPath, color = tint, style = stroke)
                    drawLine(
                        color = tint,
                        start = capLineStart,
                        end = capLineEnd,
                        strokeWidth = capStrokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            },
    )
}

/**
 * 조약돌 테마 맞춤형 카테고리 폴더 아이콘
 */
@Composable
internal fun CategoryFolderIcon(
    modifier: Modifier = Modifier,
    tint: Color = DeckUiColors.categoryLabel,
) {
    Spacer(
        modifier = modifier
            .size(width = 16.dp, height = 13.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val corner = 1.4.dp.toPx()
                val path = Path().apply {
                    moveTo(corner, 0f)
                    lineTo(w * 0.40f - corner, 0f)
                    quadraticTo(w * 0.40f, 0f, w * 0.46f, h * 0.24f)
                    lineTo(w - corner, h * 0.24f)
                    quadraticTo(w, h * 0.24f, w, h * 0.24f + corner)
                    lineTo(w, h - corner)
                    quadraticTo(w, h, w - corner, h)
                    lineTo(corner, h)
                    quadraticTo(0f, h, 0f, h - corner)
                    lineTo(0f, corner)
                    quadraticTo(0f, 0f, corner, 0f)
                    close()
                }

                onDrawBehind {
                    drawPath(path = path, color = tint)
                }
            },
    )
}
