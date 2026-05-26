package com.example.library.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.library.LocalDateSerializer
import com.example.library.ui.screen.BookStatus
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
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
    @Serializable(with = LocalDateSerializer::class)
    val startDate: LocalDate? = null,
    @Serializable(with = LocalDateSerializer::class)
    val endDate: LocalDate? = null,
    val myNote: String = "",
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString()
) : Parcelable