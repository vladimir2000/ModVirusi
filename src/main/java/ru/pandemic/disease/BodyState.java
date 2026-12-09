package ru.pandemic.disease;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import ru.pandemic.PandemicMod;

/** Постоянные «телесные» данные игрока: потерянные сердца, флаги. Переживают смерть. */
public final class BodyState {
    private BodyState() {}

    private static final Identifier HEART_ID = Identifier.fromNamespaceAndPath(PandemicMod.MODID, "lost_hearts");

    public static CompoundTag tag(ServerPlayer p) {
        CompoundTag data = p.getPersistentData();
        if (!data.contains(ServerPlayer.PERSISTED_NBT_TAG)) data.put(ServerPlayer.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag persisted = data.getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
        if (!persisted.contains("pandemic_body")) persisted.put("pandemic_body", new CompoundTag());
        return persisted.getCompoundOrEmpty("pandemic_body");
    }

    public static int lostHearts(ServerPlayer p) {
        return tag(p).getIntOr("lost_hearts", 0);
    }

    /** Навсегда отнять сердца (максимум 8, чтобы остался хотя бы один). */
    public static void loseHeart(ServerPlayer p, int hearts) {
        tag(p).putInt("lost_hearts", Math.min(8, lostHearts(p) + hearts));
        apply(p);
    }

    /** Применить потерю сердец (вызывается раз в секунду — после смерти/перезахода тоже). */
    public static void apply(ServerPlayer p) {
        AttributeInstance a = p.getAttribute(Attributes.MAX_HEALTH);
        if (a == null) return;
        int lost = lostHearts(p);
        AttributeModifier cur = a.getModifier(HEART_ID);
        double want = -2.0 * lost;
        if (lost == 0) {
            if (cur != null) a.removeModifier(HEART_ID);
            return;
        }
        if (cur == null || cur.amount() != want) {
            a.addOrUpdateTransientModifier(new AttributeModifier(HEART_ID, want, AttributeModifier.Operation.ADD_VALUE));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }
}
