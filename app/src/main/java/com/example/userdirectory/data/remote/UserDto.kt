package com.example.userdirectory.data.remote

import com.example.userdirectory.domain.User

// Bentuk data sesuai respons JSON dari /users
data class UserDto(
    val id: Int,
    val name: String?,
    val email: String?,
    val phone: String?,
    val website: String?,
    val company: CompanyDto?,
    val address: AddressDto?,
)

data class CompanyDto(val name: String?)

data class AddressDto(val city: String?)

fun UserDto.toDomain() = User(
    id = id,
    name = name.orEmpty(),
    email = email.orEmpty(),
    phone = phone.orEmpty(),
    website = website.orEmpty(),
    company = company?.name.orEmpty(),
    city = address?.city.orEmpty(),
)
