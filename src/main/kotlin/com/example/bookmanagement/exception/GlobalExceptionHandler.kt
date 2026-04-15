package com.example.bookmanagement.exception

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(MyException::class)
    fun handleMyException(ex: MyException): ResponseEntity<String> {
        logger.warn("MyException: [{}] {}", ex.httpStatus, ex.message)
        return ResponseEntity.status(ex.httpStatus).body(ex.message ?: "Unexpected error")
    }

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Unhandled exception: {}", ex.message, ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ErrorResponse(ex.message ?: "Internal server error"))
    }
}

data class ErrorResponse(val message: String)
