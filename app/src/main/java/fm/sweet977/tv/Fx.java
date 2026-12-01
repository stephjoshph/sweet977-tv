package fm.sweet977.tv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/**
 * The LED screen's effect (Studio → LED screen → Effect): snow, rain, hearts, petals, leaves, confetti, bubbles, embers,
 * stars, sparkles, fireworks, lanterns, sun rays or a neon grid. The same particles as the website's LED page (the same
 * seeded positions, sizes and speeds), drawn by the app from small pictures made once, so it stays light on small TVs.
 * All sizes are in the website's 1920 × 1080 design and scaled to the screen.
 */
final class Fx extends View {
    private String fx = "";
    private int n = 0;
    private float[] x, y, s, d, dl, sw, r; private int[] c;
    private Bitmap[] sprite = new Bitmap[0];
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix m = new Matrix();
    private Path rays;
    private float sk = 1; // sprite pixels per design pixel

    Fx(Context ctx) { super(ctx); setWillNotDraw(false); }

    boolean on() { return n > 0; }

    /** Sets the effect; the same name and amount keep the particles as they are. */
    void set(String name, double amt, boolean small, float k) {
        if (name == null) name = "";
        int base = base(name);
        int cnt = name.isEmpty() ? 0 : name.equals("rays") || name.equals("grid") ? 1 : Math.max(1, (int) Math.round(base * Math.max(0, Math.min(100, amt)) / 60.0));
        if (small && cnt > 1) cnt = Math.max(1, cnt * 2 / 3); // a small TV: fewer
        if (name.equals(fx) && cnt == n && Math.abs(sk - Math.max(0.4f, k)) < 0.01f) return;
        fx = name; n = cnt; sk = Math.max(0.4f, k);
        x = new float[n]; y = new float[n]; s = new float[n]; d = new float[n]; dl = new float[n]; sw = new float[n]; r = new float[n]; c = new int[n];
        String[] pal = name.equals("confetti") ? new String[]{"#ff3b30", "#ffcc00", "#34c759", "#0a84ff", "#ff2d92", "#ffffff"}
                : name.equals("fireworks") ? new String[]{"#ffd36b", "#ff5a6e", "#7cc8ff", "#b28cff", "#ffffff", "#ffe08a"} : new String[0];
        long seed = 0; for (int i = 0; i < name.length(); i++) seed = (seed * 31 + name.charAt(i)) & 0xffffffffL;
        final long[] st = {seed};
        for (int i = 0; i < n; i++) { // the website's order: x, y, size, duration, delay, sway, turn, colour
            x[i] = (float) (rnd(st) * 100); y[i] = (float) (rnd(st) * 100); s[i] = (float) (.45 + rnd(st) * .9); d[i] = (float) (6 + rnd(st) * 12);
            dl[i] = (float) (rnd(st) * 18); sw[i] = Math.round(rnd(st) * 160 - 80); r[i] = Math.round(rnd(st) * 360);
            c[i] = pal.length > 0 ? Color.parseColor(pal[(int) Math.floor(rnd(st) * pal.length)]) : Color.WHITE;
        }
        sprites(pal);
        invalidate();
    }

    private static int base(String f) {
        switch (f) { case "snow": return 70; case "rain": return 90; case "hearts": return 22; case "petals": return 34; case "leaves": return 26; case "confetti": return 70;
            case "bubbles": return 30; case "embers": return 46; case "stars": return 90; case "sparkle": return 36; case "fireworks": return 9; case "lanterns": return 14; default: return 30; }
    }
    private static double rnd(long[] st) { st[0] = (st[0] * 1664525L + 1013904223L) & 0xffffffffL; return st[0] / 4294967296.0; }

    /* ── the small pictures, made once per effect ── */
    private Bitmap canvasFor(float w, float h, Draw dr) {
        int bw = Math.max(2, Math.round(w * sk)), bh = Math.max(2, Math.round(h * sk));
        Bitmap b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(b); cv.scale(sk, sk); dr.draw(cv, new Paint(Paint.ANTI_ALIAS_FLAG)); return b;
    }
    interface Draw { void draw(Canvas cv, Paint q); }

