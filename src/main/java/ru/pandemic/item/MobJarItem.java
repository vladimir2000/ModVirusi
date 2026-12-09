package ru.pandemic.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.context.UseOnContext;

import java.util.function.Supplier;

/** «Банка с заразой» — работает как яйцо призыва (ПКМ по блоку). */
public class MobJarItem extends TooltipItem {
    private final Supplier<? extends EntityType<?>> type;

    public MobJarItem(Properties props, Supplier<? extends EntityType<?>> type) {
        super(props, "ПКМ по блоку — выпустить существо");
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getLevel() instanceof ServerLevel level) {
            BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
            if (type.get().spawn(level, pos, EntitySpawnReason.SPAWN_ITEM_USE) != null && ctx.getPlayer() != null) {
                ctx.getItemInHand().consume(1, ctx.getPlayer());
            }
        }
        return InteractionResult.SUCCESS;
    }
}
