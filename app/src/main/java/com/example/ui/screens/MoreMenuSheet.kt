package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.AppVersionInfo
import com.example.R
import com.example.data.model.SubscriptionBadge
import com.example.ui.components.SubscriptionBadgePill
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.theme.WicketXThemeTokens

enum class MoreMenuOption(
  val label: String,
  val icon: ImageVector,
  val testTagSuffix: String,
) {
  MY_PROFILE("My Profile", Icons.Filled.AccountCircle, "my_profile"),
  MY_MATCHES("My Matches", Icons.Filled.SportsCricket, "my_matches"),
  MY_TOURNAMENTS("My Tournaments", Icons.Filled.EmojiEvents, "my_tournaments"),
  PROFILE("Profile", Icons.Filled.AccountBox, "profile"),
  MY_TEAMS("My Teams", Icons.Filled.Groups, "my_teams"),
  MY_CLUBS("My Clubs", Icons.Filled.Shield, "my_clubs"),
  START_MATCH("Start Match", Icons.Filled.PlayCircleFilled, "start_match"),
  CREATE_TOURNAMENT("Create Tournament", Icons.Filled.WorkspacePremium, "create_tournament"),
  REGISTER_AS_CLUB("Register As Club", Icons.Filled.AddBusiness, "register_as_club"),
  FOLLOWING("Following", Icons.Filled.Favorite, "following"),
  SETTINGS("Settings", Icons.Filled.Settings, "settings"),
  SUPPORT("Support", Icons.Filled.SupportAgent, "support"),
}

@Composable
fun WicketXMoreMenuSheet(
  visible: Boolean,
  userDisplayName: String,
  isGuest: Boolean,
  badge: SubscriptionBadge,
  appVersion: String = AppVersionInfo.currentVersion,
  onOptionClick: (MoreMenuOption) -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpandedLayout = maxWidth >= 600.dp

    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(animationSpec = tween(durationMillis = 200)),
      exit = fadeOut(animationSpec = tween(durationMillis = 180)),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.64f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onDismiss,
            )
            .testTag("more_menu_scrim"),
      )
    }

    AnimatedVisibility(
      visible = visible,
      enter =
        if (isExpandedLayout) {
          fadeIn(tween(220)) + scaleIn(
            initialScale = 0.94f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
          )
        } else {
          fadeIn(tween(180)) + slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium),
          )
        },
      exit =
        if (isExpandedLayout) {
          fadeOut(tween(160)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160))
        } else {
          fadeOut(tween(160)) + slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(200),
          )
        },
      modifier =
        Modifier
          .align(if (isExpandedLayout) Alignment.Center else Alignment.BottomCenter)
          .padding(horizontal = if (isExpandedLayout) 24.dp else 0.dp),
    ) {
      Surface(
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shape =
          if (isExpandedLayout) {
            RoundedCornerShape(24.dp)
          } else {
            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
          },
        tonalElevation = 8.dp,
        shadowElevation = 16.dp,
        modifier =
          Modifier
            .widthIn(max = if (isExpandedLayout) 540.dp else 640.dp)
            .fillMaxWidth()
            .heightIn(max = if (isExpandedLayout) 680.dp else maxHeight * 0.88f)
            .pointerInput(Unit) { detectTapGestures { } }
            .navigationBarsPadding()
            .testTag("more_menu_sheet"),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          if (!isExpandedLayout) {
            Box(
              modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.outline),
              )
            }
          }

          // Header with signed-in identity summary and close button
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = if (isGuest) "Guest Explorer" else userDisplayName.ifBlank { "Cricket Fan" },
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                SubscriptionBadgePill(badge = badge)
              }
              Text(
                text = "WicketX Hub & Quick Actions",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(48.dp).testTag("more_menu_close_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close More menu",
                tint = colors.onSurfaceVariant,
              )
            }
          }

          HorizontalDivider(color = colors.outlineVariant)

          LazyColumn(
            modifier =
              Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .testTag("more_menu_options_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            itemsIndexed(
              items = MoreMenuOption.entries,
              key = { _, option -> option.name },
            ) { _, option ->
              MoreMenuItemRow(
                option = option,
                onClick = { onOptionClick(option) },
              )
            }
          }

          HorizontalDivider(color = colors.outlineVariant)

          // Dynamic application version footer
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(colors.pitchBlack.copy(alpha = 0.72f))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(id = R.string.app_name),
              style = MaterialTheme.typography.labelLarge,
              color = colors.onSurfaceVariant,
            )
            Text(
              text = "Version $appVersion",
              style = WicketXScoreTypography.ScoreSm,
              color = colors.neonGreen,
              modifier = Modifier.testTag("more_menu_version_text"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MoreMenuItemRow(
  option: MoreMenuOption,
  onClick: () -> Unit,
) {
  val colors = WicketXThemeTokens.colors
  val isActionHighlight =
    option == MoreMenuOption.START_MATCH ||
      option == MoreMenuOption.CREATE_TOURNAMENT ||
      option == MoreMenuOption.REGISTER_AS_CLUB

  Surface(
    onClick = onClick,
    color = if (isActionHighlight) colors.pitchBlack else Color.Transparent,
    shape = RoundedCornerShape(14.dp),
    border =
      if (isActionHighlight) {
        BorderStroke(1.dp, colors.neonGreen.copy(alpha = 0.28f))
      } else {
        null
      },
    modifier =
      Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .testTag("more_menu_item_${option.testTagSuffix}"),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color =
          if (isActionHighlight) colors.neonGreen.copy(alpha = 0.16f)
          else colors.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = option.icon,
            contentDescription = null,
            tint = if (isActionHighlight) colors.neonGreen else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Text(
        text = option.label,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = if (isActionHighlight) FontWeight.SemiBold else FontWeight.Medium,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = colors.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun HubScreenTopBar(
  title: String,
  subtitle: String? = null,
  onBack: () -> Unit,
  backTestTag: String,
  trailingContent: @Composable (() -> Unit)? = null,
) {
  val colors = WicketXThemeTokens.colors
  Surface(color = colors.pitchBlack) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag(backTestTag),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(id = R.string.cd_back),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (trailingContent != null) {
          trailingContent()
        }
      }
      HorizontalDivider(color = colors.outlineVariant)
    }
  }
}

@Composable
fun HubEmptyStateCard(
  icon: ImageVector,
  title: String,
  description: String,
  actionLabel: String? = null,
  actionTestTag: String? = null,
  onAction: (() -> Unit)? = null,
  cardTestTag: String = "hub_empty_state_card",
) {
  val colors = WicketXThemeTokens.colors
  Card(
    modifier = Modifier.fillMaxWidth().testTag(cardTestTag),
    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    border = BorderStroke(1.dp, colors.outlineVariant),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        color = colors.primaryContainer.copy(alpha = 0.55f),
        shape = CircleShape,
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.neonGreen,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(Modifier.height(2.dp))
        Button(
          onClick = onAction,
          colors = ButtonDefaults.buttonColors(containerColor = colors.neonGreen, contentColor = colors.onNeonGreen),
          modifier =
            Modifier
              .fillMaxWidth()
              .height(48.dp)
              .let { if (actionTestTag != null) it.testTag(actionTestTag) else it },
        ) {
          Text(actionLabel, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
