package com.example.ui.screens

import android.content.Context
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXTheme
import com.example.ui.theme.WicketXThemeTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class IntroStage {
  WELCOME,
  ONBOARDING,
}

private data class OnboardingSlideSpec(
  val stepCode: String,
  val eyebrow: String,
  @StringRes val titleRes: Int,
  @StringRes val descriptionRes: Int,
  @StringRes val ctaLabelRes: Int,
  val icon: ImageVector,
)

@Immutable
private data class AtmosphericParticle(
  val xFraction: Float,
  val baseYFraction: Float,
  val radiusDp: Float,
  val speedFactor: Float,
  val driftAmplitude: Float,
  val phase: Float,
  val isGreenAccent: Boolean,
)

private val StadiumAtmosphericParticles =
  List(18) { index ->
    val seed = index + 1
    AtmosphericParticle(
      xFraction = ((seed * 37) % 92 + 4) / 100f,
      baseYFraction = ((seed * 53) % 86 + 7) / 100f,
      radiusDp = 1.2f + (seed % 3) * 0.75f,
      speedFactor = 0.65f + (seed % 4) * 0.22f,
      driftAmplitude = 8f + (seed % 5) * 4f,
      phase = (seed * 0.65f),
      isGreenAccent = seed % 2 == 0,
    )
  }

private val WicketXOnboardingSlides =
  listOf(
    OnboardingSlideSpec(
      stepCode = "01",
      eyebrow = "CRICKET COMPANION",
      titleRes = R.string.onboarding_slide1_title,
      descriptionRes = R.string.onboarding_slide1_desc,
      ctaLabelRes = R.string.onboarding_get_started,
      icon = Icons.Filled.SportsCricket,
    ),
    OnboardingSlideSpec(
      stepCode = "02",
      eyebrow = "SMART ANALYTICS",
      titleRes = R.string.onboarding_slide2_title,
      descriptionRes = R.string.onboarding_slide2_desc,
      ctaLabelRes = R.string.onboarding_next,
      icon = Icons.Filled.Insights,
    ),
    OnboardingSlideSpec(
      stepCode = "03",
      eyebrow = "WICKETX COMMUNITY",
      titleRes = R.string.onboarding_slide3_title,
      descriptionRes = R.string.onboarding_slide3_desc,
      ctaLabelRes = R.string.onboarding_lets_go,
      icon = Icons.Filled.Groups,
    ),
  )

@Composable
private fun rememberReducedMotionEnabled(): Boolean {
  val context = LocalContext.current
  return remember(context) { isSystemReducedMotionEnabled(context) }
}

internal fun isSystemReducedMotionEnabled(context: Context): Boolean =
  runCatching {
    val resolver = context.contentResolver
    val animatorScale = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    val transitionScale = Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f)
    animatorScale <= 0f || transitionScale <= 0f
  }.getOrDefault(false)

@Composable
fun WelcomeAndOnboardingFlow(
  startAtOnboarding: Boolean = false,
  onComplete: () -> Unit,
) {
  var stage by rememberSaveable {
    mutableStateOf(if (startAtOnboarding) IntroStage.ONBOARDING else IntroStage.WELCOME)
  }
  val reducedMotion = rememberReducedMotionEnabled()

  AnimatedContent(
    targetState = stage,
    transitionSpec = {
      if (reducedMotion) {
        fadeIn(animationSpec = tween(180)).togetherWith(fadeOut(animationSpec = tween(150)))
      } else {
        (
          fadeIn(animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)) +
            scaleIn(
              initialScale = 0.94f,
              animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            ) +
            slideInHorizontally(
              initialOffsetX = { fullWidth -> (fullWidth * 0.08f).toInt() },
              animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            )
          )
          .togetherWith(
            fadeOut(animationSpec = tween(durationMillis = 460)) +
              scaleOut(
                targetScale = 1.05f,
                animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
              ) +
              slideOutHorizontally(
                targetOffsetX = { fullWidth -> -(fullWidth * 0.06f).toInt() },
                animationSpec = tween(durationMillis = 460),
              ),
          )
      }
    },
    label = "welcome_to_onboarding_transition",
  ) { currentStage ->
    when (currentStage) {
      IntroStage.WELCOME -> {
        WelcomeShowcaseScreen(
          reducedMotion = reducedMotion,
          onAutoAdvance = { stage = IntroStage.ONBOARDING },
        )
      }
      IntroStage.ONBOARDING -> {
        OnboardingPagerScreen(
          reducedMotion = reducedMotion,
          onComplete = onComplete,
        )
      }
    }
  }
}

