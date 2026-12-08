package com.example.swimapp.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FigmaBottomBar(
    selectedTab: Int,
    onNavigateTab: (Int) -> Unit
) {
    val items = listOf(
        "Мій план" to Icons.Rounded.DateRange,
        "Каталог" to Icons.Rounded.Search,
        "Трекер" to Icons.Rounded.CheckCircle
    )

    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        items.forEachIndexed { index, (label, icon) ->
            val isSelected = selectedTab == index
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateTab(index) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .width(64.dp)
                        .height(32.dp)
                        .background(
                            if (isSelected) Color(0xFFEFF6FF) else Color.Transparent
                        )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color(0xFF0066CC) else Color(0xFF64748B),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = label,
                    color = if (isSelected) Color(0xFF0066CC) else Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}