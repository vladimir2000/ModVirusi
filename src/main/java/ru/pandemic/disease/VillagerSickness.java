package ru.pandemic.disease;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.pandemic.PandemicMod;
import ru.pandemic.network.PandemicNetwork;

/**
 * Жители тоже болеют: кашляют, медленно ходят, заражают соседей и игроков,
 * отказываются торговать. Вылечить можно подходящим лекарством (ПКМ по жителю) — он заплатит изумрудами.
 */
public final class VillagerSickness {
    private VillagerSickness() {}

    private static final String KEY = "pandemic_vsick";
    private static final String KEY_T = "pandemic_vsick_t";

    public static void register() {
        LivingEvent.LivingTickEvent.BUS.addListener(VillagerSickness::onTick);
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(VillagerSickness::onInteract);
    }

    /** Болезнь жителя или null. */
    public static Disease get(LivingEntity v) {
        String id = v.getPersistentData().getStringOr(KEY, "");
        return id.isEmpty() ? null : Diseases.get(id);
    }

    /** Заразить жителя с шансом. Хронические болезни жителям не передаются — берём случайную заразную. */
    public static boolean infect(Villager v, Disease d, double chance) {
        if (v.level().isClientSide() || d == null || get(v) != null || v.isBaby() && v.getRandom().nextBoolean()) return false;
        if (v.getRandom().nextDouble() >= chance * ru.pandemic.Config.infectionMultiplier) return false;
        if (d.permanent()) d = Diseases.randomContagious(v.getRandom());
        v.getPersistentData().putString(KEY, d.id());
        v.getPersistentData().putInt(KEY_T, 300 + v.getRandom().nextInt(300));
        v.level().playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.VILLAGER_HURT, SoundSource.NEUTRAL, 1f, 0.7f);
        sync(v, d);
        return true;
    }

    public static void cure(Villager v) {
        v.getPersistentData().remove(KEY);
        v.getPersistentData().remove(KEY_T);
        v.removeEffect(MobEffects.SLOWNESS);
        sync(v, null);
    }

    private static void sync(Villager v, Disease d) {
        if (v.level().isClientSide()) return;
        int[] looks = d == null ? new int[0] : new int[]{Appearance.look(d)};
        PandemicNetwork.CHANNEL.send(new PandemicNetwork.LookPacket(v.getId(), looks), PacketDistributor.TRACKING_ENTITY.with(v));
    }

    private static void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Villager v) || v.tickCount % 20 != 0 || !(v.level() instanceof ServerLevel level)) return;
        Disease d = get(v);
        if (d == null) {
            // изредка жители простужаются сами (раз в ~5 минут, 2%)
            if (v.tickCount % 6000 == 0) infect(v, Diseases.randomContagious(v.getRandom()), 0.02);
            return;
        }
        int t = v.getPersistentData().getIntOr(KEY_T, 0) - 1;
        if (t <= 0 || !v.isAlive()) {
            cure(v);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 1.8, v.getZ(), 6, 0.3, 0.3, 0.3, 0);
            return;
        }
        v.getPersistentData().putInt(KEY_T, t);
        sync(v, d); // клиентский кэш живёт 6 с — обновляем каждую секунду
        int rgb = Appearance.look(d) & 0xFFFFFF;
        level.sendParticles(new DustParticleOptions(rgb, 1.0f), v.getX(), v.getY() + 1.0, v.getZ(), 3, 0.3, 0.5, 0.3, 0);
        v.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, false, false));
        if (v.getRandom().nextInt(4) == 0) {
            // кашель/чих
            level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.8f, 0.5f + v.getRandom().nextFloat() * 0.3f);
            level.sendParticles(ParticleTypes.SNEEZE, v.getX() + v.getLookAngle().x * 0.6, v.getEyeY() - 0.1, v.getZ() + v.getLookAngle().z * 0.6,
                    6, 0.1, 0.1, 0.1, 0.05);
        }
        if (v.tickCount % 100 == 0 && d.contagious()) {
            var box = v.getBoundingBox().inflate(3);
            for (Villager o : level.getEntitiesOfClass(Villager.class, box, o -> o != v)) infect(o, d, 0.12);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, box)) {
                DiseaseEvents.tryInfect(p, d, 0.08, "заразились от больного жителя");
            }
        }
        if (v.tickCount % 40 == 0) sync(v, d);
    }

    /** Какое лекарство лечит какую категорию. */
    private static Category categoryOf(Item item) {
        if (item == PandemicMod.CHICKEN_SOUP.get()) return Category.VIRUS;
        if (item == PandemicMod.ANTIBIOTIC.get()) return Category.BACTERIA;
        if (item == PandemicMod.CHARCOAL.get()) return Category.STOMACH;
        if (item == PandemicMod.FOIL_HAT.get()) return Category.MIND;
        if (item == PandemicMod.ANTIDOTE.get()) return Category.ANOMALY;
        if (item == PandemicMod.TONOMETER.get()) return Category.PRESSURE;
        if (item == PandemicMod.SCALPEL.get()) return Category.SURGERY;
        return null;
    }

    public static boolean isMedicine(Item item) {
        return categoryOf(item) != null || item == PandemicMod.SCP_500.get() || item == PandemicMod.PLACEBO.get()
                || item == PandemicMod.THERMOMETER.get() || item == PandemicMod.VACCINE.get();
    }

    private static boolean onInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getTarget() instanceof Villager v)) return false;
        Disease d = get(v);
        ItemStack stack = event.getEntity().getItemInHand(event.getHand());
        Item item = stack.getItem();
        boolean medicine = isMedicine(item);
        if (d == null && !medicine) return false; // обычная торговля
        // на клиенте не знаем точно, болен ли житель — только «съедаем» клик с лекарством
        if (!(event.getEntity() instanceof ServerPlayer p)) {
            if (medicine) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                return true;
            }
            return false;
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (item == PandemicMod.THERMOMETER.get()) {
            p.sendSystemMessage(d == null
                    ? Component.literal("🌡 Житель здоров. 36.6°C").withStyle(ChatFormatting.GREEN)
                    : Component.literal("🌡 Житель болен: ").withStyle(ChatFormatting.YELLOW).append(d.displayName())
                    .append(Component.literal(" — лечить: " + d.category().cureName + " (ПКМ по жителю)").withStyle(ChatFormatting.GRAY)));
            if (!p.getAbilities().instabuild) stack.hurtAndBreak(1, p, event.getHand());
            return true;
        }
        if (item == PandemicMod.VACCINE.get() && d == null) {
            p.sendSystemMessage(Component.literal("Житель боится уколов. Он и так здоров.").withStyle(ChatFormatting.GRAY));
            return true;
        }
        if (d == null) {
            p.sendSystemMessage(Component.literal("Житель здоров и не хочет лечиться.").withStyle(ChatFormatting.GRAY));
            return true;
        }
        Category cat = categoryOf(item);
        boolean ok = item == PandemicMod.SCP_500.get()
                || item == PandemicMod.PLACEBO.get() && p.getRandom().nextBoolean()
                || cat == d.category();
        if (medicine && !(item == PandemicMod.PLACEBO.get()) && !ok) {
            p.sendSystemMessage(Component.literal("Не то лекарство! Житель болен: ").withStyle(ChatFormatting.RED).append(d.displayName())
                    .append(Component.literal(", нужно: " + d.category().cureName).withStyle(ChatFormatting.GRAY)));
            return true;
        }
        if (medicine) {
            if (!p.getAbilities().instabuild) {
                if (stack.isDamageableItem()) stack.hurtAndBreak(1, p, event.getHand());
                else stack.shrink(1);
            }
            if (!ok) {
                p.sendSystemMessage(Component.literal("Плацебо не помогло. Житель смотрит на вас с подозрением.").withStyle(ChatFormatting.GRAY));
                return true;
            }
            cure(v);
            ServerLevel level = (ServerLevel) v.level();
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 1.8, v.getZ(), 12, 0.4, 0.4, 0.4, 0);
            level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1f, 1f);
            int n = 1 + p.getRandom().nextInt(3);
            level.addFreshEntity(new ItemEntity(level, v.getX(), v.getY() + 1, v.getZ(), new ItemStack(Items.EMERALD, n)));
            p.sendSystemMessage(Component.literal("✚ Вы вылечили жителя от ").withStyle(ChatFormatting.GREEN).append(d.displayName())
                    .append(Component.literal("! Он благодарит вас: +" + n + " изумруд(а)").withStyle(ChatFormatting.GREEN)));
            return true;
        }
        // болен и без лекарства — не торгует
        v.level().playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1f, 0.6f);
        p.sendSystemMessage(Component.literal("Кхе-кхе... я болен (").withStyle(ChatFormatting.GRAY).append(d.displayName())
                .append(Component.literal("). Не до торговли. Нужно: " + d.category().cureName).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
