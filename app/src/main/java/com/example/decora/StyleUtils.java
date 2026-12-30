package com.example.decora;

import android.graphics.Color;

public class StyleUtils {
    public static int colorFor(String style) {
        if (style == null) return Color.parseColor("#6C4AB6");
        switch (style) {
            case "Scandinavian": return Color.parseColor("#C9B79C");
            case "Boho":         return Color.parseColor("#C8794B");
            case "Industrial":   return Color.parseColor("#4A4F55");
            case "Luxury":       return Color.parseColor("#8C6D1F");
            case "Minimalist":   return Color.parseColor("#90A4AE");
            default:             return Color.parseColor("#607D8B"); // Modern
        }
    }
}