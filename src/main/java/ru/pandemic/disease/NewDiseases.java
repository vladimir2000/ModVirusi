package ru.pandemic.disease;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import ru.pandemic.PandemicMod;
import ru.pandemic.entity.Poop;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import static ru.pandemic.disease.RealDiseases.*;

/** Версия 5.1: новые механики и ещё 100 болезней. Дубликаты id пропускаются (пишется предупреждение в лог). */
final class NewDiseases {
    private NewDiseases() {}

    private static final Category V = MoreDiseases.V, B = MoreDiseases.B, S = MoreDiseases.S, M = MoreDiseases.M,
            A = MoreDiseases.A, P = MoreDiseases.P, H = MoreDiseases.H;

    private static Identifier id(String s) { return Identifier.fromNamespaceAndPath(PandemicMod.MODID, s); }

    private static void mod(ServerPlayer p, Holder<Attribute> attr, String name, double v, AttributeModifier.Operation op) {
        AttributeInstance a = p.getAttribute(attr);
        if (a != null && a.getModifier(id(name)) == null) a.addOrUpdateTransientModifier(new AttributeModifier(id(name), v, op));
    }

    private static void unmod(ServerPlayer p, Holder<Attribute> attr, String name) {
        AttributeInstance a = p.getAttribute(attr);
        if (a != null) a.removeModifier(id(name));
    }

    private static void hp(ServerPlayer p, String name, double v) {
        AttributeInstance a = p.getAttribute(Attributes.MAX_HEALTH);
        if (a != null && a.getModifier(id(name)) == null) {
            a.addOrUpdateTransientModifier(new AttributeModifier(id(name), v, AttributeModifier.Operation.ADD_VALUE));
            if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        }
    }

    private static void add(String id, String name, String desc, Category cat, boolean contagious, int min, int max,
                            Consumer<ServerPlayer> symptom, Consumer<ServerPlayer> end, UnaryOperator<String> chat, boolean permanent) {
        try {
            Diseases.add(new Disease(id, name, desc, cat, contagious, min, max, symptom, end, chat, permanent));
        } catch (IllegalStateException e) {
            PandemicMod.LOGGER.warn("Болезнь {} уже есть, пропускаю", id);
        }
    }

    private static void r(String id, String name, Category c, boolean contagious, String desc, String tokens, String msgs) {
        try { MoreDiseases.r(id, name, c, contagious, desc, tokens, msgs); }
        catch (IllegalStateException e) { PandemicMod.LOGGER.warn("Болезнь {} уже есть, пропускаю", id); }
    }

    private static void chat(String id, String name, Category c, String desc, String tokens, UnaryOperator<String> f) {
        try { MoreDiseases.rChat(id, name, c, false, desc, tokens, null, f); }
        catch (IllegalStateException e) { PandemicMod.LOGGER.warn("Болезнь {} уже есть, пропускаю", id); }
    }

    static void registerAll() {
        custom();
        hundred();
    }

