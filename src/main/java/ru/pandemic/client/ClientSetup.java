package ru.pandemic.client;

import ru.pandemic.client.model.PandemicModels;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.pandemic.PandemicMod;
import ru.pandemic.client.model.TumorMobModel;
import ru.pandemic.client.model.LeechModel;
import ru.pandemic.client.model.LeukocyteModel;
import ru.pandemic.client.model.VillusModel;
import ru.pandemic.client.model.TapeWormModel;
import ru.pandemic.client.model.HelicobacterModel;

/** Регистрация рендереров мобов (только на клиенте). */
@Mod.EventBusSubscriber(modid = PandemicMod.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PandemicRenderers.layer("sneezy_zombie"), PandemicModels.SneezyZombieModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("patient_zero"), PandemicModels.PatientZeroModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("plague_rat"), PandemicModels.PlagueRatModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("giant_flea"), PandemicModels.GiantFleaModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("bacillus"), PandemicModels.BacillusModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("vampire_bat"), PandemicModels.VampireBatModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("mosquito"), PandemicModels.MosquitoModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("housefly"), PandemicModels.HouseflyModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("tick"), PandemicModels.TickModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("pigeon"), PandemicModels.PigeonModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("cockroach"), PandemicModels.CockroachModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("doctor"), PandemicModels.DoctorModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("infected_skeleton"), PandemicModels.InfectedSkeletonModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("worm"), PandemicModels.WormModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("friendly_worm"), PandemicModels.WormModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("giant_worm"), PandemicModels.GiantWormModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("poop"), PandemicModels.PoopModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("tumor_mob"), TumorMobModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("leech"), LeechModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("leukocyte"), LeukocyteModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("villus"), VillusModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("tapeworm"), TapeWormModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("helicobacter"), HelicobacterModel::createBodyLayer);
        event.registerLayerDefinition(PandemicRenderers.layer("resident_centipede"), ru.pandemic.client.model.ResidentCentipedeModel::createBodyLayer);
        
    }

    /** Внешний вид больных: слой поверх модели игрока (для всех типов скинов). */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (net.minecraft.world.entity.player.PlayerModelType type : event.getModelTypes()) {
            net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer> r = event.getPlayerRenderer(type);
            if (r != null) r.addLayer(new DiseaseLookLayer(r));
        }
        net.minecraft.client.renderer.entity.VillagerRenderer vr = event.getEntityRenderer(net.minecraft.world.entity.EntityTypes.VILLAGER);
        if (vr != null) vr.addLayer(new VillagerSickLayer(vr));
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // имя текстуры/слоя, конструктор модели, тень, масштаб, угол падения при смерти
        event.registerEntityRenderer(PandemicMod.SNEEZY_ZOMBIE.get(), c -> new PandemicRenderers.Simple<>(c, "sneezy_zombie", PandemicModels.SneezyZombieModel::new, 0.5f, 0.94f, 90));
        event.registerEntityRenderer(PandemicMod.PATIENT_ZERO.get(), c -> new PandemicRenderers.Simple<>(c, "patient_zero", PandemicModels.PatientZeroModel::new, 0.6f, 1.3f, 90));
        event.registerEntityRenderer(PandemicMod.PLAGUE_RAT.get(), c -> new PandemicRenderers.Simple<>(c, "plague_rat", PandemicModels.PlagueRatModel::new, 0.3f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.GIANT_FLEA.get(), c -> new PandemicRenderers.Simple<>(c, "giant_flea", PandemicModels.GiantFleaModel::new, 0.3f, 0.9f, 180));
        event.registerEntityRenderer(PandemicMod.BACILLUS.get(), c -> new PandemicRenderers.BacillusRenderer<>(c, PandemicModels.BacillusModel::new));
        event.registerEntityRenderer(PandemicMod.VAMPIRE_BAT.get(), c -> new PandemicRenderers.Simple<>(c, "vampire_bat", PandemicModels.VampireBatModel::new, 0.25f, 0.9f, 90));
        event.registerEntityRenderer(PandemicMod.MOSQUITO.get(), c -> new PandemicRenderers.Simple<>(c, "mosquito", PandemicModels.MosquitoModel::new, 0.2f, 0.4f, 180));
        event.registerEntityRenderer(PandemicMod.HOUSEFLY.get(), c -> new PandemicRenderers.Simple<>(c, "housefly", PandemicModels.HouseflyModel::new, 0.2f, 0.4f, 180));
        event.registerEntityRenderer(PandemicMod.TICK.get(), c -> new PandemicRenderers.Simple<>(c, "tick", PandemicModels.TickModel::new, 0.3f, 0.8f, 180));
        event.registerEntityRenderer(PandemicMod.PIGEON.get(), c -> new PandemicRenderers.Simple<>(c, "pigeon", PandemicModels.PigeonModel::new, 0.3f, 1.0f, 90));
        event.registerEntityRenderer(PandemicMod.COCKROACH.get(), c -> new PandemicRenderers.Simple<>(c, "cockroach", PandemicModels.CockroachModel::new, 0.3f, 0.8f, 180));
        event.registerEntityRenderer(PandemicMod.DOCTOR.get(), c -> new PandemicRenderers.Simple<>(c, "doctor", PandemicModels.DoctorModel::new, 0.5f, 0.94f, 90));
        event.registerEntityRenderer(PandemicMod.INFECTED_SKELETON.get(), c -> new PandemicRenderers.Simple<>(c, "infected_skeleton", PandemicModels.InfectedSkeletonModel::new, 0.5f, 1.0f, 90));
        event.registerEntityRenderer(PandemicMod.WORM.get(), c -> new PandemicRenderers.Simple<>(c, "worm", PandemicModels.WormModel::new, 0.25f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.FRIENDLY_WORM.get(), c -> new PandemicRenderers.Simple<>(c, "worm", PandemicModels.WormModel::new, 0.25f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.GIANT_WORM.get(), c -> new PandemicRenderers.Simple<>(c, "giant_worm", PandemicModels.GiantWormModel::new, 1.6f, 2.4f, 180));
        event.registerEntityRenderer(PandemicMod.POOP.get(), c -> new PandemicRenderers.Simple<>(c, "poop", PandemicModels.PoopModel::new, 0.35f, 1.0f, 90));
        event.registerEntityRenderer(PandemicMod.SNEEZE_BOMB_ENTITY.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(PandemicMod.TUMOR_MOB.get(), c -> new PandemicRenderers.Simple<>(c, "tumor_mob", TumorMobModel::new, 0.4f, 1.2f, 180));
        event.registerEntityRenderer(PandemicMod.LEECH.get(), c -> new PandemicRenderers.Simple<>(c, "leech", LeechModel::new, 0.2f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.LEUKOCYTE.get(), c -> new PandemicRenderers.Simple<>(c, "leukocyte", LeukocyteModel::new, 0.4f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.VILLUS.get(), c -> new PandemicRenderers.Simple<>(c, "villus", VillusModel::new, 0.3f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.TAPEWORM.get(), c -> new PandemicRenderers.Simple<>(c, "tapeworm", TapeWormModel::new, 0.3f, 1.0f, 180));
        event.registerEntityRenderer(PandemicMod.HELICOBACTER.get(), c -> new PandemicRenderers.Simple<>(c, "helicobacter", HelicobacterModel::new, 1.0f, 2.0f, 180));
        event.registerEntityRenderer(PandemicMod.RESIDENT_CENTIPEDE.get(), c -> new PandemicRenderers.Simple<>(c, "resident_centipede", ru.pandemic.client.model.ResidentCentipedeModel::new, 0.9f, 0.8f, 90));
    }

    /** Каждая муха противно жужжит (звук пчелы, только выше и нервнее). */
    @SubscribeEvent
    public static void onEntityJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof ru.pandemic.entity.Housefly fly) {
            net.minecraft.client.Minecraft.getInstance().getSoundManager().play(new FlyBuzzSound(fly));
        }
    }
}
