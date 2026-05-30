package com.example.library.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.library.data.repository.Statistics
import kotlinx.coroutines.launch

@Composable
fun StatisticsDialog (
    onClose: () -> Unit,
    statistics: Statistics
) {
    AlertDialog(
        onDismissRequest = { onClose() },
        title = {
            Text(
                text = "Статистика по книгам вашей библиотеки",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                val aRTD = statistics.averageReadingTimeDays
                val aR = statistics.averageRating
                Text(
                    text = "Всего книг прочитано: ${statistics.finishedBooksAmount}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (aRTD != null) "Среднее время чтения: $aRTD дней"
                           else "Вы не указали ни одного периода чтения книги",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (aR != null) "Средний рейтинг книг: ${String.format("%.2f", aR)}"
                           else "Вы не выставили ни одной оценки",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onClose() }
            ) {
                Text("Закрыть")
            }
        }
    )
}