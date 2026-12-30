package com.example.decora;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiService {

    public interface Callback {
        void onResult(Bitmap result);
        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Simulated AI. Replace the body with a real API call later. */
    public static void generate(Bitmap original, String style, String prompt, Callback callback) {
        EXECUTOR.execute(() -> {
            try {
                Thread.sleep(2500); // pretend the AI is thinking
                Bitmap result = applyStyle(original, style, prompt);
                MAIN.post(() -> callback.onResult(result));
            } catch (Exception e) {
                MAIN.post(() -> callback.onError(String.valueOf(e.getMessage())));
            }
        });
    }

    private static Bitmap applyStyle(Bitmap src, String style, String prompt) {
        // {saturation, contrast, brightness, red, green, blue}
        float[] p;
        switch (style) {
            case "Scandinavian": p = new float[]{0.80f, 1.05f, 18f, 1.04f, 1.02f, 0.98f}; break;
            case "Boho":         p = new float[]{1.30f, 1.00f, 5f, 1.12f, 1.00f, 0.85f}; break;
            case "Industrial":   p = new float[]{0.35f, 1.30f, -10f, 0.98f, 1.00f, 1.04f}; break;
            case "Luxury":       p = new float[]{1.00f, 1.20f, -15f, 1.12f, 1.00f, 0.80f}; break;
            case "Minimalist":   p = new float[]{0.50f, 1.00f, 25f, 1.00f, 1.00f, 1.00f}; break;
            default:             p = new float[]{0.75f, 1.15f, 0f, 0.95f, 1.00f, 1.08f}; break; // Modern
        }

        // Prompt keywords fine-tune the result
        String t = prompt.toLowerCase(Locale.ROOT);
        if (t.contains("warm") || t.contains("cozy")) { p[3] *= 1.08f; p[5] *= 0.92f; }
        if (t.contains("cool") || t.contains("blue")) { p[5] *= 1.10f; p[3] *= 0.93f; }
        if (t.contains("green") || t.contains("plant")) { p[4] *= 1.10f; }
        if (t.contains("dark") || t.contains("moody")) { p[2] -= 20f; }
        if (t.contains("bright") || t.contains("airy") || t.contains("light")) { p[2] += 20f; }
        if (t.contains("vibrant") || t.contains("colorful")) { p[0] *= 1.25f; }

        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(p[0]);

        float c = p[1];
        float shift = (-0.5f * c + 0.5f) * 255f + p[2];
        cm.postConcat(new ColorMatrix(new float[]{
                c, 0, 0, 0, shift,
                0, c, 0, 0, shift,
                0, 0, c, 0, shift,
                0, 0, 0, 1, 0}));
        cm.postConcat(new ColorMatrix(new float[]{
                p[3], 0, 0, 0, 0,
                0, p[4], 0, 0, 0,
                0, 0, p[5], 0, 0,
                0, 0, 0, 1, 0}));

        int w = src.getWidth(), h = src.getHeight();
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(src, 0, 0, paint);

        // Soft vignette for a "designed" look
        float cx = w / 2f, cy = h / 2f;
        Paint vignette = new Paint();
        vignette.setShader(new RadialGradient(cx, cy, (float) Math.hypot(cx, cy),
                new int[]{Color.TRANSPARENT, Color.TRANSPARENT, 0x66000000},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, vignette);

        return out;
    }
}