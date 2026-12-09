package ru.pandemic.client.model;

// АВТОМАТИЧЕСКИ СГЕНЕРИРОВАНО tools/models.py — не редактируйте руками.

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Уникальные модели всех мобов мода «Пандемия». */
public final class PandemicModels {
    private PandemicModels() {}

    public static final class SneezyZombieModel extends PandemicModel {
        private static final String[] PATHS = {"body/scarf_end", "head", "head/nose/snot", "right_arm", "left_arm", "right_leg", "left_leg"};
        private static final int[] TAGS = {6, 0, 8, 2, 2, 1, 1};
        private static final float[] A = {0.15F, 1F, 0.25F, 1F, 1F, 1F, 1F};
        private static final float[] B = {0.12F, 1F, 0.25F, 1F, 1F, 1F, 1F};
        private static final float[] PHASE = {0F, 0F, 0F, 0F, 3.1416F, 0F, 3.1416F};

        public SneezyZombieModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, 0F, -2F, 8F, 12F, 4F),
                    PartPose.offsetAndRotation(0F, 0.5F, 0F, 0.25F, 0F, 0F));
            PartDefinition p_scarf = p_body.addOrReplaceChild("scarf", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, -0.5F, -2.5F, 9F, 2F, 5F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_scarf_end = p_body.addOrReplaceChild("scarf_end", CubeListBuilder.create().texOffs(28, 32).addBox(0F, 0F, 0F, 2F, 6F, 1F),
                    PartPose.offsetAndRotation(1.5F, 1F, -2.6F, -0.2F, 0F, 0.1F));
            PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                    PartPose.offsetAndRotation(0F, 0.5F, -1.5F, 0.15F, 0F, 0F));
            PartDefinition p_nose = p_head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(34, 32).addBox(-1.5F, -4.5F, -6.5F, 3F, 3F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_snot = p_nose.addOrReplaceChild("snot", CubeListBuilder.create().texOffs(58, 32).addBox(-0.5F, -1.5F, -6F, 1F, 3F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-3F, -2F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(-5F, 2.5F, 0F, 0F, 0F, 0F));
            PartDefinition p_tissue = p_right_arm.addOrReplaceChild("tissue", CubeListBuilder.create().texOffs(46, 32).addBox(-2.5F, 9F, -3.5F, 3F, 3F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 16).addBox(-1F, -2F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(5F, 2.5F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(32, 16).addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(-2F, 12F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 16).addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(2F, 12F, 0.5F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 64);
        }
    }

    public static final class PatientZeroModel extends PandemicModel {
        private static final String[] PATHS = {"body/pustule0", "body/pustule1", "body/pustule2", "body/pustule3", "body/pustule4", "body/pustule5", "head", "right_arm", "left_arm", "right_leg", "left_leg"};
        private static final int[] TAGS = {8, 8, 8, 8, 8, 8, 0, 2, 2, 1, 1};
        private static final float[] A = {0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 1F, 1F, 1F, 1F, 1F};
        private static final float[] B = {0.25F, 0.25F, 0.25F, 0.25F, 0.25F, 0.25F, 1F, 1F, 1F, 1F, 1F};
        private static final float[] PHASE = {0F, 1.3F, 2.6F, 3.9F, 5.2F, 6.5F, 0F, 0F, 3.1416F, 0F, 3.1416F};

        public PatientZeroModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, 0F, -4F, 12F, 12F, 8F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0.1F, 0F, 0F));
            PartDefinition p_pustule0 = p_body.addOrReplaceChild("pustule0", CubeListBuilder.create().texOffs(46, 38).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(-5F, 2F, -4.5F, 0F, 0F, 0F));
            PartDefinition p_pustule1 = p_body.addOrReplaceChild("pustule1", CubeListBuilder.create().texOffs(52, 38).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(3F, 6F, -4.5F, 0F, 0F, 0F));
            PartDefinition p_pustule2 = p_body.addOrReplaceChild("pustule2", CubeListBuilder.create().texOffs(58, 38).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(-2F, 8F, -4.5F, 0F, 0F, 0F));
            PartDefinition p_pustule3 = p_body.addOrReplaceChild("pustule3", CubeListBuilder.create().texOffs(0, 54).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(5.5F, 3F, -2F, 0F, 0F, 0F));
            PartDefinition p_pustule4 = p_body.addOrReplaceChild("pustule4", CubeListBuilder.create().texOffs(32, 38).addBox(0F, 0F, 0F, 1F, 2F, 2F),
                    PartPose.offsetAndRotation(-6.5F, 7F, 0F, 0F, 0F, 0F));
            PartDefinition p_pustule5 = p_body.addOrReplaceChild("pustule5", CubeListBuilder.create().texOffs(6, 54).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(1F, 1F, -4.5F, 0F, 0F, 0F));
            PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 38).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                    PartPose.offsetAndRotation(0F, 0F, -1F, 0F, 0F, 0F));
            PartDefinition p_bandage_knot = p_head.addOrReplaceChild("bandage_knot", CubeListBuilder.create().texOffs(38, 38).addBox(3F, -7F, 3F, 2F, 2F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0).addBox(-4F, -2F, -2.5F, 5F, 13F, 5F),
                    PartPose.offsetAndRotation(-7F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_iv = p_right_arm.addOrReplaceChild("iv", CubeListBuilder.create().texOffs(12, 54).addBox(-2F, 3F, -3.5F, 1F, 1F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 20).addBox(-1F, -2F, -2.5F, 5F, 13F, 5F),
                    PartPose.offsetAndRotation(7F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(20, 20).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F),
                    PartPose.offsetAndRotation(-3F, 12F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 20).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F),
                    PartPose.offsetAndRotation(3F, 12F, 0F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 64);
        }
    }

    public static final class PlagueRatModel extends PandemicModel {
        private static final String[] PATHS = {"body", "body/head", "leg0", "leg1", "leg2", "leg3", "body/tail"};
        private static final int[] TAGS = {7, 0, 1, 1, 1, 1, 5};
        private static final float[] A = {0.3F, 1F, 1.6F, 1.6F, 1.6F, 1.6F, 0.3F};
        private static final float[] B = {0.15F, 1F, 0.7F, 0.7F, 0.7F, 0.7F, 0.35F};
        private static final float[] PHASE = {0F, 0F, 0F, 3.1416F, 3.1416F, 0F, 0F};

        public PlagueRatModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -2.5F, -5F, 6F, 5F, 10F),
                    PartPose.offsetAndRotation(0F, 19.5F, 0F, 0F, 0F, 0F));
            PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 15).addBox(-2.5F, -2F, -5F, 5F, 4F, 5F),
                    PartPose.offsetAndRotation(0F, -0.5F, -5F, 0F, 0F, 0F));
            PartDefinition p_snout = p_head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(20, 15).addBox(-1.5F, -0.5F, -7F, 3F, 2F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_nose = p_head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(12, 24).addBox(-0.5F, -0.5F, -7.6F, 1F, 1F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(0, 24).addBox(-1F, -2F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(-2F, -2F, -1.5F, 0F, 0F, -0.3F));
            PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(6, 24).addBox(-1F, -2F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(2F, -2F, -1.5F, 0F, 0F, 0.3F));
            PartDefinition p_leg0 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(30, 15).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                    PartPose.offsetAndRotation(-2F, 22F, -3.5F, 0F, 0F, 0F));
            PartDefinition p_leg1 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(38, 15).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                    PartPose.offsetAndRotation(2F, 22F, -3.5F, 0F, 0F, 0F));
            PartDefinition p_leg2 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(46, 15).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                    PartPose.offsetAndRotation(-2F, 22F, 3.5F, 0F, 0F, 0F));
            PartDefinition p_leg3 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(54, 15).addBox(-1F, 0F, -1F, 2F, 2F, 2F),
                    PartPose.offsetAndRotation(2F, 22F, 3.5F, 0F, 0F, 0F));
            PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 11F),
                    PartPose.offsetAndRotation(0F, -0.5F, 5F, -0.25F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class GiantFleaModel extends PandemicModel {
        private static final String[] PATHS = {"body", "body/head", "body/head/antenna_r", "body/head/antenna_l", "leg0", "leg1", "leg2", "leg3", "thigh_r", "thigh_l"};
        private static final int[] TAGS = {7, 0, 6, 6, 4, 4, 4, 4, 1, 1};
        private static final float[] A = {0.25F, 1F, 0.4F, 0.4F, 1F, 1F, 1F, 1F, 1.5F, 1.5F};
        private static final float[] B = {0.3F, 1F, 0.15F, 0.15F, 0.5F, 0.5F, 0.5F, 0.5F, 0.6F, 0.6F};
        private static final float[] PHASE = {0F, 0F, 0F, 3.1416F, 0F, 1.6F, 3.2F, 4.8F, 0F, 3.1416F};

        public GiantFleaModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -7F, -3.5F, 6F, 8F, 7F),
                    PartPose.offsetAndRotation(0F, 19F, 0F, -0.15F, 0F, 0F));
            PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 15).addBox(-2F, -2F, -3F, 4F, 4F, 3F),
                    PartPose.offsetAndRotation(0F, -4F, -3.5F, 0.3F, 0F, 0F));
            PartDefinition p_mouth = p_head.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(30, 15).addBox(-0.5F, 1F, -3.5F, 1F, 5F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0.5F, 0F, 0F));
            PartDefinition p_antenna_r = p_head.addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(34, 15).addBox(-0.5F, -3F, 0F, 1F, 3F, 1F),
                    PartPose.offsetAndRotation(-1.5F, -2F, -2F, -0.3F, 0F, -0.3F));
            PartDefinition p_antenna_l = p_head.addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(38, 15).addBox(-0.5F, -3F, 0F, 1F, 3F, 1F),
                    PartPose.offsetAndRotation(1.5F, -2F, -2F, -0.3F, 0F, 0.3F));
            PartDefinition p_leg0 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(14, 15).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                    PartPose.offsetAndRotation(-3F, 18F, -2F, 0F, 0F, -0.35F));
            PartDefinition p_leg1 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(18, 15).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                    PartPose.offsetAndRotation(3F, 18F, -2F, 0F, 0F, 0.35F));
            PartDefinition p_leg2 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(22, 15).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                    PartPose.offsetAndRotation(-3F, 18F, 0.5F, 0F, 0F, -0.35F));
            PartDefinition p_leg3 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(26, 15).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F),
                    PartPose.offsetAndRotation(3F, 18F, 0.5F, 0F, 0F, 0.35F));
            PartDefinition p_thigh_r = root.addOrReplaceChild("thigh_r", CubeListBuilder.create().texOffs(34, 0).addBox(-1F, 0F, -1F, 2F, 5F, 3F),
                    PartPose.offsetAndRotation(-3.2F, 15F, 2.5F, -0.9F, 0F, 0.2F));
            PartDefinition p_shin_r = p_thigh_r.addOrReplaceChild("shin_r", CubeListBuilder.create().texOffs(26, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(0F, 4.5F, 1.5F, 1.6F, 0F, 0F));
            PartDefinition p_thigh_l = root.addOrReplaceChild("thigh_l", CubeListBuilder.create().texOffs(44, 0).addBox(-1F, 0F, -1F, 2F, 5F, 3F),
                    PartPose.offsetAndRotation(3.2F, 15F, 2.5F, -0.9F, 0F, -0.2F));
            PartDefinition p_shin_l = p_thigh_l.addOrReplaceChild("shin_l", CubeListBuilder.create().texOffs(30, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(0F, 4.5F, 1.5F, 1.6F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class BacillusModel extends PandemicModel {
        private static final String[] PATHS = {"core", "core/membrane", "core/flagellum0", "core/flagellum1", "core/flagellum2", "core/flagellum3", "core/pilus0", "core/pilus1"};
        private static final int[] TAGS = {7, 8, 5, 5, 5, 5, 6, 6};
        private static final float[] A = {0.15F, 0.2F, 0.9F, 0.9F, 0.9F, 0.9F, 0.6F, 0.6F};
        private static final float[] B = {0.6F, 0.04F, 0.35F, 0.35F, 0.35F, 0.35F, 0.3F, 0.3F};
        private static final float[] PHASE = {0F, 0F, 0F, 1.5F, 3F, 4.5F, 0F, 2F};

        public BacillusModel(ModelPart root) { super(root, true, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -6F, 6F, 6F, 12F),
                    PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
            PartDefinition p_cap_front = p_core.addOrReplaceChild("cap_front", CubeListBuilder.create().texOffs(0, 46).addBox(-2F, -2F, -7F, 4F, 4F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_cap_back = p_core.addOrReplaceChild("cap_back", CubeListBuilder.create().texOffs(10, 46).addBox(-2F, -2F, 6F, 4F, 4F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_membrane = p_core.addOrReplaceChild("membrane", CubeListBuilder.create().texOffs(0, 18).addBox(-3F, -3F, -6F, 6F, 6F, 12F, new CubeDeformation(0.6F)),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_flagellum0 = p_core.addOrReplaceChild("flagellum0", CubeListBuilder.create().texOffs(36, 18).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F),
                    PartPose.offsetAndRotation(-1.5F, -1.5F, 6.5F, -0.18F, -0.225F, 0F));
            PartDefinition p_flagellum1 = p_core.addOrReplaceChild("flagellum1", CubeListBuilder.create().texOffs(0, 36).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F),
                    PartPose.offsetAndRotation(1.5F, -1.5F, 6.5F, -0.18F, 0.225F, 0F));
            PartDefinition p_flagellum2 = p_core.addOrReplaceChild("flagellum2", CubeListBuilder.create().texOffs(20, 36).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F),
                    PartPose.offsetAndRotation(-1.5F, 1.5F, 6.5F, 0.18F, -0.225F, 0F));
            PartDefinition p_flagellum3 = p_core.addOrReplaceChild("flagellum3", CubeListBuilder.create().texOffs(40, 36).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 9F),
                    PartPose.offsetAndRotation(1.5F, 1.5F, 6.5F, 0.18F, 0.225F, 0F));
            PartDefinition p_pilus0 = p_core.addOrReplaceChild("pilus0", CubeListBuilder.create().texOffs(20, 46).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                    PartPose.offsetAndRotation(0F, -3F, -3F, 0F, 0F, 0F));
            PartDefinition p_pilus1 = p_core.addOrReplaceChild("pilus1", CubeListBuilder.create().texOffs(24, 46).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F),
                    PartPose.offsetAndRotation(0F, -3F, 2F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 64);
        }
    }

    public static final class VampireBatModel extends PandemicModel {
        private static final String[] PATHS = {"body", "body/head", "body/wing_r", "body/wing_r/wingtip_r", "body/wing_l", "body/wing_l/wingtip_l"};
        private static final int[] TAGS = {7, 0, 3, 3, 3, 3};
        private static final float[] A = {0.35F, 1F, 1.3F, 1.3F, 1.3F, 1.3F};
        private static final float[] B = {0.8F, 1F, 1F, 0.5F, -1F, -0.5F};
        private static final float[] PHASE = {0F, 0F, 0F, 0.6F, 0F, 0.6F};

        public VampireBatModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0F, -2F, 5F, 7F, 4F),
                    PartPose.offsetAndRotation(0F, 14F, 0F, 0.35F, 0F, 0F));
            PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 0).addBox(-2.5F, -4F, -2.5F, 5F, 4F, 5F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, -0.25F, 0F, 0F));
            PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(52, 11).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                    PartPose.offsetAndRotation(-1.8F, -3F, 0F, 0F, 0F, -0.35F));
            PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(58, 11).addBox(-1F, -5F, -0.5F, 2F, 5F, 1F),
                    PartPose.offsetAndRotation(1.8F, -3F, 0F, 0F, 0F, 0.35F));
            PartDefinition p_fang_r = p_head.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(8, 20).addBox(0F, 0F, 0F, 1F, 2F, 1F),
                    PartPose.offsetAndRotation(-1.5F, -0.5F, -2.6F, 0F, 0F, 0F));
            PartDefinition p_fang_l = p_head.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(12, 20).addBox(0F, 0F, 0F, 1F, 2F, 1F),
                    PartPose.offsetAndRotation(0.5F, -0.5F, -2.6F, 0F, 0F, 0F));
            PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(38, 0).addBox(-9F, 0F, 0F, 9F, 8F, 1F),
                    PartPose.offsetAndRotation(-2.5F, 0.5F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_wingtip_r = p_wing_r.addOrReplaceChild("wingtip_r", CubeListBuilder.create().texOffs(20, 11).addBox(-7F, 0F, 0F, 7F, 6F, 1F),
                    PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 11).addBox(0F, 0F, 0F, 9F, 8F, 1F),
                    PartPose.offsetAndRotation(2.5F, 0.5F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_wingtip_l = p_wing_l.addOrReplaceChild("wingtip_l", CubeListBuilder.create().texOffs(36, 11).addBox(0F, 0F, 0F, 7F, 6F, 1F),
                    PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_feet = p_body.addOrReplaceChild("feet", CubeListBuilder.create().texOffs(0, 20).addBox(-1.5F, 0F, -0.5F, 3F, 3F, 1F),
                    PartPose.offsetAndRotation(0F, 7F, 0F, 0.3F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class MosquitoModel extends PandemicModel {
        private static final String[] PATHS = {"thorax", "thorax/abdomen", "thorax/head", "thorax/head/antenna_r", "thorax/head/antenna_l", "thorax/wing_r", "thorax/wing_l", "thorax/leg0", "thorax/leg1", "thorax/leg2", "thorax/leg3", "thorax/leg4", "thorax/leg5"};
        private static final int[] TAGS = {7, 8, 0, 6, 6, 3, 3, 4, 4, 4, 4, 4, 4};
        private static final float[] A = {0.3F, 0.5F, 1F, 0.5F, 0.5F, 4F, 4F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F};
        private static final float[] B = {0.8F, 0.05F, 1F, 0.1F, 0.1F, 0.6F, -0.6F, 0.15F, 0.15F, 0.15F, 0.15F, 0.15F, 0.15F};
        private static final float[] PHASE = {0F, 0F, 0F, 0F, 1F, 0F, 0F, 0F, 1F, 2F, 3F, 4F, 5F};

        public MosquitoModel(ModelPart root) { super(root, true, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(18, 12).addBox(-2F, -2F, -3F, 4F, 4F, 4F),
                    PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
            PartDefinition p_abdomen = p_thorax.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F),
                    PartPose.offsetAndRotation(0F, 0F, 1F, -0.35F, 0F, 0F));
            PartDefinition p_blood = p_abdomen.addOrReplaceChild("blood", CubeListBuilder.create().texOffs(46, 12).addBox(-1F, -1F, 5F, 2F, 2F, 3F),
                    PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 0F, 0F));
            PartDefinition p_head = p_thorax.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 12).addBox(-1.5F, -1.5F, -3F, 3F, 3F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, -3F, 0.2F, 0F, 0F));
            PartDefinition p_proboscis = p_head.addOrReplaceChild("proboscis", CubeListBuilder.create().texOffs(0, 12).addBox(-0.5F, 0F, -8F, 1F, 1F, 8F),
                    PartPose.offsetAndRotation(0F, 0.5F, -2.5F, 0.5F, 0F, 0F));
            PartDefinition p_antenna_r = p_head.addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(56, 12).addBox(-0.5F, -4F, 0F, 1F, 4F, 1F),
                    PartPose.offsetAndRotation(-1F, -1.5F, -2.5F, -0.4F, 0F, -0.3F));
            PartDefinition p_antenna_l = p_head.addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4F, 0F, 1F, 4F, 1F),
                    PartPose.offsetAndRotation(1F, -1.5F, -2.5F, -0.4F, 0F, 0.3F));
            PartDefinition p_wing_r = p_thorax.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 21).addBox(-11F, 0F, -2F, 11F, 1F, 4F),
                    PartPose.offsetAndRotation(-1.5F, -2F, 0F, 0F, 0.3F, 0F));
            PartDefinition p_wing_l = p_thorax.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(30, 21).addBox(0F, 0F, -2F, 11F, 1F, 4F),
                    PartPose.offsetAndRotation(1.5F, -2F, 0F, 0F, -0.3F, 0F));
            PartDefinition p_leg0 = p_thorax.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, 0F, -0.5F, 1F, 11F, 1F),
                    PartPose.offsetAndRotation(-2F, 1.5F, -2.5F, -0.375F, 0F, -0.6F));
            PartDefinition p_leg1 = p_thorax.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5F, 0F, -0.5F, 1F, 11F, 1F),
                    PartPose.offsetAndRotation(2F, 1.5F, -2.5F, -0.375F, 0F, 0.6F));
            PartDefinition p_leg2 = p_thorax.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, 0F, -0.5F, 1F, 11F, 1F),
                    PartPose.offsetAndRotation(-2F, 1.5F, -1F, 0F, 0F, -0.6F));
            PartDefinition p_leg3 = p_thorax.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, 0F, -0.5F, 1F, 11F, 1F),
                    PartPose.offsetAndRotation(2F, 1.5F, -1F, 0F, 0F, 0.6F));
            PartDefinition p_leg4 = p_thorax.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, 0F, -0.5F, 1F, 11F, 1F),
                    PartPose.offsetAndRotation(-2F, 1.5F, 0.5F, 0.375F, 0F, -0.6F));
            PartDefinition p_leg5 = p_thorax.addOrReplaceChild("leg5", CubeListBuilder.create().texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 11F, 1F),
                    PartPose.offsetAndRotation(2F, 1.5F, 0.5F, 0.375F, 0F, 0.6F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class HouseflyModel extends PandemicModel {
        private static final String[] PATHS = {"thorax", "thorax/abdomen", "thorax/head", "thorax/wing_r", "thorax/wing_l", "thorax/leg0", "thorax/leg1", "thorax/leg2", "thorax/leg3", "thorax/leg4", "thorax/leg5"};
        private static final int[] TAGS = {7, 8, 0, 3, 3, 4, 4, 4, 4, 4, 4};
        private static final float[] A = {0.4F, 0.4F, 1F, 4.5F, 4.5F, 0.3F, 0.3F, 0.3F, 0.3F, 0.3F, 0.3F};
        private static final float[] B = {0.6F, 0.04F, 1F, 0.5F, -0.5F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F};
        private static final float[] PHASE = {0F, 0F, 0F, 0F, 0F, 0F, 1F, 2F, 3F, 4F, 5F};

        public HouseflyModel(ModelPart root) { super(root, true, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -3F, 6F, 5F, 6F),
                    PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
            PartDefinition p_abdomen = p_thorax.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(24, 0).addBox(-2.5F, -2.5F, 0F, 5F, 4F, 6F),
                    PartPose.offsetAndRotation(0F, 0.5F, 3F, -0.2F, 0F, 0F));
            PartDefinition p_head = p_thorax.addOrReplaceChild("head", CubeListBuilder.create().texOffs(8, 11).addBox(-3F, -2.5F, -3F, 6F, 5F, 3F),
                    PartPose.offsetAndRotation(0F, -0.5F, -3F, 0F, 0F, 0F));
            PartDefinition p_eye_r = p_head.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(26, 11).addBox(0F, 0F, 0F, 2F, 4F, 3F),
                    PartPose.offsetAndRotation(-3.2F, -2.5F, -2.8F, 0F, 0F, 0F));
            PartDefinition p_eye_l = p_head.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(36, 11).addBox(0F, 0F, 0F, 2F, 4F, 3F),
                    PartPose.offsetAndRotation(1.2F, -2.5F, -2.8F, 0F, 0F, 0F));
            PartDefinition p_mouth = p_head.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(0, 27).addBox(-1F, 0F, -1F, 2F, 3F, 2F),
                    PartPose.offsetAndRotation(0F, 2F, -2F, 0.3F, 0F, 0F));
            PartDefinition p_wing_r = p_thorax.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 20).addBox(-9F, 0F, -2F, 9F, 1F, 6F),
                    PartPose.offsetAndRotation(-2F, -3F, 0.5F, 0F, 0.5F, 0F));
            PartDefinition p_wing_l = p_thorax.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(30, 20).addBox(0F, 0F, -2F, 9F, 1F, 6F),
                    PartPose.offsetAndRotation(2F, -3F, 0.5F, 0F, -0.5F, 0F));
            PartDefinition p_leg0 = p_thorax.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(46, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(-3F, 1.5F, -2F, -0.4F, 0F, -0.7F));
            PartDefinition p_leg1 = p_thorax.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(50, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(3F, 1.5F, -2F, -0.4F, 0F, 0.7F));
            PartDefinition p_leg2 = p_thorax.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(-3F, 1.5F, 0F, 0F, 0F, -0.7F));
            PartDefinition p_leg3 = p_thorax.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(58, 0).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(3F, 1.5F, 0F, 0F, 0F, 0.7F));
            PartDefinition p_leg4 = p_thorax.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(0, 11).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(-3F, 1.5F, 2F, 0.4F, 0F, -0.7F));
            PartDefinition p_leg5 = p_thorax.addOrReplaceChild("leg5", CubeListBuilder.create().texOffs(4, 11).addBox(-0.5F, 0F, -0.5F, 1F, 8F, 1F),
                    PartPose.offsetAndRotation(3F, 1.5F, 2F, 0.4F, 0F, 0.7F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class TickModel extends PandemicModel {
        private static final String[] PATHS = {"body", "body/head", "leg_r0", "leg_l0", "leg_r1", "leg_l1", "leg_r2", "leg_l2", "leg_r3", "leg_l3"};
        private static final int[] TAGS = {8, 0, 4, 4, 4, 4, 4, 4, 4, 4};
        private static final float[] A = {0.08F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F};
        private static final float[] B = {0.04F, 1F, 0.4F, 0.4F, 0.4F, 0.4F, 0.4F, 0.4F, 0.4F, 0.4F};
        private static final float[] PHASE = {0F, 0F, 0F, 3.1416F, 1.4F, 4.5416F, 2.8F, 5.9416F, 4.2F, 7.3416F};

        public TickModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -3F, -4F, 8F, 4F, 10F),
                    PartPose.offsetAndRotation(0F, 21.5F, 0F, 0F, 0F, 0F));
            PartDefinition p_belly = p_body.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 14).addBox(-3.5F, -2.5F, -3F, 7F, 3F, 8F, new CubeDeformation(0.4F)),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(30, 14).addBox(-1.5F, -1F, -3F, 3F, 2F, 3F),
                    PartPose.offsetAndRotation(0F, -0.5F, -4F, 0.15F, 0F, 0F));
            PartDefinition p_fang_r = p_head.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(42, 14).addBox(-0.5F, 0F, -2F, 1F, 1F, 2F),
                    PartPose.offsetAndRotation(-0.8F, 0F, -3F, 0.3F, 0.2F, 0F));
            PartDefinition p_fang_l = p_head.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(48, 14).addBox(-0.5F, 0F, -2F, 1F, 1F, 2F),
                    PartPose.offsetAndRotation(0.8F, 0F, -3F, 0.3F, -0.2F, 0F));
            PartDefinition p_leg_r0 = root.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(0, 25).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(-4F, 21F, -3F, 0F, 0.45F, -0.45F));
            PartDefinition p_leg_l0 = root.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(14, 25).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(4F, 21F, -3F, 0F, -0.45F, 0.45F));
            PartDefinition p_leg_r1 = root.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(28, 25).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(-4F, 21F, -1F, 0F, 0.15F, -0.45F));
            PartDefinition p_leg_l1 = root.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(42, 25).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(4F, 21F, -1F, 0F, -0.15F, 0.45F));
            PartDefinition p_leg_r2 = root.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 27).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(-4F, 21F, 1F, 0F, -0.15F, -0.45F));
            PartDefinition p_leg_l2 = root.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(14, 27).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(4F, 21F, 1F, 0F, 0.15F, 0.45F));
            PartDefinition p_leg_r3 = root.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(28, 27).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(-4F, 21F, 3F, 0F, -0.45F, -0.45F));
            PartDefinition p_leg_l3 = root.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(42, 27).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F),
                    PartPose.offsetAndRotation(4F, 21F, 3F, 0F, 0.45F, 0.45F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class PigeonModel extends PandemicModel {
        private static final String[] PATHS = {"body", "head", "body/wing_r", "body/wing_l", "body/tail", "leg_r", "leg_l"};
        private static final int[] TAGS = {7, 9, 10, 10, 6, 1, 1};
        private static final float[] A = {0.5F, 1F, 1F, 1F, 0.2F, 1.6F, 1.6F};
        private static final float[] B = {0.15F, 1.2F, 1F, -1F, 0.08F, 0.9F, 0.9F};
        private static final float[] PHASE = {0F, 0F, 0F, 0F, 0F, 0F, 3.1416F};

        public PigeonModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -4F, 6F, 6F, 8F),
                    PartPose.offsetAndRotation(0F, 18F, 0F, -0.2F, 0F, 0F));
            PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 14).addBox(-2F, -4F, -2F, 4F, 4F, 4F),
                    PartPose.offsetAndRotation(0F, -1F, -3F, 0.2F, 0F, 0F));
            PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 14).addBox(-2F, -3F, -2F, 4F, 3F, 4F),
                    PartPose.offsetAndRotation(0F, 13F, -4F, 0F, 0F, 0F));
            PartDefinition p_beak = p_head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, -1.5F, -4F, 1F, 1F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(28, 0).addBox(-1F, 0F, 0F, 1F, 5F, 8F),
                    PartPose.offsetAndRotation(-3F, -2.5F, -3.5F, 0F, 0F, 0F));
            PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(46, 0).addBox(0F, 0F, 0F, 1F, 5F, 8F),
                    PartPose.offsetAndRotation(3F, -2.5F, -3.5F, 0F, 0F, 0F));
            PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 14).addBox(-2.5F, 0F, 0F, 5F, 1F, 5F),
                    PartPose.offsetAndRotation(0F, -2F, 3.5F, -0.25F, 0F, 0F));
            PartDefinition p_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(52, 14).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                    PartPose.offsetAndRotation(-1.5F, 20F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_foot_r = p_leg_r.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(6, 22).addBox(-1F, 3F, -2F, 2F, 1F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(56, 14).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F),
                    PartPose.offsetAndRotation(1.5F, 20F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_foot_l = p_leg_l.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(14, 22).addBox(-1F, 3F, -2F, 2F, 1F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class CockroachModel extends PandemicModel {
        private static final String[] PATHS = {"body", "body/shield/head", "body/shield/head/antenna_r", "body/shield/head/antenna_l", "body/cercus_r", "body/cercus_l", "leg_r0", "leg_l0", "leg_r1", "leg_l1", "leg_r2", "leg_l2"};
        private static final int[] TAGS = {7, 0, 5, 5, 5, 5, 4, 4, 4, 4, 4, 4};
        private static final float[] A = {0.5F, 1F, 0.35F, 0.35F, 0.3F, 0.3F, 1.4F, 1.4F, 1.4F, 1.4F, 1.4F, 1.4F};
        private static final float[] B = {0.08F, 1F, 0.18F, 0.18F, 0.1F, 0.1F, 0.6F, 0.6F, 0.6F, 0.6F, 0.6F, 0.6F};
        private static final float[] PHASE = {0F, 0F, 0F, 2F, 0F, 1F, 0F, 3.1416F, 2.1F, 5.2416F, 4.2F, 7.3416F};

        public CockroachModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 14).addBox(-3F, -2F, -4F, 6F, 2F, 10F),
                    PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
            PartDefinition p_shield = p_body.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(32, 14).addBox(-2.5F, -2F, -3F, 5F, 2F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, -4F, 0F, 0F, 0F));
            PartDefinition p_head = p_shield.addOrReplaceChild("head", CubeListBuilder.create().texOffs(48, 14).addBox(-1.5F, -1F, -2F, 3F, 2F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, -3F, 0.2F, 0F, 0F));
            PartDefinition p_antenna_r = p_head.addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -13F, 1F, 1F, 13F),
                    PartPose.offsetAndRotation(-1F, -0.5F, -1.5F, -0.25F, 0.35F, 0F));
            PartDefinition p_antenna_l = p_head.addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5F, -0.5F, -13F, 1F, 1F, 13F),
                    PartPose.offsetAndRotation(1F, -0.5F, -1.5F, -0.25F, -0.35F, 0F));
            PartDefinition p_cercus_r = p_body.addOrReplaceChild("cercus_r", CubeListBuilder.create().texOffs(0, 26).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F),
                    PartPose.offsetAndRotation(-1.5F, -1F, 6F, 0.2F, -0.4F, 0F));
            PartDefinition p_cercus_l = p_body.addOrReplaceChild("cercus_l", CubeListBuilder.create().texOffs(8, 26).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F),
                    PartPose.offsetAndRotation(1.5F, -1F, 6F, 0.2F, 0.4F, 0F));
            PartDefinition p_leg_r0 = root.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(16, 26).addBox(-5F, 0F, -0.5F, 5F, 1F, 1F),
                    PartPose.offsetAndRotation(-3F, 22.5F, -3F, 0F, 0.36F, -0.4F));
            PartDefinition p_leg_l0 = root.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(28, 26).addBox(0F, 0F, -0.5F, 5F, 1F, 1F),
                    PartPose.offsetAndRotation(3F, 22.5F, -3F, 0F, -0.36F, 0.4F));
            PartDefinition p_leg_r1 = root.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(40, 26).addBox(-5F, 0F, -0.5F, 5F, 1F, 1F),
                    PartPose.offsetAndRotation(-3F, 22.5F, 0F, 0F, 0F, -0.4F));
            PartDefinition p_leg_l1 = root.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(52, 26).addBox(0F, 0F, -0.5F, 5F, 1F, 1F),
                    PartPose.offsetAndRotation(3F, 22.5F, 0F, 0F, 0F, 0.4F));
            PartDefinition p_leg_r2 = root.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 30).addBox(-5F, 0F, -0.5F, 5F, 1F, 1F),
                    PartPose.offsetAndRotation(-3F, 22.5F, 3F, 0F, -0.36F, -0.4F));
            PartDefinition p_leg_l2 = root.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(12, 30).addBox(0F, 0F, -0.5F, 5F, 1F, 1F),
                    PartPose.offsetAndRotation(3F, 22.5F, 3F, 0F, 0.36F, 0.4F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class DoctorModel extends PandemicModel {
        private static final String[] PATHS = {"body/stetho_head", "head", "right_arm", "left_arm", "right_leg", "left_leg"};
        private static final int[] TAGS = {6, 0, 1, 1, 1, 1};
        private static final float[] A = {0.12F, 1F, 1F, 1F, 1F, 1F};
        private static final float[] B = {0.08F, 1F, 0.8F, 0.8F, 1F, 1F};
        private static final float[] PHASE = {0F, 0F, 3.1416F, 0F, 0F, 3.1416F};

        public DoctorModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, 0F, -2F, 8F, 12F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_stetho_l = p_body.addOrReplaceChild("stetho_l", CubeListBuilder.create().texOffs(46, 32).addBox(0F, 0F, 0F, 1F, 6F, 1F),
                    PartPose.offsetAndRotation(-2.5F, 0.2F, -2.6F, 0F, 0F, 0F));
            PartDefinition p_stetho_r = p_body.addOrReplaceChild("stetho_r", CubeListBuilder.create().texOffs(50, 32).addBox(0F, 0F, 0F, 1F, 6F, 1F),
                    PartPose.offsetAndRotation(1.5F, 0.2F, -2.6F, 0F, 0F, 0F));
            PartDefinition p_stetho_head = p_body.addOrReplaceChild("stetho_head", CubeListBuilder.create().texOffs(8, 42).addBox(0F, 0F, 0F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(-0.5F, 6F, -2.8F, 0F, 0F, 0F));
            PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_mirror = p_head.addOrReplaceChild("mirror", CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, -9.2F, -4.6F, 3F, 3F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_mirror_band = p_head.addOrReplaceChild("mirror_band", CubeListBuilder.create().texOffs(0, 32).addBox(-4.3F, -8F, -4.3F, 8.6F, 1F, 8.6F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_nose = p_head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(14, 42).addBox(-1F, -4F, -5F, 2F, 2F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-3F, -2F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(-5F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_syringe = p_right_arm.addOrReplaceChild("syringe", CubeListBuilder.create().texOffs(54, 32).addBox(-1.5F, 9F, -4.5F, 1F, 1F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 16).addBox(-1F, -2F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(5F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_clipboard = p_left_arm.addOrReplaceChild("clipboard", CubeListBuilder.create().texOffs(36, 32).addBox(0.5F, 6F, -3.5F, 1F, 5F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(32, 16).addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(-2F, 12F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 16).addBox(-2F, 0F, -2F, 4F, 12F, 4F),
                    PartPose.offsetAndRotation(2F, 12F, 0F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 64);
        }
    }

    public static final class InfectedSkeletonModel extends PandemicModel {
        private static final String[] PATHS = {"spine/rib0", "spine/rib1", "spine/rib2", "spine/rib3", "spine/heart", "head", "head/drip", "head/jaw", "right_arm", "left_arm", "right_leg", "left_leg", "spine/goo0", "spine/goo1", "spine/goo2"};
        private static final int[] TAGS = {8, 8, 8, 8, 8, 0, 8, 6, 2, 2, 1, 1, 8, 8, 8};
        private static final float[] A = {0.06F, 0.06F, 0.06F, 0.06F, 0.2F, 1F, 0.3F, 0.15F, 1F, 1F, 1F, 1F, 0.15F, 0.15F, 0.15F};
        private static final float[] B = {0.4F, 0.4F, 0.4F, 0.4F, 0.35F, 1F, 0.3F, 0.2F, 1F, 1F, 1F, 1F, 0.3F, 0.3F, 0.3F};
        private static final float[] PHASE = {0F, 0.5F, 1F, 1.5F, 0F, 0F, 0F, 0F, 0F, 3.1416F, 0F, 3.1416F, 0F, 1F, 2F};

        public InfectedSkeletonModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_spine = root.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(32, 0).addBox(-1F, 0F, -1F, 2F, 12F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0.15F, 0F, 0F));
            PartDefinition p_rib0 = p_spine.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(30, 16).addBox(-4F, 0F, -3F, 8F, 1F, 4F),
                    PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_rib1 = p_spine.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(0, 30).addBox(-4F, 0F, -3F, 8F, 1F, 4F),
                    PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
            PartDefinition p_rib2 = p_spine.addOrReplaceChild("rib2", CubeListBuilder.create().texOffs(24, 30).addBox(-4F, 0F, -3F, 8F, 1F, 4F),
                    PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
            PartDefinition p_rib3 = p_spine.addOrReplaceChild("rib3", CubeListBuilder.create().texOffs(0, 35).addBox(-3F, 0F, -3F, 6F, 1F, 4F),
                    PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
            PartDefinition p_heart = p_spine.addOrReplaceChild("heart", CubeListBuilder.create().texOffs(20, 35).addBox(-1.5F, 3F, -2F, 3F, 3F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_pelvis = p_spine.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(30, 35).addBox(-3.5F, 11F, -1.5F, 7F, 2F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F),
                    PartPose.offsetAndRotation(0F, 0F, -0.5F, 0F, 0F, 0F));
            PartDefinition p_drip = p_head.addOrReplaceChild("drip", CubeListBuilder.create().texOffs(12, 40).addBox(0F, 0F, 0F, 1F, 3F, 1F),
                    PartPose.offsetAndRotation(1.5F, -1F, -4.3F, 0F, 0F, 0F));
            PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(8, 16).addBox(-3F, 0F, -4F, 6F, 1F, 5F),
                    PartPose.offsetAndRotation(0F, -0.5F, 0F, 0.1F, 0F, 0F));
            PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0).addBox(-1F, -1F, -1F, 2F, 12F, 2F),
                    PartPose.offsetAndRotation(-5F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_claw = p_right_arm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(50, 35).addBox(-1.5F, 11F, -1.5F, 3F, 2F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -1F, -1F, 2F, 12F, 2F),
                    PartPose.offsetAndRotation(5F, 2F, 0F, 0F, 0F, 0F));
            PartDefinition p_left_claw = p_left_arm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(0, 40).addBox(-1.5F, 11F, -1.5F, 3F, 2F, 3F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 0).addBox(-1F, 0F, -1F, 2F, 12F, 2F),
                    PartPose.offsetAndRotation(-2F, 12F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1F, 0F, -1F, 2F, 12F, 2F),
                    PartPose.offsetAndRotation(2F, 12F, 0.5F, 0F, 0F, 0F));
            PartDefinition p_goo0 = p_spine.addOrReplaceChild("goo0", CubeListBuilder.create().texOffs(16, 40).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                    PartPose.offsetAndRotation(-3.5F, 2.5F, -3.2F, 0F, 0F, 0F));
            PartDefinition p_goo1 = p_spine.addOrReplaceChild("goo1", CubeListBuilder.create().texOffs(22, 40).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                    PartPose.offsetAndRotation(2F, 5.5F, -3.2F, 0F, 0F, 0F));
            PartDefinition p_goo2 = p_spine.addOrReplaceChild("goo2", CubeListBuilder.create().texOffs(28, 40).addBox(0F, 0F, 0F, 2F, 1F, 1F),
                    PartPose.offsetAndRotation(-1F, 8.5F, -3.2F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 64);
        }
    }

    public static final class WormModel extends PandemicModel {
        private static final String[] PATHS = {"seg0", "seg0/seg1", "seg0/seg1/seg2", "seg0/seg1/seg2/seg3", "seg0/seg1/seg2/seg3/seg4", "seg0/seg1/seg2/seg3/seg4/seg5", "seg0/seg1/seg2/seg3/seg4/seg5/seg6", "seg0/seg1/seg2/seg3/seg4/seg5/seg6/seg7"};
        private static final int[] TAGS = {5, 5, 5, 5, 5, 5, 5, 5};
        private static final float[] A = {0.35F, 0.35F, 0.35F, 0.35F, 0.35F, 0.35F, 0.35F, 0.35F};
        private static final float[] B = {0.25F, 0.3F, 0.3F, 0.3F, 0.3F, 0.3F, 0.3F, 0.3F};
        private static final float[] PHASE = {0F, -0.7F, -1.4F, -2.1F, -2.8F, -3.5F, -4.2F, -4.9F};

        public WormModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(0, 0).addBox(-1.25F, -1.25F, -2F, 2.5F, 2.5F, 2F),
                    PartPose.offsetAndRotation(0F, 22.75F, -6F, 0F, 0F, 0F));
            PartDefinition p_seg1 = p_seg0.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(10, 0).addBox(-1.04F, -1.04F, 0F, 2.08F, 2.08F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(20, 0).addBox(-0.98F, -0.98F, 0F, 1.96F, 1.96F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
            PartDefinition p_seg3 = p_seg2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(28, 0).addBox(-0.92F, -0.92F, 0F, 1.84F, 1.84F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
            PartDefinition p_seg4 = p_seg3.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(36, 0).addBox(-0.86F, -0.86F, 0F, 1.72F, 1.72F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
            PartDefinition p_seg5 = p_seg4.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(44, 0).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
            PartDefinition p_seg6 = p_seg5.addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(52, 0).addBox(-0.74F, -0.74F, 0F, 1.48F, 1.48F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
            PartDefinition p_seg7 = p_seg6.addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(0, 5).addBox(-0.68F, -0.68F, 0F, 1.36F, 1.36F, 2F),
                    PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

    public static final class GiantWormModel extends PandemicModel {
        private static final String[] PATHS = {"head", "head/lip", "body0", "body0/body1", "body0/body1/body2", "body0/body1/body2/body3", "body0/body1/body2/body3/body4", "body0/body1/body2/body3/body4/body5", "body0/body1/body2/body3/body4/body5/body6", "body0/body1/body2/body3/body4/body5/body6/body7", "body0/body1/body2/body3/body4/body5/body6/body7/body8", "body0/body1/body2/body3/body4/body5/body6/body7/body8/body9", "head/feeler0", "head/feeler1", "head/feeler2", "head/feeler3", "head/feeler4"};
        private static final int[] TAGS = {0, 8, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6};
        private static final float[] A = {1F, 0.25F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F};
        private static final float[] B = {1F, 0.05F, 0.06F, 0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 0.12F, 0.25F, 0.25F, 0.25F, 0.25F, 0.25F};
        private static final float[] PHASE = {0F, 0F, 0F, -0.6F, -1.2F, -1.8F, -2.4F, -3F, -3.6F, -4.2F, -4.8F, -5.4F, 0F, 1.3F, 2.6F, 3.9F, 5.2F};

        public GiantWormModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -5.5F, -5F, 11F, 11F, 5F),
                    PartPose.offsetAndRotation(0F, 18.5F, -16F, 0F, 0F, 0F));
            PartDefinition p_lip = p_head.addOrReplaceChild("lip", CubeListBuilder.create().texOffs(28, 16).addBox(-6F, -6F, -5.5F, 12F, 12F, 1F),
                    PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
            PartDefinition p_body0 = root.addOrReplaceChild("body0", CubeListBuilder.create().texOffs(32, 0).addBox(-5F, -5F, 0F, 10F, 10F, 4F),
                    PartPose.offsetAndRotation(0F, 18.5F, -16F, 0F, 0F, 0F));
            PartDefinition p_body1 = p_body0.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 16).addBox(-4.7F, -4.7F, 0F, 9.4F, 9.4F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body2 = p_body1.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 30).addBox(-4.4F, -4.4F, 0F, 8.8F, 8.8F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body3 = p_body2.addOrReplaceChild("body3", CubeListBuilder.create().texOffs(26, 30).addBox(-4.1F, -4.1F, 0F, 8.2F, 8.2F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body4 = p_body3.addOrReplaceChild("body4", CubeListBuilder.create().texOffs(0, 43).addBox(-3.8F, -3.8F, 0F, 7.6F, 7.6F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body5 = p_body4.addOrReplaceChild("body5", CubeListBuilder.create().texOffs(24, 43).addBox(-3.5F, -3.5F, 0F, 7F, 7F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body6 = p_body5.addOrReplaceChild("body6", CubeListBuilder.create().texOffs(0, 55).addBox(-3.2F, -3.2F, 0F, 6.4F, 6.4F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body7 = p_body6.addOrReplaceChild("body7", CubeListBuilder.create().texOffs(22, 55).addBox(-2.9F, -2.9F, 0F, 5.8F, 5.8F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body8 = p_body7.addOrReplaceChild("body8", CubeListBuilder.create().texOffs(42, 55).addBox(-2.6F, -2.6F, 0F, 5.2F, 5.2F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_body9 = p_body8.addOrReplaceChild("body9", CubeListBuilder.create().texOffs(0, 66).addBox(-2.3F, -2.3F, 0F, 4.6F, 4.6F, 4F),
                    PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0F, 0F));
            PartDefinition p_feeler0 = p_head.addOrReplaceChild("feeler0", CubeListBuilder.create().texOffs(18, 66).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                    PartPose.offsetAndRotation(-5F, -3F, -5F, -0.18F, -0.3F, 0F));
            PartDefinition p_feeler1 = p_head.addOrReplaceChild("feeler1", CubeListBuilder.create().texOffs(30, 66).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                    PartPose.offsetAndRotation(5F, -3F, -5F, -0.18F, 0.3F, 0F));
            PartDefinition p_feeler2 = p_head.addOrReplaceChild("feeler2", CubeListBuilder.create().texOffs(42, 66).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                    PartPose.offsetAndRotation(-4F, 4F, -5F, 0.24F, -0.24F, 0F));
            PartDefinition p_feeler3 = p_head.addOrReplaceChild("feeler3", CubeListBuilder.create().texOffs(0, 75).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                    PartPose.offsetAndRotation(4F, 4F, -5F, 0.24F, 0.24F, 0F));
            PartDefinition p_feeler4 = p_head.addOrReplaceChild("feeler4", CubeListBuilder.create().texOffs(12, 75).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 5F),
                    PartPose.offsetAndRotation(0F, -5.5F, -5F, -0.33F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 128);
        }
    }

    public static final class PoopModel extends PandemicModel {
        private static final String[] PATHS = {"base", "base/mid", "base/mid/top", "base/mid/top/tip", "base/mid/top/tip/fly_r", "base/mid/top/tip/fly_l"};
        private static final int[] TAGS = {7, 5, 5, 6, 7, 7};
        private static final float[] A = {0.6F, 0.4F, 0.5F, 0.7F, 1.6F, 1.4F};
        private static final float[] B = {0.4F, 0.1F, 0.15F, 0.2F, 1F, 1F};
        private static final float[] PHASE = {0F, 0F, 1F, 2F, 0F, 2F};

        public PoopModel(ModelPart root) { super(root, false, PATHS, TAGS, A, B, PHASE); }

        public static LayerDefinition createBodyLayer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            PartDefinition p_base = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -3F, -4F, 8F, 3F, 8F),
                    PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
            PartDefinition p_mid = p_base.addOrReplaceChild("mid", CubeListBuilder.create().texOffs(32, 0).addBox(-3F, -3F, -3F, 6F, 3F, 6F),
                    PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));
            PartDefinition p_top = p_mid.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 11).addBox(-2F, -2F, -2F, 4F, 2F, 4F),
                    PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));
            PartDefinition p_tip = p_top.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(16, 11).addBox(-1F, -2F, -1F, 2F, 2F, 2F),
                    PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, 0.3F));
            PartDefinition p_fly_r = p_tip.addOrReplaceChild("fly_r", CubeListBuilder.create().texOffs(24, 11).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                    PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, 0F));
            PartDefinition p_fly_l = p_tip.addOrReplaceChild("fly_l", CubeListBuilder.create().texOffs(28, 11).addBox(0F, 0F, 0F, 1F, 1F, 1F),
                    PartPose.offsetAndRotation(3F, -3F, 1F, 0F, 0F, 0F));
            return LayerDefinition.create(mesh, 64, 32);
        }
    }

}
