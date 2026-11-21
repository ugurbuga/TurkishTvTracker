package com.ugurbuga.turkishtvtracker

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform