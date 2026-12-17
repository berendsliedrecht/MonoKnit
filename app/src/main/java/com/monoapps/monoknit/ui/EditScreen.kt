@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.monoapps.monoknit.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoapps.monoknit.data.Change
import com.monoapps.monoknit.data.Project
import com.monoapps.monoknit.data.Step
import com.monoapps.monoknit.data.Stretch
import com.monoapps.monoknit.data.layout
import com.monoapps.monoknit.data.parseCount
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD

/** Form state for one step; numbers stay text until saved so fields can be cleared. */
private data class StepDraft(
    val key: Int,
    val change: Change,
    val amount: String = "1",
    val every: String = "2",
    val target: String = "",
    val untilWidth: Boolean = true,
) {
    constructor(key: Int, s: Step) : this(key, s.change, "${s.amount}", "${s.every}", "${s.target}", s.untilWidth)

    fun toStep() = Step(change, parseCount(amount), parseCount(every), parseCount(target, min = 0), untilWidth)
}

@Composable
fun EditScreen(
    initial: Project,
    isNew: Boolean,
    onSave: (Project) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(initial.name) }
    var startWidth by remember { mutableStateOf(if (isNew) "" else "${initial.startWidth}") }
    val drafts = remember {
        initial.steps.mapIndexed { i, step -> StepDraft(i, step) }.toMutableStateList()
    }
    var nextKey by remember { mutableStateOf(initial.steps.size) }
    var confirmDelete by remember { mutableStateOf(false) }

    fun current() = initial.copy(
        name = name,
        startWidth = parseCount(startWidth, min = 0),
        steps = drafts.map { it.toStep() },
    )
    fun saveAndClose() = onSave(current())
    BackHandler { saveAndClose() }

    fun add(change: Change) {
        drafts.add(StepDraft(nextKey++, change))
    }

    Scaffold(
        topBar = {
            TopAppBarMMD(
                navigationIcon = {
                    IconButton(onClick = ::saveAndClose) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                },
                title = {
                    val focusRequester = remember { FocusRequester() }
                    if (isNew) LaunchedEffect(Unit) { focusRequester.requestFocus() }
                    Box {
                        if (name.isEmpty()) {
                            TextMMD("Project name", fontSize = 24.sp, color = Color.Gray)
                        }
                        BasicTextField(
                            value = name,
                            onValueChange = { name = it },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                            ),
                            cursorBrush = SolidColor(Color.Black),
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                        )
                    }
                },
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = "Delete project",
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        val stretches = current().let { layout(it.startWidth, it.steps) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(start = 20.dp, end = 20.dp, top = 16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Sentence {
                Words("Start with")
                NumberBox(startWidth, "Start width") { startWidth = it }
                Words("stitches")
            }
            DashedDivider()
            drafts.forEachIndexed { index, draft ->
                key(draft.key) {
                    StepEditor(
                        number = index + 1,
                        draft = draft,
                        stretch = stretches[index],
                        onChange = { drafts[index] = it },
                        onRemove = { drafts.removeAt(index) },
                    )
                }
                DashedDivider()
            }
            TextMMD("Add a step", fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Change.entries.forEach { change ->
                    OutlinedButtonMMD(onClick = { add(change) }, modifier = Modifier.weight(1f)) {
                        TextMMD(change.name, fontSize = 16.sp, maxLines = 1)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (confirmDelete) {
        ConfirmDeleteSheet(
            title = "Delete \"${name.ifBlank { "Untitled" }}\"?",
            onDelete = onDelete,
            onDismiss = { confirmDelete = false },
        )
    }
}

/** One step as a fill-in sentence, e.g. "Decrease [2] every [40] rows until [8] wide". */
@Composable
private fun StepEditor(
    number: Int,
    draft: StepDraft,
    stretch: Stretch,
    onChange: (StepDraft) -> Unit,
    onRemove: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextMMD("$number. ${draft.change.name}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = "Remove step $number",
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        if (draft.change == Change.Straight) {
            Sentence {
                Words("for")
                NumberBox(draft.target, "Rows") { onChange(draft.copy(target = it)) }
                Words("rows")
            }
        } else {
            Sentence {
                NumberBox(draft.amount, "Stitches") { onChange(draft.copy(amount = it)) }
                Words("every")
                NumberBox(draft.every, "Every how many rows") { onChange(draft.copy(every = it)) }
                Words("rows")
            }
            Sentence {
                if (draft.untilWidth) {
                    Words("until")
                    NumberBox(draft.target, "Target width") { onChange(draft.copy(target = it)) }
                    Words("wide")
                } else {
                    NumberBox(draft.target, "Times") { onChange(draft.copy(target = it)) }
                    Words("times")
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                        .calmClickable { onChange(draft.copy(untilWidth = !draft.untilWidth)) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    TextMMD(if (draft.untilWidth) "use times" else "use width", fontSize = 16.sp)
                }
            }
        }
        TextMMD(stretch.summary(), fontSize = 18.sp)
    }
}

@Composable
private fun Sentence(content: @Composable RowScope.() -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
        content = content,
    )
}

@Composable
private fun Words(text: String) = TextMMD(text, fontSize = 20.sp)

@Composable
private fun NumberBox(value: String, description: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = { text -> onChange(text.filter(Char::isDigit).take(4)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = TextStyle(
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
        ),
        cursorBrush = SolidColor(Color.Black),
        modifier = Modifier
            .width(64.dp)
            .border(2.dp, Color.Black, RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp)
            .semantics { contentDescription = description },
    )
}
