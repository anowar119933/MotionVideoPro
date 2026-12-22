package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.InkDark
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

const val PREMIUM_WHATSAPP_DISPLAY = "01601188166"
private const val PREMIUM_WHATSAPP_E164 = "8801601188166"
private const val PREMIUM_WHATSAPP_MESSAGE =
    "আসসালামু আলাইকুম, আমি Motion Video প্রিমিয়াম ভার্সন (অ্যাড-ফ্রি ও ওয়াটারমার্ক-ফ্রি) নিতে চাই। বিস্তারিত জানাবেন প্লিজ।"

/**
 * Persuasive Bengali upgrade modal shown every 5 minutes in Motion Video ফ্রি ভার্সন
 * with direct WhatsApp contact button to order the 100% ad-free Premium edition.
 */
@Composable
fun PremiumUpgradeDialog(
    isRewardedReady: Boolean,
    adFreeMinutesRemaining: Int,
    onDismiss: () -> Unit,
    onWatchRewardedBoost: () -> Unit
) {
    val context = LocalContext.current
    val whatsappGreen = Color(0xFF25D366)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(GoldBright, GoldPrimary, EmeraldAccent)
                    ),
                    shape = RoundedCornerShape(26.dp)
                ),
            shape = RoundedCornerShape(26.dp),
            color = StudioSurface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row with Crown Badge + Close Button
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(
                                Brush.linearGradient(
                                    listOf(GoldPrimary.copy(alpha = 0.25f), GoldDeep.copy(alpha = 0.22f))
                                ),
                                RoundedCornerShape(50)
                            )
                            .border(1.dp, GoldPrimary.copy(alpha = 0.8f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "প্রিমিয়াম অফার",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldBright
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("close_premium_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Glowing Crown Icon
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(GoldPrimary.copy(alpha = 0.35f), Color.Transparent)
                            ),
                            CircleShape
                        )
                        .border(1.5.dp, GoldPrimary.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "প্রিমিয়াম ভার্সন",
                        tint = GoldBright,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "বিজ্ঞাপন ও ওয়াটারমার্কে বিরক্ত? এবার কাজ করুন ঝামেলা ছাড়াই!",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.5.sp,
                        lineHeight = 25.sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "একবার Motion Video প্রিমিয়াম ভার্সন নিন—ভিডিওতে কোনো ওয়াটারমার্ক (আনোয়ার বকসী:01601188166) থাকবে না, কোনো বিজ্ঞাপনও দেখাবে না!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Zero Ads Highlight Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldAccent.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .border(1.dp, EmeraldAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "১০০% অ্যাড-ফ্রি ও ওয়াটারমার্ক-ফ্রি — কোনো লোগো বা অ্যাড নেই!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldAccent,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Benefits Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(16.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    PremiumBenefitRow(
                        icon = Icons.Default.CheckCircle,
                        tint = EmeraldAccent,
                        text = "ভিডিওতে কোনো ওয়াটারমার্ক (আনোয়ার বকসী:01601188166) থাকবে না"
                    )
                    PremiumBenefitRow(
                        icon = Icons.Default.CheckCircle,
                        tint = EmeraldAccent,
                        text = "কোনো ব্যানার, ইন্টারস্টিশিয়াল বা ভিডিও অ্যাড নেই"
                    )
                    PremiumBenefitRow(
                        icon = Icons.Default.CheckCircle,
                        tint = GoldBright,
                        text = "৫ মিনিট পরপর কোনো বিরক্তিকর পপআপ আসবে না"
                    )
                    PremiumBenefitRow(
                        icon = Icons.Default.Bolt,
                        tint = CyanPrimary,
                        text = "সুপার-ফাস্ট Full HD ও 4K আনলিমিটেড এক্সপোর্ট"
                    )
                    PremiumBenefitRow(
                        icon = Icons.Default.AutoAwesome,
                        tint = GoldPrimary,
                        text = "৪৭৩+ প্রিমিয়াম আইকন, ক্যারেক্টার ও SFX আনলকড"
                    )
                    PremiumBenefitRow(
                        icon = Icons.Default.SupportAgent,
                        tint = EmeraldAccent,
                        text = "লাইফটাইম ফ্রি আপডেট ও সরাসরি WhatsApp সাপোর্ট"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // WhatsApp Number Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(whatsappGreen.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                        .border(1.dp, whatsappGreen.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = whatsappGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WhatsApp: $PREMIUM_WHATSAPP_DISPLAY",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = whatsappGreen
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary WhatsApp Chat Button
                Button(
                    onClick = { openPremiumWhatsApp(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("premium_whatsapp_button"),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = whatsappGreen,
                        contentColor = InkDark
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "হোয়াটসঅ্যাপে যোগাযোগ করুন",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WhatsApp-এ প্রিমিয়াম নিন",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (adFreeMinutesRemaining > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "বর্তমানে আপনার $adFreeMinutesRemaining মিনিট অ্যাড-ফ্রি বুস্ট চালু আছে ✓",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldAccent,
                        textAlign = TextAlign.Center
                    )
                } else if (isRewardedReady) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onWatchRewardedBoost,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("watch_rewarded_boost_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleOutline,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "অ্যাড দেখে ৩০ মিনিট অ্যাড-ফ্রি বুস্ট",
                            color = CyanPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("dismiss_premium_later_button")
                ) {
                    Text(
                        text = "এখন ফ্রি ভার্সন ব্যবহার করব",
                        color = TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumBenefitRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

fun openPremiumWhatsApp(context: android.content.Context) {
    val encoded = Uri.encode(PREMIUM_WHATSAPP_MESSAGE)
    val uri = Uri.parse("https://wa.me/$PREMIUM_WHATSAPP_E164?text=$encoded")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        // Fallback to phone dialer if WhatsApp / browser unavailable
        runCatching {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PREMIUM_WHATSAPP_DISPLAY")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(dialIntent)
        }
    }
}
