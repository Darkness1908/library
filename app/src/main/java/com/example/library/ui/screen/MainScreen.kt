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
    val error = viewModel.error.collectAsState().value
    val books = viewModel.books.collectAsState().value
    val isRefreshing = viewModel.isRefreshing.collectAsState().value

    var deletingBook by rememberSaveable { mutableStateOf<Book?>(null) }
    var editingBook by rememberSaveable { mutableStateOf<Book?>(null) }
    var showInputDialog by rememberSaveable { mutableStateOf(false) }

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
                onBookClick
            ) { book, action ->
                when (action) {
                    BookAction.EDIT -> editingBook = book
                    BookAction.DELETE -> deletingBook = book
                }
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
                onAction = { viewModel.editBook(it.copy(updatedAt = LocalDateTime.now(ZoneId.of("Europe/Moscow")))) },
                showSnackbar = showMessage,
                title = "Редактировать книгу",
                book = editingBook
            )
        }


        if (showInputDialog) {
            BookActionForm(
                onClose = { showInputDialog = false },
                onAction = { newBook -> viewModel.addBook(newBook) },
                showSnackbar = showMessage,
                title = "Добавить книгу"
            )
        }
    }
}