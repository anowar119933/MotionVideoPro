package com.example.ui.components

import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AnimalsCatalog
import com.example.data.MotionSlide
import com.example.data.ProductCatalog
import com.example.data.PropsCatalog
import com.example.data.RoleplayCatalog
import com.example.graphics.AnimatedAnimalsRenderer
import com.example.graphics.ProductSlideOverlayRenderer
import com.example.graphics.PropsRenderer
import com.example.graphics.RoleplayInteractionRenderer
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.min

/**
 * Interactive Dark Studio browser for Sections 8, 9, and 10:
 * - Props (ক–ছ) with anchor-aware 3D-feel live preview
 * - Animated Animals, Birds, Aquatic & Insects (ক–চ) with live motion preview
 * - Character-to-Character Roleplay & Interaction Presets (ক–চ) with dual-actor acting preview
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropsAnimalsRoleplayDialog(
    activeSlide: MotionSlide?,
    onApplySlideUpdate: (MotionSlide) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bengaliTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT_BOLD
    }

    var activeTab by remember { mutableIntStateOf(0) } // 0=Props, 1=Animals, 2=Roleplay

    var selectedPropCategory by remember { mutableStateOf<PropsCatalog.PropCategory?>(null) }
    var selectedPropKey by remember {
        mutableStateOf(activeSlide?.propKey?.takeIf { it.isNotBlank() } ?: PropsCatalog.ALL_PROPS.first().key)
    }

    var selectedAnimalCategory by remember { mutableStateOf<AnimalsCatalog.AnimalCategory?>(null) }
    var selectedAnimalKey by remember {
        mutableStateOf(activeSlide?.animalKey?.takeIf { it.isNotBlank() } ?: AnimalsCatalog.ALL_ANIMALS.first().key)
    }

    var selectedRoleplayCategory by remember { mutableStateOf<RoleplayCatalog.RoleplayCategory?>(null) }
    var selectedRoleplayKey by remember {
        mutableStateOf(
            activeSlide?.roleplayPresetKey?.takeIf { it.isNotBlank() }
                ?: RoleplayCatalog.RoleplayPresetId.entries.first().key
        )
    }

    var selectedActionCategory by remember { mutableStateOf<com.example.data.ActionSceneCategory?>(null) }
    var actionSearchQuery by remember { mutableStateOf("") }
    var selectedActionKey by remember {
        mutableStateOf(
            if (activeSlide != null && com.example.data.ActionSceneCatalog.isActionSceneStyle(activeSlide.motionStyle)) {
                com.example.data.ActionSceneCatalog.normalizeKey(activeSlide.motionStyle)
            } else {
                com.example.data.ActionSceneCatalog.ALL_SCENES.first().key
            }
        )
    }

    var selectedShopCategory by remember { mutableStateOf<com.example.data.ShopCategory?>(null) }
    var shopSearchQuery by remember { mutableStateOf("") }
    var selectedShopId by remember {
        mutableStateOf(
            if (activeSlide != null && com.example.data.ShopScenesCatalog.isShopSceneStyle(activeSlide.motionStyle)) {
                com.example.data.ShopScenesCatalog.normalizeId(activeSlide.motionStyle)
            } else {
                com.example.data.ShopScenesCatalog.ALL_SHOPS.first().sceneId
            }
        )
    }

    val infinite = rememberInfiniteTransition(label = "extras_studio_anim")
    val animTimeSec by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "extras_time"
    )

    val selectedProp = remember(selectedPropKey) {
        PropsCatalog.findByKey(selectedPropKey) ?: PropsCatalog.ALL_PROPS.first()
    }
    val selectedAnimal = remember(selectedAnimalKey) {
        AnimalsCatalog.findByKey(selectedAnimalKey) ?: AnimalsCatalog.ALL_ANIMALS.first()
    }
    val selectedRoleplay = remember(selectedRoleplayKey) {
        RoleplayCatalog.findByKey(selectedRoleplayKey) ?: RoleplayCatalog.RoleplayPresetId.entries.first()
    }
    val selectedActionScene = remember(selectedActionKey) {
        com.example.data.ActionSceneCatalog.findByKey(selectedActionKey)
            ?: com.example.data.ActionSceneCatalog.ALL_SCENES.first()
    }
    val selectedShopScene = remember(selectedShopId) {
        com.example.data.ShopScenesCatalog.findById(selectedShopId)
            ?: com.example.data.ShopScenesCatalog.ALL_SHOPS.first()
    }

    var homeSearchQuery by remember { mutableStateOf("") }
    var selectedHomeRoomId by remember {
        mutableStateOf(
            if (activeSlide != null && com.example.data.HomeScenesCatalog.isHomeSceneStyle(activeSlide.motionStyle)) {
                com.example.data.HomeScenesCatalog.parseStyleValue(activeSlide.motionStyle).first?.roomId
                    ?: com.example.data.HomeScenesCatalog.ALL_ROOMS.first().roomId
            } else {
                com.example.data.HomeScenesCatalog.ALL_ROOMS.first().roomId
            }
        )
    }
    var selectedHomeAction by remember {
        mutableStateOf(
            if (activeSlide != null && com.example.data.HomeScenesCatalog.isHomeSceneStyle(activeSlide.motionStyle)) {
                com.example.data.HomeScenesCatalog.parseStyleValue(activeSlide.motionStyle).second
                    ?: com.example.data.HomeActionTag.DOOR_ACTION
            } else {
                com.example.data.HomeActionTag.DOOR_ACTION
            }
        )
    }
    val selectedHomeRoom = remember(selectedHomeRoomId) {
        com.example.data.HomeScenesCatalog.findById(selectedHomeRoomId)
            ?: com.example.data.HomeScenesCatalog.ALL_ROOMS.first()
    }

    var selectedProductGroup by remember { mutableStateOf<ProductCatalog.ProductGroup?>(null) }
    var selectedProductSubCategory by remember { mutableStateOf<ProductCatalog.ProductSubCategory?>(null) }
    var productSearchQuery by remember { mutableStateOf("") }
    var selectedProductKey by remember {
        mutableStateOf(
            activeSlide?.productKey?.takeIf { it.isNotBlank() }
                ?: ProductCatalog.ALL_PRODUCTS.first().key
        )
    }
    val selectedProduct = remember(selectedProductKey) {
        ProductCatalog.findByKey(selectedProductKey) ?: ProductCatalog.ALL_PRODUCTS.first()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 780.dp)
                .border(1.dp, StudioBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "প্রপস, প্রাণী ও রোলপ্লে স্টুডিও",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (activeSlide != null) {
                                "স্লাইড #${activeSlide.index + 1} • লাইভ অ্যানিমেশন প্রিভিউ"
                            } else {
                                "লাইভ অ্যানিমেশন প্রিভিউ (স্লাইড নেই)"
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_extras_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable 5-Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioSurfaceElevated)
                        .horizontalScroll(rememberScrollState())
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StudioTabPill(
                        label = "প্রপস",
                        icon = Icons.Default.Inventory2,
                        selected = activeTab == 0,
                        modifier = Modifier.testTag("extras_tab_props"),
                        onClick = { activeTab = 0 }
                    )
                    StudioTabPill(
                        label = "প্রাণী ও পাখি",
                        icon = Icons.Default.Pets,
                        selected = activeTab == 1,
                        modifier = Modifier.testTag("extras_tab_animals"),
                        onClick = { activeTab = 1 }
                    )
                    StudioTabPill(
                        label = "রোলপ্লে",
                        icon = Icons.Default.Groups,
                        selected = activeTab == 2,
                        modifier = Modifier.testTag("extras_tab_roleplay"),
                        onClick = { activeTab = 2 }
                    )
                    StudioTabPill(
                        label = "৩৭ সিন",
                        icon = Icons.Default.Groups,
                        selected = activeTab == 3,
                        modifier = Modifier.testTag("extras_tab_action_scenes"),
                        onClick = { activeTab = 3 }
                    )
                    StudioTabPill(
                        label = "২৫ দোকান",
                        icon = Icons.Default.Storefront,
                        selected = activeTab == 4,
                        modifier = Modifier.testTag("extras_tab_shop_scenes"),
                        onClick = { activeTab = 4 }
                    )
                    StudioTabPill(
                        label = "৭ রুম",
                        icon = Icons.Default.Home,
                        selected = activeTab == 5,
                        modifier = Modifier.testTag("extras_tab_home_scenes"),
                        onClick = { activeTab = 5 }
                    )
                    StudioTabPill(
                        label = "পণ্য",
                        icon = Icons.Default.ShoppingBasket,
                        selected = activeTab == 6,
                        modifier = Modifier.testTag("extras_tab_products"),
                        onClick = { activeTab = 6 }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Live Animated Canvas Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(188.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0E2944), Color(0xFF091B2E), Color(0xFF15382B))
                            )
                        )
                        .border(1.dp, CyanPrimary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { composeCanvas ->
                            val nc = composeCanvas.nativeCanvas
                            val w = size.width
                            val h = size.height
                            when (activeTab) {
                                0 -> {
                                    PropsRenderer.drawProp(
                                        canvas = nc,
                                        prop = selectedProp,
                                        cx = w * 0.5f,
                                        cy = h * 0.50f,
                                        size = min(w, h) * 0.64f,
                                        t = animTimeSec
                                    )
                                }
                                1 -> {
                                    val zone = RectF(16f, 16f, w - 16f, h - 16f)
                                    AnimatedAnimalsRenderer.drawSceneAnimals(
                                        canvas = nc,
                                        stageZone = zone,
                                        animals = listOf(selectedAnimal),
                                        t = animTimeSec
                                    )
                                }
                                2 -> {
                                    val zone = RectF(12f, 10f, w - 12f, h - 8f)
                                    val previewSlide = (activeSlide ?: MotionSlide()).copy(
                                        roleplayPresetKey = selectedRoleplay.key,
                                        activeSpeaker = selectedRoleplay.defaultLeftRole,
                                        targetListener = selectedRoleplay.defaultRightRole
                                    )
                                    RoleplayInteractionRenderer.drawRoleplayScene(
                                        canvas = nc,
                                        stageZone = zone,
                                        preset = selectedRoleplay,
                                        slide = previewSlide,
                                        tf = bengaliTypeface,
                                        t = animTimeSec,
                                        beat = 0.25f
                                    )
                                }
                                3 -> {
                                    com.example.graphics.ActionSceneRenderer.renderScenePreview(
                                        canvas = nc,
                                        width = w.toInt().coerceAtLeast(1),
                                        height = h.toInt().coerceAtLeast(1),
                                        spec = selectedActionScene,
                                        headline = selectedActionScene.titleBn,
                                        subtitle = "",
                                        progress = 1f,
                                        t = animTimeSec,
                                        tf = bengaliTypeface,
                                        beat = 0.25f,
                                        showCharacters = true,
                                        isCompactPreview = true
                                    )
                                }
                                4 -> {
                                    com.example.graphics.ShopScenesRenderer.renderShopPreview(
                                        canvas = nc,
                                        width = w.toInt().coerceAtLeast(1),
                                        height = h.toInt().coerceAtLeast(1),
                                        spec = selectedShopScene,
                                        headline = selectedShopScene.titleBn,
                                        subtitle = "",
                                        progress = 1f,
                                        t = animTimeSec,
                                        tf = bengaliTypeface,
                                        beat = 0.25f,
                                        showCharacters = true,
                                        isCompactPreview = true
                                    )
                                }
                                5 -> {
                                    com.example.graphics.HomeScenesRenderer.renderHomePreview(
                                        canvas = nc,
                                        width = w.toInt().coerceAtLeast(1),
                                        height = h.toInt().coerceAtLeast(1),
                                        spec = selectedHomeRoom,
                                        action = selectedHomeAction,
                                        headline = selectedHomeRoom.titleBn,
                                        subtitle = "",
                                        progress = 1f,
                                        t = animTimeSec,
                                        tf = bengaliTypeface,
                                        beat = 0.25f,
                                        showCharacters = true,
                                        isCompactPreview = true
                                    )
                                }
                                else -> {
                                    ProductSlideOverlayRenderer.drawHeroProductShowcase(
                                        canvas = nc,
                                        zone = RectF(10f, 8f, w - 10f, h - 8f),
                                        products = listOf(selectedProduct),
                                        tf = bengaliTypeface,
                                        progress = 1f,
                                        t = animTimeSec,
                                        beat = 0.22f
                                    )
                                }
                            }
                        }
                    }

                    // Active preview badge
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC0D1126),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = when (activeTab) {
                                0 -> "${selectedProp.labelBn} • ${selectedProp.category.labelBn}"
                                1 -> "${selectedAnimal.labelBn} • ${selectedAnimal.category.labelBn}"
                                2 -> "${selectedRoleplay.labelBn} • ${selectedRoleplay.category.labelBn}"
                                3 -> "${selectedActionScene.titleBn} • ${selectedActionScene.castMode.labelBn} (${selectedActionScene.key})"
                                4 -> "${selectedShopScene.titleBn} • ${selectedShopScene.sceneId}"
                                5 -> "${selectedHomeRoom.titleBn} • ${selectedHomeAction.tag}"
                                else -> "${selectedProduct.nameBn} • ${selectedProduct.subCategory.labelBn} (${selectedProduct.logoTag})"
                            },
                            color = GoldPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            CategoryChip("সব (${PropsCatalog.ALL_PROPS.size})", selectedPropCategory == null) {
                                selectedPropCategory = null
                            }
                            PropsCatalog.PropCategory.entries.forEach { cat ->
                                CategoryChip(cat.labelBn, selectedPropCategory == cat) {
                                    selectedPropCategory = cat
                                }
                            }
                        }
                        1 -> {
                            CategoryChip("সব (${AnimalsCatalog.ALL_ANIMALS.size})", selectedAnimalCategory == null) {
                                selectedAnimalCategory = null
                            }
                            AnimalsCatalog.AnimalCategory.entries.forEach { cat ->
                                CategoryChip(cat.labelBn, selectedAnimalCategory == cat) {
                                    selectedAnimalCategory = cat
                                }
                            }
                        }
                        2 -> {
                            CategoryChip("সব (${RoleplayCatalog.RoleplayPresetId.entries.size})", selectedRoleplayCategory == null) {
                                selectedRoleplayCategory = null
                            }
                            RoleplayCatalog.RoleplayCategory.entries.forEach { cat ->
                                CategoryChip(cat.labelBn, selectedRoleplayCategory == cat) {
                                    selectedRoleplayCategory = cat
                                }
                            }
                        }
                        3 -> {
                            CategoryChip("সব (${com.example.data.ActionSceneCatalog.ALL_SCENES.size})", selectedActionCategory == null) {
                                selectedActionCategory = null
                            }
                            com.example.data.ActionSceneCategory.entries.forEach { cat ->
                                CategoryChip(cat.titleBn, selectedActionCategory == cat) {
                                    selectedActionCategory = cat
                                }
                            }
                        }
                        4 -> {
                            CategoryChip("সব (${com.example.data.ShopScenesCatalog.ALL_SHOPS.size})", selectedShopCategory == null) {
                                selectedShopCategory = null
                            }
                            com.example.data.ShopCategory.entries.forEach { cat ->
                                CategoryChip(cat.titleBn, selectedShopCategory == cat) {
                                    selectedShopCategory = cat
                                }
                            }
                        }
                        5 -> {
                            com.example.data.HomeActionTag.entries.forEach { act ->
                                CategoryChip("${act.titleBn} (${act.tag})", selectedHomeAction == act) {
                                    selectedHomeAction = act
                                    if (act !in selectedHomeRoom.supportedActions) {
                                        selectedHomeRoomId = act.defaultRoomId
                                    }
                                }
                            }
                        }
                        else -> {
                            CategoryChip("সব (${ProductCatalog.ALL_PRODUCTS.size})", selectedProductGroup == null && selectedProductSubCategory == null) {
                                selectedProductGroup = null
                                selectedProductSubCategory = null
                            }
                            ProductCatalog.ProductGroup.entries.forEach { grp ->
                                val count = ProductCatalog.byGroup(grp).size
                                CategoryChip("${grp.labelBn} ($count)", selectedProductGroup == grp && selectedProductSubCategory == null) {
                                    selectedProductGroup = grp
                                    selectedProductSubCategory = null
                                }
                            }
                            val subPool = if (selectedProductGroup != null) {
                                ProductCatalog.ProductSubCategory.entries.filter { it.group == selectedProductGroup }
                            } else {
                                ProductCatalog.ProductSubCategory.entries
                            }
                            subPool.forEach { sub ->
                                CategoryChip(sub.shortBn, selectedProductSubCategory == sub) {
                                    selectedProductSubCategory = sub
                                    selectedProductGroup = sub.group
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable Item Picker
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 230.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (activeTab) {
                            0 -> {
                                val list = PropsCatalog.ALL_PROPS.filter {
                                    selectedPropCategory == null || it.category == selectedPropCategory
                                }
                                list.forEach { item ->
                                    ItemSelectionChip(
                                        label = item.labelBn,
                                        selected = item.key == selectedPropKey,
                                        accentColor = Color(item.accentHex),
                                        onClick = { selectedPropKey = item.key }
                                    )
                                }
                            }
                            1 -> {
                                val list = AnimalsCatalog.ALL_ANIMALS.filter {
                                    selectedAnimalCategory == null || it.category == selectedAnimalCategory
                                }
                                list.forEach { item ->
                                    ItemSelectionChip(
                                        label = item.labelBn,
                                        selected = item.key == selectedAnimalKey,
                                        accentColor = Color(item.accentHex),
                                        onClick = { selectedAnimalKey = item.key }
                                    )
                                }
                            }
                            2 -> {
                                val list = RoleplayCatalog.RoleplayPresetId.entries.filter {
                                    selectedRoleplayCategory == null || it.category == selectedRoleplayCategory
                                }
                                list.forEach { item ->
                                    ItemSelectionChip(
                                        label = item.labelBn,
                                        selected = item.key == selectedRoleplayKey,
                                        accentColor = CyanPrimary,
                                        onClick = { selectedRoleplayKey = item.key }
                                    )
                                }
                            }
                            3 -> {
                                androidx.compose.material3.OutlinedTextField(
                                    value = actionSearchQuery,
                                    onValueChange = { actionSearchQuery = it },
                                    singleLine = true,
                                    placeholder = { Text("খুঁজুন (বাস, ডাক্তার, বাজার, podcast...)", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .testTag("action_scene_search_input")
                                )
                                val list = com.example.data.ActionSceneCatalog.search(selectedActionCategory, actionSearchQuery)
                                list.forEach { item ->
                                    ItemSelectionChip(
                                        label = "${item.number}. ${item.titleBn} (${item.castMode.labelBn})",
                                        selected = item.key == selectedActionKey,
                                        accentColor = GoldPrimary,
                                        onClick = { selectedActionKey = item.key }
                                    )
                                }
                            }
                            4 -> {
                                androidx.compose.material3.OutlinedTextField(
                                    value = shopSearchQuery,
                                    onValueChange = { shopSearchQuery = it },
                                    singleLine = true,
                                    placeholder = { Text("খুঁজুন (মুদি, ফুচকা, pharmacy, SHOP_GROCERY_01...)", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .testTag("shop_scene_search_input")
                                )
                                val list = com.example.data.ShopScenesCatalog.search(selectedShopCategory, shopSearchQuery)
                                list.forEach { item ->
                                    ItemSelectionChip(
                                        label = "${item.number}. ${item.titleBn} (${item.sceneId})",
                                        selected = item.sceneId == selectedShopId,
                                        accentColor = GoldPrimary,
                                        onClick = { selectedShopId = item.sceneId }
                                    )
                                }
                            }
                            5 -> {
                                androidx.compose.material3.OutlinedTextField(
                                    value = homeSearchQuery,
                                    onValueChange = { homeSearchQuery = it },
                                    singleLine = true,
                                    placeholder = { Text("খুঁজুন (গেট, সোফা, ডাইনিং, খাট, রান্নাঘর, বাথরুম...)", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .testTag("home_scene_search_input")
                                )
                                val list = com.example.data.HomeScenesCatalog.search(homeSearchQuery)
                                list.forEach { room ->
                                    ItemSelectionChip(
                                        label = "${room.number}. ${room.titleBn}",
                                        selected = room.roomId == selectedHomeRoomId,
                                        accentColor = CyanPrimary,
                                        onClick = {
                                            selectedHomeRoomId = room.roomId
                                            selectedHomeAction = room.defaultAction
                                        }
                                    )
                                }
                            }
                            else -> {
                                androidx.compose.material3.OutlinedTextField(
                                    value = productSearchQuery,
                                    onValueChange = { productSearchQuery = it },
                                    singleLine = true,
                                    placeholder = { Text("পণ্য খুঁজুন (চাল, তেল, ঘি, মধু, কেক, সাবান, নকশিকাঁথা...)", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .testTag("product_search_input")
                                )
                                val list = ProductCatalog.search(
                                    query = productSearchQuery,
                                    group = selectedProductGroup,
                                    subCategory = selectedProductSubCategory
                                )
                                list.forEach { item ->
                                    ItemSelectionChip(
                                        label = item.nameBn,
                                        selected = item.key == selectedProductKey,
                                        accentColor = Color(item.primaryHex),
                                        onClick = { selectedProductKey = item.key }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (activeSlide != null) {
                                val cleared = when (activeTab) {
                                    0 -> activeSlide.copy(propKey = "")
                                    1 -> activeSlide.copy(animalKey = "")
                                    2 -> activeSlide.copy(roleplayPresetKey = "")
                                    3 -> activeSlide.copy(motionStyle = "")
                                    4 -> activeSlide.copy(motionStyle = "")
                                    5 -> activeSlide.copy(motionStyle = "")
                                    else -> activeSlide.copy(productKey = "")
                                }
                                onApplySlideUpdate(cleared)
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier
                            .weight(0.40f)
                            .height(48.dp)
                            .testTag("clear_extras_override_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "অটো করুন",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "অটো",
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (activeSlide != null) {
                                val updated = when (activeTab) {
                                    0 -> activeSlide.copy(propKey = selectedPropKey)
                                    1 -> activeSlide.copy(animalKey = selectedAnimalKey)
                                    2 -> activeSlide.copy(roleplayPresetKey = selectedRoleplayKey)
                                    3 -> activeSlide.copy(
                                        motionStyle = com.example.data.ActionSceneCatalog.styleValueFor(selectedActionKey)
                                    )
                                    4 -> activeSlide.copy(
                                        motionStyle = com.example.data.ShopScenesCatalog.styleValueFor(selectedShopId)
                                    )
                                    5 -> activeSlide.copy(
                                        motionStyle = com.example.data.HomeScenesCatalog.styleValueFor(
                                            selectedHomeRoomId,
                                            selectedHomeAction.tag
                                        )
                                    )
                                    else -> activeSlide.copy(productKey = selectedProductKey)
                                }
                                onApplySlideUpdate(updated)
                            }
                            onDismiss()
                        },
                        enabled = activeSlide != null,
                        modifier = Modifier
                            .weight(0.60f)
                            .height(48.dp)
                            .testTag("apply_extras_to_slide_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "স্লাইডে যোগ করুন",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "এই স্লাইডে যোগ করুন",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        color = if (selected) CyanPrimary else Color.Transparent,
        shape = RoundedCornerShape(11.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color(0xFF090D16) else TextSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = if (selected) Color(0xFF090D16) else TextSecondary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        label = {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = StudioSurfaceElevated,
            labelColor = TextSecondary,
            selectedContainerColor = GoldPrimary.copy(alpha = 0.22f),
            selectedLabelColor = GoldPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = StudioBorder,
            selectedBorderColor = GoldPrimary
        )
    )
}

@Composable
private fun ItemSelectionChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CyanPrimary.copy(alpha = 0.20f) else StudioSurfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) CyanPrimary else StudioBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (selected) CyanPrimary else accentColor)
            )
            Text(
                text = label,
                color = if (selected) TextPrimary else TextSecondary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
