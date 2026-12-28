package de.f16;

import java.util.ArrayList;
import java.util.List;

/** Airframe in blocks: +Z is the nose, +X the left wing, fuselage axis at y = 1.4. */
public class F16Model {
    /** 8 corners: 0-3 one face, 4-7 the opposite face in the same order. */
    public record Part(float[][] p, int color) {}

    static final int TOP = 0xFF68737D, BELLY = 0xFF9AA4AD, DARK = 0xFF3F474F, BLACK = 0xFF121416,
            METAL = 0xFF55504A, WHITE = 0xFFE4E6E8, RED = 0xFFC0302A, GREEN = 0xFF33FF66, SEAT = 0xFF3B4230;

    public static final List<Part> AIRFRAME = new ArrayList<>(), GEAR = new ArrayList<>(),
            FLAME = new ArrayList<>();

    /** Curved surface: 4 points, each with x,y,z and its normal. */
    public record Quad(float[][] v, int color) {}
    public static final List<Quad> HULL = new ArrayList<>(), GLASS = new ArrayList<>();

    static void loft(List<Quad> out, int top, int belly, float[][] rings, int from, int to) {
        int n = (to - from) / 10;
        for (int r = 0; r + 1 < rings.length; r++) for (int i = 0; i < n; i++) {
            float a0 = from + i * 10, a1 = a0 + 10;
            out.add(new Quad(new float[][]{point(rings[r], a0), point(rings[r], a1), point(rings[r+1], a1), point(rings[r+1], a0)},
                    Math.sin(Math.toRadians(a0 + 5)) > -0.25 ? top : belly));
        }
    }
    private static float[] point(float[] ring, float deg) {
        float c = (float) Math.cos(Math.toRadians(deg)), s = (float) Math.sin(Math.toRadians(deg));
        float nx = c / ring[1], ny = s / ring[2], len = (float) Math.sqrt(nx*nx + ny*ny);
        return new float[]{c * ring[1], ring[3] + s * ring[2], ring[0], nx / len, ny / len, 0};
    }

    // tapered section along Z: (z, half width, bottom, top) at both ends
    static void seg(List<Part> l, int c, float za, float wa, float ba, float ta, float zb, float wb, float bb, float tb) {
        l.add(new Part(new float[][]{{-wa,ba,za},{wa,ba,za},{wa,ta,za},{-wa,ta,za},{-wb,bb,zb},{wb,bb,zb},{wb,tb,zb},{-wb,tb,zb}}, c));
    }
    static void box(List<Part> l, int c, float x0, float y0, float z0, float x1, float y1, float z1) {
        l.add(new Part(new float[][]{{x0,y0,z0},{x1,y0,z0},{x1,y1,z0},{x0,y1,z0},{x0,y0,z1},{x1,y0,z1},{x1,y1,z1},{x0,y1,z1}}, c));
    }
    // flat surface from 4 outline points (x,z), thickness t
    static void wing(int c, float y, float t, float... q) {
        float[][] p = new float[8][];
        for (int i = 0; i < 4; i++) {
            p[i] = new float[]{q[2*i], y, q[2*i+1]};
            p[i+4] = new float[]{q[2*i], y + t, q[2*i+1]};
        }
        AIRFRAME.add(new Part(p, c));
    }

