package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.TatkalReminderEntity
import com.example.data.model.TatkalClass
import com.example.data.model.Train
import com.example.i18n.LocalAppStrings
import com.example.notifications.TatkalTimeCalculator
import com.example.ui.components.OfficialIrctcCard
import com.example.ui.components.RulesGuideTab
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TravelRulesGuideSheet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRailwayColors
import com.example.util.PortalLinks
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun TatkalScreen(
    reminders: List<TatkalReminderEntity>,
    allTrains: List<Train>,
    checkedChecklist: Set<Int>,
    showAddReminderDialog: Boolean,
    prefillTrain: Train?,
    onOpenAddReminder: () -> Unit,
    onCloseAddReminder: () -> Unit,
    onCreateReminder: (train: Train, cls: TatkalClass, daysAhead: Int, leadMinutes: Int, toastMsg: String) -> Unit,
    onToggleReminder: (TatkalReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (Int) -> Unit,
    onToggleChecklistItem: (Int) -> Unit,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    val context = LocalContext.current
    var showRulesGuide by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            },
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted
    }

    val acRemaining = remember(nowMillis) {
        TatkalTimeCalculator.millisUntilNextWindow(nowMillis, isAcClass = true)
    }
    val slRemaining = remember(nowMillis) {
        TatkalTimeCalculator.millisUntilNextWindow(nowMillis, isAcClass = false)
    }

    val dateFormatter = remember {
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
    }
    val dateTimeFormatter = remember {
        SimpleDateFormat("dd MMM, hh:mm a 'IST'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Cobalt Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(railwayColors.headerGradientStart, railwayColors.headerGradientEnd),
                    ),
                )
                .padding(top = topContentPadding + 14.dp, start = 16.dp, end = 16.dp, bottom = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.tatkalTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onOpenAddReminder()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = railwayColors.headerGradientStart,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("tatkal_add_reminder_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddAlarm,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(strings.addReminderCta, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Text(
                    text = strings.tatkalSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = bottomContentPadding + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Notification Permission Banner (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = railwayColors.tatkalBg,
                        border = BorderStroke(1.dp, railwayColors.tatkalFg.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = railwayColors.tatkalFg,
                            )
                            Text(
                                text = strings.reminderPermissionHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                            ) {
                                Text(strings.grantPermission)
                            }
                        }
                    }
                }
            }

            // Dual Live IST Countdown Cards
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CountdownWindowCard(
                            title = strings.nextAcWindow,
                            subtitle = strings.acTimingLabel,
                            remainingMillis = acRemaining,
                            accentColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f),
                        )
                        CountdownWindowCard(
                            title = strings.nextNonAcWindow,
                            subtitle = strings.nonAcTimingLabel,
                            remainingMillis = slRemaining,
                            accentColor = railwayColors.tatkalFg,
                            containerColor = railwayColors.tatkalBg.copy(alpha = 0.72f),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = strings.opensAtIstNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Interactive Tatkal Opening Date Calculator
            item {
                TatkalDateCalculatorCard(
                    modifier = Modifier.widthIn(max = 720.dp),
                )
            }

            // Saved Reminders List (Room)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.myRemindersTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (reminders.isNotEmpty()) {
                        StatusPillBadge(
                            text = "${reminders.size}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            if (reminders.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = strings.noRemindersTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.noRemindersSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(reminders, key = { it.id }) { reminder ->
                    ReminderItemCard(
                        reminder = reminder,
                        journeyText = dateFormatter.format(Date(reminder.journeyDateMillis)),
                        alertText = dateTimeFormatter.format(Date(reminder.triggerAtMillis)),
                        onToggle = { enabled -> onToggleReminder(reminder, enabled) },
                        onDelete = { onDeleteReminder(reminder.id) },
                        modifier = Modifier.widthIn(max = 720.dp),
                    )
                }
            }

            // Pre-Booking Readiness Checklist (Manual Preparation Only)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.checklistTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.checklistSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        strings.checklistItems.forEachIndexed { index, itemText ->
                            val checked = index in checkedChecklist
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleChecklistItem(index) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleChecklistItem(index) },
                                )
                                Text(
                                    text = itemText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                    ),
                                    color = if (checked) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Official Factual Tatkal Quick Rules Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = strings.tatkalRulesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        strings.tatkalRulesPoints.forEach { rule ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        TextButton(
                            onClick = { showRulesGuide = true },
                            modifier = Modifier.testTag("tatkal_rules_guide_button"),
                        ) {
                            Text(strings.rulesGuideAction)
                        }
                    }
                }
            }

            // Safe Manual Official IRCTC Booking Card
            item {
                OfficialIrctcCard(
                    title = strings.bookOnIrctcTitle,
                    subtitle = strings.tatkalSafetyNotice,
                    ctaLabel = strings.bookOnIrctcCta,
                    badgeLabel = strings.officialPortalBadge,
                    noticeText = strings.privacyShortBanner,
                    onOpenClick = {
                        PortalLinks.openExternalUrl(
                            context,
                            PortalLinks.IRCTC_BOOKING_URL,
                            strings.unableOpenBrowser,
                        )
                    },
                    modifier = Modifier.widthIn(max = 720.dp),
                    testTag = "tatkal_irctc_button",
                )
            }
        }
    }

    if (showAddReminderDialog) {
        AddTatkalReminderDialog(
            allTrains = allTrains,
            prefillTrain = prefillTrain,
            onDismiss = onCloseAddReminder,
            onSave = { train, cls, daysAhead, lead ->
                onCreateReminder(train, cls, daysAhead, lead, strings.reminderSavedToast)
            },
        )
    }

    if (showRulesGuide) {
        TravelRulesGuideSheet(
            initialTab = RulesGuideTab.REFUNDS,
            onDismiss = { showRulesGuide = false },
        )
    }
}

