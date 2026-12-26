package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AdScenePreset
import com.example.data.Aurora2027MotionCatalog
import com.example.data.CashflowTagRegistry
import com.example.data.CharacterExpression
import com.example.data.CharacterPose
import com.example.data.CinemaCameraMode
import com.example.data.HumanMotionIcon
import com.example.data.NebulaPrisma2027Catalog
import com.example.data.ObsidianMotionCatalog
import com.example.data.RoleplayCatalog
import com.example.data.StageVisualMode
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CashflowTagGuideDialog(
    onDismiss: () -> Unit,
    onLoadPreset: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onLoadObsidianPreset: (() -> Unit)? = null,
    onLoadAuroraPreset: (() -> Unit)? = null,
    onLoadPrismaPreset: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(6) }
    val tabs = listOf("রোল (২৪)", "সিন (১২)", "আইকন (৪৫)", "পজিশন/এনিম", "অবসিডিয়ান ২৭", "অরোরা ২০২৭", "প্রিজমা ২০২৭", "অ্যাক্টিং/গ্রাফ")

    fun copyTag(label: String, textToCopy: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, textToCopy))
        onCopyMessage("✓ কপি হয়েছে: $textToCopy")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 680.dp)
                .border(1.dp, EmeraldAccent.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ক্যাশফ্লো মাল্টি-ট্যাগ গাইড",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        Text(
                            text = "যে কোনো ট্যাগে ট্যাপ করলেই কপি হবে",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_tag_guide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { idx, title ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldAccent.copy(alpha = 0.24f),
                                selectedLabelColor = EmeraldAccent,
                                containerColor = StudioSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selectedTab == idx) EmeraldAccent else StudioBorder
                            ),
                            modifier = Modifier.testTag("tag_guide_tab_$idx")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (selectedTab) {
                        0 -> items(CashflowTagRegistry.ROLE_BUNDLES) { bundle ->
                            TagCard(
                                title = bundle.displayTitle,
                                subtitle = "${bundle.category} • পজিশন: ${bundle.defaultPosition.label}",
                                tags = bundle.tags,
                                onTapTag = { tag -> copyTag("Role", "[রোল: $tag]") }
                            )
                        }
                        1 -> items(CashflowTagRegistry.SCENE_TAGS) { scene ->
                            TagCard(
                                title = scene.label,
                                subtitle = "স্ক্রিপ্টে দিন: [দৃশ্য: ...]",
                                tags = scene.tags,
                                onTapTag = { tag -> copyTag("Scene", "[দৃশ্য: $tag]") }
                            )
                        }
                        2 -> items(CashflowTagRegistry.ICON_TAG_GROUPS) { (groupTitle, icons) ->
                            TagCard(
                                title = groupTitle,
                                subtitle = "স্ক্রিপ্টে দিন: [আইকন: ...]",
                                tags = icons,
                                onTapTag = { tag -> copyTag("Icon", "[আইকন: $tag]") }
                            )
                        }
                        3 -> {
                            item {
                                Text(
                                    text = "পজিশন ট্যাগ ([পজিশন: ...])",
                                    color = CyanPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(CashflowTagRegistry.POSITION_TAGS) { pos ->
                                TagCard(
                                    title = pos.label,
                                    subtitle = "পজিশন ট্যাগ",
                                    tags = pos.tags,
                                    onTapTag = { tag -> copyTag("Position", "[পজিশন: $tag]") }
                                )
                            }
                            item {
                                Text(
                                    text = "এনিমেশন ট্যাগ ([এনিমেশন: ...])",
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }
                            items(CashflowTagRegistry.ANIMATION_TAGS) { anim ->
                                TagCard(
                                    title = anim.label,
                                    subtitle = "৩ডি এনিমেশন ট্যাগ",
                                    tags = anim.tags,
                                    onTapTag = { tag -> copyTag("Animation", "[এনিমেশন: $tag]") }
                                )
                            }
                        }
                        4 -> {
                            item {
                                Text(
                                    text = "অবসিডিয়ান মোশন সিন (২২) — ট্যাপ করে [obsidian:key] কপি করুন",
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(ObsidianMotionCatalog.SCENES) { scene ->
                                TagCard(
                                    title = scene.title,
                                    subtitle = "${scene.descriptionBn} • ট্যাগ: [obsidian:${scene.key}]",
                                    tags = listOf(scene.key) + scene.tags.take(3),
                                    onTapTag = { tag ->
                                        val copyVal = if (tag == scene.key) "[obsidian:${scene.key}]" else "[obsidian:$tag]"
                                        copyTag("Obsidian Scene", copyVal)
                                    }
                                )
                            }
                            item {
                                Text(
                                    text = "২৭টি টুল / ওয়েবসাইট আইকন — ট্যাপ করে [icon:key] কপি করুন",
                                    color = CyanPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }
                            items(ObsidianMotionCatalog.ICONS) { icon ->
                                TagCard(
                                    title = icon.displayName,
                                    subtitle = "স্লাইড সিন: ${icon.defaultSceneKey} • [icon:${icon.key}]",
                                    tags = listOf(icon.key) + icon.tags.take(3),
                                    onTapTag = { tag ->
                                        val copyVal = if (tag == icon.key) "[icon:${icon.key}]" else "[icon:$tag]"
                                        copyTag("Obsidian Icon", copyVal)
                                    }
                                )
                            }
                        }
                        5 -> {
                            item {
                                Text(
                                    text = "অরোরা ২০২৭ প্রিমিয়াম কার্ড সিন (১২) — স্ক্রিপ্ট অনুযায়ী সঠিক লোগো ও চরিত্রসহ",
                                    color = CyanPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(Aurora2027MotionCatalog.SCENES) { scene ->
                                TagCard(
                                    title = scene.title,
                                    subtitle = "${scene.descriptionBn} • [aurora:${scene.key}]",
                                    tags = listOf(scene.key) + scene.tags.take(3),
                                    onTapTag = { tag ->
                                        val copyVal = if (tag == scene.key) "[aurora:${scene.key}]" else "[aurora:$tag]"
                                        copyTag("Aurora 2027", copyVal)
                                    }
                                )
                            }
                        }
                        6 -> {
                            item {
                                Text(
                                    text = "নেবুলা প্রিজমা ২০২৭ (${NebulaPrisma2027Catalog.SCENES.size} কাইনেটিক সিন) — সঠিক ব্র্যান্ড লোগো, সঠিক নম্বর, ফর্ম ও সার্চসহ",
                                    color = EmeraldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(NebulaPrisma2027Catalog.SCENES) { scene ->
                                TagCard(
                                    title = scene.title,
                                    subtitle = "${scene.descriptionBn} • [prisma:${scene.key}]",
                                    tags = listOf(scene.key) + scene.tags.take(3),
                                    onTapTag = { tag ->
                                        val copyVal = if (tag == scene.key) "[prisma:${scene.key}]" else "[prisma:$tag]"
                                        copyTag("Prisma 2027", copyVal)
                                    }
                                )
                            }
                        }
                        else -> {
                            item {
                                Text(
                                    text = "অ্যাক্টিং, চলাফেরা, সিনেমা ক্যামেরা, গ্রাফ ও স্লাইড দাগ ট্যাগ",
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            item {
                                TagCard(
                                    title = "স্লাইড দাগ, আন্ডারলাইন ও ভার্ডিক্ট মার্ক",
                                    subtitle = "ট্যাপ করে [দাগ:], [রিভিল:] ও [ভার্ডিক্ট:] কপি করুন",
                                    tags = listOf("CHECK", "CROSS", "GLOW", "HIGHLIGHT", "আন্ডারলাইন", "PEN_WRITE", "SLIDE_UP", "ZOOM_IN", "RIGHT", "WRONG"),
                                    onTapTag = { tag ->
                                        val formatted = when (tag) {
                                            "PEN_WRITE", "SLIDE_UP", "ZOOM_IN" -> "[রিভিল: $tag]"
                                            "RIGHT", "WRONG" -> "[ভার্ডিক্ট: $tag]"
                                            else -> "[দাগ: $tag]"
                                        }
                                        copyTag("Slide Mark", formatted)
                                    }
                                )
                            }
                            item {
                                TagCard(
                                    title = "গ্রাফ ও চার্ট মোড ([গ্রাফ: ...])",
                                    subtitle = "${StageVisualMode.entries.size}টি লাইভ অ্যানালিটিক্স ও তুলনামূলক চার্ট",
                                    tags = StageVisualMode.entries.map { it.name },
                                    onTapTag = { tag -> copyTag("Graph", "[গ্রাফ: $tag]") }
                                )
                            }
                            item {
                                TagCard(
                                    title = "সিনেমা ক্যামেরা শট ([সিনেমা: ...])",
                                    subtitle = "${CinemaCameraMode.entries.size}টি ডায়নামিক জুম, প্যান ও ট্র্যাকিং শট",
                                    tags = CinemaCameraMode.entries.map { it.key },
                                    onTapTag = { tag -> copyTag("Cinema", "[সিনেমা: $tag]") }
                                )
                            }
                            item {
                                TagCard(
                                    title = "হিউম্যান মোশন আইকন ([অঙ্গভঙ্গি: ...])",
                                    subtitle = "${HumanMotionIcon.entries.size}টি অ্যানিমেটেড চলাফেরা ও অ্যাকশন",
                                    tags = HumanMotionIcon.entries.map { it.name },
                                    onTapTag = { tag -> copyTag("Motion Icon", "[অঙ্গভঙ্গি: $tag]") }
                                )
                            }
                            item {
                                TagCard(
                                    title = "ক্যারেক্টার পোজ ও কাজ ([কাজ: ...])",
                                    subtitle = "${CharacterPose.entries.size}টি বডি পোজ ও দৈনন্দিন অভিনয়",
                                    tags = CharacterPose.entries.map { it.key },
                                    onTapTag = { tag -> copyTag("Pose", "[কাজ: $tag]") }
                                )
                            }
                            item {
                                TagCard(
                                    title = "কথাবলার ভাব ও অভিব্যক্তি ([ভাব: ...])",
                                    subtitle = "${CharacterExpression.entries.size}টি ফেসিয়াল এক্সপ্রেশন ও ইমোশন",
                                    tags = CharacterExpression.entries.map { it.name },
                                    onTapTag = { tag -> copyTag("Expression", "[ভাব: $tag]") }
                                )
                            }
                            items(RoleplayCatalog.RoleplayPresetId.entries.groupBy { it.category }.entries.toList()) { (cat, list) ->
                                TagCard(
                                    title = "রোলপ্লে: ${cat.labelBn}",
                                    subtitle = "২ জনের অভিনয় ও সংলাপ ([রোলপ্লে: key])",
                                    tags = list.map { it.key },
                                    onTapTag = { tag -> copyTag("Roleplay", "[রোলপ্লে: $tag]") }
                                )
                            }
                            item {
                                TagCard(
                                    title = "কমার্শিয়াল প্রমো সিন ([প্রমো: ...])",
                                    subtitle = "${AdScenePreset.entries.size}টি বিজ্ঞাপন ও প্রোডাক্ট শোকেস সিন",
                                    tags = AdScenePreset.entries.map { it.key },
                                    onTapTag = { tag -> copyTag("Promo Scene", "[প্রমো: $tag]") }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == 6 && onLoadPrismaPreset != null) {
                    Button(
                        onClick = {
                            onLoadPrismaPreset()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_load_prisma_preset_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("প্রিজমা ২০২৭ ডেমো স্ক্রিপ্ট লোড করুন", fontWeight = FontWeight.Bold)
                    }
                } else if (selectedTab == 5 && onLoadAuroraPreset != null) {
                    Button(
                        onClick = {
                            onLoadAuroraPreset()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_load_aurora_preset_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("অরোরা ২০২৭ ডেমো স্ক্রিপ্ট লোড করুন", fontWeight = FontWeight.Bold)
                    }
                } else if (selectedTab == 4 && onLoadObsidianPreset != null) {
                    Button(
                        onClick = {
                            onLoadObsidianPreset()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_load_obsidian_preset_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("অবসিডিয়ান ২৭ ডেমো স্ক্রিপ্ট লোড করুন", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            onLoadPreset()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_load_cashflow_preset_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = InkDark
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ক্যাশফ্লো ডেমো স্ক্রিপ্ট লোড করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagCard(
    title: String,
    subtitle: String,
    tags: List<String>,
    onTapTag: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable { onTapTag(tag) }
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "কপি করুন $tag",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tag,
                                color = EmeraldAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
