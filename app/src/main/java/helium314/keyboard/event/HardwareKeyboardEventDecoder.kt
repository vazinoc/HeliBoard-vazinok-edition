/*
 * Copyright (C) 2012 The Android Open Source Project
 * modified
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */

package helium314.keyboard.event

import android.view.KeyCharacterMap
import android.view.KeyEvent
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.common.Constants

/**
 * Hardware keyboard decoder with custom Russian layout.
 */
class HardwareKeyboardEventDecoder(val mDeviceId: Int) : HardwareEventDecoder {

    override fun decodeHardwareKey(keyEvent: KeyEvent): Event {
        return decodeHardwareKey(keyEvent, false)
    }

    fun decodeHardwareKey(keyEvent: KeyEvent, russianLayout: Boolean): Event {

        val keyCode = keyEvent.keyCode
        val metaState = keyEvent.metaState
        val isKeyRepeat = keyEvent.repeatCount != 0

        // Preserve system shortcuts.
        val preserveShortcut =
            keyEvent.isCtrlPressed ||
            keyEvent.isAltPressed ||
            keyEvent.isMetaPressed

        val codePointAndFlags = if (russianLayout && !preserveShortcut) {
            russianCharacter(keyEvent)
                ?: keyEvent.unicodeChar.takeIf { it != 0 }
                ?: Event.NOT_A_CODE_POINT
        } else {
            keyEvent.unicodeChar.takeIf { it != 0 }
                ?: Event.NOT_A_CODE_POINT
        }

        return if (KeyEvent.KEYCODE_DEL == keyCode) {

            Event.createHardwareKeypressEvent(
                Event.NOT_A_CODE_POINT,
                KeyCode.DELETE,
                metaState,
                null,
                isKeyRepeat
            )

        } else if (
            (keyEvent.isPrintingKey && codePointAndFlags != Event.NOT_A_CODE_POINT)
            || KeyEvent.KEYCODE_SPACE == keyCode
            || KeyEvent.KEYCODE_ENTER == keyCode
        ) {

            if (0 != codePointAndFlags and KeyCharacterMap.COMBINING_ACCENT) {

                Event.createDeadEvent(
                    codePointAndFlags and KeyCharacterMap.COMBINING_ACCENT_MASK,
                    keyCode,
                    metaState,
                    null
                )

            } else if (KeyEvent.KEYCODE_ENTER == keyCode) {

                if (keyEvent.isShiftPressed) {
                    Event.createHardwareKeypressEvent(
                        Event.NOT_A_CODE_POINT,
                        KeyCode.SHIFT_ENTER,
                        0,
                        null,
                        isKeyRepeat
                    )
                } else {
                    Event.createHardwareKeypressEvent(
                        Constants.CODE_ENTER,
                        keyCode,
                        metaState,
                        null,
                        isKeyRepeat
                    )
                }

            } else {

                Event.createHardwareKeypressEvent(
                    codePointAndFlags,
                    keyCode,
                    metaState,
                    null,
                    isKeyRepeat
                )
            }

        } else if (isDpadDirection(keyCode)) {

            Event.createHardwareKeypressEvent(
                codePointAndFlags,
                keyCode,
                metaState,
                null,
                isKeyRepeat
            )

        } else {
            Event.notHandledEvent
        }
    }

    private fun russianCharacter(keyEvent: KeyEvent): Int? {

    val keyCode = keyEvent.keyCode
    val shifted = keyEvent.isShiftPressed

    val character = when (keyCode) {

        // Верхний буквенный ряд
        KeyEvent.KEYCODE_Q -> 'й'
        KeyEvent.KEYCODE_W -> 'ц'
        KeyEvent.KEYCODE_E -> 'у'
        KeyEvent.KEYCODE_R -> 'к'
        KeyEvent.KEYCODE_T -> 'е'
        KeyEvent.KEYCODE_Y -> 'н'
        KeyEvent.KEYCODE_U -> 'г'
        KeyEvent.KEYCODE_I -> 'ш'
        KeyEvent.KEYCODE_O -> 'щ'
        KeyEvent.KEYCODE_P -> 'з'

        KeyEvent.KEYCODE_LEFT_BRACKET -> 'х'
        KeyEvent.KEYCODE_RIGHT_BRACKET -> 'ъ'

        // Средний буквенный ряд
        KeyEvent.KEYCODE_A -> 'ф'
        KeyEvent.KEYCODE_S -> 'ы'
        KeyEvent.KEYCODE_D -> 'в'
        KeyEvent.KEYCODE_F -> 'а'
        KeyEvent.KEYCODE_G -> 'п'
        KeyEvent.KEYCODE_H -> 'р'
        KeyEvent.KEYCODE_J -> 'о'
        KeyEvent.KEYCODE_K -> 'л'
        KeyEvent.KEYCODE_L -> 'д'

        KeyEvent.KEYCODE_SEMICOLON -> 'ж'
        KeyEvent.KEYCODE_APOSTROPHE -> 'э'

        // Нижний буквенный ряд
        KeyEvent.KEYCODE_Z -> 'я'
        KeyEvent.KEYCODE_X -> 'ч'
        KeyEvent.KEYCODE_C -> 'с'
        KeyEvent.KEYCODE_V -> 'м'
        KeyEvent.KEYCODE_B -> 'и'
        KeyEvent.KEYCODE_N -> 'т'
        KeyEvent.KEYCODE_M -> 'ь'

        // Русская пунктуация
        KeyEvent.KEYCODE_COMMA -> 'б'
        KeyEvent.KEYCODE_PERIOD -> 'ю'
        KeyEvent.KEYCODE_SLASH -> if (shifted) ',' else '.'

        // Ё
        KeyEvent.KEYCODE_GRAVE -> 'ё'

        // Цифровой ряд — русская раскладка
        KeyEvent.KEYCODE_1 -> if (shifted) '!' else '1'
        KeyEvent.KEYCODE_2 -> if (shifted) '"' else '2'
        KeyEvent.KEYCODE_3 -> if (shifted) '№' else '3'
        KeyEvent.KEYCODE_4 -> if (shifted) ';' else '4'
        KeyEvent.KEYCODE_5 -> if (shifted) '%' else '5'
        KeyEvent.KEYCODE_6 -> if (shifted) ':' else '6'
        KeyEvent.KEYCODE_7 -> if (shifted) '?' else '7'
        KeyEvent.KEYCODE_8 -> if (shifted) '*' else '8'
        KeyEvent.KEYCODE_9 -> if (shifted) '(' else '9'
        KeyEvent.KEYCODE_0 -> if (shifted) ')' else '0'

        // Дополнительные символы
        KeyEvent.KEYCODE_MINUS -> if (shifted) '_' else '-'
        KeyEvent.KEYCODE_EQUALS -> if (shifted) '+' else '='

        KeyEvent.KEYCODE_BACKSLASH -> if (shifted) '/' else '\\'

        else -> return null
    }

    return if (shifted && character.isLetter()) {
        character.uppercaseChar().code
    } else {
        character.code
    }
}

