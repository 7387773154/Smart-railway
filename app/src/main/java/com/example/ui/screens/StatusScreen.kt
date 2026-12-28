package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.SavedPnrEntity
import com.example.data.model.LiveLookupState
import com.example.data.model.LiveTrainStatusResult
import com.example.data.model.PnrStatusResult
import com.example.data.model.Train
import com.example.i18n.LocalAppStrings
import com.example.ui.StatusSubTab
import com.example.ui.components.RulesGuideTab
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TravelRulesGuideSheet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRailwayColors
import com.example.util.PortalLinks

@Composable
fun StatusScreen(
    activeSubTab: StatusSubTab,
    isLiveApiConfigured: Boolean,
    // PNR
    pnrInput: String,
    pnrNoteInput: String,
    pnrValidationError: Boolean,
    pnrLookupState: LiveLookupState<PnrStatusResult>,
    savedPnrs: List<SavedPnrEntity>,
    onPnrInputChange: (String) -> Unit,
    onPnrNoteChange: (String) -> Unit,
    onCheckPnr: () -> Unit,
    onPreviewDemoPnr: () -> Unit,
    onPickSavedPnr: (SavedPnrEntity) -> Unit,
    onDeleteSavedPnr: (String) -> Unit,
    // Live Status
    liveTrainInput: String,
    liveStartDayOffset: Int,
    liveValidationError: Boolean,
    liveLookupState: LiveLookupState<LiveTrainStatusResult>,
    livePreviewStopsTrain: Train?,
    quickPickTrains: List<Train>,
    onLiveTrainInputChange: (String) -> Unit,
    onSelectStartDay: (Int) -> Unit,
    onQuickPickLiveTrain: (Train) -> Unit,
    onCheckLiveStatus: (String) -> Unit,
    onOpenTimetable: (Train) -> Unit,
    // Navigation
    onSelectSubTab: (StatusSubTab) -> Unit,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    val context = LocalContext.current
    var showRulesGuide by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Cobalt Gradient Header + Segmented Pill Switcher
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(railwayColors.headerGradientStart, railwayColors.headerGradientEnd),
                    ),
                )
                .padding(top = topContentPadding + 14.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.statusTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    StatusPillBadge(
                        text = if (isLiveApiConfigured) strings.liveApiActiveBadge else strings.noFakeDataGuarantee,
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White,
                        icon = Icons.Rounded.VerifiedUser,
                    )
                }

                // Segmented Sub-Tab Control
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SegmentedSubTabButton(
                            label = strings.pnrTab,
                            icon = Icons.Rounded.ConfirmationNumber,
                            selected = activeSubTab == StatusSubTab.PNR,
                            onClick = { onSelectSubTab(StatusSubTab.PNR) },
                            testTag = "status_subtab_pnr",
                            modifier = Modifier.weight(1f),
                        )
                        SegmentedSubTabButton(
                            label = strings.liveTab,
                            icon = Icons.Rounded.GpsFixed,
                            selected = activeSubTab == StatusSubTab.LIVE,
                            onClick = { onSelectSubTab(StatusSubTab.LIVE) },
                            testTag = "status_subtab_live",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = bottomContentPadding + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (activeSubTab == StatusSubTab.PNR) {
                item {
                    PnrLookupCard(
                        pnrInput = pnrInput,
                        pnrNoteInput = pnrNoteInput,
                        showError = pnrValidationError,
                        isLoading = pnrLookupState is LiveLookupState.Loading,
                        onPnrChange = onPnrInputChange,
                        onNoteChange = onPnrNoteChange,
                        onCheckClick = onCheckPnr,
                        modifier = Modifier.widthIn(max = 720.dp),
                    )
                }

                // Result Area
                item {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                        when (pnrLookupState) {
                            LiveLookupState.Idle -> {
                                OfficialPortalActionCard(
                                    title = strings.pnrOpenOfficialCta,
                                    body = strings.pnrApiMissingBody,
                                    primaryCta = strings.pnrOpenOfficialCta,
                                    secondaryCta = strings.pnrPreviewSampleCta,
                                    onPrimary = {
                                        PortalLinks.openExternalUrl(
                                            context,
                                            PortalLinks.OFFICIAL_PNR_URL,
                                            strings.unableOpenBrowser,
                                        )
                                    },
                                    onSecondary = onPreviewDemoPnr,
                                )
                            }
                            LiveLookupState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                            is LiveLookupState.ApiNotConfigured -> {
                                OfficialPortalActionCard(
                                    title = strings.pnrApiMissingTitle,
                                    body = strings.pnrApiMissingBody,
                                    primaryCta = strings.pnrOpenOfficialCta,
                                    secondaryCta = strings.pnrPreviewSampleCta,
                                    onPrimary = {
                                        PortalLinks.openExternalUrl(
                                            context,
                                            PortalLinks.OFFICIAL_PNR_URL,
                                            strings.unableOpenBrowser,
                                        )
                                    },
                                    onSecondary = onPreviewDemoPnr,
                                )
                            }
                            is LiveLookupState.Error -> {
                                ErrorBannerCard(message = pnrLookupState.message)
                            }
                            is LiveLookupState.Success -> {
                                PnrResultCard(result = pnrLookupState.data)
                            }
                        }
                    }
                }

                // PNR Status Codes Legend Shortcut
                item {
                    OutlinedButton(
                        onClick = { showRulesGuide = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .height(48.dp)
                            .testTag("status_pnr_codes_guide_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.rulesTabPnrCodes} • ${strings.rulesGuideTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Saved PNR History (Room)
                item {
                    SavedPnrHistorySection(
                        savedPnrs = savedPnrs,
                        onSelect = onPickSavedPnr,
                        onDelete = onDeleteSavedPnr,
                        modifier = Modifier.widthIn(max = 720.dp),
                    )
                }
            } else {
                // LIVE STATUS SUB-TAB
                item {
                    val selectedDayLabel = when (liveStartDayOffset) {
                        -1 -> strings.yesterdayLabel
                        -2 -> strings.twoDaysAgoLabel
                        else -> strings.todayLabel
                    }
                    LiveStatusInputCard(
                        trainInput = liveTrainInput,
                        selectedOffset = liveStartDayOffset,
                        showError = liveValidationError,
                        isLoading = liveLookupState is LiveLookupState.Loading,
                        onTrainInputChange = onLiveTrainInputChange,
                        onSelectOffset = onSelectStartDay,
                        onCheckClick = { onCheckLiveStatus(selectedDayLabel) },
                        modifier = Modifier.widthIn(max = 720.dp),
                    )
                }

                // Quick pick chips
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = strings.quickPickTrains,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickPickTrains.take(6), key = { it.number }) { train ->
                                val selected = liveTrainInput == train.number
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onQuickPickLiveTrain(train) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier.height(38.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        ) {
                                            Text(
                                                text = "${train.number} ${train.fromCode}→${train.toCode}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Status Result Area
                item {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                        when (liveLookupState) {
                            LiveLookupState.Idle,
                            is LiveLookupState.ApiNotConfigured,
                            -> {
                                OfficialPortalActionCard(
                                    title = strings.liveApiMissingTitle,
                                    body = strings.liveApiMissingBody,
                                    primaryCta = strings.liveOpenNtesCta,
                                    secondaryCta = null,
                                    onPrimary = {
                                        PortalLinks.openExternalUrl(
                                            context,
                                            PortalLinks.OFFICIAL_NTES_LIVE_URL,
                                            strings.unableOpenBrowser,
                                        )
                                    },
                                    onSecondary = null,
                                )
                            }
                            LiveLookupState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                            is LiveLookupState.Error -> {
                                ErrorBannerCard(message = liveLookupState.message)
                            }
                            is LiveLookupState.Success -> {
                                LiveStatusResultCard(result = liveLookupState.data)
                            }
                        }
                    }
                }

                // Static Reference Route Stops Preview (Clearly marked NOT live GPS)
                if (livePreviewStopsTrain != null) {
                    item {
                        StaticStopsReferenceCard(
                            train = livePreviewStopsTrain,
                            onOpenFullTimetable = { onOpenTimetable(livePreviewStopsTrain) },
                            modifier = Modifier.widthIn(max = 720.dp),
                        )
                    }
                }
            }
        }
    }

    if (showRulesGuide) {
        TravelRulesGuideSheet(
            initialTab = RulesGuideTab.PNR_CODES,
            onDismiss = { showRulesGuide = false },
        )
    }
}

@Composable
private fun SegmentedSubTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val railwayColors = LocalRailwayColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color.White else Color.Transparent,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) railwayColors.headerGradientStart else Color.White,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) railwayColors.headerGradientStart else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PnrLookupCard(
    pnrInput: String,
    pnrNoteInput: String,
    showError: Boolean,
    isLoading: Boolean,
    onPnrChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.pnrInputLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = pnrInput,
                onValueChange = onPnrChange,
                singleLine = true,
                isError = showError,
                placeholder = { Text(strings.pnrInputHint) },
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    letterSpacing = 2.dp.value.let { androidx.compose.ui.unit.TextUnit(it, androidx.compose.ui.unit.TextUnitType.Sp) },
                ),
                trailingIcon = {
                    if (pnrInput.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                PortalLinks.copyToClipboard(
                                    context = context,
                                    label = "PNR",
                                    text = pnrInput,
                                    toastMessage = strings.copiedToast,
                                )
                            },
                            modifier = Modifier.testTag("pnr_copy_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = strings.copyNumber,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {
                    if (showError) {
                        Text(strings.pnrValidationError)
                    } else {
                        Text("${pnrInput.length} / 10")
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pnr_input_field"),
            )
            OutlinedTextField(
                value = pnrNoteInput,
                onValueChange = onNoteChange,
                singleLine = true,
                placeholder = { Text(strings.pnrSaveLabelHint) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = onCheckClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pnr_check_button"),
            ) {
                Text(strings.pnrCheckCta, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun LiveStatusInputCard(
    trainInput: String,
    selectedOffset: Int,
    showError: Boolean,
    isLoading: Boolean,
    onTrainInputChange: (String) -> Unit,
    onSelectOffset: (Int) -> Unit,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.liveTrainInputLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = trainInput,
                onValueChange = onTrainInputChange,
                singleLine = true,
                isError = showError,
                placeholder = { Text("12951") },
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFamily),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = {
                    if (showError) Text(strings.liveValidationError)
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_train_input_field"),
            )
            Text(
                text = strings.liveStartDayLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    0 to strings.todayLabel,
                    -1 to strings.yesterdayLabel,
                    -2 to strings.twoDaysAgoLabel,
                ).forEach { (offset, label) ->
                    val active = selectedOffset == offset
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectOffset(offset) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onCheckClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("live_check_button"),
            ) {
                Text(strings.liveCheckCta, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun OfficialPortalActionCard(
    title: String,
    body: String,
    primaryCta: String,
    secondaryCta: String?,
    onPrimary: () -> Unit,
    onSecondary: (() -> Unit)?,
) {
    val railwayColors = LocalRailwayColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(railwayColors.verifiedBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = railwayColors.verifiedFg,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onPrimary,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("status_open_official_portal_button"),
            ) {
                Text(primaryCta, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
            if (secondaryCta != null && onSecondary != null) {
                OutlinedButton(
                    onClick = onSecondary,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("status_preview_demo_format_button"),
                ) {
                    Text(secondaryCta, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun PnrResultCard(result: PnrStatusResult) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (result.isDemoSample) 1.5.dp else 1.dp,
            color = if (result.isDemoSample) railwayColors.demoFg else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (result.isDemoSample) {
                StatusPillBadge(
                    text = strings.pnrSampleWarning,
                    containerColor = railwayColors.demoBg,
                    contentColor = railwayColors.demoFg,
                    icon = Icons.Rounded.Warning,
                )
            } else {
                StatusPillBadge(
                    text = strings.liveApiActiveBadge,
                    containerColor = railwayColors.verifiedBg,
                    contentColor = railwayColors.verifiedFg,
                    icon = Icons.Rounded.VerifiedUser,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "PNR ${result.pnrNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${result.trainNumber} • ${result.trainName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = result.travelClass,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "${result.fromCode} → ${result.toCode} • ${result.journeyDate} • ${strings.pnrChartLabel}: ${result.chartStatus}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            result.passengers.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "P${row.passengerNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = row.bookingStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = row.currentStatus,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.isDemoSample) railwayColors.demoFg else railwayColors.verifiedFg,
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveStatusResultCard(result: LiveTrainStatusResult) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    val onTime = result.delayMinutes <= 5
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatusPillBadge(
                text = if (onTime) strings.onTimeLabel else strings.delayedByMins.format(result.delayMinutes),
                containerColor = if (onTime) railwayColors.verifiedBg else railwayColors.tatkalBg,
                contentColor = if (onTime) railwayColors.verifiedFg else railwayColors.tatkalFg,
            )
            Text(
                text = "${result.trainNumber} • ${result.trainName}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${result.currentStationCode} — ${result.currentStationName}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${result.statusNote} (${result.updatedAtLabel})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StaticStopsReferenceCard(
    train: Train,
    onOpenFullTimetable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${train.number} • ${strings.liveReferenceRouteLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.liveReferenceRouteSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = railwayColors.demoFg,
                    )
                }
                IconButton(onClick = onOpenFullTimetable) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = strings.viewTimetable,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            train.stops.take(5).forEach { stop ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${stop.stationCode} — ${stop.stationName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (stop.departureTime == "Destination") stop.arrivalTime else stop.departureTime,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedPnrHistorySection(
    savedPnrs: List<SavedPnrEntity>,
    onSelect: (SavedPnrEntity) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.pnrSavedHistory,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (savedPnrs.isEmpty()) {
                Text(
                    text = strings.pnrNoSavedYet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                savedPnrs.forEach { entity ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(entity) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entity.pnrNumber,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = entity.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDelete(entity.pnrNumber) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}
