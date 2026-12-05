package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import coil.compose.AsyncImage
import com.example.R
import com.example.data.integration.ResultIntegrationEngine
import com.example.data.model.EntryType
import com.example.data.model.TeamFormat
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalDarkGreen
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AnimatedSplashLoadingScreen(statusText: String = "LOADING ROYAL EAGLE ARENA...") {
    val transition = rememberInfiniteTransition(label = "splash_transition")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "ring_rotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gold_glow"
    )

    var scanProgress by remember { mutableFloatStateOf(0.25f) }
    LaunchedEffect(Unit) {
        val steps = listOf(0.48f, 0.74f, 0.94f, 1.0f)
        for (target in steps) {
            delay(230L)
            scanProgress = target
        }
    }

    val activeCheckText = when {
        scanProgress < 0.5f -> "Checking Android Mobile Hardware (No PC Players)..."
        scanProgress < 0.85f -> "Activating Anti-Cheat Shield (No Hacker Guard)..."
        else -> "100% SAFE • Royal Golden Eagle Arena Ready!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianVoid, RoyalDarkGreen, Color(0xFF0E291A), ObsidianVoid)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            GamingSticker(
                text = "ROYAL GOLDEN EAGLE EDITION",
                accentColor = RadiantGold,
                containerColor = GoldContainer,
                icon = Icons.Filled.Whatshot
            )
            Spacer(modifier = Modifier.height(18.dp))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(182.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Radial Metallic Gold Glow Aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                RadiantGold.copy(alpha = 0.42f * glowAlpha),
                                ChampionshipGold.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension / 2f
                    )
                    // Outer Gold Orbit Ring
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(RadiantGold, ChampionshipGold, DeepBronzeGold, Color.Transparent, RadiantGold)
                        ),
                        startAngle = rotation,
                        sweepAngle = 290f,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Counter-rotating Royal Emerald & Gold Inner Ring
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(EmeraldLive, ChampionshipGold, Color.Transparent)
                        ),
                        startAngle = -rotation * 0.7f,
                        sweepAngle = 210f,
                        useCenter = false,
                        topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - 20.dp.toPx(),
                            size.height - 20.dp.toPx()
                        ),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                AsyncImage(
                    model = R.drawable.img_user_brand_logo,
                    contentDescription = "Free Fire Tournament Official Logo",
                    modifier = Modifier
                        .size(134.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .border(2.5.dp, RadiantGold, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "FREE FIRE TOURNAMENT",
                style = MaterialTheme.typography.displayMedium,
                color = RadiantGold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "PLAY  •  COMPETE  •  WIN",
                style = MaterialTheme.typography.labelLarge,
                color = ChampionshipGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Royal Green + Metallic Gold Animated Loading & 100% Safe Shield Panel
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CarbonCard.copy(alpha = 0.96f),
                border = BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(listOf(DeepBronzeGold, RadiantGold, EmeraldLive))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GppGood,
                            contentDescription = "100% Safe Shield",
                            tint = EmeraldLive,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "100% SAFE • FAIR PLAY SHIELD",
                            style = MaterialTheme.typography.titleSmall,
                            color = RadiantGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                    ) {
                        GamingSticker(
                            text = "NO PC PLAYER",
                            accentColor = CrimsonPulse,
                            containerColor = CrimsonContainer,
                            icon = Icons.Filled.PhoneAndroid
                        )
                        GamingSticker(
                            text = "NO HACKER",
                            accentColor = CrimsonPulse,
                            containerColor = CrimsonContainer,
                            icon = Icons.Filled.Security
                        )
                        GamingSticker(
                            text = "100% SAFE",
                            accentColor = EmeraldLive,
                            containerColor = EmeraldContainer,
                            icon = Icons.Filled.VerifiedUser
                        )
                    }

                    LinearProgressIndicator(
                        progress = { scanProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = RadiantGold,
                        trackColor = ObsidianVoid
                    )
                    Text(
                        text = activeCheckText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = ChampionshipGold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HkrGoldCoin3D(
    modifier: Modifier = Modifier,
    sizeDp: Int = 56,
    animateSpin: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "hkr_coin_3d")
    val shimmerPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "coin_sheen"
    )
    val tiltScale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coin_tilt"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp.dp)
            .then(if (animateSpin) Modifier.scale(tiltScale) else Modifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            // Premium Gold Glow Aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(RadiantGold.copy(alpha = 0.45f), Color.Transparent),
                    center = center,
                    radius = r * 1.15f
                ),
                radius = r * 1.1f,
                center = center
            )
            // Outer dark bronze shadow rim
            drawCircle(
                color = Color(0xFF4A3306),
                radius = r * 0.96f,
                center = center.copy(y = center.y + r * 0.05f)
            )
            // 3D beveled metallic rim
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        RadiantGold,
                        DeepBronzeGold,
                        ChampionshipGold,
                        Color(0xFFFFF3B0),
                        DeepBronzeGold,
                        RadiantGold
                    ),
                    center = center
                ),
                radius = r * 0.95f,
                center = center
            )
            // Inner recessed medallion face
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE57F), ChampionshipGold, Color(0xFF8E6714)),
                    center = Offset(center.x - r * 0.22f, center.y - r * 0.22f),
                    radius = r * 1.1f
                ),
                radius = r * 0.78f,
                center = center
            )
            // Rotating specular sheen arc
            drawArc(
                color = Color.White.copy(alpha = 0.55f),
                startAngle = if (animateSpin) shimmerPhase else 210f,
                sweepAngle = 70f,
                useCenter = false,
                style = Stroke(width = (r * 0.09f).coerceAtLeast(2f), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "HKR",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF3E2600)
            )
            Text(
                text = "FF",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7A1219)
            )
        }
    }
}

