package com.example.bookmanagement.dto.response

import com.example.bookmanagement.contant.PublicationStatus
import java.math.BigDecimal

data class BookResponse(
    val id: Long,
    val title: String,
    val price: BigDecimal,
    val publicationStatus: PublicationStatus,
    val authors: List<AuthorResponse>
)
