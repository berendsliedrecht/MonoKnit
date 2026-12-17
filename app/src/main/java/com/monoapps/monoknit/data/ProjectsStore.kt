package com.monoapps.monoknit.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** All projects in one JSON file in app-private storage. */
class ProjectsStore(context: Context) {

    private val file = File(context.filesDir, "projects.json")

    fun load(): List<Project> {
        if (!file.exists()) return emptyList()
        return runCatching { decodeProjects(file.readText()) }.getOrDefault(emptyList())
    }

    fun save(projects: List<Project>) {
        val tmp = File(file.parentFile, "projects.json.tmp")
        tmp.writeText(encodeProjects(projects))
        tmp.renameTo(file)
    }
}

fun encodeProjects(projects: List<Project>): String {
    val array = JSONArray()
    projects.forEach { p ->
        val steps = JSONArray()
        p.steps.forEach { step ->
            steps.put(
                JSONObject()
                    .put("change", step.change.name)
                    .put("amount", step.amount)
                    .put("every", step.every)
                    .put("target", step.target)
                    .put("untilWidth", step.untilWidth)
            )
        }
        array.put(
            JSONObject()
                .put("id", p.id)
                .put("name", p.name)
                .put("row", p.row)
                .put("startWidth", p.startWidth)
                .put("steps", steps)
                .put("updatedAt", p.updatedAt)
        )
    }
    return array.toString()
}

fun decodeProjects(json: String): List<Project> {
    val array = JSONArray(json)
    return (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        val steps = o.optJSONArray("steps") ?: JSONArray()
        Project(
            id = o.getLong("id"),
            name = o.optString("name"),
            row = o.optInt("row", 1).coerceAtLeast(1),
            startWidth = o.optInt("startWidth").coerceAtLeast(0),
            steps = (0 until steps.length()).map { j ->
                val s = steps.getJSONObject(j)
                Step(
                    change = Change.entries.find { it.name == s.optString("change") } ?: Change.Straight,
                    amount = s.optInt("amount", 1).coerceAtLeast(1),
                    every = s.optInt("every", 1).coerceAtLeast(1),
                    target = s.optInt("target").coerceAtLeast(0),
                    untilWidth = s.optBoolean("untilWidth", true),
                )
            },
            updatedAt = o.optLong("updatedAt"),
        )
    }
}
