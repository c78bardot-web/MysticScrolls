package com.mysticscrolls.client;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

/**
 * Modele 3D genere directement depuis infected_cocoon_textured.bbmodel
 * avec les coordonnees UV exactes de l'atlas 256x128.
 */
public class ModelInfectedCocoon {

    public static final int ATLAS_W = 256;
    public static final int ATLAS_H = 128;

    private static final class CubeDef {
        final String name;
        final float x0, y0, z0, x1, y1, z1;
        final float ox, oy, oz;
        final float rx, ry, rz;
        final float animPivotX, animPivotY, animPivotZ;
        final int animGroup;
        final float[][] uvs;

        CubeDef(String name, double x0, double y0, double z0, double x1, double y1, double z1,
                double ox, double oy, double oz, double rx, double ry, double rz,
                double apx, double apy, double apz, int animGroup, float[][] uvs) {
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
            this.animPivotX = (float) apx;
            this.animPivotY = (float) apy;
            this.animPivotZ = (float) apz;
            this.animGroup = animGroup;
            this.uvs = uvs;
        }
    }

    private final List<CubeDef> cubes = new ArrayList<CubeDef>();

    public ModelInfectedCocoon() {
        add("outline_bottom", 4, 0, -3, 12, 3, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{46f/256f, 88f/128f, 62f/256f, 94f/128f}, {64f/256f, 88f/128f, 80f/256f, 94f/128f}, {170f/256f, 88f/128f, 184f/256f, 94f/128f}, {154f/256f, 88f/128f, 168f/256f, 94f/128f}, {48f/256f, 44f/128f, 64f/256f, 58f/128f}, {30f/256f, 44f/128f, 46f/256f, 58f/128f}});
        add("outline_lower", 2, 3, -4, 14, 7, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{182f/256f, 62f/128f, 206f/256f, 70f/128f}, {208f/256f, 62f/128f, 232f/256f, 70f/128f}, {116f/256f, 78f/128f, 132f/256f, 86f/128f}, {98f/256f, 78f/128f, 114f/256f, 86f/128f}, {28f/256f, 26f/128f, 52f/256f, 42f/128f}, {2f/256f, 26f/128f, 26f/256f, 42f/128f}});
        add("outline_body", 1, 7, -4, 15, 18, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{2f/256f, 2f/128f, 30f/256f, 24f/128f}, {32f/256f, 2f/128f, 60f/256f, 24f/128f}, {80f/256f, 2f/128f, 96f/256f, 24f/128f}, {62f/256f, 2f/128f, 78f/256f, 24f/128f}, {216f/256f, 2f/128f, 244f/256f, 18f/128f}, {186f/256f, 2f/128f, 214f/256f, 18f/128f}});
        add("outline_upper", 2, 18, -4, 14, 22, 4, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{2f/256f, 78f/128f, 26f/256f, 86f/128f}, {28f/256f, 78f/128f, 52f/256f, 86f/128f}, {152f/256f, 78f/128f, 168f/256f, 86f/128f}, {134f/256f, 78f/128f, 150f/256f, 86f/128f}, {80f/256f, 26f/128f, 104f/256f, 42f/128f}, {54f/256f, 26f/128f, 78f/256f, 42f/128f}});
        add("outline_crown", 4, 22, -3, 12, 24, 3, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{76f/256f, 96f/128f, 92f/256f, 100f/128f}, {94f/256f, 96f/128f, 110f/256f, 100f/128f}, {158f/256f, 96f/128f, 170f/256f, 100f/128f}, {144f/256f, 96f/128f, 156f/256f, 100f/128f}, {76f/256f, 62f/128f, 92f/256f, 74f/128f}, {58f/256f, 62f/128f, 74f/256f, 74f/128f}});
        add("shell_bottom", 5, 1, -4.5, 11, 4, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{242f/256f, 88f/128f, 254f/256f, 94f/128f}, {2f/256f, 96f/128f, 14f/256f, 102f/128f}, {100f/256f, 88f/128f, 116f/256f, 94f/128f}, {82f/256f, 88f/128f, 98f/256f, 94f/128f}, {16f/256f, 44f/128f, 28f/256f, 60f/128f}, {2f/256f, 44f/128f, 14f/256f, 60f/128f}});
        add("shell_lower", 3, 4, -4.5, 13, 7, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{2f/256f, 88f/128f, 22f/256f, 94f/128f}, {24f/256f, 88f/128f, 44f/256f, 94f/128f}, {136f/256f, 88f/128f, 152f/256f, 94f/128f}, {118f/256f, 88f/128f, 134f/256f, 94f/128f}, {180f/256f, 26f/128f, 200f/256f, 42f/128f}, {158f/256f, 26f/128f, 178f/256f, 42f/128f}});
        add("shell_core", 2, 7, -4.5, 14, 17, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{98f/256f, 2f/128f, 122f/256f, 22f/128f}, {124f/256f, 2f/128f, 148f/256f, 22f/128f}, {168f/256f, 2f/128f, 184f/256f, 22f/128f}, {150f/256f, 2f/128f, 166f/256f, 22f/128f}, {132f/256f, 26f/128f, 156f/256f, 42f/128f}, {106f/256f, 26f/128f, 130f/256f, 42f/128f}});
        add("shell_upper", 3, 17, -4.5, 13, 21, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{54f/256f, 78f/128f, 74f/256f, 86f/128f}, {76f/256f, 78f/128f, 96f/256f, 86f/128f}, {188f/256f, 78f/128f, 204f/256f, 86f/128f}, {170f/256f, 78f/128f, 186f/256f, 86f/128f}, {224f/256f, 26f/128f, 244f/256f, 42f/128f}, {202f/256f, 26f/128f, 222f/256f, 42f/128f}});
        add("shell_crown", 5, 21, -3.5, 11, 23, 3.5, 8, 12, 0, 0, 0, 0, 8, 12, 0, 0, new float[][]{{172f/256f, 96f/128f, 184f/256f, 100f/128f}, {186f/256f, 96f/128f, 198f/256f, 100f/128f}, {128f/256f, 96f/128f, 142f/256f, 100f/128f}, {112f/256f, 96f/128f, 126f/256f, 100f/128f}, {80f/256f, 44f/128f, 92f/256f, 58f/128f}, {66f/256f, 44f/128f, 78f/256f, 58f/128f}});
        add("cavity_lower", 6, 3, -5.4, 10, 6, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0, new float[][]{{16f/256f, 96f/128f, 24f/256f, 102f/128f}, {26f/256f, 96f/128f, 34f/256f, 102f/128f}, {48f/256f, 96f/128f, 50f/256f, 102f/128f}, {44f/256f, 96f/128f, 46f/256f, 102f/128f}, {68f/256f, 104f/128f, 76f/256f, 106f/128f}, {58f/256f, 104f/128f, 66f/256f, 106f/128f}});
        add("cavity_base", 5, 6, -5.4, 11, 9, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0, new float[][]{{186f/256f, 88f/128f, 198f/256f, 94f/128f}, {200f/256f, 88f/128f, 212f/256f, 94f/128f}, {40f/256f, 96f/128f, 42f/256f, 102f/128f}, {36f/256f, 96f/128f, 38f/256f, 102f/128f}, {16f/256f, 104f/128f, 28f/256f, 106f/128f}, {2f/256f, 104f/128f, 14f/256f, 106f/128f}});
        add("cavity_mid", 4, 9, -5.4, 12, 15, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0, new float[][]{{22f/256f, 62f/128f, 38f/256f, 74f/128f}, {40f/256f, 62f/128f, 56f/256f, 74f/128f}, {98f/256f, 62f/128f, 100f/256f, 74f/128f}, {94f/256f, 62f/128f, 96f/256f, 74f/128f}, {238f/256f, 96f/128f, 254f/256f, 98f/128f}, {220f/256f, 96f/128f, 236f/256f, 98f/128f}});
        add("cavity_upper", 5, 15, -5.4, 11, 18, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0, new float[][]{{214f/256f, 88f/128f, 226f/256f, 94f/128f}, {228f/256f, 88f/128f, 240f/256f, 94f/128f}, {56f/256f, 96f/128f, 58f/256f, 102f/128f}, {52f/256f, 96f/128f, 54f/256f, 102f/128f}, {44f/256f, 104f/128f, 56f/256f, 106f/128f}, {30f/256f, 104f/128f, 42f/256f, 106f/128f}});
        add("cavity_tip", 7, 18, -5.4, 9, 20, -4.4, 8, 12, -4.4, 0, 0, 0, 8, 12, -4.4, 0, new float[][]{{200f/256f, 96f/128f, 204f/256f, 100f/128f}, {206f/256f, 96f/128f, 210f/256f, 100f/128f}, {216f/256f, 96f/128f, 218f/256f, 100f/128f}, {212f/256f, 96f/128f, 214f/256f, 100f/128f}, {84f/256f, 104f/128f, 88f/256f, 106f/128f}, {78f/256f, 104f/128f, 82f/256f, 106f/128f}});
        add("left_vine_outer", -1, 3, -6.2, 2, 10, -2.0, 2, 7, -3, 0, 0, 18, 2, 7, -3, -1, new float[][]{{194f/256f, 44f/128f, 200f/256f, 58f/128f}, {202f/256f, 44f/128f, 208f/256f, 58f/128f}, {148f/256f, 44f/128f, 156f/256f, 58f/128f}, {138f/256f, 44f/128f, 146f/256f, 58f/128f}, {214f/256f, 78f/128f, 220f/256f, 86f/128f}, {206f/256f, 78f/128f, 212f/256f, 86f/128f}});
        add("left_vine_curl", 0, 9, -6.4, 3, 16, -2.0, 2, 10, -3, 0, 0, -14, 2, 7, -3, -1, new float[][]{{178f/256f, 44f/128f, 184f/256f, 58f/128f}, {186f/256f, 44f/128f, 192f/256f, 58f/128f}, {105f/256f, 44f/128f, 114f/256f, 58f/128f}, {94f/256f, 44f/128f, 103f/256f, 58f/128f}, {158f/256f, 62f/128f, 164f/256f, 71f/128f}, {150f/256f, 62f/128f, 156f/256f, 71f/128f}});
        add("right_vine_outer", 14, 3, -6.2, 17, 10, -2.0, 14, 7, -3, 0, 0, -18, 14, 7, -3, 1, new float[][]{{226f/256f, 44f/128f, 232f/256f, 58f/128f}, {234f/256f, 44f/128f, 240f/256f, 58f/128f}, {168f/256f, 44f/128f, 176f/256f, 58f/128f}, {158f/256f, 44f/128f, 166f/256f, 58f/128f}, {230f/256f, 78f/128f, 236f/256f, 86f/128f}, {222f/256f, 78f/128f, 228f/256f, 86f/128f}});
        add("right_vine_curl", 13, 9, -6.4, 16, 16, -2.0, 14, 10, -3, 0, 0, 14, 14, 7, -3, 1, new float[][]{{210f/256f, 44f/128f, 216f/256f, 58f/128f}, {218f/256f, 44f/128f, 224f/256f, 58f/128f}, {127f/256f, 44f/128f, 136f/256f, 58f/128f}, {116f/256f, 44f/128f, 125f/256f, 58f/128f}, {174f/256f, 62f/128f, 180f/256f, 71f/128f}, {166f/256f, 62f/128f, 172f/256f, 71f/128f}});
        add("left_vine_light", 0.2, 5, -6.8, 1.3, 12, -6.1, 1, 8, -6, 0, 0, 18, 2, 7, -3, -1, new float[][]{{246f/256f, 44f/128f, 248f/256f, 58f/128f}, {250f/256f, 44f/128f, 252f/256f, 58f/128f}, {2f/256f, 62f/128f, 4f/256f, 76f/128f}, {242f/256f, 44f/128f, 244f/256f, 58f/128f}, {208f/256f, 104f/128f, 210f/256f, 106f/128f}, {204f/256f, 104f/128f, 206f/256f, 106f/128f}});
        add("right_vine_light", 14.7, 5, -6.8, 15.8, 12, -6.1, 15, 8, -6, 0, 0, -18, 14, 7, -3, 1, new float[][]{{10f/256f, 62f/128f, 12f/256f, 76f/128f}, {14f/256f, 62f/128f, 16f/256f, 76f/128f}, {18f/256f, 62f/128f, 20f/256f, 76f/128f}, {6f/256f, 62f/128f, 8f/256f, 76f/128f}, {216f/256f, 104f/128f, 218f/256f, 106f/128f}, {212f/256f, 104f/128f, 214f/256f, 106f/128f}});
        add("center_vine", 7, 0, -7, 9, 5, -2, 8, 2, -3, 0, 0, 0, 8, 2, -3, 0, new float[][]{{132f/256f, 62f/128f, 136f/256f, 72f/128f}, {138f/256f, 62f/128f, 142f/256f, 72f/128f}, {114f/256f, 62f/128f, 124f/256f, 72f/128f}, {102f/256f, 62f/128f, 112f/256f, 72f/128f}, {144f/256f, 62f/128f, 148f/256f, 72f/128f}, {126f/256f, 62f/128f, 130f/256f, 72f/128f}});
        add("center_vine_light", 7.6, 1, -7.2, 8.4, 4, -6.8, 8, 2, -3, 0, 0, 0, 8, 2, -3, 0, new float[][]{{64f/256f, 96f/128f, 66f/256f, 102f/128f}, {68f/256f, 96f/128f, 70f/256f, 102f/128f}, {72f/256f, 96f/128f, 74f/256f, 102f/128f}, {60f/256f, 96f/128f, 62f/256f, 102f/128f}, {200f/256f, 104f/128f, 202f/256f, 106f/128f}, {196f/256f, 104f/128f, 198f/256f, 106f/128f}});
        add("shell_glint", 3.0, 18.0, -6.0, 4.5, 22.0, -5.6, 4, 20, -5.6, 0, 0, 34, 4, 20, -5.6, 0, new float[][]{{238f/256f, 78f/128f, 241f/256f, 86f/128f}, {243f/256f, 78f/128f, 246f/256f, 86f/128f}, {252f/256f, 78f/128f, 254f/256f, 86f/128f}, {248f/256f, 78f/128f, 250f/256f, 86f/128f}, {95f/256f, 104f/128f, 98f/256f, 106f/128f}, {90f/256f, 104f/128f, 93f/256f, 106f/128f}});
        add("blue_spot_upper_left", 2.4, 15.0, -5.8, 3.1, 15.7, -5.2, 2.7, 15.3, -5.5, 0, 0, 0, 2.7, 15.3, -5.5, 0, new float[][]{{156f/256f, 104f/128f, 158f/256f, 106f/128f}, {160f/256f, 104f/128f, 162f/256f, 106f/128f}, {168f/256f, 104f/128f, 170f/256f, 106f/128f}, {152f/256f, 104f/128f, 154f/256f, 106f/128f}, {164f/256f, 104f/128f, 166f/256f, 106f/128f}, {148f/256f, 104f/128f, 150f/256f, 106f/128f}});
        add("blue_spot_upper_right", 12.6, 18.2, -5.4, 13.3, 18.9, -4.8, 13, 18.5, -5, 0, 0, 0, 13, 18.5, -5, 0, new float[][]{{180f/256f, 104f/128f, 182f/256f, 106f/128f}, {184f/256f, 104f/128f, 186f/256f, 106f/128f}, {192f/256f, 104f/128f, 194f/256f, 106f/128f}, {176f/256f, 104f/128f, 178f/256f, 106f/128f}, {188f/256f, 104f/128f, 190f/256f, 106f/128f}, {172f/256f, 104f/128f, 174f/256f, 106f/128f}});
        add("blue_spot_lower_left", 2.1, 10.1, -5.8, 2.8, 10.8, -5.2, 2.4, 10.4, -5.5, 0, 0, 0, 2.4, 10.4, -5.5, 0, new float[][]{{108f/256f, 104f/128f, 110f/256f, 106f/128f}, {112f/256f, 104f/128f, 114f/256f, 106f/128f}, {120f/256f, 104f/128f, 122f/256f, 106f/128f}, {104f/256f, 104f/128f, 106f/256f, 106f/128f}, {116f/256f, 104f/128f, 118f/256f, 106f/128f}, {100f/256f, 104f/128f, 102f/256f, 106f/128f}});
        add("blue_spot_lower_right", 12.0, 11.0, -5.8, 12.8, 11.8, -5.2, 12.4, 11.4, -5.5, 0, 0, 0, 12.4, 11.4, -5.5, 0, new float[][]{{132f/256f, 104f/128f, 134f/256f, 106f/128f}, {136f/256f, 104f/128f, 138f/256f, 106f/128f}, {144f/256f, 104f/128f, 146f/256f, 106f/128f}, {128f/256f, 104f/128f, 130f/256f, 106f/128f}, {140f/256f, 104f/128f, 142f/256f, 106f/128f}, {124f/256f, 104f/128f, 126f/256f, 106f/128f}});
    }

    private void add(String name, double x0, double y0, double z0, double x1, double y1, double z1,
                     double ox, double oy, double oz, double rx, double ry, double rz,
                     double apx, double apy, double apz, int animGroup, float[][] uvs) {
        cubes.add(new CubeDef(name, x0, y0, z0, x1, y1, z1, ox, oy, oz, rx, ry, rz, apx, apy, apz, animGroup, uvs));
    }

    public void render(float ageInTicks, float emergeProgress) {
        float unit = 1.0F / 16.0F;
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
        float u0 = uv[0], v0 = uv[1], u1 = uv[2], v1 = uv[3];
        buf.pos(x0, y0, z0).tex(u0, v0).normal(nx, ny, nz).endVertex();
        buf.pos(x1, y1, z1).tex(u0, v1).normal(nx, ny, nz).endVertex();
        buf.pos(x2, y2, z2).tex(u1, v1).normal(nx, ny, nz).endVertex();
        buf.pos(x3, y3, z3).tex(u1, v0).normal(nx, ny, nz).endVertex();
    }
}
