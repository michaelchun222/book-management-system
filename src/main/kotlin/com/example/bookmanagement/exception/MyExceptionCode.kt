package com.example.bookmanagement.exception

import org.springframework.http.HttpStatus

enum class MyExceptionCode(val httpStatus: HttpStatus, val message: String) {
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "内部サーバーエラーが発生しました"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "リソースが見つかりません"),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "リクエストが無効です"),
    INVALID_STATUS_TRANSITION(HttpStatus.UNPROCESSABLE_ENTITY, "無効なステータス遷移です"),
}
