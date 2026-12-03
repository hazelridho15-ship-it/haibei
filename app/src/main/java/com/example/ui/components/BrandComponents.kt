package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrandGradientBrush
import com.example.ui.theme.BrandSkyBlue
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedText
import com.example.ui.theme.PastelIndigo
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSkyInk
import com.example.ui.theme.PastelViolet
import com.example.ui.theme.PastelVioletInk
import com.example.ui.theme.PinyinFontFamily
import com.example.ui.theme.PrimaryAccent
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

/**
 * Geometric seashell + AI sparkle brand emblem for Haibei Mandarin.
 */
@Composable
fun HaibeiLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.28f),
        color = PrimaryDark
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.14f)) {
            val w = this.size.width
            val h = this.size.height

            // Faceted geometric shell fan
            val shellPath = Path().apply {
                moveTo(w * 0.50f, h * 0.90f)
                lineTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.26f, h * 0.22f)
                lineTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.74f, h * 0.22f)
                lineTo(w * 0.86f, h * 0.56f)
                close()
            }
            drawPath(
                path = shellPath,
                brush = Brush.linearGradient(
                    colors = listOf(BrandSkyBlue, PrimaryAccent, BrandViolet),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Crisp geometric inner shell ridges
            val ridgeStroke = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
            drawLine(
                color = Color.White.copy(alpha = 0.88f),
                start = Offset(w * 0.50f, h * 0.84f),
                end = Offset(w * 0.50f, h * 0.20f),
                strokeWidth = ridgeStroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(w * 0.50f, h * 0.84f),
                end = Offset(w * 0.28f, h * 0.34f),
                strokeWidth = w * 0.05f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(w * 0.50f, h * 0.84f),
                end = Offset(w * 0.72f, h * 0.34f),
                strokeWidth = w * 0.05f,
                cap = StrokeCap.Round
            )

            // Minimal AI sparkle dot top-right
            drawCircle(
                color = Color(0xFF93E5FF),
                radius = w * 0.09f,
                center = Offset(w * 0.84f, h * 0.18f)
            )
        }
    }
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "gradient_action_button",
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                brush = if (enabled) BrandGradientBrush else Brush.horizontalGradient(
                    listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

@Composable
fun StudyControlsPillRow(
    showPinyin: Boolean,
    speechRate: Float,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSlow = speechRate < 0.9f
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onTogglePinyin,
            shape = RoundedCornerShape(14.dp),
            color = if (showPinyin) PastelIndigo else CardSurface,
            border = BorderStroke(1.dp, if (showPinyin) PrimaryAccent.copy(alpha = 0.45f) else SubtleBorder),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("toggle_pinyin_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Translate,
                    contentDescription = null,
                    tint = if (showPinyin) PrimaryAccent else SecondaryText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showPinyin) "Pinyin: Tampil" else "Pinyin: Sembunyi",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (showPinyin) PrimaryDark else SecondaryText
                )
            }
        }

        Surface(
            onClick = { onSelectSpeechRate(if (isSlow) 1.0f else 0.75f) },
            shape = RoundedCornerShape(14.dp),
            color = if (isSlow) PastelViolet else PastelSky,
            border = BorderStroke(
                1.dp,
                if (isSlow) BrandViolet.copy(alpha = 0.4f) else BrandSkyBlue.copy(alpha = 0.4f)
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("toggle_speed_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = if (isSlow) PastelVioletInk else PastelSkyInk,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isSlow) "Audio: Lambat 0.75x" else "Audio: Normal 1.0x",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSlow) PastelVioletInk else PastelSkyInk
                )
            }
        }
    }
}

@Composable
fun MandarinPhraseCard(
    hanzi: String,
    pinyin: String,
    meaningId: String,
    showPinyin: Boolean,
    isSpeaking: Boolean,
    isSaved: Boolean,
    onSpeak: () -> Unit,
    onSaveFlashcard: () -> Unit,
    modifier: Modifier = Modifier,
    usageTip: String = "",
    badgeText: String = ""
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (badgeText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PastelSky,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = PastelSkyInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = hanzi,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PrimaryDark
                    )

                    AnimatedVisibility(visible = showPinyin) {
                        Text(
                            text = pinyin,
                            fontFamily = PinyinFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryAccent,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Text(
                        text = meaningId,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = SecondaryText,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onSpeak,
                        shape = CircleShape,
                        color = if (isSpeaking) PrimaryAccent else PastelIndigo,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("audio_play_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_play_audio),
                                tint = if (isSpeaking) Color.White else PrimaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onSaveFlashcard,
                        shape = CircleShape,
                        color = if (isSaved) PastelViolet else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (isSaved) BrandViolet.copy(alpha = 0.4f) else SubtleBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("save_flashcard_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_save_flashcard),
                                tint = if (isSaved) BrandViolet else MutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (usageTip.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF5F7FF),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = usageTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AiErrorCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFEF2F2),
        border = BorderStroke(1.dp, Color(0xFFFECACA))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF991B1B),
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                TextButton(
                    onClick = onRetry,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Coba Lagi", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SmallAudioChip(
    label: String,
    isSpeaking: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSpeaking) PrimaryAccent else PastelIndigo,
            contentColor = if (isSpeaking) Color.White else PrimaryAccent
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = if (isSpeaking) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = stringResource(R.string.cd_play_audio),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}
