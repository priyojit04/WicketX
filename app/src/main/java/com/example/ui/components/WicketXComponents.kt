package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.MatchStatus
import com.example.data.model.SubscriptionBadge
import com.example.data.model.TeamScore
import com.example.data.model.TeamTintKey
import com.example.data.model.TournamentRecord
import com.example.notifications.PinnedScoreSummary
import com.example.ui.theme.TeamAustraliaGold
import com.example.ui.theme.TeamBanGreen
import com.example.ui.theme.TeamCskYellow
import com.example.ui.theme.TeamEnglandBlue
import com.example.ui.theme.TeamIndiaBlue
import com.example.ui.theme.TeamMiBlue
import com.example.ui.theme.TeamNzBlack
import com.example.ui.theme.TeamPakGreen
import com.example.ui.theme.TeamRcbRed
import com.example.ui.theme.TeamSlBlue
import com.example.ui.theme.TeamSouthAfricaGreen
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens

@Composable
fun teamColor(tintKey: TeamTintKey): Color {
  val colors = WicketXThemeTokens.colors
  return when (tintKey) {
    TeamTintKey.INDIA -> TeamIndiaBlue
    TeamTintKey.AUSTRALIA -> TeamAustraliaGold
    TeamTintKey.ENGLAND -> TeamEnglandBlue
    TeamTintKey.SOUTH_AFRICA -> TeamSouthAfricaGreen
    TeamTintKey.CSK -> TeamCskYellow
    TeamTintKey.MI -> TeamMiBlue
    TeamTintKey.RCB -> TeamRcbRed
    TeamTintKey.NZ -> TeamNzBlack
    TeamTintKey.PAK -> TeamPakGreen
    TeamTintKey.SL -> TeamSlBlue
    TeamTintKey.BAN -> TeamBanGreen
    TeamTintKey.CLUB -> colors.neonGreen
  }
}

@Composable
fun WicketXTopBar(
  badge: SubscriptionBadge,
  hasUnreadAlerts: Boolean,
  onSearchClick: () -> Unit,
  onNotificationsClick: () -> Unit,
  onProfileClick: () -> Unit,
  onSettingsClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    color = colors.pitchBlack,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Image(
            painter = painterResource(id = R.drawable.wicketx_logo),
            contentDescription = stringResource(id = R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp)),
          )
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              CompactTierTag(badge = badge)
            }
            Text(
              text = stringResource(id = R.string.tagline),
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onSearchClick,
            modifier = Modifier.size(44.dp).testTag("top_search_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = stringResource(id = R.string.cd_search),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Box {
            IconButton(
              onClick = onNotificationsClick,
              modifier = Modifier.size(44.dp).testTag("top_notifications_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = stringResource(id = R.string.cd_notifications),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (hasUnreadAlerts) {
              Box(
                modifier =
                  Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.liveDot)
              )
            }
          }
          IconButton(
            onClick = onProfileClick,
            modifier = Modifier.size(44.dp).testTag("top_profile_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.AccountCircle,
              contentDescription = stringResource(id = R.string.cd_profile),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.size(44.dp).testTag("top_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Settings,
              contentDescription = stringResource(id = R.string.cd_settings),
              tint = colors.onSurfaceVariant,
            )
          }
        }
      }
      HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
    }
  }
}

@Composable
fun CompactTierTag(badge: SubscriptionBadge) {
  val colors = WicketXThemeTokens.colors
  val (bg, fg) =
    when (badge.tier) {
      "premium" -> colors.premiumGold.copy(alpha = 0.2f) to colors.premiumGold
      "pro" -> colors.primaryContainer to colors.onPrimaryContainer
      "guest" -> colors.warning.copy(alpha = 0.16f) to colors.warning
      else -> colors.surfaceContainerHigh to colors.onSurfaceVariant
    }
  Surface(
    color = bg,
    shape = RoundedCornerShape(6.dp),
  ) {
    Text(
      text = badge.tier.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp).testTag("compact_tier_tag"),
    )
  }
}