@Composable
fun WelcomeShowcaseScreen(
  reducedMotion: Boolean = rememberReducedMotionEnabled(),
  onAutoAdvance: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density

  val floodlightIntensity = remember { Animatable(if (reducedMotion) 1f else 0.12f) }
  val turfReveal = remember { Animatable(if (reducedMotion) 1f else 0.12f) }
  val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
  val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0.15f) }
  val logoTiltX = remember { Animatable(if (reducedMotion) 0f else 14f) }
  val logoGlowRadius = remember { Animatable(if (reducedMotion) 1f else 0.15f) }
  val logoSheenProgress = remember { Animatable(if (reducedMotion) 1.5f else -0.4f) }

  val ballFlightProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val shockwaveProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val titleTranslateY = remember { Animatable(if (reducedMotion) 0f else 28f) }
  val dividerScaleX = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val taglineAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val taglineTranslateY = remember { Animatable(if (reducedMotion) 0f else 24f) }

  val ambientPulse: Float
  val particleClock: Float
  if (reducedMotion) {
    ambientPulse = 0.24f
    particleClock = 0f
  } else {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_stadium_ambience")
    val pulse by infiniteTransition.animateFloat(
      initialValue = 0.20f,
      targetValue = 0.34f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "floodlight_ambient_pulse",
    )
    val drift by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 9000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "atmospheric_particle_clock",
    )
    ambientPulse = pulse
    particleClock = drift
  }

  LaunchedEffect(reducedMotion) {
    if (reducedMotion) {
      delay(2200L)
      onAutoAdvance()
      return@LaunchedEffect
    }

    delay(140L)

    launch {
      floodlightIntensity.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 920, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
      )
    }
    launch {
      delay(160L)
      turfReveal.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
      )
    }

    delay(280L)
    launch {
      logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing))
    }
    launch {
      logoScale.animateTo(
        targetValue = 1f,
        animationSpec =
          spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessLow,
          ),
      )
    }
    launch {
      logoTiltX.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
      )
    }
    launch {
      logoGlowRadius.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
      )
    }

    delay(460L)
    launch {
      ballFlightProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 860, easing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)),
      )
    }
    launch {
      delay(340L)
      shockwaveProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
      )
    }
    launch {
      delay(260L)
      logoSheenProgress.animateTo(
        targetValue = 1.5f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
      )
    }

    delay(260L)
    launch {
      titleAlpha.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
    }
    launch {
      titleTranslateY.animateTo(0f, animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing))
    }

    delay(160L)
    launch {
      dividerScaleX.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
    }

    delay(170L)
    launch {
      taglineAlpha.animateTo(1f, animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing))
    }
    launch {
      taglineTranslateY.animateTo(0f, animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing))
    }

    delay(2200L)
    onAutoAdvance()
  }

  val leftConePath = remember { Path() }
  val rightConePath = remember { Path() }

  val baseBackdrop =
    Brush.verticalGradient(
      colors =
        listOf(
          colors.darkNavy,
          colors.pitchBlack,
          colors.darkNavy,
        ),
    )

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(colors.darkNavy)
        .testTag("welcome_showcase_screen"),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .graphicsLayer { alpha = floodlightIntensity.value }
          .background(baseBackdrop),
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas
      val lightStrength = floodlightIntensity.value
      val logoCenter = Offset(w * 0.5f, h * 0.42f)

      if (lightStrength > 0.01f) {
        val beamSweep = sin(particleClock * 0.5f) * (w * 0.035f) * if (reducedMotion) 0f else 1f

        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = 0.45f * lightStrength),
                  colors.neonGreen.copy(alpha = 0.18f * lightStrength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.08f, h * 0.03f),
              radius = w * 0.34f,
            ),
          radius = w * 0.34f,
          center = Offset(w * 0.08f, h * 0.03f),
        )

        leftConePath.reset()
        leftConePath.moveTo(w * 0.06f, 0f)
        leftConePath.lineTo(w * 0.76f + beamSweep, h * 0.68f)
        leftConePath.lineTo(w * 0.16f + beamSweep * 0.5f, h * 0.75f)
        leftConePath.close()
        drawPath(
          path = leftConePath,
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = ambientPulse * 0.70f * lightStrength),
                  colors.secondaryGreen.copy(alpha = ambientPulse * 0.32f * lightStrength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.08f, 0f),
              radius = h * 0.80f,
            ),
        )

        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = 0.45f * lightStrength),
                  colors.neonGreen.copy(alpha = 0.18f * lightStrength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.92f, h * 0.03f),
              radius = w * 0.34f,
            ),
          radius = w * 0.34f,
          center = Offset(w * 0.92f, h * 0.03f),
        )

        rightConePath.reset()
        rightConePath.moveTo(w * 0.94f, 0f)
        rightConePath.lineTo(w * 0.84f - beamSweep * 0.5f, h * 0.75f)
        rightConePath.lineTo(w * 0.24f - beamSweep, h * 0.68f)
        rightConePath.close()
        drawPath(
          path = rightConePath,
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = ambientPulse * 0.70f * lightStrength),
                  colors.secondaryGreen.copy(alpha = ambientPulse * 0.32f * lightStrength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.92f, 0f),
              radius = h * 0.80f,
            ),
        )
      }

      val haloScale = logoGlowRadius.value
      if (haloScale > 0.01f) {
        val haloRadius = w.coerceAtMost(h) * 0.56f * haloScale
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.neonGreen.copy(alpha = (ambientPulse + 0.12f) * haloScale),
                  colors.primaryContainer.copy(alpha = 0.30f * haloScale),
                  Color.Transparent,
                ),
              center = logoCenter,
              radius = haloRadius,
            ),
          radius = haloRadius,
          center = logoCenter,
        )
      }

      val wave = shockwaveProgress.value
      if (!reducedMotion && wave in 0.01f..0.99f) {
        val waveRadius = w.coerceAtMost(h) * lerp(0.18f, 0.52f, wave)
        drawCircle(
          color = colors.neonGreen.copy(alpha = (1f - wave) * 0.35f),
          radius = waveRadius,
          center = logoCenter,
          style = Stroke(width = lerp(3.5f, 1.0f, wave).dp.toPx()),
        )
      }

      if (!reducedMotion && lightStrength > 0.05f) {
        StadiumAtmosphericParticles.forEach { particle ->
          val driftY = ((particle.baseYFraction - (particleClock * 0.018f * particle.speedFactor)) % 1f + 1f) % 1f
          val swayX = sin(particleClock * particle.speedFactor + particle.phase) * particle.driftAmplitude
          val px = (particle.xFraction * w) + swayX
          val py = driftY * h
          val twinkle = 0.35f + 0.65f * ((sin(particleClock * 1.4f + particle.phase) + 1f) * 0.5f)
          val particleColor = if (particle.isGreenAccent) colors.secondaryGreen else colors.onSurface
          drawCircle(
            color = particleColor.copy(alpha = 0.24f * twinkle * lightStrength),
            radius = particle.radiusDp.dp.toPx(),
            center = Offset(px, py),
          )
        }
      }

      val turfAlpha = turfReveal.value
      if (turfAlpha > 0.01f) {
        drawCircle(
          color = colors.neonGreen.copy(alpha = 0.16f * turfAlpha),
          radius = w * 0.74f,
          center = Offset(w * 0.5f, h * 1.15f),
          style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(
          color = colors.secondaryGreen.copy(alpha = 0.09f * turfAlpha),
          radius = w * 0.55f,
          center = Offset(w * 0.5f, h * 1.15f),
          style = Stroke(width = 1.5.dp.toPx()),
        )
      }

      // Fast emerald-lit cricket delivery arc across the floodlit skyline
      val tBall = ballFlightProgress.value
      if (!reducedMotion && tBall in 0.01f..0.99f) {
        val p0 = Offset(-w * 0.10f, h * 0.62f)
        val p1 = Offset(w * 0.50f, h * 0.28f)
        val p2 = Offset(w * 1.12f, h * 0.56f)

        val steps = 16
        val trailSpan = 0.26f
        val startT = (tBall - trailSpan).coerceAtLeast(0f)

        var prevPoint = quadraticBezier(p0, p1, p2, startT)
        for (i in 1..steps) {
          val fraction = i / steps.toFloat()
          val sampleT = lerp(startT, tBall, fraction)
          val point = quadraticBezier(p0, p1, p2, sampleT)
          val segmentAlpha = fraction * fraction * 0.78f
          drawLine(
            color = colors.neonGreen.copy(alpha = segmentAlpha * 0.65f),
            start = prevPoint,
            end = point,
            strokeWidth = lerp(2.dp.toPx(), 13.dp.toPx(), fraction),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = colors.onSurface.copy(alpha = segmentAlpha * 0.55f),
            start = prevPoint,
            end = point,
            strokeWidth = lerp(1.dp.toPx(), 4.dp.toPx(), fraction),
            cap = StrokeCap.Round,
          )
          prevPoint = point
        }

        val ballPos = quadraticBezier(p0, p1, p2, tBall)
        val ballRadius = 11.dp.toPx()

        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.secondaryGreen.copy(alpha = 0.55f),
                  Color.Transparent,
                ),
              center = ballPos,
              radius = ballRadius * 2.6f,
            ),
          radius = ballRadius * 2.6f,
          center = ballPos,
        )

        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.secondaryGreen,
                  colors.neonGreen,
                ),
              center = Offset(ballPos.x - ballRadius * 0.25f, ballPos.y - ballRadius * 0.25f),
              radius = ballRadius * 1.25f,
            ),
          radius = ballRadius,
          center = ballPos,
        )
        rotate(degrees = tBall * 720f, pivot = ballPos) {
          drawArc(
            color = colors.onSurface.copy(alpha = 0.90f),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(ballPos.x - ballRadius * 0.65f, ballPos.y - ballRadius * 0.65f),
            size = Size(ballRadius * 1.3f, ballRadius * 1.3f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
    }

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .graphicsLayer {
              scaleX = logoScale.value
              scaleY = logoScale.value
              rotationX = logoTiltX.value
              cameraDistance = 14f * density
              alpha = logoAlpha.value
            },
      ) {
        Surface(
          shape = RoundedCornerShape(32.dp),
          color = colors.darkNavy,
          border = BorderStroke(2.dp, colors.neonGreen.copy(alpha = 0.85f)),
          shadowElevation = 28.dp,
        ) {
          Box(
            modifier =
              Modifier
                .size(138.dp)
                .clip(RoundedCornerShape(32.dp)),
          ) {
            Image(
              painter = painterResource(id = R.drawable.wicketx_logo),
              contentDescription = stringResource(id = R.string.cd_brand_logo),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )

            val sheen = logoSheenProgress.value
            if (!reducedMotion && sheen in -0.35f..1.45f) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val xStart = size.width * sheen
                drawLine(
                  brush =
                    Brush.linearGradient(
                      colors =
                        listOf(
                          Color.Transparent,
                          colors.onSurface.copy(alpha = 0.28f),
                          Color.Transparent,
                        ),
                      start = Offset(xStart - size.width * 0.25f, 0f),
                      end = Offset(xStart + size.width * 0.25f, size.height),
                    ),
                  start = Offset(xStart, 0f),
                  end = Offset(xStart - size.width * 0.45f, size.height),
                  strokeWidth = size.width * 0.28f,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = stringResource(id = R.string.app_name),
        style =
          MaterialTheme.typography.displayLarge.copy(
            fontSize = 40.sp,
            letterSpacing = 0.8.sp,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier =
          Modifier
            .graphicsLayer {
              alpha = titleAlpha.value
              translationY = titleTranslateY.value * density
            },
      )

      Spacer(modifier = Modifier.height(14.dp))

      Box(
        modifier =
          Modifier
            .width(64.dp)
            .height(3.dp)
            .graphicsLayer {
              scaleX = dividerScaleX.value
              alpha = dividerScaleX.value
            }
            .clip(CircleShape)
            .background(
              Brush.horizontalGradient(
                listOf(
                  colors.neonGreen.copy(alpha = 0.15f),
                  colors.neonGreen,
                  colors.secondaryGreen,
                  colors.neonGreen.copy(alpha = 0.15f),
                )
              )
            ),
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(id = R.string.welcome_cinema_tagline),
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.45.sp,
          ),
        color = colors.secondaryGreen,
        textAlign = TextAlign.Center,
        modifier =
          Modifier
            .graphicsLayer {
              alpha = taglineAlpha.value
              translationY = taglineTranslateY.value * density
            }
            .testTag("welcome_tagline_text"),
      )
    }
  }
}

private fun quadraticBezier(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
  val oneMinusT = 1f - t
  val x = (oneMinusT * oneMinusT * p0.x) + (2f * oneMinusT * t * p1.x) + (t * t * p2.x)
  val y = (oneMinusT * oneMinusT * p0.y) + (2f * oneMinusT * t * p1.y) + (t * t * p2.y)
  return Offset(x, y)
}

@Composable
fun OnboardingPagerScreen(
  initialPage: Int = 0,
  reducedMotion: Boolean = rememberReducedMotionEnabled(),
  onComplete: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { WicketXOnboardingSlides.size })
  val currentPage = pagerState.currentPage
  val isLastSlide = currentPage == WicketXOnboardingSlides.lastIndex

  BackHandler(enabled = currentPage > 0) {
    scope.launch {
      val targetPage = (currentPage - 1).coerceAtLeast(0)
      if (reducedMotion) {
        pagerState.scrollToPage(targetPage)
      } else {
        pagerState.animateScrollToPage(
          page = targetPage,
          animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        )
      }
    }
  }

  val ambientDrift: Float
  if (reducedMotion) {
    ambientDrift = 0f
  } else {
    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_bg_drift")
    val drift by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 12000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "onboarding_ambient_phase",
    )
    ambientDrift = drift
  }

  val backgroundBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          colors.darkNavy,
          colors.pitchBlack,
          colors.darkNavy,
        ),
    )

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(backgroundBrush)
        .testTag("onboarding_pager_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Ambient dark-navy stadium glow synced across pages
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (size.width <= 1f || size.height <= 1f) return@Canvas
      val pageShift = (pagerState.currentPage + pagerState.currentPageOffsetFraction) / 2f
      val glowX = lerp(size.width * 0.85f, size.width * 0.20f, pageShift) +
        sin(ambientDrift) * (size.width * 0.035f)
      val glowY = lerp(size.height * 0.14f, size.height * 0.24f, pageShift) +
        cos(ambientDrift) * (size.height * 0.02f)

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(colors.neonGreen.copy(alpha = 0.15f), Color.Transparent),
            center = Offset(glowX, glowY),
            radius = size.width * 0.80f,
          ),
        radius = size.width * 0.80f,
        center = Offset(glowX, glowY),
      )

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(colors.secondaryGreen.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 1.04f),
            radius = size.width * 0.72f,
          ),
        radius = size.width * 0.72f,
        center = Offset(size.width * 0.5f, size.height * 1.04f),
      )

      // Subtle cricket oval boundary arcs across the dark navy backdrop
      drawCircle(
        color = colors.neonGreen.copy(alpha = 0.06f),
        radius = size.width * 0.82f,
        center = Offset(size.width * 0.5f, size.height * 0.34f),
        style = Stroke(width = 1.dp.toPx()),
      )
    }

    Column(
      modifier =
        Modifier
          .widthIn(max = 560.dp)
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding(),
    ) {
      // Top Bar: Existing WicketX Brand Mark + Skip CTA
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.darkNavy,
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.5f)),
          ) {
            Image(
              painter = painterResource(id = R.drawable.wicketx_logo),
              contentDescription = stringResource(id = R.string.cd_brand_logo),
              contentScale = ContentScale.Crop,
              modifier =
                Modifier
                  .size(32.dp)
                  .clip(RoundedCornerShape(10.dp)),
            )
          }
          Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        val skipInteraction = remember { MutableInteractionSource() }
        val skipPressed by skipInteraction.collectIsPressedAsState()
        val skipScale by animateFloatAsState(
          targetValue = if (skipPressed && !reducedMotion) 0.93f else 1f,
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
          label = "skip_press_scale",
        )

        TextButton(
          onClick = onComplete,
          interactionSource = skipInteraction,
          modifier =
            Modifier
              .graphicsLayer {
                scaleX = skipScale
                scaleY = skipScale
              }
              .minimumInteractiveComponentSize()
              .testTag("onboarding_skip_button"),
        ) {
          Text(
            text = stringResource(id = R.string.onboarding_skip),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
          )
        }
      }

      // 3-Slide Horizontal Pager
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) { pageIndex ->
        OnboardingSlidePage(
          slide = WicketXOnboardingSlides[pageIndex],
          pageIndex = pageIndex,
          pagerState = pagerState,
          reducedMotion = reducedMotion,
          ambientDrift = ambientDrift,
        )
      }

      // Bottom 3 Pagination Indicators + Functional Get Started / Next / Let's Go CTA
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.testTag("onboarding_pagination_indicators"),
        ) {
          repeat(WicketXOnboardingSlides.size) { idx ->
            val selected = currentPage == idx
            val width by animateDpAsState(
              targetValue = if (selected) 36.dp else 8.dp,
              animationSpec =
                if (reducedMotion) {
                  tween(durationMillis = 120)
                } else {
                  spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                },
              label = "indicator_width_$idx",
            )
            val indicatorColor by animateColorAsState(
              targetValue = if (selected) colors.neonGreen else colors.outline,
              animationSpec = tween(durationMillis = if (reducedMotion) 120 else 280),
              label = "indicator_color_$idx",
            )
            val indicatorScale by animateFloatAsState(
              targetValue = if (selected) 1.06f else 0.94f,
              animationSpec = tween(durationMillis = if (reducedMotion) 120 else 280),
              label = "indicator_scale_$idx",
            )

            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier
                  .clip(CircleShape)
                  .clickable(
                    role = Role.Tab,
                    onClickLabel = "Go to slide ${idx + 1}",
                  ) {
                    scope.launch {
                      if (reducedMotion) {
                        pagerState.scrollToPage(idx)
                      } else {
                        pagerState.animateScrollToPage(
                          page = idx,
                          animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                        )
                      }
                    }
                  }
                  .padding(vertical = 8.dp, horizontal = 2.dp)
                  .testTag("onboarding_indicator_$idx"),
            ) {
              Box(
                modifier =
                  Modifier
                    .graphicsLayer {
                      scaleX = indicatorScale
                      scaleY = indicatorScale
                    }
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(indicatorColor),
              )
            }
          }
        }

        AnimatedContent(
          targetState = currentPage,
          transitionSpec = {
            if (reducedMotion) {
              fadeIn(animationSpec = tween(120)).togetherWith(fadeOut(animationSpec = tween(100)))
            } else {
              (fadeIn(animationSpec = tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(240)))
                .togetherWith(fadeOut(animationSpec = tween(160)))
            }
          },
          label = "onboarding_cta_transition",
        ) { activePage ->
          val activeSlide = WicketXOnboardingSlides[activePage]
          val finalSlide = activePage == WicketXOnboardingSlides.lastIndex
          val buttonInteraction = remember { MutableInteractionSource() }
          val isPressed by buttonInteraction.collectIsPressedAsState()
          val pressScale by animateFloatAsState(
            targetValue = if (isPressed && !reducedMotion) 0.96f else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
            label = "cta_press_scale",
          )
          val arrowNudgeDp by animateDpAsState(
            targetValue = if (isPressed && !reducedMotion) 4.dp else 0.dp,
            animationSpec = spring(stiffness = Spring.StiffnessMedium),
            label = "cta_arrow_nudge",
          )

          val buttonTag =
            if (finalSlide) {
              "onboarding_get_started_button"
            } else {
              "onboarding_next_button"
            }

          Button(
            onClick = {
              if (finalSlide) {
                onComplete()
              } else {
                scope.launch {
                  val nextPage = (activePage + 1).coerceAtMost(WicketXOnboardingSlides.lastIndex)
                  if (reducedMotion) {
                    pagerState.scrollToPage(nextPage)
                  } else {
                    pagerState.animateScrollToPage(
                      page = nextPage,
                      animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                    )
                  }
                }
              }
            },
            interactionSource = buttonInteraction,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colors.neonGreen,
                contentColor = colors.onNeonGreen,
              ),
            shape = MaterialTheme.shapes.large,
            modifier =
              Modifier
                .graphicsLayer {
                  scaleX = pressScale
                  scaleY = pressScale
                }
                .fillMaxWidth()
                .height(54.dp)
                .testTag(buttonTag),
          ) {
            Text(
              text = stringResource(id = activeSlide.ctaLabelRes),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(8.dp + arrowNudgeDp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingSlidePage(
  slide: OnboardingSlideSpec,
  pageIndex: Int,
  pagerState: PagerState,
  reducedMotion: Boolean,
  ambientDrift: Float,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density
  val isActivePage = pagerState.currentPage == pageIndex

  val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
  val absOffset = abs(pageOffset).coerceIn(0f, 1f)

  val badgeAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val badgeTranslateY = remember { Animatable(if (reducedMotion) 0f else 14f) }
  val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val titleTranslateY = remember { Animatable(if (reducedMotion) 0f else 18f) }
  val descAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val descTranslateY = remember { Animatable(if (reducedMotion) 0f else 16f) }

  LaunchedEffect(isActivePage, reducedMotion) {
    if (reducedMotion) {
      badgeAlpha.snapTo(1f)
      badgeTranslateY.snapTo(0f)
      titleAlpha.snapTo(1f)
      titleTranslateY.snapTo(0f)
      descAlpha.snapTo(1f)
      descTranslateY.snapTo(0f)
      return@LaunchedEffect
    }

    if (isActivePage) {
      badgeAlpha.snapTo(0f)
      badgeTranslateY.snapTo(14f)
      titleAlpha.snapTo(0f)
      titleTranslateY.snapTo(18f)
      descAlpha.snapTo(0f)
      descTranslateY.snapTo(16f)

      launch {
        badgeAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
      }
      launch {
        badgeTranslateY.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
      }
      delay(70L)
      launch {
        titleAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
      }
      launch {
        titleTranslateY.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
      }
      delay(80L)
      launch {
        descAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
      }
      launch {
        descTranslateY.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
      }
    }
  }

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp),
  ) {
    val ultraCompactHeight = maxHeight < 420.dp
    val compactHeight = maxHeight < 580.dp
    val heroHeight =
      when {
        ultraCompactHeight -> (maxHeight * 0.58f).coerceIn(168.dp, 225.dp)
        compactHeight -> (maxHeight * 0.54f).coerceIn(215.dp, 275.dp)
        else -> (maxHeight * 0.56f).coerceIn(290.dp, 400.dp)
      }

    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      val cardScale = if (reducedMotion) 1f else lerp(0.92f, 1f, 1f - absOffset)
      val cardAlpha = if (reducedMotion) 1f else lerp(0.55f, 1f, 1f - absOffset)
      val cardRotationY = if (reducedMotion) 0f else -pageOffset * 7f

      Surface(
        shape = RoundedCornerShape(if (ultraCompactHeight) 22.dp else 28.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.42f)),
        shadowElevation = 20.dp,
        modifier =
          Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .graphicsLayer {
              scaleX = cardScale
              scaleY = cardScale
              alpha = cardAlpha
              rotationY = cardRotationY
              cameraDistance = 14f * density
            }
            .testTag("onboarding_slide_${slide.stepCode}_hero"),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      colors.darkNavy,
                      colors.pitchBlack,
                      colors.surfaceContainer,
                    ),
                ),
              ),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(if (ultraCompactHeight) 10.dp else 16.dp)
                .graphicsLayer {
                  translationX = if (reducedMotion) 0f else -pageOffset * 20f * density
                },
          ) {
            when (pageIndex) {
              0 ->
                WelcomeCompanionHero(
                  isActive = isActivePage,
                  reducedMotion = reducedMotion,
                  ambientDrift = ambientDrift,
                )
              1 ->
                PlaySmartAnalyticsHero(
                  isActive = isActivePage,
                  reducedMotion = reducedMotion,
                  ambientDrift = ambientDrift,
                )
              else ->
                WicketXCommunityHero(
                  isActive = isActivePage,
                  reducedMotion = reducedMotion,
                  ambientDrift = ambientDrift,
                )
            }
          }
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (ultraCompactHeight) 4.dp else 10.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      ) {
        if (!ultraCompactHeight) {
          Surface(
            color = colors.primaryContainer.copy(alpha = 0.80f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.48f)),
            modifier =
              Modifier.graphicsLayer {
                alpha = badgeAlpha.value * (1f - absOffset * 0.4f)
                translationY = badgeTranslateY.value * density
              },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
              Icon(
                imageVector = slide.icon,
                contentDescription = null,
                tint = colors.secondaryGreen,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${slide.stepCode} · ${slide.eyebrow}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onPrimaryContainer,
              )
            }
          }
        }

        Text(
          text = stringResource(id = slide.titleRes),
          style =
            MaterialTheme.typography.displayLarge.copy(
              fontSize =
                when {
                  ultraCompactHeight -> 21.sp
                  compactHeight -> 24.sp
                  else -> 28.sp
                },
              lineHeight =
                when {
                  ultraCompactHeight -> 25.sp
                  compactHeight -> 28.sp
                  else -> 33.sp
                },
            ),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier =
            Modifier
              .graphicsLayer {
                alpha = titleAlpha.value * (1f - absOffset * 0.5f)
                translationY = titleTranslateY.value * density
              }
              .testTag("onboarding_slide_${slide.stepCode}_title"),
        )

        Text(
          text = stringResource(id = slide.descriptionRes),
          style = if (ultraCompactHeight) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyLarge,
          color = colors.onSurfaceVariant,
          textAlign = TextAlign.Center,
          maxLines = if (ultraCompactHeight) 2 else 4,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier
              .widthIn(max = 420.dp)
              .graphicsLayer {
                alpha = descAlpha.value * (1f - absOffset * 0.6f)
                translationY = descTranslateY.value * density
              },
        )
      }
    }
  }
}

