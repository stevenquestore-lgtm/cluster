package com.bloodchaos.clusterban

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Люкс новогодняя палитра: Глубокий Обсидиан + Изумрудная Ночь + Шампань Золото + Рубин
private val ObsidianNight = Color(0xFF06090F)
private val EmeraldAbyss = Color(0xFF0A1916)
private val VelvetDark = Color(0xFF080C14)
private val ChampagneGold = Color(0xFFEDD08A)
private val AntiqueGold = Color(0xFFD4AF37)
private val EmeraldGlow = Color(0xFF18C988)
private val RubyCrimson = Color(0xFFE5485D)
private val GlassCardDark = Color(0xFF101722)
private val GlassCardActive = Color(0xFF142620)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BloodchaosLuxuryApp()
        }
    }
}

private data class SnowFlake(
    val xRatio: Float,
    val speed: Float,
    val radius: Float,
    val swayAmp: Float,
    val phase: Float,
    val isGold: Boolean,
    val isStar: Boolean
)

@Composable
fun BloodchaosLuxuryApp() {
    val context = LocalContext.current
    val isVpnRunning by FilterState.isVpnRunning

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val intent = Intent(context, BlitzVpnService::class.java).apply {
                action = BlitzVpnService.ACTION_START
            }
            context.startService(intent)
        }
    }

    val daysUntilNewYear = remember {
        val today = LocalDate.now()
        val nextNewYear = LocalDate.of(today.year + 1, 1, 1)
        ChronoUnit.DAYS.between(today, nextNewYear).coerceAtLeast(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianNight, EmeraldAbyss, VelvetDark)
                )
            )
    ) {
        // Анимированный люкс снегопад и золотые искорки
        LuxuryWinterParticles()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Заголовок и новогодний счетчик
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GoldStarBadge(size = 14)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LUXURY WINTER EDITION",
                            color = ChampagneGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bloodchaos cluster ban",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ChampagneGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ДО НОВОГО ГОДА",
                            color = ChampagneGold.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "$daysUntilNewYear дн.",
                            color = ChampagneGold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Статус локального VPN-фильтра
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isVpnRunning) EmeraldGlow.copy(alpha = 0.12f) else GlassCardDark.copy(alpha = 0.85f),
                border = BorderStroke(
                    1.dp,
                    if (isVpnRunning) EmeraldGlow.copy(alpha = 0.55f) else ChampagneGold.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isVpnRunning) EmeraldGlow else ChampagneGold)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isVpnRunning)
                            "VPN-фильтр активен. Перезапусти Tanks Blitz, если игра уже открыта."
                        else
                            "Выбери кластеры нажатием и запусти локальный VPN-фильтр.",
                        color = Color(0xFFE7ECF2),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Быстрые пресеты: оставить только один кластер или заблокировать все
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PresetChip(
                    label = "Только RU C2",
                    modifier = Modifier.weight(1f),
                    onClick = { FilterState.allowOnlyCluster("login2.tanksblitz.ru") }
                )
                PresetChip(
                    label = "Только RU C3",
                    modifier = Modifier.weight(1f),
                    onClick = { FilterState.allowOnlyCluster("login3.tanksblitz.ru") }
                )
                PresetChip(
                    label = "Бан всех",
                    modifier = Modifier.weight(1f),
                    onClick = { FilterState.blockAllClusters() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Список кластеров RU C0 - RU C4 (без проверки пинга)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                items(FilterState.clusters) { cluster ->
                    val isBlocked = FilterState.blockedMap[cluster.host] == true
                    ClusterCard(
                        cluster = cluster,
                        isBlocked = isBlocked,
                        onToggle = {
                            FilterState.blockedMap[cluster.host] = !isBlocked
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Главная кнопка запуска / остановки VPN
            Button(
                onClick = {
                    if (isVpnRunning) {
                        val stopIntent = Intent(context, BlitzVpnService::class.java).apply {
                            action = BlitzVpnService.ACTION_STOP
                        }
                        context.startService(stopIntent)
                    } else {
                        val prepareIntent = VpnService.prepare(context)
                        if (prepareIntent != null) {
                            vpnPermissionLauncher.launch(prepareIntent)
                        } else {
                            val startIntent = Intent(context, BlitzVpnService::class.java).apply {
                                action = BlitzVpnService.ACTION_START
                            }
                            context.startService(startIntent)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(18.dp, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isVpnRunning)
                                    listOf(Color(0xFF962534), RubyCrimson)
                                else
                                    listOf(AntiqueGold, ChampagneGold)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isVpnRunning) "ОСТАНОВИТЬ VPN-ФИЛЬТР" else "ЗАПУСТИТЬ VPN-ФИЛЬТР",
                        color = if (isVpnRunning) Color.White else Color(0xFF151109),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = GlassCardDark.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.28f))
    ) {
        Box(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = ChampagneGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ClusterCard(
    cluster: ClusterInfo,
    isBlocked: Boolean,
    onToggle: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isBlocked) RubyCrimson.copy(alpha = 0.45f) else ChampagneGold,
        label = "cardBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isBlocked) GlassCardDark.copy(alpha = 0.82f) else GlassCardActive.copy(alpha = 0.94f),
        label = "cardBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onToggle() },
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isBlocked) 1.dp else 1.5.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isBlocked) RubyCrimson.copy(alpha = 0.16f)
                            else ChampagneGold.copy(alpha = 0.20f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBlocked) "✕" else "✦",
                        color = if (isBlocked) RubyCrimson else ChampagneGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cluster.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = cluster.region,
                            color = ChampagneGold.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${cluster.host}:20016",
                        color = Color(0xFF93A1B2),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (isBlocked) "ЗАБЛОКИРОВАН" else "ДОСТУПЕН",
                color = if (isBlocked) RubyCrimson else EmeraldGlow,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun GoldStarBadge(size: Int) {
    Canvas(modifier = Modifier.size(size.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension / 2f
        val innerR = outerR * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = -PI / 2.0 + i * (PI / 5.0)
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = ChampagneGold)
    }
}

@Composable
private fun LuxuryWinterParticles() {
    val flakes = remember {
        List(48) {
            SnowFlake(
                xRatio = Random.nextFloat(),
                speed = 0.14f + Random.nextFloat() * 0.32f,
                radius = 1.6f + Random.nextFloat() * 2.6f,
                swayAmp = 6f + Random.nextFloat() * 14f,
                phase = Random.nextFloat(),
                isGold = Random.nextFloat() > 0.42f,
                isStar = Random.nextFloat() > 0.78f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "winter_snow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 13000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "winter_progress"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        flakes.forEach { f ->
            val yRatio = (f.phase + progress * (f.speed * 3f)) % 1f
            val sway = sin((yRatio + f.phase) * PI * 4.0).toFloat() * f.swayAmp.dp.toPx()
            val x = (size.width * f.xRatio + sway).coerceIn(0f, size.width)
            val y = size.height * yRatio
            val color = if (f.isGold) {
                ChampagneGold.copy(alpha = 0.45f)
            } else {
                Color.White.copy(alpha = 0.26f)
            }

            if (f.isStar) {
                val r = (f.radius * 1.5f).dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(x - r, y),
                    end = Offset(x + r, y),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawLine(
                    color = color,
                    start = Offset(x, y - r),
                    end = Offset(x, y + r),
                    strokeWidth = 1.2.dp.toPx()
                )
            } else {
                drawCircle(
                    color = color,
                    radius = f.radius.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}