        val keyCode = keyEvent.keyCode
        val shifted = keyEvent.isShiftPressed

        val character = when (keyCode) {

            // Russian letters
            KeyEvent.KEYCODE_Q -> 'й'
            KeyEvent.KEYCODE_W -> 'ц'
            KeyEvent.KEYCODE_E -> 'у'
            KeyEvent.KEYCODE_R -> 'к'
            KeyEvent.KEYCODE_T -> 'е'
            KeyEvent.KEYCODE_Y -> 'н'
            KeyEvent.KEYCODE_U -> 'г'
            KeyEvent.KEYCODE_I -> 'ш'
            KeyEvent.KEYCODE_O -> 'щ'
            KeyEvent.KEYCODE_P -> 'з'

            KeyEvent.KEYCODE_LEFT_BRACKET -> 'х'
            KeyEvent.KEYCODE_RIGHT_BRACKET -> 'ъ'

            KeyEvent.KEYCODE_A -> 'ф'
            KeyEvent.KEYCODE_S -> 'ы'
            KeyEvent.KEYCODE_D -> 'в'
            KeyEvent.KEYCODE_F -> 'а'
            KeyEvent.KEYCODE_G -> 'п'
            KeyEvent.KEYCODE_H -> 'р'
            KeyEvent.KEYCODE_J -> 'о'
            KeyEvent.KEYCODE_K -> 'л'
            KeyEvent.KEYCODE_L -> 'д'

            KeyEvent.KEYCODE_SEMICOLON -> 'ж'
            KeyEvent.KEYCODE_APOSTROPHE -> 'э'

            KeyEvent.KEYCODE_Z -> 'я'
            KeyEvent.KEYCODE_X -> 'ч'
            KeyEvent.KEYCODE_C -> 'с'
            KeyEvent.KEYCODE_V -> 'м'
            KeyEvent.KEYCODE_B -> 'и'
            KeyEvent.KEYCODE_N -> 'т'
            KeyEvent.KEYCODE_M -> 'ь'

            KeyEvent.KEYCODE_COMMA -> 'б'
            KeyEvent.KEYCODE_PERIOD -> 'ю'
            KeyEvent.KEYCODE_SLASH -> if (shifted) ',' else '.'

            KeyEvent.KEYCODE_GRAVE -> 'ё'

            // Shift + number row
            KeyEvent.KEYCODE_1 -> if (shifted) '!' else '1'
            KeyEvent.KEYCODE_2 -> if (shifted) '@' else '2'
            KeyEvent.KEYCODE_3 -> if (shifted) '#' else '3'
            KeyEvent.KEYCODE_4 -> if (shifted) '$' else '4'
            KeyEvent.KEYCODE_5 -> if (shifted) '%' else '5'
            KeyEvent.KEYCODE_6 -> if (shifted) '^' else '6'
            KeyEvent.KEYCODE_7 -> if (shifted) '&' else '7'
            KeyEvent.KEYCODE_8 -> if (shifted) '*' else '8'
            KeyEvent.KEYCODE_9 -> if (shifted) '(' else '9'
            KeyEvent.KEYCODE_0 -> if (shifted) ')' else '0'

            // Other symbols
            KeyEvent.KEYCODE_MINUS -> if (shifted) '_' else '-'
            KeyEvent.KEYCODE_EQUALS -> if (shifted) '+' else '='

            else -> return null
        }

        return if (shifted && character.isLetter()) {
            character.uppercaseChar().code
        } else {
            character.code
        }
    }

    companion object {

        private fun isDpadDirection(keyCode: Int) = when (keyCode) {

            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_DOWN_LEFT,
            KeyEvent.KEYCODE_DPAD_DOWN_RIGHT,
            KeyEvent.KEYCODE_DPAD_UP_RIGHT,
            KeyEvent.KEYCODE_DPAD_UP_LEFT -> true

            else -> false
        }
    }
}
