package br.il76mod.client;

import br.il76mod.Il76Entity;
import br.il76mod.Il76Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

/** Modelo em blocos do Ilyushin IL-76: asa alta, 4 motores, cauda em T. */
public class Il76Model extends EntityModel<Il76Entity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Il76Mod.MODID, "il76"), "main");
    private final ModelPart root;

    public Il76Model(ModelPart root) { this.root = root; }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        CubeListBuilder body = CubeListBuilder.create().texOffs(0, 0);
        p.addOrReplaceChild("fuselage", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -12, -48, 12, 12, 96), PartPose.ZERO);
        p.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -10, -56, 10, 9, 8), PartPose.ZERO);
        p.addOrReplaceChild("nav_glass", CubeListBuilder.create().texOffs(0, 112).addBox(-3, -6, -58, 6, 4, 2), PartPose.ZERO);
        p.addOrReplaceChild("cockpit", CubeListBuilder.create().texOffs(0, 112).addBox(-4, -14, -50, 8, 2, 6), PartPose.ZERO);
        p.addOrReplaceChild("wing", CubeListBuilder.create().texOffs(0, 0).addBox(-56, -14, -10, 112, 2, 18), PartPose.ZERO);
        int[] engX = {-40, -24, 20, 36};
        for (int i = 0; i < 4; i++) {
            p.addOrReplaceChild("engine" + i, CubeListBuilder.create().texOffs(0, 112)
                    .addBox(engX[i], -12, -18, 4, 4, 12), PartPose.ZERO);
            p.addOrReplaceChild("pylon" + i, CubeListBuilder.create().texOffs(0, 0)
                    .addBox(engX[i] + 1, -13, -12, 2, 1, 6), PartPose.ZERO);
        }
        p.addOrReplaceChild("tail_cone", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -12, 48, 8, 8, 8), PartPose.ZERO);
        p.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(0, 0).addBox(-1, -34, 36, 2, 22, 16), PartPose.ZERO);
        p.addOrReplaceChild("stabilizer", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -36, 42, 40, 2, 10), PartPose.ZERO);
        p.addOrReplaceChild("gear_l", CubeListBuilder.create().texOffs(0, 112).addBox(-9, -4, -8, 3, 6, 22), PartPose.ZERO);
        p.addOrReplaceChild("gear_r", CubeListBuilder.create().texOffs(0, 112).addBox(6, -4, -8, 3, 6, 22), PartPose.ZERO);
        p.addOrReplaceChild("gear_nose", CubeListBuilder.create().texOffs(0, 112).addBox(-1, 0, -44, 2, 2, 3), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(Il76Entity e, float a, float b, float c, float d, float f) {}

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, int color) {
        root.render(ps, vc, light, overlay, color);
    }
}