    static {
        var a = AIRFRAME;
        // pitot tube, radome, nose
        box(a, METAL, -.03f,1.37f,6.1f, .03f,1.43f,6.8f);
        // smooth fuselage: rings of (z, half width, half height, centre y)
        loft(HULL, DARK, DARK, new float[][]{{6.1f,.04f,.04f,1.4f},{5.6f,.2f,.18f,1.4f},{5.0f,.34f,.3f,1.42f}}, 0, 360);
        loft(HULL, TOP, BELLY, new float[][]{{5.0f,.34f,.3f,1.42f},{4.2f,.5f,.44f,1.44f},{3.4f,.62f,.5f,1.45f}}, 0, 360);
        loft(HULL, TOP, BELLY, new float[][]{{3.4f,.62f,.5f,1.45f},{1.3f,.66f,.52f,1.45f}}, 150, 390);
        loft(HULL, TOP, BELLY, new float[][]{{1.3f,.66f,.65f,1.5f},{.2f,.78f,.62f,1.45f},{-1.0f,.86f,.52f,1.43f},{-2.6f,.74f,.47f,1.43f},{-4.2f,.6f,.44f,1.44f}}, 0, 360);
        loft(HULL, METAL, METAL, new float[][]{{-4.2f,.52f,.42f,1.42f},{-4.6f,.46f,.37f,1.41f},{-5.0f,.38f,.31f,1.41f}}, 0, 360);
        // cockpit tub: floor and side walls, open on top
        box(a, DARK, -.6f,.95f,1.3f, .6f,1.15f,3.4f);
        for (int s : new int[]{-1, 1}) box(a, TOP, Math.min(s*.48f,s*.64f),1.15f,1.3f, Math.max(s*.48f,s*.64f),1.95f,3.4f);
        loft(HULL, BELLY, BELLY, new float[][]{{3.0f,.46f,.26f,.76f},{1.6f,.54f,.27f,.8f},{-1.0f,.6f,.2f,.9f}}, 0, 360);
        box(a, BLACK, -.36f,.6f,2.97f, .36f,.92f,3.0f);
        for (int s : new int[]{-1, 1}) {
            wing(TOP, 1.45f,.1f, s*.5f,4.0f, s*.95f,1.2f, s*.6f,1.2f, s*.4f,3.8f);   // strake
            wing(BELLY, 1.38f,.12f, s*.7f,1.4f, s*4.0f,-1.4f, s*4.0f,-2.4f, s*.7f,-2.3f); // wing
            wing(TOP, 1.34f,.08f, s*.6f,-3.2f, s*2.4f,-4.6f, s*2.4f,-5.2f, s*.6f,-4.6f);  // tailplane
            // wingtip missile
            box(a, DARK, s*4.0f-.04f,1.4f,-2.4f, s*4.0f+.04f,1.48f,-1.4f);
            box(a, WHITE, s*4.12f-.07f,1.36f,-2.6f, s*4.12f+.07f,1.5f,-.6f);
            box(a, RED, s*4.12f-.075f,1.355f,-1.1f, s*4.12f+.075f,1.505f,-1.0f);
            box(a, DARK, s*4.12f-.22f,1.42f,-2.6f, s*4.12f+.22f,1.44f,-2.35f);
            // underwing fuel tank
            box(a, DARK, s*1.9f-.04f,1.15f,-1.6f, s*1.9f+.04f,1.38f,-.8f);
            box(a, BELLY, s*1.9f-.2f,.78f,-2.0f, s*1.9f+.2f,1.16f,0f);
        }
        // vertical fin (y,z outline), rudder stripe, tail light
        a.add(new Part(new float[][]{{-.07f,1.85f,-1.6f},{-.07f,4.1f,-4.4f},{-.07f,4.1f,-5.2f},{-.07f,1.85f,-4.4f},
                {.07f,1.85f,-1.6f},{.07f,4.1f,-4.4f},{.07f,4.1f,-5.2f},{.07f,1.85f,-4.4f}}, TOP));
        box(a, RED, -.08f,3.7f,-5.0f, .08f,3.85f,-4.3f);
        box(a, WHITE, -.05f,4.1f,-5.1f, .05f,4.18f,-5.0f);

        // cockpit: ejection seat
        box(a, SEAT, -.28f,1.15f,1.75f, .28f,1.3f,2.3f);
        box(a, SEAT, -.28f,1.3f,1.55f, .28f,2.25f,1.78f);
        box(a, BLACK, -.18f,2.25f,1.55f, .18f,2.45f,1.75f);
        box(a, 0xFFE6C11F, -.06f,1.3f,2.25f, .06f,1.36f,2.31f); // eject handle
        // instrument panel with two MFDs, dials, coaming
        box(a, BLACK, -.46f,1.45f,3.05f, .46f,1.95f,3.2f);
        for (int s : new int[]{-1, 1}) {
            box(a, DARK, s*.27f-.15f,1.55f,3.03f, s*.27f+.15f,1.85f,3.05f);
            box(a, 0xFF0C3A18, s*.27f-.12f,1.58f,3.02f, s*.27f+.12f,1.82f,3.03f);
            box(a, GREEN, s*.27f-.09f,1.7f,3.01f, s*.27f+.09f,1.71f,3.02f);
            box(a, GREEN, s*.27f,1.61f,3.01f, s*.27f+.01f,1.79f,3.02f);
        }
        for (int i = 0; i < 3; i++) box(a, WHITE, -.08f,1.5f+i*.14f,3.02f, .08f,1.6f+i*.14f,3.04f);
        box(a, BLACK, -.5f,1.95f,2.95f, .5f,2.0f,3.4f);
        // HUD combiner frame
        for (int s : new int[]{-1, 1}) box(a, BLACK, s*.19f-.015f,2.0f,3.08f, s*.19f+.015f,2.32f,3.11f);
        box(a, GREEN, -.12f,2.17f,3.09f, .12f,2.18f,3.1f);
        // side consoles, side stick (right), throttle (left)
        for (int s : new int[]{-1, 1}) {
            box(a, BLACK, Math.min(s*.3f,s*.48f),1.15f,1.8f, Math.max(s*.3f,s*.48f),1.55f,3.0f);
            for (int i = 0; i < 5; i++) box(a, i % 2 == 0 ? GREEN : RED, s*.39f-.03f,1.55f,1.95f+i*.2f, s*.39f+.03f,1.57f,2.01f+i*.2f);
        }
        box(a, DARK, -.42f,1.55f,2.62f, -.36f,1.82f,2.68f);
        box(a, METAL, .34f,1.55f,2.55f, .44f,1.7f,2.66f);

        // landing gear
        box(GEAR, METAL, -.05f,.2f,2.2f, .05f,.6f,2.3f);
        box(GEAR, BLACK, -.09f,0,2.07f, .09f,.36f,2.43f);
        for (int s : new int[]{-1, 1}) {
            box(GEAR, METAL, s*.8f-.06f,.3f,-1.1f, s*.8f+.06f,1.05f,-1.0f);
            box(GEAR, BLACK, s*.92f-.1f,0,-1.3f, s*.92f+.1f,.52f,-.8f);
        }
        // bubble canopy (translucent)
        loft(GLASS, 0x40C9B46A, 0x40C9B46A, new float[][]{{3.9f,.3f,.05f,1.9f},{3.4f,.46f,.55f,1.93f},{2.7f,.52f,.95f,1.93f},{2.0f,.52f,.95f,1.95f},{1.4f,.46f,.6f,1.95f},{.9f,.3f,.2f,1.98f}}, 0, 180);
        // afterburner
        seg(FLAME, 0xC0FF8A20, -5.0f,.3f,1.16f,1.66f, -7.2f,.02f,1.39f,1.43f);
        seg(FLAME, 0xE090C8FF, -5.0f,.18f,1.25f,1.57f, -6.0f,.02f,1.39f,1.43f);
    }
}
