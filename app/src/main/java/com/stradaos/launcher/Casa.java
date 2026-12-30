package com.stradaos.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * Estilos «CasaOS» del tema clásico: Mono Pro, Graphite y Vibrancy. Aquí viven los tokens (colores, radios, bordes,
 * fondo); Main solo pregunta. Con un tema premium o con «Como estaba», {@link #style} es «off» y nada cambia.
 */
final class Casa {
    static final String PREF = "casa_style";
    static final String MONO = "mono", GRAPHITE = "graphite", VIBRANCY = "vibrancy", OFF = "off";
    /** Orden del selector en Personalización. */
    static final String[] IDS = {MONO, GRAPHITE, VIBRANCY, OFF};
    static final String[] NAMES = {"Mono Pro", "Graphite", "Vibrancy", "Como estaba"};

    static String style = OFF;

    static boolean on() { return !OFF.equals(style); }
    static boolean mono() { return MONO.equals(style); }
    static boolean graphite() { return GRAPHITE.equals(style); }
    static boolean vibrancy() { return VIBRANCY.equals(style); }

    static boolean known(String id) { return java.util.Arrays.asList(IDS).contains(id); }

    /** Colores de la interfaz (los tres estilos son oscuros). El acento va en {@link #accent}. */
    static void palette() {
        if (mono()) {
            Main.BG = 0xFF000000; Main.CARD = 0xFF000000; Main.INNER = 0xFF111113; Main.BTN = 0xFF1F1F22;
            Main.DOCK = 0xFF000000; Main.TEXT = 0xFFFFFFFF; Main.MUTED = 0xFF8E8E93; Main.SOFT = 0xFFD1D1D6;
            Main.CIRCLE = 0xFF151517; Main.ICON = 0xFFFFFFFF;
        } else if (graphite()) {
            Main.BG = 0xFF161618; Main.CARD = 0xFF232326; Main.INNER = 0xFF2C2C2F; Main.BTN = 0xFF343438;
            Main.DOCK = 0xFF1B1B1D; Main.TEXT = 0xFFF5F5F7; Main.MUTED = 0xFF9A9AA0; Main.SOFT = 0xFFD1D1D6;
            Main.CIRCLE = 0xFF2A2A2E; Main.ICON = 0xFFFFFFFF;
        } else if (vibrancy()) {
            // CARD opaco (ventanas y avisos); sobre el inicio se dibuja como vidrio en box()
            Main.BG = 0xFF4A443E; Main.CARD = 0xFF4A443F; Main.INNER = 0x1FFFFFFF; Main.BTN = 0x2EFFFFFF;
            Main.DOCK = 0x33000000; Main.TEXT = 0xFFFFFFFF; Main.MUTED = 0xFFE4DED7; Main.SOFT = 0xFFF2EEE9;
            Main.CIRCLE = 0x29FFFFFF; Main.ICON = 0xFFFFFFFF;
        }
    }

    /**
     * Relleno de acento. En Mono y Vibrancy el acento de CasaOS es blanco, pero el código pone texto blanco sobre el
     * acento: se usa un gris medio (4,5:1 con blanco) y el blanco puro va en lo que se dibuja ({@link #ink}).
     */
    static int accent() {
        return graphite() ? 0xFF0A84FF : mono() ? 0xFF76767B : 0xFF7B736B;
    }

    /** Color de lo que se traza: avance, velocímetro, flecha del mapa. */
    static int ink() { return !on() || graphite() ? Main.RED : 0xFFFFFFFF; }

    /** Fondo del segmento elegido. */
    static int segment() { return !on() || graphite() ? Main.RED : mono() ? 0xFF3A3A3C : 0x52FFFFFF; }

    static float radius() { return mono() ? 14 : graphite() ? 20 : 24; }

    /** ¿Es un fondo de tarjeta (opaco o casi)? Los demás colores se dibujan sin cambios. */
    static boolean isCard(int color) {
        return on() && (color & 0x00FFFFFF) == (Main.CARD & 0x00FFFFFF) && (color >>> 24) >= 0xE0;
    }

    /** Tarjeta del estilo: borde fino (Mono), relleno con borde (Graphite) o vidrio (Vibrancy). */
    static GradientDrawable box(int color, float r, float s) {
        GradientDrawable d = new GradientDrawable();
        boolean solid = (color >>> 24) == 0xFF;
        d.setColor(vibrancy() && solid ? 0x1FFFFFFF : color);
        d.setCornerRadius((r >= 14 ? radius() : r) * s);
        if (r >= 10) d.setStroke(Math.max(1, Math.round(s)), edge());
        return d;
    }

    static int edge() { return mono() ? 0xFF29292C : graphite() ? 0xFF3A3A3F : 0x1FFFFFFF; }

    /** Fondo de la pantalla: negro, grafito o las «fotos desenfocadas» cálidas (pintadas chicas y estiradas). */
    static Drawable wallpaper(android.content.res.Resources res) {
        if (mono()) return new android.graphics.drawable.ColorDrawable(Color.BLACK);
        if (graphite()) return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF141416, 0xFF1C1C1F});
        int w = 160, h = 90;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new LinearGradient(0, 0, w, h, new int[]{0xFF7D7266, 0xFF514A44, 0xFF33302D}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        blob(c, p, w * 0.22f, h * 0.05f, w * 0.34f, 0x668F7F6C);
        blob(c, p, w * 0.78f, h * 0.20f, w * 0.30f, 0x557A6A5E);
        blob(c, p, w * 0.45f, h * 0.95f, w * 0.40f, 0x665C4A3C);
        blob(c, p, w * 0.95f, h * 0.90f, w * 0.30f, 0x66232529);
        BitmapDrawable d = new BitmapDrawable(res, b);
        d.setFilterBitmap(true);
        return d;
    }

    private static void blob(Canvas c, Paint p, float x, float y, float r, int color) {
        p.setShader(new RadialGradient(x, y, r, color, color & 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
    }

    private static ColorMatrixColorFilter grayFilter() {
        ColorMatrix m = new ColorMatrix();
        m.setSaturation(0);
        return new ColorMatrixColorFilter(m);
    }

    /** Mono Pro: íconos de apps sin color (no usar en íconos ya teñidos con setColorFilter). */
    static void gray(ImageView v) {
        if (mono()) v.setColorFilter(grayFilter());
    }

    /** Mono Pro: foto o carátula sin color (vistas que pintan por su cuenta). */
    static void grayLayer(View v) {
        if (!mono() || Build.VERSION.SDK_INT < 11) return;
        Paint p = new Paint();
        p.setColorFilter(grayFilter());
        v.setLayerType(View.LAYER_TYPE_HARDWARE, p);
    }

    /** Encabezado de widget: Mono en MAYÚSCULAS con tracking; los otros, normal y en negrita. */
    static void head(TextView t, float s, float font) {
        if (mono()) {
            t.setAllCaps(true);
            t.setTextColor(Main.MUTED);
            t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 12 * s * font);
            if (Build.VERSION.SDK_INT >= 21) t.setLetterSpacing(0.14f);
        } else {
            t.setTextColor(Main.TEXT);
            t.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
            t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 16 * s * font);
        }
    }

    /** Lupa del buscador (blanca; se tiñe con setColorFilter). */
    static Bitmap lens(int px) {
        px = Math.max(8, px);
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(px * 0.1f);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawCircle(px * 0.43f, px * 0.43f, px * 0.29f, p);
        c.drawLine(px * 0.65f, px * 0.65f, px * 0.87f, px * 0.87f, p);
        return b;
    }

    private Casa() { }
}
