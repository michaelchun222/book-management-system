package com.example.bookmanagement.controller

import com.example.bookmanagement.dto.request.AuthorRequest
import com.example.bookmanagement.dto.response.AuthorResponse
import com.example.bookmanagement.dto.response.AuthorSummaryResponse
import com.example.bookmanagement.dto.response.BookResponse
import com.example.bookmanagement.service.AuthorService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/authors")
class AuthorController(private val authorService: AuthorService) {

    @GetMapping
    fun getAll(): List<AuthorSummaryResponse> =
        authorService.getAll()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: AuthorRequest): AuthorResponse =
        authorService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: AuthorRequest): AuthorResponse =
        authorService.update(id, request)

    @GetMapping("/{id}/books")
    fun getBooks(@PathVariable id: Long): List<BookResponse> =
        authorService.getBooksByAuthor(id)
}
