package dev.jason.gboardpatches.extension.frostedglass;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Rootless reflection adapter for Samsung One UI's {@code View.semSetBlurInfo(SemBlurInfo)} API.
 *
 * <p>Resolves and caches all reflection handles once per process, tolerates Android 15/16+
 * {@code hidden_} method prefixes, and fails closed without ever throwing into IME lifecycle or
 * draw callbacks.
 */
public final class SamsungSemBlurAdapter {
    public static final String TAG = "GboardSamsungBlur";
    public static final int BLUR_MODE_WINDOW = 0;
    public static final int NO_COLOR_CURVE_PRESET = -1;

    public static final String ENGINE_ANDROID_CROSS_WINDOW = "Android Cross-Window";
    public static final String ENGINE_SAMSUNG_SEM_BLUR = "Samsung SemBlurInfo";
    public static final String ENGINE_UNSUPPORTED = "Unsupported";

    private static final String SEM_BLUR_INFO_CLASS = "android.view.SemBlurInfo";
    private static final String SEM_BLUR_INFO_BUILDER_CLASS = "android.view.SemBlurInfo$Builder";
    private static final String SETTING_REDUCE_TRANSPARENCY = "accessibility_reduce_transparency";

    private static final Object PROBE_LOCK = new Object();
    private static volatile ProbeResult cachedProbe;
    private static volatile Boolean samsungDeviceOverrideForTest;

    private SamsungSemBlurAdapter() {
    }

    /** Returns true when running on a Samsung device (case-insensitive manufacturer or brand). */
    public static boolean isSamsungDevice() {
        Boolean override = samsungDeviceOverrideForTest;
        if (override != null) {
            return override.booleanValue();
        }
        return isSamsungIdentity(Build.MANUFACTURER, Build.BRAND);
    }

    static boolean isSamsungIdentity(String manufacturer, String brand) {
        return "samsung".equalsIgnoreCase(manufacturer) || "samsung".equalsIgnoreCase(brand);
    }

    /**
     * Probes Samsung {@code SemBlurInfo} reflection handles once and caches the result for the
     * lifetime of the process.
     */
    public static boolean isSupported() {
        return probeOnce().supported;
    }

    /** Returns true if {@code SemBlurInfo$Builder.setColorCurvePreset(int)} was detected. */
    public static boolean hasColorCurvePreset() {
        ProbeResult probe = probeOnce();
        return probe.supported && probe.setColorCurvePreset != null;
    }

    /** Returns the diagnostic label for the active blur engine in settings. */
    public static String resolveEngineLabel(boolean standardBlurSupported) {
        if (standardBlurSupported) {
            return ENGINE_ANDROID_CROSS_WINDOW;
        }
        if (isSupported()) {
            return ENGINE_SAMSUNG_SEM_BLUR;
        }
        return ENGINE_UNSUPPORTED;
    }

    /**
     * Returns a non-null suppression reason when power save mode or reduce-transparency is enabled,
     * or {@code null} when blur is allowed.
     */
    public static String suppressionReason(Context context) {
        if (context == null) {
            return null;
        }
        try {
            PowerManager powerManager = context.getSystemService(PowerManager.class);
            if (powerManager != null && powerManager.isPowerSaveMode()) {
                return "power_save_mode";
            }
        } catch (Throwable failure) {
            safeLogWarn("Unable to query PowerManager.isPowerSaveMode: " + describeThrowable(failure), null);
        }
        try {
            ContentResolver resolver = context.getContentResolver();
            if (resolver != null) {
                if (Settings.Global.getInt(resolver, SETTING_REDUCE_TRANSPARENCY, 0) == 1) {
                    return "global:" + SETTING_REDUCE_TRANSPARENCY;
                }
                if (Settings.System.getInt(resolver, SETTING_REDUCE_TRANSPARENCY, 0) == 1) {
                    return "system:" + SETTING_REDUCE_TRANSPARENCY;
                }
            }
        } catch (Throwable failure) {
            safeLogWarn("Unable to query " + SETTING_REDUCE_TRANSPARENCY + ": "
                    + describeThrowable(failure), null);
        }
        return null;
    }

    public static boolean shouldSuppressBlur(Context context) {
        return suppressionReason(context) != null;
    }

