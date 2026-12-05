package dev.jason.gboardpatches.extension.spacebargesture;

import android.app.Dialog;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsReflectionHandles;

/**
 * Samsung Keyboard-style Shift behavior for auto-capitalization:
 *
 * <ul>
 *   <li>When auto-capitalization has Shift active (e.g. start of sentence), a single Shift tap
 *       promotes directly to <b>Caps Lock</b> instead of dropping to lowercase.</li>
 *   <li>A single Shift tap while in Caps Lock still turns Caps Lock off (lowercase).</li>
 *   <li>Mid-sentence (lowercase), single tap = temporary Shift, double tap = Caps Lock,
 *       and a slow second tap turns manual Shift off as usual.</li>
 * </ul>
 */
public final class GboardSamsungAutoCapShiftRuntime {
    private static final String TAG = "OneGlassShift";
    private static final int BEFORE_CURSOR_SAMPLE_LEN = 16;

    private static final Object LOCK = new Object();
    private static boolean shiftToggledAtAutoCap;
    private static String lastCursorSignature;

    private GboardSamsungAutoCapShiftRuntime() {
    }

    /**
     * Inspects an incoming Gboard event and, when Shift is tapped once while auto-capitalization
     * is active, rewrites the event in-place to trigger Caps Lock.
     */
    public static void maybePromoteAutoCapShiftToCapsLock(
            InputMethodService service,
            Object event,
            Object metadata,
            String actionTypeName,
            int selectedCode,
            GboardLongPressQuickActionsReflectionHandles handles) {
        if (service == null || event == null || handles == null || actionTypeName == null) {
            return;
        }
        try {
            if (isShiftKeyCode(selectedCode)) {
                if ("DOUBLE_TAP".equals(actionTypeName) || "LONG_PRESS".equals(actionTypeName)) {
                    synchronized (LOCK) {
                        shiftToggledAtAutoCap = true;
                        lastCursorSignature = computeCursorSignature(service);
                    }
                    return;
                }
                if (!"PRESS".equals(actionTypeName)) {
                    return;
                }
                handleShiftPress(service, event, metadata, handles);
                return;
            }
            if (isCapsLockKeyCode(selectedCode)) {
                if ("PRESS".equals(actionTypeName)) {
                    synchronized (LOCK) {
                        shiftToggledAtAutoCap = true;
                        lastCursorSignature = computeCursorSignature(service);
                    }
                }
                return;
            }
            if ("PRESS".equals(actionTypeName) || "LONG_PRESS".equals(actionTypeName)) {
                resetSession();
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Auto-cap shift promotion failed: " + failure.getClass().getSimpleName());
        }
    }

    private static void handleShiftPress(
            InputMethodService service,
            Object event,
            Object metadata,
            GboardLongPressQuickActionsReflectionHandles handles) throws Throwable {
        boolean autoCapCursor = isAutoCapCursor(service);
        String signature = computeCursorSignature(service);
        boolean uppercaseVisible = autoCapCursor && isKeyboardShowingUppercase(service);

        boolean shouldPromote;
        synchronized (LOCK) {
            shouldPromote = shouldPromoteLocked(autoCapCursor, uppercaseVisible, signature);
        }
        if (!shouldPromote) {
            return;
        }

        Object[] doubleTapEntries = handles.findActionEntriesByName(metadata, "DOUBLE_TAP");
        int doubleTapCode = (doubleTapEntries != null && doubleTapEntries.length > 0)
                ? handles.extractEntryCode(doubleTapEntries[0])
                : 0;
        boolean promoted;
        String strategy;
        if (doubleTapEntries != null
                && doubleTapCode != 0
                && !isShiftKeyCode(doubleTapCode)) {
            promoted = handles.rewriteEventActionAndEntries(event, "DOUBLE_TAP", doubleTapEntries);
            strategy = "DOUBLE_TAP(code=" + doubleTapCode + ")";
        } else {
            promoted = handles.rewriteEventKeycode(event, KeyEvent.KEYCODE_CAPS_LOCK);
            strategy = "PRESS(KEYCODE_CAPS_LOCK)";
        }
        Log.d(TAG, "Auto-cap Shift single-tap -> Caps Lock promoted=" + promoted
                + " via " + strategy);
    }

    static boolean shouldPromoteLocked(
            boolean autoCapCursor,
            boolean keyboardUppercase,
            String cursorSignature) {
        if (!autoCapCursor) {
            shiftToggledAtAutoCap = false;
            lastCursorSignature = null;
            return false;
        }
        if (cursorSignature == null || !cursorSignature.equals(lastCursorSignature)) {
            shiftToggledAtAutoCap = false;
            lastCursorSignature = cursorSignature;
        }
        if (shiftToggledAtAutoCap || !keyboardUppercase) {
            return false;
        }
        shiftToggledAtAutoCap = true;
        lastCursorSignature = cursorSignature;
        return true;
    }

    static boolean isShiftKeyCode(int code) {
        return code == KeyEvent.KEYCODE_SHIFT_LEFT || code == KeyEvent.KEYCODE_SHIFT_RIGHT;
    }

    static boolean isCapsLockKeyCode(int code) {
        return code == KeyEvent.KEYCODE_CAPS_LOCK;
    }

    static void resetSession() {
        synchronized (LOCK) {
            shiftToggledAtAutoCap = false;
            lastCursorSignature = null;
        }
    }

    private static boolean isAutoCapCursor(InputMethodService service) {
        EditorInfo editor = service.getCurrentInputEditorInfo();
        InputConnection connection = service.getCurrentInputConnection();
        if (editor == null || connection == null) {
            return false;
        }
        if ((editor.inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        return connection.getCursorCapsMode(editor.inputType) != 0;
    }

    private static String computeCursorSignature(InputMethodService service) {
        EditorInfo editor = service.getCurrentInputEditorInfo();
        InputConnection connection = service.getCurrentInputConnection();
        if (editor == null || connection == null) {
            return null;
        }
        CharSequence before = connection.getTextBeforeCursor(BEFORE_CURSOR_SAMPLE_LEN, 0);
        return editor.fieldId + ":" + editor.inputType + ":" + (before == null ? "" : before.toString());
    }

    private static boolean isKeyboardShowingUppercase(InputMethodService service) {
        Dialog dialog = service.getWindow();
        Window window = dialog == null ? null : dialog.getWindow();
        View decor = window == null ? null : window.getDecorView();
        if (decor == null) {
            return false;
        }
        Boolean found = findFirstVisibleLetterCase(decor, false);
        return Boolean.TRUE.equals(found);
    }

    private static Boolean findFirstVisibleLetterCase(View view, boolean insideSoftKey) {
        if (view == null || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        boolean isSoftKey = insideSoftKey;
        if (!isSoftKey) {
            String name = view.getClass().getSimpleName();
            if (name != null && name.contains("SoftKeyView")) {
                isSoftKey = true;
            }
        }
        if (isSoftKey && view instanceof TextView textView) {
            CharSequence text = textView.getText();
            if (text != null && text.length() == 1) {
                char ch = text.charAt(0);
                if (Character.isLetter(ch)) {
                    return Character.isUpperCase(ch);
                }
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                Boolean result = findFirstVisibleLetterCase(group.getChildAt(i), isSoftKey);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
