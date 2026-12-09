package ru.pandemic.disease;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.zombie.Zombie;
import ru.pandemic.PandemicMod;
import ru.pandemic.entity.Housefly;
import ru.pandemic.entity.Mosquito;
import ru.pandemic.entity.PlagueRat;
import ru.pandemic.entity.Pigeon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static ru.pandemic.disease.Diseases.*;
import static ru.pandemic.disease.RealDiseases.*;

/**
 * Версия 2.0.0: ещё 200+ болезней из реального мира.
 * Симптомы описываются короткой строкой из «пресетов», например "fever cough sun:dmg".
 * Префикс "условие:" означает, что симптом срабатывает только при условии.
 */
final class MoreDiseases {
    private MoreDiseases() {}

    static final Category V = Category.VIRUS, B = Category.BACTERIA, S = Category.STOMACH, M = Category.MIND,
            A = Category.ANOMALY, P = Category.PRESSURE, H = Category.SURGERY;

    // ------------------------------------------------------------------
    //  Ходьба: сколько игрок прошёл за последнюю секунду
    // ------------------------------------------------------------------
    private static boolean pendingSpots;

    private static void addD(Disease d) {
        add(d);
        if (pendingSpots) Appearance.spots(d.id());
        pendingSpots = false;
    }

    private static final Map<UUID, double[]> LAST_POS = new HashMap<>();

    /** Игрок идёт (сдвинулся по горизонтали за последнюю секунду). */
    static boolean walking(ServerPlayer p) {
        double[] s = LAST_POS.computeIfAbsent(p.getUUID(), u -> new double[]{p.getX(), p.getZ(), -1, 0});
        if (s[2] != p.tickCount) {
            double dx = p.getX() - s[0], dz = p.getZ() - s[1];
            s[3] = Math.sqrt(dx * dx + dz * dz);
            s[0] = p.getX();
            s[1] = p.getZ();
            s[2] = p.tickCount;
        }
        return s[3] > 0.8 && p.getVehicle() == null;
    }

    static final Predicate<ServerPlayer> WALK = MoreDiseases::walking;

    // ------------------------------------------------------------------
    //  Пресеты симптомов
    // ------------------------------------------------------------------
    private static Consumer<ServerPlayer> preset(String t) {
        int colon = t.indexOf(':');
        if (colon > 0) {
            Predicate<ServerPlayer> cond = condition(t.substring(0, colon));
            Consumer<ServerPlayer> then = preset(t.substring(colon + 1));
            return when(cond, then);
        }
        return switch (t) {
            case "fever" -> fever(0.03);
            case "cough" -> cough(0.04);
            case "sneeze" -> sneezes(0.03);
            case "nausea" -> nausea(0.03);
            case "vomit" -> vomit(0.02);
            case "hunger" -> hunger(0.03);
            case "chill" -> chill(0.03);
            case "weak" -> eff(0.04, MobEffects.WEAKNESS, 6, 0);
            case "weak!" -> always(MobEffects.WEAKNESS, 0);
            case "slow" -> eff(0.04, MobEffects.SLOWNESS, 5, 0);
            case "slow!" -> always(MobEffects.SLOWNESS, 0);
            case "slow2" -> eff(0.04, MobEffects.SLOWNESS, 5, 1);
            case "fatigue" -> eff(0.04, MobEffects.MINING_FATIGUE, 6, 0);
            case "fatigue!" -> always(MobEffects.MINING_FATIGUE, 0);
            case "blind" -> blind(0.01, 2);
            case "blind!" -> always(MobEffects.BLINDNESS, 0);
            case "dark" -> eff(0.01, MobEffects.DARKNESS, 4, 0);
            case "dmg" -> dmg(0.01, 0.5f);
            case "dmg2" -> dmg(0.02, 1.0f);
            case "dmg!" -> dmg(1.0, 0.5f);
            case "shove" -> shove(0.02, 0.3);
            case "tremor" -> shove(0.06, 0.08);
            case "drop" -> dropHand(0.005, "Предмет выскользнул из рук");
            case "spots" -> fx(0.15, ParticleTypes.DAMAGE_INDICATOR, 2);
            case "sweat" -> fx(0.15, ParticleTypes.FALLING_WATER, 2);
            case "drip" -> fx(0.15, ParticleTypes.DRIPPING_WATER, 1);
            case "air" -> p -> { if (chance(p, 0.03)) { p.setAirSupply(Math.max(0, p.getAirSupply() - 60)); bar(p, "Нечем дышать!"); } };
            case "jump" -> eff(0.03, MobEffects.JUMP_BOOST, 4, 1);
            case "speed" -> eff(0.03, MobEffects.SPEED, 4, 0);
            case "speed!" -> always(MobEffects.SPEED, 0);
            case "glow" -> always(MobEffects.GLOWING, 0);
            case "ash" -> fx(0.1, ParticleTypes.WHITE_ASH, 3);
            case "smoke" -> fx(0.08, ParticleTypes.SMOKE, 2);
            case "flame" -> fx(0.08, ParticleTypes.SMALL_FLAME, 2);
            case "freeze" -> freeze(0.012, 3, "Тело не слушается!");
            case "sleep" -> p -> { if (chance(p, 0.008)) { effect(p, MobEffects.BLINDNESS, 3, 0); effect(p, MobEffects.SLOWNESS, 3, 5); bar(p, "Хррр... (вы внезапно уснули)"); } };
            case "poison" -> eff(0.01, MobEffects.POISON, 3, 0);
            case "wither" -> eff(0.006, MobEffects.WITHER, 3, 0);
            case "gas" -> p -> { if (chance(p, 0.006)) gasAttack(p); };
            case "hiccup" -> p -> { if (chance(p, 0.04)) { push(p, 0, 0.25, 0); bar(p, "Ик!"); } };
            case "itch" -> p -> { if (chance(p, 0.03)) { bar(p, "Чешется! Чешется! Чешется!"); hurt(p, 0.5f); } };
            case "heart" -> fx(0.06, ParticleTypes.HEART, 1);
            case "angry" -> fx(0.06, ParticleTypes.ANGRY_VILLAGER, 1);
            case "notes" -> fx(0.06, ParticleTypes.NOTE, 1);
            case "spore" -> fx(0.1, ParticleTypes.SPORE_BLOSSOM_AIR, 3);
            case "mycel" -> fx(0.1, ParticleTypes.MYCELIUM, 4);
            case "bubbles" -> fx(0.1, ParticleTypes.BUBBLE_POP, 3);
            case "witch" -> fx(0.1, ParticleTypes.WITCH, 2);
            case "soul" -> fx(0.05, ParticleTypes.SOUL, 1);
            case "levit" -> eff(0.008, MobEffects.LEVITATION, 2, 0);
            case "nightvis" -> always(MobEffects.NIGHT_VISION, 0);
            case "slowfall" -> eff(0.02, MobEffects.SLOW_FALLING, 4, 0);
            case "regen" -> eff(0.01, MobEffects.REGENERATION, 3, 0);
            case "food" -> p -> { if (chance(p, 0.02)) p.getFoodData().setFoodLevel(Math.max(0, p.getFoodData().getFoodLevel() - 1)); };
            case "burp" -> p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.PLAYER_BURP, 1.0f, 0.8f); bar(p, "Бууурп!"); } };
            case "yawn" -> p -> { if (chance(p, 0.03)) { sound(p, SoundEvents.FOX_SLEEP, 0.8f, 0.6f); bar(p, "Аааааум... (зевок)"); } };
            case "fire" -> p -> { if (chance(p, 0.004)) { p.igniteForSeconds(2); bar(p, "Вас бросило в жар... буквально!"); } };
            case "big" -> p -> scale(p, Identifier.fromNamespaceAndPath(PandemicMod.MODID, "v2_big"), 0.25);
            case "small" -> p -> scale(p, Identifier.fromNamespaceAndPath(PandemicMod.MODID, "v2_small"), -0.2);
            case "sound" -> p -> { if (!Ringing.active(p) && chance(p, 0.02)) { Ringing.start(p, SoundEvents.NOTE_BLOCK_BELL.value(), 1.6f + p.getRandom().nextFloat() * 0.4f, 80 + p.getRandom().nextInt(41), 5, 3); bar(p, "Дзиииинь... в ушах звенит"); } };
            case "shuffle" -> p -> { if (chance(p, 0.006)) shuffleHotbar(p); };
            case "faint" -> p -> { if (chance(p, 0.006)) { effect(p, MobEffects.BLINDNESS, 3, 0); effect(p, MobEffects.SLOWNESS, 3, 4); effect(p, MobEffects.NAUSEA, 5, 0); bar(p, "Вы упали в обморок!"); } };
            default -> throw new IllegalArgumentException("Неизвестный симптом: " + t);
        };
    }

    private static Predicate<ServerPlayer> condition(String c) {
        return switch (c) {
            case "sun" -> IN_SUN;
            case "water" -> IN_WATER;
            case "swim" -> ServerPlayer::isInWater;
            case "dark" -> DARK;
            case "high" -> p -> p.getY() > 150;
            case "deep" -> p -> p.getY() < 0;
            case "under" -> UNDERGROUND;
            case "sprint" -> SPRINTING;
            case "rain" -> RAINING;
            case "thunder" -> p -> p.level().isThundering();
            case "night" -> NIGHT;
            case "day" -> p -> p.level().isBrightOutside();
            case "sneak" -> ServerPlayer::isShiftKeyDown;
            case "walk" -> WALK;
            case "ride" -> p -> p.getVehicle() != null;
            case "hurt" -> p -> p.hurtTime > 0;
            case "burning" -> p -> p.isOnFire();
            case "full" -> p -> p.getFoodData().getFoodLevel() >= 18;
            case "hungry" -> p -> p.getFoodData().getFoodLevel() < 8;
            case "cold" -> p -> p.level().getBiome(p.blockPosition()).value().coldEnoughToSnow(p.blockPosition(), p.level().getSeaLevel());
            case "hot" -> p -> p.level().getBiome(p.blockPosition()).value().getBaseTemperature() > 1.0f;
            case "jump" -> p -> !p.onGround() && p.getDeltaMovement().y > 0.1;
            case "fall" -> p -> p.fallDistance > 2;
            case "nether" -> p -> p.level().dimension() == net.minecraft.world.level.Level.NETHER;
            case "lowhp" -> p -> p.getHealth() < 8;
            case "mosq" -> p -> !p.level().getEntitiesOfClass(Mosquito.class, p.getBoundingBox().inflate(6)).isEmpty()
                    || !p.level().getEntitiesOfClass(Housefly.class, p.getBoundingBox().inflate(6)).isEmpty();
            case "dog" -> p -> !p.level().getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(6)).isEmpty();
            case "bird" -> p -> !p.level().getEntitiesOfClass(Chicken.class, p.getBoundingBox().inflate(6)).isEmpty()
                    || !p.level().getEntitiesOfClass(Pigeon.class, p.getBoundingBox().inflate(6)).isEmpty();
            case "rat" -> p -> !p.level().getEntitiesOfClass(PlagueRat.class, p.getBoundingBox().inflate(6)).isEmpty();
            case "zombie" -> p -> !p.level().getEntitiesOfClass(Zombie.class, p.getBoundingBox().inflate(8)).isEmpty();
            case "13" -> p -> p.getMainHandItem().getCount() == 13;
            case "lava" -> p -> p.isInLava() || p.level().getBlockStates(p.getBoundingBox().inflate(3))
                    .anyMatch(s -> s.is(net.minecraft.world.level.block.Blocks.LAVA) || s.is(net.minecraft.world.level.block.Blocks.FIRE));
            default -> throw new IllegalArgumentException("Неизвестное условие: " + c);
        };
    }

    private static Consumer<ServerPlayer> sym(String tokens, String msgs) {
        if (tokens.contains("spots") || tokens.contains("itch")) pendingSpots = true;
        List<Consumer<ServerPlayer>> parts = new ArrayList<>();
        for (String t : tokens.trim().split("\\s+")) {
            if (!t.isEmpty()) parts.add(preset(t));
        }
        if (msgs != null && !msgs.isEmpty()) parts.add(msg(0.02, msgs.split("\\|")));
        return p -> { for (Consumer<ServerPlayer> c : parts) c.accept(p); };
    }

    private static Consumer<ServerPlayer> endFor(String tokens) {
        if (!tokens.contains("big") && !tokens.contains("small")) return NONE;
        return p -> {
            unscale(p, Identifier.fromNamespaceAndPath(PandemicMod.MODID, "v2_big"));
            unscale(p, Identifier.fromNamespaceAndPath(PandemicMod.MODID, "v2_small"));
        };
    }

    // ------------------------------------------------------------------
    //  Регистрация
    // ------------------------------------------------------------------
    /** Обычная (проходящая) болезнь. */
    static void r(String id, String name, Category cat, boolean contagious, String desc, String tokens, String msgs) {
        int h = Math.abs(id.hashCode());
        int min = 150 + (h % 6) * 30;
        int max = min + 180 + (h / 7 % 5) * 30;
        addD(new Disease(id, name, desc, cat, contagious, min, max, sym(tokens, msgs), endFor(tokens), null, false));
    }

    static void rChat(String id, String name, Category cat, boolean contagious, String desc, String tokens, String msgs,
                      UnaryOperator<String> chat) {
        int h = Math.abs(id.hashCode());
        int min = 150 + (h % 6) * 30;
        addD(new Disease(id, name, desc, cat, contagious, min, min + 240, sym(tokens, msgs), endFor(tokens), chat, false));
    }

    /** Хроническая (навсегда). */
    static void c(String id, String name, Category cat, String desc, String tokens, String msgs) {
        addD(new Disease(id, name, desc, cat, false, 0, 0, sym(tokens, msgs), endFor(tokens), null, true));
    }

    static void cChat(String id, String name, Category cat, String desc, String tokens, String msgs, UnaryOperator<String> chat) {
        addD(new Disease(id, name, desc, cat, false, 0, 0, sym(tokens, msgs), endFor(tokens), chat, true));
    }

    /** Рак: хронический, навсегда отнимает максимальное здоровье. Лечится скальпелем или SCP-500. */
    static void cancer(String id, String name, int hpLoss, String desc, String tokens, String msgs) {
        Identifier mod = Identifier.fromNamespaceAndPath(PandemicMod.MODID, id);
        Consumer<ServerPlayer> base = sym(tokens, msgs);
        Consumer<ServerPlayer> symptom = p -> {
            AttributeInstance a = p.getAttribute(Attributes.MAX_HEALTH);
            if (a != null && a.getModifier(mod) == null) {
                a.addTransientModifier(new AttributeModifier(mod, -hpLoss, AttributeModifier.Operation.ADD_VALUE));
                if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
            }
            base.accept(p);
        };
        Consumer<ServerPlayer> onEnd = p -> {
            AttributeInstance a = p.getAttribute(Attributes.MAX_HEALTH);
            if (a != null) a.removeModifier(mod);
        };
        String full = desc + " Навсегда отнимает " + (hpLoss / 2) + (hpLoss / 2 == 1 ? " сердце" : hpLoss / 2 < 5 ? " сердца" : " сердец")
                + " здоровья. Вылечит только операция скальпелем (или SCP-500).";
        addD(new Disease(id, name, full, H, false, 0, 0, symptom, onEnd, null, true));
    }

    static void registerAll() {
        viruses();
        bacteria();
        parasites();
        stomach();
        mind();
        anomalies();
        pressure();
        surgery();
        cancers();
    }

    // ================= ВИРУСЫ =================
    private static void viruses() {
        r("sinusitis", "Гайморит", V, false, "Нос заложен намертво, голова как чугунная.", "drip dark weak", "Нос не дышит вообще|Голову не наклонить");
        r("pharyngitis", "Фарингит", V, true, "Горло дерёт, будто проглотили ёжика.", "cough fever", "Больно глотать");
        r("tracheitis", "Трахеит", V, true, "Сухой лающий кашель по ночам.", "cough cough night:cough", null);
        r("adenovirus", "Аденовирус", V, true, "Глаза красные, горло болит, нос течёт — всё сразу.", "sneeze cough blind", "Глаза слезятся");
        r("enterovirus", "Энтеровирус", V, true, "Вирус, который любит кишечник и лето.", "nausea vomit fever", null);
        r("coxsackie", "Вирус Коксаки", V, true, "Сыпь на руках, ногах и во рту. Привет с курорта.", "spots fever itch drop", "Сыпь на ладонях");
        r("hepatitis_b", "Гепатит B", V, true, "Печень недовольна. Кожа желтеет.", "nausea weak fatigue", "Кожа пожелтела");
        r("hepatitis_c", "Гепатит C", V, true, "«Ласковый убийца» — тихо грызёт печень.", "weak fatigue nausea", null);
        r("hepatitis_e", "Гепатит E", V, true, "Передаётся через грязную воду.", "nausea vomit weak", null);
        r("polio", "Полиомиелит", V, true, "Ноги не слушаются. Хорошо, что есть прививка.", "slow2 freeze", "Ноги ватные");
        r("lassa", "Лихорадка Ласса", V, true, "Западноафриканская лихорадка от крыс.", "fever dmg vomit", null);
        r("marburg", "Марбургская лихорадка", V, true, "Родственник Эболы. Очень опасно.", "fever dmg2 vomit weak", null);
        r("cchf", "Конго-крымская лихорадка", V, true, "Переносят клещи. Кровоточат дёсны.", "fever dmg spots", null);
        r("rift_valley", "Лихорадка долины Рифт", V, true, "Пришла от коров и комаров.", "fever blind", null);
        r("japanese_encephalitis", "Японский энцефалит", V, true, "Комары Азии передают привет мозгу.", "fever shove freeze", "Голова кружится");
        r("rsv", "Респираторно-синцитиальный вирус", V, true, "Хрипы и свисты в груди.", "cough air", null);
        r("parainfluenza", "Парагрипп", V, true, "Почти грипп, но с хрипотой.", "cough fever", "Голос сел");
        r("metapneumovirus", "Метапневмовирус", V, true, "Ещё один вирус с труднопроизносимым именем.", "cough sneeze weak", null);
        r("shingles", "Опоясывающий лишай", V, false, "Ветрянка вернулась через 30 лет, но теперь опоясывает.", "spots dmg itch", "Бок горит огнём");
        r("cmv", "Цитомегаловирус", V, true, "Есть у половины людей и почти никто не знает.", "weak fever", null);
        r("roseola", "Розеола", V, true, "Три дня жара, а потом розовая сыпь.", "fever spots", null);
        r("fifth_disease", "Пятая болезнь", V, true, "Щёки как после пощёчины. Так и называется.", "spots", "Щёки горят");
        r("molluscum", "Контагиозный моллюск", V, true, "Маленькие перламутровые бугорки. Не улитки.", "spots itch", null);
        r("mers", "Ближневосточный респираторный синдром", V, true, "Коронавирус от верблюдов.", "cough fever air", null);
        r("sars", "Атипичная пневмония", V, true, "SARS 2003 года. Ностальгия.", "cough fever air weak", null);
        r("viral_meningitis", "Вирусный менингит", V, true, "Шея не гнётся, свет режет глаза.", "fever sun:blind dark", "Свет режет глаза");
        r("herpangina", "Герпангина", V, true, "Пузырьки в горле. Есть мороженое запрещено.", "fever cough", null);
        r("onyong_nyong", "Лихорадка О'ньонг-ньонг", V, true, "Название означает «очень слабые суставы».", "fever slow weak", "Суставы трещат");
        r("ross_river", "Лихорадка реки Росс", V, true, "Австралийская: даже вирусы там кусаются.", "slow fever", null);
        r("pappataci", "Москитная лихорадка", V, true, "Три дня жара после укуса москита.", "fever weak", null);
        r("omsk_fever", "Омская геморрагическая лихорадка", V, true, "Сибирская лихорадка от ондатр.", "fever dmg", null);
        r("kyasanur", "Болезнь леса Кьясанур", V, true, "Индийская лесная лихорадка от клещей.", "fever dmg weak", null);
        r("astrovirus", "Астровирус", V, true, "Под микроскопом похож на звёздочку. Живот не оценил.", "nausea vomit", null);
        r("croup", "Круп", V, true, "Лающий кашель. Соседи думают, что вы завели собаку.", "cough cough air", "Гав! (это кашель)");
        r("bornholm", "Борнхольмская болезнь", V, true, "«Хватка дьявола» — внезапная боль в груди.", "dmg freeze", "Дьявол схватил за рёбра");
        r("foot_and_mouth", "Ящур", V, true, "Обычно у коров, но вам повезло.", "spots slow fever", "Му? (нет, это ящур)");
        r("cowpox", "Коровья оспа", V, true, "Та самая, с которой началась вакцинация.", "spots fever", null);
        r("monkeypox", "Оспа обезьян", V, true, "Пузыри на коже и жар.", "spots fever itch", null);
        r("hand_foot_mouth", "Синдром рука-нога-рот", V, true, "Сыпь именно там, где сказано в названии.", "spots drop slow", null);
        r("viral_pneumonia", "Вирусная пневмония", V, true, "Лёгкие воспалились из-за вируса.", "cough air fever", null);
    }

    // ================= БАКТЕРИИ =================
    private static void bacteria() {
        r("staph", "Стафилококк", B, true, "Золотистый стафилококк. Звучит дорого, ощущается плохо.", "spots dmg fever", null);
        r("streptoderma", "Стрептодермия", B, true, "Корочки на коже. Не ковыряйте.", "spots itch", null);
        r("impetigo", "Импетиго", B, true, "Медовые корочки вокруг рта.", "spots itch", "Не трогай лицо");
        r("meningococcal", "Менингококковая инфекция", B, true, "Очень быстрая и злая инфекция.", "fever dmg2 dark", null);
        r("sepsis", "Сепсис", B, false, "Заражение крови. Срочно к врачу!", "fever dmg2 weak chill", null);
        r("gangrene", "Гангрена", B, false, "Ткани отмирают и чернеют. Фу.", "dmg slow smoke", "Палец почернел");
        r("cellulitis", "Флегмона", B, false, "Разлитое гнойное воспаление.", "dmg fever", null);
        r("osteomyelitis", "Остеомиелит", B, false, "Инфекция внутри кости.", "slow dmg", null);
        r("endocarditis", "Эндокардит", B, false, "Бактерии поселились в сердце.", "weak heart fever", null);
        r("legionellosis", "Болезнь легионеров", B, true, "Подхватили в кондиционере отеля.", "cough fever air", null);
        r("q_fever", "Ку-лихорадка", B, true, "Названа от слова query — «вопрос». Вопросов много.", "fever weak", "Что это за болезнь?");
        r("typhus", "Сыпной тиф", B, true, "Разносят вши. Классика войны и тюрьмы.", "fever spots weak", null);
        r("relapsing_fever", "Возвратный тиф", B, true, "Проходит... и возвращается. И снова.", "fever chill", "Кажется, прошло. Нет, не прошло");
        r("cat_scratch", "Болезнь кошачьих царапин", B, false, "Кошка поцарапала — лимфоузлы обиделись.", "fever weak", "Кошка, за что?");
        r("yersiniosis", "Иерсиниоз", B, true, "Бактерия из холодильника с немытыми овощами.", "nausea fever", null);
        r("campylobacter", "Кампилобактериоз", B, true, "Недожаренная курица отомстила.", "nausea vomit dmg", null);
        r("e_coli", "Кишечная палочка", B, true, "E. coli в неудачном месте.", "nausea vomit gas", null);
        r("helicobacter", "Хеликобактер", B, true, "Бактерия, которая живёт в желудке и роет язвы.", "hunger nausea dmg", null);
        r("glanders", "Сап", B, true, "Болезнь лошадей. Не нюхайте лошадей.", "drip fever", null);
        r("melioidosis", "Мелиоидоз", B, true, "Великий подражатель — притворяется другими болезнями.", "fever cough spots", "Это точно не грипп?");
        r("rocky_mountain", "Пятнистая лихорадка Скалистых гор", B, true, "Клещи с американских гор.", "fever spots", null);
        r("trachoma", "Трахома", B, true, "Глаза воспалены, в них песок.", "blind blind", "Песок в глазах");
        r("actinomycosis", "Актиномикоз", B, false, "Лучистый грибок... который на самом деле бактерия.", "spots dmg", null);
        r("mycoplasma", "Микоплазмоз", B, true, "Самая маленькая бактерия — самый долгий кашель.", "cough cough", null);
        r("bartonellosis", "Бартонеллёз", B, true, "Лихорадка Оройя из Анд.", "fever weak", null);
        r("rat_bite_fever", "Крысиная лихорадка укуса", B, true, "Крыса укусила — теперь жар.", "fever dmg rat:fever", null);
        r("erysipeloid", "Эризипелоид", B, false, "Болезнь рыбаков и мясников. Руки красные.", "spots drop", null);
        r("mastoiditis", "Мастоидит", B, false, "Воспаление за ухом. Отит дошёл до кости.", "sound dmg", "Стреляет в ухе");
        r("pyelonephritis", "Пиелонефрит", B, false, "Почки болят, поясница ноет.", "fever slow dmg", "Поясницу ломит");
        r("cystitis", "Цистит", B, false, "Бегаешь в туалет каждые 5 минут.", "slow", "Опять в туалет!|Где ближайший куст?");
        r("periodontitis", "Пародонтит", B, false, "Дёсны кровоточат, зубы шатаются.", "dmg", "Зуб шатается");
        r("gingivitis", "Гингивит", B, false, "Дёсны воспалились. Чистите зубы.", "dmg", null);
        r("blepharitis", "Блефарит", B, false, "Веки красные и чешутся.", "blind itch", null);
        r("bacterial_meningitis", "Бактериальный менингит", B, true, "Очень опасная инфекция оболочек мозга.", "fever dark dmg2", null);
        r("chlamydia_pneumonia", "Хламидийная пневмония", B, true, "Атипичная пневмония с неприятным названием.", "cough air", null);
        r("nocardiosis", "Нокардиоз", B, false, "Бактерия из почвы попала в лёгкие.", "cough weak", null);
        r("pertussis_adult", "Паракоклюш", B, true, "Коклюш на минималках.", "cough cough", null);
        r("vincent_angina", "Бактериальная ангина Венсана", B, true, "Язвенная ангина. Изо рта пахнет так, что падают мухи.", "cough smoke", "Изо рта запах!");
    }

    // ================= ГРИБКИ И ПАРАЗИТЫ =================
    private static void parasites() {
        r("athletes_foot", "Грибок стопы", B, true, "Не ходите босиком в бассейне.", "walk:itch", "Пятки чешутся");
        r("ringworm", "Стригущий лишай", B, true, "Круглые лысые пятна. Привет от бродячей кошки.", "spots itch", null);
        r("candidiasis", "Кандидоз", B, false, "Молочница. Белый налёт везде.", "itch ash", null);
        r("aspergillosis", "Аспергиллёз", B, false, "Плесень поселилась в лёгких.", "cough spore air", null);
        r("onychomycosis", "Грибок ногтей", B, true, "Ногти жёлтые и толстые.", "walk:itch", null);
        r("pityriasis", "Отрубевидный лишай", B, false, "Пятна разного цвета на коже.", "spots", null);
        r("seborrhea", "Себорея", B, false, "Перхоть сыплется снегом.", "ash itch", "С плеч падает перхоть");
        r("lice", "Вши", B, true, "Голова чешется. Всё время.", "itch itch", "Кто-то ползает в волосах");
        r("scabies", "Чесотка", B, true, "Клещ под кожей. Ночью чешется сильнее.", "itch night:itch", null);
        r("toxoplasmosis", "Токсоплазмоз", B, false, "Паразит от кошек. Говорят, после него любишь кошек ещё больше.", "weak heart", "Хочется завести ещё одну кошку");
        r("leishmaniasis", "Лейшманиоз", B, true, "Язвы от укусов москитов.", "spots dmg", null);
        r("sleeping_sickness", "Сонная болезнь", B, true, "Муха цеце укусила. Спать хочется всегда.", "sleep sleep yawn", null);
        r("chagas", "Болезнь Шагаса", B, true, "Поцелуйный клоп укусил в губы. Романтика.", "fever heart weak", null);
        r("schistosomiasis", "Шистосомоз", B, true, "Искупались в пресной воде в тропиках.", "swim:dmg nausea", null);
        r("filariasis", "Слоновая болезнь", B, false, "Ноги распухли как у слона.", "slow! big", "Ноги как у слона");
        r("dracunculiasis", "Ришта", B, false, "Червь длиной в метр вылезает из ноги. Не смотрите.", "slow dmg", null);
        r("myiasis", "Миаз", B, false, "Личинки мух под кожей. Очень мерзко.", "itch dmg", "Что-то шевелится под кожей");
        r("demodicosis", "Демодекоз", B, false, "Клещи живут в ресницах. Да, у всех.", "itch blind", null);
        r("ascariasis", "Аскаридоз", S, false, "Аскариды едят вашу еду раньше вас.", "food hunger", null);
        r("pinworms", "Энтеробиоз", S, true, "Острицы. Ночью чешется... там.", "night:itch", null);
        r("tapeworm", "Бычий цепень", S, false, "Ленточный червь длиной 10 метров. Всегда голоден.", "food food hunger", "Вы снова голодны");
        r("opisthorchiasis", "Описторхоз", S, false, "Сибирская болезнь от сырой речной рыбы.", "nausea weak", null);
        r("diphyllobothriasis", "Дифиллоботриоз", S, false, "Лентец широкий из сырой рыбы. Суши опасны.", "food hunger weak", null);
        r("trichinosis", "Трихинеллёз", S, false, "Личинки в мышцах от сырой свинины.", "slow dmg fever", "Мышцы ноют");
        r("echinococcosis", "Эхинококкоз", S, false, "Паразит от собак образует кисты.", "weak dmg", null);
        r("toxocariasis", "Токсокароз", S, false, "Глисты от собак и кошек.", "weak blind", null);
        r("amoebiasis", "Амёбиаз", S, true, "Амёба поселилась в кишечнике.", "nausea dmg gas", null);
        r("cryptosporidiosis", "Криптоспоридиоз", S, true, "Паразит из бассейна.", "nausea vomit", null);
    }

    // ================= ЖЕЛУДОК И ОРГАНИЗМ =================
    private static void stomach() {
        r("esophagitis", "Эзофагит", S, false, "Пищевод горит.", "flame dmg", "Жжёт в груди");
        r("cholecystitis", "Холецистит", S, false, "Желчный пузырь против жирной еды.", "nausea dmg", null);
        r("gallstones", "Желчные камни", S, false, "Внутри собралась коллекция камней.", "dmg nausea", "Внутри что-то гремит");
        r("fatty_liver", "Жировой гепатоз", S, false, "Печень обросла жиром.", "slow weak", null);
        r("colitis", "Колит", S, false, "Кишечник воспалился.", "dmg gas", null);
        r("crohn", "Болезнь Крона", S, false, "Воспаление может быть где угодно в кишечнике.", "dmg food", null);
        r("ibs", "Синдром раздражённого кишечника", S, false, "Кишечник раздражён. На вас.", "gas nausea", "Живот бурчит");
        r("duodenitis", "Дуоденит", S, false, "Двенадцатиперстная кишка обиделась.", "hungry:dmg", null);
        r("dysbacteriosis", "Дисбактериоз", S, false, "Полезные бактерии ушли, вредные пришли.", "gas nausea", null);
        r("bloating", "Вздутие живота", S, false, "Вы как воздушный шар.", "gas gas slowfall", "Живот надулся");
        r("peanut_allergy", "Аллергия на арахис", S, false, "Даже следы арахиса — опасно.", "air spots", null);
        r("beriberi", "Бери-бери", S, false, "Нехватка витамина B1. Ноги слабые.", "slow weak", null);
        r("pellagra", "Пеллагра", S, false, "Нехватка витамина PP. Кожа шелушится на солнце.", "sun:dmg ash", null);
        r("anemia", "Анемия", S, false, "Мало железа. Бледный и слабый. Ешьте гранат.", "weak fatigue faint", "Вы бледны как мел");
        r("dehydration", "Обезвоживание", S, false, "Пить! Срочно пить!", "slow weak hot:dmg", "Во рту пустыня");
        r("heat_stroke", "Тепловой удар", S, false, "Перегрелись на солнце.", "sun:nausea sun:dmg faint", null);
        r("frostbite", "Обморожение", S, false, "Пальцы не чувствуются.", "cold:dmg drop chill", "Пальцы окоченели");
        r("hypothermia", "Переохлаждение", S, false, "Зуб на зуб не попадает.", "chill chill cold:slow2", null);
        r("kidney_stones", "Камни в почках", S, false, "Боль, сравнимая с родами. Говорят.", "dmg2 freeze", "АААА! Почки!");
        r("food_allergy", "Пищевая аллергия", S, false, "Покрылись пятнами после ужина.", "spots itch air", null);
        r("acid_reflux", "Рефлюкс", S, false, "Кислота поднимается вверх. Не ложитесь после еды.", "burp flame", null);
        r("hangover", "Похмелье", S, false, "Голова раскалывается. Больше никогда!", "nausea sun:dark sound", "Больше никогда...");
        r("overeating", "Переедание", S, false, "Съели слишком много. Не можете пошевелиться.", "full:slow2 burp", "Ещё ложечку... нет!");
        r("sugar_crash", "Сахарный откат", S, false, "Сначала энергия, потом сон.", "speed sleep", null);
        r("hypoglycemia", "Гипогликемия", S, false, "Сахар упал. Руки трясутся.", "tremor hungry:faint", "Дайте конфету!");
        r("cirrhosis_mild", "Желтуха", S, false, "Кожа и глаза стали жёлтыми.", "weak", "Вы жёлтый как лимон");
        r("lead_poisoning", "Отравление свинцом", S, false, "Не жуйте старые трубы.", "weak dark poison", null);
        r("mercury_poisoning", "Отравление ртутью", S, false, "Разбили градусник и надышались ртутью. Ртуть — не игрушка!", "poison tremor weak", "Во рту металлический привкус|Руки трясутся");
        r("carbon_monoxide", "Отравление угарным газом", S, false, "Печь в закрытой комнате. Голова кружится.", "nausea dark faint", null);
        r("alcohol_poisoning", "Отравление алкоголем", S, false, "Земля качается.", "nausea shove vomit", null);
    }

    // ================= РАЗУМ И НЕРВЫ =================
    private static void mind() {
        r("anorexia", "Анорексия", M, false, "Расстройство пищевого поведения. Каждый раз, когда вы едите, вам больно.", "hunger weak", "Еда кажется врагом");
        r("agoraphobia", "Агорафобия", M, false, "Страх открытых пространств.", "sun:slow sun:nausea", "Слишком много неба!");
        r("aquaphobia", "Аквафобия", M, false, "Страх воды. Дождь — кошмар.", "water:nausea water:slow", "Вода! Уберите воду!");
        r("trypophobia", "Трипофобия", M, false, "Страх скоплений дырочек. Губки, соты, лотос — ужас.", "spore", "Дырочки... везде дырочки");
        r("coulrophobia", "Коулрофобия", M, false, "Страх клоунов. В Майнкрафте их нет. Пока.", "night:shove", "Кажется, за деревом клоун");
        r("cynophobia", "Кинофобия", M, false, "Страх собак. Волки — главный кошмар.", "dog:slow2 dog:nausea", "СОБАКА!");
        r("entomophobia", "Энтомофобия", M, false, "Страх насекомых. Комары и мухи сводят с ума.", "mosq:shove mosq:nausea", "Жужжит! Жужжит!");
        r("hemophobia", "Гемофобия", M, false, "Страх крови. Получили урон — упали в обморок.", "hurt:faint", null);
        r("astraphobia", "Астрафобия", M, false, "Страх грозы.", "thunder:slow2 thunder:nausea", "Гром! Под одеяло!");
        r("triskaidekaphobia", "Трискаидекафобия", M, false, "Страх числа 13. Держите в руке 13 предметов — паника.", "13:nausea 13:shove", "13! Число 13!");
        r("chionophobia", "Хионофобия", M, false, "Страх снега.", "cold:slow cold:nausea", "Снег!!!");
        r("pyrophobia", "Пирофобия", M, false, "Страх огня. Лава и костры — ужас.", "lava:shove lava:nausea burning:faint", "ОГОНЬ!");
        r("thalassophobia", "Талассофобия", M, false, "Страх глубокой воды.", "swim:nausea swim:dark", "Что там внизу?..");
        r("ornithophobia", "Орнитофобия", M, false, "Страх птиц. Голуби смотрят на вас.", "bird:shove bird:slow", "Голубь смотрит!");
        r("musophobia", "Мусофобия", M, false, "Страх мышей и крыс.", "rat:speed! rat:nausea", "КРЫСА!");
        r("selenophobia", "Селенофобия", M, false, "Страх Луны.", "night:slow", "Луна следит за мной");
        r("nyctohylophobia", "Никтогилофобия", M, false, "Страх тёмного леса.", "dark:shove", null);
        r("necrophobia", "Некрофобия", M, false, "Страх мертвецов. Зомби — худший кошмар.", "zombie:slow2 zombie:nausea", "Зомби! Мертвецы!");
        r("restless_legs", "Синдром беспокойных ног", M, false, "Ноги сами хотят идти.", "shove shove", "Ноги дёргаются");
        r("bells_palsy", "Паралич Белла", M, false, "Половина лица не двигается.", "freeze", "Не могу улыбнуться");
        r("sciatica", "Ишиас", M, false, "Защемило седалищный нерв. Больно приседать.", "sneak:dmg slow", "Стреляет в ногу");
        r("neuralgia", "Невралгия", M, false, "Нерв воспалился. Простреливает.", "dmg", "Прострел!");
        r("deja_vu", "Дежавю", M, false, "Это уже было. Это уже было.", "shuffle", "Это уже было|Это уже было");
        r("prosopagnosia", "Прозопагнозия", M, false, "Не узнаёте лица. Кто все эти люди?", "blind", "Кто вы все такие?");
        rChat("dyslexia", "Дислексия", M, false, "Буквы скачут местами.", "shuffle", null, MoreDiseases::shuffleLetters);
        rChat("logorrhea", "Логорея", M, false, "Не можете замолчать.", "", null, s -> s + " и вообще, знаете, я вот что подумал, а вот ещё, кстати, а вы знали...");
        r("sleep_paralysis", "Сонный паралич", M, false, "Проснулись, а пошевелиться не можете. И кто-то стоит в углу.", "night:freeze dark", "В углу кто-то стоит...");
        r("meniere", "Болезнь Меньера", M, false, "Мир кружится, в ушах шум.", "nausea shove sound", null);
        r("yawning", "Патологическая зевота", M, false, "Зеваете без остановки. Заразно — все вокруг тоже зевают.", "yawn yawn", null);
        r("chronic_fatigue", "Синдром хронической усталости", M, false, "Устали. Просто устали. От всего.", "fatigue! slow", "Нет сил");
        r("burnout", "Эмоциональное выгорание", M, false, "Копать больше не хочется.", "fatigue! weak", "Зачем всё это?");
        r("panic_attack", "Паническая атака", M, false, "Сердце колотится, воздуха мало.", "air shove heart", "Я умираю?! (нет)");
        r("ocd", "ОКР", M, false, "Надо проверить, выключен ли утюг. Ещё раз.", "shuffle", "Проверьте сундук ещё раз|Всё должно лежать ровно");
        r("adhd", "СДВГ", M, false, "Ой, бабочка!", "speed shuffle", "О, а что это там?");
        r("stockholm", "Стокгольмский синдром", M, false, "Начинаете симпатизировать зомби.", "zombie:heart", "Зомби не такие уж плохие");
        r("cotard", "Синдром Котара", M, false, "Уверены, что вы уже мертвы.", "soul weak", "Я же умер. Почему я хожу?");
        r("capgras", "Синдром Капгра", M, false, "Кажется, что друзей подменили двойники.", "", "Это не настоящий друг!");
        r("fregoli", "Синдром Фреголи", M, false, "Кажется, что все вокруг — один и тот же человек в гриме.", "", "Это опять он!");
        r("tourette_mild", "Тики", M, false, "Плечо подёргивается само.", "tremor", null);
        r("seasonal_depression", "Сезонная хандра", M, false, "Зимой грустно.", "cold:slow rain:slow", "Хочется лета");
        r("insomnia_acute", "Острая бессонница", M, false, "Три ночи без сна. Глаза как у панды.", "fatigue yawn dark", null);
        r("migraine_aura", "Мигрень с аурой", M, false, "Перед глазами зигзаги и вспышки.", "sun:blind dark nausea", null);
        r("tension_headache", "Головная боль напряжения", M, false, "Голову сжимает обручем.", "dark", "Голову сдавило");
        r("hyperacusis", "Гиперакузия", M, false, "Все звуки слишком громкие.", "sound sound", "Тише! Пожалуйста!");
        r("dementia_joke", "Склероз-лайт", M, false, "Зачем вы сюда пришли?", "shuffle", "Зачем я сюда пришёл?");
    }

    private static String shuffleLetters(String s) {
        StringBuilder out = new StringBuilder();
        for (String w : s.split(" ")) {
            char[] c = w.toCharArray();
            if (c.length > 3) {
                for (int i = 1; i < c.length - 2; i += 2) { char t = c[i]; c[i] = c[i + 1]; c[i + 1] = t; }
            }
            if (!out.isEmpty()) out.append(' ');
            out.append(c);
        }
        return out.toString();
    }

    // ================= АНОМАЛИИ И РЕДКИЕ =================
    private static void anomalies() {
        r("paris_syndrome", "Парижский синдром", A, false, "Ждали романтику, а там просто город. Шок.", "nausea", "Где романтика?!");
        r("jerusalem_syndrome", "Иерусалимский синдром", A, false, "Внезапно возомнили себя пророком.", "glow", "Я избранный!");
        r("cold_urticaria", "Холодовая крапивница", A, false, "Аллергия на холод.", "cold:spots cold:dmg swim:dmg", null);
        r("heat_allergy", "Аллергия на жару", A, false, "Покрываетесь пятнами в жару.", "hot:spots hot:itch nether:dmg", null);
        r("dermographism", "Дермографизм", A, false, "На коже можно рисовать пальцем.", "hurt:spots", null);
        r("gilbert", "Синдром Жильбера", A, false, "Безобидная желтизна, особенно когда голодны.", "hungry:weak", "Вы снова слегка жёлтый");
        r("hyperhidrosis", "Гипергидроз", A, false, "Потеете ведрами.", "sweat sweat drop", "Руки мокрые");
        r("bromhidrosis", "Бромгидроз", A, false, "Запах пота такой, что мобы отходят.", "smoke", "Фу, кто это так пахнет? А, это вы");
        r("heterochromia", "Гетерохромия", A, false, "Глаза разного цвета. Красиво и безвредно.", "", "Один глаз голубой, другой карий");
        r("vitiligo", "Витилиго", A, false, "Светлые пятна на коже.", "", "Кожа стала пятнистой");
        r("raynaud", "Синдром Рейно", A, false, "Пальцы белеют на холоде.", "cold:drop chill", null);
        r("carotenemia", "Каротинемия", A, false, "Переели морковки. Вы оранжевый.", "nightvis", "Вы оранжевый как морковка");
        r("methemoglobinemia", "Метгемоглобинемия", A, false, "Синяя кожа. Как у синих людей из Кентукки.", "weak", "Вы посинели");
        r("hyperosmia", "Гиперосмия", A, false, "Чуете запах за километр.", "zombie:nausea", "Где-то за горой жарят мясо");
        r("anosmia", "Аносмия", A, false, "Не чувствуете запахов. Можно есть что угодно.", "", "Ничем не пахнет");
        r("photic_sneeze", "Световой чих", A, false, "Чихаете, когда смотрите на солнце.", "sun:sneeze sun:sneeze", null);
        r("chronic_hiccup", "Затяжная икота", A, false, "Икаете уже неделю. Кто-то вспоминает.", "hiccup hiccup", null);
        r("auto_brewery", "Синдром самопивоварения", A, false, "Кишечник сам варит алкоголь из хлеба.", "nausea shove", "Ик... я не пил!");
        r("trimethylaminuria", "Синдром рыбного запаха", A, false, "От вас пахнет рыбой. Коты в восторге.", "bubbles", "Пахнет рыбой");
        r("hyperthymesia", "Гипертимезия", A, false, "Помните каждый день своей жизни. Даже скучные.", "", "Вы помните, что ели 3 года назад");
        r("erythromelalgia", "Эритромелалгия", A, false, "Руки и ноги горят огнём.", "flame dmg", null);
        r("akinetopsia", "Акинетопсия", A, false, "Не видите движение. Мир как слайд-шоу.", "blind blind", null);
        r("ichthyosis", "Ихтиоз", A, false, "Кожа как рыбья чешуя.", "ash", null);
        r("cutaneous_horn", "Кожный рог", A, false, "На лбу вырос рог. Не единорог, но близко.", "", "У вас растёт рог");
        r("acromegaly", "Акромегалия", A, false, "Гормон роста сломался. Вы растёте.", "big", "Вы стали больше");
        r("dwarfism_acute", "Временная карликовость", A, false, "Вы уменьшились. Наука не знает почему.", "small", null);
        r("progeria_joke", "Внезапная старость", A, false, "Утром проснулись дедом.", "slow! yawn", "Эх, молодёжь...");
        r("munchausen", "Синдром Мюнхгаузена", A, false, "Выдумываете болезни, чтобы лечиться.", "", "А у меня ещё вот тут болит");
        r("walking_corpse", "Синдром ходячего трупа", A, false, "Похоже на Котара, но в стиле зомби.", "soul slow", "Ыыы...");
        r("uncombable_hair", "Синдром нерасчёсываемых волос", A, false, "Волосы торчат во все стороны. Расчёска бессильна.", "", "Волосы как у одуванчика");
        r("werewolf_syndrome", "Синдром оборотня", A, false, "В полнолуние вас тянет выть.", "night:speed night:angry", "Ауууу!");
        r("tree_man", "Синдром древесного человека", A, false, "На руках растут наросты, как кора.", "slow", "Вы немного дерево");
        r("stone_man", "Синдром каменного человека", A, false, "Мышцы превращаются в кость.", "slow2 freeze", null);
        r("exploding_sneeze", "Взрывной чих", A, false, "Чих такой силы, что отбрасывает назад.", "sneeze shove", null);
        r("hiccup_levitation", "Летучая икота", A, false, "Каждый ик подбрасывает вверх.", "hiccup levit", null);
    }

    // ================= ДАВЛЕНИЕ И СЕРДЦЕ =================
    private static void pressure() {
        r("hypotension", "Гипотония", P, false, "Низкое давление. Без кофе не встаёте.", "slow faint", "Давление 90 на 60...");
        r("hypertensive_crisis", "Гипертонический криз", P, false, "Давление 220! Срочно тонометр!", "dark dmg nausea", "В висках стучит");
        r("orthostatic", "Ортостатическая гипотензия", P, false, "Резко встали — потемнело в глазах.", "jump:dark sneak:dark", "Встал — потемнело");
        r("vsd", "Вегетососудистая дистония", P, false, "Болезнь, которую знают только у нас.", "tremor sweat chill", "Бросает то в жар, то в холод");
        r("intracranial", "Внутричерепное давление", P, false, "Голова распирает изнутри.", "dark nausea", null);
        r("glaucoma", "Глаукома", P, false, "Давление в глазу. Зрение туманится.", "blind dark", null);
        r("altitude_sickness", "Горная болезнь", P, false, "Высоко! Мало кислорода.", "high:air high:nausea high:weak", "Воздух разреженный");
        r("decompression", "Кессонная болезнь", P, false, "Слишком быстро всплыли. Суставы ноют.", "slow dmg", null);
        r("weather_sensitivity", "Метеозависимость", P, false, "Погода меняется — голова болит.", "rain:dark thunder:dmg", "На погоду ломит");
        r("arrhythmia", "Аритмия", P, false, "Сердце бьётся невпопад.", "heart shove faint", "Тук... тук-тук... тук");
        r("tachycardia", "Тахикардия", P, false, "Сердце колотится как бешеное.", "heart heart speed", "Сердце выпрыгивает!");
        r("bradycardia", "Брадикардия", P, false, "Сердце еле бьётся.", "slow! fatigue", null);
        r("fainting", "Обмороки", P, false, "Падаете в обморок от всего подряд.", "faint faint", null);
        r("nosebleed", "Носовое кровотечение", P, false, "Кровь из носа. Голову не запрокидывайте!", "spots dmg", "Кровь из носа!");
        r("angina_pectoris", "Стенокардия", P, false, "Давит за грудиной при беге.", "sprint:dmg2 sprint:slow", null);
        r("heart_attack_mini", "Микроинфаркт", P, false, "Сердце прихватило.", "dmg2 freeze", "Сердце прихватило!");
        r("varicose_acute", "Тяжесть в ногах", P, false, "Ноги гудят к вечеру.", "night:slow", null);
        r("pulmonary_hypertension", "Лёгочная гипертензия", P, false, "Давление в лёгких. Одышка.", "sprint:air", null);
        c("atherosclerosis", "Атеросклероз", P, "Бляшки в сосудах. Меньше бургеров!", "sprint:slow dark", "Сосуды забиты");
        c("chronic_hypotension", "Хроническая гипотония", P, "Всю жизнь давление 90 на 60.", "slow faint", null);
        c("chronic_arrhythmia", "Мерцательная аритмия", P, "Сердце мерцает, как гирлянда.", "heart faint", null);
    }

    // ================= ХИРУРГИЧЕСКИЕ =================
    private static void surgery() {
        r("paraproctitis", "Парапроктит", H, false, "Гнойник в очень неудобном месте. Каждый шаг — боль. Нужен скальпель!", "walk:dmg!", "Ай! Ай! Ай!|Каждый шаг — мучение");
        r("hemorrhoids", "Геморрой", H, false, "Сидеть больно. Езда на лошади и в лодке — пытка.", "ride:dmg! sneak:dmg", "Не могу сидеть!");
        r("lipoma", "Липома", H, false, "Мягкая жировая шишка. Безобидная, но некрасивая.", "", "Под кожей шишка");
        r("cyst", "Киста", H, false, "Мешочек с жидкостью внутри.", "dmg", null);
        r("polyp", "Полип", H, false, "Нарост в носу. Не дышится.", "drip air", null);
        r("callus", "Мозоль", H, false, "Натёрли ногу. Каждый шаг неприятен.", "walk:slow", "Мозоль натёрла");
        r("ingrown_nail", "Вросший ноготь", H, false, "Ноготь врос в палец. Ходить больно.", "walk:dmg sprint:dmg", null);
        r("panaritium", "Панариций", H, false, "Палец нарывает. Ничего не удержать.", "drop drop dmg", "Палец пульсирует");
        r("hernia", "Грыжа", H, false, "Подняли тяжёлое. Теперь нельзя поднимать тяжёлое.", "jump:dmg fatigue", "Не поднимайте тяжёлое!");
        r("splinter", "Заноза", H, false, "Били дерево голыми руками. Вот и результат.", "drop dmg", "Заноза в пальце!");
        r("atheroma", "Атерома", H, false, "Закупорилась сальная железа.", "", null);
        r("hygroma", "Гигрома", H, false, "Шишка на запястье. Раньше её били книгой.", "drop", null);
        r("thrombosis", "Тромбоз", H, false, "Тромб в вене. Нога распухла.", "slow dmg", null);
        r("adenoma", "Аденома", H, false, "Доброкачественная опухоль железы.", "weak", null);
        r("papilloma", "Папиллома", H, false, "Маленький нарост на коже.", "", null);
        r("abscess", "Абсцесс", H, false, "Гнойник. Нужно вскрыть.", "dmg fever", null);
        r("appendicitis_acute", "Гнойный аппендицит", H, false, "Аппендикс вот-вот лопнет! Срочно скальпель!", "dmg2 nausea slow", "Справа внизу режет!");
        r("broken_arm", "Перелом руки", H, false, "Рука в гипсе. Копать трудно.", "fatigue! drop", "Рука не работает");
        r("broken_leg", "Перелом ноги", H, false, "Нога в гипсе. Прыгаете на одной.", "slow2 sprint:dmg", null);
        r("dislocation", "Вывих", H, false, "Сустав выскочил.", "slow dmg", null);
        r("tonsils_big", "Увеличенные гланды", H, false, "Гланды как теннисные мячи.", "cough air", null);
        r("cataract", "Катаракта", H, false, "Хрусталик помутнел. Всё в тумане.", "blind!", null);
        r("foreign_object", "Инородное тело", H, false, "Проглотили что-то несъедобное. Возможно, кнопку.", "nausea dmg", "Внутри что-то звенит");
        r("wisdom_tooth", "Зуб мудрости", H, false, "Режется зуб мудрости. Мудрости не прибавилось.", "dmg dark", "Челюсть ноет");
        r("bunion", "Косточка на ноге", H, false, "Шишка у большого пальца.", "walk:slow", null);
    }

    // ================= ВСЕ ВИДЫ РАКА =================
    private static void cancers() {
        cancer("cancer_lung", "Рак лёгких", 6, "Курение и дым от костра вредят лёгким.", "cough cough air", "Кашель с кровью");
        cancer("cancer_skin", "Меланома", 4, "Рак кожи от солнца. Пользуйтесь кремом!", "sun:dmg spots", "Родинка изменилась");
        cancer("cancer_stomach", "Рак желудка", 6, "Желудок больше не принимает еду.", "hunger nausea", null);
        cancer("cancer_liver", "Рак печени", 8, "Печень сдаётся. Кожа желтеет.", "weak nausea", null);
        cancer("cancer_brain", "Опухоль мозга", 6, "Голова болит, мир кружится.", "dark shove nausea", "Голова раскалывается");
        cancer("cancer_blood", "Лейкоз", 8, "Рак крови. Иммунитет на нуле.", "weak fatigue faint", null);
        cancer("cancer_lymphoma", "Лимфома", 6, "Рак лимфатической системы.", "fever weak", null);
        cancer("cancer_bone", "Саркома кости", 6, "Кости болят и хрупки.", "slow! fall:dmg2", "Кости ломит");
        cancer("cancer_colon", "Рак кишечника", 6, "Кишечник страдает.", "dmg gas", null);
        cancer("cancer_pancreas", "Рак поджелудочной", 10, "Один из самых опасных видов рака.", "weak dmg hunger", null);
        cancer("cancer_kidney", "Рак почки", 6, "Поясница болит постоянно.", "slow dmg", null);
        cancer("cancer_thyroid", "Рак щитовидной железы", 4, "Ком в горле.", "cough tremor", null);
        cancer("cancer_larynx", "Рак гортани", 4, "Голос пропадает.", "cough", "Голос сиплый");
        cancer("cancer_esophagus", "Рак пищевода", 6, "Трудно глотать.", "food flame", null);
        cancer("cancer_bladder", "Рак мочевого пузыря", 4, "Неприятно и больно.", "dmg", null);
        cancer("cancer_breast", "Рак груди", 6, "Самый частый вид рака. Проверяйтесь!", "weak", null);
        cancer("cancer_prostate", "Рак простаты", 4, "Мужчины, к урологу!", "slow", null);
        cancer("cancer_ovarian", "Рак яичников", 6, "Тихий и опасный.", "weak dmg", null);
        cancer("cancer_eye", "Ретинобластома", 4, "Опухоль глаза. Зрение пропадает.", "blind blind dark", null);
        cancer("cancer_myeloma", "Миеломная болезнь", 8, "Рак костного мозга.", "weak slow", null);
        cancer("cancer_mesothelioma", "Мезотелиома", 6, "Рак от асбеста. Не дышите старым шифером.", "cough air", null);
        cancer("cancer_tongue", "Рак языка", 4, "Есть больно, говорить трудно.", "food", null);
    }
}