/**
 * Screen 1 Hero: Welcome to WicketX
 * Preserves the exact WicketX emblem inside a floodlit pitch composition,
 * featuring pills for Live Scores (with #B91A24 live dot), Contests, and Community.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeCompanionHero(
  isActive: Boolean,
  reducedMotion: Boolean,
  ambientDrift: Float,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density
  val reveal = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      reveal.snapTo(1f)
    } else if (isActive) {
      reveal.snapTo(0f)
      reveal.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
    }
  }

  val strength = reveal.value
  val leftCone = remember { Path() }
  val rightCone = remember { Path() }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val compactHero = maxHeight < 210.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas
          val center = Offset(w * 0.5f, h * 0.5f)
          val minDim = w.coerceAtMost(h)

          if (strength > 0.01f) {
            leftCone.reset()
            leftCone.moveTo(w * 0.10f, 0f)
            leftCone.lineTo(w * 0.72f, h * 0.85f)
            leftCone.lineTo(w * 0.22f, h * 0.90f)
            leftCone.close()
            drawPath(
              path = leftCone,
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      colors.onSurface.copy(alpha = 0.22f * strength),
                      colors.neonGreen.copy(alpha = 0.14f * strength),
                      Color.Transparent,
                    ),
                  center = Offset(w * 0.10f, 0f),
                  radius = h * 0.95f,
                ),
            )

            rightCone.reset()
            rightCone.moveTo(w * 0.90f, 0f)
            rightCone.lineTo(w * 0.78f, h * 0.90f)
            rightCone.lineTo(w * 0.28f, h * 0.85f)
            rightCone.close()
            drawPath(
              path = rightCone,
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      colors.onSurface.copy(alpha = 0.22f * strength),
                      colors.secondaryGreen.copy(alpha = 0.14f * strength),
                      Color.Transparent,
                    ),
                  center = Offset(w * 0.90f, 0f),
                  radius = h * 0.95f,
                ),
            )
          }

          drawCircle(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    colors.neonGreen.copy(alpha = 0.34f * strength),
                    colors.primaryContainer.copy(alpha = 0.22f * strength),
                    Color.Transparent,
                  ),
                center = center,
                radius = minDim * 0.50f,
              ),
            radius = minDim * 0.50f,
            center = center,
          )

          drawCircle(
            color = colors.neonGreen.copy(alpha = 0.26f * strength),
            radius = minDim * 0.43f,
            center = center,
            style = Stroke(width = 1.4.dp.toPx()),
          )
          drawCircle(
            color = colors.secondaryGreen.copy(alpha = 0.22f * strength),
            radius = minDim * 0.32f,
            center = center,
            style =
              Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
              ),
          )

          val pitchW = minDim * 0.18f
          val pitchH = minDim * 0.72f
          drawRoundRect(
            color = colors.neonGreen.copy(alpha = 0.08f * strength),
            topLeft = Offset(center.x - pitchW / 2f, center.y - pitchH / 2f),
            size = Size(pitchW, pitchH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
          )

          if (!reducedMotion && strength > 0.05f) {
            StadiumAtmosphericParticles.take(10).forEach { particle ->
              val py = (((particle.baseYFraction - ambientDrift * 0.03f * particle.speedFactor) % 1f) + 1f) % 1f * h
              val px = (particle.xFraction * w) + sin(ambientDrift + particle.phase) * 8f
              drawCircle(
                color = (if (particle.isGreenAccent) colors.secondaryGreen else colors.onSurface).copy(alpha = 0.30f * strength),
                radius = particle.radiusDp.dp.toPx(),
                center = Offset(px, py),
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(if (compactHero) 18.dp else 26.dp),
          color = colors.darkNavy,
          border = BorderStroke(2.dp, colors.neonGreen.copy(alpha = 0.88f)),
          shadowElevation = 22.dp,
          modifier =
            Modifier.graphicsLayer {
              val logoPop = if (reducedMotion) 1f else lerp(0.80f, 1f, strength)
              scaleX = logoPop
              scaleY = logoPop
              alpha = strength
              translationY = if (reducedMotion) 0f else sin(ambientDrift) * 3f * density
            },
        ) {
          Image(
            painter = painterResource(id = R.drawable.wicketx_logo),
            contentDescription = stringResource(id = R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(if (compactHero) 62.dp else 96.dp)
                .clip(RoundedCornerShape(if (compactHero) 18.dp else 26.dp)),
          )
        }
      }

      Spacer(modifier = Modifier.height(if (compactHero) 6.dp else 10.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(if (compactHero) 6.dp else 8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        WelcomePillarChip(
          label = stringResource(id = R.string.onboarding_slide1_pill_live),
          isLiveAccent = true,
          icon = Icons.Filled.Bolt,
          accentColor = colors.live,
          compact = compactHero,
        )
        WelcomePillarChip(
          label = stringResource(id = R.string.onboarding_slide1_pill_contests),
          isLiveAccent = false,
          icon = Icons.Filled.EmojiEvents,
          accentColor = colors.neonGreen,
          compact = compactHero,
        )
        WelcomePillarChip(
          label = stringResource(id = R.string.onboarding_slide1_pill_community),
          isLiveAccent = false,
          icon = Icons.Filled.Groups,
          accentColor = colors.secondaryGreen,
          compact = compactHero,
        )
      }
    }
  }
}

@Composable
private fun WelcomePillarChip(
  label: String,
  isLiveAccent: Boolean,
  icon: ImageVector,
  accentColor: Color,
  compact: Boolean = false,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    color = colors.darkNavy.copy(alpha = 0.92f),
    shape = RoundedCornerShape(999.dp),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (isLiveAccent) colors.live.copy(alpha = 0.72f) else accentColor.copy(alpha = 0.45f),
      ),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier =
        Modifier.padding(
          horizontal = if (compact) 9.dp else 12.dp,
          vertical = if (compact) 4.dp else 7.dp,
        ),
    ) {
      if (isLiveAccent) {
        Box(
          modifier =
            Modifier
              .size(7.dp)
              .clip(CircleShape)
              .background(colors.live),
        )
      } else {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(if (compact) 12.dp else 14.dp),
        )
      }
      Text(
        text = label,
        style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

/**
 * Screen 2 Hero: Play Smart
 * Features:
 * - Live Score & Ball-by-Ball Updates (#B91A24 live accent ONLY on the live indicator)
 * - Player Statistics & Performance
 * - Match Insights & Analytics
 * Strictly NO team names, NO match schedules, and NO match photographs.
 */
