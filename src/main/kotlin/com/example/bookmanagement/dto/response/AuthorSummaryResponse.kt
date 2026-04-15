package com.example.bookmanagement.dto.response

import java.time.LocalDate

data class AuthorSummaryResponse(
    val id: Long,
    val name: String,
    val birthDate: LocalDate,
    val bookCount: Int
)
