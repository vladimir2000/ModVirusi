package ru.pandemic.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.cubemob.Slime;
import ru.pandemic.PandemicMod;
import ru.pandemic.client.model.PandemicModel;

import java.util.function.Function;

/** Рендереры мобов с уникальными моделями. */
public final class PandemicRenderers {
    private PandemicRenderers() {}

    public static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(PandemicMod.MODID, name), "main");
    }

    public static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(PandemicMod.MODID, "textures/entity/" + name + ".png");
    }

    /** Универсальный рендерер: своя модель, текстура, масштаб. */
    public static class Simple<T extends Mob> extends MobRenderer<T, LivingEntityRenderState, PandemicModel> {
        private final Identifier tex;
        private final float scale;
        private final float flip;

        public Simple(EntityRendererProvider.Context ctx, String name, Function<ModelPart, PandemicModel> model,
                      float shadow, float scale, float flip) {
            super(ctx, model.apply(ctx.bakeLayer(layer(name))), shadow * scale);
            this.tex = texture(name);
            this.scale = scale;
            this.flip = flip;
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
            return tex;
        }

        @Override
        protected void scale(LivingEntityRenderState state, PoseStack pose) {
            float s = state.isBaby ? scale * 0.5f : scale;
            pose.scale(s, s, s);
        }

        @Override
        protected float getFlipDegrees() {
            return flip;
        }
    }

    public static class SizedState extends LivingEntityRenderState {
        public int size = 1;
        public float squish;
    }

    /** Бацилла: растёт вместе с размером (как слизень) и «сплющивается» при прыжке. */
    public static class BacillusRenderer<T extends Slime> extends MobRenderer<T, SizedState, PandemicModel> {
        private final Identifier tex = texture("bacillus");

        public BacillusRenderer(EntityRendererProvider.Context ctx, Function<ModelPart, PandemicModel> model) {
            super(ctx, model.apply(ctx.bakeLayer(layer("bacillus"))), 0.35f);
        }

        @Override
        public SizedState createRenderState() {
            return new SizedState();
        }

        @Override
        public void extractRenderState(T entity, SizedState state, float partialTicks) {
            super.extractRenderState(entity, state, partialTicks);
            state.size = entity.getSize();
            state.squish = net.minecraft.util.Mth.lerp(partialTicks, entity.oSquish, entity.squish);
        }

        @Override
        public Identifier getTextureLocation(SizedState state) {
            return tex;
        }

        @Override
        protected float getShadowRadius(SizedState state) {
            return state.size * 0.3f;
        }

        @Override
        protected void scale(SizedState state, PoseStack pose) {
            float s = 0.6f + state.size * 0.55f;
            float sq = state.squish / (state.size * 0.5f + 1f);
            float k = 1f / (sq + 1f);
            pose.scale(k * s, s / k, k * s);
        }
    }
}
