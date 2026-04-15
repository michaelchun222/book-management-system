package com.example.bookmanagement.dto.request

import com.example.bookmanagement.dto.message.ValidationMessages
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Past
import java.time.LocalDate

data class AuthorRequest(
    @field:NotBlank(message = ValidationMessages.NAME_NOT_BLANK)
    val name: String,

    @field:NotNull(message = ValidationMessages.BIRTH_DATE_NOT_NULL)
    @field:Past(message = ValidationMessages.BIRTH_DATE_PAST)
    val birthDate: LocalDate
)
