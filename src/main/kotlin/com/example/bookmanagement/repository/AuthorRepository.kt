package com.example.bookmanagement.repository


import com.example.bookmanagement.generated.Tables.AUTHORS
import com.example.bookmanagement.generated.Tables.BOOK_AUTHORS
import com.example.bookmanagement.generated.tables.records.AuthorsRecord
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class AuthorRepository(private val dsl: DSLContext) {

    fun findAll(): List<Pair<AuthorsRecord, Int>> =
        dsl.select(AUTHORS.fields().toList() + DSL.count(BOOK_AUTHORS.BOOK_ID).`as`("book_count"))
            .from(AUTHORS)
            .leftJoin(BOOK_AUTHORS).on(AUTHORS.ID.eq(BOOK_AUTHORS.AUTHOR_ID))
            .groupBy(AUTHORS.ID)
            .fetch { record ->
                Pair(record.into(AUTHORS), record.get("book_count", Int::class.java))
            }

    fun findById(id: Long): AuthorsRecord? =
        dsl.selectFrom(AUTHORS).where(AUTHORS.ID.eq(id)).fetchOne()

    fun findByIds(ids: List<Long>): List<AuthorsRecord> =
        dsl.selectFrom(AUTHORS).where(AUTHORS.ID.`in`(ids)).fetch()

    fun insert(name: String, birthDate: LocalDate): AuthorsRecord {
        val record = dsl.newRecord(AUTHORS)
        record.name = name
        record.birthDate = birthDate
        record.store()
        return record
    }

    fun update(id: Long, name: String, birthDate: LocalDate): AuthorsRecord? {
        val record = findById(id) ?: return null
        record.name = name
        record.birthDate = birthDate
        record.update()
        return record
    }
}
