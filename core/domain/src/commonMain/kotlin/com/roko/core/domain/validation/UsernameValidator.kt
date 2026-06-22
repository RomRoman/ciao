package com.roko.core.domain.validation

object UsernameValidator {

    private const val MIN_LENGTH = 3
    private const val MAX_LENGTH = 20

    fun validate(username: String): Boolean {
        return username.length in MIN_LENGTH..MAX_LENGTH
    }

}