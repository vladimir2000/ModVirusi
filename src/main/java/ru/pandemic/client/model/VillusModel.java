package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Ворсинка: розовый стебель с утолщением и четырьмя шевелящимися щупальцами. */
public final class VillusModel extends PandemicModel {
    private static final String[] PATHS = {"stalk", "stalk/bulb", "stalk/bulb/t1", "stalk/bulb/t2", "stalk/bulb/t3", "stalk/bulb/t4"};
    private static final int[] TAGS = {6, 8, 6, 6, 6, 6};
    private static final float[] A = {0.100F, 0.150F, 0.200F, 0.200F, 0.200F, 0.200F};
    private static final float[] B = {0.050F, 0.100F, 0.250F, 0.250F, 0.250F, 0.250F};
    private static final float[] PHASE = {0.000F, 0.000F, 0.000F, 1.600F, 3.200F, 4.800F};

    public VillusModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition stalk = root.addOrReplaceChild("stalk", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -8F, -1.5F, 3F, 8F, 3F),
                PartPose.offset(0F, 24F, 0F));
        PartDefinition bulb = stalk.addOrReplaceChild("bulb", CubeListBuilder.create().texOffs(16, 0).addBox(-2.5F, -4F, -2.5F, 5F, 4F, 5F),
                PartPose.offset(0F, -8F, 0F));
        bulb.addOrReplaceChild("t1", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(-1.5F, -4F, -1.5F, -0.3F, 0F, -0.3F));
        bulb.addOrReplaceChild("t2", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(1.5F, -4F, -1.5F, -0.3F, 0F, 0.3F));
        bulb.addOrReplaceChild("t3", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(-1.5F, -4F, 1.5F, 0.3F, 0F, -0.3F));
        bulb.addOrReplaceChild("t4", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, -5F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(1.5F, -4F, 1.5F, 0.3F, 0F, 0.3F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