    /**
     * Applies window-mode Samsung {@code SemBlurInfo} to {@code target} with transparent background
     * tint (so Frosted Glass draws its own opacity/tint layer) and synchronized corner radii.
     */
    public static boolean applyBlur(
            View target,
            int radiusPx,
            float topLeft,
            float topRight,
            float bottomLeft,
            float bottomRight) {
        return applyBlur(
                target,
                radiusPx,
                topLeft,
                topRight,
                bottomLeft,
                bottomRight,
                NO_COLOR_CURVE_PRESET);
    }

    /**
     * Applies window-mode Samsung {@code SemBlurInfo} to {@code target}, optionally invoking
     * {@code setColorCurvePreset(int)} when {@code colorCurvePreset >= 0} and supported.
     */
    public static boolean applyBlur(
            View target,
            int radiusPx,
            float topLeft,
            float topRight,
            float bottomLeft,
            float bottomRight,
            int colorCurvePreset) {
        if (target == null) {
            return false;
        }
        ProbeResult probe = probeOnce();
        if (!probe.supported) {
            return false;
        }
        if (radiusPx <= 0) {
            clearBlur(target);
            return false;
        }
        return applyWithProbe(
                probe, target, radiusPx, topLeft, topRight, bottomLeft, bottomRight, colorCurvePreset);
    }

    /** Clears any native Samsung blur attached to {@code target} via {@code semSetBlurInfo(null)}. */
    public static boolean clearBlur(View target) {
        if (target == null) {
            return false;
        }
        ProbeResult probe = cachedProbe;
        if (probe == null || !probe.supported || probe.semSetBlurInfo == null) {
            return false;
        }
        return clearWithProbe(probe, target);
    }

    static boolean applyWithProbe(
            ProbeResult probe,
            Object target,
            int radiusPx,
            float topLeft,
            float topRight,
            float bottomLeft,
            float bottomRight,
            int colorCurvePreset) {
        if (probe == null || !probe.supported || target == null) {
            return false;
        }
        if (radiusPx <= 0) {
            clearWithProbe(probe, target);
            return false;
        }
        try {
            Object builder = probe.builderCtor.newInstance(BLUR_MODE_WINDOW);
            probe.setRadius.invoke(builder, radiusPx);
            if (probe.setBackgroundColor != null) {
                probe.setBackgroundColor.invoke(builder, Color.TRANSPARENT);
            }
            float tl = sanitizeCorner(topLeft);
            float tr = sanitizeCorner(topRight);
            float bl = sanitizeCorner(bottomLeft);
            float br = sanitizeCorner(bottomRight);
            if (probe.setCornerRadius4 != null) {
                probe.setCornerRadius4.invoke(builder, tl, tr, bl, br);
            } else if (probe.setCornerRadius1 != null) {
                float uniform = Math.max(Math.max(tl, tr), Math.max(bl, br));
                probe.setCornerRadius1.invoke(builder, uniform);
            }
            if (colorCurvePreset >= 0 && probe.setColorCurvePreset != null) {
                try {
                    probe.setColorCurvePreset.invoke(builder, colorCurvePreset);
                } catch (Throwable presetFailure) {
                    safeLogWarn("Optional setColorCurvePreset(" + colorCurvePreset + ") skipped: "
                            + describeThrowable(presetFailure), null);
                }
            }
            Object blurInfo = probe.build.invoke(builder);
            if (blurInfo == null) {
                safeLogWarn("SemBlurInfo.Builder.build() returned null", null);
                return false;
            }
            probe.semSetBlurInfo.invoke(target, blurInfo);
            safeLogDebug("Applied SemBlurInfo on " + target.getClass().getSimpleName()
                    + " radius=" + radiusPx
                    + " corners=[" + tl + "," + tr + "," + bl + "," + br + "]");
            return true;
        } catch (Throwable failure) {
            safeLogWarn("Failed to apply SemBlurInfo: " + describeThrowable(failure), failure);
            if (isPermanentFailure(failure)) {
                markUnsupported("runtime failure: " + describeThrowable(failure));
            }
            return false;
        }
    }

    static boolean clearWithProbe(ProbeResult probe, Object target) {
        if (probe == null || !probe.supported || probe.semSetBlurInfo == null || target == null) {
            return false;
        }
        try {
            probe.semSetBlurInfo.invoke(target, new Object[]{null});
            safeLogDebug("Cleared SemBlurInfo on " + target.getClass().getSimpleName());
            return true;
        } catch (Throwable failure) {
            safeLogWarn("Failed to clear SemBlurInfo: " + describeThrowable(failure), null);
            return false;
        }
    }

