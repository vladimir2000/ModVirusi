package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Лейкоцит: перламутровый шар с тёмным ядром, ложноножками и рецепторами. */
public final class LeukocyteModel extends PandemicModel {
    private static final String[] PATHS = {"body", "body/nucleus", "body/pod_l", "body/pod_r", "body/pod_b", "body/spike1", "body/spike2", "body/spike3"};
    private static final int[] TAGS = {7, 8, 8, 8, 8, 8, 8, 8};
    private static final float[] A = {0.120F, 0.150F, 0.130F, 0.130F, 0.130F, 0.200F, 0.200F, 0.200F};
    private static final float[] B = {0.350F, 0.080F, 0.120F, 0.120F, 0.120F, 0.150F, 0.150F, 0.150F};
    private static final float[] PHASE = {0.000F, 0.000F, 0.000F, 1.500F, 3.000F, 0.000F, 1.000F, 2.000F};

    public LeukocyteModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4F, -4F, 8F, 8F, 8F),
                PartPose.offset(0F, 20F, 0F));
        body.addOrReplaceChild("nucleus", CubeListBuilder.create().texOffs(32, 0).addBox(-2F, -2F, -1F, 4F, 4F, 1F), PartPose.offset(0F, 0F, -4F));
        body.addOrReplaceChild("pod_l", CubeListBuilder.create().texOffs(32, 8).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(-5.5F, 2F, 0F));
        body.addOrReplaceChild("pod_r", CubeListBuilder.create().texOffs(32, 8).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(5.5F, 2F, 0F));
        body.addOrReplaceChild("pod_b", CubeListBuilder.create().texOffs(32, 8).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(0F, 3F, 5.5F));
        body.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(48, 8).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offset(-2F, -4F, -1F));
        body.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(48, 8).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offset(2F, -4F, 1F));
        body.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(48, 8).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offset(0F, -4F, 2.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
