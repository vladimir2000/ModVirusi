package ru.pandemic.disease;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import ru.pandemic.Config;
import ru.pandemic.PandemicMod;
import ru.pandemic.entity.Bacillus;
import ru.pandemic.entity.GiantFlea;
import ru.pandemic.entity.PatientZero;
import ru.pandemic.entity.Cockroach;
import ru.pandemic.entity.Housefly;
import ru.pandemic.entity.Mosquito;
import ru.pandemic.entity.Pigeon;
import ru.pandemic.entity.Tick;
import ru.pandemic.entity.VampireBat;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.wolf.Wolf;
import ru.pandemic.entity.PlagueRat;
import ru.pandemic.entity.SneezyZombie;

import java.util.Map;

/** Все игровые события: тики болезней, заражение, чат, дроп с мобов. */
public final class DiseaseEvents {
    private DiseaseEvents() {}

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(DiseaseEvents::onPlayerTick);
        LivingHurtEvent.BUS.addListener(DiseaseEvents::onHurt);
        LivingDeathEvent.BUS.addListener(DiseaseEvents::onDeath);
        LivingEntityUseItemEvent.Finish.BUS.addListener(DiseaseEvents::onEat);
        ServerChatEvent.BUS.addListener(DiseaseEvents::onChat);
        net.minecraftforge.event.level.BlockEvent.BreakEvent.BUS.addListener(DiseaseEvents::onBreak);
        VillagerSickness.register();
        ru.pandemic.world.Stomach.register();
        ru.pandemic.disease.NewContent.register();
        ru.pandemic.world.StomachEvents.register();
        ru.pandemic.world.AcidEvents.register();
    }

    /** Ломать дерево голыми руками — занозы. */
    private static void onBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer p && p.getMainHandItem().isEmpty()
                && event.getState().is(net.minecraft.tags.BlockTags.LOGS)) {
            tryInfect(p, Diseases.get("splinter"), 0.15, "били дерево голыми руками");
        }
    }

    /** Слишком высокая температура — игрок загорается! */
    private static void fever(ServerPlayer p) {
        double t = DiseaseData.temperature(p);
        if (t < 40.5 || p.isInWaterOrRain() || p.isCreative() || p.isSpectator()) return;
        if (p.getRandom().nextFloat() < 0.3f) {
            p.setRemainingFireTicks(Math.max(p.getRemainingFireTicks(), 60));
            p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 15, 0.3, 0.6, 0.3, 0.02);
            p.sendSystemMessage(Component.literal("🌡 " + String.format("%.1f", t) + "°C! У вас такой жар, что вы загорелись! Прыгайте в воду!")
                    .withStyle(ChatFormatting.GOLD));
        } else if (p.getRandom().nextFloat() < 0.3f) {
            Diseases.bar(p, "🌡 " + String.format("%.1f", t) + "°C — от вас идёт дым...");
            p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, p.getX(), p.getY() + 1.8, p.getZ(), 8, 0.2, 0.2, 0.2, 0.01);
        }
    }

    /** Купание в заразной (зелёной) воде. */
    private static void infectedLake(ServerPlayer p) {
        if (!p.isInFluidType(PandemicMod.INFECTED_WATER_TYPE.get())) return;
        p.level().sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x5FD03A, 1.2f), p.getX(), p.getY() + 0.5, p.getZ(), 6, 0.4, 0.3, 0.4, 0);
        if (p.tickCount % 60 == 0) Diseases.bar(p, "☣ Вода какая-то зелёная и пахнет странно...");
        RandomSource r = p.getRandom();
        tryInfect(p, r.nextFloat() < 0.3f ? pick(r, "worms", "ascariasis", "pinworms", "tapeworm", "giardiasis") : Diseases.random(r), 0.15, "искупались в заразном озере");
    }

    /** Глисты заводятся в заразной воде рядом с игроком. */
    private static void spawnWorms(ServerPlayer p) {
        var level = p.level();
        if (level.getEntitiesOfClass(ru.pandemic.entity.Worm.class, p.getBoundingBox().inflate(32)).size() >= 6) return;
        RandomSource r = p.getRandom();
        for (int i = 0; i < 40; i++) {
            var pos = p.blockPosition().offset(r.nextInt(33) - 16, r.nextInt(17) - 8, r.nextInt(33) - 16);
            var fs = level.getFluidState(pos);
            if (fs.getFluidType() == PandemicMod.INFECTED_WATER_TYPE.get() && pos.distSqr(p.blockPosition()) > 16) {
                var worm = PandemicMod.WORM.get().create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                if (worm == null) return;
                worm.snapTo(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, r.nextFloat() * 360f, 0f);
                level.addFreshEntity(worm);
                return;
            }
        }
    }

    /** Причины болезней из окружения (раз в 5 секунд). */
    private static void environment(ServerPlayer p) {
        var level = p.level();
        RandomSource r = p.getRandom();
        if (MercurySpill.near(p)) {
            tryInfect(p, Diseases.get("mercury_poisoning"), 0.5, "надышались парами ртути");
        }
        if (level.getBlockStates(p.getBoundingBox().inflate(2)).anyMatch(st -> st.is(net.minecraft.tags.BlockTags.CAMPFIRES))) {
            tryInfect(p, Diseases.get("cancer_lung"), 0.002, "надышались дымом костра");
            tryInfect(p, Diseases.get("bronchitis"), 0.02, "дым костра");
        }
        boolean sun = level.isBrightOutside() && level.canSeeSky(p.blockPosition().above());
        if (sun && p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty()) {
            tryInfect(p, Diseases.get("cancer_skin"), 0.0005, "загорали без шапки");
            if (level.getBiome(p.blockPosition()).value().getBaseTemperature() > 1.0f)
                tryInfect(p, Diseases.get(r.nextBoolean() ? "heat_stroke" : "dehydration"), 0.02, "перегрелись на солнце");
        }
        if (p.getY() > 160) tryInfect(p, Diseases.get("altitude_sickness"), 0.1, "забрались слишком высоко");
        if (p.isInWater() && p.getY() < 20 && p.getAirSupply() < 60) tryInfect(p, Diseases.get("decompression"), 0.1, "глубокое погружение");
        if (level.getBiome(p.blockPosition()).value().coldEnoughToSnow(p.blockPosition(), level.getSeaLevel())
                && p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).isEmpty()) {
            tryInfect(p, Diseases.get(r.nextBoolean() ? "frostbite" : "hypothermia"), 0.02, "замёрзли без куртки");
        }
        if (p.isSprinting() && p.getFoodData().getFoodLevel() < 6) {
            tryInfect(p, Diseases.get(r.nextBoolean() ? "angina_pectoris" : "tachycardia"), 0.01, "бегали на голодный желудок");
        }
    }

    /** Случайная болезнь из списка id. */
    private static Disease pick(RandomSource r, String... ids) {
        return Diseases.get(ids[r.nextInt(ids.length)]);
    }

    /** Заразить с шансом (учитывает множитель из конфига и иммунитет). */
    public static boolean tryInfect(ServerPlayer p, Disease d, double chance, String reason) {
        if (d == null) return false;
        if (p.getRandom().nextDouble() >= chance * Config.infectionMultiplier) return false;
        return DiseaseData.infect(p, d, reason, false);
    }

    // ---------------- тики ----------------
    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer p) || !p.isAlive()) return;
        Ringing.tick(p);
        if (p.tickCount % 20 != 0) return;
        infectedLake(p);
        if (p.tickCount % 100 == 0) spawnWorms(p);

        DiseaseData.tickSecond(p);
        Appearance.tick(p);

        // Раз в секунду — шанс случайного заражения "Раздвоением личности" (30%)
        if (p.tickCount % 20 == 0 && !DiseaseData.has(p, Diseases.get("split_personality"))) {
            if (p.getRandom().nextFloat() < 0.30f) {
                DiseaseData.infect(p, Diseases.get("split_personality"), "случайное раздвоение личности", false);
                p.sendSystemMessage(Component.literal("🧠 ОБОИТВА! ВАШ МОЗГ РАЗДЕЛИЛСЯ! Вы заразились \"Раздвоением личности\"! Теперь вы теряете контроль над управлением и атакуете других!").withStyle(net.minecraft.ChatFormatting.GOLD));
            }
        }
        
        // Раз в 5 секунд — заражаем соседей
        if (p.tickCount % 100 == 0) {
            Map<Disease, Integer> active = DiseaseData.active(p);
            for (Disease d : active.keySet()) {
                if (!d.contagious()) continue;
                for (ServerPlayer other : p.level().getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(3), o -> o != p)) {
                    tryInfect(other, d, 0.10, "заразились от " + p.getName().getString());
                }
                for (var v : p.level().getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, p.getBoundingBox().inflate(3))) {
                    VillagerSickness.infect(v, d, 0.10);
                }
            }
        }

        // Раз в 5 секунд — переносчики рядом (голуби, летучие мыши, кошки...)
        if (p.tickCount % 100 == 50) carriersNearby(p);
        if (p.tickCount % 100 == 70) environment(p);
        if (p.tickCount % 100 == 30) fever(p);

        // Раз в игровые сутки — шанс получить случайную хроническую болезнь (возраст берёт своё)
        if (Config.chronicDaily && p.level().getGameTime() % 24000 < 20 && p.level().getGameTime() > 24000) {
            if (p.getRandom().nextFloat() < 0.10f) {
                DiseaseData.infect(p, Diseases.randomPermanent(p.getRandom()), "годы берут своё", false);
            }
        }

        // Раз в минуту — простуда под дождём
        if (p.tickCount % 1200 == 0 && p.isInWaterOrRain() && !p.isInWater()) {
            tryInfect(p, Diseases.get(p.getRandom().nextBoolean() ? "common_cold" : "sneezles"), 0.15, "промокли под дождём");
        }
    }

    private static void carriersNearby(ServerPlayer p) {
        RandomSource r = p.getRandom();
        var box = p.getBoundingBox().inflate(4);
        var level = p.level();
        if (!level.getEntitiesOfClass(Pigeon.class, box).isEmpty()) {
            tryInfect(p, pick(r, "psittacosis", "salmonellosis", "bird_flu", "cryptosporidiosis"), 0.04, "голубь рядом");
        }
        if (!level.getEntitiesOfClass(Housefly.class, box).isEmpty()) {
            tryInfect(p, pick(r, "dysentery", "cholera", "typhoid", "e_coli", "amoebiasis", "myiasis"), 0.03, "муха села на еду");
        }
        if (!level.getEntitiesOfClass(Cat.class, box).isEmpty()) {
            tryInfect(p, Diseases.get("cat_allergy"), 0.005, "кошачья шерсть");
        }
        if (!Config.vanillaMobsInfect) return;
        if (level.getEntitiesOfClass(Bat.class, box, b -> !(b instanceof ru.pandemic.entity.FlyingPest)).size() > 0) {
            tryInfect(p, pick(r, "rabies", "covid", "histoplasmosis"), 0.03, "летучая мышь рядом");
        }
        if (!level.getEntitiesOfClass(Parrot.class, box).isEmpty()
                || !level.getEntitiesOfClass(Chicken.class, box, c -> !(c instanceof Pigeon)).isEmpty()) {
            tryInfect(p, pick(r, "psittacosis", "bird_flu"), 0.01, "птицы рядом");
        }
        if (!level.getEntitiesOfClass(Pig.class, box).isEmpty()) {
            tryInfect(p, Diseases.get("swine_flu"), 0.01, "свиньи рядом");
        }
    }

    // ---------------- атаки мобов ----------------
    private static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.npc.villager.Villager v && !v.level().isClientSide()) {
            Entity a = event.getSource().getEntity();
            RandomSource vr = v.getRandom();
            if (a instanceof ru.pandemic.entity.Poop) VillagerSickness.infect(v, Diseases.get("shit_syndrome"), 0.5);
            else if (a instanceof ru.pandemic.entity.Worm || a instanceof ru.pandemic.entity.GiantWorm) VillagerSickness.infect(v, pick(vr, "worms", "ascariasis", "pinworms", "tapeworm"), 0.4);
            else if (a instanceof ru.pandemic.entity.InfectedSkeleton) VillagerSickness.infect(v, Diseases.get("anorexia"), 0.5);
            else if (a instanceof PatientZero) VillagerSickness.infect(v, Diseases.randomContagious(vr), 0.8);
            else if (a instanceof SneezyZombie) VillagerSickness.infect(v, Diseases.randomOf(vr, Category.VIRUS), 0.6);
            else if (a instanceof PlagueRat || a instanceof Bacillus) VillagerSickness.infect(v, Diseases.randomOf(vr, Category.BACTERIA), 0.5);
            else if (a instanceof Mosquito || a instanceof Housefly || a instanceof Tick || a instanceof GiantFlea || a instanceof VampireBat || a instanceof Cockroach)
                VillagerSickness.infect(v, Diseases.randomContagious(vr), 0.4);
            else if (a instanceof Zombie) VillagerSickness.infect(v, Diseases.randomContagious(vr), 0.3);
            return;
        }
        if (event.getEntity() instanceof ru.pandemic.entity.InfectedSkeleton || event.getEntity() instanceof ru.pandemic.entity.Doctor) return;
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        RandomSource r = p.getRandom();

        // Хронические от травм
        if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            tryInfect(p, Diseases.get("tinnitus"), 0.3, "оглушило взрывом");
        } else if (event.getSource().is(DamageTypeTags.IS_FALL) && event.getAmount() >= 4) {
            tryInfect(p, Diseases.get(r.nextBoolean() ? "arthritis" : "flat_feet"), 0.1, "неудачно приземлились");
            tryInfect(p, Diseases.get("concussion"), 0.15, "ударились головой");
            if (event.getAmount() >= 8) tryInfect(p, pick(r, "broken_leg", "broken_arm", "dislocation"), 0.4, "сильно упали");
        } else if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.WITHER)) {
            tryInfect(p, Diseases.get("cancer_bone"), 0.01, "иссушение");
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker == null || attacker == p) return;

        if (attacker instanceof ru.pandemic.entity.Poop) {
            tryInfect(p, Diseases.get("shit_syndrome"), 0.5, "удар Маленькой какашки");
        } else if (attacker instanceof ru.pandemic.entity.Worm) {
            tryInfect(p, pick(r, "worms", "ascariasis", "pinworms", "tapeworm"), 0.4, "укус Глисты");
        } else if (attacker instanceof ru.pandemic.entity.GiantWorm) {
            tryInfect(p, pick(r, "worms", "ascariasis", "pinworms", "tapeworm"), 0.7, "укус Огромного глиста");
        } else if (attacker instanceof ru.pandemic.entity.InfectedSkeleton) {
            tryInfect(p, Diseases.get("anorexia"), 0.5, "удар Заразного скелета");
        } else if (attacker instanceof PatientZero) {
            tryInfect(p, Diseases.random(r), 0.6, "укус Нулевого пациента");
        } else if (attacker instanceof SneezyZombie) {
            tryInfect(p, Diseases.randomOf(r, Category.VIRUS), 0.4, "удар Чихающего зомби");
        } else if (attacker instanceof PlagueRat) {
            tryInfect(p, r.nextFloat() < 0.5f ? pick(r, "rat_fever", "rat_bite_fever", "lassa", "hantavirus", "leptospirosis") : Diseases.randomOf(r, Category.BACTERIA), 0.5, "укус Чумной крысы");
        } else if (attacker instanceof GiantFlea) {
            tryInfect(p, pick(r, "itch", "itch", "bunny_fever", "typhus", "relapsing_fever", "bartonellosis"), 0.5, "укус Блохи-переростка");
        } else if (attacker instanceof Bacillus) {
            tryInfect(p, Diseases.randomOf(r, Category.BACTERIA), 0.3, "контакт с Бациллой");
        } else if (attacker instanceof VampireBat) {
            tryInfect(p, pick(r, "rabies", "covid", "ebola", "nipah", "histoplasmosis", "marburg", "sars", "mers"), 0.5, "укус Летучей мыши-вампира");
        } else if (attacker instanceof Mosquito) {
            tryInfect(p, pick(r, "malaria", "dengue", "yellow_fever", "zika", "chikungunya", "west_nile", "japanese_encephalitis", "filariasis", "leishmaniasis", "pappataci", "rift_valley", "onyong_nyong", "ross_river"), 0.4, "укус комара");
        } else if (attacker instanceof Housefly) {
            tryInfect(p, pick(r, "dysentery", "cholera", "typhoid", "trachoma", "sleeping_sickness", "e_coli"), 0.4, "муха");
        } else if (attacker instanceof Tick) {
            tryInfect(p, pick(r, "tick_encephalitis", "lyme", "cchf", "rocky_mountain", "kyasanur", "omsk_fever", "q_fever"), 0.5, "укус клеща");
        } else if (attacker instanceof Cockroach) {
            tryInfect(p, pick(r, "dysentery", "salmonellosis", "worms", "ascariasis", "pinworms", "yersiniosis"), 0.4, "таракан");
        } else if (Config.vanillaMobsInfect) {
            if (attacker instanceof Wolf) {
                tryInfect(p, pick(r, "rabies", "rabies", "echinococcosis", "toxocariasis"), 0.1, "укус волка");
            } else
            if (attacker instanceof Zombie) {
                tryInfect(p, Diseases.get(r.nextBoolean() ? "zombification" : "common_cold"), 0.05, "удар зомби");
            } else if (attacker instanceof Spider) {
                tryInfect(p, Diseases.get("itch"), 0.04, "укус паука");
            } else if (attacker instanceof Silverfish) {
                tryInfect(p, Diseases.get("rat_fever"), 0.05, "укус чешуйницы");
            }
        }
    }

    // ---------------- еда ----------------
    private static void onEat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        ItemStack food = event.getItem();
        if (food.has(net.minecraft.core.component.DataComponents.FOOD) && DiseaseData.has(p, Diseases.get("anorexia"))) {
            Diseases.hurt(p, 3.0f);
            p.sendSystemMessage(Component.literal("Анорексия: еда причиняет боль.").withStyle(ChatFormatting.RED));
        }
        if (food.is(Items.CARROT) || food.is(Items.GOLDEN_CARROT)) {
            tryInfect(p, Diseases.get("carotenemia"), 0.08, "слишком много морковки");
        } else if (food.is(Items.SALMON) || food.is(Items.COD)) {
            tryInfect(p, pick(p.getRandom(), "opisthorchiasis", "diphyllobothriasis"), 0.15, "сырая рыба");
        } else if (food.is(Items.PORKCHOP)) {
            tryInfect(p, Diseases.get("trichinosis"), 0.08, "сырая свинина");
        } else if (food.is(Items.COOKED_PORKCHOP) || food.is(Items.COOKED_BEEF)) {
            tryInfect(p, pick(p.getRandom(), "hypertension", "atherosclerosis", "gallstones", "overeating"), 0.01, "жирная еда");
        } else if (food.is(Items.ROTTEN_FLESH)) {
            tryInfect(p, Diseases.get("cancer_stomach"), 0.01, "гнилая плоть");
        } else if (food.is(Items.CAKE) || food.is(Items.COOKIE)) {
            tryInfect(p, pick(p.getRandom(), "sugar_crash", "hypoglycemia"), 0.05, "сахар");
        }
        if (food.is(Items.CHICKEN)) {
            tryInfect(p, Diseases.get("food_poisoning"), 0.4, "сырая курица");
        } else if (food.is(Items.ROTTEN_FLESH)) {
            tryInfect(p, Diseases.get(p.getRandom().nextBoolean() ? "food_poisoning" : "zombification"), 0.3, "гнилая плоть");
        } else if (food.is(Items.SPIDER_EYE)) {
            tryInfect(p, Diseases.get("rainbow_vomit"), 0.5, "паучий глаз");
        } else if (food.is(Items.PUFFERFISH)) {
            tryInfect(p, Diseases.get("turbo_gas"), 0.6, "иглобрюх");
        } else if (food.is(Items.BEEF) || food.is(Items.PORKCHOP) || food.is(Items.MUTTON) || food.is(Items.RABBIT)) {
            tryInfect(p, Diseases.get("food_poisoning"), 0.1, "сырое мясо");
        } else if (food.is(Items.SUSPICIOUS_STEW)) {
            tryInfect(p, Diseases.randomOf(p.getRandom(), Category.STOMACH), 0.3, "подозрительное рагу");
        } else if (food.is(Items.MILK_BUCKET)) {
            if (DiseaseData.has(p, Diseases.get("lactose_intolerance"))) {
                Diseases.gasAttack(p);
                p.sendSystemMessage(Component.literal("У вас непереносимость лактозы. Зачем вы это выпили?").withStyle(ChatFormatting.GOLD));
            } else {
                tryInfect(p, Diseases.get("lactose_intolerance"), 0.05, "выпили молоко");
                if (!DiseaseData.active(p).isEmpty())
                    p.sendSystemMessage(Component.literal("Молоко не лечит болезни. Это вам не зелье!").withStyle(ChatFormatting.GRAY));
            }
        } else if (food.is(Items.BREAD)) {
            if (DiseaseData.has(p, Diseases.get("celiac"))) {
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NAUSEA, 200, 0));
                p.sendSystemMessage(Component.literal("Глютен! Живот скрутило.").withStyle(ChatFormatting.GOLD));
            } else {
                tryInfect(p, Diseases.get("celiac"), 0.03, "съели хлеб");
            }
        } else if (food.is(Items.COOKIE) || food.is(Items.PUMPKIN_PIE) || food.is(Items.HONEY_BOTTLE)) {
            tryInfect(p, Diseases.get(r(p) ? "diabetes" : "caries"), 0.03, "слишком много сладкого");
        } else if (food.is(Items.RED_MUSHROOM) || food.is(Items.BROWN_MUSHROOM)) {
            tryInfect(p, Diseases.get("mushroom_poisoning"), 0.3, "съели гриб");
        } else if (food.is(Items.EGG)) {
            tryInfect(p, Diseases.get("salmonellosis"), 0.3, "сырое яйцо");
        } else if (food.is(Items.POTION)) {
            tryInfect(p, pick(p.getRandom(), "giardiasis", "cholera", "leptospirosis"), 0.05, "некипячёная вода");
        }
    }

    private static boolean r(ServerPlayer p) {
        return p.getRandom().nextBoolean();
    }

    // ---------------- чат ----------------
    private static void onChat(ServerChatEvent event) {
        if (!Config.chatDiseases) return;
        ServerPlayer p = event.getPlayer();
        String text = event.getRawText();
        boolean changed = false;
        for (Disease d : DiseaseData.active(p).keySet()) {
            if (d.chat() != null) {
                text = d.chat().apply(text);
                changed = true;
            }
        }
        if (changed) event.setMessage(Component.literal(text));
    }

    // ---------------- смерть и дроп ----------------
    private static void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof ServerPlayer p) {
            if (!DiseaseData.active(p).isEmpty()) {
                int n = DiseaseData.clear(p);
                boolean chronic = !DiseaseData.active(p).isEmpty();
                if (n > 0) p.sendSystemMessage(Component.literal(chronic
                        ? "Смерть — лучшее лекарство. Но хронические болезни остались с вами."
                        : "Смерть — лучшее лекарство. Все болезни прошли.").withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        if (!(e.level() instanceof ServerLevel level)) return;
        RandomSource r = e.getRandom();
        if (e instanceof PatientZero) {
            e.spawnAtLocation(level, new ItemStack(PandemicMod.SCP_500.get()));
            e.spawnAtLocation(level, new ItemStack(PandemicMod.VACCINE.get(), 2));
            e.spawnAtLocation(level, new ItemStack(PandemicMod.SNEEZE_BOMB.get(), 4));
        } else if (e instanceof SneezyZombie) {
            if (r.nextFloat() < 0.15f) e.spawnAtLocation(level, new ItemStack(PandemicMod.CHICKEN_SOUP.get()));
            if (r.nextFloat() < 0.25f) e.spawnAtLocation(level, new ItemStack(PandemicMod.SNEEZE_BOMB.get()));
        } else if (e instanceof PlagueRat) {
            if (r.nextFloat() < 0.15f) e.spawnAtLocation(level, new ItemStack(PandemicMod.ANTIBIOTIC.get()));
        } else if (e instanceof GiantFlea) {
            if (r.nextFloat() < 0.2f) e.spawnAtLocation(level, new ItemStack(PandemicMod.SYRINGE.get()));
        } else if (e instanceof Bacillus) {
            if (r.nextFloat() < 0.1f) e.spawnAtLocation(level, new ItemStack(PandemicMod.ANTIBIOTIC.get()));
        } else if (e instanceof VampireBat) {
            if (r.nextFloat() < 0.2f) e.spawnAtLocation(level, new ItemStack(PandemicMod.VACCINE.get()));
        } else if (e instanceof Mosquito || e instanceof Tick) {
            if (r.nextFloat() < 0.15f) e.spawnAtLocation(level, new ItemStack(PandemicMod.SYRINGE.get()));
        } else if (e instanceof Cockroach || e instanceof Housefly) {
            if (r.nextFloat() < 0.1f) e.spawnAtLocation(level, new ItemStack(PandemicMod.CHARCOAL.get()));
        } else if (e instanceof Pigeon) {
            if (r.nextFloat() < 0.1f) e.spawnAtLocation(level, new ItemStack(PandemicMod.PLACEBO.get()));
        }
    }
}
