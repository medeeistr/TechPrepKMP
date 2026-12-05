package com.techprep.kmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform