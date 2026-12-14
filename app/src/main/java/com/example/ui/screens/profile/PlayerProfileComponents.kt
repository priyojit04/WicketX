package com.example.ui.screens.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.PlayerCareerAnalytics
import com.example.data.model.PlayerProfileRecord
import com.example.ui.components.SubscriptionBadgePill
import com.example.ui.theme.WicketXScoreTypography
import com.example.ui.viewmodel.WicketXUserDashboard
import java.io.File
import java.io.FileOutputStream

enum class ProfileDashboardSection(val routeKey: String, val title: String) {
  DASHBOARD("dashboard", "Player Profile"),
  OVERVIEW("overview", "Overview"),
  STATISTICS("statistics", "Statistics"),
  MATCHES("matches", "Matches"),
  TEAM("team", "Team"),
  TOURNAMENT("tournament", "Tournament"),
  CLUB("club", "Club"),
  INSIGHT("insight", "Insight"),
}

object ProfileThemeTokens {
  val PitchSurface = Color(0xFF0A0D12)
  val CharcoalCard = Color(0xFF141821)
  val CharcoalElevated = Color(0xFF1C222E)
  val CardStroke = Color(0xFF283142)
  val NeonLime = Color(0xFFB5F83C)
  val OnNeonLime = Color(0xFF0A1200)
  val WhiteText = Color(0xFFFFFFFF)
  val MutedText = Color(0xFF9AA5B8)
  val CyanAccent = Color(0xFF38BDF8)
  val AmberAccent = Color(0xFFFBBF24)
}

fun localAvatarFile(context: Context, playerUniqueId: String): File {
  val dir = File(context.filesDir, "profile_avatars")
  if (!dir.exists()) dir.mkdirs()
  val safeName = playerUniqueId.ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
  return File(dir, "$safeName.jpg")
}

fun savePickedAvatarLocally(context: Context, playerUniqueId: String, uri: Uri): String? =
  runCatching {
    val dest = localAvatarFile(context, playerUniqueId)
    context.contentResolver.openInputStream(uri)?.use { input ->
      FileOutputStream(dest).use { output ->
        input.copyTo(output)
      }
    }
    if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
  }.getOrNull()

