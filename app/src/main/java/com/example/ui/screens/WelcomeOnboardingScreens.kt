package com.example.ui.screens

import android.content.Context
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.components.BallOutcomeChip
import com.example.ui.components.LiveBadge
import com.example.ui.theme.WicketXScoreTypography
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
  @DrawableRes val imageRes: Int,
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
      eyebrow = "LIVE MATCHDAY",
      titleRes = R.string.onboarding_slide1_title,
      descriptionRes = R.string.onboarding_slide1_desc,
      imageRes = R.drawable.img_onboarding_live_stadium_1797154286662,
      icon = Icons.Filled.SportsCricket,
    ),
    OnboardingSlideSpec(
      stepCode = "02",
      eyebrow = "TOURNAMENT HUB",
      titleRes = R.string.onboarding_slide2_title,
      descriptionRes = R.string.onboarding_slide2_desc,
      imageRes = R.drawable.img_onboarding_tournament_1797154286898,
      icon = Icons.Filled.EmojiEvents,
    ),
    OnboardingSlideSpec(
      stepCode = "03",
      eyebrow = "CAREER LEGACY",
      titleRes = R.string.onboarding_slide3_title,
      descriptionRes = R.string.onboarding_slide3_desc,
      imageRes = R.drawable.img_onboarding_player_analytics_1797154288024,
      icon = Icons.Filled.Insights,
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

  // Step 1: Completely dark screen -> Step 2-6 choreographed animatables
  val floodlightIntensity = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val turfReveal = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.66f) }
  val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val logoTiltX = remember { Animatable(if (reducedMotion) 0f else 14f) }
  val logoGlowRadius = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val logoSheenProgress = remember { Animatable(if (reducedMotion) 1.5f else -0.4f) }

  val ballFlightProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val shockwaveProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val titleTranslateY = remember { Animatable(if (reducedMotion) 0f else 28f) }
  val dividerScaleX = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val taglineAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val taglineTranslateY = remember { Animatable(if (reducedMotion) 0f else 24f) }

  // Continuous subtle atmospheric motion (disabled automatically when reducedMotion is enabled)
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
      delay(1450L)
      onAutoAdvance()
      return@LaunchedEffect
    }

    // 1. Brief blackout beat before stadium lights power up
    delay(160L)

    // 2. Floodlights & turf glow gradually ignite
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

    // 3-4. Reveal existing WicketX logo with smooth 3D scale-up and green glow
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

    // 5. Fast cricket ball delivery curves across the stadium with motion trail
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

    // 6. Staggered wordmark, emerald divider, and tagline upward reveal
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

    // 7. Hold briefly so the completed sports identity lands before transitioning cleanly
    delay(1550L)
    onAutoAdvance()
  }

  val leftConePath = remember { Path() }
  val rightConePath = remember { Path() }

  val baseBackdrop =
    Brush.verticalGradient(
      colors =
        listOf(
          colors.pitchBlack,
          colors.darkNavy,
          colors.pitchBlack,
        ),
    )

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(colors.pitchBlack)
        .testTag("welcome_showcase_screen"),
  ) {
    // Illuminated stadium background fades in over the dark opening frame
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .graphicsLayer { alpha = floodlightIntensity.value }
          .background(baseBackdrop),
    )

    // Stadium floodlights, atmospheric particles, logo glow, turf boundary & cricket ball trail
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val lightStrength = floodlightIntensity.value
      val logoCenter = Offset(w * 0.5f, h * 0.42f)

      if (lightStrength > 0.01f) {
        val beamSweep = sin(particleClock * 0.5f) * (w * 0.035f) * if (reducedMotion) 0f else 1f

        // Top-left stadium floodlight tower glow & diagonal volumetric cone
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = 0.48f * lightStrength),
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
                  colors.onSurface.copy(alpha = ambientPulse * 0.72f * lightStrength),
                  colors.neonGreen.copy(alpha = ambientPulse * 0.36f * lightStrength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.08f, 0f),
              radius = h * 0.80f,
            ),
        )

        // Top-right stadium floodlight tower glow & diagonal volumetric cone
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = 0.48f * lightStrength),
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
                  colors.onSurface.copy(alpha = ambientPulse * 0.72f * lightStrength),
                  colors.neonGreen.copy(alpha = ambientPulse * 0.36f * lightStrength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.92f, 0f),
              radius = h * 0.80f,
            ),
        )
      }

      // Soft emerald radial spotlight behind the WicketX emblem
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

      // Shockwave ring radiating when cricket ball passes through the scene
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

      // Subtle atmospheric dust & light motes drifting inside floodlight cones
      if (!reducedMotion && lightStrength > 0.05f) {
        StadiumAtmosphericParticles.forEach { particle ->
          val driftY = ((particle.baseYFraction - (particleClock * 0.018f * particle.speedFactor)) % 1f + 1f) % 1f
          val swayX = sin(particleClock * particle.speedFactor + particle.phase) * particle.driftAmplitude
          val px = (particle.xFraction * w) + swayX
          val py = driftY * h
          val twinkle = 0.35f + 0.65f * ((sin(particleClock * 1.4f + particle.phase) + 1f) * 0.5f)
          val particleColor = if (particle.isGreenAccent) colors.neonGreen else colors.onSurface
          drawCircle(
            color = particleColor.copy(alpha = 0.24f * twinkle * lightStrength),
            radius = particle.radiusDp.dp.toPx(),
            center = Offset(px, py),
          )
        }
      }

      // Illuminated stadium turf boundary arcs along lower edge
      val turfAlpha = turfReveal.value
      if (turfAlpha > 0.01f) {
        drawCircle(
          color = colors.neonGreen.copy(alpha = 0.16f * turfAlpha),
          radius = w * 0.74f,
          center = Offset(w * 0.5f, h * 1.15f),
          style = Stroke(width = 2.dp.toPx()),
        )
        drawCircle(
          color = colors.neonGreen.copy(alpha = 0.09f * turfAlpha),
          radius = w * 0.55f,
          center = Offset(w * 0.5f, h * 1.15f),
          style = Stroke(width = 1.5.dp.toPx()),
        )
      }

      // Fast cricket ball delivery arc with realistic motion trail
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

        // Outer green motion aura around the ball
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.neonGreen.copy(alpha = 0.55f),
                  Color.Transparent,
                ),
              center = ballPos,
              radius = ballRadius * 2.6f,
            ),
          radius = ballRadius * 2.6f,
          center = ballPos,
        )

        // Cricket ball sphere + spinning stitched seam
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.liveDot,
                  colors.live,
                ),
              center = Offset(ballPos.x - ballRadius * 0.25f, ballPos.y - ballRadius * 0.25f),
              radius = ballRadius * 1.25f,
            ),
          radius = ballRadius,
          center = ballPos,
        )
        rotate(degrees = tBall * 720f, pivot = ballPos) {
          drawArc(
            color = colors.onSurface.copy(alpha = 0.85f),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(ballPos.x - ballRadius * 0.65f, ballPos.y - ballRadius * 0.65f),
            size = androidx.compose.ui.geometry.Size(ballRadius * 1.3f, ballRadius * 1.3f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
    }

    // Center Brand Composition: Existing WicketX Logo + Wordmark + Tagline ONLY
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
      // Existing WicketX logo with cinematic scale-up, 3D settle, green rim glow & specular sweep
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
          color = colors.pitchBlack,
          border = BorderStroke(2.dp, colors.neonGreen.copy(alpha = 0.82f)),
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

            // Subtle passing stadium specular sheen over the logo card
            val sheen = logoSheenProgress.value
            if (!reducedMotion && sheen in -0.35f..1.45f) {
              Canvas(modifier = Modifier.fillMaxSize()) {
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

      // Staggered Title Wordmark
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

      // Expanding Green Accent Bar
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
                  colors.neonGreen.copy(alpha = 0.15f),
                )
              )
            ),
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Staggered Tagline Reveal
      Text(
        text = stringResource(id = R.string.welcome_cinema_tagline),
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.45.sp,
          ),
        color = colors.neonGreen,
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
  reducedMotion: Boolean = rememberReducedMotionEnabled(),
  onComplete: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(pageCount = { WicketXOnboardingSlides.size })
  val isLastSlide = pagerState.currentPage == WicketXOnboardingSlides.lastIndex

  BackHandler(enabled = pagerState.currentPage > 0) {
    scope.launch {
      val targetPage = (pagerState.currentPage - 1).coerceAtLeast(0)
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

  // Subtle background ambient drift synced gently across slides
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
          colors.pitchBlack,
          colors.darkNavy,
          colors.pitchBlack,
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
    // Subtle corner floodlight ambience with smooth page-linked + breathing motion
    Canvas(modifier = Modifier.fillMaxSize()) {
      val pageShift = (pagerState.currentPage + pagerState.currentPageOffsetFraction) / 2f
      val glowX = lerp(size.width * 0.85f, size.width * 0.25f, pageShift) +
        sin(ambientDrift) * (size.width * 0.04f)
      val glowY = lerp(size.height * 0.14f, size.height * 0.22f, pageShift) +
        cos(ambientDrift) * (size.height * 0.025f)

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(colors.neonGreen.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(glowX, glowY),
            radius = size.width * 0.78f,
          ),
        radius = size.width * 0.78f,
        center = Offset(glowX, glowY),
      )

      // Subtle lower turf rim glow
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(colors.primaryContainer.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 1.02f),
            radius = size.width * 0.68f,
          ),
        radius = size.width * 0.68f,
        center = Offset(size.width * 0.5f, size.height * 1.02f),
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
      // Top Bar: Existing Brand mark + Interactive Skip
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
          Image(
            painter = painterResource(id = R.drawable.wicketx_logo),
            contentDescription = stringResource(id = R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp)),
          )
          Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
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

      // 3-Slide Horizontal Pager with parallax & 3D depth transitions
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

      // Bottom Animated Pagination Indicators + Interactive Press-Animated CTA
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.testTag("onboarding_pagination_indicators"),
        ) {
          repeat(WicketXOnboardingSlides.size) { idx ->
            val selected = pagerState.currentPage == idx
            val width by animateDpAsState(
              targetValue = if (selected) 34.dp else 8.dp,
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
              targetValue = if (selected) 1.08f else 0.94f,
              animationSpec = tween(durationMillis = if (reducedMotion) 120 else 280),
              label = "indicator_scale_$idx",
            )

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

        AnimatedContent(
          targetState = isLastSlide,
          transitionSpec = {
            if (reducedMotion) {
              fadeIn(animationSpec = tween(120)).togetherWith(fadeOut(animationSpec = tween(100)))
            } else {
              (fadeIn(animationSpec = tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)))
                .togetherWith(fadeOut(animationSpec = tween(180)))
            }
          },
          label = "onboarding_cta_transition",
        ) { finalSlide ->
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

          if (finalSlide) {
            Button(
              onClick = onComplete,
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
                  .testTag("onboarding_get_started_button"),
            ) {
              Text(
                text = stringResource(id = R.string.onboarding_get_started),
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
          } else {
            Button(
              onClick = {
                scope.launch {
                  val nextPage = (pagerState.currentPage + 1).coerceAtMost(WicketXOnboardingSlides.lastIndex)
                  if (reducedMotion) {
                    pagerState.scrollToPage(nextPage)
                  } else {
                    pagerState.animateScrollToPage(
                      page = nextPage,
                      animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                    )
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
                  .testTag("onboarding_next_button"),
            ) {
              Text(
                text = stringResource(id = R.string.onboarding_next),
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

  // Pager scroll fraction drives smooth 3D-inspired tilt & layered parallax
  val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
  val absOffset = abs(pageOffset).coerceIn(0f, 1f)

  // Staggered text entrance when a slide becomes active
  val badgeAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val badgeTranslateY = remember { Animatable(if (reducedMotion) 0f else 14f) }
  val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val titleTranslateY = remember { Animatable(if (reducedMotion) 0f else 20f) }
  val descAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val descTranslateY = remember { Animatable(if (reducedMotion) 0f else 18f) }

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
      titleTranslateY.snapTo(20f)
      descAlpha.snapTo(0f)
      descTranslateY.snapTo(18f)

      launch {
        badgeAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
      }
      launch {
        badgeTranslateY.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
      }
      delay(80L)
      launch {
        titleAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
      }
      launch {
        titleTranslateY.animateTo(0f, tween(400, easing = FastOutSlowInEasing))
      }
      delay(90L)
      launch {
        descAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
      }
      launch {
        descTranslateY.animateTo(0f, tween(400, easing = FastOutSlowInEasing))
      }
    }
  }

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp),
  ) {
    val compactHeight = maxHeight < 580.dp
    val heroHeight =
      when {
        compactHeight -> 220.dp
        else -> (maxHeight * 0.52f).coerceIn(250.dp, 360.dp)
      }

    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceEvenly,
    ) {
      // Visual Stadium Showcase Card with subtle 3D depth rotation + parallax layers
      val cardScale = if (reducedMotion) 1f else lerp(0.91f, 1f, 1f - absOffset)
      val cardAlpha = if (reducedMotion) 1f else lerp(0.55f, 1f, 1f - absOffset)
      val cardRotationY = if (reducedMotion) 0f else -pageOffset * 8f

      Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.42f)),
        shadowElevation = 18.dp,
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
            },
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          // Layer 1: Parallax Stadium Artwork with gentle breathing zoom
          val breathingZoom = if (reducedMotion) 1.04f else 1.06f + (sin(ambientDrift) * 0.025f)
          Image(
            painter = painterResource(id = slide.imageRes),
            contentDescription = stringResource(id = slide.titleRes),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxSize()
                .graphicsLayer {
                  scaleX = breathingZoom
                  scaleY = breathingZoom
                  translationX = if (reducedMotion) 0f else pageOffset * 48f * density
                },
          )

          // Layer 2: Cinematic Dark Gradient Scrim
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors =
                      listOf(
                        colors.pitchBlack.copy(alpha = 0.24f),
                        Color.Transparent,
                        colors.pitchBlack.copy(alpha = 0.88f),
                        colors.pitchBlack.copy(alpha = 0.96f),
                      )
                  )
                ),
          )

          // Layer 3: Foreground Sports Graphic Overlay with Counter-Parallax
          Box(
            modifier =
              Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(14.dp)
                .graphicsLayer {
                  translationX = if (reducedMotion) 0f else -pageOffset * 28f * density
                  translationY = if (reducedMotion) 0f else sin(ambientDrift + pageIndex) * 2.5f * density
                },
          ) {
            when (pageIndex) {
              0 -> LiveScoreboardVisualOverlay(isActive = isActivePage, reducedMotion = reducedMotion)
              1 -> TournamentLeaderboardVisualOverlay(isActive = isActivePage, reducedMotion = reducedMotion)
              else -> PlayerAnalyticsVisualOverlay(isActive = isActivePage, reducedMotion = reducedMotion)
            }
          }
        }
      }

      // Staggered Editorial Sports Typography Section
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      ) {
        Surface(
          color = colors.primaryContainer.copy(alpha = 0.72f),
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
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
              tint = colors.neonGreen,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "${slide.stepCode} · ${slide.eyebrow}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onPrimaryContainer,
            )
          }
        }

        Text(
          text = stringResource(id = slide.titleRes),
          style =
            MaterialTheme.typography.displayLarge.copy(
              fontSize = if (compactHeight) 24.sp else 28.sp,
              lineHeight = if (compactHeight) 28.sp else 33.sp,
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
          style = MaterialTheme.typography.bodyLarge,
          color = colors.onSurfaceVariant,
          textAlign = TextAlign.Center,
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

@Composable
private fun LiveScoreboardVisualOverlay(
  isActive: Boolean,
  reducedMotion: Boolean,
) {
  val colors = WicketXThemeTokens.colors
  val scoreProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      scoreProgress.snapTo(1f)
    } else if (isActive) {
      scoreProgress.snapTo(0f)
      scoreProgress.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
    }
  }

  val animatedRuns = lerp(168f, 180f, scoreProgress.value).toInt()
  val chips = listOf("4", "1", "6", "W", "2")

  Surface(
    color = colors.surfaceContainer.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LiveBadge("LIVE")
        Text(
          text = "CRR 9.82  ·  18.2 OV",
          style = WicketXScoreTypography.ScoreSm,
          color = colors.neonGreen,
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "TITANS XI",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "$animatedRuns / 4",
          style = WicketXScoreTypography.ScoreLg,
          color = colors.neonGreen,
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("OVER:", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        chips.forEachIndexed { idx, token ->
          val threshold = idx / chips.size.toFloat()
          val chipVisible = ((scoreProgress.value - threshold) * 3.5f).coerceIn(0f, 1f)
          Box(
            modifier =
              Modifier.graphicsLayer {
                alpha = if (reducedMotion) 1f else chipVisible
                val s = if (reducedMotion) 1f else lerp(0.75f, 1f, chipVisible)
                scaleX = s
                scaleY = s
              },
          ) {
            BallOutcomeChip(token = token)
          }
        }
      }
    }
  }
}

