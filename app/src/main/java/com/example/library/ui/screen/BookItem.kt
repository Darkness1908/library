package com.example.library.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.library.data.model.Book

enum class BookAction {
    EDIT,
    DELETE,
}

@Composable
fun BookItem (
    book: Book,
    onBookClick: (String) -> Unit,
    onAction: (BookAction) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {onBookClick(book.id)},
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(5f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Автор: ${book.author.ifBlank { "<не указано>" }}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Год: ${book.year.ifBlank { "<не указано>" }}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Краткое описание: ${book.shortDescription.ifBlank { "<не указано>" }}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                IconButton(onClick = { onAction(BookAction.EDIT) }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Редактировать"
                    )
                }
                IconButton(onClick = { onAction(BookAction.DELETE) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить"
                    )
                }
            }
        }
    }
}