    private void sprites(String[] pal) {
        sprite = new Bitmap[0]; rays = null;
        switch (fx) {
            case "snow": sprite = new Bitmap[]{canvasFor(44, 44, (cv, q) -> { q.setShader(new RadialGradient(22, 22, 20, new int[]{Color.WHITE, Color.WHITE, Color.argb(150, 255, 255, 255), 0}, new float[]{0, .27f, .36f, 1}, Shader.TileMode.CLAMP)); cv.drawCircle(22, 22, 20, q); })}; break;
            case "rain": sprite = new Bitmap[]{canvasFor(4, 70, (cv, q) -> { q.setShader(new LinearGradient(0, 0, 0, 70, 0, Color.argb(178, 190, 220, 255), Shader.TileMode.CLAMP)); cv.drawRect(1, 0, 3, 70, q); })}; break;
            case "hearts": sprite = new Bitmap[]{canvasFor(46, 42, (cv, q) -> { q.setColor(Color.parseColor("#ff4f8b")); cv.scale(46 / 24f, 42 / 22f); cv.drawPath(heart(), q); })}; break;
            case "petals": sprite = new Bitmap[]{canvasFor(26, 18, (cv, q) -> leaf(cv, q, 26, 18, true, "#ffd1dc", "#ff8fab"))}; break;
            case "leaves": sprite = new Bitmap[]{canvasFor(34, 22, (cv, q) -> leaf(cv, q, 34, 22, false, "#f6b26b", "#c0392b"))}; break;
            case "bubbles": sprite = new Bitmap[]{canvasFor(50, 50, (cv, q) -> {
                q.setShader(new RadialGradient(17, 17, 32, new int[]{Color.argb(128, 255, 255, 255), Color.argb(13, 255, 255, 255), 0}, new float[]{0, .4f, .7f}, Shader.TileMode.CLAMP)); cv.drawCircle(25, 25, 23, q);
                q.setShader(null); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(2); q.setColor(Color.argb(115, 255, 255, 255)); cv.drawCircle(25, 25, 22, q); })}; break;
            case "embers": sprite = new Bitmap[]{canvasFor(46, 46, (cv, q) -> {
                q.setShader(new RadialGradient(23, 23, 22, new int[]{Color.argb(220, 255, 170, 70), Color.argb(150, 255, 140, 40), 0}, new float[]{0, .3f, 1}, Shader.TileMode.CLAMP)); cv.drawCircle(23, 23, 22, q);
                q.setShader(null); q.setColor(Color.parseColor("#ffb347")); cv.drawCircle(23, 23, 3.5f, q); })}; break;
            case "lanterns": sprite = new Bitmap[]{canvasFor(120, 150, (cv, q) -> {
                q.setShader(new RadialGradient(60, 70, 60, new int[]{Color.argb(150, 255, 120, 40), 0}, null, Shader.TileMode.CLAMP)); cv.drawCircle(60, 70, 60, q);
                q.setShader(new RadialGradient(60, 43 + 21.6f, 30, new int[]{Color.parseColor("#ffd36b"), Color.parseColor("#e0301e"), Color.parseColor("#8b0000")}, new float[]{0, .6f, 1}, Shader.TileMode.CLAMP));
                cv.drawRoundRect(new RectF(40, 43, 80, 97), 18, 22, q); q.setShader(null); q.setColor(Color.parseColor("#f5c518")); cv.drawRect(59, 97, 61, 111, q); })}; break;
            case "stars": sprite = new Bitmap[]{canvasFor(30, 30, (cv, q) -> { q.setShader(new RadialGradient(15, 15, 14, new int[]{Color.WHITE, Color.WHITE, Color.argb(150, 255, 255, 255), 0}, new float[]{0, .15f, .3f, 1}, Shader.TileMode.CLAMP)); cv.drawCircle(15, 15, 14, q); })}; break;
            case "sparkle": sprite = new Bitmap[]{canvasFor(60, 60, (cv, q) -> {
                q.setShader(new RadialGradient(30, 30, 28, new int[]{Color.argb(150, 255, 220, 140), 0}, null, Shader.TileMode.CLAMP)); cv.drawCircle(30, 30, 28, q); q.setShader(null);
                q.setColor(Color.argb(242, 255, 240, 200)); Path pt = new Path(); float o = 13; // the 4-point star, 34 px
                pt.moveTo(o + 17, o); pt.lineTo(o + 19.7f, o + 14.3f); pt.lineTo(o + 34, o + 17); pt.lineTo(o + 19.7f, o + 19.7f); pt.lineTo(o + 17, o + 34); pt.lineTo(o + 14.3f, o + 19.7f); pt.lineTo(o, o + 17); pt.lineTo(o + 14.3f, o + 14.3f); pt.close(); cv.drawPath(pt, q); })}; break;
            case "fireworks": { // one burst picture per colour
                sprite = new Bitmap[pal.length];
                for (int i = 0; i < pal.length; i++) { final int col = Color.parseColor(pal[i]); float sk0 = sk; sk = sk * 0.6f; // drawn smaller, enlarged (it's a soft glow anyway)
                    sprite[i] = canvasFor(360, 360, (cv, q) -> {
                        q.setShader(new RadialGradient(180, 180, 230, new int[]{0, 0, LedActivity.alpha(col, 70), 0}, new float[]{0, .4f, .6f, 1}, Shader.TileMode.CLAMP)); cv.drawCircle(180, 180, 230, q); q.setShader(null);
                        q.setColor(col); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(7); cv.drawCircle(180, 180, 99, q);
                        q.setStrokeWidth(5); q.setStrokeCap(Paint.Cap.ROUND);
                        for (int a = 0; a < 24; a++) { double t = Math.toRadians(a * 15); cv.drawLine(180 + (float) Math.cos(t) * 60, 180 + (float) Math.sin(t) * 60, 180 + (float) Math.cos(t) * 112, 180 + (float) Math.sin(t) * 112, q); } });
                    sk = sk0; }
                break; }
            case "rays": { rays = new Path(); float R = 2000; for (int a = 0; a < 360; a += 18) { double t0 = Math.toRadians(a), t1 = Math.toRadians(a + 6); rays.moveTo(0, 0); rays.lineTo((float) Math.cos(t0) * R, (float) Math.sin(t0) * R); rays.lineTo((float) Math.cos(t1) * R, (float) Math.sin(t1) * R); rays.close(); } break; }
            default: break;
        }
    }
    private static Path heart() {
        Path h = new Path(); h.moveTo(12, 21.4f); h.lineTo(10.6f, 20); h.cubicTo(5.4f, 15.4f, 2, 12.3f, 2, 8.5f); h.cubicTo(2, 5.4f, 4.4f, 3, 7.5f, 3); h.cubicTo(9.2f, 3, 10.9f, 3.8f, 12, 5.1f);
        h.cubicTo(13.1f, 3.8f, 14.8f, 3, 16.5f, 3); h.cubicTo(19.6f, 3, 22, 5.4f, 22, 8.5f); h.cubicTo(22, 12.3f, 18.6f, 15.4f, 13.4f, 20); h.close(); return h;
    }
    private static void leaf(Canvas cv, Paint q, float w, float h, boolean petal, String a, String b) {
        q.setShader(new LinearGradient(0, 0, w, h, Color.parseColor(a), Color.parseColor(b), Shader.TileMode.CLAMP));
        Path p = new Path(); // two opposite round corners (the website's border-radius 100% 0 100% 0 / 0 80% 0 80%)
        if (petal) { p.moveTo(0, h); p.quadTo(0, 0, w, 0); p.quadTo(w, h, 0, h); } else { p.moveTo(0, 0); p.quadTo(w, 0, w, h); p.quadTo(0, h, 0, 0); }
        p.close(); cv.drawPath(p, q);
    }

