package dev.jason.gboardpatches.extension.spacebargesture;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public final class GboardSamsungAutoCapShiftRuntimeTest {

    @Before
    public void setUp() {
        GboardSamsungAutoCapShiftRuntime.resetSession();
    }

    @Test
    public void autoCapFirstTapPromotesAndSecondTapAtSameCursorTurnsCapsLockOff() {
        // 1. Start of sentence (auto-cap active, keyboard showing uppercase): 1st tap -> Caps Lock
        assertTrue(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, true, "1:16385:"));

        // 2. While still at same cursor (now in Caps Lock): 2nd tap -> let Gboard turn Caps Lock off
        assertFalse(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, true, "1:16385:"));

        // 3. Now lowercase at same cursor: 3rd tap -> normal manual Shift (do not force Caps Lock)
        assertFalse(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, false, "1:16385:"));
    }

    @Test
    public void midSentenceAndAutoCapDisabledNeverPromote() {
        // Mid-sentence (getCursorCapsMode == 0): single tap = Shift, double tap = Caps Lock
        assertFalse(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(false, false, "1:16385:merhaba "));
        assertFalse(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(false, true, "1:16385:merhaba "));

        // Sentence start, but Gboard's own Auto-Cap setting is OFF (keyboard shows lowercase)
        assertFalse(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, false, "1:16385:"));
    }

    @Test
    public void newSentenceOrSessionResetAllowsPromotionAgain() {
        assertTrue(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, true, "1:16385:"));
        assertFalse(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, true, "1:16385:"));

        // After typing a sentence and ". ", cursor signature changes -> auto-cap active again
        assertTrue(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, true, "1:16385:Merhaba. "));

        // Explicit non-shift key reset also re-arms
        GboardSamsungAutoCapShiftRuntime.resetSession();
        assertTrue(GboardSamsungAutoCapShiftRuntime.shouldPromoteLocked(true, true, "1:16385:Merhaba. "));
    }
}
