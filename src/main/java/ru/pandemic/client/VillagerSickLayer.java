package ru.pandemic.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

/** Больной житель окрашивается в цвет своей болезни (зелёный, жёлтый, синий...). */
public class VillagerSickLayer extends RenderLayer<VillagerRenderState, VillagerModel> {
    private static final Identifier ADULT = Identifier.withDefaultNamespace("textures/entity/villager/villager.png");
    private static final Identifier BABY = Identifier.withDefaultNamespace("textures/entity/villager/villager_baby.png");

    public VillagerSickLayer(RenderLayerParent<VillagerRenderState, VillagerModel> parent) {
        super(parent);
    }

    /** У состояния рендера нет id сущности — ищем больного жителя по позиции. */
    private static int[] find(VillagerRenderState state) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        for (Integer id : ClientLook.ids()) {
            Entity e = level.getEntity(id);
            if (!(e instanceof Villager)) continue;
            double dx = e.getX() - state.x, dy = e.getY() - state.y, dz = e.getZ() - state.z;
            if (dx * dx + dy * dy + dz * dz < 0.5) return ClientLook.get(id);
        }
        return null;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, VillagerRenderState state, float yRot, float xRot) {
        if (state.isInvisible) return;
        int[] looks = find(state);
        if (looks == null || looks.length == 0) return;
        int rgb = looks[0] & 0xFFFFFF;
        // лёгкое «дыхание» цвета, чтобы было видно, что житель болен
        int alpha = 0x60 + (int) (0x30 * (0.5 + 0.5 * Math.sin(state.ageInTicks * 0.15)));
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0f);
        collector.order(1).submitModel(getParentModel(), state, poseStack, RenderTypes.entityTranslucent(state.isBaby ? BABY : ADULT),
                light, overlay, (alpha << 24) | rgb, null, state.outlineColor);
    }
}
