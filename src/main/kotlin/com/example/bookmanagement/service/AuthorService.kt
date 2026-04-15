package com.example.bookmanagement.service

import com.example.bookmanagement.dto.request.AuthorRequest
import com.example.bookmanagement.dto.response.AuthorResponse
import com.example.bookmanagement.dto.response.AuthorSummaryResponse
import com.example.bookmanagement.dto.response.BookResponse
import com.example.bookmanagement.exception.MyException
import com.example.bookmanagement.exception.MyExceptionCode
import com.example.bookmanagement.contant.PublicationStatus
import com.example.bookmanagement.repository.AuthorRepository
import com.example.bookmanagement.repository.BookRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthorService(
    private val authorRepository: AuthorRepository,
    private val bookRepository: BookRepository
) {

    @Transactional(readOnly = true)
    fun getAll(): List<AuthorSummaryResponse> {
        // 【処理】全著者情報と各著者の書籍数を一括取得する
        return authorRepository.findAll()
            .map { (author, bookCount) ->
                AuthorSummaryResponse(author.id!!, author.name, author.birthDate, bookCount)
            }
    }

    @Transactional
    fun create(request: AuthorRequest): AuthorResponse {
        // 【処理】著者情報をDBに登録する
        val record = authorRepository.insert(request.name, request.birthDate)

        // 【処理】登録結果をレスポンス形式に変換して返却する
        return AuthorResponse(record.id!!, record.name, record.birthDate)
    }

    @Transactional
    fun update(id: Long, request: AuthorRequest): AuthorResponse {
        // 【処理】著者情報を更新する
        // 【チェック】対象の著者が存在しない場合はエラーを返す
        val record = authorRepository.update(id, request.name, request.birthDate)
            ?: throw MyException.create(MyExceptionCode.RESOURCE_NOT_FOUND, "著者が見つかりません: id=$id")

        // 【処理】更新結果をレスポンス形式に変換して返却する
        return AuthorResponse(record.id!!, record.name, record.birthDate)
    }

    @Transactional(readOnly = true)
    fun getBooksByAuthor(authorId: Long): List<BookResponse> {
        // 【チェック】対象の著者が存在しない場合はエラーを返す
        authorRepository.findById(authorId)
            ?: throw MyException.create(MyExceptionCode.RESOURCE_NOT_FOUND, "著者が見つかりません: id=$authorId")

        // 【処理】著者に紐づく書籍一覧を取得する
        val books = bookRepository.findBooksByAuthorId(authorId)

        // 【処理】各書籍に紐づく著者情報を取得し、レスポンス形式に変換して返却する
        return books.map { book ->
            val authors = bookRepository.findAuthorsByBookId(book.id!!)
                .map { AuthorResponse(it.id!!, it.name, it.birthDate) }
            BookResponse(
                id = book.id!!,
                title = book.title,
                price = book.price,
                publicationStatus = PublicationStatus.valueOf(book.publicationStatus),
                authors = authors
            )
        }
    }
}
