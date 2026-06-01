package com.example.library.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.library.data.model.Book
import com.example.library.ui.viewModel.BookViewModel
import com.example.library.ui.viewModel.FilterType
import com.google.accompanist.swiperefresh.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun MainScreen(
    viewModel: BookViewModel,
    onBookClick: (String) -> Unit
) {
    var deletingBook by rememberSaveable { mutableStateOf<Book?>(null) }
    var editingBook by rememberSaveable { mutableStateOf<Book?>(null) }
    var showInputDialog by rememberSaveable { mutableStateOf(false) }

    var showStatistics by rememberSaveable { mutableStateOf(false) }
    var showSortDialog by rememberSaveable { mutableStateOf(false) }
    var showFilterDialog by rememberSaveable { mutableStateOf(false) }
    var showInputFilterDialog by rememberSaveable { mutableStateOf(false) }

    val currentDirection by viewModel.sortDirection.collectAsState()
    val currentSort by viewModel.sortType.collectAsState()
    val currentFilter by viewModel.filterType.collectAsState()
    val statistics by viewModel.statistics.collectAsState()

    val books by viewModel.books.collectAsState()
    val error by viewModel.error.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = { showInputDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить книгу")
            }
        }
    ) { innerPadding ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing),
            onRefresh = {
                viewModel.refreshBooks()
            }
        ) {
            BookList(
                innerPadding,
                books,
                onBookClick,
                onControlPanelClicked = {
                    when (it) {
                        ControlPanelAction.STATISTICS -> showStatistics = true
                        ControlPanelAction.SORT -> showSortDialog = true
                        ControlPanelAction.FILTER -> showFilterDialog = true
                    }
                }
            ) { book, action ->
                when (action) {
                    BookAction.EDIT -> editingBook = book
                    BookAction.DELETE -> deletingBook = book
                }
            }

            deletingBook?.let {
                BookDelete(
                    it.title,
                    onClose = { deletingBook = null },
                    onDelete = { viewModel.deleteBook(it) },
                    showSnackbar = showMessage
                )
            }

            editingBook?.let {
                BookActionForm(
                    onClose = { editingBook = null },
                    onAction = {
                        viewModel.editBook(
                            it.copy(
                                updatedAt = LocalDateTime.now(
                                    ZoneId.of(
                                        "Europe/Moscow"
                                    )
                                )
                            )
                        )
                    },
                    showSnackbar = showMessage,
                    title = "Редактировать книгу",
                    book = editingBook
                )
            }

            if (showInputDialog) {
                BookActionForm(
                    onClose = { showInputDialog = false },
                    onAction = { viewModel.addBook(it) },
                    showSnackbar = showMessage,
                    title = "Добавить книгу"
                )
            }

            if (showStatistics) {
                StatisticsDialog(
                    onClose = { showStatistics = false },
                    statistics = statistics!!
                )
            }

            if (showSortDialog) {
                SortDialog(
                    current = currentSort,
                    direction = currentDirection,
                    onSelect = { viewModel.setSortType(it) },
                    onChangeDirection = { viewModel.setSortDirection(it) },
                    onDismiss = { showSortDialog = false },
                    showSnackbar = showMessage
                )
            }

            if (showFilterDialog) {
                FilterDialog(
                    current = currentFilter,
                    onSelect = {
                        viewModel.setFilterType(it)
                        showInputFilterDialog = it != FilterType.NONE
                    },
                    onDismiss = { showFilterDialog = false },
                )
            }

            if (showInputFilterDialog) {
                FilterValueDialog(
                    filterType = currentFilter,
                    onDismiss = {
                        showInputFilterDialog = false
                        viewModel.setFilterValue(null)
                        viewModel.setFilterType(FilterType.NONE)
                    },
                    onApply = { value ->
                        viewModel.setFilterValue(value)
                        showInputFilterDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun FilterValueDialog(
    filterType: FilterType,
    onApply: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Значение фильтра")
        },
        text = {

            when (filterType) {

                FilterType.AUTHOR -> {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { value = it },
                        label = { Text("Автор") }
                    )
                }

                FilterType.YEAR -> {
                    OutlinedTextField(
                        value = value,
                        onValueChange = {
                            if (it.all(Char::isDigit)) {
                                value = it
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Год") }
                    )
                }

                FilterType.RATING -> {
                    Column {

                        (1..5).forEach { rating ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = value == rating.toString(),
                                    onClick = {
                                        value = rating.toString()
                                    }
                                )

                                Text("$rating" )
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    modifier = Modifier.size(24.dp),
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700)
                                )
                            }
                        }
                    }
                }

                FilterType.STATUS -> {

                    Column {

                        BookStatus.entries.forEach { status ->

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = value == status.name,
                                    onClick = {
                                        value = status.name
                                    }
                                )

                                Text(status.label)
                            }
                        }
                    }
                }

                FilterType.NONE -> {}
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    onApply(value)
                }
            ) {
                Text("Применить")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Отмена")
            }
        }
    )
}