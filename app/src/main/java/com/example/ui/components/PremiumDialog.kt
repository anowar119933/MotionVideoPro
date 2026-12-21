package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

object PremiumContact {
    const val WHATSAPP_DISPLAY = "01601188166"
    const val WHATSAPP_E164 = "8801601188166"

    const val AUTO_ORDER_MESSAGE =
        "আসসালামু আলাইকুম! আমি অসাধারণ MotionVideoPro অ্যাপটির প্রিমিয়াম ভার্সন অর্ডার করতে চাই। " +
            "এই অ্যাপটি দিয়ে শুধু অডিও ও স্ক্রিপ্ট দিলেই অটোমেটিক প্রফেশনাল 3D স্টুডিও ভিডিও তৈরি হয়, " +
            "যেকোনো ছবির ব্যাকগ্রাউন্ড অটো রিমুভ হয়ে 4K হয়ে যায়, কাস্টম স্টুডিও ব্যাকগ্রাউন্ড, লোগো, ব্র্যান্ড নাম ও নাম্বার সেট করা যায় " +
            "এবং সুপার ফাস্ট 4K/Full HD ভিডিও এক্সপোর্ট করা যায়। " +
            "আমি বিজ্ঞাপন-মুক্ত লাইফটাইম আনলিমিটেড ও ভবিষ্যতের সকল নতুন আপডেটসহ প্রিমিয়াম ভার্সনটি নিতে চাই। " +
            "অনুগ্রহ করে অর্ডার প্রসেসটি জানাবেন। ধন্যবাদ!"

    fun openWhatsApp(context: Context, onFallbackMessage: (String) -> Unit) {
        val encodedMsg = Uri.encode(AUTO_ORDER_MESSAGE)
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP_E164?text=$encodedMsg"))
        val openedWa = runCatching { context.startActivity(waIntent) }.isSuccess
        if (!openedWa) {
            copyNumberAndMessage(context)
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$WHATSAPP_DISPLAY"))
            runCatching { context.startActivity(dialIntent) }
            onFallbackMessage("WhatsApp নাম্বার ($WHATSAPP_DISPLAY) ও অর্ডার মেসেজ কপি করা হয়েছে।")
        }
    }

    fun copyNumber(context: Context) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Premium WhatsApp", WHATSAPP_DISPLAY))
    }

    private fun copyNumberAndMessage(context: Context) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Premium Order", "$WHATSAPP_DISPLAY\n$AUTO_ORDER_MESSAGE"))
    }
}

@Composable
fun PremiumVersionDialog(
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 460.dp)
                .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            color = StudioSurface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Brush.linearGradient(listOf(GoldPrimary, Color(0xFFF59E0B))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "প্রিমিয়াম ভার্সন",
                                tint = InkDark,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "প্রিমিয়াম ভার্সন",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldPrimary
                            )
                            Text(
                                text = "এককালীন সাবস্ক্রিপশন • লাইফটাইম",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_premium_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = TextSecondary
                        )
                    }
                }

                // Highlight Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    GoldPrimary.copy(alpha = 0.20f),
                                    EmeraldAccent.copy(alpha = 0.16f)
                                )
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "একবার প্রিমিয়াম নিলেই আজীবন কোনো বিজ্ঞাপন ছাড়া আনলিমিটেড ভিডিও বানাতে পারবেন — কোনো মাসিক চার্জ নেই!",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Feature List
                PremiumBenefitRow(
                    icon = Icons.Outlined.Block,
                    tint = EmeraldAccent,
                    title = "সম্পূর্ণ বিজ্ঞাপন-মুক্ত (No Ads)",
                    subtitle = "প্রিমিয়াম ভার্সনে কোনো ধরনের Banner, Pop-up, App Open বা ভিডিও অ্যাড দেখাবে না।"
                )
                PremiumBenefitRow(
                    icon = Icons.Outlined.AllInclusive,
                    tint = CyanPrimary,
                    title = "এককালীন পেমেন্ট • লাইফটাইম আনলিমিটেড",
                    subtitle = "একবার সাবস্ক্রিপশন নিলেই আজীবন যত খুশি তত আনলিমিটেড ভিডিও বানাতে ও ডাউনলোড করতে পারবেন।"
                )
                PremiumBenefitRow(
                    icon = Icons.Outlined.AutoAwesome,
                    tint = GoldPrimary,
                    title = "নতুন নতুন ফিচার ও ফাংশন আপডেট",
                    subtitle = "ভবিষ্যতের সকল নতুন আপডেট, নতুন স্টুডিও ডিজাইন, ফিচার ও ফাংশন সরাসরি প্রিমিয়াম ভার্সনে পাবেন।"
                )
                PremiumBenefitRow(
                    icon = Icons.Outlined.HighQuality,
                    tint = CyanPrimary,
                    title = "সব প্রিমিয়াম টুল ও 4K এক্সপোর্ট",
                    subtitle = "4K Ultra, H.265/H.264 ফাস্ট এক্সপোর্ট, কাস্টম ছবি, কাস্টম ব্যাকগ্রাউন্ড ও লোগোসহ সম্পূর্ণ কন্ট্রোল।"
                )

                // WhatsApp Contact Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceElevated, RoundedCornerShape(18.dp))
                        .border(1.2.dp, EmeraldAccent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "প্রিমিয়াম ভার্সন অর্ডার করতে হোয়াটসঅ্যাপে যোগাযোগ করুন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldAccent,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "যোগাযোগ WhatsApp: ${PremiumContact.WHATSAPP_DISPLAY}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "নিচের বাটনে ক্লিক করলে সরাসরি WhatsApp-এ অ্যাপের বিবরণসহ অটো অর্ডার মেসেজ রেডি হয়ে যাবে।",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            PremiumContact.openWhatsApp(context, onShowMessage)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = InkDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("premium_whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp-এ অর্ডার করুন",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অর্ডার করুন (WhatsApp)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            PremiumContact.copyNumber(context)
                            onShowMessage("WhatsApp নাম্বার কপি হয়েছে: ${PremiumContact.WHATSAPP_DISPLAY} ✓")
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_premium_whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "নাম্বার কপি করুন",
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "নাম্বার কপি করুন (${PremiumContact.WHATSAPP_DISPLAY})",
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Text(
                    text = "নোট: যোগাযোগ করার পর আপনাকে অ্যাড-ফ্রি প্রিমিয়াম ভার্সন অ্যাক্টিভ করে দেওয়া হবে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PremiumBenefitRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurfaceElevated, RoundedCornerShape(14.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(tint.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
    }
}