@Composable
fun PlayerAvatar(
  displayName: String,
  photoModel: Any?,
  size: Dp = 72.dp,
  modifier: Modifier = Modifier,
) {
  val initials =
    remember(displayName) {
      displayName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "WX" }
    }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            listOf(
              ProfileThemeTokens.NeonLime.copy(alpha = 0.28f),
              ProfileThemeTokens.CharcoalElevated,
            )
          )
        )
        .border(2.dp, ProfileThemeTokens.NeonLime, CircleShape),
  ) {
    if (photoModel != null && photoModel.toString().isNotBlank()) {
      SubcomposeAsyncImage(
        model = photoModel,
        contentDescription = "$displayName profile photo",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(CircleShape),
        loading = {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = initials,
              style = MaterialTheme.typography.titleLarge,
              color = ProfileThemeTokens.NeonLime,
              fontWeight = FontWeight.Bold,
            )
          }
        },
        error = {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = initials,
              style = MaterialTheme.typography.titleLarge,
              color = ProfileThemeTokens.NeonLime,
              fontWeight = FontWeight.Bold,
            )
          }
        },
      )
    } else {
      Text(
        text = initials,
        style = MaterialTheme.typography.titleLarge,
        color = ProfileThemeTokens.NeonLime,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerProfileHeaderCard(
  dashboard: WicketXUserDashboard,
  analytics: PlayerCareerAnalytics,
  isBusy: Boolean,
  onEditBioClick: () -> Unit,
  onShareProfile: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val profile = dashboard.playerProfile
  val uniqueId =
    profile?.playerUniqueId?.takeIf { it.isNotBlank() }
      ?: dashboard.account.playerUniqueId
  val displayName =
    profile?.displayName?.takeIf { it.isNotBlank() }
      ?: dashboard.account.fullName.ifBlank { "WicketX Player" }
  val roleLabel = profile?.roleLabel?.takeIf { it.isNotBlank() } ?: "All-Rounder"
  val nationality = profile?.nationality?.takeIf { it.isNotBlank() } ?: "Not specified"
  val battingStyle = profile?.battingStyle?.takeIf { it.isNotBlank() } ?: "Not set"
  val bowlingStyle = profile?.bowlingStyle?.takeIf { it.isNotBlank() } ?: "Not set"

  val localAvatar = remember(uniqueId, profile?.updatedAt) { localAvatarFile(context, uniqueId) }
  val photoModel: Any? =
    remember(localAvatar, localAvatar.lastModified(), profile?.photoUrl) {
      when {
        localAvatar.exists() && localAvatar.length() > 0L -> localAvatar
        !profile?.photoUrl.isNullOrBlank() -> profile?.photoUrl
        else -> null
      }
    }

  var copiedId by remember { mutableStateOf(false) }

  Card(
    modifier = modifier.fillMaxWidth().testTag("player_profile_header_card"),
    colors = CardDefaults.cardColors(containerColor = ProfileThemeTokens.CharcoalCard),
    border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime.copy(alpha = 0.48f)),
    shape = RoundedCornerShape(22.dp),
  ) {
    Column(
      modifier =
        Modifier
          .background(
            Brush.verticalGradient(
              listOf(
                ProfileThemeTokens.NeonLime.copy(alpha = 0.09f),
                ProfileThemeTokens.CharcoalCard,
              )
            )
          )
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(modifier = Modifier.clickable(enabled = !dashboard.isGuest, onClick = onEditBioClick)) {
          PlayerAvatar(
            displayName = displayName,
            photoModel = photoModel,
            size = 76.dp,
            modifier = Modifier.testTag("profile_header_avatar"),
          )
          if (!dashboard.isGuest) {
            Surface(
              color = ProfileThemeTokens.NeonLime,
              shape = CircleShape,
              modifier = Modifier.align(Alignment.BottomEnd).size(24.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.CameraAlt,
                  contentDescription = "Edit player photo",
                  tint = ProfileThemeTokens.OnNeonLime,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = displayName,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = ProfileThemeTokens.WhiteText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).testTag("profile_header_name"),
            )
            Spacer(modifier = Modifier.width(8.dp))
            SubscriptionBadgePill(badge = dashboard.statusSummary.badge)
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = ProfileThemeTokens.NeonLime.copy(alpha = 0.16f),
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime.copy(alpha = 0.55f)),
            ) {
              Text(
                text = roleLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = ProfileThemeTokens.NeonLime,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).testTag("profile_header_role"),
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Flag,
                contentDescription = "Nationality",
                tint = ProfileThemeTokens.MutedText,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = nationality,
                style = MaterialTheme.typography.bodySmall,
                color = ProfileThemeTokens.MutedText,
                modifier = Modifier.testTag("profile_header_nationality"),
              )
            }
          }

          if (!dashboard.isGuest) {
            TextButton(
              onClick = onEditBioClick,
              enabled = !isBusy,
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp),
              modifier = Modifier.testTag("profile_edit_bio_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit player details",
                tint = ProfileThemeTokens.NeonLime,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Edit Profile & Bio",
                style = MaterialTheme.typography.labelLarge,
                color = ProfileThemeTokens.NeonLime,
              )
            }
          }
        }
      }

      // Batting & Bowling Style Pills
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ProfileBioInfoChip(
          icon = Icons.Filled.SportsCricket,
          label = "Batting",
          value = battingStyle,
          modifier = Modifier.testTag("profile_header_batting_style"),
        )
        ProfileBioInfoChip(
          icon = Icons.Filled.SportsBaseball,
          label = "Bowling",
          value = bowlingStyle,
          modifier = Modifier.testTag("profile_header_bowling_style"),
        )
      }

      // Permanent WicketX Player ID + Copy + Share row
      Surface(
        color = ProfileThemeTokens.PitchSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
        modifier = Modifier.fillMaxWidth().testTag("profile_player_unique_id_card"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Filled.Badge,
                contentDescription = "Permanent WicketX Player ID",
                tint = ProfileThemeTokens.NeonLime,
              )
              Column {
                Text(
                  text = "PERMANENT WICKETX PLAYER ID",
                  style = MaterialTheme.typography.labelSmall,
                  color = ProfileThemeTokens.MutedText,
                )
                Text(
                  text = uniqueId.ifBlank { "Sign in to assign ID" },
                  style = WicketXScoreTypography.ScoreMd.copy(fontFamily = FontFamily.Monospace),
                  color = ProfileThemeTokens.NeonLime,
                  modifier = Modifier.testTag("profile_player_unique_id_text"),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                if (uniqueId.isNotBlank()) {
                  clipboardManager.setText(AnnotatedString(uniqueId))
                  copiedId = true
                }
              },
              enabled = uniqueId.isNotBlank(),
              border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime),
              modifier = Modifier.weight(1f).height(48.dp).testTag("copy_player_id_button"),
            ) {
              Icon(
                imageVector = if (copiedId) Icons.Filled.Check else Icons.Filled.ContentCopy,
                contentDescription = "Copy Player ID",
                tint = ProfileThemeTokens.NeonLime,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (copiedId) "Copied ID" else "Copy ID",
                color = ProfileThemeTokens.NeonLime,
                maxLines = 1,
              )
            }

            Button(
              onClick = {
                val shareBody =
                  buildString {
                    appendLine("$displayName · $roleLabel")
                    if (nationality != "Not specified") appendLine("Nationality: $nationality")
                    if (battingStyle != "Not set") appendLine("Batting: $battingStyle")
                    if (bowlingStyle != "Not set") appendLine("Bowling: $bowlingStyle")
                    if (uniqueId.isNotBlank()) appendLine("WicketX Player ID: $uniqueId")
                    append(
                      "Career: ${analytics.batting.runs} Runs · ${analytics.bowling.wickets} Wickets · ${analytics.catches} Catches (${analytics.batting.matches} Matches)"
                    )
                  }
                onShareProfile(shareBody)
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ProfileThemeTokens.NeonLime,
                  contentColor = ProfileThemeTokens.OnNeonLime,
                ),
              modifier = Modifier.weight(1f).height(48.dp).testTag("share_profile_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = "Share Player Profile",
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "Share Profile", fontWeight = FontWeight.Bold, maxLines = 1)
            }
          }
        }
      }

      HorizontalDivider(color = ProfileThemeTokens.CardStroke)

      // Career Summary Strip: Total Runs, Total Wickets, Total Catches
      Row(
        modifier = Modifier.fillMaxWidth().testTag("profile_career_summary_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        CareerSummaryPill(
          label = "Total Runs",
          value = analytics.batting.runs.toString(),
          accent = ProfileThemeTokens.NeonLime,
          modifier = Modifier.weight(1f).testTag("career_summary_runs"),
        )
        CareerSummaryPill(
          label = "Total Wickets",
          value = analytics.bowling.wickets.toString(),
          accent = ProfileThemeTokens.CyanAccent,
          modifier = Modifier.weight(1f).testTag("career_summary_wickets"),
        )
        CareerSummaryPill(
          label = "Total Catches",
          value = analytics.catches.toString(),
          accent = ProfileThemeTokens.AmberAccent,
          modifier = Modifier.weight(1f).testTag("career_summary_catches"),
        )
      }
    }
  }
}

