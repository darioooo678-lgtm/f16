package de.f16;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import java.util.List;

public class F16Renderer extends EntityRenderer<F16Entity, F16Renderer.State> {
    public static class State extends EntityRenderState {
        float yaw, pitch, roll;
        boolean gear, burner;
    }
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("f16", "textures/entity/white.png");
    private static final int[][] FACES = {{0,1,2,3},{4,7,6,5},{0,4,5,1},{3,2,6,7},{0,3,7,4},{1,5,6,2}};

    public F16Renderer(EntityRendererProvider.Context ctx) { super(ctx); shadowRadius = 2.5f; }

    @Override public State createRenderState() { return new State(); }

    @Override
    protected AABB getBoundingBoxForCulling(F16Entity e) { return e.getBoundingBox().inflate(8); }

    @Override
    public void extractRenderState(F16Entity e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.yaw = e.getYRot(partial);
        s.pitch = e.getXRot(partial);
        s.roll = Mth.lerp(partial, e.rollO, e.roll);
        s.gear = e.onGround() || e.getDeltaMovement().length() < 0.8;
        s.burner = e.throttle > 0.9f || (e.getControllingPassenger() != null && e.getDeltaMovement().length() > 1.9);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, 1.4, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-s.yaw));
        pose.mulPose(Axis.XP.rotationDegrees(s.pitch));
        pose.mulPose(Axis.ZP.rotationDegrees(s.roll));
        pose.translate(0, -1.4, 0);
        int light = s.lightCoords;
        out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE), (p, v) -> {
            draw(p, v, F16Model.AIRFRAME, light);
            curved(p, v, F16Model.HULL, light);
            if (s.gear) draw(p, v, F16Model.GEAR, light);
        });
        out.submitCustomGeometry(pose, RenderTypes.entityTranslucent(WHITE), (p, v) -> {
            curved(p, v, F16Model.GLASS, light);
            if (s.burner) draw(p, v, F16Model.FLAME, 0xF000F0);
        });
        pose.popPose();
        super.submit(s, pose, out, camera);
    }

    private static void curved(PoseStack.Pose pose, VertexConsumer v, List<F16Model.Quad> quads, int light) {
        for (F16Model.Quad quad : quads) for (float[] q : quad.v()) {
            v.addVertex(pose, q[0], q[1], q[2]).setColor(quad.color()).setUv(0.5f, 0.5f)
             .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, q[3], q[4], q[5]);
        }
    }

    static void draw(PoseStack.Pose pose, VertexConsumer v, List<F16Model.Part> parts, int light) {
        for (F16Model.Part part : parts) {
            float[][] p = part.p();
            float[] mid = new float[3];
            for (float[] c : p) for (int i = 0; i < 3; i++) mid[i] += c[i] / 8;
            for (int[] f : FACES) {
                float[] a = p[f[0]], b = p[f[1]], c = p[f[2]], d = p[f[3]];
                // normal from the diagonals, pointing away from the part centre
                float ux = c[0]-a[0], uy = c[1]-a[1], uz = c[2]-a[2], wx = d[0]-b[0], wy = d[1]-b[1], wz = d[2]-b[2];
                float nx = uy*wz-uz*wy, ny = uz*wx-ux*wz, nz = ux*wy-uy*wx;
                float len = Mth.sqrt(nx*nx+ny*ny+nz*nz);
                if (len < 1e-6f) continue;
                if (nx*(a[0]+c[0]-2*mid[0]) + ny*(a[1]+c[1]-2*mid[1]) + nz*(a[2]+c[2]-2*mid[2]) < 0) len = -len;
                for (float[] q : new float[][]{a, b, c, d}) {
                    v.addVertex(pose, q[0], q[1], q[2]).setColor(part.color()).setUv(0.5f, 0.5f)
                     .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx/len, ny/len, nz/len);
                }
            }
        }
    }
}
