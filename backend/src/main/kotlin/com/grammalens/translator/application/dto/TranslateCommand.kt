package com.grammalens.translator.application.dto

data class TranslateCommand(
    val text: String,
    val direction: String,
    val apiKey: String?,
    val model: String?,
    val detailLevel: String?
)
