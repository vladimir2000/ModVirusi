package ru.pandemic.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ru.pandemic.PandemicMod;
import ru.pandemic.disease.VillagerSickness;
import ru.pandemic.item.ThermometerItem;

import java.util.Optional;

/**
 * Доктор: живёт в деревенской больнице, продаёт лекарства за изумруды,
 * бесплатно ставит диагноз (Shift+ПКМ) и сам лечит больных жителей рядом.
 */
public class Doctor extends AbstractVillager {
    private long lastRestockDay = -1;

    public Doctor(EntityType<? extends Doctor> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.MAX_HEALTH, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8.0F, 0.5, 0.6));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, InfectedSkeleton.class, 8.0F, 0.5, 0.6));
        this.goalSelector.addGoal(1, new PanicGoal(this, 0.6));
        this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.4));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isAlive() || this.isTrading() || this.isBaby()) return super.mobInteract(player, hand);
        if (player instanceof ServerPlayer sp) {
            if (sp.isShiftKeyDown()) {
                sp.sendSystemMessage(Component.literal("✚ Доктор: «Так-так, скажите „А-а-а“...»").withStyle(ChatFormatting.AQUA));
                ThermometerItem.report(sp, sp);
                return InteractionResult.SUCCESS_SERVER;
            }
            if (this.getOffers().isEmpty()) return InteractionResult.CONSUME;
            this.setTradingPlayer(sp);
            this.openTradingScreen(sp, this.getDisplayName(), 1);
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    private static MerchantOffer sell(int emeralds, Item item, int count, int maxUses) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), new ItemStack(item, count), maxUses, 2, 0.05f);
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        MerchantOffers o = this.getOffers();
        o.add(sell(2, PandemicMod.CHICKEN_SOUP.get(), 1, 8));
        o.add(sell(3, PandemicMod.ANTIBIOTIC.get(), 1, 8));
        o.add(sell(2, PandemicMod.CHARCOAL.get(), 1, 8));
        o.add(sell(3, PandemicMod.FOIL_HAT.get(), 1, 6));
        o.add(sell(5, PandemicMod.ANTIDOTE.get(), 1, 6));
        o.add(sell(1, PandemicMod.PLACEBO.get(), 4, 12));
        o.add(sell(4, PandemicMod.VACCINE.get(), 1, 6));
        o.add(sell(3, PandemicMod.THERMOMETER.get(), 1, 4));
        o.add(sell(5, PandemicMod.TONOMETER.get(), 1, 4));
        o.add(sell(6, PandemicMod.SCALPEL.get(), 1, 4));
        o.add(new MerchantOffer(new ItemCost(Items.EMERALD, 20), Optional.of(new ItemCost(Items.GOLDEN_APPLE, 1)),
                new ItemStack(PandemicMod.SCP_500.get()), 1, 20, 0.0f));
        o.add(new MerchantOffer(new ItemCost(Items.SPIDER_EYE, 6), new ItemStack(Items.EMERALD), 12, 2, 0.05f));
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (offer.shouldRewardExp()) {
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), 2 + this.random.nextInt(3)));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (!this.hasHome()) this.setHomeTo(this.blockPosition(), 16);
        // обновление товаров раз в игровые сутки
        long day = level.getOverworldClockTime() / 24000L;
        if (day != lastRestockDay) {
            lastRestockDay = day;
            for (MerchantOffer offer : this.getOffers()) offer.resetUses();
        }
        // обход пациентов
        if (this.tickCount % 200 == 0 && !this.isTrading()) {
            for (Villager v : level.getEntitiesOfClass(Villager.class, this.getBoundingBox().inflate(10))) {
                if (VillagerSickness.get(v) == null) continue;
                VillagerSickness.cure(v);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 1.8, v.getZ(), 10, 0.4, 0.4, 0.4, 0);
                this.getLookControl().setLookAt(v);
                this.playSound(SoundEvents.VILLAGER_WORK_CLERIC, 1f, 1f);
                break;
            }
        }
    }

    @Override protected SoundEvent getAmbientSound() { return this.isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    @Override protected SoundEvent getTradeUpdatedSound(boolean valid) { return valid ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO; }
    @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.VILLAGER_YES; }
}
