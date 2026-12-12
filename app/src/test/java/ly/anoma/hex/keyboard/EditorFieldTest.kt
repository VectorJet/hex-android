package ly.anoma.hex.keyboard

import android.text.InputType.TYPE_CLASS_NUMBER
import android.text.InputType.TYPE_CLASS_TEXT
import android.text.InputType.TYPE_NULL
import android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
import android.text.InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE
import android.text.InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
import android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
import android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
import android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
import android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
import android.text.InputType.TYPE_TEXT_VARIATION_NORMAL
import android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
import android.text.InputType.TYPE_TEXT_VARIATION_URI
import android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
import android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
import org.junit.Assert.assertEquals
import org.junit.Test

class EditorFieldTest {
    private fun field(inputType: Int, imeOptions: Int = 0) = EditorField.of(inputType, imeOptions)

    @Test fun anOrdinaryFieldSuggestsCorrectsAndLearns() {
        assertEquals(EditorField(secure = false, suggests = true, corrects = true, learns = true, keyEvents = false),
            field(TYPE_CLASS_TEXT or TYPE_TEXT_FLAG_CAP_SENTENCES or TYPE_TEXT_FLAG_MULTI_LINE or TYPE_TEXT_FLAG_AUTO_CORRECT))
    }
    @Test fun flagsThatOnlyAskForLessKeepTheStrip() {
        // The app adds its own completions: the keyboard's stay (Gboard, FUTO).
        assertEquals(true, field(TYPE_CLASS_TEXT or TYPE_TEXT_FLAG_AUTO_COMPLETE).suggests)
        assertEquals(true, field(TYPE_CLASS_TEXT or TYPE_TEXT_FLAG_AUTO_COMPLETE).corrects)
        // Incognito: suggestions and corrections as usual, nothing remembered.
        val incognito = field(TYPE_CLASS_TEXT, IME_FLAG_NO_PERSONALIZED_LEARNING)
        assertEquals(listOf(true, true, false), listOf(incognito.suggests, incognito.corrects, incognito.learns))
        // No suggestions: the strip stays, nothing changes by itself unless the field also asks for autocorrect.
        val quiet = field(TYPE_CLASS_TEXT or TYPE_TEXT_FLAG_NO_SUGGESTIONS)
        assertEquals(listOf(true, false), listOf(quiet.suggests, quiet.corrects))
        assertEquals(true, field(TYPE_CLASS_TEXT or TYPE_TEXT_FLAG_NO_SUGGESTIONS or TYPE_TEXT_FLAG_AUTO_CORRECT).corrects)
    }
    @Test fun passwordsAndAddressesTypeLiterally() {
        for (type in listOf(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_PASSWORD, TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                TYPE_CLASS_NUMBER or TYPE_NUMBER_VARIATION_PASSWORD)) {
            val f = field(type)
            assertEquals(listOf(true, false, false, false), listOf(f.secure, f.suggests, f.corrects, f.learns))
        }
        for (type in listOf(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_URI, TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_EMAIL_ADDRESS)) {
            val f = field(type)
            assertEquals(listOf(false, false, false), listOf(f.secure, f.suggests, f.corrects))
        }
    }
    @Test fun terminalsGetKeyEvents() {
        // Termux and Termux:X11 by default.
        assertEquals(EditorField(secure = false, suggests = false, corrects = false, learns = false, keyEvents = true), field(TYPE_NULL))
        // Termux's "enforce char based input": a visible-password variation with no text class.
        assertEquals(true, field(TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or TYPE_TEXT_FLAG_NO_SUGGESTIONS).keyEvents)
        assertEquals(false, field(TYPE_CLASS_TEXT or TYPE_TEXT_VARIATION_NORMAL).keyEvents)
        assertEquals(false, field(TYPE_CLASS_NUMBER).keyEvents)
    }
}
