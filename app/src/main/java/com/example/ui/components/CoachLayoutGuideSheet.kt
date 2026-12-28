package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRailwayColors

enum class BerthType {
    LOWER,
    MIDDLE,
    UPPER,
    SIDE_LOWER,
    SIDE_UPPER,
    WINDOW,
    AISLE,
}

data class BerthLookupResult(
    val code: String,
    val type: BerthType,
    val bayOrRow: Int,
    val isRow: Boolean,
)

fun maxSeatForClass(classCode: String): Int = when (classCode) {
    "SL" -> 80
    "3A" -> 72
    "2A" -> 54
    "CC" -> 78
    "EC" -> 56
    "1A" -> 24
    else -> 72
}

fun findStandardBerthType(classCode: String, seatNumber: Int): BerthLookupResult? {
    val max = maxSeatForClass(classCode)
    if (seatNumber < 1 || seatNumber > max) return null
    return when (classCode) {
        "SL", "3A" -> {
            val bay = (seatNumber - 1) / 8 + 1
            when (seatNumber % 8) {
                1, 4 -> BerthLookupResult("LB", BerthType.LOWER, bay, false)
                2, 5 -> BerthLookupResult("MB", BerthType.MIDDLE, bay, false)
                3, 6 -> BerthLookupResult("UB", BerthType.UPPER, bay, false)
                7 -> BerthLookupResult("SL", BerthType.SIDE_LOWER, bay, false)
                else -> BerthLookupResult("SU", BerthType.SIDE_UPPER, bay, false)
            }
        }
        "2A" -> {
            val bay = (seatNumber - 1) / 6 + 1
            when (seatNumber % 6) {
                1, 3 -> BerthLookupResult("LB", BerthType.LOWER, bay, false)
                2, 4 -> BerthLookupResult("UB", BerthType.UPPER, bay, false)
                5 -> BerthLookupResult("SL", BerthType.SIDE_LOWER, bay, false)
                else -> BerthLookupResult("SU", BerthType.SIDE_UPPER, bay, false)
            }
        }
        "CC" -> {
            val row = (seatNumber - 1) / 5 + 1
            when (seatNumber % 5) {
                1, 0 -> BerthLookupResult("W", BerthType.WINDOW, row, true)
                2 -> BerthLookupResult("M", BerthType.MIDDLE, row, true)
                else -> BerthLookupResult("A", BerthType.AISLE, row, true)
            }
        }
        "EC" -> {
            val row = (seatNumber - 1) / 4 + 1
            when (seatNumber % 4) {
                1, 0 -> BerthLookupResult("W", BerthType.WINDOW, row, true)
                else -> BerthLookupResult("A", BerthType.AISLE, row, true)
            }
        }
        else -> null
    }
}

private data class CoachLayoutSpec(
    val code: String,
    val title: String,
    val bayCountLabel: String,
    val leftBerths: List<String>,
    val rightBerths: List<String>,
    val sideBerths: List<String>,
    val legend: String,
)

