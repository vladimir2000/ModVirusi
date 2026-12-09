package ru.pandemic.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.cubemob.Slime;

/** Бацилла: гигантская бактерия-слизень. Касание — бактериальная болезнь. */
public class Bacillus extends Slime {
    public Bacillus(EntityType<? extends Slime> type, Level level) {
        super(type, level);
    }
}