@Composable
fun SubscriptionBadgePill(badge: SubscriptionBadge, modifier: Modifier = Modifier) {
  val colors = WicketXThemeTokens.colors
  val (bg, fg) =
    when (badge.tier) {
      "premium" -> colors.premiumGold to colors.onPremiumGold
      "pro" -> colors.neonGreen to colors.onNeonGreen
      "guest" -> colors.warning.copy(alpha = 0.18f) to colors.warning
      else -> colors.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
    }
  Surface(
    color = bg,
    shape = RoundedCornerShape(999.dp),
    modifier = modifier.testTag("subscription_badge_pill"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = if (badge.tier == "free" || badge.tier == "guest") Icons.Filled.Star else Icons.Filled.Verified,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = badge.label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun LiveBadge(label: String = "LIVE") {
  val colors = WicketXThemeTokens.colors
  Surface(
    color = colors.live,
    shape = RoundedCornerShape(6.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(colors.liveDot)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun TeamCrestBadge(
  shortCode: String,
  tintKey: TeamTintKey,
  size: Dp = 30.dp,
) {
  val tint = teamColor(tintKey)
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier
        .size(size)
        .clip(RoundedCornerShape(8.dp))
        .background(tint.copy(alpha = 0.22f))
        .border(1.dp, tint.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
  ) {
    Text(
      text = shortCode.take(3),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun BallOutcomeChip(token: String) {
  val colors = WicketXThemeTokens.colors
  val (bg, fg, borderCol) =
    when (token) {
      "6" -> Triple(colors.neonGreen, colors.onNeonGreen, colors.neonGreen)
      "4" -> Triple(colors.primaryContainer, colors.onPrimaryContainer, colors.neonGreen.copy(alpha = 0.6f))
      "W" -> Triple(colors.live, MaterialTheme.colorScheme.onSurface, colors.liveDot)
      "WD", "NB" -> Triple(colors.warning.copy(alpha = 0.2f), colors.warning, colors.warning)
      else -> Triple(colors.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface, colors.outlineVariant)
    }
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(bg)
        .border(1.dp, borderCol, CircleShape),
  ) {
    Text(
      text = token,
      style = WicketXScoreTypography.ScoreSm,
      color = fg,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun SectionHeaderRow(
  title: String,
  actionLabel: String,
  testTag: String,
  onActionClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = actionLabel,
      style = MaterialTheme.typography.labelLarge,
      color = colors.neonGreen,
      modifier =
        Modifier
          .clip(RoundedCornerShape(6.dp))
          .clickable(onClick = onActionClick)
          .padding(horizontal = 8.dp, vertical = 6.dp)
          .testTag(testTag),
    )
  }
}

@Composable
fun TeamScoreRow(
  team: TeamScore,
  isPrimaryScore: Boolean = true,
  isActiveBatting: Boolean = false,
) {
  val colors = WicketXThemeTokens.colors
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      TeamCrestBadge(shortCode = team.shortCode, tintKey = team.tintKey)
      Text(
        text = team.name,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = if (isActiveBatting) FontWeight.Bold else FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
      if (isActiveBatting) {
        Box(
          modifier =
            Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(colors.neonGreen)
        )
      }
    }
    Spacer(modifier = Modifier.width(8.dp))
    if (team.yetToBat) {
      Text(
        text = "Yet to bat",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = team.formattedScore,
          style = if (isPrimaryScore) WicketXScoreTypography.ScoreMd else WicketXScoreTypography.ScoreSm,
          color = if (isActiveBatting) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
        )
        if (team.overs.isNotBlank()) {
          Text(
            text = stringResource(id = R.string.overs_format, team.overs),
            style = WicketXScoreTypography.ScoreSm,
            color = colors.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun RunRatePill(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    color = colors.pitchBlack,
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = colors.onSurfaceVariant,
      )
      Text(
        text = value,
        style = WicketXScoreTypography.ScoreSm,
        color = accentColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun FollowToggleButton(
  isFollowed: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    onClick = onClick,
    color = if (isFollowed) colors.primaryContainer else colors.surfaceContainerHigh,
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, if (isFollowed) colors.neonGreen else colors.outline),
    modifier = modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
      Icon(
        imageVector = if (isFollowed) Icons.Filled.Check else Icons.Filled.Add,
        contentDescription = stringResource(id = if (isFollowed) R.string.following_cta else R.string.follow_cta),
        tint = if (isFollowed) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = stringResource(id = if (isFollowed) R.string.following_cta else R.string.follow_cta),
        style = MaterialTheme.typography.labelLarge,
        color = if (isFollowed) colors.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun PinScoreButton(
  isPinned: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  labelOverride: String? = null,
) {
  val colors = WicketXThemeTokens.colors
  val labelText =
    labelOverride ?: stringResource(id = if (isPinned) R.string.pinned_score else R.string.pin_score)
  Surface(
    onClick = onClick,
    color = if (isPinned) colors.primaryContainer else colors.surfaceContainerHigh,
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, if (isPinned) colors.neonGreen else colors.outlineVariant),
    modifier = modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
      Icon(
        imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
        contentDescription = labelText,
        tint = if (isPinned) colors.neonGreen else colors.onSurfaceVariant,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = labelText,
        style = MaterialTheme.typography.labelSmall,
        color = if (isPinned) colors.onPrimaryContainer else colors.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun PinnedLiveScoreBar(
  summary: PinnedScoreSummary,
  onOpenPinned: () -> Unit,
  onUnpin: () -> Unit,
  modifier: Modifier = Modifier,
  trackedCount: Int = 1,
  activeIndex: Int = 0,
  onPreviousMatch: (() -> Unit)? = null,
  onNextMatch: (() -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  Surface(
    onClick = onOpenPinned,
    color = colors.surfaceContainer,
    border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.65f)),
    shape = RoundedCornerShape(14.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .testTag("pinned_live_score_bar"),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(
                colors.primaryContainer.copy(alpha = 0.45f),
                colors.surfaceContainer,
              )
            )
          )
          .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.wicketx_logo),
        contentDescription = stringResource(id = R.string.cd_brand_logo),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp)),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          LiveBadge(summary.badgeText.ifBlank { stringResource(id = R.string.pinned_live_label) })
          Text(
            text = summary.titleLine,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (summary.trackingLabel.isNotBlank()) {
            Surface(
              color = colors.pitchBlack,
              shape = RoundedCornerShape(4.dp),
            ) {
              Text(
                text = summary.trackingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colors.neonGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
              )
            }
          }
        }
        Text(
          text = summary.scoreLine,
          style = WicketXScoreTypography.ScoreSm,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = summary.summaryLine,
          style = MaterialTheme.typography.bodySmall,
          color = colors.neonGreen,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (summary.lastBall != null) {
        BallOutcomeChip(token = summary.lastBall)
      }

      if (trackedCount > 1 && onPreviousMatch != null && onNextMatch != null) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onPreviousMatch,
            modifier = Modifier.size(32.dp).testTag("pinned_bar_prev_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = "Previous live match",
              tint = colors.neonGreen,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = "${activeIndex + 1}/$trackedCount",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
          )
          IconButton(
            onClick = onNextMatch,
            modifier = Modifier.size(32.dp).testTag("pinned_bar_next_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Next live match",
              tint = colors.neonGreen,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      IconButton(
        onClick = onUnpin,
        modifier = Modifier.size(40.dp).testTag("pinned_bar_unpin_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(id = R.string.unpin_score),
          tint = colors.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun ViewTournamentActionButton(
  tournamentName: String,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val colors = WicketXThemeTokens.colors
  OutlinedButton(
    onClick = onClick,
    border = BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.65f)),
    shape = MaterialTheme.shapes.small,
    modifier = modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Icon(
      imageVector = Icons.Filled.EmojiEvents,
      contentDescription = null,
      tint = colors.neonGreen,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = stringResource(id = R.string.view_tournament_cta),
      style = MaterialTheme.typography.labelLarge,
      color = colors.neonGreen,
      fontWeight = FontWeight.Bold,
    )
    if (tournamentName.isNotBlank()) {
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "· $tournamentName",
        style = MaterialTheme.typography.labelSmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
    }
    Spacer(modifier = Modifier.width(6.dp))
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
      contentDescription = null,
      tint = colors.neonGreen,
      modifier = Modifier.size(16.dp),
    )
  }
}

@Composable
fun MatchCard(
  match: CricketMatch,
  isReminded: Boolean,
  onOpenCentre: (CricketMatch) -> Unit,
  onToggleReminder: (String) -> Unit,
  onScoreClubMatch: () -> Unit,
  isPinned: Boolean = false,
  onTogglePin: ((String) -> Unit)? = null,
  associatedTournament: TournamentRecord? = null,
  onViewTournament: ((TournamentRecord) -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  val isLive = match.status == MatchStatus.LIVE
  Card(
    onClick = { onOpenCentre(match) },
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("match_card_${match.id}"),
    colors =
      CardDefaults.cardColors(
        containerColor = if (isLive) colors.surfaceContainer else colors.pitchBlack,
      ),
    border =
      BorderStroke(
        1.dp,
        when {
          isPinned -> colors.neonGreen.copy(alpha = 0.75f)
          isLive -> colors.outline
          else -> colors.outlineVariant
        },
      ),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = match.title,
            style = MaterialTheme.typography.labelLarge,
            color = if (isLive) MaterialTheme.colorScheme.onSurface else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (isLive && match.venue.isNotBlank()) {
            Text(
              text = match.venue,
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (onTogglePin != null && isLive) {
            PinScoreButton(
              isPinned = isPinned,
              onClick = { onTogglePin(match.id) },
              testTag = "pin_match_button_${match.id}",
            )
          }
          when (match.status) {
            MatchStatus.LIVE -> LiveBadge(match.statusBadge)
            MatchStatus.UPCOMING -> {
              Surface(
                color = colors.surfaceContainerHigh,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = match.statusBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.warning,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            MatchStatus.COMPLETED -> {
              Surface(
                color = colors.primaryContainer,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = match.statusBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            MatchStatus.ABANDONED -> {
              Surface(
                color = colors.error.copy(alpha = 0.2f),
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = match.statusBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.liveDot,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }

      if (match.status != MatchStatus.UPCOMING) {
        TeamScoreRow(
          team = match.teamA,
          isPrimaryScore = true,
          isActiveBatting = isLive && !match.teamA.yetToBat,
        )
        TeamScoreRow(
          team = match.teamB,
          isPrimaryScore = false,
          isActiveBatting = false,
        )
      } else {
        Text(
          text = match.venue,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (isLive && (match.crr.isNotBlank() || match.rrr.isNotBlank())) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (match.crr.isNotBlank()) {
            RunRatePill(
              label = stringResource(id = R.string.crr_short),
              value = match.crr,
              accentColor = colors.neonGreen,
              modifier = Modifier.testTag("match_crr_${match.id}"),
            )
          }
          if (match.rrr.isNotBlank()) {
            RunRatePill(
              label = stringResource(id = R.string.rrr_short),
              value = match.rrr,
              accentColor = colors.warning,
              modifier = Modifier.testTag("match_rrr_${match.id}"),
            )
          }
          Spacer(modifier = Modifier.weight(1f))
          Surface(
            color = colors.surfaceContainerHigh,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = match.formatLabel,
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Text(
        text = match.summaryLine,
        style = MaterialTheme.typography.bodySmall,
        color =
          when (match.status) {
            MatchStatus.LIVE, MatchStatus.COMPLETED -> colors.neonGreen
            MatchStatus.UPCOMING -> colors.onSurfaceVariant
            MatchStatus.ABANDONED -> colors.warning
          },
      )

      if (isLive && match.recentBalls.isNotEmpty()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(id = R.string.recent_label),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
          )
          match.recentBalls.take(6).forEach { ball ->
            BallOutcomeChip(token = ball)
          }
        }
      }

      if (isLive && match.keyPerformers.isNotBlank()) {
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.7f))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = match.keyPerformers,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(id = R.string.match_centre_cta),
            style = MaterialTheme.typography.labelSmall,
            color = colors.neonGreen,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      if (match.potm.isNotBlank()) {
        Text(
          text = match.potm,
          style = MaterialTheme.typography.labelSmall,
          color = colors.warning,
        )
      }

      if (match.status == MatchStatus.UPCOMING) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = colors.surfaceContainerHigh,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = match.formatLabel,
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }

          if (match.isLocalClub) {
            Button(
              onClick = onScoreClubMatch,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = colors.neonGreen,
                  contentColor = colors.onNeonGreen,
                ),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.testTag("score_match_button_${match.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.SportsScore,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(id = R.string.score_match),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          } else {
            OutlinedButton(
              onClick = { onToggleReminder(match.id) },
              border = BorderStroke(1.dp, if (isReminded) colors.neonGreen else colors.outline),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.testTag("remind_button_${match.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = if (isReminded) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(id = if (isReminded) R.string.reminded else R.string.remind_me),
                style = MaterialTheme.typography.labelLarge,
                color = if (isReminded) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (isLive && associatedTournament != null && onViewTournament != null) {
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.7f))
        ViewTournamentActionButton(
          tournamentName = associatedTournament.name,
          onClick = { onViewTournament(associatedTournament) },
          testTag = "view_tournament_button_${match.id}",
        )
      }
    }
  }
}