    private static ProbeResult probeOnce() {
        ProbeResult existing = cachedProbe;
        if (existing != null) {
            return existing;
        }
        synchronized (PROBE_LOCK) {
            if (cachedProbe != null) {
                return cachedProbe;
            }
            ProbeResult result = performProbe(
                    SEM_BLUR_INFO_CLASS,
                    SEM_BLUR_INFO_BUILDER_CLASS,
                    View.class,
                    isSamsungDevice());
            cachedProbe = result;
            return result;
        }
    }

    static ProbeResult performProbe(
            String blurInfoClassName,
            String builderClassName,
            Class<?> viewClass,
            boolean samsungDevice) {
        if (!samsungDevice) {
            safeLogDebug("Skipping SemBlurInfo probe: non-Samsung device (manufacturer="
                    + Build.MANUFACTURER + ", brand=" + Build.BRAND + ")");
            return ProbeResult.unsupported("non-Samsung device");
        }
        tryEnableHiddenApiAccess();
        try {
            Class<?> blurInfoClass = Class.forName(blurInfoClassName);
            Class<?> builderClass = Class.forName(builderClassName);
            Constructor<?> builderCtor = findConstructor(builderClass, int.class);
            if (builderCtor == null) {
                String reason = "Missing SemBlurInfo$Builder(int) constructor";
                safeLogWarn("SemBlurInfo probe failed: " + reason, null);
                return ProbeResult.unsupported(reason);
            }
            Method setRadius = findMethodWithHiddenFallback(builderClass, "setRadius", int.class);
            Method build = findMethodWithHiddenFallback(builderClass, "build");
            Method semSetBlurInfo = findMethodWithHiddenFallback(
                    viewClass, "semSetBlurInfo", blurInfoClass);
            if (setRadius == null || build == null || semSetBlurInfo == null) {
                String reason = "Missing required methods (setRadius=" + (setRadius != null)
                        + ", build=" + (build != null)
                        + ", semSetBlurInfo=" + (semSetBlurInfo != null) + ")";
                safeLogWarn("SemBlurInfo probe failed: " + reason, null);
                return ProbeResult.unsupported(reason);
            }
            Method setBackgroundColor = findMethodWithHiddenFallback(
                    builderClass, "setBackgroundColor", int.class);
            Method setCornerRadius4 = findMethodWithHiddenFallback(
                    builderClass,
                    "setBackgroundCornerRadius",
                    float.class, float.class, float.class, float.class);
            Method setCornerRadius1 = setCornerRadius4 == null
                    ? findMethodWithHiddenFallback(builderClass, "setBackgroundCornerRadius", float.class)
                    : null;
            Method setColorCurvePreset = findMethodWithHiddenFallback(
                    builderClass, "setColorCurvePreset", int.class);

            ProbeResult result = new ProbeResult(
                    true,
                    builderCtor,
                    setRadius,
                    setBackgroundColor,
                    setCornerRadius4,
                    setCornerRadius1,
                    setColorCurvePreset,
                    build,
                    semSetBlurInfo,
                    null);
            safeLogDebug("SemBlurInfo probe succeeded: " + result.describeSignatures());
            return result;
        } catch (Throwable failure) {
            String reason = describeThrowable(failure);
            safeLogWarn("SemBlurInfo probe failed: " + reason, null);
            return ProbeResult.unsupported(reason);
        }
    }

