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
      eyebrow = "WICKETX",
      titleRes = R.string.onboarding_slide1_title,
      descriptionRes = R.string.onboarding_slide1_desc,
      imageRes = R.drawable.img_onboarding_live_stadium_1797154286662,
      icon = Icons.Filled.SportsCricket,
    ),
    OnboardingSlideSpec(
      stepCode = "02",
      eyebrow = "LIVE CRICKET",
      titleRes = R.string.onboarding_slide2_title,
      descriptionRes = R.string.onboarding_slide2_desc,
      imageRes = R.drawable.img_onboarding_tournament_1797154286898,
      icon = Icons.Filled.SportsCricket,
    ),
    OnboardingSlideSpec(
      stepCode = "03",
      eyebrow = "CRICKET UNIVERSE",
      titleRes = R.string.onboarding_slide3_title,
      descriptionRes = R.string.onboarding_slide3_desc,
      imageRes = R.drawable.img_onboarding_player_analytics_1797154288024,
      icon = Icons.Filled.EmojiEvents,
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

  // Step 1: Soft dark stadium silhouette -> Step 2-6 choreographed animatables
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
      delay(2200L)
      onAutoAdvance()
      return@LaunchedEffect
    }

    // 1. Brief dramatic beat as stadium floodlights power up
    delay(140L)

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

    // 7. Hold cleanly so the completed sports identity lands before transitioning
    delay(2200L)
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
      if (w <= 1f || h <= 1f) return@Canvas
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
  initialPage: Int = 0,
  reducedMotion: Boolean = rememberReducedMotionEnabled(),
  onComplete: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { WicketXOnboardingSlides.size })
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
      if (size.width <= 1f || size.height <= 1f) return@Canvas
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
          // Layer 1: Smooth camera zoom toward the cricket pitch (Slide 1) + parallax across slides
          val pitchCameraZoom = remember { Animatable(if (reducedMotion || pageIndex != 0) 1.05f else 1.0f) }
          LaunchedEffect(isActivePage, pageIndex, reducedMotion) {
            if (reducedMotion) {
              pitchCameraZoom.snapTo(1.05f)
            } else if (pageIndex == 0 && isActivePage) {
              pitchCameraZoom.snapTo(1.0f)
              pitchCameraZoom.animateTo(
                targetValue = 1.14f,
                animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
              )
            }
          }

          val breathingZoom =
            when {
              reducedMotion -> 1.04f
              pageIndex == 0 -> pitchCameraZoom.value
              else -> 1.06f + (sin(ambientDrift) * 0.025f)
            }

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
                        colors.pitchBlack.copy(alpha = 0.28f),
                        colors.pitchBlack.copy(alpha = 0.18f),
                        colors.pitchBlack.copy(alpha = 0.88f),
                        colors.pitchBlack.copy(alpha = 0.96f),
                      )
                  )
                ),
          )

          // Layer 3: Slide-Specific Cinematic Showcase Overlay with Counter-Parallax
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(14.dp)
                .graphicsLayer {
                  translationX = if (reducedMotion) 0f else -pageOffset * 26f * density
                },
          ) {
            when (pageIndex) {
              0 ->
                WelcomeSlideShowcaseOverlay(
                  isActive = isActivePage,
                  reducedMotion = reducedMotion,
                  ambientDrift = ambientDrift,
                )
              1 ->
                LiveCricketSlideShowcaseOverlay(
                  isActive = isActivePage,
                  reducedMotion = reducedMotion,
                )
              else ->
                CricketUniverseSlideShowcaseOverlay(
                  isActive = isActivePage,
                  reducedMotion = reducedMotion,
                  ambientDrift = ambientDrift,
                )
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
private fun WelcomeSlideShowcaseOverlay(
  isActive: Boolean,
  reducedMotion: Boolean,
  ambientDrift: Float,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density
  val floodlightReveal = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
  val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val leftCone = remember { Path() }
  val rightCone = remember { Path() }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      floodlightReveal.snapTo(1f)
      logoScale.snapTo(1f)
      logoAlpha.snapTo(1f)
    } else if (isActive) {
      floodlightReveal.snapTo(0f)
      logoScale.snapTo(0.72f)
      logoAlpha.snapTo(0f)

      launch {
        floodlightReveal.animateTo(1f, tween(durationMillis = 850, easing = FastOutSlowInEasing))
      }
      delay(180L)
      launch {
        logoAlpha.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
      }
      launch {
        logoScale.animateTo(
          1f,
          spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        )
      }
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    // Floodlights gradually illuminate + floating light particles inside the showcase frame
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas
      val strength = floodlightReveal.value

      if (strength > 0.01f) {
        leftCone.reset()
        leftCone.moveTo(w * 0.12f, 0f)
        leftCone.lineTo(w * 0.74f, h * 0.72f)
        leftCone.lineTo(w * 0.22f, h * 0.78f)
        leftCone.close()
        drawPath(
          path = leftCone,
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = 0.26f * strength),
                  colors.neonGreen.copy(alpha = 0.14f * strength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.12f, 0f),
              radius = h * 0.85f,
            ),
        )

        rightCone.reset()
        rightCone.moveTo(w * 0.88f, 0f)
        rightCone.lineTo(w * 0.78f, h * 0.78f)
        rightCone.lineTo(w * 0.26f, h * 0.72f)
        rightCone.close()
        drawPath(
          path = rightCone,
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.onSurface.copy(alpha = 0.26f * strength),
                  colors.neonGreen.copy(alpha = 0.14f * strength),
                  Color.Transparent,
                ),
              center = Offset(w * 0.88f, 0f),
              radius = h * 0.85f,
            ),
        )

        // Emerald spotlight halo centered behind the WicketX emblem
        val haloCenter = Offset(w * 0.5f, h * 0.50f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  colors.neonGreen.copy(alpha = 0.34f * strength),
                  Color.Transparent,
                ),
              center = haloCenter,
              radius = w.coerceAtMost(h) * 0.42f,
            ),
          radius = w.coerceAtMost(h) * 0.42f,
          center = haloCenter,
        )
      }

      if (!reducedMotion && strength > 0.05f) {
        StadiumAtmosphericParticles.take(10).forEach { particle ->
          val py = (((particle.baseYFraction - ambientDrift * 0.03f * particle.speedFactor) % 1f) + 1f) % 1f * h
          val px = (particle.xFraction * w) + sin(ambientDrift + particle.phase) * 8f
          drawCircle(
            color = (if (particle.isGreenAccent) colors.neonGreen else colors.onSurface).copy(alpha = 0.32f * strength),
            radius = particle.radiusDp.dp.toPx(),
            center = Offset(px, py),
          )
        }
      }
    }

    // Existing WicketX logo centered with crisp green halo & subtle float
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = colors.pitchBlack.copy(alpha = 0.92f),
      border = BorderStroke(1.5.dp, colors.neonGreen.copy(alpha = 0.85f)),
      shadowElevation = 20.dp,
      modifier =
        Modifier
          .align(Alignment.Center)
          .graphicsLayer {
            scaleX = logoScale.value
            scaleY = logoScale.value
            alpha = logoAlpha.value
            translationY = if (reducedMotion) 0f else sin(ambientDrift) * 3f * density
          },
    ) {
      Image(
        painter = painterResource(id = R.drawable.wicketx_logo),
        contentDescription = stringResource(id = R.string.cd_brand_logo),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(92.dp)
            .clip(RoundedCornerShape(24.dp)),
      )
    }
  }
}

