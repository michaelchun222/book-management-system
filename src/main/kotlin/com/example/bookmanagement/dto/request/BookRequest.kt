package com.example.bookmanagement.dto.request

import com.example.bookmanagement.dto.message.ValidationMessages
import com.example.bookmanagement.contant.PublicationStatus
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class BookRequest(
    @field:NotBlank(message = ValidationMessages.TITLE_NOT_BLANK)
    val title: String,

    @field:NotNull(message = ValidationMessages.PRICE_NOT_NULL)
    @field:Min(value = 0, message = ValidationMessages.PRICE_MIN)
    val price: BigDecimal,

    @field:NotEmpty(message = ValidationMessages.AUTHOR_IDS_NOT_EMPTY)
    val authorIds: List<Long>,

    @field:NotNull(message = ValidationMessages.PUBLICATION_STATUS_NOT_NULL)
    val publicationStatus: PublicationStatus
)
