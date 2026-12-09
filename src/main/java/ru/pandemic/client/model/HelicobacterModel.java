package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Хеликобактер: изогнутая палочка с пастью, пятнами и тремя жгутиками. */
public final class HelicobacterModel extends PandemicModel {
    private static final String[] PATHS = {"body0", "body0/body1", "body0/body1/body2", "body0/mouth", "body0/spot1", "body0/spot2", "body0/body1/body2/fA1", "body0/body1/body2/fA1/fA2", "body0/body1/body2/fA1/fA2/fA3", "body0/body1/body2/fA1/fA2/fA3/fA4", "body0/body1/body2/fB1", "body0/body1/body2/fB1/fB2", "body0/body1/body2/fB1/fB2/fB3", "body0/body1/body2/fB1/fB2/fB3/fB4", "body0/body1/body2/fC1", "body0/body1/body2/fC1/fC2", "body0/body1/body2/fC1/fC2/fC3", "body0/body1/body2/fC1/fC2/fC3/fC4"};
    private static final int[] TAGS = {5, 5, 5, 8, 8, 8, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5};
    private static final float[] A = {0.100F, 0.100F, 0.100F, 0.150F, 0.200F, 0.250F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F};
    private static final float[] B = {0.050F, 0.100F, 0.150F, 0.080F, 0.120F, 0.120F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F, 0.350F};
    private static final float[] PHASE = {0.000F, 0.500F, 1.000F, 0.000F, 1.000F, 2.000F, 0.000F, -0.700F, -1.400F, -2.100F, 1.100F, 0.400F, -0.300F, -1.000F, 2.200F, 1.500F, 0.800F, 0.100F};

    public HelicobacterModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition b0 = root.addOrReplaceChild("body0", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -5F, -12F, 10F, 10F, 12F),
                PartPose.offset(0F, 19F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 24).addBox(-5F, -5F, 0F, 10F, 10F, 12F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.2F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(48, 0).addBox(-4F, -4F, 0F, 8F, 8F, 10F),
                PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0.25F, 0F));
        b0.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(48, 20).addBox(-3F, -3F, -2F, 6F, 6F, 2F), PartPose.offset(0F, 0F, -12F));
        b0.addOrReplaceChild("spot1", CubeListBuilder.create().texOffs(86, 0).addBox(-1F, -1F, -0.5F, 2F, 2F, 1F), PartPose.offset(0F, -5.3F, -6F));
        b0.addOrReplaceChild("spot2", CubeListBuilder.create().texOffs(86, 0).addBox(-1F, -1F, -0.5F, 2F, 2F, 1F), PartPose.offset(3F, -5.3F, -3F));
        float[][] starts = {{-2F, 0F, 10F, -0.3F}, {0F, 2F, 10F, 0F}, {2F, 0F, 10F, 0.3F}};
        String[] ids = {"A", "B", "C"};
        for (int c = 0; c < 3; c++) {
            PartDefinition prev = b2.addOrReplaceChild("f" + ids[c] + "1", CubeListBuilder.create().texOffs(96, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F),
                    PartPose.offsetAndRotation(starts[c][0], starts[c][1], starts[c][2], 0F, starts[c][3], 0F));
            for (int i = 2; i <= 4; i++) {
                prev = prev.addOrReplaceChild("f" + ids[c] + i, CubeListBuilder.create().texOffs(96, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F),
                        PartPose.offset(0F, 0F, 6F));
            }
        }
        return LayerDefinition.create(mesh, 128, 64);
    }
}
