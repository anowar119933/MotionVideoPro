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
import androidx.compose.material.icons.filled.WorkspacePremium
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
 * 4. Quick access to Premium (ad-free lifetime) WhatsApp support
 */
@Composable
fun GuidePageScreen(
    onOpenScriptTab: () -> Unit,
    onOpenPremiumDialog: () -> Unit,
    onPromptCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val geminiPrompt = stringResource(R.string.gemini_prompt_text)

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
                                text = "সহজ ব্যবহারবিধি গাইড",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "পার্ট বাই পার্ট সম্পূর্ণ নিয়ম ও অপশন বিবরণ",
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
                                text = "শুধু আপনার অডিও আপলোড করুন, সাথে স্ক্রিপ্ট পেস্ট করুন—অ্যাপ নিজে থেকেই প্রতিটি স্লাইড, অ্যানিমেশন, ব্যাকগ্রাউন্ড ও সাউন্ড বসিয়ে অটো ভিডিও জেনারেট করে দেবে!",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldAccent
                            )
                        }
                    }
                }
            }

            // PART 1: Step-by-Step Video Making Guide
            GuideSectionCard(
                badge = "পার্ট ১",
                title = "কীভাবে সহজে ভিডিও বানাবেন",
                accent = CyanPrimary
            ) {
                StepRow(
                    number = "১",
                    color = CyanPrimary,
                    title = "Gemini দিয়ে স্ক্রিপ্ট তৈরি করুন",
                    desc = "আপনার অডিও বা বিষয়ের উপর ভিত্তি করে Gemini থেকে লাইন-বাই-লাইন বাংলা স্ক্রিপ্ট তৈরি করে কপি করুন (নিচে পার্ট ২ দেখুন)।"
                )
                StepRow(
                    number = "২",
                    color = EmeraldAccent,
                    title = "Script ট্যাবে অডিও আপলোড করুন",
                    desc = "নিচের Script ট্যাবে গিয়ে আপনার অডিও ফাইল (MP3 / WAV / M4A) আপলোড করুন এবং কপি করা স্ক্রিপ্টটি স্ক্রিপ্ট বক্সে পেস্ট করুন।"
                )
                StepRow(
                    number = "৩",
                    color = GoldPrimary,
                    title = "Generate Slides বাটনে ক্লিক করুন",
                    desc = "স্ক্রিপ্ট দেওয়া হলে Generate Slides বাটনে চাপুন। আপনার কথার সাথে মিলিয়ে সবগুলো 3D অ্যানিমেটেড স্লাইড অটো তৈরি হয়ে যাবে।"
                )
                StepRow(
                    number = "৪",
                    color = CyanPrimary,
                    title = "অটো সমান (Auto-Sync) করুন",
                    desc = "অডিওর দৈর্ঘ্য ও স্ক্রিপ্টের দৈর্ঘ্য এক করতে 'অটো সমান' বাটনে চাপুন—সাথে সাথে প্রতিটি স্লাইড অডিওর সাথে মিলে যাবে।"
                )
                StepRow(
                    number = "৫",
                    color = EmeraldAccent,
                    title = "Export ট্যাব থেকে ভিডিও ডাউনলোড করুন",
                    desc = "Export ট্যাবে গিয়ে শুধু ভিডিও বা ভিডিও+অডিও, HD/Full HD/4K এবং H.264/H.265 বেছে নিন। এরপর ডাউনলোড বাটনে চাপলেই আপনার গ্যালারিতে (Movies/MotionVideoPro) সেভ হয়ে যাবে!"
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
                        text = geminiPrompt,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 5
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Gemini Prompt", geminiPrompt))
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

            // PART 3: What Every Option Does
            GuideSectionCard(
                badge = "পার্ট ৩",
                title = "কোন অপশনের কী কাজ",
                accent = EmeraldAccent
            ) {
                OptionGuideRow(
                    icon = Icons.Outlined.MovieCreation,
                    tint = CyanPrimary,
                    title = "Studio ট্যাব (লাইভ প্রিভিউ)",
                    desc = "এখানে আপনার ভিডিওর লাইভ প্রিভিউ দেখা যায়। Play/Pause করে দেখা যায়, স্লাইড সামনে-পিছে নেওয়া যায় এবং TikTok (9:16), Instagram (4:5), YouTube (16:9), Facebook (1:1) সাইজ নির্বাচন করা যায়।"
                )
                OptionGuideRow(
                    icon = Icons.Default.EditNote,
                    tint = GoldPrimary,
                    title = "Script ট্যাব (অডিও ও স্ক্রিপ্ট)",
                    desc = "এখানে শুধু আপনার অডিও ফাইল (MP3/WAV/M4A) আপলোড ও স্ক্রিপ্ট পেস্ট করবেন। 'Demo' বাটনে নমুনা স্ক্রিপ্ট পাওয়া যায় এবং 'Generate Slides' চাপলে অটো স্লাইড তৈরি হয়।"
                )
                OptionGuideRow(
                    icon = Icons.Outlined.Style,
                    tint = EmeraldAccent,
                    title = "Slides ট্যাব (স্লাইড কাস্টমাইজ)",
                    desc = "প্রতিটি স্লাইডের লেখা, সময়, ক্যারেক্টার, ইমোজি, সাউন্ড ইফেক্ট (SFX) এবং সঠিক/ভুল (Right/Wrong) চিহ্ন নিজের মতো পরিবর্তন করতে পারবেন।"
                )
                OptionGuideRow(
                    icon = Icons.Outlined.FileDownload,
                    tint = CyanPrimary,
                    title = "Export ট্যাব (ডাউনলোড ও স্টুডিও সেটিংস)",
                    desc = "• শুধু ভিডিও / ভিডিও+অডিও মোড\n• HD Fast, Full HD (1080p), 4K Ultra কোয়ালিটি\n• H.264 (সব ফোনে চলে) ও H.265 (ছোট ফাইল)\n• My Photo পরিবর্তন (যেকোনো ছবি দিলে অটো ৪কে ও ব্যাকগ্রাউন্ড রিমুভ)\n• স্টুডিও ব্যাকগ্রাউন্ড ইমেজ পরিবর্তন (উপরের ৩টি লাইট চালু থাকবে)\n• স্টুডিও পেছনের লোগো ON/OFF সুইচ\n• স্টুডিও ও টেবিলের নাম ও নাম্বার পরিবর্তন\n• SFX সাউন্ড ভলিউম কন্ট্রোল"
                )
                OptionGuideRow(
                    icon = Icons.Default.AutoAwesome,
                    tint = GoldPrimary,
                    title = "উপরের হেডার বাটনগুলো",
                    desc = "• প্রিমিয়াম অর্ডার করুন: বিজ্ঞাপন-মুক্ত লাইফটাইম ভার্সন অর্ডার ও WhatsApp (${PremiumContact.WHATSAPP_DISPLAY}) যোগাযোগ\n• New: আগের প্রজেক্ট রিসেট করে একদম নতুন ভিডিও শুরু করা\n• Info: অ্যাপের ভার্সন ও অফলাইন তথ্য দেখা"
                )
            }

            // Bottom Premium Support Callout
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "বিজ্ঞাপন ছাড়া লাইফটাইম প্রিমিয়াম ভার্সন",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldPrimary
                            )
                            Text(
                                text = "এককালীন সাবস্ক্রিপশন • আনলিমিটেড ভিডিও • সব নতুন আপডেট • WhatsApp: ${PremiumContact.WHATSAPP_DISPLAY}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Button(
                        onClick = onOpenPremiumDialog,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = InkDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_open_premium_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "প্রিমিয়াম ভার্সন ও WhatsApp যোগাযোগ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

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
