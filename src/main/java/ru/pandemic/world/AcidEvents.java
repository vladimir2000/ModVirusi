package ru.pandemic.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import ru.pandemic.PandemicMod;
import ru.pandemic.block.MethaneBlock;
import ru.pandemic.disease.BodyState;

/** Кислота-жидкость: жжёт тех, кто в ней, растворяет предметы. Плюс запасной поджиг метана. */
public final class AcidEvents {
    private AcidEvents() {}

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(AcidEvents::onPlayerTick);
    }

    private static boolean protectedBy(ServerPlayer p, ServerLevel l) {
        return BodyState.tag(p).getLongOr("antacid_until", 0L) > l.getGameTime();
    }

    private static void burn(ServerLevel l, LivingEntity e, boolean armor) {
        e.hurtServer(l, l.damageSources().generic(), 2.0f);
        l.sendParticles(new DustParticleOptions(0x9ACD32, 1.0f), e.getX(), e.getY() + 0.8, e.getZ(), 8, 0.3, 0.4, 0.3, 0);
        if (!armor) return;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack st = e.getItemBySlot(slot);
            if (!st.isEmpty() && st.isDamageableItem()) st.hurtAndBreak(1, e, slot);
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()) return;
        if (!(p.level() instanceof ServerLevel l) || l.dimension() != Stomach.LEVEL) return;
        if (p.tickCount % 10 != 0) return;

        if (p.isInFluidType(PandemicMod.ACID_TYPE.get()) && !protectedBy(p, l)) {
            burn(l, p, p.tickCount % 40 == 0);
        }

        if (p.isOnFire()) {
            BlockPos feet = p.blockPosition();
            if (l.getBlockState(feet).is(PandemicMod.METHANE.get()) || l.getBlockState(feet.above()).is(PandemicMod.METHANE.get())) {
                MethaneBlock.explode(l, feet);
            }
        }

        if (p.tickCount % 20 == 0) {
            AABB box = p.getBoundingBox().inflate(24);
            for (ItemEntity it : l.getEntitiesOfClass(ItemEntity.class, box, e -> e.isInFluidType(PandemicMod.ACID_TYPE.get()))) {
                l.sendParticles(new DustParticleOptions(0x9ACD32, 1.0f), it.getX(), it.getY() + 0.2, it.getZ(), 6, 0.2, 0.2, 0.2, 0);
                it.discard();
            }
            for (LivingEntity le : l.getEntitiesOfClass(LivingEntity.class, box,
                    e -> !(e instanceof Monster) && !(e instanceof Player) && e.isInFluidType(PandemicMod.ACID_TYPE.get()))) {
                if (le.tickCount % 20 == 0) burn(l, le, false);
            }
        }
    }
}
