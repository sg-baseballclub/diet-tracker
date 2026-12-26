package com.example.diettracker.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Room 保存用の日付文字列 (yyyy-MM-dd) */
fun LocalDate.dbString(): String = format(DateTimeFormatter.ISO_LOCAL_DATE)

/** 画面表示用 (例: 12/26(土)) */
fun LocalDate.displayString(): String =
    format(DateTimeFormatter.ofPattern("M/d(E)", Locale.JAPAN))
