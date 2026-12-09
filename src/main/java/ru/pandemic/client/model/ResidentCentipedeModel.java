package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Жительская многоножка: три жителя, сшитые «рот к заду». */
public class ResidentCentipedeModel extends PandemicModel {
    private static final String[] PATHS = {"head0", "body0", "arm_r0", "leg_r0", "arm_l0", "leg_l0", "head1", "body1", "arm_r1", "leg_r1", "arm_l1", "leg_l1", "head2", "body2", "arm_r2", "leg_r2", "arm_l2", "leg_l2"};
    private static final int[] TAGS = {0, 7, 1, 1, 1, 1, 6, 7, 1, 1, 1, 1, 6, 7, 1, 1, 1, 1};
    private static final float[] A = {1F, 0.5F, 1F, 1F, 1F, 1F, 0.05F, 0.6F, 1F, 1F, 1F, 1F, 0.05F, 0.7F, 1F, 1F, 1F, 1F};
    private static final float[] B = {1F, 0.6F, 0.7F, 0.7F, 0.7F, 0.7F, 0.08F, 0.6F, 0.7F, 0.7F, 0.7F, 0.7F, 0.08F, 0.6F, 0.7F, 0.7F, 0.7F, 0.7F};
    private static final float[] PHASE = {0F, 0F, 0F, 3.1416F, 3.1416F, 6.2832F, 1.1F, 1.3F, 1.1F, 4.2416F, 4.2416F, 7.3832F, 2.2F, 2.6F, 2.2F, 5.3416F, 5.3416F, 8.4832F};

    public ResidentCentipedeModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head0", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, 0F, 0F, 8F, 10F, 8F),
                PartPose.offsetAndRotation(0F, 7F, -30F, 0F, 0F, 0F));
        root.addOrReplaceChild("nose0", CubeListBuilder.create().texOffs(48, 126).addBox(-1F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 12F, -32F, 0F, 0F, 0F));
        root.addOrReplaceChild("body0", CubeListBuilder.create().texOffs(0, 18).addBox(-4F, 0F, 0F, 8F, 6F, 12F),
                PartPose.offsetAndRotation(0F, 12F, -22F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_r0", CubeListBuilder.create().texOffs(40, 90).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.5F, 18F, -19.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(52, 90).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.5F, 18F, -12.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_l0", CubeListBuilder.create().texOffs(0, 108).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.5F, 18F, -19.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(12, 108).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.5F, 18F, -12.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("stitch0", CubeListBuilder.create().texOffs(24, 108).addBox(-4.5F, 0F, -1F, 9F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 11.5F, -10F, 0F, 0F, 0F));
        root.addOrReplaceChild("head1", CubeListBuilder.create().texOffs(0, 36).addBox(-4F, 0F, 0F, 8F, 10F, 8F),
                PartPose.offsetAndRotation(0F, 7F, -10F, 0F, 0F, 0F));
        root.addOrReplaceChild("nose1", CubeListBuilder.create().texOffs(56, 126).addBox(-1F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 12F, -12F, 0F, 0F, 0F));
        root.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 54).addBox(-4F, 0F, 0F, 8F, 6F, 12F),
                PartPose.offsetAndRotation(0F, 12F, -2F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_r1", CubeListBuilder.create().texOffs(46, 108).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.5F, 18F, 0.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(0, 117).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.5F, 18F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_l1", CubeListBuilder.create().texOffs(12, 117).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.5F, 18F, 0.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(24, 117).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.5F, 18F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("stitch1", CubeListBuilder.create().texOffs(36, 117).addBox(-4.5F, 0F, -1F, 9F, 7F, 2F),
                PartPose.offsetAndRotation(0F, 11.5F, 10F, 0F, 0F, 0F));
        root.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(0, 72).addBox(-4F, 0F, 0F, 8F, 10F, 8F),
                PartPose.offsetAndRotation(0F, 7F, 10F, 0F, 0F, 0F));
        root.addOrReplaceChild("nose2", CubeListBuilder.create().texOffs(0, 135).addBox(-1F, 0F, 0F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0F, 12F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 90).addBox(-4F, 0F, 0F, 8F, 6F, 12F),
                PartPose.offsetAndRotation(0F, 12F, 18F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_r2", CubeListBuilder.create().texOffs(0, 126).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.5F, 18F, 20.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(12, 126).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(-5.5F, 18F, 27.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_l2", CubeListBuilder.create().texOffs(24, 126).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.5F, 18F, 20.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(36, 126).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offsetAndRotation(5.5F, 18F, 27.5F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 256);
    }
}