    @Override protected void onDraw(Canvas cv) {
        if (n == 0) return;
        float k = getWidth() / 1920f; if (k <= 0) return;
        double t = SystemClock.uptimeMillis() / 1000.0;
        cv.save(); cv.scale(k, k);
        switch (fx) {
            case "rays": drawRays(cv, t); break;
            case "grid": drawGrid(cv, t); break;
            default: for (int i = 0; i < n; i++) one(cv, i, t); break;
        }
        cv.restore();
    }

    private static double frac(double v) { return v - Math.floor(v); }

    private void one(Canvas cv, int i, double t) {
        float px = x[i] / 100f * 1920; p.setAlpha(255); p.setColorFilter(null);
        switch (fx) {
            case "snow": case "rain": case "petals": case "leaves": case "confetti": { // falling
                double dur = fx.equals("rain") ? d[i] / 7 : d[i]; float q = (float) frac((t + dl[i]) / dur);
                float cx = px + sw[i] * q, cy = -60 + 1220 * q, rot = r[i] * 2 * q;
                if (fx.equals("confetti")) { line.setColor(LedActivity.alpha(c[i], 230)); cv.save(); cv.translate(cx + 7 * s[i], cy + 12 * s[i]); cv.rotate(rot); cv.drawRoundRect(new RectF(-7 * s[i], -12 * s[i], 7 * s[i], 12 * s[i]), 2, 2, line); cv.restore(); return; }
                Bitmap b = sprite[0]; float w = b.getWidth() / sk, h = b.getHeight() / sk, sc = fx.equals("rain") ? 1 : s[i];
                if (fx.equals("rain")) { m.reset(); m.postScale(1 / sk, s[i] / sk); m.postRotate(8); m.postTranslate(cx, cy); p.setAlpha(255); cv.drawBitmap(b, m, p); return; }
                if (fx.equals("snow")) { p.setAlpha(217); m.reset(); m.postScale(sc / sk, sc / sk); m.postTranslate(cx - (w * sc - 12 * sc) / 2, cy - (h * sc - 12 * sc) / 2); cv.drawBitmap(b, m, p); return; }
                p.setAlpha(230); m.reset(); m.postScale(sc / sk, sc / sk); m.postRotate(rot, w * sc / 2, h * sc / 2); m.postTranslate(cx, cy); cv.drawBitmap(b, m, p); return;
            }
            case "hearts": case "bubbles": case "embers": case "lanterns": { // rising, fading in and out
                float q = (float) frac((t + dl[i]) / d[i]);
                float a = q < .1f ? q / .1f : q > .85f ? Math.max(0, (1 - q) / .15f) : 1;
                Bitmap b = sprite[0]; float w = b.getWidth() / sk, h = b.getHeight() / sk;
                float ew = fx.equals("hearts") ? 46 : fx.equals("bubbles") ? 46 : fx.equals("embers") ? 7 : 40, eh = fx.equals("hearts") ? 42 : fx.equals("bubbles") ? 46 : fx.equals("embers") ? 7 : 54;
                float top = 1080 + 80 - eh, cx = px + sw[i] * q + ew / 2, cy = top - 1260 * q + eh / 2, sc = s[i];
                float base = fx.equals("hearts") ? .8f : fx.equals("lanterns") ? .85f : 1;
                if (fx.equals("lanterns")) cy += 4 * sc; // the picture includes the string under it
                p.setAlpha((int) (255 * a * base)); m.reset(); m.postScale(sc / sk, sc / sk); m.postTranslate(cx - w * sc / 2, cy - h * sc / 2); cv.drawBitmap(b, m, p); return;
            }
            case "stars": case "sparkle": { // twinkling in place
                double per = d[i] / 3; float q = (float) frac((t + dl[i]) / per); float f = (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * q));
                float al = .15f + .85f * f, sc = s[i] * (.6f + .4f * f), cx = px + (fx.equals("stars") ? 2 : 17), cy = y[i] / 100f * 1080 + (fx.equals("stars") ? 2 : 17);
                Bitmap b = sprite[0]; float w = b.getWidth() / sk, h = b.getHeight() / sk;
                p.setAlpha((int) (255 * al)); m.reset(); m.postScale(sc / sk, sc / sk); m.postTranslate(cx - w * sc / 2, cy - h * sc / 2); cv.drawBitmap(b, m, p); return;
            }
            case "fireworks": { // a burst now and then
                double per = d[i] / 2.2; float q = (float) frac((t + dl[i]) / per); if (q < .62f) return;
                float u = (q - .62f) / .38f, e = 1 - (float) Math.pow(1 - u, 3);
                float sc = .05f + (s[i] * 1.4f - .05f) * e, al = q < .64f ? (q - .62f) / .02f : q < .82f ? 1 - .1f * (q - .64f) / .18f : .9f * (1 - (q - .82f) / .18f);
                int ci = paletteIndex(c[i]); Bitmap b = sprite[Math.max(0, Math.min(sprite.length - 1, ci))];
                float cx = px, cy = y[i] / 100f * 1080 * .6f, bw = b.getWidth(), f = 360f / bw; // the picture is 360 design px
                p.setAlpha((int) (255 * Math.max(0, Math.min(1, al)))); m.reset(); m.postScale(f * sc, f * sc); m.postRotate(r[i], 180 * sc, 180 * sc); m.postTranslate(cx - 180 * sc, cy - 180 * sc); cv.drawBitmap(b, m, p); return;
            }
            default: return;
        }
    }
    private static final int[] FW = {Color.parseColor("#ffd36b"), Color.parseColor("#ff5a6e"), Color.parseColor("#7cc8ff"), Color.parseColor("#b28cff"), Color.parseColor("#ffffff"), Color.parseColor("#ffe08a")};
    private static int paletteIndex(int col) { for (int i = 0; i < FW.length; i++) if (FW[i] == col) return i; return 0; }

    /** Soft sun rays from the top left, turning slowly back and forth. */
    private void drawRays(Canvas cv, double t) {
        if (rays == null) return;
        float ox = 38, oy = -302; double ph = frac(t / 80.0) * 2; float e = (float) ((1 - Math.cos(Math.PI * (ph < 1 ? ph : 2 - ph))) / 2);
        if (raysShade == null) raysShade = new RadialGradient(0, 0, 1974, new int[]{Color.argb(26, 255, 230, 160), Color.argb(14, 255, 230, 160), 0}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP);
        line.setShader(raysShade); cv.save(); cv.translate(ox, oy); cv.rotate(12 * e); cv.drawPath(rays, line); cv.restore(); line.setShader(null);
    }
    private Shader raysShade;

    /** A neon grid floor moving toward the viewer. */
    private void drawGrid(Canvas cv, double t) {
        float hy = 620, by = 1080, vx = 960; float ph = (float) frac(t / 1.6);
        line.setStrokeWidth(2); line.setShader(null);
        for (int i = 0; i < 14; i++) { // the lines across, closer together toward the horizon
            float z = i + 1 - ph, yy = hy + (by - hy) * (1.6f / (z + 0.6f)) - (by - hy) * 0.02f; if (yy > by + 40 || yy < hy) continue;
            float a = Math.max(0, Math.min(1, (yy - hy) / (by - hy) * 1.6f)); line.setColor(Color.argb((int) (128 * a), 0, 229, 255)); cv.drawLine(0, yy, 1920, yy, line);
        }
        line.setShader(new LinearGradient(0, hy, 0, by, 0, Color.argb(115, 255, 0, 200), Shader.TileMode.CLAMP));
        for (int i = -14; i <= 14; i++) cv.drawLine(vx + i * 22, hy, vx + i * 230, by + 60, line); // the lines toward the horizon
        line.setShader(null);
    }
}
