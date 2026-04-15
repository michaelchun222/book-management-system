package com.example.bookmanagement.exception

open class ResourceNotFoundException(message: String) : RuntimeException(message)

class InvalidStatusTransitionException(message: String) : RuntimeException(message)

class AuthorNotFoundException(id: Long) : ResourceNotFoundException("著者が見つかりません: id=$id")

class BookNotFoundException(id: Long) : ResourceNotFoundException("書籍が見つかりません: id=$id")
