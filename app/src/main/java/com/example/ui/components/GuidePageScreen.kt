package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MasterGeminiPromptBuilder
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Easy part-by-part Bengali Guide Page explaining:
 * 1. How to make a video automatically by uploading audio + script
 * 2. How to create clean audio scripts easily using Gemini (with 1-tap prompt copy)
 * 3. What every tab, button, and option does
 */
@Composable
fun GuidePageScreen(
    onOpenScriptTab: () -> Unit,
    onPromptCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val geminiPrompt = stringResource(R.string.gemini_prompt_text)
    val fullMasterPrompt = androidx.compose.runtime.remember(geminiPrompt) {
        MasterGeminiPromptBuilder.buildFullPrompt(geminiPrompt)
    }
    val promptPreview = androidx.compose.runtime.remember {
        MasterGeminiPromptBuilder.buildPreviewText()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Header Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyanPrimary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    CyanPrimary.copy(alpha = 0.14f),
                                    GoldPrimary.copy(alpha = 0.08f)
                                )
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(CyanPrimary.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = "ব্যবহারবিধি গাইড",
                                tint = CyanPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "অ্যাপ ব্যবহারের সহজ গাইড",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "নতুন হলে মাত্র ২ মিনিটে সব শিখে নিন!",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanPrimary
                            )
                        }
                    }

                    // Audio Auto-Generate Callout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldAccent.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .border(1.dp, EmeraldAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Outlined.AudioFile,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ভয় পাওয়ার কিছুই নেই! আপনার ভয়েস অডিওটা দিন আর Gemini থেকে পাওয়া কোড/স্ক্রিপ্টটা পেস্ট করুন—বাকি কাজ (স্লাইড, অরজিনাল লোগো, আইকন, গ্রাফ ও সাউন্ড) অ্যাপ নিজেই সুন্দরভাবে সাজিয়ে ভিডিও বানিয়ে দেবে।",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldAccent
                            )
                        }
                    }
                }
            }

            // Prominent WhatsApp Support Card right at the top of Guide!
            WhatsAppSupportCard(
                noteText = "কোনো কিছু বুঝতে সমস্যা হলে বা সাপোর্ট দরকার হলে নির্দ্বিধায় হোয়াটসঅ্যাপে মেসেজ করুন:",
                prefillMessage = "হ্যালো, MotionVideoPro অ্যাপ ব্যবহার বিষয়ে কিছু জানতে চাই।",
                testTagPrefix = "guide_top_whatsapp"
            )

            // PART 1: Step-by-Step Video Making Guide (Warm human-like Bengali)
            GuideSectionCard(
                badge = "সহজ ধাপ",
                title = "কীভাবে একটি সুন্দর ভিডিও বানাবেন?",
                accent = CyanPrimary
            ) {
                StepRow(
                    number = "১",
                    color = CyanPrimary,
                    title = "প্রথমে নিজের অডিওটা রেডি করুন",
                    desc = "মোবাইলে রেকর্ড করা আপনার ভয়েস (MP3 / WAV / M4A) রাখুন। নিচের Script ট্যাবে গিয়ে 'Load Audio' বাটনে চাপলেই অডিওটা অ্যাড হয়ে যাবে।"
                )
                StepRow(
                    number = "২",
                    color = GoldPrimary,
                    title = "Gemini থেকে স্ক্রিপ্ট/কোড নিয়ে আসুন",
                    desc = "এই পেইজের নিচে থাকা 'প্রম্পট কপি' বাটনে ট্যাপ করে Gemini-তে যান। সেখানে প্রম্পটটা পেস্ট করুন, সাথে আপনার অডিওটা দিয়ে সেন্ড করুন—Gemini অডিও শুনে রেডি কোড দিয়ে দেবে।"
                )
                StepRow(
                    number = "৩",
                    color = EmeraldAccent,
                    title = "স্ক্রিপ্ট পেস্ট করে স্লাইড বানান",
                    desc = "Gemini-র দেওয়া উত্তরটা কপি করে আমাদের Script ট্যাবের বক্সে পেস্ট করুন, তারপর 'Generate Slides' বাটনে চাপুন। সাথে সাথে সব স্লাইড তৈরি হয়ে যাবে!"
                )
                StepRow(
                    number = "৪",
                    color = CyanPrimary,
                    title = "প্রিভিউ দেখে 'Auto-Sync' দিন",
                    desc = "Studio ট্যাবে Play করে ভিডিওটা দেখুন। কথার সাথে স্লাইডের সময় একটু আগপিছ মনে হলে 'Auto-Sync Audio' বাটনে ১ বার চাপুন—শুরু থেকে শেষ পর্যন্ত সুন্দরভাবে মিলে যাবে।"
                )
                StepRow(
                    number = "৫",
                    color = EmeraldAccent,
                    title = "পছন্দ হলে Export করে সেভ করুন",
                    desc = "সব ঠিক থাকলে নিচের Export ট্যাবে যান। HD / Full HD বা 4K সিলেক্ট করে ডাউনলোড দিন—কয়েক মুহূর্তেই ওয়াটারমার্ক ছাড়া ভিডিও আপনার ফোনের গ্যালারিতে সেভ হয়ে যাবে!"
                )
            }

            // PART 2: How to Make Audio Script Using Gemini
            GuideSectionCard(
                badge = "পার্ট ২",
                title = "Gemini দিয়ে কীভাবে অডিওর স্ক্রিপ্ট বানাবেন",
                accent = GoldPrimary
            ) {
                Text(
                    text = "যেকোনো ভিডিওর অডিও বা আইডিয়া থেকে খুব সহজেই সুন্দর স্ক্রিপ্ট বানানোর নিয়ম:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                StepRow(
                    number = "১",
                    color = GoldPrimary,
                    title = "Gemini খুলুন",
                    desc = "আপনার ফোনে থাকা Gemini অ্যাপ বা ব্রাউজারে gemini.google.com ওপেন করুন।"
                )
                StepRow(
                    number = "২",
                    color = CyanPrimary,
                    title = "নিচের প্রম্পটটি কপি করুন",
                    desc = "'প্রম্পট কপি করুন' বাটনে ১ বার ট্যাপ করলেই সঠিক ফরম্যাটের প্রম্পট কপি হয়ে যাবে।"
                )
                StepRow(
                    number = "৩",
                    color = EmeraldAccent,
                    title = "অডিও বা বিষয় যুক্ত করে পাঠান",
                    desc = "Gemini চ্যাটে প্রম্পটটি পেস্ট করুন এবং সাথে আপনার অডিও ফাইল আপলোড করুন অথবা আপনি কী বলতে চান তা সংক্ষেপে লিখে সেন্ড করুন।"
                )
                StepRow(
                    number = "৪",
                    color = GoldPrimary,
                    title = "রেডি স্ক্রিপ্ট Script ট্যাবে পেস্ট করুন",
                    desc = "Gemini যে উত্তর দেবে সেটি কপি করে এই অ্যাপের Script ট্যাবে পেস্ট করে Generate Slides চাপুন—ভিডিও অটো রেডি হয়ে যাবে!"
                )

                // Prompt Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(12.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = promptPreview,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("MotionVideoPro Master Gemini Prompt", fullMasterPrompt))
                            onPromptCopied()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = InkDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("guide_copy_gemini_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "প্রম্পট কপি করুন",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("প্রম্পট কপি", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = onOpenScriptTab,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("guide_open_script_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Script ট্যাবে যান",
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Script ট্যাবে যান", color = CyanPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // PART 3: What Every Option Does (Clear human-friendly explanations)
            GuideSectionCard(
                badge = "পার্ট ৩",
                title = "কোন বাটন বা ট্যাবের কী কাজ?",
                accent = EmeraldAccent
            ) {
                OptionGuideRow(
                    icon = Icons.Outlined.MovieCreation,
                    tint = CyanPrimary,
                    title = "Studio (লাইভ প্রিভিউ)",
                    desc = "এখানে আপনার ভিডিও কেমন হচ্ছে তা সাথে সাথে দেখা যায়। উপরের বাটন থেকে YouTube (16:9), Reels/TikTok (9:16), Instagram (4:5) বা Facebook (1:1) সাইজ আর থিমের রঙ বদলাতে পারবেন।"
                )
                OptionGuideRow(
                    icon = Icons.Default.EditNote,
                    tint = GoldPrimary,
                    title = "Script (অডিও ও লেখা)",
                    desc = "এখানে আপনার অডিও ফাইল আপলোড করবেন এবং Gemini থেকে পাওয়া স্ক্রিপ্ট পেস্ট করে 'Generate Slides' চাপবেন।"
                )
                OptionGuideRow(
                    icon = Icons.Outlined.Style,
                    tint = EmeraldAccent,
                    title = "Slides (স্লাইড ঠিক করা)",
                    desc = "কোনো স্লাইডের লেখা, সময় বা সাউন্ড বদলাতে চাইলে এখান থেকে সহজেই এডিট, ডিলিট বা আগে-পিছে সরাতে পারবেন।"
                )
                OptionGuideRow(
                    icon = Icons.Outlined.FileDownload,
                    tint = CyanPrimary,
                    title = "Export (ভিডিও ডাউনলোড)",
                    desc = "আপনার ভিডিওটি HD, Full HD (1080p) অথবা 4K কোয়ালিটিতে ওয়াটারমার্ক ছাড়াই ফোনের গ্যালারিতে সেভ করতে পারবেন। এখান থেকে সাউন্ড ইফেক্ট (SFX) ও BGM ভলিউমও ঠিক করা যায়।"
                )
                OptionGuideRow(
                    icon = Icons.Default.AutoAwesome,
                    tint = GoldPrimary,
                    title = "দারুণ কিছু টিপস",
                    desc = "• এক স্লাইডে অনেকগুলো প্রোডাক্ট বা টুলসের নাম বললে লেখার কার্ড স্থির থাকবে, আর লোগো-আইকন-গ্রাফগুলো একটার পর একটা আসতে থাকবে!\n• উপরের Cartoon বাটন দিয়ে কার্টুন ক্যারেক্টার চালু বা বন্ধ করতে পারবেন।\n• Projects বাটনে আগের কাজ সেভ করে পরে আবার এডিট করতে পারবেন।\n• New বাটনে চাপলে একদম নতুন ভিডিও শুরু হবে।"
                )
            }

            // Support WhatsApp Card at the bottom too for convenience
            WhatsAppSupportCard(
                noteText = "যেকোনো সাহায্য, টিপস বা টেকনিক্যাল সাপোর্টের জন্য আমাদের নক করুন:",
                prefillMessage = "হ্যালো, MotionVideoPro অ্যাপ নিয়ে আমার একটি প্রশ্ন আছে।",
                testTagPrefix = "guide_bottom_whatsapp"
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GuideSectionCard(
    badge: String,
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StudioSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(accent.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            content()
        }
    }
}

@Composable
private fun StepRow(
    number: String,
    color: Color,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(color.copy(alpha = 0.18f), CircleShape)
                .border(1.dp, color.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = color
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun OptionGuideRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(tint.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