@Composable
private fun ProfileBioInfoChip(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = ProfileThemeTokens.CharcoalElevated,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, ProfileThemeTokens.CardStroke),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = ProfileThemeTokens.NeonLime,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = "$label: ",
        style = MaterialTheme.typography.labelSmall,
        color = ProfileThemeTokens.MutedText,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = ProfileThemeTokens.WhiteText,
      )
    }
  }
}

@Composable
private fun CareerSummaryPill(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = ProfileThemeTokens.PitchSurface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
    modifier = modifier.semantics(mergeDescendants = true) {},
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = value,
        style = WicketXScoreTypography.ScoreLg,
        fontWeight = FontWeight.Bold,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = ProfileThemeTokens.MutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditPlayerBioDialog(
  initialName: String,
  playerUniqueId: String,
  profile: PlayerProfileRecord?,
  isBusy: Boolean,
  onSave: (
    displayName: String,
    roleLabel: String,
    nationality: String,
    battingStyle: String,
    bowlingStyle: String,
    photoUrl: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var name by remember(initialName) { mutableStateOf(initialName) }
  var role by remember(profile?.roleLabel) { mutableStateOf(profile?.roleLabel?.ifBlank { "All-Rounder" } ?: "All-Rounder") }
  var nationality by remember(profile?.nationality) { mutableStateOf(profile?.nationality.orEmpty()) }
  var battingStyle by remember(profile?.battingStyle) { mutableStateOf(profile?.battingStyle.orEmpty()) }
  var bowlingStyle by remember(profile?.bowlingStyle) { mutableStateOf(profile?.bowlingStyle.orEmpty()) }
  var photoUrl by remember(profile?.photoUrl) { mutableStateOf(profile?.photoUrl.orEmpty()) }
  var localSavedMsg by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        val savedPath = savePickedAvatarLocally(context, playerUniqueId, uri)
        if (savedPath != null) {
          localSavedMsg = "Selected local profile photo"
        }
      }
    }

  val roles = listOf("Batter", "Bowler", "All-Rounder", "Wicketkeeper")
  val battingPresets = listOf("Right-Hand Bat", "Left-Hand Bat")
  val bowlingPresets = listOf("Right-Arm Fast", "Right-Arm Medium", "Right-Arm Offbreak", "Left-Arm Fast", "Left-Arm Orthodox", "Legbreak")

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ProfileThemeTokens.CharcoalCard,
    title = {
      Text(
        text = "Edit Player Profile",
        color = ProfileThemeTokens.WhiteText,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          border = BorderStroke(1.dp, ProfileThemeTokens.NeonLime),
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_pick_photo_button"),
        ) {
          Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = ProfileThemeTokens.NeonLime, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Choose Profile Photo", color = ProfileThemeTokens.NeonLime)
        }
        if (localSavedMsg != null) {
          Text(localSavedMsg.orEmpty(), style = MaterialTheme.typography.labelSmall, color = ProfileThemeTokens.NeonLime)
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Player Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_name_input"),
        )
        OutlinedTextField(
          value = nationality,
          onValueChange = { nationality = it },
          label = { Text("Nationality") },
          placeholder = { Text("e.g. India") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_nationality_input"),
        )

        Text("Playing Role", style = MaterialTheme.typography.labelMedium, color = ProfileThemeTokens.MutedText)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          roles.forEach { option ->
            val selected = role == option
            FilterChip(
              selected = selected,
              onClick = { role = option },
              label = { Text(option) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ProfileThemeTokens.NeonLime,
                  selectedLabelColor = ProfileThemeTokens.OnNeonLime,
                ),
            )
          }
        }

        Text("Batting Style", style = MaterialTheme.typography.labelMedium, color = ProfileThemeTokens.MutedText)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          battingPresets.forEach { preset ->
            FilterChip(
              selected = battingStyle == preset,
              onClick = { battingStyle = preset },
              label = { Text(preset) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ProfileThemeTokens.NeonLime,
                  selectedLabelColor = ProfileThemeTokens.OnNeonLime,
                ),
            )
          }
        }
        OutlinedTextField(
          value = battingStyle,
          onValueChange = { battingStyle = it },
          label = { Text("Custom Batting Style") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_batting_input"),
        )

        Text("Bowling Style", style = MaterialTheme.typography.labelMedium, color = ProfileThemeTokens.MutedText)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          bowlingPresets.forEach { preset ->
            FilterChip(
              selected = bowlingStyle == preset,
              onClick = { bowlingStyle = preset },
              label = { Text(preset) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ProfileThemeTokens.NeonLime,
                  selectedLabelColor = ProfileThemeTokens.OnNeonLime,
                ),
            )
          }
        }
        OutlinedTextField(
          value = bowlingStyle,
          onValueChange = { bowlingStyle = it },
          label = { Text("Custom Bowling Style") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_bowling_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(name.trim(), role, nationality.trim(), battingStyle.trim(), bowlingStyle.trim(), photoUrl.trim())
        },
        enabled = !isBusy && name.trim().length >= 2,
        colors = ButtonDefaults.buttonColors(containerColor = ProfileThemeTokens.NeonLime, contentColor = ProfileThemeTokens.OnNeonLime),
        modifier = Modifier.testTag("edit_bio_save_button"),
      ) {
        Text("Save Profile", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = ProfileThemeTokens.MutedText)
      }
    },
  )
}

fun sharePlayerProfileText(context: Context, shareBody: String) {
  val sendIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "WicketX Player Profile")
      putExtra(Intent.EXTRA_TEXT, shareBody)
    }
  val chooser = Intent.createChooser(sendIntent, "Share WicketX Player Profile")
  chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  runCatching { context.startActivity(chooser) }
}
