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
 * Hardware keyboard event decoder with custom Russian layout.
 */
class HardwareKeyboardEventDecoder(val mDeviceId: Int) : HardwareEventDecoder {

    override fun decodeHardwareKey(keyEvent: KeyEvent): Event {
        return decodeHardwareKey(keyEvent, false)
    }

    fun decodeHardwareKey(keyEvent: KeyEvent, russianLayout: Boolean): Event {

        val keyCode = keyEvent.keyCode
        val metaState = keyEvent.metaState
        val isKeyRepeat = keyEvent.repeatCount != 0
        val shifted = keyEvent.isShiftPressed

        val codePointAndFlags = if (russianLayout) {
            russianCharacter(keyCode, shifted)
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

    private fun russianCharacter(keyCode: Int, shifted: Boolean): Int? {

        val character = when (keyCode) {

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
            KeyEvent.KEYCODE_SLASH -> '.'

            KeyEvent.KEYCODE_GRAVE -> 'ё'

            else -> return null
        }

        return if (shifted) {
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
