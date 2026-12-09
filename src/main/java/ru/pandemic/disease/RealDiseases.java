package ru.pandemic.disease;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.pandemic.PandemicMod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static ru.pandemic.disease.Diseases.*;

/**
 * Болезни из реальной жизни (в шуточном виде) + хронические болезни.
 * Каждый симптом вызывается раз в секунду.
 */
final class RealDiseases {
    private RealDiseases() {}

    private static final Identifier ALICE_SIZE = Identifier.fromNamespaceAndPath(PandemicMod.MODID, "alice_in_wonderland");
    static final Consumer<ServerPlayer> NONE = p -> {};

    // ------------------------------------------------------------------
    //  Мини-язык для симптомов
    // ------------------------------------------------------------------
    @SafeVarargs
    static Consumer<ServerPlayer> all(Consumer<ServerPlayer>... parts) {
        return p -> { for (Consumer<ServerPlayer> c : parts) c.accept(p); };
    }

    static Consumer<ServerPlayer> eff(double c, Holder<MobEffect> e, int sec, int amp) {
        return p -> { if (chance(p, c)) effect(p, e, sec, amp); };
    }

    /** Постоянный эффект, пока болеешь. */
    static Consumer<ServerPlayer> always(Holder<MobEffect> e, int amp) {
        return p -> effect(p, e, 2, amp);
    }

    static Consumer<ServerPlayer> msg(double c, String... texts) {
        return p -> { if (chance(p, c)) bar(p, texts[p.getRandom().nextInt(texts.length)]); };
    }

    static Consumer<ServerPlayer> cough(double c) {
        return p -> {
            if (chance(p, c)) {
                sound(p, SoundEvents.GOAT_SCREAMING_AMBIENT, 0.15f, 1.8f);
                particles(p, ParticleTypes.POOF, 4);
                bar(p, "Кхе-кхе!");
            }
        };
    }

    static Consumer<ServerPlayer> sneezes(double c) {
        return p -> { if (chance(p, c)) sneeze(p, 0.4); };
    }

    static Consumer<ServerPlayer> dmg(double c, float amount) {
        return p -> { if (chance(p, c)) hurt(p, amount); };
    }

    static Consumer<ServerPlayer> nausea(double c) {
        return eff(c, MobEffects.NAUSEA, 7, 0);
    }

    static Consumer<ServerPlayer> blind(double c, int sec) {
        return eff(c, MobEffects.BLINDNESS, sec, 0);
    }

    static Consumer<ServerPlayer> hunger(double c) {
        return eff(c, MobEffects.HUNGER, 6, 1);
    }

    static Consumer<ServerPlayer> fever(double c) {
        return p -> {
            if (chance(p, c)) {
                particles(p, ParticleTypes.SMALL_FLAME, 3);
                effect(p, MobEffects.WEAKNESS, 6, 0);
                bar(p, "Жар! Я вся горю!");
            }
        };
    }

    static Consumer<ServerPlayer> chill(double c) {
        return p -> {
            if (chance(p, c)) {
                particles(p, ParticleTypes.SNOWFLAKE, 6);
                effect(p, MobEffects.SLOWNESS, 4, 0);
                bar(p, "Чёт мне хуёва");
            }
        };
    }

    static Consumer<ServerPlayer> vomit(double c) {
        return p -> {
            if (chance(p, c)) {
                p.level().sendParticles(ParticleTypes.ITEM_SLIME, p.getX(), p.getEyeY() - 0.2, p.getZ(), 12, 0.2, 0.1, 0.2, 0.1);
                sound(p, SoundEvents.PLAYER_BURP, 1.0f, 0.6f);
                p.getFoodData().setFoodLevel(Math.max(0, p.getFoodData().getFoodLevel() - 2));
                bar(p, "Буэээ...");
            }
        };
    }

    static Consumer<ServerPlayer> shove(double c, double power) {
        return p -> {
            if (chance(p, c)) {
                double a = p.getRandom().nextDouble() * Math.PI * 2;
                push(p, Math.cos(a) * power, 0.05, Math.sin(a) * power);
            }
        };
    }

    static Consumer<ServerPlayer> dropHand(double c, String text) {
        return p -> {
            if (chance(p, c) && !p.getMainHandItem().isEmpty()) {
                p.drop(false);
                bar(p, text);
            }
        };
    }

    static Consumer<ServerPlayer> fx(double c, ParticleOptions type, int count) {
        return p -> { if (chance(p, c)) particles(p, type, count); };
    }

    static Consumer<ServerPlayer> dropItem(double c, java.util.function.Supplier<ItemStack> stack, String text) {
        return p -> {
            if (chance(p, c)) {
                drop(p, stack.get());
                bar(p, text);
            }
        };
    }

    static Consumer<ServerPlayer> when(Predicate<ServerPlayer> cond, Consumer<ServerPlayer> then) {
        return p -> { if (cond.test(p)) then.accept(p); };
    }

    static Consumer<ServerPlayer> freeze(double c, int sec, String text) {
        return p -> {
            if (chance(p, c)) {
                effect(p, MobEffects.SLOWNESS, sec, 6);
                effect(p, MobEffects.MINING_FATIGUE, sec, 3);
                bar(p, text);
            }
        };
    }

