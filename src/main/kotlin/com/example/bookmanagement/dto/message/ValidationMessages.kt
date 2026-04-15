package com.example.bookmanagement.dto.message

object ValidationMessages {
    const val NAME_NOT_BLANK = "名前は空白にできません"
    const val BIRTH_DATE_NOT_NULL = "生年月日は必須です"
    const val BIRTH_DATE_PAST = "生年月日は過去の日付である必要があります"

    const val TITLE_NOT_BLANK = "タイトルは空白にできません"
    const val PRICE_NOT_NULL = "価格は必須です"
    const val PRICE_MIN = "価格は0以上である必要があります"
    const val AUTHOR_IDS_NOT_EMPTY = "著者は少なくとも1人必要です"
    const val PUBLICATION_STATUS_NOT_NULL = "出版ステータスは必須です"
}
