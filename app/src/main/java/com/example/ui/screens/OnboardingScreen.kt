package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Profession
import com.example.ui.components.GradientActionButton
import com.example.ui.components.HaibeiLogoMark
import com.example.ui.theme.BackgroundTint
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
import com.example.ui.theme.PrimaryAccent
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

@Composable
fun OnboardingScreen(
    initialProfession: Profession? = null,
    onConfirmProfession: (Profession) -> Unit
) {
    var selected by remember { mutableStateOf(initialProfession ?: Profession.SALES_MARKETING) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundTint)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HaibeiLogoMark(size = 42.dp)
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryDark
                    )
                    Text(
                        text = "Mandarin Bisnis Berbasis AI",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_welcome_1796263796310),
                    contentDescription = stringResource(R.string.cd_onboarding_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Personalisasi Mandarin Sesuai Bidang Kerja Anda",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pilih profesi Anda agar seluruh contoh frasa harian, kuis, dan simulasi AI langsung relevan untuk sesi belajar 5–10 menit di sela kesibukan kerja.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(16.dp))

            Profession.entries.forEach { profession ->
                ProfessionOptionCard(
                    profession = profession,
                    isSelected = selected == profession,
                    onClick = { selected = profession }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            GradientActionButton(
                text = "Mulai Belajar Sekarang",
                onClick = { onConfirmProfession(selected) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "onboarding_start_button",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ProfessionOptionCard(
    profession: Profession,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val (icon, bgColor, inkColor) = professionStyle(profession)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) PastelIndigo else CardSurface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PrimaryAccent else SubtleBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profession_option_${profession.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = inkColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profession.label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryDark
                )
                Text(
                    text = profession.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = PrimaryAccent,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0))
                )
            }
        }
    }
}

private fun professionStyle(profession: Profession): Triple<ImageVector, Color, Color> = when (profession) {
    Profession.SALES_MARKETING -> Triple(Icons.Default.TrendingUp, PastelSky, PastelSkyInk)
    Profession.HR_ADMIN -> Triple(Icons.Default.Groups, PastelViolet, PastelVioletInk)
    Profession.IT_PRODUCT -> Triple(Icons.Default.Code, PastelMint, PastelMintInk)
    Profession.OPERATIONS_SUPPLY -> Triple(Icons.Default.LocalShipping, PastelAmber, PastelAmberInk)
    Profession.GENERAL -> Triple(Icons.Default.BusinessCenter, PastelIndigo, PrimaryAccent)
}