private val CoachLayouts: List<CoachLayoutSpec> = listOf(
    CoachLayoutSpec(
        code = "SL",
        title = "Sleeper (Non-AC)",
        bayCountLabel = "8 berths per bay • Typical 72–80 berths",
        leftBerths = listOf("LB", "MB", "UB"),
        rightBerths = listOf("LB", "MB", "UB"),
        sideBerths = listOf("SL", "SU"),
        legend = "LB Lower • MB Middle • UB Upper • SL Side Lower • SU Side Upper",
    ),
    CoachLayoutSpec(
        code = "3A",
        title = "AC 3-Tier",
        bayCountLabel = "8 berths per bay • Typical 64–72 berths",
        leftBerths = listOf("LB", "MB", "UB"),
        rightBerths = listOf("LB", "MB", "UB"),
        sideBerths = listOf("SL", "SU"),
        legend = "LB Lower • MB Middle • UB Upper • SL Side Lower • SU Side Upper",
    ),
    CoachLayoutSpec(
        code = "2A",
        title = "AC 2-Tier",
        bayCountLabel = "6 berths per bay • Typical 46–54 berths",
        leftBerths = listOf("LB", "UB"),
        rightBerths = listOf("LB", "UB"),
        sideBerths = listOf("SL", "SU"),
        legend = "LB Lower • UB Upper • SL Side Lower • SU Side Upper (Privacy curtains)",
    ),
    CoachLayoutSpec(
        code = "1A",
        title = "AC First Class",
        bayCountLabel = "Private Cabin (4) or Coupe (2) • Lockable door",
        leftBerths = listOf("LB", "UB"),
        rightBerths = listOf("LB", "UB"),
        sideBerths = emptyList(),
        legend = "No side berths • Wider berths with individual reading lights",
    ),
    CoachLayoutSpec(
        code = "CC",
        title = "AC Chair Car",
        bayCountLabel = "3 + 2 seating • Day journey",
        leftBerths = listOf("W", "M", "A"),
        rightBerths = listOf("A", "W"),
        sideBerths = emptyList(),
        legend = "W Window • M Middle • A Aisle",
    ),
    CoachLayoutSpec(
        code = "EC",
        title = "Executive Chair Car",
        bayCountLabel = "2 + 2 wide seating • Extra legroom",
        leftBerths = listOf("W", "A"),
        rightBerths = listOf("A", "W"),
        sideBerths = emptyList(),
        legend = "W Window • A Aisle (Reclining rotating seats on select trains)",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachLayoutGuideSheet(
    availableClasses: List<String>,
    initialClassCode: String?,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    val tabs = remember(availableClasses) {
        val matched = CoachLayouts.filter { it.code in availableClasses }
        if (matched.isNotEmpty()) matched else CoachLayouts
    }
    var selectedCode by remember {
        mutableStateOf(
            tabs.firstOrNull { it.code == initialClassCode }?.code ?: tabs.first().code,
        )
    }
    val spec = tabs.firstOrNull { it.code == selectedCode } ?: tabs.first()
    var seatInput by remember(selectedCode) { mutableStateOf("") }
    val maxSeat = maxSeatForClass(spec.code)
    val parsedSeat = seatInput.toIntOrNull()
    val berthLookup = if (parsedSeat != null && spec.code != "1A") {
        findStandardBerthType(spec.code, parsedSeat)
    } else {
        null
    }
    val showRangeError = seatInput.isNotEmpty() && spec.code != "1A" &&
        (parsedSeat == null || parsedSeat !in 1..maxSeat)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.berthGuideTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.berthGuideSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close)
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs, key = { it.code }) { item ->
                    val active = item.code == selectedCode
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedCode = item.code }
                            .testTag("berth_guide_tab_${item.code}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.height(36.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = item.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${spec.code} • ${spec.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        StatusPillBadge(
                            text = strings.referenceTimetableBadge,
                            containerColor = railwayColors.demoBg,
                            contentColor = railwayColors.demoFg,
                        )
                    }

                    Text(
                        text = spec.bayCountLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Schematic Bay Diagram
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Main Bay Block
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                BerthRowChips(spec.leftBerths, isSide = false)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                )
                                BerthRowChips(spec.rightBerths, isSide = false)
                            }
                        }

                        if (spec.sideBerths.isNotEmpty()) {
                            // Aisle Gap
                            Box(modifier = Modifier.width(6.dp))
                            // Side Berths Column
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.width(74.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    spec.sideBerths.forEach { code ->
                                        BerthBadgeBox(label = code, isSide = true, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = spec.legend,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.berthGuideDisclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Interactive Berth Number Finder
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = strings.berthFinderTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (spec.code == "1A") {
                        Text(
                            text = strings.berthFirstAcNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = seatInput,
                                onValueChange = { raw ->
                                    seatInput = raw.filter { it.isDigit() }.take(3)
                                },
                                singleLine = true,
                                label = { Text("${strings.berthFinderHint} (1–$maxSeat)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = showRangeError,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("berth_finder_input"),
                            )
                            if (berthLookup != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.height(52.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    ) {
                                        Text(
                                            text = berthLookup.code,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                            }
                        }
                        if (showRangeError) {
                            Text(
                                text = strings.berthFinderRangeError.format(maxSeat),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        } else if (berthLookup != null) {
                            val typeLabel = when (berthLookup.type) {
                                BerthType.LOWER -> strings.berthLowerLabel
                                BerthType.MIDDLE -> strings.berthMiddleLabel
                                BerthType.UPPER -> strings.berthUpperLabel
                                BerthType.SIDE_LOWER -> strings.berthSideLowerLabel
                                BerthType.SIDE_UPPER -> strings.berthSideUpperLabel
                                BerthType.WINDOW -> strings.berthWindowLabel
                                BerthType.AISLE -> strings.berthAisleLabel
                            }
                            val locLabel = if (berthLookup.isRow) {
                                strings.berthFinderRowLabel.format(berthLookup.bayOrRow)
                            } else {
                                strings.berthFinderBayLabel.format(berthLookup.bayOrRow)
                            }
                            Text(
                                text = "$typeLabel • $locLabel",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("berth_finder_result"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BerthRowChips(codes: List<String>, isSide: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        codes.forEach { code ->
            BerthBadgeBox(label = code, isSide = isSide, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BerthBadgeBox(label: String, isSide: Boolean, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSide) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(
            1.dp,
            if (isSide) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            },
        ),
        modifier = modifier.height(34.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (isSide) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