@Composable
private fun LiveCricketSlideShowcaseOverlay(
  isActive: Boolean,
  reducedMotion: Boolean,
) {
  val colors = WicketXThemeTokens.colors
  val scoreProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
  val ballCycle = remember { Animatable(if (reducedMotion) 0.72f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      scoreProgress.snapTo(1f)
      ballCycle.snapTo(0.72f)
      return@LaunchedEffect
    }
    if (isActive) {
      scoreProgress.snapTo(0f)
      launch {
        scoreProgress.animateTo(1f, tween(durationMillis = 1050, easing = FastOutSlowInEasing))
      }
      while (true) {
        ballCycle.snapTo(0f)
        ballCycle.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 1250, easing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)),
        )
        delay(900L)
      }
    }
  }

  val animatedRuns = lerp(164f, 182f, scoreProgress.value).toInt()
  val animatedWickets = if (scoreProgress.value > 0.65f) 4 else 3
  val chips = listOf("4", "1", "6", "W", "2")

  Box(modifier = Modifier.fillMaxSize()) {
    // Dynamic cricket ball flying across the upper stadium airspace with glowing motion trail
    Canvas(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.55f).align(Alignment.TopCenter)) {
      val w = size.width
      val h = size.height
      if (w <= 1f || h <= 1f) return@Canvas

      val tBall = ballCycle.value
      val p0 = Offset(-w * 0.06f, h * 0.78f)
      val p1 = Offset(w * 0.48f, h * 0.14f)
      val p2 = Offset(w * 1.06f, h * 0.64f)

      if (tBall in 0.02f..0.98f) {
        val steps = 14
        val startT = (tBall - 0.28f).coerceAtLeast(0f)
        var prevPoint = quadraticBezier(p0, p1, p2, startT)
        for (i in 1..steps) {
          val f = i / steps.toFloat()
          val sampleT = lerp(startT, tBall, f)
          val pt = quadraticBezier(p0, p1, p2, sampleT)
          val alpha = f * f * 0.78f
          drawLine(
            color = colors.neonGreen.copy(alpha = alpha * 0.70f),
            start = prevPoint,
            end = pt,
            strokeWidth = lerp(2.dp.toPx(), 11.dp.toPx(), f),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = colors.onSurface.copy(alpha = alpha * 0.55f),
            start = prevPoint,
            end = pt,
            strokeWidth = lerp(1.dp.toPx(), 3.5.dp.toPx(), f),
            cap = StrokeCap.Round,
          )
          prevPoint = pt
        }

        val ballPos = quadraticBezier(p0, p1, p2, tBall)
        val r = 10.dp.toPx()
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(colors.neonGreen.copy(alpha = 0.55f), Color.Transparent),
              center = ballPos,
              radius = r * 2.4f,
            ),
          radius = r * 2.4f,
          center = ballPos,
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(colors.liveDot, colors.live),
              center = Offset(ballPos.x - r * 0.25f, ballPos.y - r * 0.25f),
              radius = r * 1.25f,
            ),
          radius = r,
          center = ballPos,
        )
        rotate(degrees = tBall * 680f, pivot = ballPos) {
          drawArc(
            color = colors.onSurface.copy(alpha = 0.88f),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(ballPos.x - r * 0.65f, ballPos.y - r * 0.65f),
            size = androidx.compose.ui.geometry.Size(r * 1.3f, r * 1.3f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
    }

    // Broadcast Scoreboard Overlay at Bottom with Animated Runs & Wickets Counter
    Surface(
      color = colors.surfaceContainer.copy(alpha = 0.92f),
      border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.45f)),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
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
            text = "CRR 9.75  ·  18.4 OV",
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
            text = "$animatedRuns / $animatedWickets",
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
}

