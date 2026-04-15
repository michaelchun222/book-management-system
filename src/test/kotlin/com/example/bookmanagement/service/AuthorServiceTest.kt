package com.example.bookmanagement.service

import com.example.bookmanagement.dto.request.AuthorRequest
import com.example.bookmanagement.exception.MyException
import com.example.bookmanagement.generated.tables.records.AuthorsRecord
import com.example.bookmanagement.generated.tables.records.BooksRecord
import com.example.bookmanagement.repository.AuthorRepository
import com.example.bookmanagement.repository.BookRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class AuthorServiceTest {

    private val authorRepository = mockk<AuthorRepository>()
    private val bookRepository = mockk<BookRepository>()
    private val authorService = AuthorService(authorRepository, bookRepository)

    private fun authorRecord(id: Long, name: String) = AuthorsRecord().apply {
        this.id = id
        this.name = name
        this.birthDate = LocalDate.of(1990, 1, 1)
    }

    private fun bookRecord(id: Long, title: String) = BooksRecord().apply {
        this.id = id
        this.title = title
        this.price = BigDecimal("1000")
        this.publicationStatus = "UNPUBLISHED"
    }

    // -------------------------------------------------------
    // getAll
    // -------------------------------------------------------

    @Test
    fun `getAll should return all authors with their book count`() {
        val author1 = authorRecord(1L, "Alice")
        val author2 = authorRecord(2L, "Bob")
        every { authorRepository.findAll() } returns listOf(
            Pair(author1, 3),
            Pair(author2, 0)
        )

        val result = authorService.getAll()

        assertEquals(2, result.size)
        assertEquals(1L, result[0].id)
        assertEquals("Alice", result[0].name)
        assertEquals(3, result[0].bookCount)
        assertEquals(2L, result[1].id)
        assertEquals("Bob", result[1].name)
        assertEquals(0, result[1].bookCount)
    }

    @Test
    fun `getAll should return empty list when no authors exist`() {
        every { authorRepository.findAll() } returns emptyList()

        val result = authorService.getAll()

        assertTrue(result.isEmpty())
    }

    // -------------------------------------------------------
    // create
    // -------------------------------------------------------

    @Test
    fun `create should return AuthorResponse with correct data`() {
        val birthDate = LocalDate.of(1990, 1, 1)
        val request = AuthorRequest(name = "Alice", birthDate = birthDate)
        val record = authorRecord(1L, "Alice").apply { this.birthDate = birthDate }
        every { authorRepository.insert("Alice", birthDate) } returns record

        val result = authorService.create(request)

        assertEquals(1L, result.id)
        assertEquals("Alice", result.name)
        assertEquals(birthDate, result.birthDate)
    }

    // -------------------------------------------------------
    // update
    // -------------------------------------------------------

    @Test
    fun `update should return updated AuthorResponse`() {
        val birthDate = LocalDate.of(1985, 6, 15)
        val request = AuthorRequest(name = "Bob", birthDate = birthDate)
        val record = authorRecord(2L, "Bob").apply { this.birthDate = birthDate }
        every { authorRepository.update(2L, "Bob", birthDate) } returns record

        val result = authorService.update(2L, request)

        assertEquals(2L, result.id)
        assertEquals("Bob", result.name)
    }

    @Test
    fun `update should throw MyException when author not found`() {
        val request = AuthorRequest(name = "Ghost", birthDate = LocalDate.of(2000, 1, 1))
        every { authorRepository.update(99L, any(), any()) } returns null

        assertThrows(MyException::class.java) {
            authorService.update(99L, request)
        }
    }

    // -------------------------------------------------------
    // getBooksByAuthor
    // -------------------------------------------------------

    @Test
    fun `getBooksByAuthor should throw MyException when author not found`() {
        every { authorRepository.findById(999L) } returns null

        assertThrows(MyException::class.java) {
            authorService.getBooksByAuthor(999L)
        }
    }

    @Test
    fun `getBooksByAuthor should return empty list when author has no books`() {
        val record = authorRecord(1L, "Alice")
        every { authorRepository.findById(1L) } returns record
        every { bookRepository.findBooksByAuthorId(1L) } returns emptyList()

        val result = authorService.getBooksByAuthor(1L)

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getBooksByAuthor should return books with authors for given author`() {
        val author = authorRecord(1L, "Alice")
        val book = bookRecord(10L, "My Book")
        every { authorRepository.findById(1L) } returns author
        every { bookRepository.findBooksByAuthorId(1L) } returns listOf(book)
        every { bookRepository.findAuthorsByBookId(10L) } returns listOf(author)

        val result = authorService.getBooksByAuthor(1L)

        assertEquals(1, result.size)
        assertEquals(10L, result[0].id)
        assertEquals("My Book", result[0].title)
        assertEquals(1, result[0].authors.size)
        assertEquals("Alice", result[0].authors[0].name)
    }
}
