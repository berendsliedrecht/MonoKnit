package com.monoapps.monoknit

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.monoapps.monoknit.data.Project
import com.monoapps.monoknit.data.ProjectsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class KnitViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ProjectsStore(application)
    private val prefs = application.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var projects by mutableStateOf<List<Project>>(emptyList())
        private set

    var keepScreenOn by mutableStateOf(prefs.getBoolean(KEEP_SCREEN_ON, false))
        private set

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = store.load().sortedByDescending { it.updatedAt }
            launch(Dispatchers.Main) { projects = loaded }
        }
    }

    fun project(id: Long): Project? = projects.find { it.id == id }

    fun newProjectId(): Long = (projects.maxOfOrNull { it.id } ?: 0) + 1

    /** Moves the row counter by [delta], never below row 1. */
    fun step(id: Long, delta: Int) {
        val project = project(id) ?: return
        put(project.copy(row = (project.row + delta).coerceAtLeast(1)))
    }

    /** Saves an edited project; a new one left empty is dropped. Returns whether it was kept. */
    fun save(project: Project, isNew: Boolean): Boolean {
        if (isNew && project.isEmpty) return false
        put(project.copy(name = project.name.trim()))
        return true
    }

    fun delete(id: Long) {
        projects = projects.filter { it.id != id }
        persist()
    }

    fun updateKeepScreenOn(on: Boolean) {
        keepScreenOn = on
        prefs.edit().putBoolean(KEEP_SCREEN_ON, on).apply()
    }

    private fun put(project: Project) {
        projects = (projects.filter { it.id != project.id } +
            project.copy(updatedAt = System.currentTimeMillis()))
            .sortedByDescending { it.updatedAt }
        persist()
    }

    private fun persist() {
        // Synchronous on purpose: the file is tiny, and an async write could
        // be cancelled if the app is closed right after a tap, losing a row.
        store.save(projects)
    }

    private companion object {
        const val KEEP_SCREEN_ON = "keep_screen_on"
    }
}