@Composable
private fun TournamentLeaderboardVisualOverlay(
  isActive: Boolean,
  reducedMotion: Boolean,
) {
  val colors = WicketXThemeTokens.colors
  val fillProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      fillProgress.snapTo(1f)
    } else if (isActive) {
      fillProgress.snapTo(0f)
      fillProgress.animateTo(1f, tween(durationMillis = 780, easing = FastOutSlowInEasing))
    }
  }

  Surface(
    color = colors.surfaceContainer.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "PREMIER CUP STANDINGS",
          style = MaterialTheme.typography.labelSmall,
          color = colors.neonGreen,
        )
        Text(
          text = "PTS / NRR",
          style = MaterialTheme.typography.labelSmall,
          color = colors.onSurfaceVariant,
        )
      }
      LeaderboardPreviewRow(
        rank = "01",
        team = "ROYALS XI",
        stats = "12  ·  +1.64",
        progress = 0.90f * fillProgress.value,
        highlight = true,
      )
      LeaderboardPreviewRow(
        rank = "02",
        team = "STRIKERS",
        stats = "10  ·  +0.92",
        progress = 0.72f * fillProgress.value,
        highlight = false,
      )
    }
  }
}

@Composable
private fun LeaderboardPreviewRow(
  rank: String,
  team: String,
  stats: String,
  progress: Float,
  highlight: Boolean,
) {
  val colors = WicketXThemeTokens.colors
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = rank,
          style = WicketXScoreTypography.ScoreSm,
          color = if (highlight) colors.neonGreen else colors.onSurfaceVariant,
        )
        Text(
          text = team,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = stats,
        style = WicketXScoreTypography.ScoreSm,
        color = if (highlight) colors.neonGreen else colors.onSurfaceVariant,
      )
    }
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
            .fillMaxWidth(progress.coerceIn(0f, 1f))
            .clip(CircleShape)
            .background(if (highlight) colors.neonGreen else colors.secondaryGreen.copy(alpha = 0.65f)),
      )
    }
  }
}

