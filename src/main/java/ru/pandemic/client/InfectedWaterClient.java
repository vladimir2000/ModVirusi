package ru.pandemic.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Vector3f;

/** Внешний вид заразной воды: текстура обычной воды, окрашенная в ядовито-зелёный. */
public final class InfectedWaterClient {
    private InfectedWaterClient() {}

    public static final int COLOR = 0xFF4FC22A;

    public static IClientFluidTypeExtensions create() {
        return new IClientFluidTypeExtensions() {
            @Override
            public int getTintColor() {
                return COLOR;
            }

            @Override
            public Identifier getStillTexture() {
                return Identifier.withDefaultNamespace("block/water_still");
            }

            @Override
            public Identifier getFlowingTexture() {
                return Identifier.withDefaultNamespace("block/water_flow");
            }

            @Override
            public Identifier getOverlayTexture() {
                return Identifier.withDefaultNamespace("block/water_overlay");
            }

            @Override
            public Identifier getRenderOverlayTexture(Minecraft mc) {
                return Identifier.withDefaultNamespace("textures/misc/underwater.png");
            }

            @Override
            public FluidModel getModel(FluidState state, BlockAndTintGetter getter, BlockPos pos, FluidModel vanilla) {
                FluidModel water = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(Fluids.WATER.defaultFluidState());
                // без биомной подкраски: берём наш зелёный цвет
                return new FluidModel(water.layer(), water.stillMaterial(), water.flowingMaterial(), water.overlayMaterial(), null);
            }

            @Override
            public void modifyFogRender(Camera camera, net.minecraft.world.level.material.FogType type, float partialTick,
                                        net.minecraft.client.renderer.fog.FogData data, org.joml.Vector4f color) {
                data.environmentalStart = -2f;
                data.environmentalEnd = 10f;
                data.skyEnd = 10f;
                data.cloudEnd = 10f;
                color.set(0.22f, 0.55f, 0.12f, 1f);
            }

            @Override
            public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                return new Vector3f(0.22f, 0.55f, 0.12f);
            }
        };
    }
}
