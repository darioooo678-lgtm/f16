package de.f16;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.List;

public class MissileRenderer extends EntityRenderer<MissileEntity, MissileRenderer.State> {
    public static class State extends EntityRenderState { float yaw, pitch; }
    private static final List<F16Model.Part> BODY = new ArrayList<>();
    static {
        F16Model.box(BODY, F16Model.WHITE, -.08f,-.08f,-1, .08f,.08f,.8f);
        F16Model.box(BODY, F16Model.BLACK, -.05f,-.05f,.8f, .05f,.05f,1.1f);
        F16Model.box(BODY, F16Model.DARK, -.28f,-.01f,-1, .28f,.01f,-.7f);
        F16Model.box(BODY, F16Model.DARK, -.01f,-.28f,-1, .01f,.28f,-.7f);
    }

    public MissileRenderer(EntityRendererProvider.Context ctx) { super(ctx); }
    @Override public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(MissileEntity e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.yaw = e.getYRot(partial);
        s.pitch = e.getXRot(partial);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-s.yaw));
        pose.mulPose(Axis.XP.rotationDegrees(s.pitch));
        out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(Identifier.fromNamespaceAndPath("f16", "textures/entity/white.png")),
                (p, v) -> F16Renderer.draw(p, v, BODY, s.lightCoords));
        pose.popPose();
        super.submit(s, pose, out, camera);
    }
}
