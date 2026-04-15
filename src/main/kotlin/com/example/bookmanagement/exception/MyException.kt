package com.example.bookmanagement.exception

import org.springframework.http.HttpStatus

class MyException private constructor(
    val httpStatus: HttpStatus,
    message: String,
) : RuntimeException(message) {

    companion object {
        fun create(message: String): MyException =
            MyException(HttpStatus.INTERNAL_SERVER_ERROR, message)

        fun create(code: MyExceptionCode): MyException =
            MyException(code.httpStatus, code.message)

        fun create(code: MyExceptionCode, message: String): MyException =
            MyException(code.httpStatus, message)
    }
}