@Composable
private fun PlaySmartAnalyticsHero(
  isActive: Boolean,
  reducedMotion: Boolean,
  ambientDrift: Float,
) {
  val colors = WicketXThemeTokens.colors
  val reveal = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      reveal.snapTo(1f)
    } else if (isActive) {
      reveal.snapTo(0f)
      reveal.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
    }
  }

  val p = reveal.value
  val deliveryChips = listOf("4", "1", "6", "W", "2")

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val compactHero = maxHeight < 210.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Abstract Live Ball-by-Ball Telemetry Card (No team names, no match schedules, no photos)
      Surface(
        color = colors.darkNavy.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.40f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compactHero) 4.dp else 10.dp),
          verticalArrangement = Arrangement.spacedBy(if (compactHero) 2.dp else 8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LiveBadge("LIVE")
            Row(
              horizontalArrangement = Arrangement.spacedBy(if (compactHero) 3.dp else 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              deliveryChips.forEachIndexed { idx, token ->
                val threshold = idx / deliveryChips.size.toFloat()
                val chipVisible = ((p - threshold) * 3.2f).coerceIn(0f, 1f)
                val baseChipScale = if (compactHero) 0.82f else 1f
                Box(
                  modifier =
                    Modifier.graphicsLayer {
                      val alphaVal = if (reducedMotion) 1f else chipVisible
                      val scaleVal = (if (reducedMotion) 1f else lerp(0.75f, 1f, chipVisible)) * baseChipScale
                      alpha = alphaVal
                      scaleX = scaleVal
                      scaleY = scaleVal
                    },
                ) {
                  BallOutcomeChip(token = token)
                }
              }
            }
          }

          if (!compactHero) {
            // Abstract Momentum Spline & Pitch Radar Curve (Canvas only)
            val fullPath = remember { Path() }
            val partialPath = remember { Path() }
            val pathMeasure = remember { PathMeasure() }

            Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
              val w = size.width
              val h = size.height
              if (w <= 1f || h <= 1f) return@Canvas

              for (i in 1..3) {
                val y = h * (i / 4f)
                drawLine(
                  color = colors.outlineVariant.copy(alpha = 0.45f),
                  start = Offset(0f, y),
                  end = Offset(w, y),
                  strokeWidth = 1.dp.toPx(),
                )
              }

              val pts =
                listOf(
                  Offset(0f, h * 0.82f),
                  Offset(w * 0.18f, h * 0.62f),
                  Offset(w * 0.36f, h * 0.70f),
                  Offset(w * 0.56f, h * 0.34f),
                  Offset(w * 0.78f, h * 0.42f),
                  Offset(w, h * 0.14f),
                )
              fullPath.reset()
              fullPath.moveTo(pts.first().x, pts.first().y)
              for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val curr = pts[i]
                val midX = (prev.x + curr.x) / 2f
                fullPath.cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
              }
              pathMeasure.setPath(fullPath, false)
              partialPath.reset()
              pathMeasure.getSegment(0f, pathMeasure.length * p, partialPath, true)

              drawPath(
                path = partialPath,
                brush = Brush.horizontalGradient(listOf(colors.neonGreen, colors.secondaryGreen)),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
              )

              if (p > 0.08f && pathMeasure.length > 0f) {
                val headPos = pathMeasure.getPosition(pathMeasure.length * p)
                drawCircle(
                  color = colors.secondaryGreen.copy(alpha = 0.28f),
                  radius = 7.dp.toPx(),
                  center = headPos,
                )
                drawCircle(
                  color = colors.neonGreen,
                  radius = 3.5.dp.toPx(),
                  center = headPos,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(if (compactHero) 3.dp else 8.dp))

      // 3 Core Play Smart Capabilities
      Column(
        verticalArrangement = Arrangement.spacedBy(if (compactHero) 3.dp else 8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        SmartFeatureRow(
          title = stringResource(id = R.string.onboarding_slide2_feat_live),
          icon = Icons.Filled.Bolt,
          accentColor = colors.live,
          isLiveAccent = true,
          progress = ((p - 0.05f) * 2f).coerceIn(0f, 1f),
          reducedMotion = reducedMotion,
          ambientDrift = ambientDrift,
          compact = compactHero,
        )
        SmartFeatureRow(
          title = stringResource(id = R.string.onboarding_slide2_feat_stats),
          icon = Icons.Filled.QueryStats,
          accentColor = colors.neonGreen,
          isLiveAccent = false,
          progress = ((p - 0.18f) * 2f).coerceIn(0f, 1f),
          reducedMotion = reducedMotion,
          ambientDrift = ambientDrift,
          compact = compactHero,
        )
        SmartFeatureRow(
          title = stringResource(id = R.string.onboarding_slide2_feat_insights),
          icon = Icons.Filled.AutoGraph,
          accentColor = colors.secondaryGreen,
          isLiveAccent = false,
          progress = ((p - 0.30f) * 2f).coerceIn(0f, 1f),
          reducedMotion = reducedMotion,
          ambientDrift = ambientDrift,
          compact = compactHero,
        )
      }
    }
  }
}

