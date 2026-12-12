package ly.anoma.hex.keyboard

import android.text.InputType
import android.view.inputmethod.EditorInfo

/** What a field lets the keyboard do, read from its EditorInfo, as Gboard and FUTO (LatinIME's InputAttributes) read it.
 * A password hides the strip; an address or a filter types literally. Flags that only ask for less do not turn the
 * strip off: TYPE_TEXT_FLAG_NO_SUGGESTIONS keeps suggestions but stops automatic changes unless the field also asks
 * for TYPE_TEXT_FLAG_AUTO_CORRECT, TYPE_TEXT_FLAG_AUTO_COMPLETE only lets the app add its own completions, and
 * IME_FLAG_NO_PERSONALIZED_LEARNING only stops learning from what is typed there. */
internal data class EditorField(
    val secure: Boolean,
    /** Words are tracked here: the strip, next words and swipe typing. */
    val suggests: Boolean,
    /** Automatic changes are allowed: autocorrect, tap correction and double-space period. */
    val corrects: Boolean,
    /** Turned-down autocorrections may be remembered. */
    val learns: Boolean,
    /** No text class (TYPE_NULL, or Termux's class-less visible-password hack): a terminal or a view that reads
     * hardware keys. Delete and enter reach it as key events, as LatinIME's send-key-events mode. */
    val keyEvents: Boolean,
) {
    companion object {
        fun of(inputType: Int, imeOptions: Int): EditorField {
            val kind = inputType and InputType.TYPE_MASK_CLASS
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            val secure = when (kind) {
                InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                else -> false
            }
            val suggests = kind == InputType.TYPE_CLASS_TEXT && !secure && variation != InputType.TYPE_TEXT_VARIATION_URI &&
                variation != InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS && variation != InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS &&
                variation != InputType.TYPE_TEXT_VARIATION_FILTER
            val corrects = suggests && (inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS == 0 ||
                inputType and InputType.TYPE_TEXT_FLAG_AUTO_CORRECT != 0)
            val learns = suggests && imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING == 0
            return EditorField(secure, suggests, corrects, learns, keyEvents = kind == 0)
        }
    }
}
