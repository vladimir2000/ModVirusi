package ru.pandemic.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Опухоль: красное мясо с буграми, глазом, ртом и тремя ножками. Стоит на земле. */
public final class TumorMobModel extends PandemicModel {
    private static final String[] PATHS = {"body", "body/lump1", "body/lump2", "body/lump3", "body/leg1", "body/leg2", "body/leg3"};
    // 7 = покачивание, 8 = пульсация, 1 = ходьба ногами
    private static final int[] TAGS = {7, 8, 8, 8, 1, 1, 1};
    private static final float[] A = {0.15F, 0.12F, 0.15F, 0.18F, 1.6F, 1.6F, 1.6F};
    private static final float[] B = {0.3F, 0.12F, 0.15F, 0.18F, 0.7F, 0.7F, 0.7F};
    private static final float[] PHASE = {0F, 0F, 1.0F, 2.1F, 0F, 3.1416F, 0F};

    public TumorMobModel(ModelPart root) {
        super(root, false, PATHS, TAGS, A, B, PHASE);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -6F, -4F, 8F, 6F, 8F)
                        .texOffs(48, 0).addBox(-1F, -4F, -5F, 2F, 2F, 1F)
                        .texOffs(48, 4).addBox(-2F, -1.5F, -5F, 4F, 2F, 1F),
                PartPose.offset(0F, 21F, 0F));
        body.addOrReplaceChild("lump1", CubeListBuilder.create().texOffs(32, 0).addBox(-2F, -3F, -2F, 4F, 3F, 4F),
                PartPose.offset(-1.5F, -6F, -1.5F));
        body.addOrReplaceChild("lump2", CubeListBuilder.create().texOffs(32, 0).addBox(-1.5F, -3F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(2F, -6F, 2F));
        body.addOrReplaceChild("lump3", CubeListBuilder.create().texOffs(32, 0).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                PartPose.offset(2.5F, -6F, -2.5F));
        body.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offset(-2F, 0F, -2F));
        body.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offset(2F, 0F, 2F));
        body.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                PartPose.offset(2F, 0F, -2F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
