package ru.pandemic.fluid;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;

/** Заразная вода: ведёт себя как обычная (можно плавать и тонуть), но зелёная и заражает. */
public class InfectedWaterType extends FluidType {
    public InfectedWaterType(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(ru.pandemic.client.InfectedWaterClient.create());
    }
}
