package com.linksi.app.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.linksi.app.domain.model.Folder
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.linksi.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinksTopBar(
    selectedFolderId: Long?,
    folders: List<Folder>,
    viewMode: ViewMode,
    onViewModeToggle: () -> Unit,
    onSortClick: () -> Unit,
    onFoldersClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val startingShape =
        RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
    val middleShape =
        RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    val endingShape =
        RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
    val selectedFolder = folders.find { it.id == selectedFolderId }

    TopAppBar(
        title = {
            if (selectedFolder != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(selectedFolder.name, style = MaterialTheme.typography.titleLarge)
                }
            } else {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            }
        },
        actions = {
            TopIcon(
                if (viewMode == ViewMode.LIST) Icons.Rounded.GridView else Icons.Rounded.ViewAgenda,
                stringResource(R.string.toggle_view), 0, onViewModeToggle
            )
            TopIcon(Icons.Rounded.SwapVert, stringResource(R.string.sort), 1, onSortClick)
            TopIcon(Icons.Rounded.Folder, stringResource(R.string.folders), 2, onFoldersClick)
            TopIcon(Icons.Rounded.Settings, stringResource(R.string.settings), 3, onSettingsClick)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun TopIcon(icon: ImageVector, label: String, index: Int, onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    // lavender, sage, peach, sky
    val light = listOf(0xFFEAE4FF, 0xFFE1F1E8, 0xFFFAE7DA, 0xFFE0EEFC)
    val deep = listOf(0xFF3B315C, 0xFF24453A, 0xFF52372A, 0xFF243F5A)
    val ink = listOf(0xFF6650A4, 0xFF2F7A5C, 0xFFA85F35, 0xFF2D6A9F)
    FilledIconButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(end = 4.dp).size(46.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = Color(if (dark) deep[index] else light[index]),
            contentColor = Color(if (dark) light[index] else ink[index])
        )
    ) {
        Icon(icon, label)
    }
}
