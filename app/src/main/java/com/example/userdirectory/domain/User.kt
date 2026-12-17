package com.example.userdirectory.domain

/** Model yang dipakai UI. Tidak tahu apa-apa soal JSON atau Retrofit. */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val website: String,
    val company: String,
    val city: String,
)
