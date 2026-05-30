package com.example.library.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.library.ui.viewModel.SortDirection
import com.example.library.ui.viewModel.SortType

@Composable
fun SortDialog(
    current: SortType,
    direction: SortDirection,
    onSelect: (SortType) -> Unit,
    onChangeDirection: (SortDirection) -> Unit,
    onDismiss: () -> Unit,
    showSnackbar: (String) -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Сортировка"
                )
                Spacer(modifier = Modifier.weight(0.5f))
                IconButton(onClick = { if (direction == SortDirection.DESC)
                    onChangeDirection(SortDirection.ASC)
                    else onChangeDirection(SortDirection.DESC)
                    if (direction == SortDirection.DESC)
                        showSnackbar("Сортировка: по возрастанию")
                    else showSnackbar("Сортировка: по убыванию")
                    }

                )
                {
                    Icon(
                        imageVector = if (direction == SortDirection.ASC)
                            Icons.Default.ArrowUpward
                        else
                            Icons.Default.ArrowDownward,
                        contentDescription = "Направление сортировки",
                        tint = if (direction == SortDirection.ASC)
                            Color.Blue
                        else
                            Color.Red

                    )
                }
            }
        },
        text = {
            Column {
                SortType.entries.forEach { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(type)
                                onDismiss()
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = type == current,
                            onClick = {
                                onSelect(type)
                                onDismiss()
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(type.label)
                    }
                }
            }
        },
        confirmButton = {}
    )
}