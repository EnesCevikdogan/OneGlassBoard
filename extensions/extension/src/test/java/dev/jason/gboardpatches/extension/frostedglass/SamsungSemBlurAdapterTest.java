package dev.jason.gboardpatches.extension.frostedglass;

import static org.junit.Assert.*;

import android.graphics.Color;

import org.junit.After;
import org.junit.Test;

public final class SamsungSemBlurAdapterTest {

    @After
    public void tearDown() {
        SamsungSemBlurAdapter.resetForTest();
    }

    @Test
    public void detectsSamsungManufacturerAndBrandCaseInsensitively() {
        assertTrue(SamsungSemBlurAdapter.isSamsungIdentity("samsung", "generic"));
        assertTrue(SamsungSemBlurAdapter.isSamsungIdentity("SAMSUNG", "unknown"));
        assertTrue(SamsungSemBlurAdapter.isSamsungIdentity("unknown", "Samsung"));
        assertFalse(SamsungSemBlurAdapter.isSamsungIdentity("Google", "google"));
        assertFalse(SamsungSemBlurAdapter.isSamsungIdentity("Xiaomi", "Redmi"));
        assertFalse(SamsungSemBlurAdapter.isSamsungIdentity(null, null));
    }

    @Test
    public void standardReflectionProbeAndApplySetTransparentAndFourCornerRadii() {
        SamsungSemBlurAdapter.ProbeResult probe = SamsungSemBlurAdapter.performProbe(
                FakeSemBlurInfo.class.getName(),
                FakeSemBlurInfo.Builder.class.getName(),
                FakeStandardView.class,
                true);
        assertTrue(probe.supported);
        assertNotNull(probe.setCornerRadius4);
        assertNull(probe.setCornerRadius1);
        assertNotNull(probe.setColorCurvePreset);

        FakeStandardView view = new FakeStandardView();
        assertTrue(SamsungSemBlurAdapter.applyWithProbe(
                probe, view, 48, 24f, 24f, 0f, 0f, SamsungSemBlurAdapter.NO_COLOR_CURVE_PRESET));

        assertNotNull(view.applied);
        assertEquals(SamsungSemBlurAdapter.BLUR_MODE_WINDOW, view.applied.mode);
        assertEquals(48, view.applied.radius);
        assertEquals(Color.TRANSPARENT, view.applied.bgColor);
        assertEquals(24f, view.applied.tl, 0f);
        assertEquals(24f, view.applied.tr, 0f);
        assertEquals(0f, view.applied.bl, 0f);
        assertEquals(0f, view.applied.br, 0f);
        assertEquals(-1, view.applied.colorCurvePreset);

        // Radius 0 clears native blur via semSetBlurInfo(null).
        assertFalse(SamsungSemBlurAdapter.applyWithProbe(
                probe, view, 0, 24f, 24f, 0f, 0f, SamsungSemBlurAdapter.NO_COLOR_CURVE_PRESET));
        assertNull(view.applied);
        assertEquals(2, view.applyCalls);
    }

    @Test
    public void hiddenPrefixedMethodsAndSingleCornerFallbackWorkOnAndroid15Plus() {
        SamsungSemBlurAdapter.ProbeResult probe = SamsungSemBlurAdapter.performProbe(
                FakeHiddenBlurInfo.class.getName(),
                FakeHiddenBlurInfo.Builder.class.getName(),
                FakeHiddenView.class,
                true);
        assertTrue(probe.supported);
        assertEquals("hidden_setRadius", probe.setRadius.getName());
        assertEquals("hidden_setBackgroundColor", probe.setBackgroundColor.getName());
        assertNull(probe.setCornerRadius4);
        assertNotNull(probe.setCornerRadius1);
        assertEquals("hidden_setBackgroundCornerRadius", probe.setCornerRadius1.getName());
        assertNull(probe.setColorCurvePreset);
        assertEquals("hidden_build", probe.build.getName());
        assertEquals("hidden_semSetBlurInfo", probe.semSetBlurInfo.getName());

        FakeHiddenView view = new FakeHiddenView();
        assertTrue(SamsungSemBlurAdapter.applyWithProbe(
                probe, view, 64, 32f, 32f, 0f, 0f, 130));
        assertNotNull(view.applied);
        assertEquals(64, view.applied.radius);
        assertEquals(Color.TRANSPARENT, view.applied.bgColor);
        assertEquals(32f, view.applied.uniformCorner, 0f);

        assertTrue(SamsungSemBlurAdapter.clearWithProbe(probe, view));
        assertNull(view.applied);
    }

