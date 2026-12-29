package com.example.contactapp.utils

data class ValidationResult(
    val fullNameError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null
) {
    val isValid: Boolean
        get() = fullNameError == null && phoneError == null && emailError == null
}

object ContactValidator {
    private val PHONE_ALLOWED_CHARS = Regex("^[0-9+\\-\\s()]+$")
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validate(fullName: String, phoneNumber: String, email: String): ValidationResult {
        val trimmedName = fullName.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedEmail = email.trim()

        val nameError = when {
            trimmedName.isEmpty() -> "Full name is required."
            else -> null
        }

        val digitCount = trimmedPhone.count { it.isDigit() }
        val phoneError = when {
            trimmedPhone.isEmpty() -> "Phone number is required."
            !PHONE_ALLOWED_CHARS.matches(trimmedPhone) -> "Phone contains invalid characters."
            digitCount !in 7..15 -> "Phone must contain 7 to 15 digits."
            else -> null
        }

        val emailError = when {
            trimmedEmail.isNotEmpty() && !EMAIL_REGEX.matches(trimmedEmail) ->
                "Please enter a valid email address."
            else -> null
        }

        return ValidationResult(
            fullNameError = nameError,
            phoneError = phoneError,
            emailError = emailError
        )
    }

    fun normalizePhoneForDuplicateCheck(phone: String): String {
        return phone.filter { it.isDigit() || it == '+' }
    }
}