@Composable
private fun TatkalDateCalculatorCard(
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    val context = LocalContext.current
    val istZone = remember { TimeZone.getTimeZone("Asia/Kolkata") }

    var selectedJourneyMillis by remember {
        mutableLongStateOf(
            java.util.Calendar.getInstance(istZone).apply {
                add(java.util.Calendar.DAY_OF_YEAR, 3)
                set(java.util.Calendar.HOUR_OF_DAY, 12)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis,
        )
    }

    val dayFormat = remember {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).apply { timeZone = istZone }
    }
    val openFormat = remember {
        SimpleDateFormat("EEE, dd MMM • hh:mm a 'IST'", Locale.getDefault()).apply { timeZone = istZone }
    }

    val acOpenMillis = remember(selectedJourneyMillis) {
        TatkalTimeCalculator.calculateWindowOpenMillis(selectedJourneyMillis, isAcClass = true)
    }
    val slOpenMillis = remember(selectedJourneyMillis) {
        TatkalTimeCalculator.calculateWindowOpenMillis(selectedJourneyMillis, isAcClass = false)
    }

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
                        text = strings.tatkalCalcTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.tatkalCalcSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                TextButton(
                    onClick = {
                        val cal = java.util.Calendar.getInstance(istZone).apply {
                            timeInMillis = selectedJourneyMillis
                        }
                        android.app.DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                selectedJourneyMillis = java.util.Calendar.getInstance(istZone).apply {
                                    set(y, m, d, 12, 0, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }.timeInMillis
                            },
                            cal.get(java.util.Calendar.YEAR),
                            cal.get(java.util.Calendar.MONTH),
                            cal.get(java.util.Calendar.DAY_OF_MONTH),
                        ).apply {
                            datePicker.minDate = System.currentTimeMillis() + 86_400_000L
                        }.show()
                    },
                    modifier = Modifier.testTag("tatkal_calc_pick_date_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(strings.tatkalCalcPickDate)
                }
            }

            // Quick Journey Day Offset Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(1, 2, 3, 5, 7).forEach { daysAhead ->
                    val targetMillis = java.util.Calendar.getInstance(istZone).apply {
                        add(java.util.Calendar.DAY_OF_YEAR, daysAhead)
                        set(java.util.Calendar.HOUR_OF_DAY, 12)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    val isSelected = kotlin.math.abs(targetMillis - selectedJourneyMillis) < 43_200_000L
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedJourneyMillis = targetMillis },
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+${daysAhead}d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "${strings.reminderJourneyLabel}: ${dayFormat.format(Date(selectedJourneyMillis))}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.tatkalCalcAcOpens,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = openFormat.format(Date(acOpenMillis)),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.tatkalCalcSlOpens,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = openFormat.format(Date(slOpenMillis)),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = railwayColors.tatkalFg,
                )
            }
        }
    }
}

@Composable
private fun CountdownWindowCard(
    title: String,
    subtitle: String,
    remainingMillis: Long,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    val countdownText = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = countdownText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ReminderItemCard(
    reminder: TatkalReminderEntity,
    journeyText: String,
    alertText: String,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusPillBadge(
                            text = if (reminder.tatkalClassCode == "AC") "AC • 10:00" else "SL • 11:00",
                            containerColor = if (reminder.tatkalClassCode == "AC") {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                railwayColors.tatkalBg
                            },
                            contentColor = if (reminder.tatkalClassCode == "AC") {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                railwayColors.tatkalFg
                            },
                        )
                        Text(
                            text = "${reminder.fromCode} → ${reminder.toCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${reminder.trainNumber} • ${reminder.trainName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Switch(
                    checked = reminder.isEnabled,
                    onCheckedChange = onToggle,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "${strings.reminderJourneyLabel}: $journeyText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${strings.reminderAlertAtLabel}: $alertText (${strings.minsBefore.format(reminder.leadMinutes)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onDelete) {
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

@Composable
private fun AddTatkalReminderDialog(
    allTrains: List<Train>,
    prefillTrain: Train?,
    onDismiss: () -> Unit,
    onSave: (Train, TatkalClass, Int, Int) -> Unit,
) {
    val strings = LocalAppStrings.current
    var selectedTrain by remember { mutableStateOf(prefillTrain ?: allTrains.first()) }
    var selectedClass by remember { mutableStateOf(TatkalClass.AC) }
    var daysAhead by remember { mutableIntStateOf(2) }
    var leadMinutes by remember { mutableIntStateOf(10) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AddAlarm,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(strings.reminderDialogTitle, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.reminderTrainLabel, style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allTrains, key = { it.number }) { train ->
                        val active = train.number == selectedTrain.number
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTrain = train },
                        ) {
                            Text(
                                text = "${train.number} ${train.fromCode}→${train.toCode}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
                Text(
                    text = selectedTrain.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )

                Text(strings.reminderClassLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        TatkalClass.AC to "AC (10:00)",
                        TatkalClass.NON_AC to "SL (11:00)",
                    ).forEach { (cls, label) ->
                        val active = selectedClass == cls
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedClass = cls },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Text(strings.reminderDaysAheadLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(1, 2, 3, 5).forEach { days ->
                        val active = daysAhead == days
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { daysAhead = days },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+${days}d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Text(strings.reminderLeadLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(5, 10, 15).forEach { mins ->
                        val active = leadMinutes == mins
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { leadMinutes = mins },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${mins}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedTrain, selectedClass, daysAhead, leadMinutes) },
                modifier = Modifier.testTag("dialog_save_reminder_button"),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
    )
}
