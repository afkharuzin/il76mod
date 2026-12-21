package br.il76mod.client;

import br.il76mod.Il76Entity;
import br.il76mod.Il76Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class Il76Renderer extends EntityRenderer<Il76Entity> {
    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(Il76Mod.MODID, "textures/entity/il76.png");
    private static final float SCALE = 2.0F;
    private final Il76Model model;

    public Il76Renderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new Il76Model(ctx.bakeLayer(Il76Model.LAYER));
        this.shadowRadius = 4.0F;
    }

    @Override
    public void render(Il76Entity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        ps.mulPose(Axis.XP.rotationDegrees(-e.getViewXRot(pt)));
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.prevRoll, e.roll)));
        ps.scale(-SCALE, -SCALE, SCALE);
        ps.translate(0.0, -0.125, 0.0);
        model.renderToBuffer(ps, buf.getBuffer(model.renderType(TEX)), light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Il76Entity e) { return TEX; }
}
