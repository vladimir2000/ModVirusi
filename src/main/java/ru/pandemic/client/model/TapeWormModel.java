package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Ленточный червь: голова с крючками и 11 плоских члеников. */
public final class TapeWormModel extends PandemicModel {
    private static final String[] PATHS = {"seg0", "seg0/seg1", "seg0/seg1/seg2", "seg0/seg1/seg2/seg3", "seg0/seg1/seg2/seg3/seg4", "seg0/seg1/seg2/seg3/seg4/seg5", "seg0/seg1/seg2/seg3/seg4/seg5/seg6", "seg0/seg1/seg2/seg3/seg4/seg5/seg6/seg7", "seg0/seg1/seg2/seg3/seg4/seg5/seg6/seg7/seg8", "seg0/seg1/seg2/seg3/seg4/seg5/seg6/seg7/seg8/seg9", "seg0/seg1/seg2/seg3/seg4/seg5/seg6/seg7/seg8/seg9/seg10", "seg0/seg1/seg2/seg3/seg4/seg5/seg6/seg7/seg8/seg9/seg10/seg11", "seg0/hook_l", "seg0/hook_r"};
    private static final int[] TAGS = {5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 99, 99};
    private static final float[] A = {0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 0.300F, 1.000F, 1.000F};
    private static final float[] B = {0.150F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.220F, 0.000F, 0.000F};
    private static final float[] PHASE = {-0.000F, -0.600F, -1.200F, -1.800F, -2.400F, -3.000F, -3.600F, -4.200F, -4.800F, -5.400F, -6.000F, -6.600F, 0.000F, 0.000F};

    public TapeWormModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -4F, 4F, 3F, 4F),
                PartPose.offset(0F, 23F, -14F));
        head.addOrReplaceChild("hook_l", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F), PartPose.offset(-1.5F, -0.5F, -4F));
        head.addOrReplaceChild("hook_r", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F), PartPose.offset(1.5F, -0.5F, -4F));
        PartDefinition prev = head;
        for (int i = 1; i <= 11; i++) {
            CubeListBuilder cb = i <= 6
                    ? CubeListBuilder.create().texOffs(0, 8).addBox(-2.5F, -1F, 0F, 5F, 2F, 3F)
                    : CubeListBuilder.create().texOffs(16, 8).addBox(-2F, -1F, 0F, 4F, 2F, 3F);
            prev = prev.addOrReplaceChild("seg" + i, cb, PartPose.offset(0F, 0F, i == 1 ? 0F : 3F));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }
}
