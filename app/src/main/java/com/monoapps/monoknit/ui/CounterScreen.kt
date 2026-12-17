@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.monoapps.monoknit.ui

import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoapps.monoknit.data.Project
import com.monoapps.monoknit.data.RowPlan
import com.monoapps.monoknit.data.instruction
import com.monoapps.monoknit.data.progress
import com.monoapps.monoknit.data.widthText
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD

@Composable
fun CounterScreen(
    project: Project,
    onStep: (Int) -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Vibrator::class.java) }
    // Short tick so taps are felt; e-ink gives no visual feedback.
    fun step(delta: Int) {
        vibrator?.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
        onStep(delta)
    }

    Scaffold(
        topBar = {
            TopAppBarMMD(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                },
                title = {
                    TextMMD(
                        project.name.ifBlank { "Untitled" },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "Edit project",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TextMMD("Row", fontSize = 22.sp)
            TextMMD("${project.row}", fontSize = 96.sp, fontWeight = FontWeight.Black, maxLines = 1)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                if (project.steps.isNotEmpty()) {
                    RowInstruction(project.plan(), project.row, project.steps.size)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StepButton("−", "Previous row", Modifier.weight(1f)) { step(-1) }
                StepButton("+", "Next row", Modifier.weight(2f)) { step(1) }
            }
        }
    }
}

/** What to do on this row; a row with a change gets a thick ring so it can't be missed. */
@Composable
private fun RowInstruction(plan: RowPlan, row: Int, stepCount: Int) {
    val modifier = if (plan.change != 0) {
        Modifier.fillMaxWidth().border(3.dp, Color.Black, RoundedCornerShape(12.dp)).padding(12.dp)
    } else {
        Modifier.fillMaxWidth().padding(12.dp)
    }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        TextMMD(plan.instruction(), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        TextMMD(plan.widthText(), fontSize = 22.sp)
        val progress = plan.progress(row, stepCount)
        if (progress.isNotEmpty()) TextMMD(progress, fontSize = 18.sp)
    }
}

@Composable
private fun StepButton(label: String, description: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .border(2.dp, Color.Black, RoundedCornerShape(16.dp))
            .calmClickable(onClick)
            .semantics {
                contentDescription = description
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        TextMMD(label, fontSize = 72.sp, fontWeight = FontWeight.Bold)
    }
}