@Composable
private fun CricketUniverseSlideShowcaseOverlay(
  isActive: Boolean,
  reducedMotion: Boolean,
  ambientDrift: Float,
) {
  val colors = WicketXThemeTokens.colors
  val density = LocalDensity.current.density
  val revealProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(isActive, reducedMotion) {
    if (reducedMotion) {
      revealProgress.snapTo(1f)
    } else if (isActive) {
      revealProgress.snapTo(0f)
      revealProgress.animateTo(1f, tween(durationMillis = 1050, easing = FastOutSlowInEasing))
    }
  }

  val p = revealProgress.value
  val trophyRotationY = if (reducedMotion) 0f else sin(ambientDrift * 2f) * 24f

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top: Rotating 3D-inspired Cricket Trophy + Compact Player Profile Cards
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // 3D-Rotating Trophy Emblem
      Surface(
        shape = CircleShape,
        color = colors.surfaceContainer.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, colors.premiumGold.copy(alpha = 0.78f)),
        shadowElevation = 12.dp,
        modifier =
          Modifier
            .size(56.dp)
            .graphicsLayer {
              rotationY = trophyRotationY
              cameraDistance = 12f * density
              val s = if (reducedMotion) 1f else lerp(0.8f, 1f, (p * 1.8f).coerceIn(0f, 1f))
              scaleX = s
              scaleY = s
              alpha = (p * 2f).coerceIn(0f, 1f)
            },
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = colors.premiumGold,
            modifier = Modifier.size(30.dp),
          )
        }
      }

      // Staggered Mini Player Profile Cards
      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val card1Reveal = ((p - 0.10f) * 2.2f).coerceIn(0f, 1f)
        val card2Reveal = ((p - 0.24f) * 2.2f).coerceIn(0f, 1f)
        MiniPlayerProfileBadge(
          name = "A. SHARMA",
          metric = "AVG 51.4",
          modifier =
            Modifier
              .weight(1f)
              .graphicsLayer {
                alpha = if (reducedMotion) 1f else card1Reveal
                translationY = if (reducedMotion) 0f else (1f - card1Reveal) * 12f * density
              },
        )
        MiniPlayerProfileBadge(
          name = "R. KHAN",
          metric = "ECO 6.25",
          modifier =
            Modifier
              .weight(1f)
              .graphicsLayer {
                alpha = if (reducedMotion) 1f else card2Reveal
                translationY = if (reducedMotion) 0f else (1f - card2Reveal) * 12f * density
              },
        )
      }
    }

    // Bottom: Animated Cricket Statistics Graph + Progressive Leaderboard + WicketX Branding Moment
    Surface(
      color = colors.surfaceContainer.copy(alpha = 0.93f),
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
              text = "STANDINGS & CAREER STATS",
              style = MaterialTheme.typography.labelSmall,
              color = colors.neonGreen,
            )
            Text(
              text = "1,482 RUNS  ·  SR 146.8",
              style = WicketXScoreTypography.ScoreSm,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          // Self-drawing statistics sparkline
          val fullPath = remember { Path() }
          val partialPath = remember { Path() }
          val pathMeasure = remember { PathMeasure() }

          Canvas(modifier = Modifier.width(82.dp).height(24.dp)) {
            if (size.width <= 1f || size.height <= 1f) return@Canvas
            val pts =
              listOf(
                Offset(0f, size.height * 0.85f),
                Offset(size.width * 0.25f, size.height * 0.58f),
                Offset(size.width * 0.50f, size.height * 0.68f),
                Offset(size.width * 0.75f, size.height * 0.26f),
                Offset(size.width, size.height * 0.12f),
              )
            fullPath.reset()
            fullPath.moveTo(pts.first().x, pts.first().y)
            for (i in 1 until pts.size) {
              fullPath.lineTo(pts[i].x, pts[i].y)
            }
            pathMeasure.setPath(fullPath, false)
            partialPath.reset()
            pathMeasure.getSegment(0f, pathMeasure.length * p, partialPath, true)

            drawPath(
              path = partialPath,
              color = colors.neonGreen,
              style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )
            if (p > 0.08f && pathMeasure.length > 0f) {
              val headPos = pathMeasure.getPosition(pathMeasure.length * p)
              drawCircle(color = colors.neonGreen, radius = 3.dp.toPx(), center = headPos)
            }
          }
        }

        LeaderboardPreviewRow(
          rank = "01",
          team = "ROYALS XI",
          stats = "12  ·  +1.64",
          progress = 0.90f * p,
          highlight = true,
        )
        LeaderboardPreviewRow(
          rank = "02",
          team = "STRIKERS",
          stats = "10  ·  +0.92",
          progress = 0.70f * ((p - 0.15f) / 0.85f).coerceIn(0f, 1f),
          highlight = false,
        )

        // Closing WicketX Branding Signature Strip
        val brandReveal = ((p - 0.35f) * 1.8f).coerceIn(0f, 1f)
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(top = 2.dp)
              .graphicsLayer { alpha = if (reducedMotion) 1f else brandReveal },
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
            painter = painterResource(id = R.drawable.wicketx_logo),
            contentDescription = stringResource(id = R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp)),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "POWERED BY WICKETX",
            style = MaterialTheme.typography.labelSmall,
            color = colors.neonGreen,
          )
        }
      }
    }
  }
}

@Composable
private fun MiniPlayerProfileBadge(
  name: String,
  metric: String,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    color = colors.surfaceContainer.copy(alpha = 0.90f),
    border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.35f)),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = name,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = metric,
        style = WicketXScoreTypography.ScoreSm,
        color = colors.neonGreen,
        maxLines = 1,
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

@Preview(showBackground = true, name = "Onboarding Slide 1 - Welcome")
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

@Preview(showBackground = true, name = "Onboarding Slide 2 - Live")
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

@Preview(showBackground = true, name = "Onboarding Slide 3 - Universe")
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
