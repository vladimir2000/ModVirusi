package ru.pandemic;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Настройки мода. Файл появится в папке config/pandemic-common.toml после первого запуска.
 */
public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.DoubleValue INFECTION = BUILDER
            .comment("Множитель шанса заразиться (1.0 = обычно, 0 = никто не заражается, 3 = апокалипсис)")
            .defineInRange("infectionMultiplier", 1.0, 0.0, 10.0);

    private static final ForgeConfigSpec.DoubleValue SYMPTOMS = BUILDER
            .comment("Как часто проявляются симптомы (1.0 = обычно)")
            .defineInRange("symptomFrequency", 1.0, 0.0, 5.0);

    private static final ForgeConfigSpec.DoubleValue DURATION = BUILDER
            .comment("Множитель длительности болезней")
            .defineInRange("durationMultiplier", 1.0, 0.1, 10.0);

    private static final ForgeConfigSpec.IntValue IMMUNITY = BUILDER
            .comment("Сколько секунд длится иммунитет после выздоровления")
            .defineInRange("immunitySeconds", 300, 0, 36000);

    private static final ForgeConfigSpec.IntValue MAX = BUILDER
            .comment("Максимум болезней одновременно у одного игрока")
            .defineInRange("maxDiseases", 4, 1, 100);

    private static final ForgeConfigSpec.BooleanValue GRIEF = BUILDER
            .comment("Может ли Плесенелёз сажать грибы вокруг игрока")
            .define("allowGriefing", true);

    private static final ForgeConfigSpec.BooleanValue CHAT = BUILDER
            .comment("Меняют ли мозговые болезни сообщения в чате (мычание, капслок и т.д.)")
            .define("chatDiseases", true);

    private static final ForgeConfigSpec.BooleanValue VANILLA = BUILDER
            .comment("Могут ли обычные зомби, пауки и т.п. заражать болезнями")
            .define("vanillaMobsInfect", true);

    private static final ForgeConfigSpec.BooleanValue CHRONIC = BUILDER
            .comment("Шанс 10% раз в игровые сутки получить случайную хроническую болезнь")
            .define("chronicDaily", true);

    private static final ForgeConfigSpec.IntValue GIANT_WORM_SPAWN_CHANCE = BUILDER
            .comment("Шанс спавна Гигантского червя в процентах (0-100). 25 = текущее значение, уменьшите для режего спавна")
            .defineInRange("giantWormSpawnChance", 10, 0, 100);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static double infectionMultiplier = 1.0;
    public static double symptomFrequency = 1.0;
    public static double durationMultiplier = 1.0;
    public static int immunitySeconds = 300;
    public static int maxDiseases = 4;
    public static boolean allowGriefing = true;
    public static boolean chatDiseases = true;
    public static boolean vanillaMobsInfect = true;
    public static boolean chronicDaily = true;
    public static int giantWormSpawnChance = 25;

    private Config() {}

    static void onLoad(final ModConfig config) {
        if ((Object) config.getSpec() != SPEC) return;
        infectionMultiplier = INFECTION.get();
        symptomFrequency = SYMPTOMS.get();
        durationMultiplier = DURATION.get();
        immunitySeconds = IMMUNITY.get();
        maxDiseases = MAX.get();
        allowGriefing = GRIEF.get();
        chatDiseases = CHAT.get();
        vanillaMobsInfect = VANILLA.get();
        chronicDaily = CHRONIC.get();
        giantWormSpawnChance = GIANT_WORM_SPAWN_CHANCE.get();
    }
}
