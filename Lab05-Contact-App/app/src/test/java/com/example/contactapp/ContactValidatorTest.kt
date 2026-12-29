package com.example.contactapp

import com.example.contactapp.data.entity.Contact
import com.example.contactapp.utils.ContactValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactValidatorTest {

    @Test
    fun validContactWithLeadingZeroPhone_passes() {
        val result = ContactValidator.validate(
            fullName = "Alex Nguyen",
            phoneNumber = "0901234567",
            email = "alex@example.com"
        )
        assertTrue(result.isValid)
        assertNull(result.fullNameError)
        assertNull(result.phoneError)
        assertNull(result.emailError)
    }

    @Test
    fun emptyOrBlankName_failsValidation() {
        val result = ContactValidator.validate(
            fullName = "   ",
            phoneNumber = "0901234567",
            email = ""
        )
        assertFalse(result.isValid)
        assertNotNull(result.fullNameError)
        assertNull(result.phoneError)
        assertNull(result.emailError)
    }

    @Test
    fun invalidOrShortPhone_failsValidation() {
        val tooShort = ContactValidator.validate("Anna Tran", "12345", "")
        assertFalse(tooShort.isValid)
        assertNotNull(tooShort.phoneError)

        val badChars = ContactValidator.validate("Anna Tran", "090abc1234", "")
        assertFalse(badChars.isValid)
        assertNotNull(badChars.phoneError)
    }

    @Test
    fun optionalEmail_allowsBlankAndRejectsInvalid() {
        val blank = ContactValidator.validate("David Le", "+84 90 111 0103", "")
        assertTrue(blank.isValid)

        val invalid = ContactValidator.validate("David Le", "0901110103", "not-an-email")
        assertFalse(invalid.isValid)
        assertNotNull(invalid.emailError)
    }

    @Test
    fun normalizePhoneForDuplicateCheck_stripsFormattingAndKeepsLeadingZero() {
        assertEquals(
            "0901234567",
            ContactValidator.normalizePhoneForDuplicateCheck("090-123 4567")
        )
        assertEquals(
            "+84901234567",
            ContactValidator.normalizePhoneForDuplicateCheck("+84 (90) 123-4567")
        )
    }

    @Test
    fun contactInitials_formatsProperly() {
        assertEquals("AN", Contact(fullName = "Alex Nguyen", phoneNumber = "0901110101").initials)
        assertEquals("DA", Contact(fullName = "David", phoneNumber = "0901110102").initials)
        assertEquals("?", Contact(fullName = "   ", phoneNumber = "0901110103").initials)
    }
}
