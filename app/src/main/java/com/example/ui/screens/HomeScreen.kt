package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.CurriculumData
import com.example.data.DailyPhrase
import com.example.data.FlashcardEntity
import com.example.data.ModuleProgressEntity
import com.example.data.Profession
import com.example.data.UserPreferences
import com.example.ui.components.AiErrorCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.HaibeiLogoMark
import com.example.ui.components.StudyControlsPillRow
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.CardSurface
import com.example.ui.theme.PastelAmber
import com.example.ui.theme.PastelAmberInk
import com.example.ui.theme.PastelIndigo
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintInk
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSkyInk
import com.example.ui.theme.PastelViolet
import com.example.ui.theme.PastelVioletInk
import com.example.ui.theme.PinyinFontFamily
import com.example.ui.theme.PrimaryAccent
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    progressList: List<ModuleProgressEntity>,
    flashcards: List<FlashcardEntity>,
    dailyPhrase: DailyPhrase,
    isRefreshingPhrase: Boolean,
    dailyPhraseError: String?,
    speakingText: String?,
    onChangeProfessionClick: () -> Unit,
    onContinueLearning: (Int) -> Unit,
    onRefreshDailyPhrase: () -> Unit,
    onSpeakMandarin: (String) -> Unit,
    onSaveDailyPhrase: (DailyPhrase) -> Unit,
    onTogglePinyin: () -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    val profession = prefs.profession ?: Profession.GENERAL
    val completedModules = progressList.count { it.isCompleted }
    val masteredCards = flashcards.count { it.isMastered }
    val progressRatio = (completedModules.toFloat() / CurriculumData.modules.size.toFloat()).coerceIn(0f, 1f)
    val nextModule = CurriculumData.modules.find { it.id == prefs.lastModuleId }
        ?: CurriculumData.modules.first()
    val isDailySaved = flashcards.any { it.hanzi == dailyPhrase.hanzi }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HaibeiLogoMark(size = 38.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryDark
                        )
                        Text(
                            text = "Mandarin Bisnis AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText
                        )
                    }
                }

                // Daily Streak Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PastelAmber,
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${prefs.streakDays} Hari",
                            style = MaterialTheme.typography.labelLarge,
                            color = PastelAmberInk
                        )
                    }
                }
            }
        }

        // Hero Banner Card with generated artwork + Profession selector
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_dashboard_1796263795760),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        PrimaryDark.copy(alpha = 0.84f),
                                        PrimaryAccent.copy(alpha = 0.72f),
                                        BrandViolet.copy(alpha = 0.56f)
                                    )
                                )
                            )
                    )

                    Column(modifier = Modifier.padding(20.dp)) {
                        Surface(
                            onClick = onChangeProfessionClick,
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .testTag("change_profession_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Profesi: ${profession.label} • Ubah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Siap kuasai Mandarin kerja dalam 5 menit?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Fokus aktif: ${nextModule.badge} — ${nextModule.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            onClick = { onContinueLearning(nextModule.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("continue_learning_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lanjutkan Belajar",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = PrimaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Progress Overview Metrics Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Progres Belajar Anda",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryDark
                        )
                        Text(
                            text = "$completedModules / ${CurriculumData.modules.size} Modul",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = PrimaryAccent,
                        trackColor = PastelIndigo,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniPill(
                            label = "Daily Streak",
                            value = "${prefs.streakDays} hari",
                            bgColor = PastelAmber,
                            inkColor = PastelAmberInk,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniPill(
                            label = "Flashcard Hafal",
                            value = "$masteredCards / ${flashcards.size}",
                            bgColor = PastelMint,
                            inkColor = PastelMintInk,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Global Study Controls (Pinyin Toggle + Audio Speed 1.0x/0.75x)
        item {
            StudyControlsPillRow(
                showPinyin = prefs.showPinyin,
                speechRate = prefs.speechRate,
                onTogglePinyin = onTogglePinyin,
                onSelectSpeechRate = onSelectSpeechRate
            )
        }

        // Daily Business Phrase (AI-Powered Refresh)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardSurface,
                border = BorderStroke(1.5.dp, PrimaryAccent.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PastelViolet),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = BrandViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Frasa Bisnis Hari Ini",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryDark
                                )
                                Text(
                                    text = "Khusus ${dailyPhrase.professionTag.ifBlank { profession.label }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandViolet
                                )
                            }
                        }

                        Surface(
                            onClick = onRefreshDailyPhrase,
                            enabled = !isRefreshingPhrase,
                            shape = RoundedCornerShape(12.dp),
                            color = PastelIndigo,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("refresh_daily_phrase_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isRefreshingPhrase) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = PrimaryAccent
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = stringResource(R.string.cd_refresh_ai),
                                        tint = PrimaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isRefreshingPhrase) "Membuat..." else "Frasa AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrimaryAccent
                                )
                            }
                        }
                    }

                    if (dailyPhraseError != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AiErrorCard(
                            message = dailyPhraseError,
                            onRetry = onRefreshDailyPhrase
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = dailyPhrase.hanzi,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PrimaryDark
                    )

                    AnimatedVisibility(visible = prefs.showPinyin) {
                        Text(
                            text = dailyPhrase.pinyin,
                            fontFamily = PinyinFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryAccent,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Text(
                        text = dailyPhrase.meaningId,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = SecondaryText,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    if (dailyPhrase.contextNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PastelSky.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tips Kerja: ${dailyPhrase.contextNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PastelSkyInk,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (dailyPhrase.exampleHanzi.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFF),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Contoh Pemakaian",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dailyPhrase.exampleHanzi,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryDark
                                )
                                AnimatedVisibility(visible = prefs.showPinyin) {
                                    Text(
                                        text = dailyPhrase.examplePinyin,
                                        fontFamily = PinyinFontFamily,
                                        fontSize = 13.sp,
                                        color = PrimaryAccent,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Text(
                                    text = dailyPhrase.exampleMeaningId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val speakingThis = speakingText == dailyPhrase.hanzi
                        GradientActionButton(
                            text = if (speakingThis) "Memutar..." else "Dengar Audio",
                            onClick = { onSpeakMandarin(dailyPhrase.hanzi) },
                            modifier = Modifier.weight(1f),
                            testTag = "daily_phrase_audio_button",
                            leadingIcon = {
                                Icon(
                                    imageVector = if (speakingThis) Icons.Default.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_play_audio),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )

                        Surface(
                            onClick = { onSaveDailyPhrase(dailyPhrase) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDailySaved) PastelViolet else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isDailySaved) BrandViolet.copy(alpha = 0.4f) else SubtleBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("daily_phrase_save_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDailySaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(R.string.cd_save_flashcard),
                                    tint = if (isDailySaved) BrandViolet else PrimaryDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isDailySaved) "Tersimpan" else "Simpan",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isDailySaved) BrandViolet else PrimaryDark
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Feature Access Grid
        item {
            Text(
                text = "Akses Cepat Fitur AI",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessTile(
                    title = "5 Modul Pemula",
                    subtitle = "Pinyin, sapaan & Tutor AI",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    bgColor = PastelSky,
                    inkColor = PastelSkyInk,
                    onClick = { onNavigate(AppDestination.MODULES) },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Roleplay AI",
                    subtitle = "Latihan klien & meeting",
                    icon = Icons.Default.ChatBubbleOutline,
                    bgColor = PastelViolet,
                    inkColor = PastelVioletInk,
                    onClick = { onNavigate(AppDestination.ROLEPLAY) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessTile(
                    title = "Chat Kerja AI",
                    subtitle = "Formal & Semi-Formal",
                    icon = Icons.Default.Translate,
                    bgColor = PastelMint,
                    inkColor = PastelMintInk,
                    onClick = { onNavigate(AppDestination.WORK_CHAT) },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Smart Flashcard",
                    subtitle = "${flashcards.size} kartu siap latih",
                    icon = Icons.Default.Style,
                    bgColor = PastelAmber,
                    inkColor = PastelAmberInk,
                    onClick = { onNavigate(AppDestination.FLASHCARDS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun StatMiniPill(
    label: String,
    value: String,
    bgColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.85f))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = inkColor
            )
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    inkColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = inkColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = PrimaryDark)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
        }
    }
}
