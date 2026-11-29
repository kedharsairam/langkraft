package com.kedharsairam.langkraft.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kedharsairam.langkraft.R

// Bundled OFL fonts — offline, full Latin Extended coverage verified against all 19 languages.
private val serifRegular = Font(R.font.source_serif_4_regular, weight = FontWeight.Normal)
private val serifBold = Font(R.font.source_serif_4_bold, weight = FontWeight.Bold)
private val serifItalic = Font(R.font.source_serif_4_italic, weight = FontWeight.Normal, style = FontStyle.Italic)
private val serifItalicBold = Font(R.font.source_serif_4_italic, weight = FontWeight.Bold, style = FontStyle.Italic)

// Inter is the offline, legal stand-in for SF Pro. Registering each weight avoids synthesis.
private val interRegular = Font(R.font.inter, weight = FontWeight.Normal)
private val interMedium = Font(R.font.inter, weight = FontWeight.Medium)
private val interSemiBold = Font(R.font.inter, weight = FontWeight.SemiBold)
private val interBold = Font(R.font.inter, weight = FontWeight.Bold)

object KraftFonts {
    /** Serif is reserved for the phrase hero and the wordmark only. */
    val Serif = FontFamily(serifRegular, serifBold, serifItalic, serifItalicBold)
    /** One family for every piece of UI text. */
    val Body = FontFamily(interRegular, interMedium, interSemiBold, interBold)
}

// Apple-aligned type scale (iOS "Large" values in sp). One family, size + weight hierarchy.
val LgLargeTitle = TextStyle(fontFamily = KraftFonts.Body, fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.SemiBold)
val LgTitle1 = TextStyle(fontFamily = KraftFonts.Body, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
val LgTitle2 = TextStyle(fontFamily = KraftFonts.Body, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
val LgTitle3 = TextStyle(fontFamily = KraftFonts.Body, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
val LgHeadline = TextStyle(fontFamily = KraftFonts.Body, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
val LgBody = TextStyle(fontFamily = KraftFonts.Body, fontSize = 17.sp, lineHeight = 22.sp)
val LgCallout = TextStyle(fontFamily = KraftFonts.Body, fontSize = 16.sp, lineHeight = 21.sp)
val LgSubhead = TextStyle(fontFamily = KraftFonts.Body, fontSize = 15.sp, lineHeight = 20.sp)
val LgFootnote = TextStyle(fontFamily = KraftFonts.Body, fontSize = 13.sp, lineHeight = 18.sp)
val LgCaption = TextStyle(fontFamily = KraftFonts.Body, fontSize = 12.sp, lineHeight = 16.sp)

/** The romanized phrase — the only large serif text in the app. */
val LgRomanization = TextStyle(fontFamily = KraftFonts.Serif, fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold)

/** The pronunciation line — the only italic serif text in the app. */
val LgYouSay = TextStyle(fontFamily = KraftFonts.Serif, fontSize = 26.sp, lineHeight = 34.sp,
    fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)

/** Compact pronunciation for dense lists and grids — the only allowed size variant. */
val LgYouSayCompact = LgYouSay.copy(fontSize = 20.sp, lineHeight = 26.sp)

/** The wordmark — serif, like the phrase hero. */
val LgWordmark = TextStyle(fontFamily = KraftFonts.Serif, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)

// Type aliases used across screens. Existing screens inherit the new system without a big-bang rewrite;
// each screen is then converted to the named tokens during its own redesign pass.
val LangTypography = Typography(
    displayLarge = LgTitle1,
    titleLarge = LgTitle1,
    titleMedium = LgTitle2,
    headlineMedium = LgHeadline,
    bodyLarge = LgBody,
    bodyMedium = LgCallout,
    bodySmall = LgSubhead,
    labelLarge = LgFootnote,
    labelMedium = LgFootnote
)

val YouSayStyle: TextStyle = LgYouSay
val RomanizationStyle: TextStyle = LgRomanization

object PhraseSizes {
    val English = 17.sp
    val Romanization = 36.sp
    val YouSay = 26.sp
    val Meta = 13.sp
}