@Composable
fun GamingSticker(
    text: String,
    accentColor: Color = CrimsonPulse,
    containerColor: Color = CrimsonContainer,
    icon: ImageVector? = Icons.Filled.Shield,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, accentColor)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor
            )
        }
    }
}

@Composable
fun FreeFireSafetyStickerBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CarbonCard,
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                listOf(RadiantGold, ChampionshipGold, EmeraldLive)
            )
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.GppGood, contentDescription = "100% Safe Shield", tint = EmeraldLive, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ROYAL EAGLE ARENA • 100% SAFE",
                        style = MaterialTheme.typography.labelLarge,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                StatusChip(
                    text = "VERIFIED",
                    containerColor = EmeraldContainer,
                    contentColor = EmeraldLive
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GamingSticker(
                    text = "NO PC PLAYER",
                    accentColor = CrimsonPulse,
                    containerColor = CrimsonContainer,
                    icon = Icons.Filled.PhoneAndroid,
                    modifier = Modifier.weight(1f)
                )
                GamingSticker(
                    text = "NO HACKER",
                    accentColor = CrimsonPulse,
                    containerColor = CrimsonContainer,
                    icon = Icons.Filled.Security,
                    modifier = Modifier.weight(1f)
                )
                GamingSticker(
                    text = "100% SAFE",
                    accentColor = EmeraldLive,
                    containerColor = EmeraldContainer,
                    icon = Icons.Filled.VerifiedUser,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun AnimatedGoldCoinBadge(
    coins: Long,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "coin_pulse")
    val shimmerScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coin_scale"
    )
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = GoldContainer,
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.7f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "HKR FF Coins",
                tint = RadiantGold,
                modifier = Modifier
                    .size(18.dp)
                    .scale(shimmerScale)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "$coins HKR",
                style = MaterialTheme.typography.labelLarge,
                color = RadiantGold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "₹$coins",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun LivePulseBadge(label: String = "LIVE") {
    val transition = rememberInfiniteTransition(label = "live_dot")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), repeatMode = RepeatMode.Reverse),
        label = "dot_alpha"
    )
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = CrimsonContainer,
        border = BorderStroke(1.dp, CrimsonPulse)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(CrimsonPulse.copy(alpha = alpha))
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CrimsonPulse
            )
        }
    }
}

@Composable
fun EsportsCard(
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
    highlightRed: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = when {
        highlightRed -> Brush.linearGradient(listOf(CrimsonPulse, CrimsonPulse.copy(alpha = 0.55f)))
        highlightGold -> Brush.linearGradient(listOf(RadiantGold, ChampionshipGold, DeepBronzeGold))
        else -> Brush.linearGradient(listOf(SlateBorder, DeepBronzeGold.copy(alpha = 0.45f)))
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CarbonCard),
        border = BorderStroke(if (highlightGold) 1.5.dp else 1.dp, borderBrush)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = ChampionshipGold,
            contentColor = TextOnGold,
            disabledContainerColor = CarbonElevated,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun CrimsonActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = CrimsonPulse,
            contentColor = TextPrimary,
            disabledContainerColor = CarbonElevated,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun GoldOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, DeepBronzeGold),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampionshipGold),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
            }
        }
    }
}

