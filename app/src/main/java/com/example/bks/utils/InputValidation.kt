package com.example.bks.utils

object InputValidation {

    private val NAME_REGEX = Regex("^[A-Za-z][A-Za-z .'-]{1,59}$")
    private val EMAIL_REGEX = Regex("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$")
    private val INDIAN_MOBILE_REGEX = Regex("^[6-9]\\d{9}$")

    fun normalizeName(raw: String): String {
        return raw.trim().replace(Regex("\\s+"), " ")
    }

    fun nameError(raw: String): String? {
        val cleaned = normalizeName(raw)
        if (cleaned.length < 2) {
            return "Full name must be at least 2 characters"
        }
        if (cleaned.length > 60) {
            return "Full name cannot exceed 60 characters"
        }
        if (!NAME_REGEX.matches(cleaned)) {
            return "Enter a valid name using letters only (no numbers or symbols)"
        }
        val letterCount = cleaned.count { it.isLetter() }
        if (letterCount < 2) {
            return "Enter a valid full name"
        }
        return null
    }

    fun emailError(raw: String): String? {
        val cleaned = raw.trim().lowercase()
        if (cleaned.isEmpty()) {
            return "Email address is required"
        }
        if (cleaned.contains("..") || cleaned.startsWith(".") || cleaned.endsWith(".")) {
            return "Please enter a valid email address"
        }
        if (!EMAIL_REGEX.matches(cleaned)) {
            return "Enter a valid email (e.g. name@gmail.com)"
        }
        return null
    }

    fun extractIndianMobileDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length == 12 && digits.startsWith("91")) digits.drop(2) else digits
    }

    fun mobileError(raw: String): String? {
        val digits = extractIndianMobileDigits(raw)
        if (!INDIAN_MOBILE_REGEX.matches(digits)) {
            return "Enter a valid 10-digit mobile number starting with 6, 7, 8, or 9"
        }
        if (digits.all { it == digits.first() }) {
            return "Repeated digits like ${digits} are not allowed"
        }
        return null
    }

    fun identifierError(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return "Enter your registered email or 10-digit mobile number"
        }
        return if (trimmed.contains("@")) {
            emailError(trimmed)
        } else {
            mobileError(trimmed)
        }
    }

    fun passwordError(raw: String): String? {
        return if (raw.length < 6) "Password must be at least 6 characters" else null
    }
}