    @Test
    public void nonSamsungOrMissingClassProbeFailsClosedWithoutThrowing() {
        SamsungSemBlurAdapter.ProbeResult nonSamsung = SamsungSemBlurAdapter.performProbe(
                FakeSemBlurInfo.class.getName(),
                FakeSemBlurInfo.Builder.class.getName(),
                FakeStandardView.class,
                false);
        assertFalse(nonSamsung.supported);

        SamsungSemBlurAdapter.ProbeResult missingClass = SamsungSemBlurAdapter.performProbe(
                "android.view.DoesNotExistSemBlurInfo",
                "android.view.DoesNotExistSemBlurInfo$Builder",
                FakeStandardView.class,
                true);
        assertFalse(missingClass.supported);
    }

    @Test
    public void engineLabelFollowsPriorityOrder() {
        SamsungSemBlurAdapter.ProbeResult supportedProbe = SamsungSemBlurAdapter.performProbe(
                FakeSemBlurInfo.class.getName(),
                FakeSemBlurInfo.Builder.class.getName(),
                FakeStandardView.class,
                true);
        SamsungSemBlurAdapter.setProbeForTest(Boolean.TRUE, supportedProbe);

        assertEquals(
                SamsungSemBlurAdapter.ENGINE_ANDROID_CROSS_WINDOW,
                SamsungSemBlurAdapter.resolveEngineLabel(true));
        assertEquals(
                SamsungSemBlurAdapter.ENGINE_SAMSUNG_SEM_BLUR,
                SamsungSemBlurAdapter.resolveEngineLabel(false));

        SamsungSemBlurAdapter.setProbeForTest(
                Boolean.TRUE, SamsungSemBlurAdapter.ProbeResult.unsupported("test"));
        assertEquals(
                SamsungSemBlurAdapter.ENGINE_UNSUPPORTED,
                SamsungSemBlurAdapter.resolveEngineLabel(false));
    }

    public static final class FakeSemBlurInfo {
        final int mode;
        final int radius;
        final int bgColor;
        final float tl;
        final float tr;
        final float bl;
        final float br;
        final int colorCurvePreset;

        FakeSemBlurInfo(int mode, int radius, int bgColor,
                float tl, float tr, float bl, float br, int colorCurvePreset) {
            this.mode = mode;
            this.radius = radius;
            this.bgColor = bgColor;
            this.tl = tl;
            this.tr = tr;
            this.bl = bl;
            this.br = br;
            this.colorCurvePreset = colorCurvePreset;
        }

        public static final class Builder {
            private final int mode;
            private int radius;
            private int bgColor = -1;
            private float tl, tr, bl, br;
            private int colorCurvePreset = -1;

            public Builder(int mode) {
                this.mode = mode;
            }

            public Builder setRadius(int radius) {
                this.radius = radius;
                return this;
            }

            public Builder setBackgroundColor(int color) {
                this.bgColor = color;
                return this;
            }

            public Builder setBackgroundCornerRadius(float tl, float tr, float bl, float br) {
                this.tl = tl;
                this.tr = tr;
                this.bl = bl;
                this.br = br;
                return this;
            }

            public Builder setColorCurvePreset(int preset) {
                this.colorCurvePreset = preset;
                return this;
            }

            public FakeSemBlurInfo build() {
                return new FakeSemBlurInfo(mode, radius, bgColor, tl, tr, bl, br, colorCurvePreset);
            }
        }
    }

    public static final class FakeStandardView {
        FakeSemBlurInfo applied;
        int applyCalls;

        public void semSetBlurInfo(FakeSemBlurInfo info) {
            applyCalls++;
            applied = info;
        }
    }

    public static final class FakeHiddenBlurInfo {
        final int mode;
        final int radius;
        final int bgColor;
        final float uniformCorner;

        FakeHiddenBlurInfo(int mode, int radius, int bgColor, float uniformCorner) {
            this.mode = mode;
            this.radius = radius;
            this.bgColor = bgColor;
            this.uniformCorner = uniformCorner;
        }

        public static final class Builder {
            private final int mode;
            private int radius;
            private int bgColor = -1;
            private float uniformCorner;

            public Builder(int mode) {
                this.mode = mode;
            }

            public Builder hidden_setRadius(int radius) {
                this.radius = radius;
                return this;
            }

            public Builder hidden_setBackgroundColor(int color) {
                this.bgColor = color;
                return this;
            }

            public Builder hidden_setBackgroundCornerRadius(float corner) {
                this.uniformCorner = corner;
                return this;
            }

            public FakeHiddenBlurInfo hidden_build() {
                return new FakeHiddenBlurInfo(mode, radius, bgColor, uniformCorner);
            }
        }
    }

    public static final class FakeHiddenView {
        FakeHiddenBlurInfo applied;

        public void hidden_semSetBlurInfo(FakeHiddenBlurInfo info) {
            applied = info;
        }
    }
}
