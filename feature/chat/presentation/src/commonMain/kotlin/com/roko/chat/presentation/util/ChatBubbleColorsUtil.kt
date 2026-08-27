package com.roko.chat.presentation.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.roko.designsystem.theme.extended

@Composable
fun getChatBubbleColorForUser(userId: String): Color {
    val colorPool = with(MaterialTheme.colorScheme.extended) {
        listOf(
            cakeViolet,
            cakeGreen,
            cakeBlue,
            cakeOrange,
            cakeMint,
            cakePink,
            cakePurple,
            cakeRed,
            cakeTeal,
            cakeYellow
        )
    }

    val index = userId.hashCode().toUInt() % colorPool.size.toUInt()

    return colorPool[index.toInt()]
}
 
 
 