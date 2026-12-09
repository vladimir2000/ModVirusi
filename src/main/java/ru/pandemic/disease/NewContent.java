package ru.pandemic.disease;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import ru.pandemic.PandemicMod;
import ru.pandemic.entity.Leech;
import ru.pandemic.entity.TumorMob;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Новые механики: ожоги, ДЦП после возрождения, ожирение, пиявки, моб-опухоль, плоть жителей. */
public final class NewContent {
    private NewContent() {}

    private static final Set<UUID> RESPAWNED = ConcurrentHashMap.newKeySet();

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(NewContent::onTick);
        LivingHurtEvent.BUS.addListener(NewContent::onHurt);
        LivingDeathEvent.BUS.addListener(NewContent::onDeath);
        LivingEntityUseItemEvent.Finish.BUS.addListener(NewContent::onEat);
    }

    /** Заразить случайным раком. */
    public static boolean giveRandomCancer(ServerPlayer p, String reason) {
        List<Disease> c = Diseases.all().stream().filter(d -> d.id().startsWith("cancer_")).toList();
        if (c.isEmpty()) return false;
        return DiseaseData.infect(p, c.get(p.getRandom().nextInt(c.size())), reason, true);
    }

    private static boolean infect(ServerPlayer p, String id, String reason, boolean force) {
        Disease d = Diseases.get(id);
        return d != null && DiseaseData.infect(p, d, reason, force);
    }

    private static void onTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer p) || !p.isAlive()) return;
        if (RESPAWNED.remove(p.getUUID()) && p.getRandom().nextFloat() < 0.10f) {
            infect(p, "cerebral_palsy", "после возрождения", false);
        }
        if (p.tickCount % 200 == 0) spawnLeech(p);
    }

    private static void spawnLeech(ServerPlayer p) {
        if (!p.isInWater()) return;
        ServerLevel level = p.level();
        if (level.getEntitiesOfClass(Leech.class, p.getBoundingBox().inflate(24)).size() >= 3) return;
        RandomSource r = p.getRandom();
        if (r.nextFloat() > 0.35f) return;
        for (int i = 0; i < 20; i++) {
            BlockPos pos = p.blockPosition().offset(r.nextInt(13) - 6, r.nextInt(5) - 2, r.nextInt(13) - 6);
            if (level.getFluidState(pos).is(FluidTags.WATER) && pos.distSqr(p.blockPosition()) > 9) {
                Leech l = PandemicMod.LEECH.get().create(level, EntitySpawnReason.EVENT);
                if (l == null) return;
                l.snapTo(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, r.nextFloat() * 360f, 0f);
                level.addFreshEntity(l);
                return;
            }
        }
    }

    private static boolean hasBurn(ServerPlayer p) {
        return DiseaseData.active(p).keySet().stream().anyMatch(d -> d.id().startsWith("burn_"));
    }

    private static void burn(ServerPlayer p, int degree, double chance, String reason) {
        if (hasBurn(p)) return;
        Disease d = Diseases.get("burn_" + degree);
        if (d != null) DiseaseEvents.tryInfect(p, d, chance, reason);
    }

    private static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        RandomSource r = p.getRandom();
        var src = event.getSource();
        if (src.is(DamageTypes.LAVA)) {
            burn(p, 3 + r.nextInt(2), 0.9, "лава");
        } else if (src.is(DamageTypeTags.IS_FIRE)) {
            float x = r.nextFloat();
            burn(p, x < 0.55f ? 1 : x < 0.9f ? 2 : 3, 0.35, "огонь");
        }
        Entity a = src.getEntity();
        if (a instanceof TumorMob) {
            if (r.nextFloat() < 0.6f) giveRandomCancer(p, "укус Опухоли");
        } else if (a instanceof Leech) {
            String[] ids = {"anemia", "leptospirosis", "hepatitis_b", "hepatitis_c", "lyme"};
            Disease d = Diseases.get(ids[r.nextInt(ids.length)]);
            if (d != null) DiseaseEvents.tryInfect(p, d, 0.45, "укус Пиявки");
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof ServerPlayer sp) {
            RESPAWNED.add(sp.getUUID());
            return;
        }
        if (!(e.level() instanceof ServerLevel level)) return;
        if (e instanceof Villager) {
            e.spawnAtLocation(level, new ItemStack(PandemicMod.FLESH.get(), 1 + e.getRandom().nextInt(2)));
        } else if (e instanceof TumorMob) {
            e.spawnAtLocation(level, new ItemStack(PandemicMod.TUMOR.get()));
        }
    }

    /** Ожирение: 20 приёмов пищи подряд (пауза между ними не больше 2 минут). */
    private static void onEat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!event.getItem().has(DataComponents.FOOD)) return;
        var tag = p.getPersistentData();
        long now = p.level().getGameTime();
        int n = now - tag.getLongOr("pandemic_food_t", -100000L) > 2400 ? 1 : tag.getIntOr("pandemic_food_n", 0) + 1;
        tag.putLong("pandemic_food_t", now);
        tag.putInt("pandemic_food_n", n);
        if (n >= 20) {
            tag.putInt("pandemic_food_n", 0);
            infect(p, "obesity", "переедание", false);
        }
    }
}
