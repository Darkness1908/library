package com.example.library.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.library.data.model.Book
import com.example.library.ui.viewModel.BookViewModel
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

    val currentDirection  by viewModel.sortDirection.collectAsState()
    val currentSort by viewModel.sortType.collectAsState()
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
        }
    }
}