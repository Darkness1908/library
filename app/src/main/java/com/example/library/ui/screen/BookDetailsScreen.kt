package com.example.library.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.util.copy
import com.example.library.data.model.Book
import com.example.library.ui.viewModel.BookViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

enum class BookStatus(val label: String, val order: Int) {
    NOT_STARTED("Не начата", 0),
    STARTED("В процессе", 1),
    FINISHED("Прочитана", 2)
}
@Composable
fun BookDetailsScreen(
    viewModel: BookViewModel,
    bookId: String,
    onBack: () -> Unit
) {
    val book = viewModel.findBookById(bookId)
    var b by remember { mutableStateOf(book)}
    var showExitDialog by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var pickingForStart by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()

    BackHandler {
        if (book == b) onBack()
        else { showExitDialog = true }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = book!!.title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.size(22.dp))
            MainInformationCard(book)
            ProcessInformation(
                book = b!!,
                onStatusChange = { b = b!!.copy(status = it) },
                onStartDateClick = {
                    showPicker = true
                    pickingForStart = true
                },
                onEndDateClick = {
                    showPicker = true
                    pickingForStart = false
                },
                onRatingChange = {
                    b = if (it == b!!.rating) b!!.copy(rating = 0)
                        else b!!.copy(rating = it)
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            NoteAndDescription(
                book = b!!,
                onChangeNote = { b = b!!.copy(myNote = it) },
                onChangeDescription = {b = b!!.copy(description = it) }
            )

            Button(
                onClick = {
                   viewModel.editBook(b!!.copy(updatedAt = LocalDateTime.now(ZoneId.of("Europe/Moscow"))))
                   onBack()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = book != b
            ) {
                Text("Сохранить")
            }
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = {
                    Text(text = "Вы точно хотите отменить изменения?",
                        style = MaterialTheme.typography.headlineSmall)
                },
                confirmButton = {
                    Button(onClick = { onBack() }) {
                        Text("Да")
                    }
                },
                dismissButton = {
                    Button(onClick = {showExitDialog = false}) {
                        Text("Нет")
                    }
                }
            )
        }

        if (showPicker) {
            MyDatePickerDialog(
                onDateSelected = { date ->
                    b = if (pickingForStart) b!!.copy(startDate = date)
                    else b!!.copy(endDate = date)
                },
                onClose = { showPicker = false },
                onDateReset = {
                    b = if (pickingForStart) b!!.copy(startDate = null)
                    else b!!.copy(endDate = null)
                }
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MyDatePickerDialog(
    onDateSelected: (LocalDate) -> Unit,
    onClose: () -> Unit,
    onDateReset: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { millis ->
                    val date = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    onDateSelected(date)
                }
                onClose()
            }) { Text("ОК") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDateReset(); onClose() }) {
                    Text("Сбросить", color = Color.Red)
                }
                TextButton(onClick = onClose) {
                    Text("Отмена")
                }
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun MainInformationCard(book: Book) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.5.dp)
        ) {
            Text(
                text = "Автор: ${book.author.ifBlank { "<не указано>" }}",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 20.sp
            )
            Text(
                text = "Год: ${book.year.ifBlank { "<не указано>" }}",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.size(11.dp))
            Surface(
                color = Color.White.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = book.shortDescription.ifBlank { "Без краткого описания" },
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 18.sp,
                    lineHeight = 24.sp
                )
            }
        }
    }
}
@Composable
fun ProcessInformation(
    book: Book,
    onStatusChange: (BookStatus) -> Unit,
    onStartDateClick: () -> Unit,
    onEndDateClick: () -> Unit,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {

        BookStatus.entries.forEach { status ->

            val selectedColor = when (status) {
                BookStatus.FINISHED -> Color(0xFFC8E6C9)
                BookStatus.STARTED -> Color(0xFFFFF9C4)
                BookStatus.NOT_STARTED -> Color(0xFFBCBCD9)
            }

            FilterChip(
                selected = (book.status == status),
                onClick = { onStatusChange(status) },
                label = { Text(status.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = selectedColor,
                    selectedLabelColor = Color.Black
                )
            )
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {

        OutlinedButton(onClick = onStartDateClick) {
            Text("Начало: ${book.startDate ?: "—"}")
        }

        OutlinedButton(onClick = onEndDateClick) {
            Text("Конец: ${book.endDate ?: "—"}")
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {

        Text(
            text = "Ваша оценка: ",
            fontSize = 20.sp
        )

        repeat(5) { index ->

            IconButton(
                onClick = {
                    onRatingChange(index + 1)
                }
            ) {

                Icon(
                    imageVector =
                        if (index < book.rating)
                            Icons.Default.Star
                        else
                            Icons.Default.StarBorder,

                    modifier = Modifier.size(36.dp),
                    contentDescription = null,
                    tint = Color(0xFFFFD700)
                )
            }
        }
    }
}
@Composable
fun NoteAndDescription(
    book: Book,
    onChangeNote: (String) -> Unit,
    onChangeDescription: (String) -> Unit
) {
    OutlinedTextField(
        value = book.myNote,
        onValueChange = { onChangeNote(it) },
        label = { Text("Мои заметки") },
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = book.description,
        onValueChange = { onChangeDescription(it) },
        label = { Text("Описание") },
        modifier = Modifier.fillMaxWidth(),
    )
}


