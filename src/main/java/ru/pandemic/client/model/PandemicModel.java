package ru.pandemic.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/** Общая модель мобов «Пандемии»: анимации задаются тегами (см. tools/models.py). */
public class PandemicModel extends EntityModel<LivingEntityRenderState> {
    public static final int HEAD = 0, LEG = 1, ZARM = 2, WING = 3, BUGLEG = 4, WIGGLE = 5, WIGGLEX = 6, BOB = 7, PULSE = 8, PECK = 9, FOLD = 10;
    private static final float DEG = (float) Math.PI / 180f;

    private final ModelPart[] parts;
    private final int[] tags;
    private final float[] a, b, phase;

    protected PandemicModel(ModelPart root, boolean translucent, String[] paths, int[] tags, float[] a, float[] b, float[] phase) {
        super(root, translucent ? RenderTypes::entityTranslucent : RenderTypes::entityCutout);
        this.parts = new ModelPart[paths.length];
        for (int i = 0; i < paths.length; i++) {
            ModelPart p = root;
            for (String n : paths[i].split("/")) p = p.getChild(n);
            this.parts[i] = p;
        }
        this.tags = tags;
        this.a = a;
        this.b = b;
        this.phase = phase;
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float walk = state.walkAnimationPos;
        float speed = Math.min(1f, state.walkAnimationSpeed);
        for (int i = 0; i < parts.length; i++) {
            ModelPart p = parts[i];
            float A = a[i], B = b[i], ph = phase[i];
            switch (tags[i]) {
                case HEAD -> {
                    p.yRot += state.yRot * DEG;
                    p.xRot += state.xRot * DEG;
                }
                case LEG -> p.xRot += Mth.cos(walk * 0.6662f * A + ph) * 1.4f * B * speed;
                case ZARM -> {
                    p.xRot += -1.45f + Mth.sin(t * 0.067f + ph) * 0.06f + Mth.cos(walk * 0.6662f + ph) * 0.3f * speed;
                    p.zRot += Mth.cos(t * 0.09f + ph) * 0.05f;
                }
                case WING -> p.zRot += Mth.sin(t * A + ph) * B;
                case BUGLEG -> {
                    float s = Math.max(speed, 0.08f);
                    p.yRot += Mth.cos(walk * 1.2f * A + ph + t * 0.05f) * B * s;
                    p.zRot += Math.abs(Mth.sin(walk * 0.6f * A + ph)) * 0.25f * speed * Math.signum(p.zRot == 0 ? 1 : p.zRot);
                }
                case WIGGLE -> p.yRot += Mth.sin(t * A + ph) * B;
                case WIGGLEX -> p.xRot += Mth.sin(t * A + ph) * B;
                case BOB -> p.y += Mth.sin(t * A + ph) * B;
                case PULSE -> {
                    float sc = 1f + Mth.sin(t * A + ph) * B;
                    p.xScale = sc;
                    p.yScale = sc;
                    p.zScale = sc;
                }
                case PECK -> {
                    p.z += Mth.sin(walk * 1.3f) * speed * B * 1.5f;
                    p.yRot += state.yRot * DEG;
                }
                case FOLD -> p.zRot += B * (Math.abs(Mth.sin(walk * 0.9f)) * speed * 1.2f + Mth.sin(t * 0.08f) * 0.03f);
                default -> {}
            }
        }
    }
}
