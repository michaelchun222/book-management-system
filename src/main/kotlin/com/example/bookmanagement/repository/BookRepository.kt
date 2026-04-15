package com.example.bookmanagement.repository


import com.example.bookmanagement.generated.Tables.AUTHORS
import com.example.bookmanagement.generated.Tables.BOOKS
import com.example.bookmanagement.generated.Tables.BOOK_AUTHORS
import com.example.bookmanagement.generated.tables.records.AuthorsRecord
import com.example.bookmanagement.generated.tables.records.BooksRecord
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.math.BigDecimal

@Repository
class BookRepository(private val dsl: DSLContext) {

    fun findById(id: Long): BooksRecord? =
        dsl.selectFrom(BOOKS).where(BOOKS.ID.eq(id)).fetchOne()

    fun findAuthorsByBookId(bookId: Long): List<AuthorsRecord> =
        dsl.select(AUTHORS.fields().toList())
            .from(AUTHORS)
            .join(BOOK_AUTHORS).on(AUTHORS.ID.eq(BOOK_AUTHORS.AUTHOR_ID))
            .where(BOOK_AUTHORS.BOOK_ID.eq(bookId))
            .fetchInto(AUTHORS)

    fun findBooksByAuthorId(authorId: Long): List<BooksRecord> =
        dsl.select(BOOKS.fields().toList())
            .from(BOOKS)
            .join(BOOK_AUTHORS).on(BOOKS.ID.eq(BOOK_AUTHORS.BOOK_ID))
            .where(BOOK_AUTHORS.AUTHOR_ID.eq(authorId))
            .fetchInto(BOOKS)

    fun insert(title: String, price: BigDecimal, publicationStatus: String): BooksRecord {
        val record = dsl.newRecord(BOOKS)
        record.title = title
        record.price = price
        record.publicationStatus = publicationStatus
        record.store()
        return record
    }

    fun update(id: Long, title: String, price: BigDecimal, publicationStatus: String): BooksRecord? {
        val record = findById(id) ?: return null
        record.title = title
        record.price = price
        record.publicationStatus = publicationStatus
        record.update()
        return record
    }

    fun replaceAuthors(bookId: Long, authorIds: List<Long>) {
        dsl.deleteFrom(BOOK_AUTHORS).where(BOOK_AUTHORS.BOOK_ID.eq(bookId)).execute()
        authorIds.forEach { authorId ->
            dsl.insertInto(BOOK_AUTHORS)
                .set(BOOK_AUTHORS.BOOK_ID, bookId)
                .set(BOOK_AUTHORS.AUTHOR_ID, authorId)
                .execute()
        }
    }
}
