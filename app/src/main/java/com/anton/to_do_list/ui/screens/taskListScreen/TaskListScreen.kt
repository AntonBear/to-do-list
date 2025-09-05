package com.anton.to_do_list.ui.screens.taskListScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.anton.to_do_list.Routes
import com.anton.to_do_list.ui.components.AddTaskButton
import com.anton.to_do_list.ui.components.TaskCard

@Composable
fun TaskListScreen(
    navController: NavController,
    viewModel: TaskViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    Column(modifier = Modifier.padding(16.dp)) {
        LazyColumn {
            items(state.tasks) { task ->
                TaskCard(
                    task = task,
                    onDelete = { viewModel.handleIntent(TaskIntent.DeleteTask(it)) },
                    onEdit = { navController.navigate("${Routes.EDIT}/${it.id}") },
                    context = context
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AddTaskButton(onClick = { navController.navigate("${Routes.EDIT}/0") }, context = context)
    }
}
