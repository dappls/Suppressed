package net.dapple.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dapple.SoundSuppressor;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;


public class SculkInnardsModel extends Model<@NotNull Float> {

    static final RenderType RENDER_TYPE = RenderTypes.entityCutout(
            Identifier.fromNamespaceAndPath(SoundSuppressor.MOD_ID, "textures/entity/sculk_innards.png"));

    static final float RISE = 6.0F / 16.0F;
    private static final float PIVOT_Y = 1.0F / 16.0F;

    private static final float DEG_45 = (float) (Math.PI / 4.0);

    public SculkInnardsModel() {
        super(createLayer().bakeRoot(), RenderTypes::entityCutout);
    }

    public void submitScaled(PoseStack poseStack, SubmitNodeCollector collector, float eased,
                      int light, int overlay, int outlineColor,
                      ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        if (eased < 0.01F) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, RISE + PIVOT_Y, 0.0F);
        poseStack.scale(1.0F, eased, 1.0F);
        poseStack.translate(0.0F, -PIVOT_Y, 0.0F);
        collector.submitModel(this, eased, poseStack, RENDER_TYPE, light, overlay, outlineColor, crumblingOverlay);
        poseStack.popPose();
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("slab", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, 1, 3, 10, 2, 10), PartPose.ZERO);
        root.addOrReplaceChild("cross_a", CubeListBuilder.create()
                        .texOffs(52, -6).addBox(0, 0, -3, 0, 8, 6),
                PartPose.offsetAndRotation(8, 3, 8, 0, -DEG_45, 0));
        root.addOrReplaceChild("cross_b", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-3, 0, 0, 6, 8, 0),
                PartPose.offsetAndRotation(8, 3, 8, 0, -DEG_45, 0));
        root.addOrReplaceChild("tendril_1", CubeListBuilder.create()
                        .texOffs(4, 14).addBox(-4, -13, -4, 0, 10, 8),
                PartPose.offsetAndRotation(8, 16, 8, 0, -DEG_45, 0));
        root.addOrReplaceChild("tendril_2", CubeListBuilder.create()
                        .texOffs(4, 14).addBox(4, -13, -4, 0, 10, 8),
                PartPose.offsetAndRotation(8, 16, 8, 0, -DEG_45, 0));
        root.addOrReplaceChild("tendril_3", CubeListBuilder.create()
                        .texOffs(4, 14).addBox(-4, -13, -4, 0, 10, 8),
                PartPose.offsetAndRotation(8, 16, 8, 0, DEG_45, 0));
        root.addOrReplaceChild("tendril_4", CubeListBuilder.create()
                        .texOffs(4, 14).addBox(4, -13, -4, 0, 10, 8),
                PartPose.offsetAndRotation(8, 16, 8, 0, DEG_45, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
