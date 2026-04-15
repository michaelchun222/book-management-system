package com.example.bookmanagement.service

import com.example.bookmanagement.contant.PublicationStatus
import com.example.bookmanagement.dto.request.BookRequest
import com.example.bookmanagement.exception.MyException
import com.example.bookmanagement.generated.tables.records.AuthorsRecord
import com.example.bookmanagement.generated.tables.records.BooksRecord
import com.example.bookmanagement.repository.AuthorRepository
import com.example.bookmanagement.repository.BookRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class BookServiceTest {

    private val bookRepository = mockk<BookRepository>()
    private val authorRepository = mockk<AuthorRepository>()
    private val bookService = BookService(bookRepository, authorRepository)

    private fun authorRecord(id: Long, name: String) = AuthorsRecord().apply {
        this.id = id
        this.name = name
        this.birthDate = LocalDate.of(1990, 1, 1)
    }

    private fun bookRecord(id: Long, status: String) = BooksRecord().apply {
        this.id = id
        this.title = "Test Book"
        this.price = BigDecimal("1000")
        this.publicationStatus = status
    }

    @Test
    fun `create should return BookResponse with correct data`() {
        val request = BookRequest(
            title = "My Book",
            price = BigDecimal("500"),
            authorIds = listOf(1L),
            publicationStatus = PublicationStatus.UNPUBLISHED
        )
        val author = authorRecord(1L, "Alice")
        val book = BooksRecord().apply {
            id = 10L
            title = "My Book"
            price = BigDecimal("500")
            publicationStatus = "UNPUBLISHED"
        }

        every { authorRepository.findByIds(listOf(1L)) } returns listOf(author)
        every { bookRepository.insert("My Book", BigDecimal("500"), "UNPUBLISHED") } returns book
        justRun { bookRepository.replaceAuthors(10L, listOf(1L)) }

        val result = bookService.create(request)

        assertEquals(10L, result.id)
        assertEquals("My Book", result.title)
        assertEquals(PublicationStatus.UNPUBLISHED, result.publicationStatus)
        assertEquals(1, result.authors.size)
    }

    @Test
    fun `create should throw AuthorNotFoundException when author does not exist`() {
        val request = BookRequest(
            title = "Book",
            price = BigDecimal("100"),
            authorIds = listOf(99L),
            publicationStatus = PublicationStatus.UNPUBLISHED
        )
        every { authorRepository.findByIds(listOf(99L)) } returns emptyList()

        assertThrows(MyException::class.java) {
            bookService.create(request)
        }
    }

    @Test
    fun `update should throw InvalidStatusTransitionException when changing PUBLISHED to UNPUBLISHED`() {
        val existingBook = bookRecord(1L, "PUBLISHED")
        val request = BookRequest(
            title = "Updated",
            price = BigDecimal("200"),
            authorIds = listOf(1L),
            publicationStatus = PublicationStatus.UNPUBLISHED
        )
        every { bookRepository.findById(1L) } returns existingBook

        assertThrows(MyException::class.java) {
            bookService.update(1L, request)
        }
    }

    @Test
    fun `update should succeed when changing UNPUBLISHED to PUBLISHED`() {
        val existingBook = bookRecord(1L, "UNPUBLISHED")
        val author = authorRecord(1L, "Alice")
        val updatedBook = bookRecord(1L, "PUBLISHED")
        val request = BookRequest(
            title = "Updated",
            price = BigDecimal("200"),
            authorIds = listOf(1L),
            publicationStatus = PublicationStatus.PUBLISHED
        )

        every { bookRepository.findById(1L) } returns existingBook
        every { authorRepository.findByIds(listOf(1L)) } returns listOf(author)
        every { bookRepository.update(1L, "Updated", BigDecimal("200"), "PUBLISHED") } returns updatedBook
        justRun { bookRepository.replaceAuthors(1L, listOf(1L)) }

        val result = bookService.update(1L, request)

        assertEquals(PublicationStatus.PUBLISHED, result.publicationStatus)
    }

    @Test
    fun `update should throw BookNotFoundException when book does not exist`() {
        val request = BookRequest(
            title = "Book",
            price = BigDecimal("100"),
            authorIds = listOf(1L),
            publicationStatus = PublicationStatus.UNPUBLISHED
        )
        every { bookRepository.findById(999L) } returns null

        assertThrows(MyException::class.java) {
            bookService.update(999L, request)
        }
    }
}
