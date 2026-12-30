package com.mysticscrolls.client.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

public class ModelInfectedCocoon {

    public static final int ATLAS_W = 256;
    public static final int ATLAS_H = 128;
    private static final double UV_SCALE = 2.0D;
    private static final int UV_PAD = 2;

    private static final String[] FACE_NAMES = { "north", "south", "west", "east", "up", "down" };

    private static final class CubeDef {
        final String name;
        final float x0, y0, z0, x1, y1, z1;
        final float ox, oy, oz;
        final float rx, ry, rz;
        final float animPivotX, animPivotY, animPivotZ;
        final int animGroup; // 0 = fixe, -1 = vrille gauche, 1 = vrille droite
        final float[][] uvs = new float[6][4]; // u0, v0, u1, v1 normalises (0..1)

        CubeDef(String name, double x0, double y0, double z0, double x1, double y1, double z1,
                double ox, double oy, double oz, double rx, double ry, double rz,
                double animPivotX, double animPivotY, double animPivotZ, int animGroup) {
            this.name = name;
            this.x0 = (float) x0;
            this.y0 = (float) y0;
            this.z0 = (float) z0;
            this.x1 = (float) x1;
            this.y1 = (float) y1;
            this.z1 = (float) z1;
            this.ox = (float) ox;
            this.oy = (float) oy;
            this.oz = (float) oz;
            this.rx = (float) rx;
            this.ry = (float) ry;
            this.rz = (float) rz;
            this.animPivotX = (float) animPivotX;
            this.animPivotY = (float) animPivotY;
            this.animPivotZ = (float) animPivotZ;
            this.animGroup = animGroup;
        }
    }

    private static final class FaceRect implements Comparable<FaceRect> {
        final int fh, fw;
        final String cubeName, faceName;

        FaceRect(int fh, int fw, String cubeName, String faceName) {
            this.fh = fh;
            this.fw = fw;
            this.cubeName = cubeName;
            this.faceName = faceName;
        }

        @Override
        public int compareTo(FaceRect o) {
            int c = Integer.compare(o.fh, this.fh);
            if (c != 0) return c;
            c = Integer.compare(o.fw, this.fw);
            if (c != 0) return c;
            c = this.cubeName.compareTo(o.cubeName);
            if (c != 0) return c;
            return this.faceName.compareTo(o.faceName);
        }
    }

    private final List<CubeDef> cubes = new ArrayList<CubeDef>();

    public ModelInfectedCocoon() {
        // Outline (silhouettes externes & dos)
        add("outline_bottom", 4, 0, -3, 12, 3, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("outline_lower",  2, 3, -4, 14, 7, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("outline_body",   1, 7, -4, 15, 18, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("outline_upper",  2, 18, -4, 14, 22, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("outline_crown",  4, 22, -3, 12, 24, 3, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);

        // Shell (carapace principale)
        add("shell_bottom", 5, 1, -4.5, 11, 4, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("shell_lower",  3, 4, -4.5, 13, 7, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("shell_core",   2, 7, -4.5, 14, 17, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("shell_upper",  3, 17, -4.5, 13, 21, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);
        add("shell_crown",  5, 21, -3.5, 11, 23, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0);

        // Cavity (ouverture centrale pulsante)
        add("cavity_lower", 6, 3, -5.4, 10, 6, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0);
        add("cavity_base",  5, 6, -5.4, 11, 9, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0);
        add("cavity_mid",   4, 9, -5.4, 12, 15, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0);
        add("cavity_upper", 5, 15, -5.4, 11, 18, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0);
        add("cavity_tip",   7, 18, -5.4, 9, 20, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0);

        // Vrilles laterales & veines lumineuses (animees ensemble autour des pivots des vrilles)
        add("left_vine_outer",   -1, 3, -6.2, 2, 10, -2.0,  2, 7, -3, 0, 0,  18,  2, 7, -3, -1);
        add("left_vine_curl",     0, 9, -6.4, 3, 16, -2.0,  2, 10, -3, 0, 0, -14, 2, 7, -3, -1);
        add("right_vine_outer",  14, 3, -6.2, 17, 10, -2.0, 14, 7, -3, 0, 0, -18, 14, 7, -3, 1);
        add("right_vine_curl",   13, 9, -6.4, 16, 16, -2.0, 14, 10, -3, 0, 0,  14, 14, 7, -3, 1);
        add("left_vine_light",   0.2, 5, -6.8, 1.3, 12, -6.1, 1, 8, -6, 0, 0,  18, 2, 7, -3, -1);
        add("right_vine_light",  14.7, 5, -6.8, 15.8, 12, -6.1, 15, 8, -6, 0, 0, -18, 14, 7, -3, 1);

        // Vrille centrale (ancrage au sol) & reflet & taches bleues
        add("center_vine",           7, 0, -7, 9, 5, -2, 8, 2, -3, 0, 0, 0, 8, 2, -3, 0);
        add("center_vine_light",     7.6, 1, -7.2, 8.4, 4, -6.8, 8, 2, -3, 0, 0, 0, 8, 2, -3, 0);
        add("shell_glint",           3.0, 18.0, -6.0, 4.5, 22.0, -5.6, 4, 20, -5.6, 0, 0, 34, 4, 20, -5.6, 0);
        add("blue_spot_upper_left",  2.4, 15.0, -5.8, 3.1, 15.7, -5.2, 2.7, 15.3, -5.5, 0, 0, 0, 2.7, 15.3, -5.5, 0);
        add("blue_spot_upper_right", 12.6, 18.2, -5.4, 13.3, 18.9, -4.8, 13, 18.5, -5, 0, 0, 0, 13, 18.5, -5, 0);
        add("blue_spot_lower_left",  2.1, 10.1, -5.8, 2.8, 10.8, -5.2, 2.4, 10.4, -5.5, 0, 0, 0, 2.4, 10.4, -5.5, 0);
        add("blue_spot_lower_right", 12.0, 11.0, -5.8, 12.8, 11.8, -5.2, 12.4, 11.4, -5.5, 0, 0, 0, 12.4, 11.4, -5.5, 0);

        computeShelfPackedUVs();
    }

    private void add(String name, double x0, double y0, double z0, double x1, double y1, double z1,
                     double ox, double oy, double oz, double rx, double ry, double rz,
                     double apx, double apy, double apz, int animGroup) {
        cubes.add(new CubeDef(name, x0, y0, z0, x1, y1, z1, ox, oy, oz, rx, ry, rz, apx, apy, apz, animGroup));
    }

    private void computeShelfPackedUVs() {
        List<FaceRect> rects = new ArrayList<FaceRect>(cubes.size() * 6);
        Map<String, CubeDef> byName = new HashMap<String, CubeDef>();
        for (CubeDef c : cubes) {
            byName.put(c.name, c);
            int pw = Math.max(2, (int) Math.round((double) (c.x1 - c.x0) * UV_SCALE));
            int ph = Math.max(2, (int) Math.round((double) (c.y1 - c.y0) * UV_SCALE));
            int pd = Math.max(2, (int) Math.round((double) (c.z1 - c.z0) * UV_SCALE));
            rects.add(new FaceRect(ph, pw, c.name, "north"));
            rects.add(new FaceRect(ph, pw, c.name, "south"));
            rects.add(new FaceRect(ph, pd, c.name, "east"));
            rects.add(new FaceRect(ph, pd, c.name, "west"));
            rects.add(new FaceRect(pd, pw, c.name, "up"));
            rects.add(new FaceRect(pd, pw, c.name, "down"));
        }
        Collections.sort(rects);

        int x = UV_PAD;
        int y = UV_PAD;
        int shelfH = 0;
        for (FaceRect r : rects) {
            if (x + r.fw + UV_PAD > ATLAS_W) {
                x = UV_PAD;
                y += shelfH + UV_PAD;
                shelfH = 0;
            }
            CubeDef c = byName.get(r.cubeName);
            int fi = faceIndex(r.faceName);
            c.uvs[fi][0] = (float) x / (float) ATLAS_W;
            c.uvs[fi][1] = (float) y / (float) ATLAS_H;
            c.uvs[fi][2] = (float) (x + r.fw) / (float) ATLAS_W;
            c.uvs[fi][3] = (float) (y + r.fh) / (float) ATLAS_H;
            x += r.fw + UV_PAD;
            if (r.fh > shelfH) shelfH = r.fh;
        }
    }

    private static int faceIndex(String f) {
        for (int i = 0; i < FACE_NAMES.length; i++) {
            if (FACE_NAMES[i].equals(f)) return i;
        }
        return 0;
    }

    /** Rendu complet (1/16 bloc par unite Blockbench, centre sur X=8, pose au sol Y=0). */
    public void render(float ageInTicks, float emergeProgress) {
        float unit = 1.0F / 16.0F;
        // Respiration douce des vrilles laterales + serrage initial a l'apparition
        float sway = (float) Math.sin(ageInTicks * 0.14F) * 3.2F + (1.0F - emergeProgress) * 14.0F;

        for (CubeDef c : cubes) {
            GlStateManager.pushMatrix();

            if (c.animGroup != 0) {
                float apx = (c.animPivotX - 8.0F) * unit;
                float apy = c.animPivotY * unit;
                float apz = c.animPivotZ * unit;
                GlStateManager.translate(apx, apy, apz);
                GlStateManager.rotate(c.animGroup == -1 ? sway : -sway, 0.0F, 0.0F, 1.0F);
                GlStateManager.translate(-apx, -apy, -apz);
            }

            if (c.rx != 0.0F || c.ry != 0.0F || c.rz != 0.0F) {
                float px = (c.ox - 8.0F) * unit;
                float py = c.oy * unit;
                float pz = c.oz * unit;
                GlStateManager.translate(px, py, pz);
                if (c.rz != 0.0F) GlStateManager.rotate(c.rz, 0.0F, 0.0F, 1.0F);
                if (c.ry != 0.0F) GlStateManager.rotate(c.ry, 0.0F, 1.0F, 0.0F);
                if (c.rx != 0.0F) GlStateManager.rotate(c.rx, 1.0F, 0.0F, 0.0F);
                GlStateManager.translate(-px, -py, -pz);
            }

            drawBox(c, unit);
            GlStateManager.popMatrix();
        }
    }

    private static void drawBox(CubeDef c, float u) {
        float x0 = (c.x0 - 8.0F) * u;
        float x1 = (c.x1 - 8.0F) * u;
        float y0 = c.y0 * u;
        float y1 = c.y1 * u;
        float z0 = c.z0 * u;
        float z1 = c.z1 * u;

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);

        // Ordre CCW vu de l'exterieur : [TL, BL, BR, TR]
        // north (-Z)
        putQuad(buf, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, c.uvs[0], 0.0F, 0.0F, -1.0F);
        // south (+Z)
        putQuad(buf, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, c.uvs[1], 0.0F, 0.0F, 1.0F);
        // west (-X)
        putQuad(buf, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, c.uvs[2], -1.0F, 0.0F, 0.0F);
        // east (+X)
        putQuad(buf, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, c.uvs[3], 1.0F, 0.0F, 0.0F);
        // up (+Y)
        putQuad(buf, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, c.uvs[4], 0.0F, 1.0F, 0.0F);
        // down (-Y)
        putQuad(buf, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, c.uvs[5], 0.0F, -1.0F, 0.0F);

        tess.draw();
    }

    private static void putQuad(BufferBuilder buf,
                                float x0, float y0, float z0,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float[] uv, float nx, float ny, float nz) {
        buf.pos(x0, y0, z0).tex(uv[0], uv[1]).normal(nx, ny, nz).endVertex();
        buf.pos(x1, y1, z1).tex(uv[0], uv[3]).normal(nx, ny, nz).endVertex();
        buf.pos(x2, y2, z2).tex(uv[2], uv[3]).normal(nx, ny, nz).endVertex();
        buf.pos(x3, y3, z3).tex(uv[2], uv[1]).normal(nx, ny, nz).endVertex();
    }
}
