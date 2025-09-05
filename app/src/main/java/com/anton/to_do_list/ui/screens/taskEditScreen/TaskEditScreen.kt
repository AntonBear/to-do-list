package com.anton.to_do_list.ui.screens.taskEditScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.anton.to_do_list.R
import com.anton.to_do_list.ui.components.ActionButtons
import com.anton.to_do_list.ui.components.DateSelector
import com.anton.to_do_list.ui.components.ScreenHeader
import com.anton.to_do_list.ui.components.TaskInputFields

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    navController: NavController,
    taskId: Int,
    viewModel: TaskEditViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(taskId) {
        viewModel.handleIntent(TaskEditIntent.LoadTask(taskId))
    }

    val state by viewModel.state.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ScreenHeader(title = context.getString(R.string.task_details_title))
            Spacer(Modifier.height(16.dp))

            TaskInputFields(
                title = state.title,
                onTitleChange = { viewModel.handleIntent(TaskEditIntent.SetTitle(it)) },
                description = state.description,
                onDescriptionChange = { viewModel.handleIntent(TaskEditIntent.SetDescription(it)) },
                context = context
            )

            Spacer(Modifier.height(12.dp))
            DateSelector(
                dueDate = state.date,
                openDialog = { viewModel.handleIntent(TaskEditIntent.OpenDatePicker) },
                context = context
            )

            Spacer(Modifier.height(24.dp))
            ActionButtons(
                onCancel = { navController.popBackStack() },
                onSave = {
                    viewModel.handleIntent(
                        TaskEditIntent.SaveTask
                    )
                    navController.popBackStack()
                },
                context = context
            )
        }
    }

    if (state.showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date
        )

        DatePickerDialog(
            onDismissRequest = { viewModel.handleIntent(TaskEditIntent.DatePickerDismissed) },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        viewModel.handleIntent(TaskEditIntent.DatePicked(millis))
                    }
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.handleIntent(TaskEditIntent.DatePickerDismissed) }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
