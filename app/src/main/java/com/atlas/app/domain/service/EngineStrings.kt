package com.atlas.app.domain.service

fun interface EngineStrings {
    fun get(id: Int, vararg args: Any): String
}
