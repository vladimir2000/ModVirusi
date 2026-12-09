package ru.pandemic.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Блок мышц из Желудка. При разрушении даёт мышечные волокна (loot table). */
public class MuscleBlock extends Block {
    public MuscleBlock(BlockBehaviour.Properties properties) { super(properties); }
}
