package app.adust.campus_care

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