    // условия
    static final Predicate<ServerPlayer> IN_WATER = ServerPlayer::isInWaterOrRain;
    static final Predicate<ServerPlayer> IN_SUN = p -> p.level().isBrightOutside()
            && p.level().canSeeSky(p.blockPosition().above());
    static final Predicate<ServerPlayer> DARK = p -> p.level().getMaxLocalRawBrightness(p.blockPosition()) < 5;
    static final Predicate<ServerPlayer> HIGH = p -> p.getY() > 110;
    static final Predicate<ServerPlayer> UNDERGROUND = p -> p.getY() < 40 && !p.level().canSeeSky(p.blockPosition());
    static final Predicate<ServerPlayer> SPRINTING = ServerPlayer::isSprinting;
    static final Predicate<ServerPlayer> RAINING = p -> p.level().isRaining();
    static final Predicate<ServerPlayer> NIGHT = p -> p.level().isDarkOutside();
    static final Predicate<ServerPlayer> SPIDER_NEAR = p ->
            !p.level().getEntitiesOfClass(Spider.class, p.getBoundingBox().inflate(8)).isEmpty();
    static final Predicate<ServerPlayer> CAT_NEAR = p ->
            !p.level().getEntitiesOfClass(Cat.class, p.getBoundingBox().inflate(5)).isEmpty();

    // ------------------------------------------------------------------
    //  Регистрация
    // ------------------------------------------------------------------
    static void d(String id, String name, Category cat, boolean contagious, int min, int max, String desc,
                          Consumer<ServerPlayer> symptom) {
        add(new Disease(id, name, desc, cat, contagious, min, max, symptom, NONE, null, false));
    }

    static void dChat(String id, String name, Category cat, boolean contagious, int min, int max, String desc,
                              Consumer<ServerPlayer> symptom, UnaryOperator<String> chat) {
        add(new Disease(id, name, desc, cat, contagious, min, max, symptom, NONE, chat, false));
    }

    /** Хроническая болезнь: навсегда (лечит только SCP-500). */
    static void chronic(String id, String name, Category cat, String desc, Consumer<ServerPlayer> symptom) {
        add(new Disease(id, name, desc, cat, false, 0, 0, symptom, NONE, null, true));
    }

    static void chronicChat(String id, String name, Category cat, String desc, Consumer<ServerPlayer> symptom,
                                    UnaryOperator<String> chat) {
        add(new Disease(id, name, desc, cat, false, 0, 0, symptom, NONE, chat, true));
    }

    static void registerAll() {
        viruses();
        bacteria();
        stomach();
        mind();
        anomalies();
        MoreDiseases.registerAll();
        chronics();
        NewDiseases.registerAll();
    }