    private static void tryEnableHiddenApiAccess() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return;
        }
        try {
            HiddenApiBypass.addHiddenApiExemptions(
                    "Landroid/view/SemBlurInfo;",
                    "Landroid/view/View;");
        } catch (Throwable ignored) {
            // Standard reflection still proceeds when HiddenApiBypass is unavailable (e.g. host JVM).
        }
    }

    private static Constructor<?> findConstructor(Class<?> type, Class<?>... parameterTypes) {
        try {
            Constructor<?> ctor = type.getConstructor(parameterTypes);
            ctor.setAccessible(true);
            return ctor;
        } catch (Throwable ignored) {
            // Fall through to declared constructor lookup.
        }
        try {
            Constructor<?> ctor = type.getDeclaredConstructor(parameterTypes);
            ctor.setAccessible(true);
            return ctor;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findMethodWithHiddenFallback(
            Class<?> type, String baseName, Class<?>... parameterTypes) {
        Method direct = findMethod(type, baseName, parameterTypes);
        if (direct != null) {
            return direct;
        }
        return findMethod(type, "hidden_" + baseName, parameterTypes);
    }

    private static Method findMethod(
            Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            Method method = type.getMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            // Fall through to declared method lookup across hierarchy.
        }
        Class<?> current = type;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (Throwable ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static float sanitizeCorner(float value) {
        return Float.isFinite(value) && value > 0f ? value : 0f;
    }

    private static boolean isPermanentFailure(Throwable failure) {
        Throwable root = failure instanceof InvocationTargetException ite && ite.getCause() != null
                ? ite.getCause()
                : failure;
        return root instanceof SecurityException
                || root instanceof LinkageError
                || root instanceof IllegalAccessException
                || root instanceof NoSuchMethodException;
    }

    private static void markUnsupported(String reason) {
        synchronized (PROBE_LOCK) {
            cachedProbe = ProbeResult.unsupported(reason);
        }
    }

    private static String describeThrowable(Throwable failure) {
        if (failure == null) {
            return "unknown";
        }
        Throwable root = failure instanceof InvocationTargetException ite && ite.getCause() != null
                ? ite.getCause()
                : failure;
        String message = root.getMessage();
        return message == null || message.isEmpty()
                ? root.getClass().getSimpleName()
                : root.getClass().getSimpleName() + ": " + message;
    }

    private static void safeLogDebug(String message) {
        try {
            Log.d(TAG, message);
        } catch (Throwable ignored) {
            // Host unit tests without Android Log stubs must not fail on logging.
        }
    }

    private static void safeLogWarn(String message, Throwable throwable) {
        try {
            if (throwable != null) {
                Log.w(TAG, message, throwable);
            } else {
                Log.w(TAG, message);
            }
        } catch (Throwable ignored) {
            // Host unit tests without Android Log stubs must not fail on logging.
        }
    }

    /** Test-only hook to override cached probe and Samsung identity cleanly between unit tests. */
    static void setProbeForTest(Boolean samsungOverride, ProbeResult probeOverride) {
        synchronized (PROBE_LOCK) {
            samsungDeviceOverrideForTest = samsungOverride;
            cachedProbe = probeOverride;
        }
    }

    static void resetForTest() {
        setProbeForTest(null, null);
    }

    static final class ProbeResult {
        final boolean supported;
        final Constructor<?> builderCtor;
        final Method setRadius;
        final Method setBackgroundColor;
        final Method setCornerRadius4;
        final Method setCornerRadius1;
        final Method setColorCurvePreset;
        final Method build;
        final Method semSetBlurInfo;
        final String failureReason;

        ProbeResult(
                boolean supported,
                Constructor<?> builderCtor,
                Method setRadius,
                Method setBackgroundColor,
                Method setCornerRadius4,
                Method setCornerRadius1,
                Method setColorCurvePreset,
                Method build,
                Method semSetBlurInfo,
                String failureReason) {
            this.supported = supported;
            this.builderCtor = builderCtor;
            this.setRadius = setRadius;
            this.setBackgroundColor = setBackgroundColor;
            this.setCornerRadius4 = setCornerRadius4;
            this.setCornerRadius1 = setCornerRadius1;
            this.setColorCurvePreset = setColorCurvePreset;
            this.build = build;
            this.semSetBlurInfo = semSetBlurInfo;
            this.failureReason = failureReason;
        }

        static ProbeResult unsupported(String reason) {
            return new ProbeResult(false, null, null, null, null, null, null, null, null, reason);
        }

        String describeSignatures() {
            if (!supported) {
                return "unsupported(" + failureReason + ")";
            }
            String cornerSig = setCornerRadius4 != null
                    ? setCornerRadius4.getName() + "(4f)"
                    : setCornerRadius1 != null
                            ? setCornerRadius1.getName() + "(1f)"
                            : "none";
            return "ctor=" + builderCtor.getDeclaringClass().getSimpleName() + "(int)"
                    + ", setRadius=" + setRadius.getName() + "(int)"
                    + ", setBackgroundColor="
                    + (setBackgroundColor != null ? setBackgroundColor.getName() + "(int)" : "none")
                    + ", cornerRadius=" + cornerSig
                    + ", colorCurvePreset="
                    + (setColorCurvePreset != null ? setColorCurvePreset.getName() + "(int)" : "none")
                    + ", build=" + build.getName() + "()"
                    + ", apply=" + semSetBlurInfo.getName() + "(SemBlurInfo)";
        }
    }
}
