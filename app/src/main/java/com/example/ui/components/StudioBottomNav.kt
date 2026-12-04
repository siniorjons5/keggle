package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudioTab
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPurple
import com.example.ui.theme.StudioTextSecondary

private data class NavTabSpec(
    val tab: StudioTab,
    val labelRes: Int? = null,
    val directLabel: String? = null,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val accent: Color,
    val testTag: String
)

@Composable
fun StudioBottomNav(
    currentTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        NavTabSpec(
            tab = StudioTab.HOME,
            labelRes = R.string.nav_home,
            activeIcon = Icons.Rounded.Home,
            inactiveIcon = Icons.Outlined.Home,
            accent = StudioBlue,
            testTag = "nav_tab_home"
        ),
        NavTabSpec(
            tab = StudioTab.CHAT,
            labelRes = R.string.nav_chat,
            activeIcon = Icons.Rounded.ChatBubble,
            inactiveIcon = Icons.Outlined.ChatBubbleOutline,
            accent = StudioBlue,
            testTag = "nav_tab_chat"
        ),
        NavTabSpec(
            tab = StudioTab.IMAGE,
            labelRes = R.string.nav_image,
            activeIcon = Icons.Rounded.Image,
            inactiveIcon = Icons.Outlined.Image,
            accent = StudioEmerald,
            testTag = "nav_tab_image"
        ),
        NavTabSpec(
            tab = StudioTab.VIDEO,
            labelRes = R.string.nav_video,
            activeIcon = Icons.Rounded.Movie,
            inactiveIcon = Icons.Outlined.Movie,
            accent = StudioPurple,
            testTag = "nav_tab_video"
        ),
        NavTabSpec(
            tab = StudioTab.NOTEBOOKS,
            directLabel = "نوت‌بوک‌ها",
            activeIcon = Icons.Rounded.Bookmark,
            inactiveIcon = Icons.Outlined.BookmarkBorder,
            accent = StudioAmber,
            testTag = "nav_tab_notebooks"
        )
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = StudioBg.copy(alpha = 0.98f),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(thickness = 1.dp, color = StudioBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { item ->
                    val selected = currentTab == item.tab
                    val label = item.directLabel ?: stringResource(item.labelRes!!)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) item.accent.copy(alpha = 0.18f) else Color.Transparent
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                contentDescription = label,
                                tint = if (selected) item.accent else StudioTextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) item.accent else StudioTextSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
