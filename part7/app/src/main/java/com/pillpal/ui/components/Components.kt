package com.pillpal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 成员头像：取名字首字符，背景色由名字 hash 决定。
 * 头像为装饰性元素（名字已在其旁展示），对无障碍服务隐藏。
 */
@Composable
fun MemberAvatar(name: String, modifier: Modifier = Modifier) {
    val initial = name.trim().firstOrNull()?.toString()?.uppercase() ?: "?"
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(avatarColor(name))
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(initial, color = Color.White, fontSize = 18.sp)
    }
}

private fun avatarColor(name: String): Color {
    val palette = listOf(
        Color(0xFF00897B), Color(0xFF3949AB), Color(0xFF6D4C41),
        Color(0xFF8E24AA), Color(0xFF43A047), Color(0xFFE53935),
        Color(0xFFFB8C00), Color(0xFF546E7A)
    )
    return palette[Math.floorMod(name.hashCode(), palette.size)]
}

/**
 * 空状态提示。
 */
@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * 页面头部：返回按钮 + 标题。
 */
@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
            }
        }
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}
