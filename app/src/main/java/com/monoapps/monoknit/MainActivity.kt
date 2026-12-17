package com.monoapps.monoknit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.monoapps.monoknit.data.Project
import com.monoapps.monoknit.ui.CounterScreen
import com.monoapps.monoknit.ui.EditScreen
import com.monoapps.monoknit.ui.ListScreen
import com.monoapps.monoknit.ui.systemTypography
import com.mudita.mmd.ThemeMMD

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ThemeMMD(typography = systemTypography) { App() } }
    }
}

private sealed interface Screen {
    data object Projects : Screen
    data class Counter(val id: Long) : Screen
    data class Edit(val project: Project, val isNew: Boolean) : Screen
}

@Composable
private fun App() {
    val viewModel: KnitViewModel = viewModel()
    var screen by remember { mutableStateOf<Screen>(Screen.Projects) }

    val view = LocalView.current
    DisposableEffect(viewModel.keepScreenOn) {
        view.keepScreenOn = viewModel.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    when (val s = screen) {
        Screen.Projects -> ListScreen(
            projects = viewModel.projects,
            keepScreenOn = viewModel.keepScreenOn,
            onKeepScreenOnChange = viewModel::updateKeepScreenOn,
            onOpen = { screen = Screen.Counter(it) },
            onAdd = { screen = Screen.Edit(Project(id = viewModel.newProjectId()), isNew = true) },
            onDelete = viewModel::delete,
        )

        is Screen.Counter -> {
            val project = viewModel.project(s.id) ?: return
            CounterScreen(
                project = project,
                onStep = { viewModel.step(s.id, it) },
                onEdit = { screen = Screen.Edit(project, isNew = false) },
                onBack = { screen = Screen.Projects },
            )
        }

        is Screen.Edit -> EditScreen(
            initial = s.project,
            isNew = s.isNew,
            onSave = { edited ->
                val kept = viewModel.save(edited, s.isNew)
                screen = if (kept) Screen.Counter(edited.id) else Screen.Projects
            },
            onDelete = {
                viewModel.delete(s.project.id)
                screen = Screen.Projects
            },
        )
    }
}
