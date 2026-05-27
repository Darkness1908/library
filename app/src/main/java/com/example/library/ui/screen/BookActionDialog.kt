package com.example.library.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.library.data.model.Book
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Calendar


@Composable
fun BookActionForm (
    onClose: () -> Unit,
    onAction: (Book) -> Unit,
    showSnackbar: (String) -> Unit,
    title: String,
    book: Book? = null,
) {

    val scrollState = rememberScrollState()

    var bf by rememberSaveable {
        mutableStateOf(book?:
            Book("", "", "", "")
        )
    }

    fun isYearValid(yearString: String): Boolean {
        if (yearString.isBlank()) return true
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val year = yearString.toInt()
        return year in 868..currentYear + 1
    }

    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = bf.title,
                    onValueChange = { bf = bf.copy(title = it) },
                    label = { Text("Название книги") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bf.author,
                    onValueChange = { bf = bf.copy(author = it) },
                    label = { Text("Автор") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = bf.year,
                    onValueChange = { if (it.all { char -> char.isDigit() } && it.length <= 4)
                        bf = bf.copy(year = it) },
                    label = { Text("Год издания") },
                    isError = !isYearValid(bf.year),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                OutlinedTextField(
                    value = bf.shortDescription,
                    onValueChange = { bf = bf.copy(shortDescription = it) },
                    label = { Text("Краткое описание") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAction(bf)
                    onClose()
                    if (book == null) showSnackbar("Книга успешно добавлена")
                    else showSnackbar("Изменения успешно внесены")
                },
                enabled = bf.title.isNotBlank() && isYearValid(bf.year)
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = { onClose() }) {
                Text("Отмена")
            }
        }
    )
}





