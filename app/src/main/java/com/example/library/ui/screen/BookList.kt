package com.example.library.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.library.data.model.Book
import com.example.library.ui.viewModel.FilterType

enum class ControlPanelAction {
    STATISTICS,
    FILTER,
    SORT
}

@Composable
fun BookList(
    innerPadding: PaddingValues,
    books: List<Book>,
    onBookClick: (String) -> Unit,
    filterType: FilterType,
    onControlPanelClicked: (ControlPanelAction) -> Unit,
    onAction : (Book, BookAction) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onControlPanelClicked(ControlPanelAction.STATISTICS) }) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Статистика"
                    )
                }
                Spacer(modifier = Modifier.weight(0.5f))
                IconButton(onClick = { onControlPanelClicked(ControlPanelAction.FILTER) }) {
                    Icon(
                        imageVector = Icons.Default.FilterAlt,
                        contentDescription = "Фильтр"
                    )
                }
                Spacer(modifier = Modifier.weight(0.5f))
                IconButton(onClick = { onControlPanelClicked(ControlPanelAction.SORT) }) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Сортировка"
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        item {
            Text("Моя библиотека", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
        }


        if (books.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillParentMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (filterType == FilterType.NONE)
                            "У вас пока нет добавленных книг"
                            else "Не найдено ни одной книги с указанным значением фильтра",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(books) { book ->
                BookItem(book, onBookClick) { action ->
                    onAction(book, action)
                }
            }
        }
    }
}

