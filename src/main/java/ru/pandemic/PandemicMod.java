package ru.pandemic;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.pandemic.disease.Category;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseCommands;
import ru.pandemic.disease.DiseaseData;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;
import ru.pandemic.entity.Bacillus;
import ru.pandemic.entity.Cockroach;
import ru.pandemic.entity.GiantFlea;
import ru.pandemic.entity.Housefly;
import ru.pandemic.entity.Mosquito;
import ru.pandemic.entity.PatientZero;
import ru.pandemic.entity.Pigeon;
import ru.pandemic.entity.PlagueRat;
import ru.pandemic.entity.SneezeBomb;
import ru.pandemic.entity.SneezyZombie;
import ru.pandemic.entity.Tick;
import ru.pandemic.entity.VampireBat;
import ru.pandemic.item.BalykItem;
import ru.pandemic.item.CureItem;
import ru.pandemic.item.EncyclopediaItem;
import ru.pandemic.item.MobJarItem;
import ru.pandemic.item.SneezeBombItem;
import ru.pandemic.item.SyringeItem;
import ru.pandemic.item.ThermometerItem;

/**
 * «Пандемия: Энциклопедия болезней» — шуточный мод с кучей болезней.
 */
@Mod(PandemicMod.MODID)
public final class PandemicMod {
    public static final String MODID = "pandemic";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    private static final List<RegistryObject<? extends Item>> TAB_ITEMS = new ArrayList<>();

    // ======================= МОБЫ =======================
        public static final RegistryObject<EntityType<SneezyZombie>> SNEEZY_ZOMBIE = ENTITIES.register("sneezy_zombie",
                () -> EntityType.Builder.<SneezyZombie>of(SneezyZombie::new, MobCategory.MONSTER)
                        .sized(0.6f, 1.95f).eyeHeight(1.74f).clientTrackingRange(8).build(ENTITIES.key("sneezy_zombie")));

        public static final RegistryObject<EntityType<PatientZero>> PATIENT_ZERO = ENTITIES.register("patient_zero",
                () -> EntityType.Builder.<PatientZero>of(PatientZero::new, MobCategory.MONSTER)
                        .sized(0.9f, 2.9f).eyeHeight(2.6f).clientTrackingRange(10).build(ENTITIES.key("patient_zero")));

        public static final RegistryObject<EntityType<PlagueRat>> PLAGUE_RAT = ENTITIES.register("plague_rat",
                () -> EntityType.Builder.<PlagueRat>of(PlagueRat::new, MobCategory.MONSTER)
                        .sized(0.64f, 0.48f).eyeHeight(0.2f).clientTrackingRange(8).build(ENTITIES.key("plague_rat")));

        public static final RegistryObject<EntityType<GiantFlea>> GIANT_FLEA = ENTITIES.register("giant_flea",
                () -> EntityType.Builder.<GiantFlea>of(GiantFlea::new, MobCategory.MONSTER)
                        .sized(0.52f, 0.39f).eyeHeight(0.16f).clientTrackingRange(8).build(ENTITIES.key("giant_flea")));

        public static final RegistryObject<EntityType<Bacillus>> BACILLUS = ENTITIES.register("bacillus",
                () -> EntityType.Builder.<Bacillus>of(Bacillus::new, MobCategory.MONSTER)
                        .sized(0.52f, 0.52f).eyeHeight(0.325f).clientTrackingRange(10).build(ENTITIES.key("bacillus")));

        public static final RegistryObject<EntityType<VampireBat>> VAMPIRE_BAT = ENTITIES.register("vampire_bat",
                () -> EntityType.Builder.<VampireBat>of(VampireBat::new, MobCategory.MONSTER)
                        .sized(0.5f, 0.9f).eyeHeight(0.45f).clientTrackingRange(8).build(ENTITIES.key("vampire_bat")));

        public static final RegistryObject<EntityType<Mosquito>> MOSQUITO = ENTITIES.register("mosquito",
                () -> EntityType.Builder.<Mosquito>of(Mosquito::new, MobCategory.MONSTER)
                        .sized(0.25f, 0.3f).eyeHeight(0.15f).clientTrackingRange(6).build(ENTITIES.key("mosquito")));

        public static final RegistryObject<EntityType<Housefly>> HOUSEFLY = ENTITIES.register("housefly",
                () -> EntityType.Builder.<Housefly>of(Housefly::new, MobCategory.MONSTER)
                        .sized(0.25f, 0.25f).eyeHeight(0.12f).clientTrackingRange(6).build(ENTITIES.key("housefly")));

        public static final RegistryObject<EntityType<Tick>> TICK = ENTITIES.register("tick",
                () -> EntityType.Builder.<Tick>of(Tick::new, MobCategory.MONSTER)
                        .sized(0.42f, 0.3f).eyeHeight(0.2f).clientTrackingRange(6).build(ENTITIES.key("tick")));

        public static final RegistryObject<EntityType<Pigeon>> PIGEON = ENTITIES.register("pigeon",
                () -> EntityType.Builder.<Pigeon>of(Pigeon::new, MobCategory.CREATURE)
                        .sized(0.4f, 0.7f).eyeHeight(0.644f).clientTrackingRange(10).build(ENTITIES.key("pigeon")));

