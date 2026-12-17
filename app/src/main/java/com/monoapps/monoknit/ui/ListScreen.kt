@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.monoapps.monoknit.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoapps.monoknit.data.Project
import com.mudita.mmd.components.bottom_sheet.ModalBottomSheetMMD
import com.mudita.mmd.components.bottom_sheet.rememberModalBottomSheetMMDState
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD

@Composable
fun ListScreen(
    projects: List<Project>,
    keepScreenOn: Boolean,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
    onDelete: (Long) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<Project?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBarMMD(
                title = { TextMMD("Knit", fontSize = 26.sp, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (projects.isEmpty()) {
                TextMMD(
                    "No projects yet…",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                LazyColumnMMD(modifier = Modifier.fillMaxSize()) {
                    items(projects, key = { it.id }) { project ->
                        ProjectRow(project, onOpen, onLongPress = { pendingDelete = project })
                    }
                }
            }
            OutlinedFab(
                onClick = onAdd,
                contentDescription = "New project",
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 36.dp, bottom = 28.dp),
            )
        }
    }

    pendingDelete?.let { project ->
        ConfirmDeleteSheet(
            title = "Delete \"${project.name.ifBlank { "Untitled" }}\"?",
            onDelete = {
                onDelete(project.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }

    if (showSettings) {
        ModalBottomSheetMMD(
            onDismissRequest = { showSettings = false },
            sheetState = rememberModalBottomSheetMMDState(skipPartiallyExpanded = true),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        TextMMD("Keep screen on", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        TextMMD("The screen stays on while Knit is open.", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    SwitchMMD(checked = keepScreenOn, onCheckedChange = onKeepScreenOnChange)
                }
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButtonMMD(onClick = { showSettings = false }, modifier = Modifier.fillMaxWidth()) {
                    TextMMD("Done", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProjectRow(project: Project, onOpen: (Long) -> Unit, onLongPress: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onOpen(project.id) },
                onLongClick = onLongPress,
            ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            TextMMD(
                project.name.ifBlank { "Untitled" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val width = if (project.steps.isEmpty()) "" else ", ${project.plan().width} wide"
            TextMMD("Row ${project.row}$width", fontSize = 18.sp, maxLines = 1)
        }
        DashedDivider(modifier = Modifier.padding(horizontal = 20.dp))
    }
}
