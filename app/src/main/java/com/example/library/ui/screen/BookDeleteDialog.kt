package com.example.library.ui.screen

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun BookDelete (title: String,
                onClose: () -> Unit,
                onDelete: () -> Unit,
                showSnackbar: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onClose() },
        title = {
            Text(
                text = "Вы точно хотите удалить книгу \"${title}\" из вашего списка?",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onDelete()
                    onClose()
                    showSnackbar("Книга успешно удалена")
                }
            ) {
                Text("Да")
            }
        },
        dismissButton = {
            Button(onClick = { onClose() }) {
                Text("Отмена")
            }
        }
    )
}