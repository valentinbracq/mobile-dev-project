package com.example.seriestrack.ui.components

import androidx.annotation.StringRes
import com.example.seriestrack.R
import com.example.seriestrack.data.repository.ShowNotFoundException
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException

// Type d'erreur, associé au message à afficher
enum class ErrorKind(@StringRes val messageRes: Int) {
    Network(R.string.error_network),
    Server(R.string.error_server),
    NotFound(R.string.error_not_found),
    Unknown(R.string.error_unknown),
}

fun Throwable.toErrorKind(): ErrorKind = when (this) {
    is ShowNotFoundException -> ErrorKind.NotFound
    is HttpException -> if (code() == 404) ErrorKind.NotFound else ErrorKind.Server
    is JsonParseException -> ErrorKind.Server
    is IOException -> ErrorKind.Network
    else -> ErrorKind.Unknown
}
