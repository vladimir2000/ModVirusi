package ru.pandemic.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import ru.pandemic.PandemicMod;
import ru.pandemic.disease.Appearance;

/** Перекрашивает кожу больного игрока в цвет болезни и рисует сыпь. Видно всем. */
public class DiseaseLookLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier SPOTS = Identifier.fromNamespaceAndPath(PandemicMod.MODID, "textures/entity/disease_spots.png");

    private static final Identifier[] MARK_TEX = new Identifier[Appearance.MARKS.length];
    static {
        for (int i = 1; i < MARK_TEX.length; i++)
            MARK_TEX[i] = Identifier.fromNamespaceAndPath(PandemicMod.MODID, "textures/entity/marks/" + Appearance.MARKS[i] + ".png");
    }

    public DiseaseLookLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible) return;
        int[] looks = ClientLook.get(state.id);
        if (looks == null || looks.length == 0) return;
        // несколько болезней — цвета плавно сменяют друг друга каждые 2 секунды
        int idx = (int) (state.ageInTicks / 40f) % looks.length;
        int look = looks[idx];
        int rgb = look & 0xFFFFFF;
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0f);
        Identifier skin = state.skin.body().texturePath();
        collector.order(1).submitModel(getParentModel(), state, poseStack, RenderTypes.entityTranslucent(skin),
                light, overlay, 0x8C000000 | rgb, null, state.outlineColor);
        boolean spots = false;
        for (int l : looks) if ((l & Appearance.SPOTS) != 0) spots = true;
        if (spots) {
            int dark = ((rgb >> 17 & 0x7F) << 16) | ((rgb >> 9 & 0x7F) << 8) | (rgb >> 1 & 0x7F);
            int spotColor = (look & Appearance.SPOTS) != 0 ? 0xFFC01818 : (0xFF000000 | dark);
            collector.order(2).submitModel(getParentModel(), state, poseStack, RenderTypes.entityTranslucent(SPOTS),
                    light, overlay, spotColor, null, state.outlineColor);
        }
        // метки болезней (фурункул, гипс, повязка...) — все сразу, без перекраски
        long seen = 0;
        int order = 3;
        for (int l : looks) {
            int m = Appearance.markOf(l);
            if (m <= 0 || m >= MARK_TEX.length || (seen & (1L << m)) != 0) continue;
            seen |= 1L << m;
            collector.order(order++).submitModel(getParentModel(), state, poseStack, RenderTypes.entityTranslucent(MARK_TEX[m]),
                    light, overlay, 0xFFFFFFFF, null, state.outlineColor);
        }
    }
}
