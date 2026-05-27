package com.example.library.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey

import com.example.library.ui.screen.BookStatus
import kotlinx.parcelize.Parcelize
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@Parcelize
@Entity("books")
data class Book(
    val title: String,
    val author: String,
    val year: String,
    val shortDescription: String,
    val rating: Int = 0,
    val description: String = "",
    val status: BookStatus = BookStatus.NOT_STARTED,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val myNote: String = "",
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val updatedAt: LocalDateTime = LocalDateTime.now(ZoneId.of("Europe/Moscow"))
) : Parcelable