package ru.pandemic.fluid;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;

/** Кислота желудка: жидкость, в которой можно плавать, но она жжёт. */
public class AcidFluidType extends FluidType {
    public AcidFluidType(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(ru.pandemic.client.AcidFluidClient.create());
    }
}
