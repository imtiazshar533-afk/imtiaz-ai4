package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.AppProfileEntity
import com.example.data.model.FeatureCategory
import com.example.data.model.FeatureItem
import com.example.ui.components.FeatureGridCard
import com.example.ui.components.FirebaseSampleBanner
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ShopSummary
import java.util.Locale

@Composable
fun HomeScreen(
    features: List<FeatureItem>,
    searchQuery: String,
    selectedCategory: FeatureCategory,
    profile: AppProfileEntity,
    shopSummary: ShopSummary,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (FeatureCategory) -> Unit,
    onFeatureClick: (FeatureItem) -> Unit,
    onQuickTab: (AppTab) -> Unit,
    onQuickNetwork: () -> Unit,
    onQuickGame: () -> Unit,
    onQuickTranslate: () -> Unit,
    onQuickTeamMeeting: () -> Unit,
    onQuickRealGame: () -> Unit,
    onOpenAstraHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner_1798296561490)
    } else {
        null
    }
    val heroRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_hero_banner_1798296561490)
            .size(720, 405)
            .allowRgb565(true)
            .crossfade(false)
            .build()
    }
    val logoRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.ic_launcher_art_1798296560562)
            .size(160, 160)
            .allowRgb565(true)
            .crossfade(false)
            .build()
    }
    val astraBannerRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_astra_hub_banner_1798353700607)
            .size(720, 260)
            .allowRgb565(true)
            .crossfade(false)
            .build()
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("home_features_grid"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Branded Top Bar with Imtiaz AI Logo
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = logoRequest,
                        contentDescription = "Imtiaz AI Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, GoldBright, RoundedCornerShape(14.dp))
                    )
                    Column {
                        Text(
                            text = "Imtiaz AI",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright
                        )
                        Text(
                            text = "Owner: Imtiaz Shar • 100 Tools + Astra",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (profile.isOwnerMode) GoldContainer.copy(alpha = 0.94f)
                            else EmeraldContainer.copy(alpha = 0.94f)
                        )
                        .border(
                            1.dp,
                            if (profile.isOwnerMode) GoldBright.copy(alpha = 0.45f)
                            else EmeraldAccent.copy(alpha = 0.45f),
                            RoundedCornerShape(50)
                        )
                        .clickable { onQuickTab(AppTab.ACCOUNT) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Account status",
                        tint = if (profile.isOwnerMode) GoldBright else EmeraldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (profile.isOwnerMode) "FREE" else "${profile.creditsRemaining} cr",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (profile.isOwnerMode) GoldBright else EmeraldAccent
                    )
                }
            }
        }

        // Hero Banner Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, ObsidianBorder.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = heroRequest,
                    contentDescription = "Imtiaz AI hero banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianDeep.copy(alpha = 0.94f),
                                    ObsidianDeep.copy(alpha = 0.70f),
                                    ObsidianDeep.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (profile.isOwnerMode) GoldContainer.copy(alpha = 0.92f)
                                    else EmeraldContainer.copy(alpha = 0.92f)
                                )
                                .clickable { onQuickTab(AppTab.ACCOUNT) }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Owner status",
                                tint = if (profile.isOwnerMode) GoldBright else EmeraldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (profile.isOwnerMode) "Owner • FREE" else "${profile.creditsRemaining} Credits",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (profile.isOwnerMode) GoldBright else EmeraldAccent
                            )
                        }
                        Text(
                            text = "100 TOOLS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column {
                        Text(
                            text = "Imtiaz AI",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "All 100 features • Team Meeting, Real Game Maker & Voice",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Action 2x2 Grid (Live on-device tools + Playable Game)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickLiveTile(
                        title = "Talk Mic",
                        subtitle = if (profile.voiceGender == "FEMALE") "Female Voice" else "Male Voice",
                        icon = Icons.Rounded.Mic,
                        tint = MaterialTheme.colorScheme.primary,
                        container = GoldContainer,
                        onClick = { onQuickTab(AppTab.VOICE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_voice_button")
                    )
                    QuickLiveTile(
                        title = "Play Game",
                        subtitle = "City Rush 60fps",
                        icon = Icons.Rounded.SportsEsports,
                        tint = GoldBright,
                        container = GoldContainer,
                        onClick = onQuickGame,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_game_button")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickLiveTile(
                        title = "Shop",
                        subtitle = "PKR ${String.format(Locale.US, "%.0f", shopSummary.netProfit)}",
                        icon = Icons.Rounded.Storefront,
                        tint = EmeraldAccent,
                        container = EmeraldContainer,
                        onClick = { onQuickTab(AppTab.SHOP) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_shop_button")
                    )
                    QuickLiveTile(
                        title = "Net Speed",
                        subtitle = "Live Check",
                        icon = Icons.Rounded.NetworkCheck,
                        tint = SkyInfo,
                        container = SkyContainer,
                        onClick = onQuickNetwork,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_network_button")
                    )
                }
            }
        }

        // One-tap AI Team Meeting (Video Call with 4 Urdu AI Agents)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, Color(0xFF3B82F6).copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onQuickTeamMeeting)
                    .testTag("quick_team_meeting_button"),
                color = Color(0xFF0F213E),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoCall,
                            contentDescription = "Open AI Team Meeting video call",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Team Meeting (ویڈیو کال)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF93C5FD)
                        )
                        Text(
                            text = "REC Monthly • Imtiaz + Jarvis, Editor, Manager, Munshi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color(0xFF93C5FD)
                    )
                }
            }
        }

        // One-tap Real Game Maker (Low-camera 3D world + Continue Game)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, GoldBright.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onQuickRealGame)
                    .testTag("quick_real_game_button"),
                color = GoldContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GoldBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideogameAsset,
                            contentDescription = "Open Real Game Maker",
                            tint = ObsidianDeep,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Real Game Maker • Continue Game",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright
                        )
                        Text(
                            text = "اردو میں بولیں: ٹرک، بارش، کراچی کلفٹن • ہمیشہ فون میں سیو",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = GoldBright
                    )
                }
            }
        }

        // One-tap Real Live Translate Urdu <-> English button
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, EmeraldAccent.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onQuickTranslate)
                    .testTag("quick_live_translate_button"),
                color = EmeraldContainer.copy(alpha = 0.72f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Live Translate Urdu",
                            tint = ObsidianDeep,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Live Translate Urdu (اردو ↔ انگلش)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldAccent
                        )
                        Text(
                            text = "بولیں اور سنیں • Real On-Device Translation (No Sample Mode)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = EmeraldAccent
                    )
                }
            }
        }

        // ChatGPT 6.3 Astra Features Hub Card inside Tools area
        item(span = { GridItemSpan(maxLineSpan) }) {
            val astraPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_astra_hub_banner_1798353700607)
            } else {
                null
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, GoldBright.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenAstraHub)
                    .testTag("open_astra_hub_card")
            ) {
                AsyncImage(
                    model = astraBannerRequest,
                    contentDescription = "ChatGPT 6.3 Astra Features",
                    placeholder = astraPainter,
                    error = astraPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianDeep.copy(alpha = 0.94f),
                                    ObsidianDeep.copy(alpha = 0.78f),
                                    ObsidianDeep.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "NEW SECTION INSIDE TOOLS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                        }
                        Text(
                            text = "ChatGPT 6.3 Astra Features",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        Text(
                            text = "Eye Tracking Video • Voice • Picture • Search • Memory",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(GoldContainer.copy(alpha = 0.94f))
                            .border(1.dp, GoldBright.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open ChatGPT 6.3 Astra Features",
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Firebase Notice
        item(span = { GridItemSpan(maxLineSpan) }) {
            FirebaseSampleBanner()
        }

        // Search Bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        stringResource(R.string.search_features_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search features",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        // Category Filter Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(FeatureCategory.entries) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onCategorySelect(category) },
                        label = { Text(category.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            containerColor = ObsidianCard,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ObsidianBorder,
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("category_chip_${category.name.lowercase()}")
                    )
                }
            }
        }

        // Count Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedCategory.label} Features",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${features.size} shown",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // All 100 Features Grid
        items(
            items = features,
            key = { it.id },
            contentType = { "feature_card" }
        ) { item ->
            FeatureGridCard(
                feature = item,
                onClick = { onFeatureClick(item) }
            )
        }

        if (features.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No matching features found.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Try searching by number (1–100) or clear filters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickLiveTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ObsidianBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = ObsidianCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
