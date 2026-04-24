package com.tvreddit.app.core

class UserAgentFactory(
    packageName: String,
    versionName: String,
    contact: String,
) {
    val value: String = buildString {
        append("android:")
        append(packageName)
        append(":v")
        append(versionName)
        append(" (by /")
        append(contact.trim().removePrefix("/").removePrefix("u/").let { "u/$it" })
        append(")")
    }
}

