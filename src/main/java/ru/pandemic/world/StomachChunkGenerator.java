package ru.pandemic.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import org.jspecify.annotations.Nullable;
import ru.pandemic.PandemicMod;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Генератор Желудка: сплошное мясо с извилистыми кишками. Три зоны:
 * Желудок (кислота в камерах, безоар), Тонкая кишка (ворсинки), Толстая кишка (метан).
 * Везде: жёлчные камни, сундуки с непереваренным и гнёзда глист.
 */
public class StomachChunkGenerator extends FlatLevelSource {
    public static final MapCodec<StomachChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(FlatLevelGeneratorSettings.CODEC.fieldOf("settings").forGetter(FlatLevelSource::settings))
                    .apply(i, i.stable(StomachChunkGenerator::new)));

    public StomachChunkGenerator(FlatLevelGeneratorSettings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState, StructureManager structureManager,
                                                       BiomeManager biomeManager, @Nullable WorldGenRegion region, Set<Holder<Biome>> possibleBiomes) {
        return super.buildTerrain(chunk, blender, randomState, structureManager, biomeManager, region, possibleBiomes).thenApply(c -> {
            carve(c);
            return c;
        });
    }

    public static void carve(ChunkAccess chunk) {
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        BlockState air = PandemicMod.CAVITY.get().defaultBlockState();
        BlockState wall = PandemicMod.INTESTINE_WALL.get().defaultBlockState();
        BlockState fat = PandemicMod.FAT_BLOCK.get().defaultBlockState();
        BlockState polyp = PandemicMod.GLOWING_POLYP.get().defaultBlockState();
        BlockState worms = PandemicMod.WORM_BLOCK.get().defaultBlockState();
        BlockState acid = PandemicMod.ACID.get().defaultBlockState();
        BlockState methane = PandemicMod.METHANE.get().defaultBlockState();
        BlockState bezoar = PandemicMod.BEZOAR_ORE.get().defaultBlockState();
        BlockState gallstone = PandemicMod.GALLSTONE_ORE.get().defaultBlockState();
        Heightmap ocean = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = x0 + dx, z = z0 + dz;
                int zone = Zones.of(x, z);
                for (int y = Intestine.MIN_Y; y <= Intestine.MAX_Y; y++) {
                    double d = Intestine.depth(x, y, z);
                    if (d > 1.7) continue;
                    p.set(dx, y, dz);
                    BlockState s;
                    if (d < 0) {
                        s = air;
                        if (zone == Zones.STOMACH) {
                            double[] ch = StomachFeatures.chamber(x, y, z);
                            if (ch != null && y <= ch[1] - 4) s = acid;
                        } else if (zone == Zones.COLON && d < -1.5
                                && Intestine.noise((x >> 2) + 917, (y >> 2) + 5, (z >> 2) - 331) < 0.10) {
                            s = methane;
                        }
                    } else {
                        double n = Intestine.noise(x, y, z);
                        s = n < 0.035 ? polyp : n < 0.045 ? worms : n < 0.20 ? fat : wall;
                        if (s == wall && d < 1.2) {
                            double n2 = Intestine.noise(x + 4099, y + 13, z - 911);
                            if (zone == Zones.STOMACH && n2 < 0.010) s = bezoar;
                            else if (n2 >= 0.010 && n2 < 0.020) s = gallstone;
                        }
                    }
                    chunk.setBlockState(p, s);
                    ocean.update(dx, y, dz, s);
                    surface.update(dx, y, dz, s);
                }
            }
        }
        // сундук с непереваренным и гнездо глист на полу труб
        if (Intestine.noise(x0 + 3, 1, z0 + 5) < 0.05) placeOnFloor(chunk, 8, 8, PandemicMod.UNDIGESTED_CHEST.get().defaultBlockState());
        if (Intestine.noise(x0 + 9, 2, z0 - 3) < 0.07) placeOnFloor(chunk, 5, 10, PandemicMod.WORM_NEST.get().defaultBlockState());
    }

    private static void placeOnFloor(ChunkAccess chunk, int dx, int dz, BlockState what) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Intestine.MAX_Y; y > Intestine.MIN_Y + 1; y--) {
            p.set(dx, y, dz);
            if (!chunk.getBlockState(p).is(PandemicMod.CAVITY.get())) continue;
            p.set(dx, y - 1, dz);
            BlockState below = chunk.getBlockState(p);
            if (below.is(PandemicMod.INTESTINE_WALL.get()) || below.is(PandemicMod.FAT_BLOCK.get()) || below.is(PandemicMod.WORM_BLOCK.get())) {
                p.set(dx, y, dz);
                chunk.setBlockState(p, what);
                return;
            }
        }
    }
}
