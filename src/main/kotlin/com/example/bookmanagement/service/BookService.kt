package com.example.bookmanagement.service

import com.example.bookmanagement.dto.request.BookRequest
import com.example.bookmanagement.dto.response.AuthorResponse
import com.example.bookmanagement.dto.response.BookResponse
import com.example.bookmanagement.exception.MyException
import com.example.bookmanagement.exception.MyExceptionCode
import com.example.bookmanagement.contant.PublicationStatus
import com.example.bookmanagement.repository.AuthorRepository
import com.example.bookmanagement.repository.BookRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BookService(
    private val bookRepository: BookRepository,
    private val authorRepository: AuthorRepository
) {

    @Transactional
    fun create(request: BookRequest): BookResponse {
        // 【チェック】リクエストに含まれる著者IDが全て存在するか確認する
        val authors = resolveAuthors(request.authorIds)

        // 【処理】書籍情報をDBに登録する
        val book = bookRepository.insert(
            title = request.title,
            price = request.price,
            publicationStatus = request.publicationStatus.name
        )

        // 【処理】書籍と著者の紐付けを登録する
        bookRepository.replaceAuthors(book.id!!, request.authorIds)

        // 【処理】登録結果をレスポンス形式に変換して返却する
        return toBookResponse(book.id!!, book.title, book.price, book.publicationStatus, authors)
    }

    @Transactional
    fun update(id: Long, request: BookRequest): BookResponse {
        // 【チェック】対象の書籍が存在しない場合はエラーを返す
        val existing = bookRepository.findById(id)
            ?: throw MyException.create(MyExceptionCode.RESOURCE_NOT_FOUND, "書籍が見つかりません: id=$id")

        // 【チェック】出版済みから未出版への変更は許可しない
        val currentStatus = PublicationStatus.valueOf(existing.publicationStatus)
        if (currentStatus == PublicationStatus.PUBLISHED && request.publicationStatus == PublicationStatus.UNPUBLISHED) {
            throw MyException.create(MyExceptionCode.INVALID_STATUS_TRANSITION)
        }

        // 【チェック】リクエストに含まれる著者IDが全て存在するか確認する
        val authors = resolveAuthors(request.authorIds)

        // 【処理】書籍情報を更新する
        val book = bookRepository.update(
            id = id,
            title = request.title,
            price = request.price,
            publicationStatus = request.publicationStatus.name
        ) ?: throw MyException.create(MyExceptionCode.RESOURCE_NOT_FOUND, "書籍が見つかりません: id=$id")

        // 【処理】書籍と著者の紐付けを更新する
        bookRepository.replaceAuthors(id, request.authorIds)

        // 【処理】更新結果をレスポンス形式に変換して返却する
        return toBookResponse(book.id!!, book.title, book.price, book.publicationStatus, authors)
    }

    private fun resolveAuthors(authorIds: List<Long>): List<AuthorResponse> {
        // 【処理】指定された著者IDリストをDBから取得する
        val records = authorRepository.findByIds(authorIds)

        // 【チェック】取得できなかったIDがある場合は存在しない著者としてエラーを返す
        val foundIds = records.map { it.id!! }.toSet()
        val missingId = authorIds.firstOrNull { it !in foundIds }
        if (missingId != null) throw MyException.create(MyExceptionCode.RESOURCE_NOT_FOUND, "著者が見つかりません: id=$missingId")

        // 【処理】取得結果をレスポンス形式に変換して返却する
        return records.map { AuthorResponse(it.id!!, it.name, it.birthDate) }
    }

    private fun toBookResponse(
        id: Long,
        title: String,
        price: java.math.BigDecimal,
        publicationStatus: String,
        authors: List<AuthorResponse>
    ) = BookResponse(
        id = id,
        title = title,
        price = price,
        publicationStatus = PublicationStatus.valueOf(publicationStatus),
        authors = authors
    )
}