@Composable
private fun SmartFeatureRow(
  title: String,
  icon: ImageVector,
  accentColor: Color,
  isLiveAccent: Boolean,
  progress: Float,
  reducedMotion: Boolean,
  ambientDrift: Float,
  compact: Boolean = false,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density
  val barRatio =
    if (isLiveAccent) {
      0.86f
    } else if (reducedMotion) {
      0.74f
    } else {
      0.72f + (sin(ambientDrift) * 0.06f)
    }

  Surface(
    color = colors.darkNavy.copy(alpha = 0.88f),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (isLiveAccent) colors.live.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.32f),
      ),
    shape = RoundedCornerShape(12.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer {
          val vis = if (reducedMotion) 1f else progress
          alpha = vis
          translationY = if (reducedMotion) 0f else (1f - vis) * 10f * density
        },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compact) 3.dp else 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.16f),
        modifier = Modifier.size(if (compact) 20.dp else 30.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          if (isLiveAccent) {
            Box(
              modifier =
                Modifier
                  .size(if (compact) 8.dp else 10.dp)
                  .clip(CircleShape)
                  .background(colors.live),
            )
          } else {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(if (compact) 13.dp else 16.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp),
      ) {
        Text(
          text = title,
          style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!compact) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(colors.outlineVariant),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxHeight()
                  .fillMaxWidth((barRatio * (if (reducedMotion) 1f else progress)).coerceIn(0f, 1f))
                  .clip(CircleShape)
                  .background(if (isLiveAccent) colors.live else accentColor),
            )
          }
        }
      }
    }
  }
}