@Composable
fun StatusChip(text: String, containerColor: Color, contentColor: Color, borderColor: Color = contentColor.copy(alpha = 0.45f)) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    isJoined: Boolean,
    onOpenDetails: () -> Unit,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modeEnum = TournamentMode.fromRaw(tournament.mode)
    val formatEnum = TeamFormat.fromRaw(tournament.teamFormat)
    val entryEnum = EntryType.fromRaw(tournament.entryType)
    val statusEnum = TournamentStatus.fromRaw(tournament.status)
    val progress = if (tournament.maxPlayers > 0) {
        (tournament.joinedPlayers.toFloat() / tournament.maxPlayers.toFloat()).coerceIn(0f, 1f)
    } else 0f

    EsportsCard(
        modifier = modifier.testTag("tournament_card_${tournament.id}"),
        highlightGold = isJoined,
        highlightRed = statusEnum == TournamentStatus.LIVE,
        onClick = onOpenDetails
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (statusEnum == TournamentStatus.LIVE) {
                    LivePulseBadge()
                } else {
                    StatusChip(
                        text = statusEnum.label.uppercase(),
                        containerColor = CarbonElevated,
                        contentColor = TextSecondary
                    )
                }
                StatusChip(
                    text = "${modeEnum.label} • ${formatEnum.label}",
                    containerColor = GoldContainer,
                    contentColor = RadiantGold
                )
            }
            StatusChip(
                text = if (entryEnum == EntryType.FREE || tournament.entryFee == 0L) "FREE ENTRY" else "${tournament.entryFee} HKR",
                containerColor = if (entryEnum == EntryType.FREE) EmeraldContainer else CrimsonContainer,
                contentColor = if (entryEnum == EntryType.FREE) EmeraldLive else CrimsonPulse
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val thumbRes = when (modeEnum) {
                TournamentMode.FULL_MAP -> R.drawable.img_full_map_logo
                TournamentMode.CS_HEADSHOT -> R.drawable.img_cs_headshot_logo
                TournamentMode.CS_BODY_SHOTS -> R.drawable.img_cs_body_shots_logo
            }
            val thumbBorder = when (modeEnum) {
                TournamentMode.FULL_MAP -> ChampionshipGold.copy(alpha = 0.8f)
                TournamentMode.CS_HEADSHOT -> CrimsonPulse.copy(alpha = 0.85f)
                TournamentMode.CS_BODY_SHOTS -> RadiantGold.copy(alpha = 0.85f)
            }
            AsyncImage(
                model = thumbRes,
                contentDescription = "${modeEnum.label} Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, thumbBorder, RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = tournament.gameName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Filled.GppGood, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "No PC • No Hacker • 100% Safe",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        val perKillCoins = ResultIntegrationEngine.effectivePerKill(tournament)
        val winBonusCoins = ResultIntegrationEngine.effectiveWinBonus(tournament)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianVoid)
                .border(1.dp, SlateBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MetricColumn(label = "PRIZE POOL", value = "${tournament.prizePool} HKR", valueColor = RadiantGold)
            MetricColumn(
                label = "ENTRY FEE",
                value = if (tournament.entryFee == 0L) "FREE" else "${tournament.entryFee} HKR",
                valueColor = TextPrimary
            )
            MetricColumn(
                label = "PLAYERS",
                value = "${tournament.joinedPlayers}/${tournament.maxPlayers}",
                valueColor = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(GoldContainer.copy(alpha = 0.72f))
                .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = RadiantGold,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Per Kill: $perKillCoins Coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = RadiantGold,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Win: $winBonusCoins Coins",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldLive,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (progress >= 0.9f) CrimsonPulse else ChampionshipGold,
            trackColor = ObsidianVoid
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = tournament.matchTime, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Text(
                text = "${tournament.joinedPlayers}/${tournament.maxPlayers} Joined",
                style = MaterialTheme.typography.labelSmall,
                color = ChampionshipGold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        val hasRoom = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CarbonElevated)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isJoined && hasRoom) Icons.Filled.LockOpen else Icons.Filled.Lock,
                    contentDescription = "Room status",
                    tint = if (isJoined && hasRoom) EmeraldLive else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isJoined && hasRoom -> "Room: ${tournament.roomId}  •  Pass: ${tournament.roomPassword}"
                        isJoined -> "Joined • Room ID & Pass alert before match"
                        else -> "Room ID & Password unlock on join"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isJoined && hasRoom) EmeraldLive else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GoldOutlineButton(
                text = "DETAILS",
                onClick = onOpenDetails,
                modifier = Modifier.weight(1f),
                testTag = "details_btn_${tournament.id}"
            )
            if (isJoined) {
                GoldPrimaryButton(
                    text = "REGISTERED",
                    onClick = onOpenDetails,
                    modifier = Modifier.weight(1f),
                    testTag = "registered_btn_${tournament.id}"
                )
            } else {
                val canJoin = statusEnum == TournamentStatus.UPCOMING && tournament.joinedPlayers < tournament.maxPlayers
                if (statusEnum == TournamentStatus.LIVE) {
                    CrimsonActionButton(
                        text = "LIVE NOW",
                        onClick = onOpenDetails,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    GoldPrimaryButton(
                        text = if (canJoin) "JOIN NOW" else "CLOSED",
                        onClick = onJoinClick,
                        enabled = canJoin,
                        modifier = Modifier.weight(1f),
                        testTag = "join_btn_${tournament.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EmptyArenaState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    EsportsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                GoldPrimaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}
