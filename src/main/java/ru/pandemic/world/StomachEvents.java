package ru.pandemic.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import ru.pandemic.PandemicMod;
import ru.pandemic.block.MethaneBlock;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;
import ru.pandemic.entity.Helicobacter;
import ru.pandemic.entity.Leukocyte;
import ru.pandemic.entity.Poop;
import ru.pandemic.entity.TapeWorm;
import ru.pandemic.entity.Villus;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Жизнь Желудка: перистальтика, зоны, спавн мобов, добыча, сундуки, гнёзда, метан. */
public final class StomachEvents {
    private StomachEvents() {}

    private static final Map<UUID, Integer> LAST_ZONE = new HashMap<>();
    private static final int WAVE_PERIOD = 4800;

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(StomachEvents::onPlayerTick);
        LivingDeathEvent.BUS.addListener(StomachEvents::onDeath);
        LivingHurtEvent.BUS.addListener(StomachEvents::onHurt);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(StomachEvents::onRightClick);
        BlockEvent.BreakEvent.BUS.addListener(StomachEvents::onBreak);
    }

    // ------------------------------------------------------------------ тик
    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()) return;
        if (!(p.level() instanceof ServerLevel l) || l.dimension() != Stomach.LEVEL) {
            LAST_ZONE.remove(p.getUUID());
            return;
        }
        peristalsis(p, l.getGameTime());
        if (p.tickCount % 20 != 0) return;
        zoneMessage(p);
        ambience(p, l);
        if (p.tickCount % 100 == 0) spawnMobs(p, l);
        if (p.tickCount % 1200 == 600) trySpawnBoss(p, l);
    }

    private static void zoneMessage(ServerPlayer p) {
        int zone = Zones.of((int) Math.floor(p.getX()), (int) Math.floor(p.getZ()));
        Integer last = LAST_ZONE.put(p.getUUID(), zone);
        if (last == null || last != zone) Diseases.bar(p, "☣ " + Zones.title(zone));
    }

    private static void ambience(ServerPlayer p, ServerLevel l) {
        l.sendParticles(new DustParticleOptions(0xE07A8A, 1.0f), p.getX(), p.getY() + 1.5, p.getZ(), 4, 6, 3, 6, 0);
        if (p.tickCount % 200 == 0) {
            RandomSource r = p.getRandom();
            l.playSound(null, p.getX(), p.getY(), p.getZ(), r.nextBoolean() ? SoundEvents.SLIME_SQUISH : SoundEvents.PLAYER_BURP,
                    SoundSource.AMBIENT, 0.7f, 0.3f + r.nextFloat() * 0.2f);
        }
    }

    // ------------------------------------------------------------------ перистальтика
    private static void peristalsis(ServerPlayer p, long t) {
        long phase = t % WAVE_PERIOD;
        if (phase == WAVE_PERIOD - 200) {
            p.sendSystemMessage(Component.literal("☣ Стенки сокращаются... держитесь!").withStyle(ChatFormatting.GOLD));
        }
        if (phase < WAVE_PERIOD - 100) return;
        double dir = ((t / WAVE_PERIOD) % 2 == 0) ? 1 : -1;
        Vec3 tan = tangent(p.getX(), p.getY(), p.getZ());
        double s = 0.06 * dir;
        p.push(tan.x * s, tan.y * s * 0.5, tan.z * s);
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    private static Vec3 tangent(double x, double y, double z) {
        int kBest = 0, jBest = 0;
        double bx = 1e9, bz = 1e9;
        int k0 = (int) Math.round(z / Intestine.SPACING);
        for (int k = k0 - 1; k <= k0 + 1; k++) {
            double d = Math.hypot(z - Intestine.tubeXz(k, x), y - Intestine.tubeXy(k, x));
            if (d < bx) { bx = d; kBest = k; }
        }
        int j0 = (int) Math.round((x - 48) / Intestine.SPACING);
        for (int j = j0 - 1; j <= j0 + 1; j++) {
            double d = Math.hypot(x - Intestine.tubeZx(j, z), y - Intestine.tubeZy(j, z));
            if (d < bz) { bz = d; jBest = j; }
        }
        if (bx <= bz) {
            double dz = (Intestine.tubeXz(kBest, x + 1) - Intestine.tubeXz(kBest, x - 1)) / 2;
            double dy = (Intestine.tubeXy(kBest, x + 1) - Intestine.tubeXy(kBest, x - 1)) / 2;
            return new Vec3(1, dy, dz).normalize();
        }
        double dx = (Intestine.tubeZx(jBest, z + 1) - Intestine.tubeZx(jBest, z - 1)) / 2;
        double dy = (Intestine.tubeZy(jBest, z + 1) - Intestine.tubeZy(jBest, z - 1)) / 2;
        return new Vec3(dx, dy, 1).normalize();
    }

    // ------------------------------------------------------------------ спавн
    private static boolean empty(BlockState s) {
        return s.isAir() || s.is(PandemicMod.CAVITY.get());
    }

    private static <T extends Mob> T spawnIf(ServerPlayer p, ServerLevel l, EntityType<T> type, Class<T> cls, int cap, double chance, double radius) {
        RandomSource r = p.getRandom();
        if (r.nextDouble() > chance) return null;
        if (l.getEntitiesOfClass(cls, p.getBoundingBox().inflate(radius)).size() >= cap) return null;
        for (int tries = 0; tries < 30; tries++) {
            double a = r.nextDouble() * Math.PI * 2;
            double dist = 14 + r.nextInt(16);
            int x = (int) (p.getX() + Math.cos(a) * dist), z = (int) (p.getZ() + Math.sin(a) * dist);
            for (int y = (int) p.getY() + 8; y > p.getY() - 10; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                BlockState below = l.getBlockState(pos.below());
                if (!empty(below) && !below.is(PandemicMod.ACID.get()) && !below.is(PandemicMod.METHANE.get())
                        && empty(l.getBlockState(pos)) && l.noCollision(type.getSpawnAABB(x + 0.5, y, z + 0.5))) {
                    return type.spawn(l, pos, EntitySpawnReason.EVENT);
                }
            }
        }
        return null;
    }

    private static void spawnMobs(ServerPlayer p, ServerLevel l) {
        int zone = Zones.of((int) Math.floor(p.getX()), (int) Math.floor(p.getZ()));
        spawnIf(p, l, PandemicMod.LEUKOCYTE.get(), Leukocyte.class, 5, 0.4, 48);
        if (zone == Zones.SMALL) spawnIf(p, l, PandemicMod.VILLUS.get(), Villus.class, 6, 0.5, 48);
        if (zone != Zones.STOMACH) spawnIf(p, l, PandemicMod.TAPEWORM.get(), TapeWorm.class, 3, 0.25, 48);
        if (zone == Zones.COLON) spawnIf(p, l, PandemicMod.POOP.get(), Poop.class, 6, 0.4, 48);
    }

    private static void trySpawnBoss(ServerPlayer p, ServerLevel l) {
        int zone = Zones.of((int) Math.floor(p.getX()), (int) Math.floor(p.getZ()));
        if (zone != Zones.STOMACH) return;
        Helicobacter h = spawnIf(p, l, PandemicMod.HELICOBACTER.get(), Helicobacter.class, 1, 0.25, 128);
        if (h == null) return;
        for (ServerPlayer o : l.getEntitiesOfClass(ServerPlayer.class, h.getBoundingBox().inflate(64)))
            o.sendSystemMessage(Component.literal("☣ Из кислотной мглы выползает Хеликобактер!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        l.playSound(null, h.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3f, 0.4f);
    }

    // ------------------------------------------------------------------ дроп
    private static void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level)) return;
        RandomSource r = e.getRandom();
        if (e instanceof Leukocyte) {
            if (r.nextFloat() < 0.6f) e.spawnAtLocation(level, new ItemStack(PandemicMod.ENZYME.get(), 1 + r.nextInt(2)));
        } else if (e instanceof Villus) {
            if (r.nextFloat() < 0.3f) e.spawnAtLocation(level, new ItemStack(PandemicMod.ENZYME.get()));
        } else if (e instanceof TapeWorm) {
            if (r.nextFloat() < 0.5f) e.spawnAtLocation(level, new ItemStack(PandemicMod.BILE.get()));
        } else if (e instanceof Helicobacter) {
            e.spawnAtLocation(level, new ItemStack(PandemicMod.BILE.get(), 2 + r.nextInt(3)));
            e.spawnAtLocation(level, new ItemStack(PandemicMod.GALLSTONE.get(), 2 + r.nextInt(3)));
            e.spawnAtLocation(level, new ItemStack(PandemicMod.ENZYME.get(), 2));
            e.spawnAtLocation(level, new ItemStack(PandemicMod.BEZOAR.get(), 1 + r.nextInt(2)));
            if (r.nextFloat() < 0.1f) e.spawnAtLocation(level, new ItemStack(PandemicMod.SCP_500.get()));
        }
    }

    // ------------------------------------------------------------------ заражение от мобов Желудка
    private static Disease pick(RandomSource r, String... ids) {
        return Diseases.get(ids[r.nextInt(ids.length)]);
    }

    private static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Entity a = event.getSource().getEntity();
        if (a == null) return;
        RandomSource r = p.getRandom();
        if (a instanceof Leukocyte) {
            DiseaseEvents.tryInfect(p, pick(r, "lupus", "scleroderma", "myasthenia", "hashimoto"), 0.25, "атака Лейкоцита");
        } else if (a instanceof Villus) {
            p.causeFoodExhaustion(3.0f);
            DiseaseEvents.tryInfect(p, pick(r, "giardiasis", "amoebiasis", "cryptosporidiosis", "blastocystosis"), 0.4, "хватка Ворсинки");
        } else if (a instanceof TapeWorm) {
            DiseaseEvents.tryInfect(p, pick(r, "tapeworm", "diphyllobothriasis", "hookworm"), 0.5, "укус Ленточного червя");
        } else if (a instanceof Helicobacter) {
            DiseaseEvents.tryInfect(p, pick(r, "helicobacter", "ulcer", "gastritis"), 0.7, "кислота Хеликобактера");
        }
    }

    // ------------------------------------------------------------------ сундук и метан
    private static boolean nearMethane(Level level, BlockPos pos) {
        for (BlockPos q : BlockPos.betweenClosed(pos.offset(-3, -3, -3), pos.offset(3, 3, 3)))
            if (level.getBlockState(q).is(PandemicMod.METHANE.get())) return true;
        return false;
    }

    private static boolean onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        ItemStack stack = event.getItemStack();
        if (level.getBlockState(pos).is(PandemicMod.UNDIGESTED_CHEST.get())) {
            if (level instanceof ServerLevel sl) openChest(sl, pos, event.getEntity());
            event.setCancellationResult(InteractionResult.SUCCESS);
            return true;
        }
        if ((stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) && nearMethane(level, pos)) {
            if (!level.isClientSide()) MethaneBlock.explode(level, pos);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return true;
        }
        return false;
    }

    private static void openChest(ServerLevel l, BlockPos pos, Player player) {
        l.setBlock(pos, PandemicMod.CAVITY.get().defaultBlockState(), 3);
        RandomSource r = l.getRandom();
        int rolls = 3 + r.nextInt(3);
        for (int i = 0; i < rolls; i++) Block.popResource(l, pos, lootItem(r));
        l.sendParticles(new DustParticleOptions(0x7A4A22, 1.2f), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 15, 0.4, 0.4, 0.4, 0);
        l.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 1.0f, 0.5f);
        player.sendSystemMessage(Component.literal("Из недр вываливается что-то непереваренное...").withStyle(ChatFormatting.GRAY));
    }

    private static ItemStack lootItem(RandomSource r) {
        float f = r.nextFloat();
        if (f < 0.02f) return new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        if (f < 0.05f) return new ItemStack(Items.NETHERITE_PICKAXE);
        if (f < 0.05f) return new ItemStack(Items.NETHERITE_AXE);
        if (f < 0.06f) return new ItemStack(PandemicMod.SCP_500.get());
        if (f < 0.18f) return new ItemStack(Items.DIAMOND, 3 + r.nextInt(2));
        if (f < 0.30f) return new ItemStack(Items.GOLDEN_APPLE);
        if (f < 0.42f) return new ItemStack(PandemicMod.SYRINGE.get());
        if (f < 0.52f) return new ItemStack(PandemicMod.VACCINE.get());
        if (f < 0.62f) return new ItemStack(PandemicMod.ANTIBIOTIC.get());
        if (f < 0.70f) return new ItemStack(PandemicMod.BEZOAR.get());
        if (f < 0.78f) return new ItemStack(PandemicMod.BANDAGE.get(), 2 + r.nextInt(3));
        if (f < 0.86f) return new ItemStack(PandemicMod.CHICKEN_SOUP.get());
        if (f < 0.93f) return new ItemStack(PandemicMod.CHARCOAL.get());
        return r.nextBoolean() ? new ItemStack(Items.ROTTEN_FLESH, 2 + r.nextInt(4)) : new ItemStack(Items.BONE, 2 + r.nextInt(3));
    }

    // ------------------------------------------------------------------ гнёзда глист
    private static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel l)) return;
        if (!event.getState().is(PandemicMod.WORM_NEST.get())) return;
        BlockPos pos = event.getPos();
        RandomSource r = l.getRandom();
        int n = 4 + r.nextInt(3);
        for (int i = 0; i < n; i++) {
            var w = PandemicMod.WORM.get().create(l, EntitySpawnReason.EVENT);
            if (w == null) continue;
            w.snapTo(pos.getX() + 0.5 + (r.nextDouble() - 0.5), pos.getY() + 0.3, pos.getZ() + 0.5 + (r.nextDouble() - 0.5), r.nextFloat() * 360f, 0f);
            l.addFreshEntity(w);
        }
        if (event.getPlayer() instanceof ServerPlayer sp)
            sp.sendSystemMessage(Component.literal("Из гнезда повылезали глисты!").withStyle(ChatFormatting.GOLD));
    }
}