/**
 * Screen 3 Hero: Be a Part of WicketX Community
 * Highlights Exciting Rewards, Fantasy Leagues, and Active Community.
 * Strictly uses #22C55E / #4AE176 / #0B1220 palette (no #B91A24 red).
 */
@Composable
private fun WicketXCommunityHero(
  isActive: Boolean,
  reducedMotion: Boolean,
  ambientDrift: Float,
) {
  val colors = WicketXThemeTokens.colors
  val reveal = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      reveal.snapTo(1f)
    } else if (isActive) {
      reveal.snapTo(0f)
      reveal.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
    }
  }

  val p = reveal.value

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val compactHero = maxHeight < 210.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Connected Cricket Community Crest & Orbiting Network Nodes
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          if (w <= 1f || h <= 1f) return@Canvas
          val center = Offset(w * 0.5f, h * 0.5f)
          val radius = w.coerceAtMost(h) * 0.40f

          drawCircle(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    colors.neonGreen.copy(alpha = 0.28f * p),
                    colors.secondaryGreen.copy(alpha = 0.12f * p),
                    Color.Transparent,
                  ),
                center = center,
                radius = radius * 1.35f,
              ),
            radius = radius * 1.35f,
            center = center,
          )

          drawCircle(
            color = colors.neonGreen.copy(alpha = 0.34f * p),
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
          )
          drawCircle(
            color = colors.secondaryGreen.copy(alpha = 0.25f * p),
            radius = radius * 0.68f,
            center = center,
            style =
              Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
              ),
          )

          val nodeCount = 6
          for (i in 0 until nodeCount) {
            val baseAngle = (i * (2.0 * PI / nodeCount)).toFloat()
            val angle = baseAngle + (if (reducedMotion) 0f else ambientDrift * 0.4f)
            val nodePos = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
            drawLine(
              color = colors.neonGreen.copy(alpha = 0.20f * p),
              start = center,
              end = nodePos,
              strokeWidth = 1.dp.toPx(),
            )
            drawCircle(
              color = if (i % 2 == 0) colors.neonGreen else colors.secondaryGreen,
              radius = (if (compactHero) 3.dp else 4.5.dp).toPx() * p,
              center = nodePos,
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = colors.darkNavy,
          border = BorderStroke(1.8.dp, colors.neonGreen.copy(alpha = 0.85f)),
          shadowElevation = 16.dp,
          modifier =
            Modifier
              .size(if (compactHero) 40.dp else 66.dp)
              .graphicsLayer {
                val s = if (reducedMotion) 1f else lerp(0.80f, 1f, p)
                scaleX = s
                scaleY = s
                alpha = p
              },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.EmojiEvents,
              contentDescription = null,
              tint = colors.secondaryGreen,
              modifier = Modifier.size(if (compactHero) 22.dp else 34.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(if (compactHero) 4.dp else 8.dp))

      // 3 Community & League Pillars
      Column(
        verticalArrangement = Arrangement.spacedBy(if (compactHero) 4.dp else 8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        CommunityHighlightRow(
          title = stringResource(id = R.string.onboarding_slide3_feat_rewards),
          icon = Icons.Filled.CardGiftcard,
          accentColor = colors.neonGreen,
          progress = ((p - 0.05f) * 2f).coerceIn(0f, 1f),
          reducedMotion = reducedMotion,
          compact = compactHero,
        )
        CommunityHighlightRow(
          title = stringResource(id = R.string.onboarding_slide3_feat_fantasy),
          icon = Icons.Filled.Leaderboard,
          accentColor = colors.secondaryGreen,
          progress = ((p - 0.18f) * 2f).coerceIn(0f, 1f),
          reducedMotion = reducedMotion,
          compact = compactHero,
        )
        CommunityHighlightRow(
          title = stringResource(id = R.string.onboarding_slide3_feat_community),
          icon = Icons.Filled.Groups,
          accentColor = colors.neonGreen,
          progress = ((p - 0.30f) * 2f).coerceIn(0f, 1f),
          reducedMotion = reducedMotion,
          compact = compactHero,
        )
      }
    }
  }
}

