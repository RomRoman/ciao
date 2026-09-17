package com.roko.core.domain.util


class DataErrorException(
    val error: DataError
): Exception()