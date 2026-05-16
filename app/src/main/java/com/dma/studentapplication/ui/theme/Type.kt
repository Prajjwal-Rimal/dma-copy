package com.dma.studentapplication.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dma.studentapplication.R

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

// https://developer.android.com/develop/ui/compose/text/fonts
val oswald = FontFamily(
    Font(R.font.oswaldbold), Font(R.font.oswaldextralight), Font(R.font.oswaldmedium), Font(R.font.oswaldregular)
)

val MyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = oswald,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp
    ),
    displayMedium = TextStyle(
        fontFamily = oswald,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = oswald,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = oswald,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    )
)