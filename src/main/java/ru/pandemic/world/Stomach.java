package ru.pandemic.world;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import ru.pandemic.PandemicMod;
import ru.pandemic.block.StomachPortalBlock;
import ru.pandemic.entity.GiantWorm;

import java.util.Set;

/** Измерение «Желудок»: портал из блоков глистов, перемещение туда и обратно, появление босса. */
public final class Stomach {
    private Stomach() {}

    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(PandemicMod.MODID, "stomach"));
    private static final String RETURN = "pandemic_stomach_return";

    public static void register() {
        PlayerInteractEvent.RightClickBlock.BUS.addListener(Stomach::onRightClick);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(Stomach::onPlayerTick);
    }


    // ------------------------------------------------------------------ зажигание портала
    private static boolean onRightClick(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) return false;
        Level level = event.getLevel();
        if (!level.getBlockState(event.getPos()).is(PandemicMod.WORM_BLOCK.get())) return false;
        BlockPos start = event.getPos().relative(event.getHitVec().getDirection());
        Frame f = Frame.find(level, start, Direction.Axis.X);
        if (f == null) f = Frame.find(level, start, Direction.Axis.Z);
        if (f == null) return false;
        if (!level.isClientSide()) {
            f.fill(level);
            level.playSound(null, start, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1f, 0.8f);
            level.playSound(null, start, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 1.2f, 0.5f);
            if (stack.is(Items.FIRE_CHARGE)) stack.shrink(1);
            else stack.hurtAndBreak(1, event.getEntity(), event.getHand().asEquipmentSlot());
            event.getEntity().sendSystemMessage(Component.literal("☣ Портал в Желудок открыт. Внутри пахнет... не очень.").withStyle(ChatFormatting.GOLD));
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        return true;
    }

    /** Прямоугольная рамка из блоков глистов (внутри 2..21 x 3..21). */
    public record Frame(BlockPos bottomLeft, Direction.Axis axis, int width, int height) {
        static boolean frame(LevelAccessor l, BlockPos p) { return l.getBlockState(p).is(PandemicMod.WORM_BLOCK.get()); }

        static boolean empty(LevelAccessor l, BlockPos p) {
            BlockState s = l.getBlockState(p);
            return s.isAir() || s.is(PandemicMod.CAVITY.get()) || s.is(Blocks.FIRE) || s.is(PandemicMod.STOMACH_PORTAL.get());
        }

        public static Frame find(LevelAccessor l, BlockPos start, Direction.Axis axis) {
            if (!empty(l, start)) return null;
            Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
            BlockPos b = start;
            for (int i = 0; i < 21 && empty(l, b.below()); i++) b = b.below();
            if (!frame(l, b.below())) return null;
            BlockPos left = b;
            for (int i = 0; i < 21 && empty(l, left.relative(right.getOpposite())); i++) left = left.relative(right.getOpposite());
            if (!frame(l, left.relative(right.getOpposite()))) return null;
            int w = 0;
            while (w < 22 && empty(l, left.relative(right, w))) w++;
            if (w < 2 || w > 21 || !frame(l, left.relative(right, w))) return null;
            int h = 0;
            while (h < 22 && empty(l, left.above(h))) h++;
            if (h < 3 || h > 21 || !frame(l, left.above(h))) return null;
            for (int i = 0; i < w; i++) {
                if (!frame(l, left.relative(right, i).below()) || !frame(l, left.relative(right, i).above(h))) return null;
                for (int j = 0; j < h; j++) if (!empty(l, left.relative(right, i).above(j))) return null;
            }
            for (int j = 0; j < h; j++) {
                if (!frame(l, left.relative(right.getOpposite()).above(j)) || !frame(l, left.relative(right, w).above(j))) return null;
            }
            return new Frame(left, axis, w, h);
        }

        public void fill(LevelAccessor l) {
            Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
            BlockState portal = PandemicMod.STOMACH_PORTAL.get().defaultBlockState().setValue(StomachPortalBlock.AXIS, axis);
            for (int i = 0; i < width; i++)
                for (int j = 0; j < height; j++) l.setBlock(bottomLeft.relative(right, i).above(j), portal, 18);
        }
    }

    // ------------------------------------------------------------------ перемещение
    public static TeleportTransition destination(ServerLevel current, Entity entity, BlockPos portalPos) {
        if (!(entity instanceof ServerPlayer p)) return null;
        var server = current.getServer();
        if (current.dimension() == LEVEL) {
            ServerLevel back = server.overworld();
            Vec3 pos;
            var tag = p.getPersistentData();
            if (tag.contains(RETURN + "_x")) {
                pos = new Vec3(tag.getDoubleOr(RETURN + "_x", 0), tag.getDoubleOr(RETURN + "_y", 64), tag.getDoubleOr(RETURN + "_z", 0));
            } else {
                BlockPos s = back.getRespawnData().pos();
                pos = Vec3.atBottomCenterOf(back.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s));
            }
            p.sendSystemMessage(Component.literal("Вас... вывели наружу естественным путём. Фу.").withStyle(ChatFormatting.GRAY));
            return new TeleportTransition(back, pos, Vec3.ZERO, p.getYRot(), p.getXRot(), Set.of(), TeleportTransition.PLAY_PORTAL_SOUND);
        }
        ServerLevel stomach = server.getLevel(LEVEL);
        if (stomach == null) return null;
        var tag = p.getPersistentData();
        tag.putDouble(RETURN + "_x", p.getX());
        tag.putDouble(RETURN + "_y", p.getY());
        tag.putDouble(RETURN + "_z", p.getZ());
        BlockPos arrive = arrivalPortal(stomach, portalPos.getX(), portalPos.getZ());
        p.sendSystemMessage(Component.literal("☣ Вы в Желудке. Берегитесь Огромного глиста!").withStyle(ChatFormatting.DARK_RED));
        return new TeleportTransition(stomach, Vec3.atBottomCenterOf(arrive), Vec3.ZERO, 0f, 0f, Set.of(), TeleportTransition.PLAY_PORTAL_SOUND);
    }

    /** Находит или строит портал в Желудке рядом с (x, z). Возвращает, где поставить игрока. */
    private static BlockPos arrivalPortal(ServerLevel l, int x, int z) {
        double[] c = Intestine.nearestCenter(x, z);
        int cx = (int) Math.floor(c[0]), cz = (int) Math.floor(c[2]);
        int cy = (int) Math.floor(c[1]);
        l.getChunk(cx >> 4, cz >> 4);
        // уже есть портал рядом?
        BlockPos center = new BlockPos(cx, cy, cz);
        for (BlockPos q : BlockPos.betweenClosed(center.offset(-12, -10, -12), center.offset(12, 10, 12))) {
            if (l.getBlockState(q).is(PandemicMod.STOMACH_PORTAL.get())) {
                BlockPos s = q.immutable();
                while (l.getBlockState(s.below()).is(PandemicMod.STOMACH_PORTAL.get())) s = s.below();
                return s.south();
            }
        }
        // пол трубы под центром
        int y = cy;
        while (y > Intestine.MIN_Y + 1 && empty(l.getBlockState(new BlockPos(cx, y - 1, cz)))) y--;
        BlockPos base = new BlockPos(cx, y, cz);
        // расчищаем место и строим рамку 4x5 (внутри 2x3) вдоль оси X
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();
        BlockState worm = PandemicMod.WORM_BLOCK.get().defaultBlockState();
        for (BlockPos q : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(3, 3, 2))) l.setBlock(q, air, 3);
        for (BlockPos q : BlockPos.betweenClosed(base.offset(-2, -1, -2), base.offset(3, -1, 2))) l.setBlock(q, PandemicMod.INTESTINE_WALL.get().defaultBlockState(), 3);
        for (int i = -1; i <= 2; i++) {
            l.setBlock(base.offset(i, -1, 0), worm, 3);
            l.setBlock(base.offset(i, 3, 0), worm, 3);
        }
        for (int j = 0; j < 3; j++) {
            l.setBlock(base.offset(-1, j, 0), worm, 3);
            l.setBlock(base.offset(2, j, 0), worm, 3);
        }
        new Frame(base, Direction.Axis.X, 2, 3).fill(l);
        return base.south();
    }

    private static boolean empty(BlockState s) {
        return s.isAir() || s.is(PandemicMod.CAVITY.get());
    }

    // ------------------------------------------------------------------ босс
    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer p) || p.tickCount % 400 != 0) return;
        if (!(p.level() instanceof ServerLevel l) || l.dimension() != LEVEL || p.isSpectator()) return;
        if (!l.getEntitiesOfClass(GiantWorm.class, p.getBoundingBox().inflate(96)).isEmpty()) return;
        
        // Используем конфигурацию из Config.gwspawnchance
        int spawnChance = ru.pandemic.Config.giantWormSpawnChance;
        if (p.getRandom().nextFloat() * 100f > spawnChance) return;
        
        var type = PandemicMod.GIANT_WORM.get();
        for (int tries = 0; tries < 40; tries++) {
            double a = p.getRandom().nextDouble() * Math.PI * 2;
            double dist = 18 + p.getRandom().nextInt(16);
            int x = (int) (p.getX() + Math.cos(a) * dist), z = (int) (p.getZ() + Math.sin(a) * dist);
            for (int y = (int) p.getY() + 12; y > p.getY() - 14; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!empty(l.getBlockState(pos.below())) && empty(l.getBlockState(pos))
                        && l.noCollision(type.getSpawnAABB(x + 0.5, y, z + 0.5))) {
                    GiantWorm w = type.spawn(l, pos, EntitySpawnReason.EVENT);
                    if (w != null) {
                        for (ServerPlayer o : l.getEntitiesOfClass(ServerPlayer.class, w.getBoundingBox().inflate(64)))
                            o.sendSystemMessage(Component.literal("☣ Стенки кишечника дрожат... Появился Огромный глист!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
                        l.playSound(null, pos, SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3f, 0.5f);
                    }
                    return;
                }
            }
        }
    }
}