        public static final RegistryObject<EntityType<Cockroach>> COCKROACH = ENTITIES.register("cockroach",
                () -> EntityType.Builder.<Cockroach>of(Cockroach::new, MobCategory.MONSTER)
                        .sized(0.32f, 0.24f).eyeHeight(0.1f).clientTrackingRange(6).build(ENTITIES.key("cockroach")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.Doctor>> DOCTOR = ENTITIES.register("doctor",
                () -> EntityType.Builder.<ru.pandemic.entity.Doctor>of(ru.pandemic.entity.Doctor::new, MobCategory.MISC)
                        .sized(0.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10).build(ENTITIES.key("doctor")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.InfectedSkeleton>> INFECTED_SKELETON = ENTITIES.register("infected_skeleton",
                () -> EntityType.Builder.<ru.pandemic.entity.InfectedSkeleton>of(ru.pandemic.entity.InfectedSkeleton::new, MobCategory.MONSTER)
                        .sized(0.6f, 1.99f).eyeHeight(1.74f).clientTrackingRange(8).build(ENTITIES.key("infected_skeleton")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.FriendlyWorm>> FRIENDLY_WORM = ENTITIES.register("friendly_worm",
                () -> EntityType.Builder.<ru.pandemic.entity.FriendlyWorm>of(ru.pandemic.entity.FriendlyWorm::new, MobCategory.MISC)
                        .sized(0.5f, 0.3f).eyeHeight(0.15f).clientTrackingRange(8).build(ENTITIES.key("friendly_worm")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.TumorMob>> TUMOR_MOB = ENTITIES.register("tumor_mob",
                () -> EntityType.Builder.<ru.pandemic.entity.TumorMob>of(ru.pandemic.entity.TumorMob::new, MobCategory.MONSTER)
                        .sized(0.6f, 0.7f).eyeHeight(0.4f).clientTrackingRange(8).build(ENTITIES.key("tumor_mob")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.Leech>> LEECH = ENTITIES.register("leech",
                () -> EntityType.Builder.<ru.pandemic.entity.Leech>of(ru.pandemic.entity.Leech::new, MobCategory.MONSTER)
                        .sized(0.4f, 0.2f).eyeHeight(0.1f).clientTrackingRange(8).build(ENTITIES.key("leech")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.Leukocyte>> LEUKOCYTE = ENTITIES.register("leukocyte",
        () -> EntityType.Builder.<ru.pandemic.entity.Leukocyte>of(ru.pandemic.entity.Leukocyte::new, MobCategory.MONSTER)
                .sized(0.8f, 0.8f).eyeHeight(0.5f).clientTrackingRange(8).build(ENTITIES.key("leukocyte")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.Villus>> VILLUS = ENTITIES.register("villus",
                () -> EntityType.Builder.<ru.pandemic.entity.Villus>of(ru.pandemic.entity.Villus::new, MobCategory.MONSTER)
                        .sized(0.6f, 1.5f).eyeHeight(1.2f).clientTrackingRange(8).build(ENTITIES.key("villus")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.TapeWorm>> TAPEWORM = ENTITIES.register("tapeworm",
                () -> EntityType.Builder.<ru.pandemic.entity.TapeWorm>of(ru.pandemic.entity.TapeWorm::new, MobCategory.MONSTER)
                        .sized(0.8f, 0.5f).eyeHeight(0.3f).clientTrackingRange(8).build(ENTITIES.key("tapeworm")));

        public static final RegistryObject<EntityType<ru.pandemic.entity.Helicobacter>> HELICOBACTER = ENTITIES.register("helicobacter",
                () -> EntityType.Builder.<ru.pandemic.entity.Helicobacter>of(ru.pandemic.entity.Helicobacter::new, MobCategory.MONSTER)
                        .sized(2.2f, 2.0f).eyeHeight(1.4f).clientTrackingRange(12).fireImmune().build(ENTITIES.key("helicobacter")));

    // ======================= БЛОКИ =======================
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static RegistryObject<net.minecraft.world.level.block.Block> block(String name, java.util.function.UnaryOperator<net.minecraft.world.level.block.state.BlockBehaviour.Properties> props) {
        return BLOCKS.register(name, () -> new net.minecraft.world.level.block.Block(props.apply(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(BLOCKS.key(name)))));
    }

    public static final RegistryObject<net.minecraft.world.level.block.Block> WORM_BLOCK = block("worm_block", p -> p.strength(1.2f)
            .sound(net.minecraft.world.level.block.SoundType.SLIME_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.COLOR_PINK));
    public static final RegistryObject<net.minecraft.world.level.block.Block> MEAT_BLOCK = block("meat_block", p -> p.strength(1.0f)
            .sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED));
    public static final RegistryObject<net.minecraft.world.level.block.Block> INTESTINE_WALL = block("intestine_wall", p -> p.strength(1.0f)
            .sound(net.minecraft.world.level.block.SoundType.SLIME_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.TERRACOTTA_PINK));
    public static final RegistryObject<net.minecraft.world.level.block.Block> FAT_BLOCK = block("fat_block", p -> p.strength(0.6f)
            .sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.SAND));
    public static final RegistryObject<net.minecraft.world.level.block.Block> GLOWING_POLYP = block("glowing_polyp", p -> p.strength(0.5f)
            .lightLevel(st -> 12).sound(net.minecraft.world.level.block.SoundType.SHROOMLIGHT).mapColor(net.minecraft.world.level.material.MapColor.COLOR_ORANGE));
    public static final RegistryObject<ru.pandemic.block.CavityBlock> CAVITY = BLOCKS.register("cavity",
            () -> new ru.pandemic.block.CavityBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(BLOCKS.key("cavity"))
                    .replaceable().noCollision().noOcclusion().noLootTable().noTerrainParticles()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED)));
    public static final RegistryObject<ru.pandemic.block.StomachPortalBlock> STOMACH_PORTAL = BLOCKS.register("stomach_portal",
            () -> new ru.pandemic.block.StomachPortalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(BLOCKS.key("stomach_portal")).noCollision().strength(-1.0f)
                    .sound(net.minecraft.world.level.block.SoundType.HONEY_BLOCK).lightLevel(st -> 11).noLootTable()));
        public static final RegistryObject<ru.pandemic.block.MethaneBlock> METHANE = BLOCKS.register("methane",
                () -> new ru.pandemic.block.MethaneBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(BLOCKS.key("methane"))
                        .replaceable().noCollision().noOcclusion().noLootTable().pushReaction(net.minecraft.world.level.material.PushReaction.POPPED)));
        public static final RegistryObject<net.minecraft.world.level.block.Block> BEZOAR_ORE = block("bezoar_ore", p -> p.strength(2.5f)
                .sound(net.minecraft.world.level.block.SoundType.BONE_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.TERRACOTTA_PINK));
        public static final RegistryObject<net.minecraft.world.level.block.Block> GALLSTONE_ORE = block("gallstone_ore", p -> p.strength(2.5f)
                .sound(net.minecraft.world.level.block.SoundType.BONE_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.COLOR_ORANGE));
        public static final RegistryObject<net.minecraft.world.level.block.Block> UNDIGESTED_CHEST = block("undigested_chest", p -> p.strength(2.0f)
                .sound(net.minecraft.world.level.block.SoundType.WOOD).mapColor(net.minecraft.world.level.material.MapColor.DIRT));
        public static final RegistryObject<net.minecraft.world.level.block.Block> WORM_NEST = block("worm_nest", p -> p.strength(1.5f)
                .sound(net.minecraft.world.level.block.SoundType.SLIME_BLOCK).mapColor(net.minecraft.world.level.material.MapColor.COLOR_PINK));
    public static final RegistryObject<net.minecraft.world.level.block.Block> MUSCLE_BLOCK = BLOCKS.register("muscle_block",
            () -> new ru.pandemic.block.MuscleBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("muscle_block")).strength(1.4f)
                    .sound(net.minecraft.world.level.block.SoundType.SLIME_BLOCK)
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED)));
    // ======================= ЗАРАЗНАЯ ВОДА =======================
    public static final DeferredRegister<net.minecraftforge.fluids.FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MODID);
    public static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, MODID);
    public static final RegistryObject<net.minecraftforge.fluids.FluidType> INFECTED_WATER_TYPE = FLUID_TYPES.register("infected_water",
            () -> new ru.pandemic.fluid.InfectedWaterType(net.minecraftforge.fluids.FluidType.Properties.create()
                    .descriptionId("block.pandemic.infected_water").canSwim(true).canDrown(true).canExtinguish(true)
                    .supportsBoating(true).canConvertToSource(false).fallDistanceModifier(0f).canHydrate(false)
                    .sound(net.minecraftforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(net.minecraftforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final RegistryObject<net.minecraftforge.fluids.ForgeFlowingFluid.Source> INFECTED_WATER = FLUIDS.register("infected_water",
            () -> new net.minecraftforge.fluids.ForgeFlowingFluid.Source(infectedWaterProps()));
    public static final RegistryObject<net.minecraftforge.fluids.ForgeFlowingFluid.Flowing> FLOWING_INFECTED_WATER = FLUIDS.register("flowing_infected_water",
            () -> new net.minecraftforge.fluids.ForgeFlowingFluid.Flowing(infectedWaterProps()));
    public static final RegistryObject<net.minecraft.world.level.block.LiquidBlock> INFECTED_WATER_BLOCK = BLOCKS.register("infected_water",
            () -> new net.minecraft.world.level.block.LiquidBlock(INFECTED_WATER, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(BLOCKS.key("infected_water"))
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GREEN).noCollision().strength(100.0f)
                    .noLootTable().replaceable().liquid()));

    private static net.minecraftforge.fluids.ForgeFlowingFluid.Properties infectedWaterProps() {
        return new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(INFECTED_WATER_TYPE, INFECTED_WATER, FLOWING_INFECTED_WATER)
                .bucket(() -> INFECTED_WATER_BUCKET.get()).block(INFECTED_WATER_BLOCK).slopeFindDistance(4).levelDecreasePerBlock(1);

    }
    public static final RegistryObject<Item> ACID_BUCKET = item("acid_bucket",
        p -> new net.minecraft.world.item.BucketItem(PandemicMod.ACID_FLUID, p.craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));

    // ======================= ЖЕЛУДОК: МОБЫ =======================
    public static final RegistryObject<EntityType<ru.pandemic.entity.Worm>> WORM = ENTITIES.register("worm",
            () -> EntityType.Builder.<ru.pandemic.entity.Worm>of(ru.pandemic.entity.Worm::new, MobCategory.MONSTER)
                    .sized(0.5f, 0.3f).eyeHeight(0.15f).clientTrackingRange(8).build(ENTITIES.key("worm")));
    public static final RegistryObject<EntityType<ru.pandemic.entity.Poop>> POOP = ENTITIES.register("poop",
            () -> EntityType.Builder.<ru.pandemic.entity.Poop>of(ru.pandemic.entity.Poop::new, MobCategory.MONSTER)
                    .sized(0.5f, 0.6f).eyeHeight(0.4f).clientTrackingRange(8).build(ENTITIES.key("poop")));
    public static final RegistryObject<EntityType<ru.pandemic.entity.GiantWorm>> GIANT_WORM = ENTITIES.register("giant_worm",
            () -> EntityType.Builder.<ru.pandemic.entity.GiantWorm>of(ru.pandemic.entity.GiantWorm::new, MobCategory.MONSTER)
                    .sized(2.0f, 1.8f).eyeHeight(1.2f).clientTrackingRange(12).fireImmune().build(ENTITIES.key("giant_worm")));
        public static final RegistryObject<EntityType<ru.pandemic.entity.ResidentCentipede>> RESIDENT_CENTIPEDE = ENTITIES.register("resident_centipede",
                () -> EntityType.Builder.<ru.pandemic.entity.ResidentCentipede>of(ru.pandemic.entity.ResidentCentipede::new, MobCategory.MONSTER)
                        .sized(1.4f, 1.0f).eyeHeight(0.6f).clientTrackingRange(10).build(ENTITIES.key("resident_centipede")));

    // ======================= ЖЕЛУДОК: ГЕНЕРАЦИЯ =======================
    public static final DeferredRegister<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.chunk.ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, MODID);
    public static final RegistryObject<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.chunk.ChunkGenerator>> STOMACH_GENERATOR =
            CHUNK_GENERATORS.register("stomach", () -> ru.pandemic.world.StomachChunkGenerator.CODEC);

    public static final RegistryObject<EntityType<SneezeBomb>> SNEEZE_BOMB_ENTITY = ENTITIES.register("sneeze_bomb",
            () -> EntityType.Builder.<SneezeBomb>of(SneezeBomb::new, MobCategory.MISC)
                    .noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build(ENTITIES.key("sneeze_bomb")));

    // ======================= ЛЕКАРСТВА =======================
    public static final RegistryObject<Item> CHICKEN_SOUP = item("chicken_soup", p -> new CureItem(p.stacksTo(16),
            "Лечит все вирусы:\nчихотку, икотку, простуду и т.д.", SoundEvents.GENERIC_DRINK.value(),
            (sp, s) -> cureCategory(sp, Category.VIRUS)));

    public static final RegistryObject<Item> ANTIBIOTIC = item("antibiotic", p -> new CureItem(p.stacksTo(16),
            "Лечит все бактерии:\nкрысиную лихорадку, чесотку, плесенелёз...", SoundEvents.GENERIC_EAT.value(),
            (sp, s) -> cureCategory(sp, Category.BACTERIA)));

    public static final RegistryObject<Item> CHARCOAL = item("activated_charcoal", p -> new CureItem(p.stacksTo(16),
            "Лечит все желудочные болезни:\nотравление, метеоризм, радужную тошноту...", SoundEvents.GENERIC_EAT.value(),
            (sp, s) -> cureCategory(sp, Category.STOMACH)));

    public static final RegistryObject<Item> FOIL_HAT = item("foil_hat", p -> new CureItem(p.stacksTo(4),
            "Защищает мозг от излучения.\nЛечит мозговые болезни: мычание,\nкапслок, склероз, паранойю...", SoundEvents.ARMOR_EQUIP_IRON.value(),
            (sp, s) -> cureCategory(sp, Category.MIND)));

    public static final RegistryObject<Item> ANTIDOTE = item("anomaly_antidote", p -> new CureItem(p.stacksTo(16).rarity(Rarity.UNCOMMON),
            "Лечит аномалии:\nгигантизм, левитоз, телепортит...", SoundEvents.GENERIC_DRINK.value(),
            (sp, s) -> cureCategory(sp, Category.ANOMALY)));

    public static final RegistryObject<Item> PLACEBO = item("placebo_pills", p -> new CureItem(p.stacksTo(64),
            "«Таблетка от всего».\nРаботает в 10% случаев.\nХронические болезни не лечит.\nНе ешьте больше 8 подряд!", SoundEvents.GENERIC_EAT.value(),
            PandemicMod::placebo));

    public static final RegistryObject<Item> VACCINE = item("vaccine", p -> new CureItem(p.stacksTo(16).rarity(Rarity.UNCOMMON),
            "Иммунитет ко ВСЕМ болезням на 20 минут.\nНе лечит, если вы уже больны.", SoundEvents.BEE_STING,
            (sp, s) -> {
                DiseaseData.vaccinate(sp, 1200);
                sp.sendSystemMessage(Component.literal("💉 Ты теперь прививочная").withStyle(ChatFormatting.AQUA));
                return true;
            }));

    public static final RegistryObject<Item> SCP_500 = item("scp_500", p -> new CureItem(p.stacksTo(8).rarity(Rarity.EPIC),
            "SCP-500 «Панацея».\nЛечит ВСЁ и даёт иммунитет на 10 минут.", SoundEvents.GENERIC_EAT.value(),
            (sp, s) -> {
                int n = DiseaseData.cureAll(sp, true);
                DiseaseData.vaccinate(sp, 600);
                sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                sp.sendSystemMessage(Component.literal("SCP-500: вылечено болезней — " + n + ". Вы чувствуете себя прекрасно.")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
                return true;
            }));

    // ======================= ИНСТРУМЕНТЫ =======================
    public static final RegistryObject<Item> THERMOMETER = item("thermometer", p -> new ThermometerItem(p.durability(20)));
    public static final RegistryObject<Item> TONOMETER = item("tonometer", p -> new ru.pandemic.item.MedicalToolItem(p.durability(30),
            ru.pandemic.disease.Category.PRESSURE, false,
            "ПКМ — измерить давление себе, ПКМ по игроку — ему\nЛечит болезни давления и сердца (даже хронические)\n30 измерений"));
    public static final RegistryObject<Item> SCALPEL = item("scalpel", p -> new ru.pandemic.item.MedicalToolItem(p.durability(12),
            ru.pandemic.disease.Category.SURGERY, true,
            "ПКМ — прооперировать себя, ПКМ по игроку — его\nУдаляет парапроктит, опухоли и ВСЕ виды рака\nОперация отнимает 2 сердца здоровья\n12 операций"));
    public static final RegistryObject<Item> ENCYCLOPEDIA = item("disease_encyclopedia", p -> new EncyclopediaItem(p.stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SYRINGE = item("mystery_syringe", p -> new SyringeItem(p.stacksTo(64)));
    public static final RegistryObject<Item> SNEEZE_BOMB = item("sneeze_bomb", p -> new SneezeBombItem(p.stacksTo(64)));
    
    // ======================= БАНКИ С МОБАМИ (как яйца призыва) =======================
        public static final RegistryObject<Item> JAR_ZOMBIE = item("jar_sneezy_zombie", p -> new MobJarItem(p, SNEEZY_ZOMBIE));
        public static final RegistryObject<Item> JAR_PATIENT_ZERO = item("jar_patient_zero", p -> new MobJarItem(p.rarity(Rarity.EPIC), PATIENT_ZERO));
        public static final RegistryObject<Item> JAR_RAT = item("jar_plague_rat", p -> new MobJarItem(p, PLAGUE_RAT));
        public static final RegistryObject<Item> JAR_FLEA = item("jar_giant_flea", p -> new MobJarItem(p, GIANT_FLEA));
        public static final RegistryObject<Item> JAR_BACILLUS = item("jar_bacillus", p -> new MobJarItem(p, BACILLUS));
        public static final RegistryObject<Item> JAR_VAMPIRE_BAT = item("jar_vampire_bat", p -> new MobJarItem(p, VAMPIRE_BAT));
        public static final RegistryObject<Item> JAR_MOSQUITO = item("jar_mosquito", p -> new MobJarItem(p, MOSQUITO));
        public static final RegistryObject<Item> JAR_HOUSEFLY = item("jar_housefly", p -> new MobJarItem(p, HOUSEFLY));
        public static final RegistryObject<Item> JAR_TICK = item("jar_tick", p -> new MobJarItem(p, TICK));
        public static final RegistryObject<Item> JAR_PIGEON = item("jar_pigeon", p -> new MobJarItem(p, PIGEON));
        public static final RegistryObject<Item> JAR_COCKROACH = item("jar_cockroach", p -> new MobJarItem(p, COCKROACH));
        public static final RegistryObject<Item> JAR_DOCTOR = item("jar_doctor", p -> new MobJarItem(p.rarity(Rarity.RARE), DOCTOR));
        public static final RegistryObject<Item> JAR_INFECTED_SKELETON = item("jar_infected_skeleton", p -> new MobJarItem(p, INFECTED_SKELETON));
        public static final RegistryObject<Item> JAR_WORM = item("jar_worm", p -> new MobJarItem(p, WORM));
        public static final RegistryObject<Item> JAR_POOP = item("jar_poop", p -> new MobJarItem(p, POOP));
        public static final RegistryObject<Item> JAR_GIANT_WORM = item("jar_giant_worm", p -> new MobJarItem(p.rarity(Rarity.EPIC), GIANT_WORM));
        public static final RegistryObject<Item> JAR_TUMOR = item("jar_tumor", p -> new MobJarItem(p, TUMOR_MOB));
        public static final RegistryObject<Item> JAR_LEECH = item("jar_leech", p -> new MobJarItem(p, LEECH));
        public static final RegistryObject<Item> JAR_LEUKOCYTE = item("jar_leukocyte", p -> new MobJarItem(p, LEUKOCYTE));
        public static final RegistryObject<Item> JAR_VILLUS = item("jar_villus", p -> new MobJarItem(p, VILLUS));
        public static final RegistryObject<Item> JAR_TAPEWORM = item("jar_tapeworm", p -> new MobJarItem(p, TAPEWORM));
        public static final RegistryObject<Item> JAR_HELICOBACTER = item("jar_helicobacter", p -> new MobJarItem(p.rarity(Rarity.EPIC), HELICOBACTER));
        public static final RegistryObject<Item> JAR_FRIENDLY_WORM = item("jar_friendly_worm", p -> new MobJarItem(p, FRIENDLY_WORM));
        public static final RegistryObject<Item> JAR_RESIDENT_CENTIPEDE = item("jar_resident_centipede", p -> new MobJarItem(p.rarity(Rarity.RARE), RESIDENT_CENTIPEDE));
        // ======================= ГЛИСТЫ И ЖЕЛУДОК =======================
        private static RegistryObject<Item> blockItemOf(String name, java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> b) {
        return item(name, p -> new net.minecraft.world.item.BlockItem(b.get(), p.useBlockDescriptionPrefix()));
        }
        public static final RegistryObject<Item> MUSCLE_FIBER = item("muscle_fiber", p -> new Item(p));
        public static final RegistryObject<Item> WORM_BOW = item("worm_bow", p -> new ru.pandemic.item.WormBowItem(p.stacksTo(1).durability(96)));
        public static final RegistryObject<Item> TUMOR = item("tumor", p -> new ru.pandemic.item.TumorItem(p.stacksTo(16),
                "Вырезанная опухоль.\nЕсли съесть — заразишься случайным раком."));
        public static final RegistryObject<Item> WORM_ITEM = item("worm", p -> new Item(p));
        public static final RegistryObject<Item> WORM_SWORD = item("worm_sword", p -> new ru.pandemic.item.WormSwordItem(
                p.sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 10.0f, -2.4f).rarity(Rarity.EPIC).fireResistant()));
        public static final RegistryObject<Item> INFECTED_WATER_BUCKET = item("infected_water_bucket",
                p -> new net.minecraft.world.item.BucketItem(INFECTED_WATER, p.craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
        public static final RegistryObject<Item> WORM_BLOCK_ITEM = blockItem("worm_block", WORM_BLOCK);
        public static final RegistryObject<Item> MEAT_BLOCK_ITEM = blockItem("meat_block", MEAT_BLOCK);
        public static final RegistryObject<Item> INTESTINE_WALL_ITEM = blockItem("intestine_wall", INTESTINE_WALL);
        public static final RegistryObject<Item> FAT_BLOCK_ITEM = blockItem("fat_block", FAT_BLOCK);
        public static final RegistryObject<Item> GLOWING_POLYP_ITEM = blockItem("glowing_polyp", GLOWING_POLYP);
        public static final RegistryObject<Item> BEZOAR_ORE_ITEM = blockItem("bezoar_ore", BEZOAR_ORE);
        public static final RegistryObject<Item> GALLSTONE_ORE_ITEM = blockItem("gallstone_ore", GALLSTONE_ORE);
        public static final RegistryObject<Item> UNDIGESTED_CHEST_ITEM = blockItem("undigested_chest", UNDIGESTED_CHEST);
        public static final RegistryObject<Item> WORM_NEST_ITEM = blockItem("worm_nest", WORM_NEST);
        public static final RegistryObject<Item> METHANE_ITEM = blockItemOf("methane", METHANE);
        public static final RegistryObject<Item> CAVITY_ITEM = blockItemOf("cavity", CAVITY);
        public static final RegistryObject<Item> STOMACH_PORTAL_ITEM = blockItemOf("stomach_portal", STOMACH_PORTAL);

        public static final RegistryObject<Item> GALLSTONE = item("gallstone", p -> new Item(p));
        public static final RegistryObject<Item> BILE = item("bile", p -> new Item(p));
        public static final RegistryObject<Item> ENZYME = item("enzyme", p -> new Item(p));

        public static final RegistryObject<Item> BEZOAR = item("bezoar", p -> new CureItem(p.stacksTo(16),
                "Безоар. Противоядие: снимает яды\nи лечит отравления.", SoundEvents.GENERIC_EAT.value(),
                (sp, s) -> {
                sp.removeEffect(MobEffects.POISON);
                sp.removeEffect(MobEffects.WITHER);
                sp.removeEffect(MobEffects.NAUSEA);
                sp.removeEffect(MobEffects.HUNGER);
                int n = 0;
                for (String id : new String[]{"food_poisoning", "mushroom_poisoning", "botulism", "mercury_poisoning", "lead_poisoning", "salmonellosis"}) {
                        Disease d = Diseases.get(id);
                        if (d != null && DiseaseData.has(sp, d)) { DiseaseData.cure(sp, d, true); n++; }
                }
                sp.sendSystemMessage(Component.literal("Безоар: яды выведены" + (n > 0 ? ", вылечено болезней: " + n : "") + ".").withStyle(ChatFormatting.GREEN));
                return true;
                }));

        public static final RegistryObject<Item> ANTACID = item("antacid", p -> new CureItem(p.stacksTo(16),
                "Антацид. 10 минут защиты от кислоты\nЖелудка и плевков Хеликобактера.", SoundEvents.GENERIC_DRINK.value(),
                (sp, s) -> {
                ru.pandemic.disease.BodyState.tag(sp).putLong("antacid_until", sp.level().getGameTime() + 12000);
                sp.sendSystemMessage(Component.literal("Антацид: кислота Желудка вам не страшна 10 минут.").withStyle(ChatFormatting.AQUA));
                return true;
                }));

        public static final RegistryObject<Item> IMMUNE_SERUM = item("immune_serum", p -> new CureItem(p.stacksTo(16).rarity(Rarity.UNCOMMON),
                "Иммунная сыворотка. Иммунитет ко всем\nболезням на 15 минут.", SoundEvents.BEE_STING,
                (sp, s) -> {
                DiseaseData.vaccinate(sp, 900);
                sp.sendSystemMessage(Component.literal("💉 Иммунитет на 15 минут.").withStyle(ChatFormatting.AQUA));
                return true;
                }));
        public static final RegistryObject<Item> MUSCLE_BLOCK_ITEM = blockItem("muscle_block", MUSCLE_BLOCK);
        public static final RegistryObject<Item> CIGARETTE = item("cigarette", p -> new ru.pandemic.item.CigaretteItem(p.stacksTo(20),
                "Сила и скорость на минуту, головокружение на секунду.\nВызывает рак."));
        public static final RegistryObject<Item> BANDAGE = item("bandage", p -> new ru.pandemic.item.BandageItem(p.stacksTo(16),
                "ПКМ: перевязать себя, ПКМ по игроку: его.\nЛечит переломы и ожоги."));
        public static final RegistryObject<Item> FLESH = item("flesh", p -> new ru.pandemic.item.FleshItem(p.stacksTo(16),
                "Обычная плоть.\nЕсли съесть, заболеешь Куру."));
        
        // Алиас для удобства использования в Diseases.dropFleshItem()
        public static final RegistryObject<Item> FLESH_ITEM = FLESH;


    private static RegistryObject<Item> blockItem(String name, RegistryObject<net.minecraft.world.level.block.Block> b) {
        return item(name, p -> new net.minecraft.world.item.BlockItem(b.get(), p.useBlockDescriptionPrefix()));
    }

    // ======================= АНОМАЛЬНАЯ ЕДА =======================
    public static final RegistryObject<Item> BALYK = item("balyk", p -> new BalykItem(p.stacksTo(1).rarity(Rarity.RARE)));

    // ======================= ВКЛАДКА В ТВОРЧЕСКОМ РЕЖИМЕ =======================
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("pandemic", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .title(Component.translatable("itemGroup.pandemic"))
            .icon(() -> ENCYCLOPEDIA.get().getDefaultInstance())
            .displayItems((params, output) -> TAB_ITEMS.forEach(i -> output.accept(i.get())))
            .build());

    private static RegistryObject<Item> item(String name, Function<Item.Properties, Item> factory) {
        RegistryObject<Item> obj = ITEMS.register(name, () -> factory.apply(new Item.Properties().setId(ITEMS.key(name))));
        TAB_ITEMS.add(obj);
        return obj;
    }

    private static boolean cureCategory(ServerPlayer sp, Category category) {
        int n = DiseaseData.cureCategory(sp, category);
        if (n == 0) {
            sp.sendSystemMessage(Component.literal("Вкусно. Но у вас нет болезней типа «" + category.title + "».").withStyle(ChatFormatting.GRAY));
        }
        return true;
    }

    private static boolean placebo(ServerPlayer sp, net.minecraft.world.item.ItemStack stack) {
        // передозировка: 8 таблеток подряд (с перерывами не больше 30 секунд)
        var tag = sp.getPersistentData();
        long now = sp.level().getGameTime();
        int n = now - tag.getLongOr("pandemic_placebo_t", -10000L) > 600 ? 1 : tag.getIntOr("pandemic_placebo_n", 0) + 1;
        tag.putLong("pandemic_placebo_t", now);
        tag.putInt("pandemic_placebo_n", n);
        if (n >= 8) {
            tag.putInt("pandemic_placebo_n", 0);
            sp.addEffect(new MobEffectInstance(MobEffects.POISON, 300, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 300, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 1));
            sp.sendSystemMessage(Component.literal("☣ Попалась наркоманка! Теперь страдай.").withStyle(ChatFormatting.DARK_RED));
            return true;
        }
        List<Disease> active = new ArrayList<>();
        for (Disease d : DiseaseData.active(sp).keySet()) if (!d.permanent()) active.add(d);
        if (!active.isEmpty() && sp.getRandom().nextFloat() < 0.10f) {
            DiseaseData.cure(sp, active.get(sp.getRandom().nextInt(active.size())), true);
            sp.sendSystemMessage(Component.literal("К сожалению помогло.").withStyle(ChatFormatting.GREEN));
        } else {
            sp.addEffect(new MobEffectInstance(MobEffects.LUCK, 600, 0));
            sp.sendSystemMessage(Component.literal(n >= 5 ? "Кринж. Желудок уже начинает ненавидеть тебя (" + n + "/8)."
                    : "Бесполезно.").withStyle(n >= 5 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
        return true;
    }

    public PandemicMod(FMLJavaModLoadingContext context) {
        var modBus = context.getModBusGroup();

        BLOCKS.register(modBus);
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
        CHUNK_GENERATORS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        TABS.register(modBus);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModConfigEvent.Loading.getBus(modBus).addListener(e -> Config.onLoad(e.getConfig()));
        ModConfigEvent.Reloading.getBus(modBus).addListener(e -> Config.onLoad(e.getConfig()));

        EntityAttributeCreationEvent.BUS.addListener(PandemicMod::onAttributes);
        SpawnPlacementRegisterEvent.BUS.addListener(PandemicMod::onSpawnPlacements);
        RegisterCommandsEvent.BUS.addListener(DiseaseCommands::register);
        DiseaseEvents.register();
        ru.pandemic.disease.CentipedeEvents.register();
        ru.pandemic.network.PandemicNetwork.init();

        LOGGER.info("Пандемия загружена: {} болезней. Мойте руки!", Diseases.all().size());
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(SNEEZY_ZOMBIE.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 24.0).build());
        event.put(PATIENT_ZERO.get(), PatientZero.createAttributes().build());
        event.put(PLAGUE_RAT.get(), PlagueRat.createAttributes().build());
        event.put(GIANT_FLEA.get(), GiantFlea.createAttributes().build());
        event.put(BACILLUS.get(), Monster.createMonsterAttributes().build());
        event.put(VAMPIRE_BAT.get(), Bat.createAttributes().add(Attributes.MAX_HEALTH, 8.0).build());
        event.put(MOSQUITO.get(), Bat.createAttributes().add(Attributes.MAX_HEALTH, 1.0).build());
        event.put(HOUSEFLY.get(), Bat.createAttributes().add(Attributes.MAX_HEALTH, 1.0).build());
        event.put(TICK.get(), Tick.createAttributes().build());
        event.put(PIGEON.get(), Chicken.createAttributes().build());
        event.put(COCKROACH.get(), Cockroach.createAttributes().build());
        event.put(DOCTOR.get(), ru.pandemic.entity.Doctor.createAttributes().build());
        event.put(WORM.get(), ru.pandemic.entity.Worm.createAttributes().build());
        event.put(POOP.get(), ru.pandemic.entity.Poop.createAttributes().build());
        event.put(GIANT_WORM.get(), ru.pandemic.entity.GiantWorm.createAttributes().build());
        event.put(INFECTED_SKELETON.get(), net.minecraft.world.entity.monster.skeleton.Skeleton.createAttributes().add(Attributes.ATTACK_DAMAGE, 3.0).build());
        event.put(FRIENDLY_WORM.get(), ru.pandemic.entity.FriendlyWorm.createAttributes().build());
        event.put(TUMOR_MOB.get(), ru.pandemic.entity.TumorMob.createAttributes().build());
        event.put(LEECH.get(), ru.pandemic.entity.Leech.createAttributes().build());
        event.put(LEUKOCYTE.get(), ru.pandemic.entity.Leukocyte.createAttributes().build());
        event.put(VILLUS.get(), ru.pandemic.entity.Villus.createAttributes().build());
        event.put(TAPEWORM.get(), ru.pandemic.entity.TapeWorm.createAttributes().build());
        event.put(HELICOBACTER.get(), ru.pandemic.entity.Helicobacter.createAttributes().build());
        event.put(RESIDENT_CENTIPEDE.get(), ru.pandemic.entity.ResidentCentipede.createAttributes().build());
    }

    /** Тёплый ли биом (не идёт снег и не холодно). */
    private static boolean warm(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos pos) {
        var biome = level.getBiome(pos).value();
        return biome.getBaseTemperature() >= 0.3f && !biome.coldEnoughToSnow(pos, level.getSeaLevel());
    }

    private static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        var op = SpawnPlacementRegisterEvent.Operation.REPLACE;
        var hm = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        event.register(SNEEZY_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(PATIENT_ZERO.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(PLAGUE_RAT.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(GIANT_FLEA.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(BACILLUS.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(VAMPIRE_BAT.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        // мухи и комары не появляются в зимних (снежных) биомах
        event.register(MOSQUITO.get(), SpawnPlacementTypes.NO_RESTRICTIONS, hm, (t, l, r, pos, rnd) -> warm(l, pos) && Mob.checkMobSpawnRules(t, l, r, pos, rnd), op);
        event.register(HOUSEFLY.get(), SpawnPlacementTypes.NO_RESTRICTIONS, hm, (t, l, r, pos, rnd) -> warm(l, pos) && Mob.checkMobSpawnRules(t, l, r, pos, rnd), op);
        event.register(INFECTED_SKELETON.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(WORM.get(), SpawnPlacementTypes.NO_RESTRICTIONS, hm, Mob::checkMobSpawnRules, op);
        event.register(POOP.get(), SpawnPlacementTypes.ON_GROUND, hm, Mob::checkMobSpawnRules, op);
        event.register(GIANT_WORM.get(), SpawnPlacementTypes.ON_GROUND, hm, Mob::checkMobSpawnRules, op);
        event.register(TICK.get(), SpawnPlacementTypes.ON_GROUND, hm, Mob::checkMobSpawnRules, op);
        event.register(PIGEON.get(), SpawnPlacementTypes.ON_GROUND, hm, Animal::checkAnimalSpawnRules, op);
        event.register(COCKROACH.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
        event.register(RESIDENT_CENTIPEDE.get(), SpawnPlacementTypes.ON_GROUND, hm, Monster::checkMonsterSpawnRules, op);
    }
    // ======================= КИСЛОТА ЖЕЛУДКА =======================
        public static final RegistryObject<net.minecraftforge.fluids.FluidType> ACID_TYPE = FLUID_TYPES.register("acid",
                () -> new ru.pandemic.fluid.AcidFluidType(net.minecraftforge.fluids.FluidType.Properties.create()
                        .descriptionId("block.pandemic.acid").canSwim(true).canDrown(true).canExtinguish(true)
                        .supportsBoating(false).canConvertToSource(false).fallDistanceModifier(0f).canHydrate(false)
                        .sound(net.minecraftforge.common.SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                        .sound(net.minecraftforge.common.SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
        public static final RegistryObject<net.minecraftforge.fluids.ForgeFlowingFluid.Source> ACID_FLUID = FLUIDS.register("acid",
                () -> new net.minecraftforge.fluids.ForgeFlowingFluid.Source(acidProps()));
        public static final RegistryObject<net.minecraftforge.fluids.ForgeFlowingFluid.Flowing> FLOWING_ACID = FLUIDS.register("flowing_acid",
                () -> new net.minecraftforge.fluids.ForgeFlowingFluid.Flowing(acidProps()));
        public static final RegistryObject<net.minecraft.world.level.block.LiquidBlock> ACID = BLOCKS.register("acid",
                () -> new net.minecraft.world.level.block.LiquidBlock(ACID_FLUID, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(BLOCKS.key("acid"))
                        .mapColor(net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GREEN).noCollision().strength(100.0f)
                        .lightLevel(st -> 7).noLootTable().replaceable().liquid()));

        private static net.minecraftforge.fluids.ForgeFlowingFluid.Properties acidProps() {
        return new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(ACID_TYPE, ACID_FLUID, FLOWING_ACID)
                .bucket(() -> ACID_BUCKET.get()).block(ACID).slopeFindDistance(3).levelDecreasePerBlock(2);
        }
}