@Composable
private fun PlayerAnalyticsVisualOverlay(
  isActive: Boolean,
  reducedMotion: Boolean,
) {
  val colors = WicketXThemeTokens.colors
  val chartProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      chartProgress.snapTo(1f)
    } else if (isActive) {
      chartProgress.snapTo(0f)
      chartProgress.animateTo(1f, tween(durationMillis = 860, easing = FastOutSlowInEasing))
    }
  }

  Surface(
    color = colors.surfaceContainer.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "CAREER ANALYTICS",
            style = MaterialTheme.typography.labelSmall,
            color = colors.neonGreen,
          )
          Text(
            text = "1,482 RUNS  ·  38 WKTS",
            style = WicketXScoreTypography.ScoreSm,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        // Self-drawing performance sparkline with PathMeasure segment reveal
        val fullPath = remember { Path() }
        val partialPath = remember { Path() }
        val pathMeasure = remember { PathMeasure() }

        Canvas(modifier = Modifier.width(88.dp).height(28.dp)) {
          val pts =
            listOf(
              Offset(0f, size.height * 0.85f),
              Offset(size.width * 0.25f, size.height * 0.58f),
              Offset(size.width * 0.50f, size.height * 0.68f),
              Offset(size.width * 0.75f, size.height * 0.28f),
              Offset(size.width, size.height * 0.12f),
            )
          fullPath.reset()
          fullPath.moveTo(pts.first().x, pts.first().y)
          for (i in 1 until pts.size) {
            fullPath.lineTo(pts[i].x, pts[i].y)
          }
          pathMeasure.setPath(fullPath, false)
          partialPath.reset()
          pathMeasure.getSegment(0f, pathMeasure.length * chartProgress.value, partialPath, true)

          drawPath(
            path = partialPath,
            color = colors.neonGreen,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
          )
          if (chartProgress.value > 0.05f) {
            val headPos = pathMeasure.getPosition(pathMeasure.length * chartProgress.value)
            drawCircle(
              color = colors.neonGreen.copy(alpha = 0.32f),
              radius = 6.dp.toPx(),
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AnalyticsStatPill(label = "AVG", value = "51.4")
        AnalyticsStatPill(label = "SR", value = "146.8")
        AnalyticsStatPill(label = "ECO", value = "6.25")
      }
    }
  }
}

@Composable
private fun AnalyticsStatPill(label: String, value: String) {
  val colors = WicketXThemeTokens.colors
  Row(
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
    Text(text = value, style = WicketXScoreTypography.ScoreSm, color = colors.neonGreen)
  }
}