    // ================= ВИРУСЫ =================
    private static void viruses() {
        Category V = Category.VIRUS;
        d("flu", "Грипп", V, true, 240, 480, "Типичная болезнь нормисов.",
                all(fever(0.04), cough(0.03), eff(0.05, MobEffects.SLOWNESS, 5, 0)));
        d("arvi", "ОРВИ", V, true, 180, 360, "Острая респираторная вирусная инфекция.",
                all(sneezes(0.03), cough(0.03), fx(0.1, ParticleTypes.DRIPPING_WATER, 2)));
        d("measles", "Корь", V, true, 240, 420, "Красная сыпь по всему телу и высокая температура. Прививайтесь!",
                all(fever(0.03), fx(0.2, ParticleTypes.DAMAGE_INDICATOR, 2), msg(0.02, "Вы покрылись красными пятнами")));
        d("varicella", "Ветрянка", V, true, 300, 480, "Обычная ветряная оспа. Обмазаны зелёнкой и очень хочется чесаться.",
                all(fx(0.2, ParticleTypes.HAPPY_VILLAGER, 3), msg(0.03, "Как же чешется!", "Волдыри лпоаются!", "Чешется всё!"), dmg(0.01, 0.5f)));
        d("rubella", "Краснуха", V, true, 180, 300, "Сыпь и опухшие лимфоузлы. Обычно проходит легко.",
                all(fx(0.15, ParticleTypes.DAMAGE_INDICATOR, 1), fever(0.02)));
        d("mumps", "Свинка", V, true, 240, 360, "Щёки опухли так, что вы похожи на хомяка.",
                all(msg(0.03, "Хрю... то есть ой, щёки болят", "Вы похожи на хомяка"), eff(0.04, MobEffects.HUNGER, 4, 0)));
        d("covid", "Коронавирус", V, true, 300, 600, "Вспомни 2020 год",
                all(cough(0.04), fever(0.02), msg(0.02, "Вы не чувствуете запахов", "Держите дистанцию 1,5 блока!", "Наденьте маску")));
        d("herpes", "Герпес", V, true, 180, 300, "А вот не надо было целовать бомжа",
                all(msg(0.02, "Губа чешется", "На губе вскочил пузырёк"), fx(0.05, ParticleTypes.BUBBLE_POP, 2)));
        d("mononucleosis", "Мононуклеоз", V, true, 360, 600, "«Болезнь поцелуев». Сильная усталость, всё время хочется спать.",
                all(always(MobEffects.MINING_FATIGUE, 0), eff(0.04, MobEffects.SLOWNESS, 5, 0), msg(0.02, "Как же я устал...")));
        d("rotavirus", "Ротавирус", V, true, 180, 300, "«Кишечный грипп». Рвота и беготня до туалета.",
                all(vomit(0.03), nausea(0.03)));
        d("norovirus", "Норовирус", V, true, 120, 240, "Самый заразный кишечный вирус.",
                all(vomit(0.04), hunger(0.03)));
        d("hepatitis_a", "Гепатит А", V, true, 300, 600, "«Болезнь грязных рук». Кожа желтеет, ничего не хочется есть.",
                all(hunger(0.03), eff(0.03, MobEffects.WEAKNESS, 5, 0), msg(0.02, "Вы пожелтели", "Мойте руки!")));
        d("dengue", "Лихорадка денге", V, false, 240, 420, "Переносится комарами. Ломит кости так, что её зовут «костоломной».",
                all(fever(0.04), dmg(0.01, 1.0f), eff(0.04, MobEffects.SLOWNESS, 5, 1)));
        d("yellow_fever", "Жёлтая лихорадка", V, false, 240, 420, "Тропический вирус от комаров. Жар и желтизна.",
                all(fever(0.05), vomit(0.02), msg(0.02, "Вы пожелтели как одуванчик")));
        d("ebola", "Эбола", V, true, 180, 300, "Очень опасный вирус из Африки. В игре — просто очень плохое самочувствие.",
                all(fever(0.05), vomit(0.03), dmg(0.02, 1.0f), always(MobEffects.WEAKNESS, 1)));
        d("smallpox", "Натуральная оспа", V, true, 300, 480, "Побеждена вакцинацией в 1980 году. Но в Майнкрафте вернулась!",
                all(fever(0.04), fx(0.2, ParticleTypes.CRIMSON_SPORE, 3), dmg(0.01, 1.0f)));
        d("bird_flu", "Птичий грипп", V, true, 240, 420, "Подхватили от курицы. Хочется кудахтать и клевать зёрна.",
                all(fever(0.03), cough(0.02), eff(0.02, MobEffects.SLOW_FALLING, 4, 0),
                        p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.PARROT_AMBIENT, 1, 0.8f); bar(p, "Ко-ко-ко!"); } }));
        d("swine_flu", "Свиной грипп", V, true, 240, 420, "Грипп H1N1. Говорят, его принесли свиньи.",
                all(fever(0.03), cough(0.03), p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.HOGLIN_AMBIENT, 0.6f, 1.6f); bar(p, "Хрю!"); } }));
        d("warts", "Бородавки", V, false, 300, 600, "Вы погладили жабу. Шутка, бородавки вызывает вирус папилломы.",
                all(msg(0.01, "На руке выросла бородавка", "Не трогайте жаб!"), dropHand(0.005, "Бородавка мешает держать предмет")));
        d("conjunctivitis", "Конъюнктивит", V, true, 120, 240, "Красные слезящиеся глаза. Не трите глаза грязными руками.",
                all(blind(0.02, 2), fx(0.1, ParticleTypes.FALLING_WATER, 2), msg(0.02, "Глаза слезятся")));
        d("rhinitis", "Ринит", V, false, 120, 240, "Обычный насморк. Нос заложен, сопли текут.",
                all(sneezes(0.04), fx(0.2, ParticleTypes.DRIPPING_WATER, 1)));
        dChat("laryngitis", "Ларингит", V, true, 120, 240, "Сели связки. Голос пропал, в чате только шёпот.",
                cough(0.03), s -> "(шёпотом) " + s.toLowerCase());
        d("bronchitis", "Бронхит", V, true, 240, 420, "Глубокий кашель, от которого трясётся всё тело.",
                all(cough(0.06), p -> { if (chance(p, 0.02)) push(p, 0, 0.25, 0); }));
        d("tick_encephalitis", "Клещевой энцефалит", V, false, 300, 600, "Вас укусил клещ. Голова раскалывается, мысли путаются.",
                all(fever(0.03), nausea(0.03), eff(0.02, MobEffects.SLOWNESS, 6, 1), msg(0.02, "Я теперь клещевая(((")));
        d("zika", "Вирус Зика", V, false, 180, 300, "Тропический вирус от комаров. Сыпь и красные глаза.",
                all(fx(0.1, ParticleTypes.DAMAGE_INDICATOR, 1), blind(0.01, 2), fever(0.02)));
        d("hantavirus", "Хантавирус", V, false, 240, 360, "Переносят грызуны. Но чёт быстро пропал",
                all(fever(0.03), cough(0.04), dmg(0.01, 1.0f)));
        d("chikungunya", "Чикунгунья", V, false, 240, 420, "На языке маконде — «скрюченный». Суставы болят так, что ходишь согнувшись.",
                all(eff(0.05, MobEffects.SLOWNESS, 6, 1), fever(0.02), msg(0.02, "Ой, мои суставы!")));
        d("nipah", "Вирус Нипах", V, true, 180, 300, "Переносят летучие мыши-фруктоеды. Жар и спутанность сознания.",
                all(fever(0.04), nausea(0.04), shove(0.02, 0.4)));
        d("west_nile", "Лихорадка Западного Нила", V, false, 180, 360, "Комары принесли с реки. Головная боль и слабость.",
                all(fever(0.03), eff(0.03, MobEffects.WEAKNESS, 6, 0)));
        d("histoplasmosis", "Гистоплазмоз", V, false, 240, 420, "Грибок из помёта летучих мышей. Не копайтесь в пещерах без маски!",
                all(cough(0.05), fx(0.1, ParticleTypes.WHITE_ASH, 3)));
    }

    // ================= БАКТЕРИИ =================
    private static void bacteria() {
        Category B = Category.BACTERIA;
        d("plague", "Бубонная чума", B, true, 300, 480, "«Чёрная смерть» Средневековья. Блохи и крысы передают привет.",
                all(fever(0.04), dmg(0.015, 1.0f), fx(0.1, ParticleTypes.SQUID_INK, 3), msg(0.01, "Позовите чумного доктора... ой, его убрали (отслыка к тому что в версии 1.0.0 был моб чумной доктор)")));
        d("cholera", "Холера", B, true, 180, 300, "Грязная вода — и вот вы бегаете в кусты каждые пять минут.",
                all(vomit(0.04), hunger(0.04), p -> { if (chance(p, 0.02)) p.setAirSupply(Math.max(0, p.getAirSupply() - 60)); }));
        d("typhoid", "Брюшной тиф", B, true, 300, 480, "Как у Тифозной Мэри: вы сами здоровы, а все вокруг болеют.",
                all(fever(0.04), hunger(0.02), eff(0.03, MobEffects.WEAKNESS, 5, 0)));
        d("tuberculosis", "Туберкулёз", B, true, 480, 900, "Чахотка. Долгий кашель и бледность, как у поэтов XIX века.",
                all(cough(0.06), always(MobEffects.WEAKNESS, 0), dmg(0.005, 1.0f)));
        d("tetanus", "Столбняк", B, false, 120, 240, "Наступили на ржавый гвоздь. Мышцы сводит судорогой.",
                freeze(0.03, 2, "Мышцы свело судорогой!"));
        d("tonsillitis", "Ангина", B, true, 180, 300, "Горло болит так, что больно глотать. Даже мороженое.",
                all(fever(0.03), hunger(0.02), msg(0.02, "Больно глотать...")));
        d("scarlet_fever", "Скарлатина", B, true, 180, 360, "Малиновый язык и красная сыпь.",
                all(fx(0.15, ParticleTypes.DAMAGE_INDICATOR, 2), fever(0.03)));
        d("whooping_cough", "Коклюш", B, true, 300, 480, "Приступы кашля, после которых слышен «петушиный» вдох.",
                all(cough(0.07), p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.PARROT_AMBIENT, 1, 0.5f); bar(p, "Кхе-кхе-кхе... ИИИИХ!"); } }));
        d("diphtheria", "Дифтерия", B, true, 240, 360, "Плёнка в горле мешает дышать. От неё и делают прививку АКДС.",
                all(p -> { if (chance(p, 0.03)) p.setAirSupply(Math.max(0, p.getAirSupply() - 100)); }, cough(0.03)));
        d("salmonellosis", "Сальмонеллёз", B, false, 180, 300, "Сырые яйца, недожаренная курица. Классика.",
                all(vomit(0.03), nausea(0.03), fever(0.02)));
        d("botulism", "Ботулизм", B, false, 180, 300, "Вздутая банка домашних консервов. Мышцы слабеют, двоится в глазах.",
                all(always(MobEffects.SLOWNESS, 1), blind(0.02, 2), msg(0.02, "В глазах двоится")));
        d("leptospirosis", "Лептоспироз", B, false, 180, 360, "Искупались в болоте, где плавали крысы.",
                all(fever(0.03), dmg(0.01, 0.5f), eff(0.03, MobEffects.SLOWNESS, 4, 0)));
        d("lyme", "Болезнь Лайма", B, false, 360, 720, "Клещевой боррелиоз. Красное кольцо на коже и ноющие суставы.",
                all(fx(0.1, ParticleTypes.DAMAGE_INDICATOR, 1), eff(0.03, MobEffects.SLOWNESS, 6, 0), msg(0.01, "На коже красное кольцо")));
        d("anthrax", "Сибирская язва", B, false, 180, 300, "Кто-то рылся в скотомогильнике",
                all(dmg(0.02, 1.0f), fx(0.1, ParticleTypes.ASH, 4)));
        d("leprosy", "Проказа", B, false, 600, 1200, "Лепра. Очень медленная болезнь: теряется чувствительность.",
                all(dropHand(0.006, "Вы не почувствовали, как выронили предмет"), eff(0.02, MobEffects.WEAKNESS, 6, 0)));
        d("pneumonia", "Пневмония", B, true, 300, 480, "Воспаление лёгких. Тяжело дышать, кашель с хрипами.",
                all(cough(0.05), fever(0.03), p -> { if (p.isSprinting() && chance(p, 0.2)) { effect(p, MobEffects.SLOWNESS, 3, 1); bar(p, "Задыхаюсь!"); } }));
        dChat("otitis", "Отит", B, false, 120, 240, "Воспаление уха. Всё слышно как через подушку. Что? ЧТО?",
                msg(0.03, "Стреляет в ухе!", "Ничего не слышно"), s -> s + " ЧТО?");
        d("caries", "Кариес", B, false, 300, 600, "Слишком много сладкого. Зуб ноет при каждом укусе.",
                all(msg(0.02, "Ноет зуб...", "Пора к стоматологу"), hunger(0.01)));
        d("stye", "Ячмень", B, false, 120, 240, "Прыщик на веке. Говорят, надо показать фигу. Не помогает.",
                all(blind(0.01, 1), msg(0.01, "Глаз опух")));
        d("furuncle", "Фурункул", B, false, 120, 240, "Ты теперь прыщавая ХАХАХАХА",
                all(dmg(0.01, 0.5f), msg(0.02, "Всё таки выдавила прыщик")));
        d("listeriosis", "Листериоз", B, false, 180, 300, "Бактерия из холодильника, которой не страшен холод.",
                all(fever(0.03), nausea(0.03), chill(0.02)));
        d("brucellosis", "Бруцеллёз", B, false, 300, 600, "Сырое молоко от больной козы. Волнообразная лихорадка.",
                all(fever(0.03), chill(0.03)));
        d("tularemia", "Туляремия", B, false, 240, 420, "«Кроличья лихорадка». Не трогайте диких зайцев!",
                all(fever(0.03), eff(0.03, MobEffects.JUMP_BOOST, 5, 1)));
        d("psittacosis", "Пситтакоз", B, true, 240, 420, "«Попугайная болезнь». Передаётся от птиц — голубей, попугаев, кур.",
                all(cough(0.04), fever(0.02), p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.PARROT_AMBIENT, 1, 1.2f); bar(p, "Попка дурак!"); } }));
        d("erysipelas", "Рожа", B, false, 240, 360, "Нога покраснела и опухла. Название смешное, болезнь — нет.",
                all(fx(0.1, ParticleTypes.DAMAGE_INDICATOR, 1), eff(0.03, MobEffects.SLOWNESS, 5, 0), fever(0.02)));
        d("dysentery", "Дизентерия", B, true, 180, 300, "«Болезнь грязных рук». Мухи и тараканы постарались.",
                all(hunger(0.04), vomit(0.02), msg(0.02, "Скоро сделаю так чтобы ты обосралась")));
    }

    // ================= ЖЕЛУДОЧНЫЕ =================
    private static void stomach() {
        Category S = Category.STOMACH;
        d("gastritis", "Гастрит", S, false, 240, 480, "Слишком много жирного. Желудок требует диету.",
                all(hunger(0.02), msg(0.02, "Живот болит после еды")));
        d("ulcer", "Язва желудка", S, false, 300, 600, "Желудок «съедает сам себя». Острая еда под запретом.",
                all(dmg(0.01, 1.0f), hunger(0.02)));
        d("heartburn", "Изжога", S, false, 120, 240, "Внутри горит, как в Незере.",
                all(fx(0.1, ParticleTypes.SMALL_FLAME, 2), msg(0.03, "Горит в груди!", "Где сода?!")));
        d("diarrhea", "Диарея", S, false, 120, 240, "Срочно ищите кусты. Скорость повышена — от страха не успеть.",
                all(always(MobEffects.SPEED, 1), hunger(0.03), msg(0.03, "СРОЧНО НУЖЕН ТУАЛЕТ!")));
        d("constipation", "Запор", S, false, 180, 300, "Три дня не срали. Вы тяжёлый и медленный.",
                all(always(MobEffects.SLOWNESS, 0), msg(0.02, "Тяжесть в животе...")));
        d("appendicitis", "Аппендицит", S, false, 120, 180, "Резкая боль справа внизу живота. Срочно к хирургу!",
                all(dmg(0.02, 1.0f), msg(0.03, "Колет в правом боку!")));
        d("pancreatitis", "Панкреатит", S, false, 240, 420, "Поджелудочная обиделась на жирную еду.",
                all(dmg(0.01, 1.0f), nausea(0.03), hunger(0.02)));
        d("mushroom_poisoning", "Грибное отравление", S, false, 120, 240, "Это была не сыроежка...",
                all(nausea(0.05), eff(0.02, MobEffects.POISON, 3, 0), fx(0.1, ParticleTypes.SPORE_BLOSSOM_AIR, 4)));
        d("worms", "Глисты", S, false, 600, 900, "Кто-то в животе съедает вашу еду.",
                all(hunger(0.04), msg(0.01, "В животе кто-то шевелится")));
        d("shit_syndrome", "Синдром говна", S, true, 300, 500, "Вас атаковала какашка. Теперь вы коричневый и от вас пахнет.",
                all(dmg(0.05, 2.0f), fx(0.2, new net.minecraft.core.particles.DustParticleOptions(0x6B4020, 1.2f), 4),
                        msg(0.02, "Люди вокруг зажимают носы", "Вы пахнете как Желудок", "Кажется, вы... коричневый?")));
        d("giardiasis", "Лямблиоз", S, false, 300, 600, "Простейшие из сырой воды. Пейте только кипячёную.",
                all(nausea(0.02), hunger(0.03)));
        d("gastroenteritis", "Гастроэнтерит", S, true, 180, 300, "Желудок и кишечник воюют против вас одновременно.",
                all(vomit(0.04), nausea(0.03)));
        d("scurvy", "Цинга", S, false, 300, 600, "Болезнь пиратов: нет витамина C. Съешьте яблоко!",
                all(dmg(0.01, 0.5f), eff(0.03, MobEffects.WEAKNESS, 6, 0), msg(0.02, "Шатаются зубы. Нужны фрукты!")));
        d("rickets", "Рахит", S, false, 300, 600, "Мало солнца и витамина D. Вылезайте из пещеры!",
                all(when(UNDERGROUND, eff(0.05, MobEffects.WEAKNESS, 6, 0)), when(IN_SUN, msg(0.01, "Солнышко — как хорошо!"))));
        d("malaria", "Малярия", S, false, 300, 600, "Укус комара. Жар и озноб сменяют друг друга каждые несколько дней.",
                all(fever(0.03), chill(0.03), eff(0.02, MobEffects.WEAKNESS, 6, 1)));
    }

    // ================= МОЗГОВЫЕ И НЕРВНЫЕ =================
    private static void mind() {
        Category M = Category.MIND;
        d("narcolepsy", "Нарколепсия", M, false, 240, 480, "Внезапно засыпаете прямо на ходу. Хррр...",
                p -> {
                    if (chance(p, 0.02)) {
                        effect(p, MobEffects.BLINDNESS, 10, 0);
                        effect(p, MobEffects.SLOWNESS, 10, 10);
                        bar(p, "Заснула...");
                    }
                });
        d("claustrophobia", "Клаустрофобия", M, false, 240, 480, "Боязнь замкнутых пространств. Шахтёр из вас так себе.",
                when(UNDERGROUND, all(eff(0.05, MobEffects.NAUSEA, 5, 0), msg(0.04, "Стены давят!", "Выпустите меня отсюда!"))));
        d("arachnophobia", "Арахнофобия", M, false, 240, 480, "Боязнь пауков. Увидели паука — бежите со всех ног.",
                when(SPIDER_NEAR, p -> {
                    effect(p, MobEffects.SPEED, 3, 2);
                    effect(p, MobEffects.WEAKNESS, 3, 1);
                    if (chance(p, 0.3)) bar(p, "ПАУК!!! А-А-А-А!");
                }));
        d("nyctophobia", "Никтофобия", M, false, 240, 480, "Боязнь темноты. Носите с собой факелы!",
                when(DARK, all(eff(0.1, MobEffects.WEAKNESS, 3, 0), msg(0.05, "Тут темно... мне страшно", "Кто там в темноте?!"))));
        d("acrophobia", "Акрофобия", M, false, 240, 480, "Боязнь высоты. Горы и башни — не ваше.",
                when(HIGH, all(eff(0.1, MobEffects.NAUSEA, 5, 0), eff(0.1, MobEffects.SLOWNESS, 3, 1), msg(0.05, "Не смотри вниз!"))));
        d("amnesia", "Амнезия", M, false, 180, 300, "Кто я? Где я? Что у меня в руках?",
                p -> { if (chance(p, 0.01)) { shuffleHotbar(p); bar(p, "Кто я? Где мои вещи?"); } });
        d("sleepwalking", "Лунатизм", M, false, 240, 480, "Ночью вы гуляете, сами того не замечая.",
                when(NIGHT, p -> { if (chance(p, 0.05)) { shove(1, 0.4).accept(p); bar(p, "Вы бредёте во сне..."); } }));
        d("tremor", "Тремор", M, false, 180, 360, "Руки трясутся. Попасть мечом по зомби непросто.",
                all(shove(0.08, 0.08), dropHand(0.005, "Руки трясутся, вы выронили предмет")));
        d("vertigo", "Головокружение", M, false, 120, 240, "Мир кружится. Лучше присесть.",
                all(nausea(0.04), shove(0.03, 0.3)));
        d("concussion", "Сотрясение мозга", M, false, 180, 300, "Ударились головой. Тошнит и плывёт в глазах.",
                all(nausea(0.04), blind(0.02, 2), msg(0.01, "Голова просто раскалывается, буквально")));
        dChat("foreign_accent", "Синдром иностранного акцента", M, false, 300, 600,
                "Редкое реальное расстройство: человек вдруг начинает говорить с чужим акцентом.",
                NONE, s -> s.replace("е", "ьэ").replace("ы", "и").replace("о", "оу") + ", да?");
        dChat("echolalia", "Эхолалия", M, false, 180, 360, "Вы повторяете слова за собой... за собой... за собой.",
                NONE, s -> {
                    String[] w = s.trim().split(" ");
                    String last = w[w.length - 1];
                    return s + " " + last + "... " + last + "...";
                });
        dChat("aphasia", "Афазия", M, false, 180, 360, "Нарушение речи: слова перемешиваются и путаются.",
                NONE, s -> {
                    List<String> w = new ArrayList<>(List.of(s.split(" ")));
                    Collections.shuffle(w);
                    if (w.size() > 1) w.set(0, "ырвфшгыврыф");
                    return String.join(" ", w);
                });
        dChat("stutter", "Заикание", M, false, 240, 480, "З-з-з-заикание. Бывает от испуга.",
                NONE, s -> {
                    StringBuilder b = new StringBuilder();
                    for (String w : s.split(" ")) {
                        if (!b.isEmpty()) b.append(' ');
                        if (w.length() > 2 && Character.isLetter(w.charAt(0))) b.append(w.charAt(0)).append('-').append(w.charAt(0)).append('-');
                        b.append(w);
                    }
                    return b.toString();
                });
        d("hypochondria", "Ипохондрия", M, false, 180, 360, "Вам кажется, что вы болеете всем сразу. Но вы здоровы. Наверное.",
                msg(0.03, "Кажется, у меня чума!", "А вдруг это Эбола?", "Я точно умираю", "Надо почитать энциклопедию болезней"));
    }

    // ================= АНОМАЛИИ (редкие реальные синдромы) =================
    private static void anomalies() {
        Category A = Category.ANOMALY;
        d("exploding_head", "Синдром взрывающейся головы", A, false, 240, 480,
                "Реальный синдром: человек слышит громкий взрыв, которого на самом деле нет.",
                p -> {
                    if (chance(p, 0.015)) {
                        privateSound(p, SoundEvents.GENERIC_EXPLODE.value(), p.position());
                        Ringing.start(p, SoundEvents.NOTE_BLOCK_FLUTE.value(), 2.0f, 60, 4, 2);
                        bar(p, "БАБАХ! ...показалось. Пииии...");
                    }
                });
        d("aquagenic_urticaria", "Аквагенная крапивница", A, false, 300, 600, "Аллергия на воду. Да, такое бывает в реальности.",
                when(IN_WATER, p -> { if (chance(p, 0.3)) { hurt(p, 0.5f); bar(p, "Вода жжётся!"); } }));
        d("photodermatosis", "Фотодерматоз", A, false, 300, 600, "Аллергия на солнце.",
                when(IN_SUN, p -> { if (chance(p, 0.15)) { hurt(p, 0.5f); particles(p, ParticleTypes.SMOKE, 3); bar(p, "Солнце жжёт кожу!"); } }));
        d("hypertrichosis", "Гипертрихоз", A, false, 300, 600, "«Синдром оборотня» — волосы растут везде.",
                all(dropItem(0.01, () -> new ItemStack(Items.WOOL.white()), "С вас осыпалась шерсть"),
                        when(NIGHT, p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.RAVAGER_ROAR, 0.4f, 1.8f); bar(p, "Ауууу!"); } })));
        d("alien_hand", "Синдром чужой руки", A, false, 180, 300, "Ваша рука живёт своей жизнью и делает что хочет.",
                p -> {
                    if (chance(p, 0.02)) {
                        p.getInventory().setSelectedSlot(p.getRandom().nextInt(9));
                        bar(p, "Рука сама переключила предмет!");
                    }
                });
        d("stendhal", "Синдром Стендаля", A, false, 180, 300, "Головокружение от слишком красивых вещей. Этот блок земли прекрасен!",
                all(nausea(0.03), msg(0.03, "Какой прекрасный закат...", "Этот блок земли — шедевр!", "Я сейчас расплачусь от красоты")));
        d("lethargy", "Летаргия", A, false, 180, 300, "Сон, похожий на смерть. В игре — вы очень, очень медленный.",
                all(always(MobEffects.SLOWNESS, 2), always(MobEffects.MINING_FATIGUE, 1), blind(0.01, 3)));
        d("alice_wonderland", "Синдром Алисы в Стране чудес", A, false, 180, 300,
                "Мир кажется то огромным, то крошечным. Съешь пирожок — и вырастешь.",
                p -> {
                    if (chance(p, 0.03)) {
                        AttributeInstance attr = p.getAttribute(Attributes.SCALE);
                        if (attr != null) {
                            attr.removeModifier(ALICE_SIZE);
                            double amount = p.getRandom().nextBoolean() ? -0.5 : 0.6;
                            attr.addOrUpdateTransientModifier(new AttributeModifier(ALICE_SIZE, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                            bar(p, amount < 0 ? "Всё стало таким большим!" : "Всё стало таким маленьким!");
                        }
                    }
                });
        d("argyria", "Аргирия", A, false, 300, 600, "Слишком много серебра — кожа стала синей, как у смурфика.",
                all(always(MobEffects.GLOWING, 0), msg(0.01, "Вы синий. Совсем синий.")));
        d("synesthesia", "Синестезия", A, false, 180, 300, "Вы слышите цвета и видите звуки.",
                p -> {
                    if (chance(p, 0.04)) {
                        particles(p, ParticleTypes.NOTE, 4);
                        sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.5f + p.getRandom().nextFloat());
                        String[] t = {"Этот звук пахнет синим", "Трава звучит как скрипка", "Цифра 7 — фиолетовая"};
                        bar(p, t[p.getRandom().nextInt(t.length)]);
                    }
                });
        d("phantom_pain", "Фантомная боль", A, false, 180, 300, "Болит то, чего нет. Например, третья рука.",
                p -> { if (chance(p, 0.02)) { sound(p, SoundEvents.PLAYER_HURT, 0.7f, 1); bar(p, "Болит рука, которой нет..."); } });
        d("catalepsy", "Каталепсия", A, false, 180, 300, "Внезапно застываете, как статуя.",
                freeze(0.02, 3, "Вы застыли, как статуя!"));
    }

    // ================= ХРОНИЧЕСКИЕ (навсегда) =================
    static void chronics() {
        Category V = Category.VIRUS, S = Category.STOMACH, M = Category.MIND, A = Category.ANOMALY, B = Category.BACTERIA;
        chronic("diabetes", "Сахарный диабет", S, "Сахар в крови скачет. Иногда очень хочется есть, а торты под запретом.",
                all(hunger(0.01), eff(0.005, MobEffects.WEAKNESS, 8, 0), msg(0.005, "Надо проверить сахар")));
        chronic("asthma", "Астма", B, "Бег заставляет задыхаться. Где ингалятор?",
                when(SPRINTING, p -> { if (chance(p, 0.08)) { effect(p, MobEffects.SLOWNESS, 3, 1); p.setAirSupply(Math.max(0, p.getAirSupply() - 40)); bar(p, "Задыхаюсь! Пшик-пшик ингалятором"); } }));
        chronic("myopia", "Близорукость", M, "Без очков всё размыто. Иногда вообще ничего не видно.",
                all(blind(0.006, 2), msg(0.004, "Где мои очки?")));
        chronic("hypertension", "Гипертония", Category.PRESSURE, "Давление скачет. Иногда в глазах темнеет.",
                all(eff(0.006, MobEffects.DARKNESS, 4, 0), msg(0.004, "Давление 180 на 110...")));
        chronic("arthritis", "Артрит", M, "Колени ноют на погоду. В дождь ходите медленнее.",
                all(when(RAINING, always(MobEffects.SLOWNESS, 0)), msg(0.004, "Колени ноют...")));
        chronic("gout", "Подагра", S, "«Болезнь королей» — палец ноги горит от боли.",
                all(eff(0.006, MobEffects.SLOWNESS, 6, 1), msg(0.004, "Ай, мой палец!")));
        chronic("psoriasis", "Псориаз", A, "Кожа шелушится и сыплется хлопьями.",
                all(fx(0.05, ParticleTypes.WHITE_ASH, 3), msg(0.003, "Кожа чешется")));
        chronic("tinnitus", "Тиннитус", M, "Звон в ушах после взрыва. Пииииии...",
                p -> { if (!Ringing.active(p) && chance(p, 0.02)) { Ringing.start(p, SoundEvents.NOTE_BLOCK_FLUTE.value(), 2.0f, 100 + p.getRandom().nextInt(41), 3, 3); bar(p, "ПИИИИИИИИИИИИИИИИИИИ..."); } });
        chronic("cat_allergy", "Аллергия на кошек", V, "Рядом с кошкой начинаете чихать без остановки.",
                when(CAT_NEAR, sneezes(0.15)));
        chronic("lactose_intolerance", "Непереносимость лактозы", S, "Молоко — ваш враг.",
                msg(0.002, "Только не молоко..."));
        chronic("celiac", "Целиакия", S, "Непереносимость глютена. Хлеб вызывает тошноту.",
                msg(0.002, "Хлеб нельзя..."));
        chronic("migraine", "Мигрень", M, "Голова раскалывается. Иногда в глазах темнеет.",
                p -> { if (chance(p, 0.006)) { effect(p, MobEffects.DARKNESS, 6, 0); effect(p, MobEffects.NAUSEA, 6, 0); bar(p, "Ой, голова..."); } });
        chronic("snoring", "Храп", B, "Вы храпите так, что слышат все соседи по серверу.",
                p -> { if ((p.isSleeping() && chance(p, 0.3)) || chance(p, 0.003)) { sound(p, SoundEvents.PANDA_SNEEZE, 0.6f, 0.3f); bar(p, "Хррррр... пс-с-с..."); } });
        chronic("flat_feet", "Плоскостопие", M, "Долгий бег утомляет ноги.",
                when(SPRINTING, eff(0.04, MobEffects.SLOWNESS, 3, 0)));
        chronic("scoliosis", "Сколиоз", M, "Спина кривая. Сядьте ровно!",
                all(shove(0.004, 0.25), msg(0.004, "Не сутулься!", "Сядь ровно!")));
        chronic("chronic_rhinitis", "Хронический насморк", V, "Нос заложен всегда. Платки кончились ещё в прошлом году.",
                all(sneezes(0.006), fx(0.05, ParticleTypes.DRIPPING_WATER, 1)));
        chronic("chronic_gastritis", "Хронический гастрит", S, "Желудок постоянно капризничает.",
                hunger(0.006));
        chronic("insomnia", "Бессонница", M, "Ночью не спится, а днём ходите как зомби.",
                all(when(NIGHT, msg(0.01, "Не спится...", "Считаю овец: одна, две, триста...")),
                        p -> { if (!p.level().isDarkOutside() && chance(p, 0.006)) effect(p, MobEffects.MINING_FATIGUE, 10, 0); }));
        chronic("varicose", "Варикоз", A, "Ноги тяжелеют, если долго стоять.",
                eff(0.004, MobEffects.SLOWNESS, 8, 0));

        // Особая болезнь
        chronicChat("alisost", "Алисость", M, "Ты теперь Алиса, удачи выжить",
                RealDiseases::alisost, RealDiseases::alisostChat);
    }

    private static final String[] LOVE = {"Я всех обожаю!", "Вы самые лучшие!", "Обнимашки всем!", "Я вас так люблю!"};
    private static final String[] HATE = {"Все меня бросили!", "Никто меня не понимает!", "Я на вас обиделась!", "Уйдите все!"};

    /** Смена настроения каждые 20 секунд: то любовь, то обида. */
    private static void alisost(ServerPlayer p) {
        long t = p.level().getGameTime();
        boolean love = (t / 400) % 2 == 0;
        boolean switched = t % 400 < 20;
        if (love) {
            effect(p, MobEffects.SPEED, 2, 0);
            if (chance(p, 0.1)) effect(p, MobEffects.REGENERATION, 3, 0);
            if (chance(p, 0.3)) particles(p, ParticleTypes.HEART, 2);
            if (switched) bar(p, "Настроение: " + LOVE[p.getRandom().nextInt(LOVE.length)]);
        } else {
            effect(p, MobEffects.STRENGTH, 2, 0);
            if (chance(p, 0.3)) particles(p, ParticleTypes.ANGRY_VILLAGER, 2);
            if (switched) bar(p, "Настроение: " + HATE[p.getRandom().nextInt(HATE.length)]);
        }
    }

    private static String alisostChat(String s) {
        java.util.Random r = new java.util.Random();
        return r.nextBoolean()
                ? s + " (я вас всех обожаю!!!)"
                : s + " (НЕНАВИЖУ ВАС, НЕ ПИШИТЕ МНЕ)";
    }
}
