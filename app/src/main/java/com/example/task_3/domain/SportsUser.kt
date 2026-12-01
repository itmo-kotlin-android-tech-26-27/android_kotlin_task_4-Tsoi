package com.example.task_3.domain

enum class UserRole {
    ADMIN,
    COACH,
}

data class SportsUser(val id: Long, val name: String, val role: UserRole) {
    val isAdmin: Boolean
        get() = role == UserRole.ADMIN
}

enum class Rule {
    ACCESS_DENIED,
    INVALID_NAME,
    INVALID_DATE,
    EMPTY_ROSTER,
    STALE_DATA,
}

class RuleViolation(val rule: Rule) : IllegalArgumentException(rule.name)

internal fun validatedName(value: String): String =
    value.trim().also {
        if (it.isBlank() || it.length > MAX_NAME_LENGTH) throw RuleViolation(Rule.INVALID_NAME)
    }

const val MAX_NAME_LENGTH = 100
