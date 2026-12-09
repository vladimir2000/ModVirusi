package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Пиявка: зелёное тело с хвостом, присоской и двумя жёлтыми глазками. Лежит на земле. */
public final class LeechModel extends PandemicModel {
    private static final String[] PATHS = {"body", "body/tail"};
    // 5 = извивание
    private static final int[] TAGS = {5, 5};
    private static final float[] A = {0.3F, 0.3F};
    private static final float[] B = {0.15F, 0.5F};
    private static final float[] PHASE = {0F, 0.8F};

    public LeechModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -4F, 4F, 4F, 8F)
                        .texOffs(24, 0).addBox(-1.5F, -1.5F, -7F, 3F, 3F, 3F)
                        .texOffs(40, 0).addBox(-1.5F, -1F, -8F, 3F, 2F, 1F)
                        .texOffs(50, 0).addBox(-1.5F, -2.5F, -6.5F, 1F, 1F, 1F)
                        .texOffs(50, 0).addBox(0.5F, -2.5F, -6.5F, 1F, 1F, 1F),
                PartPose.offset(0F, 22F, 0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 8).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F),
                PartPose.offset(0F, 0F, 4F));
        return LayerDefinition.create(mesh, 64, 16);
    }
}