    // ------------------------------------------------------------------ особые болезни
    private static void custom() {
        // Внешний вид
        Appearance.color(0xFF6050, "burn_1");
        Appearance.color(0xE04030, "burn_2");
        Appearance.color(0x403030, "burn_3");
        Appearance.color(0x181010, "burn_4");
        Appearance.mark("burn", "burn_1", "burn_2", "burn_3", "burn_4");
        Appearance.color(0xE02020, "infarction");
        Appearance.mark("sweat", "infarction");
        Appearance.color(0xF0C080, "obesity");
        Appearance.mark("bloated", "obesity", "kalstoma");
        Appearance.color(0x6B4020, "kalstoma");

        // Калстома: постоянно срёшь, вокруг появляются Маленькие какашки
        add("kalstoma", "Калстома",
                "Вы постоянно срёте, и вокруг вас появляются Маленькие какашки. Они очень недовольны.",
                S, false, 240, 420, p -> {
                    if (!Diseases.chance(p, 0.12)) return;
                    if (p.level().getEntitiesOfClass(Poop.class, p.getBoundingBox().inflate(10)).size() >= 5) return;
                    Poop s = PandemicMod.POOP.get().create(p.level(), EntitySpawnReason.MOB_SUMMONED);
                    if (s == null) return;
                    RandomSource r = p.getRandom();
                    double a = r.nextDouble() * Math.PI * 2;
                    s.snapTo(p.getX() + Math.cos(a) * 1.5, p.getY(), p.getZ() + Math.sin(a) * 1.5, r.nextFloat() * 360f, 0f);
                    s.setTarget(p);
                    p.level().addFreshEntity(s);
                    Diseases.sound(p, SoundEvents.SLIME_SQUISH, 1.0f, 0.6f);
                    Diseases.bar(p, "Опять... Вокруг вас новая какашка.");
                }, NONE, null, false);

        // Инфаркт миокарда: боль в сердце, тихо и навсегда забирает одно сердце, иногда даёт паралич
        add("infarction", "Инфаркт миокарда",
                "Резкая боль за грудиной. Тихо и навсегда забирает одно сердце, иногда приводит к параличу. Лечится только SCP-500.",
                Category.ANOMALY, false, 0, 0, p -> {
                    hp(p, "infarction_hp", -2);
                    if (Diseases.chance(p, 0.04)) {
                        Diseases.hurt(p, 1.0f);
                        Diseases.particles(p, ParticleTypes.DAMAGE_INDICATOR, 3);
                        Diseases.bar(p, "Колет в сердце...");
                    }
                    if (Diseases.chance(p, 0.002) && Diseases.get("paralysis") != null) {
                        DiseaseData.infect(p, Diseases.get("paralysis"), "после инфаркта", false);
                    }
                }, p -> {
                    AttributeInstance a = p.getAttribute(Attributes.MAX_HEALTH);
                    if (a != null) a.removeModifier(id("infarction_hp"));
                }, null, true);

        // Паралич: хроническая, лечит только SCP-500
        add("paralysis", "Паралич",
                "Тело почти не слушается: вы еле двигаетесь и роняете предметы. Лечится только SCP-500.",
                M, false, 0, 0, p -> {
                    mod(p, Attributes.MOVEMENT_SPEED, "paralysis_speed", -0.85, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    if (Diseases.chance(p, 0.03) && !p.getMainHandItem().isEmpty()) {
                        p.drop(false);
                        Diseases.bar(p, "Рука не слушается...");
                    }
                }, p -> unmod(p, Attributes.MOVEMENT_SPEED, "paralysis_speed"), null, true);

        // ДЦП: шанс 10% после возрождения, полный паралич
        add("cerebral_palsy", "Церебральный паралич (ДЦП)",
                "Игрок полностью теряет способность двигаться. Выдаётся с шансом 10% после возрождения. Лечится только SCP-500.",
                M, false, 0, 0, p -> {
                    mod(p, Attributes.MOVEMENT_SPEED, "cp_speed", -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    mod(p, Attributes.JUMP_STRENGTH, "cp_jump", -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                }, p -> {
                    unmod(p, Attributes.MOVEMENT_SPEED, "cp_speed");
                    unmod(p, Attributes.JUMP_STRENGTH, "cp_jump");
                }, null, true);

        // Ожирение: замедление навсегда, минус сердце навсегда, быстро голодаешь, растёт шанс инфаркта
        add("obesity", "Ожирение",
                "Вы слишком много ели. Навсегда замедляет, навсегда забирает сердце, вы быстро голодаете, а шанс инфаркта растёт. Лечится только SCP-500.",
                S, false, 0, 0, p -> {
                    mod(p, Attributes.MOVEMENT_SPEED, "obesity_speed", -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    hp(p, "obesity_hp", -2);
                    Diseases.effect(p, MobEffects.HUNGER, 2, 1);
                    if (Diseases.chance(p, 0.003) && Diseases.get("infarction") != null) {
                        DiseaseData.infect(p, Diseases.get("infarction"), "ожирение", false);
                    }
                }, p -> {
                    unmod(p, Attributes.MOVEMENT_SPEED, "obesity_speed");
                    AttributeInstance a = p.getAttribute(Attributes.MAX_HEALTH);
                    if (a != null) a.removeModifier(id("obesity_hp"));
                }, null, true);

        // Куру: от «обычной плоти»
        add("kuru", "Куру",
                "«Смеющаяся смерть»: вы дрожите и смеётесь без причины. Подхватывается, если съесть обычную плоть.",
                M, false, 900, 1500, RealDiseases.all(
                        RealDiseases.shove(0.08, 0.10),
                        RealDiseases.msg(0.04, "Хи-хи-хи... ха-ха-ха!", "Вы смеётесь без причины", "Руки трясутся..."),
                        RealDiseases.eff(0.02, MobEffects.SLOWNESS, 5, 0),
                        RealDiseases.dmg(0.01, 0.5f)),
                NONE, s -> s + " ...хи-хи-хи!", false);

        // Ожоги I-IV степени
        add("burn_1", "Ожог I степени", "Покраснение и жжение кожи. Лечится бинтом.", H, false, 120, 240,
                RealDiseases.all(RealDiseases.dmg(0.03, 0.5f), RealDiseases.fx(0.15, ParticleTypes.SMALL_FLAME, 1),
                        RealDiseases.msg(0.02, "Кожа горит")), NONE, null, false);
        add("burn_2", "Ожог II степени", "На коже волдыри, двигаться больно. Лечится бинтом.", H, false, 240, 420,
                RealDiseases.all(RealDiseases.dmg(0.04, 1.0f), RealDiseases.eff(0.04, MobEffects.SLOWNESS, 4, 0),
                        RealDiseases.msg(0.02, "Волдыри лопаются")), NONE, null, false);
        add("burn_3", "Ожог III степени", "Кожа обуглена. Сильная боль и слабость. Лечится бинтом.", H, false, 420, 720,
                RealDiseases.all(RealDiseases.dmg(0.05, 1.0f), RealDiseases.always(MobEffects.SLOWNESS, 0),
                        RealDiseases.eff(0.04, MobEffects.WEAKNESS, 5, 0), RealDiseases.fx(0.15, ParticleTypes.SMOKE, 2)),
                NONE, null, false);
        add("burn_4", "Ожог IV степени", "Огонь дошёл до кости. Мучительная боль, слабость, вы роняете вещи. Лечится бинтом.", H, false, 600, 900,
                RealDiseases.all(RealDiseases.dmg(0.06, 2.0f), RealDiseases.always(MobEffects.SLOWNESS, 1),
                        RealDiseases.always(MobEffects.WEAKNESS, 1), RealDiseases.eff(0.04, MobEffects.MINING_FATIGUE, 5, 0),
                        RealDiseases.dropHand(0.01, "Руки не держат предмет"), RealDiseases.fx(0.2, ParticleTypes.SMOKE, 3)),
                NONE, null, false);
    }

    // ------------------------------------------------------------------ ещё 100 болезней
    private static void hundred() {
        r("bunyamwera", "Лихорадка Буньямвера", V, true, "Редкая африканская лихорадка от комаров. Жар и ломота.", "fever weak", null);
        r("oropouche", "Лихорадка Оропуш", V, true, "Её называют ленивцевой лихорадкой, и вы стали таким же медлительным.", "fever slow", "Хочется повисеть на ветке");
        r("mayaro", "Лихорадка Майаро", V, true, "Лихорадка джунглей: суставы болят, как после марафона.", "fever slow weak", "Суставы ноют");
        r("sindbis", "Вирус Синдбис", V, true, "Сыпь и боль в суставах, зато название как у морского капитана.", "spots slow", "Йо-хо... ох, суставы");
        r("hendra", "Вирус Хендра", V, true, "Приходит от летучих мышей через лошадей. Кашель и жар.", "fever cough", null);
        r("junin", "Лихорадка Хунин", V, true, "Аргентинская геморрагическая лихорадка от грызунов.", "fever dmg weak", null);
        r("machupo", "Лихорадка Мачупо", V, true, "Боливийская лихорадка. Названа в честь реки.", "fever dmg vomit", null);
        r("semliki", "Лихорадка леса Семлики", V, true, "Африканский лесной вирус. Жар и головная боль.", "fever dark", null);
        r("usutu", "Вирус Усуту", V, true, "Птичий вирус, который иногда перепрыгивает на людей.", "fever bird:sneeze", null);
        r("powassan", "Вирус Повассан", V, true, "Клещевой вирус из Северной Америки. Голова как ватная.", "fever dark slow", null);
        r("borna", "Борнавирусная болезнь", V, false, "Вирус, который, по слухам, портит настроение.", "angry weak", "Всё раздражает");
        r("orf", "Контагиозная эктима (орф)", V, true, "Бородавчатые язвы после контакта с овцами.", "spots itch", "Не гладьте незнакомых овец");
        r("toscana", "Тосканская лихорадка", V, true, "Подарок от москитов Средиземноморья. Клонит в сон.", "fever sleep", null);
        r("lcmv", "Лимфоцитарный хориоменингит", V, true, "Приходит от домашних мышей. Жар и боль в голове.", "fever dark nausea", null);
        r("chandipura", "Вирус Чандипура", V, true, "Индийский вирус, быстрый и неприятный.", "fever vomit faint", null);
        r("bejel", "Бейджель", B, true, "Эндемический сифилис пустыни: передаётся через общую посуду.", "spots itch", null);
        r("yaws", "Фрамбезия", B, true, "Тропическая бактерия: язвы похожи на малину.", "spots itch dmg", null);
        r("pinta", "Пинта", B, true, "Цветные пятна на коже: синие, красные, белые.", "spots", null);
        r("buruli_ulcer", "Язва Бурули", B, false, "Безболезненная язва, которая растёт и растёт.", "dmg spots slow", null);
        r("rhinoscleroma", "Риносклерома", B, false, "Нос твердеет, как камень.", "drip sneeze", null);
        r("donovanosis", "Донованоз", B, true, "Тропическая язвенная инфекция.", "spots dmg", null);
        r("chancroid", "Мягкий шанкр", B, true, "Болезненные язвы и сердитый врач.", "dmg angry", null);
        r("scrub_typhus", "Лихорадка цуцугамуси", B, true, "Личинки клещиков подарили лихорадку и пятна.", "fever spots weak", null);
        r("trench_fever", "Окопная лихорадка", B, true, "Вшивая лихорадка солдат Первой мировой.", "fever itch shove", null);
        r("pasteurellosis", "Пастереллёз", B, false, "Кошка или собака укусила, и рука распухла.", "dmg drop", null);
        r("ehrlichiosis", "Эрлихиоз", B, true, "Клещевая бактерия: жар и слабость.", "fever weak", null);
        r("anaplasmosis", "Анаплазмоз", B, true, "Ещё одна клещевая инфекция со смешным названием.", "fever chill", null);
        r("mycobacteriosis", "Микобактериоз", B, true, "Родня туберкулёза, но попроще.", "cough weak", null);
        r("tropical_ulcer", "Тропическая язва", B, false, "Язва, которая не заживает во влажном климате.", "dmg slow", null);
        r("noma", "Нома", B, false, "Тяжёлая бактериальная инфекция рта и лица.", "dmg weak", null);
        r("sporotrichosis", "Споротрихоз", B, false, "Болезнь садовников: укололся розой и получил грибок.", "spots dmg", "Опять эти розы");
        r("cryptococcosis", "Криптококкоз", B, false, "Грибок из птичьего помёта.", "cough fever", null);
        r("mucormycosis", "Мукормикоз", B, false, "Чёрная плесень, которая не любит иммунитет.", "spots dark", null);
        r("blastomycosis", "Бластомикоз", B, false, "Грибок из гнилого дерева.", "cough sweat", null);
        r("coccidioidomycosis", "Кокцидиоидомикоз", B, false, "Долинная лихорадка от пыли пустыни.", "cough fever sun:weak", null);
        r("mycetoma", "Мицетома", B, false, "Грибковая опухоль стопы.", "slow dmg", null);
        r("babesiosis", "Бабезиоз", B, false, "Малярия клещей: анемия и жар.", "fever weak faint", null);
        r("loiasis", "Лоаоз", S, false, "Червь ползает под кожей и иногда выглядывает из глаза.", "itch blind", "Что-то мелькнуло в глазу");
        r("trichuriasis", "Трихоцефалёз", S, false, "Власоглав поселился в кишечнике.", "nausea food", null);
        r("strongyloidiasis", "Стронгилоидоз", S, false, "Червь, который может жить в вас десятилетиями.", "itch hunger", null);
        r("fasciolosis", "Фасциолёз", S, false, "Печёночная двуустка из салата с водяным крессом.", "nausea weak", null);
        r("hookworm", "Анкилостомидоз", S, false, "Крючковатый червь: слабость и бледность.", "weak faint food", null);
        r("anisakiasis", "Анизакидоз", S, false, "Червь из сырой рыбы. Суши бывают опасными.", "nausea dmg", null);
        r("cysticercosis", "Цистицеркоз", S, false, "Личинки свиного цепня поселились в мышцах.", "dmg slow", null);
        r("brain_amoeba", "Амёбный менингоэнцефалит", A, false, "«Мозгоед» из тёплых озёр. Не ныряйте с открытым носом.", "dark nausea swim:dmg", null);
        r("acanthamoeba", "Акантамёбный кератит", B, false, "Амёба в линзах: глаза болят и слезятся.", "blind itch", null);
        r("tungiasis", "Тунгиаз", B, false, "Песчаная блошка поселилась в пальце ноги.", "itch walk:dmg", null);
        r("larva_migrans", "Ползучая сыпь", B, false, "Личинки ползают под кожей, рисуя узоры.", "spots itch", null);
        r("hemochromatosis", "Гемохроматоз", S, false, "Железо копится в организме, вы почти блестите.", "weak fatigue", null);
        r("wilson_disease", "Болезнь Вильсона", S, false, "Медь не выводится, а руки дрожат.", "tremor weak", null);
        r("phenylketonuria", "Фенилкетонурия", S, false, "Нельзя белки с фенилаланином: никакой курицы.", "nausea food", null);
        r("gaucher", "Болезнь Гоше", S, false, "Ферментов не хватает, силы на нуле.", "weak fatigue", null);
        r("short_bowel", "Синдром короткой кишки", S, false, "Еда проходит слишком быстро, вы всегда голодны.", "hunger hunger", null);
        r("dumping_syndrome", "Демпинг-синдром", S, false, "После еды резко становится плохо.", "nausea faint sweat", null);
        r("achalasia", "Ахалазия кардии", S, false, "Еда застревает в пищеводе.", "vomit dmg", null);
        r("zollinger_ellison", "Синдром Золлингера — Эллисона", S, false, "Желудок производит слишком много кислоты.", "flame dmg", null);
        r("whipple", "Болезнь Уиппла", S, false, "Редкая кишечная инфекция с больными суставами.", "hunger slow", null);
        r("hirschsprung", "Болезнь Гиршпрунга", S, false, "Кишечник ленится.", "gas slow", null);
        r("cyclic_vomiting", "Синдром циклической рвоты", S, false, "Приступы по расписанию.", "vomit vomit", null);
        r("pica", "Пика", S, false, "Тянет есть мел, землю и уголь.", "hunger", "Хочется съесть землю|Какой аппетитный уголь");
        r("rumination", "Руминация", S, false, "Вы пережёвываете еду по второму разу.", "burp hunger", null);
        chat("pseudologia", "Псевдология", M, "Вы выдумываете небылицы.", "notes", s -> s + " (но это неточно)");
        r("trichotillomania", "Трихотилломания", M, false, "Тянет выдёргивать волосы.", "dmg itch", null);
        r("kleptomania", "Клептомания", M, false, "Руки тянутся к чужому, и всё валится из карманов.", "drop", "Это не моё... но в карман положу");
        r("pyromania", "Пиромания", M, false, "Вы любите смотреть на огонь.", "flame smoke", "Какой красивый огонёк");
        r("lycanthropy", "Клиническая ликантропия", M, false, "Вы уверены, что вы оборотень.", "night:angry night:speed", "Ауууу!");
        r("othello_syndrome", "Синдром Отелло", M, false, "Вы ревнуете всех ко всем.", "angry", "Куда это он смотрит?");
        r("diogenes_syndrome", "Синдром Диогена", M, false, "Хочется собирать мусор, но вещи в хотбаре путаются.", "shuffle", "Надо всё сохранить");
        r("munchausen", "Синдром Мюнхгаузена", M, false, "Вы выдумываете себе болезни.", "sweat", "У меня точно всё сразу|Доктор, я умираю");
        r("couvade", "Кувада", M, false, "У вас симптомы, которых быть не должно.", "nausea hunger", null);
        r("hikikomori", "Хикикомори", M, false, "Не хочется выходить из дома днём.", "day:slow", "На улицу? Нет, спасибо");
        r("bibliomania", "Библиомания", M, false, "Вы собираете книги и читаете в самый неподходящий момент.", "notes", "Ещё одну книжку...");
        r("ablutomania", "Аблутомания", M, false, "Вы моете руки каждые пять минут.", "drip", "Надо ещё раз помыть руки");
        r("oniomania", "Ониомания", M, false, "Тянет что-нибудь купить, а изумрудов нет.", "heart", "Нужны изумруды!");
        r("arithmomania", "Арифмомания", M, false, "Вы считаете всё подряд.", "notes", "Раз, два, три... Сбился");
        chat("graphomania", "Графомания", M, "Вы пишете бесконечно, и чат превращается в эссе.", "notes", s -> s + "... и вот ещё пять страниц мыслей по этому поводу.");
        r("ondine_curse", "Проклятие Ундины", A, false, "Дыхание забывается во сне.", "air sleep", null);
        r("ehlers_danlos", "Синдром Элерса — Данло", A, false, "Резиновая кожа и гибкие суставы.", "jump slowfall", null);
        r("marfan", "Синдром Марфана", A, false, "Вы выше и тоньше остальных.", "big", null);
        r("laron", "Синдром Ларона", A, false, "Вы стали маленьким.", "small", null);
        r("proteus_syndrome", "Синдром Протея", A, false, "Части тела растут как хотят.", "slow big", null);
        r("hyperekplexia", "Гиперэкплексия", A, false, "Вы вздрагиваете от любого звука.", "shove", "Ой! Что это было?!");
        r("porphyria", "Порфирия", A, false, "Свет жжёт кожу, зато ночью вы бодры. Вампирская болезнь.", "sun:dmg2 night:speed", null);
        r("xeroderma", "Пигментная ксеродерма", A, false, "Дети луны не переносят солнце.", "sun:dmg2 sun:fire", "Солнце жжётся!");
        r("familial_insomnia", "Фатальная семейная бессонница", A, false, "Вы не можете уснуть.", "weak dark", null);
        r("malignant_hyperthermia", "Злокачественная гипертермия", A, false, "Организм перегревается без причины.", "fire sweat", null);
        r("cutis_laxa", "Вялая кожа", A, false, "Кожа свисает складками и тормозит падение.", "slowfall", null);
        r("diabetes_insipidus", "Несахарный диабет", A, false, "Жажда нестерпимая.", "drip hunger", null);
        r("pheochromocytoma", "Феохромоцитома", P, false, "Опухоль выбрасывает адреналин, давление скачет.", "tremor sweat", null);
        r("takotsubo", "Синдром разбитого сердца", P, false, "Сердце болит от переживаний.", "heart dmg", null);
        r("wpw_syndrome", "Синдром WPW", P, false, "Лишний путь в сердце: пульс срывается.", "faint sweat", null);
        r("long_qt", "Синдром удлинённого QT", P, false, "Сердце иногда спотыкается.", "faint dmg", null);
        r("pericarditis", "Перикардит", P, false, "Воспаление сумки сердца.", "dmg sweat", null);
        r("myocarditis", "Миокардит", P, false, "Сердечная мышца воспалена.", "dmg weak sweat", null);
        r("pilonidal_cyst", "Копчиковая киста", H, false, "Киста внизу спины: сидеть невозможно.", "dmg slow", null);
        r("diverticulitis", "Дивертикулит", H, false, "Воспалились мешочки кишечника.", "dmg nausea", null);
        r("cholesteatoma", "Холестеатома", H, false, "Разрастающаяся киста уха.", "sound dmg", null);
        r("carpal_tunnel", "Туннельный синдром", H, false, "Руки онемели от безостановочной работы.", "drop tremor", null);
        r("trigger_finger", "Щёлкающий палец", H, false, "Палец заедает на изгибе.", "drop", null);
        r("mallory_weiss", "Синдром Меллори — Вейсса", S, false, "Разрыв пищевода от слишком сильной рвоты.", "vomit dmg", null);
    }
}
