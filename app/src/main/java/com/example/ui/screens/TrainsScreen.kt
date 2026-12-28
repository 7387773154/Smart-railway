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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.RouteSearchResult
import com.example.data.model.RunningDay
import com.example.data.model.Train
import com.example.data.model.TrainCategory
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DemoReferenceBanner
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.LocalRailwayColors
import com.example.util.PortalLinks

enum class TrainSortOption {
    DEPARTURE,
    FASTEST,
    DISTANCE,
}

@Composable
fun TrainsScreen(
    language: AppLanguage,
    searchQuery: String,
    fromCode: String,
    toCode: String,
    routeFilterActive: Boolean,
    routeResults: List<RouteSearchResult>,
    queryResults: List<Train>,
    favoriteNumbers: Set<String>,
    isLiveApiConfigured: Boolean,
    onQueryChange: (String) -> Unit,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
    onSwapStations: () -> Unit,
    onApplyRouteFilter: () -> Unit,
    onClearRouteFilter: () -> Unit,
    onSelectTrain: (Train) -> Unit,
    onToggleFavorite: (String) -> Unit,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
) {
    val strings = LocalAppStrings.current
    val railwayColors = LocalRailwayColors.current
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<TrainCategory?>(null) }
    var savedOnly by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(TrainSortOption.DEPARTURE) }

    val filteredRouteResults = remember(routeResults, selectedCategory, savedOnly, favoriteNumbers, sortOption) {
        val filtered = routeResults
            .filter { selectedCategory == null || it.train.category == selectedCategory }
            .filter { !savedOnly || it.train.number in favoriteNumbers }
        when (sortOption) {
            TrainSortOption.DEPARTURE -> filtered.sortedBy { it.boardingDepartureMinutes() }
            TrainSortOption.FASTEST -> filtered.sortedBy { it.segmentDurationMinutes() }
            TrainSortOption.DISTANCE -> filtered.sortedBy { it.segmentDistanceKm }
        }
    }
    val filteredQueryResults = remember(queryResults, selectedCategory, savedOnly, favoriteNumbers, sortOption) {
        val filtered = queryResults
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter { !savedOnly || it.number in favoriteNumbers }
        when (sortOption) {
            TrainSortOption.DEPARTURE -> filtered.sortedBy { it.departureMinutes() }
            TrainSortOption.FASTEST -> filtered.sortedBy { it.totalDurationMinutes() }
            TrainSortOption.DISTANCE -> filtered.sortedBy { it.distanceKm }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Sleek Cobalt Top Bar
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
                        text = strings.trainsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    StatusPillBadge(
                        text = strings.referenceTimetableBadge,
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White,
                    )
                }

                // Train Number or Name Search Input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            strings.searchTrainHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.clear)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("train_search_input"),
                )

                // Compact From -> To Filter Bar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TextButton(
                            onClick = onPickFrom,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = fromCode,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                        IconButton(onClick = onSwapStations) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = strings.swap,
                                tint = Color.White,
                            )
                        }
                        TextButton(
                            onClick = onPickTo,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = toCode,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                        Button(
                            onClick = onApplyRouteFilter,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = railwayColors.headerGradientStart,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("trains_filter_route_button"),
                        ) {
                            Text(
                                text = strings.searchButtonShort,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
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
                top = 14.dp,
                bottom = bottomContentPadding + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                    DemoReferenceBanner(isLiveApiConfigured = isLiveApiConfigured)
                }
            }

            item {
                val categoryOptions: List<TrainCategory?> = listOf(null) + listOf(
                    TrainCategory.VANDE_BHARAT,
                    TrainCategory.RAJDHANI,
                    TrainCategory.SHATABDI,
                    TrainCategory.SUPERFAST,
                    TrainCategory.EXPRESS,
                    TrainCategory.MAIL,
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { savedOnly = !savedOnly }
                                .testTag("filter_saved_trains_chip"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (savedOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (savedOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.height(36.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                ) {
                                    Icon(
                                        imageVector = if (savedOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = null,
                                        tint = if (savedOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = strings.savedFilterLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (savedOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                    items(categoryOptions) { cat ->
                        val active = selectedCategory == cat
                        val label = if (cat == null) {
                            strings.allCategoriesLabel
                        } else {
                            when (language.code) {
                                "hi" -> cat.labelHi
                                "mr" -> cat.labelMr
                                else -> cat.labelEn
                            }
                        }
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedCategory = cat }
                                .testTag("category_chip_${cat?.name ?: "ALL"}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.height(36.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        TrainSortOption.DEPARTURE to strings.sortDepartureLabel,
                        TrainSortOption.FASTEST to strings.sortFastestLabel,
                        TrainSortOption.DISTANCE to strings.sortDistanceLabel,
                    ).forEach { (option, label) ->
                        val active = sortOption == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { sortOption = option }
                                .testTag("train_sort_${option.name}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (routeFilterActive) {
                            "${strings.routeResultsTitle} ($fromCode → $toCode)"
                        } else {
                            strings.showingAllReferenceTrains
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (routeFilterActive) {
                        TextButton(onClick = onClearRouteFilter) {
                            Text(strings.viewAll)
                        }
                    }
                }
            }

            if (routeFilterActive) {
                if (filteredRouteResults.isEmpty()) {
                    item {
                        EmptyTrainsCard(
                            onClear = {
                                selectedCategory = null
                                savedOnly = false
                                onClearRouteFilter()
                            },
                            onOpenIrctc = {
                                PortalLinks.openExternalUrl(context, PortalLinks.IRCTC_BOOKING_URL, strings.unableOpenBrowser)
                            },
                        )
                    }
                } else {
                    items(filteredRouteResults, key = { it.train.number }) { result ->
                        TrainCard(
                            train = result.train,
                            langCode = language.code,
                            depTime = result.boardingStop.departureTime.takeIf { it != "Destination" } ?: result.train.departureTime,
                            arrTime = result.destinationStop.arrivalTime.takeIf { it != "Source" } ?: result.train.arrivalTime,
                            fromLabel = result.boardingStop.stationCode,
                            toLabel = result.destinationStop.stationCode,
                            durationLabel = result.segmentDurationLabel(),
                            distanceKm = result.segmentDistanceKm,
                            isFavorite = result.train.number in favoriteNumbers,
                            onToggleFavorite = { onToggleFavorite(result.train.number) },
                            onClick = { onSelectTrain(result.train) },
                            modifier = Modifier.widthIn(max = 720.dp),
                        )
                    }
                }
            } else {
                if (filteredQueryResults.isEmpty()) {
                    item {
                        EmptyTrainsCard(
                            onClear = {
                                selectedCategory = null
                                savedOnly = false
                                onClearRouteFilter()
                            },
                            onOpenIrctc = {
                                PortalLinks.openExternalUrl(context, PortalLinks.IRCTC_BOOKING_URL, strings.unableOpenBrowser)
                            },
                        )
                    }
                } else {
                    items(filteredQueryResults, key = { it.number }) { train ->
                        TrainCard(
                            train = train,
                            langCode = language.code,
                            depTime = train.departureTime,
                            arrTime = train.arrivalTime,
                            fromLabel = train.fromCode,
                            toLabel = train.toCode,
                            durationLabel = train.durationLabel,
                            distanceKm = train.distanceKm,
                            isFavorite = train.number in favoriteNumbers,
                            onToggleFavorite = { onToggleFavorite(train.number) },
                            onClick = { onSelectTrain(train) },
                            modifier = Modifier.widthIn(max = 720.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainCard(
    train: Train,
    langCode: String,
    depTime: String,
    arrTime: String,
    fromLabel: String,
    toLabel: String,
    durationLabel: String,
    distanceKm: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("train_card_${train.number}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Row: Train number badge + Name + Category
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            text = train.number,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = train.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(4.dp))
                CategoryBadge(category = train.category, langCode = langCode)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_train_${train.number}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isFavorite) strings.removeSavedTrainDesc else strings.saveTrainDesc,
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Timeline Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = depTime,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = fromLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "$durationLabel • $distanceKm ${strings.distanceKmSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outline,
                            thickness = 1.5.dp,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = arrTime,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = toLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Bottom Row: Classes + Running Days + View Timetable
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    train.availableClasses.take(4).forEach { cls ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = cls,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (train.runsOnAllDays()) {
                        Text(
                            text = strings.runsDaily,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = train.runningDays.joinToString(" ") {
                                when (it) {
                                    RunningDay.MON -> "M"
                                    RunningDay.TUE -> "T"
                                    RunningDay.WED -> "W"
                                    RunningDay.THU -> "T"
                                    RunningDay.FRI -> "F"
                                    RunningDay.SAT -> "S"
                                    RunningDay.SUN -> "S"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = strings.viewTimetable,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTrainsCard(
    onClear: () -> Unit,
    onOpenIrctc: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Train,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = strings.noTrainsMatch,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = strings.noTrainsMatchSub,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onClear) {
                    Text(strings.viewAll)
                }
                Button(
                    onClick = onOpenIrctc,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(strings.bookOnIrctcCta)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