@Composable
private fun CommunityHighlightRow(
  title: String,
  icon: ImageVector,
  accentColor: Color,
  progress: Float,
  reducedMotion: Boolean,
  compact: Boolean = false,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density
  Surface(
    color = colors.darkNavy.copy(alpha = 0.90f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    shape = RoundedCornerShape(12.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer {
          val vis = if (reducedMotion) 1f else progress
          alpha = vis
          translationY = if (reducedMotion) 0f else (1f - vis) * 10f * density
        },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compact) 5.dp else 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.primaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier.size(if (compact) 22.dp else 32.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(if (compact) 13.dp else 17.dp),
          )
        }
      }
      Text(
        text = title,
        style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Box(
        modifier =
          Modifier
            .size(if (compact) 6.dp else 8.dp)
            .clip(CircleShape)
            .background(accentColor),
      )
    }
  }
}

@Preview(showBackground = true, name = "WicketX Welcome Screen")
@Composable
private fun WelcomeShowcasePreview() {
  WicketXTheme {
    WelcomeShowcaseScreen(
      reducedMotion = true,
      onAutoAdvance = {},
    )
  }
}

@Preview(showBackground = true, name = "Onboarding Slide 1 - Welcome to WicketX")
@Composable
private fun OnboardingSlide1Preview() {
  WicketXTheme {
    OnboardingPagerScreen(
      initialPage = 0,
      reducedMotion = true,
      onComplete = {},
    )
  }
}

@Preview(showBackground = true, name = "Onboarding Slide 2 - Play Smart")
@Composable
private fun OnboardingSlide2Preview() {
  WicketXTheme {
    OnboardingPagerScreen(
      initialPage = 1,
      reducedMotion = true,
      onComplete = {},
    )
  }
}

@Preview(showBackground = true, name = "Onboarding Slide 3 - WicketX Community")
@Composable
private fun OnboardingSlide3Preview() {
  WicketXTheme {
    OnboardingPagerScreen(
      initialPage = 2,
      reducedMotion = true,
      onComplete = {},
    )
  }
}
