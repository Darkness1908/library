package com.example.library.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.library.ui.viewModel.BookViewModel
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.library.data.model.Book
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    viewModel: BookViewModel,
    onBookClick: (String) -> Unit
) {
    val books = viewModel.books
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


    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = { showInputDialog = true}) {
                Icon(Icons.Default.Add, contentDescription = "Добавить книгу")
            }
        }
    ) { innerPadding ->
        BookList(
            innerPadding,
            books.collectAsState().value,
            onBookClick
        ) {
            book, action -> when(action) {
                BookAction.EDIT -> {editingBook = book}
                BookAction.DELETE -> {deletingBook = book}
            }
        }
        deletingBook?.let {
            BookDelete(
                it.title,
                onClose = { deletingBook = null},
                onDelete = { viewModel.deleteBook(it) },
                showSnackbar = showMessage
            )
        }
        editingBook?.let {
            BookActionForm(
                onClose = { editingBook = null},
                onAction = { viewModel.editBook(it) },
                showSnackbar = showMessage,
                "Редактировать книгу",
                editingBook
            )
        }
        if (showInputDialog) {
            BookActionForm(
                onClose = { showInputDialog = false },
                onAction = { newBook -> viewModel.addBook(newBook) },
                showSnackbar = showMessage,
                "Добавить книгу"
            )
        }
    }
}


