package ru.pandemic.disease;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import ru.pandemic.Config;
import ru.pandemic.PandemicMod;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Все болезни мода. Чтобы добавить новую — допиши ещё один register(...).
 */
public final class Diseases {
    private static final Map<String, Disease> BY_ID = new LinkedHashMap<>();

    private static final Identifier SHRINK_ID = Identifier.fromNamespaceAndPath(PandemicMod.MODID, "shrinking");
    private static final Identifier GIANT_ID = Identifier.fromNamespaceAndPath(PandemicMod.MODID, "gigantism");

    private static final Consumer<ServerPlayer> NOTHING = p -> {};

    private Diseases() {}

    public static List<Disease> all() {
        return List.copyOf(BY_ID.values());
    }

    public static Disease get(String id) {
        return BY_ID.get(id);
    }

    /** Случайная обычная (не хроническая) болезнь. */
    public static Disease random(RandomSource r) {
        List<Disease> list = all().stream().filter(d -> !d.permanent()).toList();
        return list.get(r.nextInt(list.size()));
    }

    public static Disease randomOf(RandomSource r, Category category) {
        List<Disease> list = all().stream().filter(d -> d.category() == category && !d.permanent()).toList();
        return list.get(r.nextInt(list.size()));
    }

    public static Disease randomPermanent(RandomSource r) {
        List<Disease> list = all().stream().filter(d -> d.permanent() && !d.id().startsWith("cancer_")).toList();
        return list.get(r.nextInt(list.size()));
    }

    /** Случайная НЕ хроническая болезнь (для энциклопедии, шприца и т.п.). */
    public static Disease randomTemporary(RandomSource r) {
        List<Disease> list = all().stream().filter(d -> !d.permanent()).toList();
        return list.get(r.nextInt(list.size()));
    }

    public static Disease randomContagious(RandomSource r) {
        List<Disease> list = all().stream().filter(d -> d.contagious() && !d.permanent()).toList();
        return list.get(r.nextInt(list.size()));
    }

    private static void register(String id, String name, Category cat, boolean contagious, int minSec, int maxSec,
                                 String description, Consumer<ServerPlayer> symptom) {
        register(id, name, cat, contagious, minSec, maxSec, description, symptom, NOTHING, null);
    }

    private static void register(String id, String name, Category cat, boolean contagious, int minSec, int maxSec,
                                 String description, Consumer<ServerPlayer> symptom, Consumer<ServerPlayer> onEnd,
                                 UnaryOperator<String> chat) {
        BY_ID.put(id, new Disease(id, name, description, cat, contagious, minSec, maxSec, symptom, onEnd, chat, false));
    }

    /** Добавить готовую болезнь (используется в RealDiseases). */
    static void add(Disease d) {
        if (BY_ID.containsKey(d.id())) throw new IllegalStateException("Болезнь уже есть: " + d.id());
        BY_ID.put(d.id(), d);
    }

    // ------------------------------------------------------------------
    //  СПИСОК БОЛЕЗНЕЙ
    // ------------------------------------------------------------------
    static {
        // ================= ВИРУСЫ (лечит куриный бульон) =================
        register("sneezles", "Чихотка", Category.VIRUS, true, 120, 300,
                "Неудержимое чихание. Каждый чих отбрасывает больного назад с силой маленького взрыва. Окружающие, как правило, заражаются.",
                p -> { if (chance(p, 0.12)) sneeze(p, 0.9); });

        register("hiccups", "Икотка", Category.VIRUS, true, 90, 240,
                "Икота такой силы, что больного подбрасывает в воздух. Ик!",
                p -> {
                    if (chance(p, 0.15)) {
                        push(p, 0, 0.55, 0);
                        sound(p, SoundEvents.PLAYER_BURP, 1.0f, 1.8f);
                        bar(p, "Ик!");
                    }
                });

        register("goat_cough", "Козлиный кашель", Category.VIRUS, true, 120, 300,
                "Больной кашляет криком кричащей козы.",
                p -> {
                    if (chance(p, 0.10)) {
                        sound(p, SoundEvents.GOAT_SCREAMING_AMBIENT, 1.5f, 1.0f);
                        particles(p, ParticleTypes.POOF, 6);
                        bar(p, "*кашляет как коза*");
                    }
                });

        register("common_cold", "Простуда", Category.VIRUS, true, 180, 420,
                "Самая обычная простуда. Слабость, сопли, жалость к себе.",
                p -> {
                    effect(p, MobEffects.WEAKNESS, 3, 0);
                    if (chance(p, 0.08)) {
                        particles(p, ParticleTypes.SNEEZE, 5);
                        bar(p, "*шмыгает носом*");
                    }
                    if (chance(p, 0.03)) effect(p, MobEffects.SLOWNESS, 5, 0);
                });

        register("rabies", "Бешенство (лёгкое)", Category.VIRUS, true, 150, 300,
                "Больной рычит, бьёт сильнее обычного и через слово говорит «ГАВ».",
                p -> {
                    effect(p, MobEffects.STRENGTH, 3, 0);
                    if (chance(p, 0.08)) soundHolder(p, SoundEvents.WOLF_GROWL_BABY, 1.2f, 0.7f);
                },
                NOTHING,
                s -> s + " ГАВ! ГАВ!");

        register("glowitis", "Светлячковая болезнь", Category.VIRUS, true, 120, 300,
                "Больной светится сквозь стены. Прятаться бесполезно — вас видят все.",
                p -> {
                    effect(p, MobEffects.GLOWING, 3, 0);
                    if (chance(p, 0.3)) particles(p, ParticleTypes.GLOW, 4);
                });

        register("chicken_pox", "Куриная оспа", Category.VIRUS, true, 120, 300,
                "Не путать с ветрянкой. Больной кудахчет и откладывает яйца. Да, буквально.",
                p -> {
                    if (chance(p, 0.06)) {
                        drop(p, new ItemStack(Items.EGG));
                        sound(p, SoundEvents.CHICKEN_EGG, 1.0f, 1.0f);
                        bar(p, "Ко-ко-ко! Вы снесли яйцо.");
                    }
                    if (chance(p, 0.2)) particles(p, ParticleTypes.WHITE_ASH, 6);
                });

        register("dragon_flu", "Драконий грипп", Category.VIRUS, true, 90, 200,
                "Огненный чих. Всё, что перед больным, загорается. Не чихайте на друзей.",
                p -> { if (chance(p, 0.08)) fireSneeze(p); });

        register("allergy", "Аллергия на траву", Category.VIRUS, false, 180, 400,
                "Стоит наступить на траву — и начинается чих. Совет: живите в пустыне.",
                p -> {
                    BlockState below = p.level().getBlockState(p.blockPosition().below());
                    if ((below.is(Blocks.GRASS_BLOCK) || below.is(BlockTags.FLOWERS)) && chance(p, 0.25)) sneeze(p, 0.5);
                });

        // ================= БАКТЕРИИ (лечит антибиотик) =================
        register("rat_fever", "Крысиная лихорадка", Category.BACTERIA, true, 120, 300,
                "Передаётся чумными крысами. Слабость, медлительность, озноб и желание грызть сыр.",
                p -> {
                    effect(p, MobEffects.SLOWNESS, 3, 0);
                    effect(p, MobEffects.WEAKNESS, 3, 0);
                    if (chance(p, 0.05)) {
                        hurt(p, 1.0f);
                        bar(p, "Вас знобит...");
                    }
                });

        register("mold", "Плесенелёз", Category.BACTERIA, false, 120, 300,
                "На больном растут грибы. В тёмных местах грибы прорастают и вокруг него.",
                p -> {
                    if (chance(p, 0.4)) particles(p, ParticleTypes.MYCELIUM, 8);
                    if (chance(p, 0.05)) growMushroom(p);
                    effect(p, MobEffects.HUNGER, 2, 0);
                });

        register("itch", "Чесотка", Category.BACTERIA, true, 90, 240,
                "Чешется ВСЁ. Иногда так сильно, что больной расчёсывает себе полсердечка.",
                p -> {
                    if (chance(p, 0.10)) {
                        hurt(p, 0.5f);
                        particles(p, ParticleTypes.CRIT, 6);
                        bar(p, "ЧЕШЕТСЯ! ЧЕШЕТСЯ!!!");
                    }
                });

        register("zombification", "Зомбификация", Category.BACTERIA, true, 120, 300,
                "Больной рычит как зомби, голоден и начинает дымиться на солнце.",
                p -> {
                    effect(p, MobEffects.HUNGER, 3, 0);
                    if (chance(p, 0.08)) sound(p, SoundEvents.ZOMBIE_AMBIENT, 1.0f, 1.0f);
                    if (p.level().isBrightOutside() && p.level().canSeeSky(p.blockPosition()) && chance(p, 0.10)) {
                        p.setRemainingFireTicks(40);
                        bar(p, "Солнце... жжётся!");
                    }
                },
                NOTHING,
                s -> s + " ...ммозгии...");

        register("slime_flu", "Слизнячий насморк", Category.BACTERIA, false, 120, 240,
                "Из носа течёт слизь. Буквально слизь. Её даже можно собрать.",
                p -> {
                    effect(p, MobEffects.JUMP_BOOST, 3, 1);
                    effect(p, MobEffects.SLOWNESS, 3, 0);
                    if (chance(p, 0.05)) {
                        drop(p, new ItemStack(Items.SLIME_BALL));
                        sound(p, SoundEvents.SLIME_SQUISH, 1.0f, 1.0f);
                    }
                    if (chance(p, 0.3)) particles(p, ParticleTypes.ITEM_SLIME, 4);
                });

        // ================= ЖЕЛУДОК (лечит активированный уголь) =================
        register("food_poisoning", "Пищевое отравление", Category.STOMACH, false, 60, 180,
                "Не надо было есть ту курицу. Тошнота и голод.",
                p -> {
                    effect(p, MobEffects.HUNGER, 3, 1);
                    if (chance(p, 0.08)) effect(p, MobEffects.NAUSEA, 6, 0);
                });

        register("turbo_gas", "Турбо-метеоризм", Category.STOMACH, true, 90, 200,
                "Мощные газовые выбросы. Подбрасывают больного вверх и вызывают тошноту у всех вокруг.",
                p -> { if (chance(p, 0.08)) gasAttack(p); });

        register("bottomless", "Бездонный желудок", Category.STOMACH, false, 120, 300,
                "Больной хочет есть. Всегда. Сразу после еды тоже.",
                p -> effect(p, MobEffects.HUNGER, 3, 2));

        register("rainbow_vomit", "Радужная тошнота", Category.STOMACH, false, 90, 200,
                "Больного тошнит красками. Зато бесплатные красители!",
                p -> {
                    if (chance(p, 0.07)) {
                        List<Item> dyes = Items.DYE.asList();
                        drop(p, new ItemStack(dyes.get(p.getRandom().nextInt(dyes.size()))));
                        effect(p, MobEffects.NAUSEA, 4, 0);
                        sound(p, SoundEvents.PLAYER_BURP, 1.0f, 0.5f);
                        bar(p, "Бее... радуга!");
                    }
                });

        register("seasick", "Морская болезнь", Category.STOMACH, false, 180, 400,
                "Укачивает в воде и в лодках.",
                p -> {
                    if ((p.isInWater() || p.isPassenger()) && chance(p, 0.3)) effect(p, MobEffects.NAUSEA, 8, 0);
                });

        // ================= МОЗГ (лечит шапочка из фольги) =================
        register("moo", "Коровий синдром", Category.MIND, true, 120, 300,
                "Больной уверен, что он корова. Все его сообщения в чате превращаются в мычание.",
                p -> { if (chance(p, 0.05)) bar(p, "Вам хочется пожевать траву."); },
                NOTHING,
                s -> moo(s));

        register("capslock", "Капслокит", Category.MIND, true, 120, 300,
                "Больной НЕ МОЖЕТ ГОВОРИТЬ ТИХО!!! ВСЕ СООБЩЕНИЯ ЗАГЛАВНЫМИ!!!",
                NOTHING, NOTHING,
                s -> s.toUpperCase(Locale.ROOT) + "!!!");

        register("reverse_speech", "Задомнаперёдит", Category.MIND, true, 120, 300,
                "Больной говорит задом наперёд. тедепанмодаЗ.",
                NOTHING, NOTHING,
                s -> new StringBuilder(s).reverse().toString());

        register("meow", "Мяучелла", Category.MIND, true, 120, 300,
                "После каждого слова больной говорит «мяу». Мяу.",
                p -> { if (chance(p, 0.06)) soundHolder(p, SoundEvents.CAT_AMBIENT_BABY, 1.0f, 1.0f); },
                NOTHING,
                s -> String.join(" мяу ", s.split(" ")) + " мяу~");

        register("pirate", "Пиратская лихорадка", Category.MIND, true, 120, 300,
                "Больной считает себя пиратом и требует ром.",
                p -> { if (chance(p, 0.04)) bar(p, "Где мой ром?!"); },
                NOTHING,
                s -> "Йо-хо-хо! " + s + ", тысяча чертей!");

        register("creeperphobia", "Криперофобия", Category.MIND, false, 120, 300,
                "Больному постоянно слышится шипение крипера за спиной. Самое страшное — иногда это правда.",
                p -> {
                    if (chance(p, 0.05)) {
                        privateSound(p, SoundEvents.CREEPER_PRIMED, p.position().add(p.getLookAngle().scale(-2)));
                        Ringing.start(p, SoundEvents.CREEPER_PRIMED, 1.0f, 40, 10, 2);
                        bar(p, "Ссссс...");
                    }
                });

        register("dance_plague", "Танцевальная чума", Category.MIND, true, 90, 200,
                "Как в 1518 году: больной не может перестать танцевать.",
                p -> {
                    if (chance(p, 0.25)) {
                        RandomSource r = p.getRandom();
                        push(p, (r.nextDouble() - 0.5) * 0.6, 0.25, (r.nextDouble() - 0.5) * 0.6);
                        particles(p, ParticleTypes.NOTE, 3);
                        soundHolder(p, SoundEvents.NOTE_BLOCK_HARP, 1.0f, 0.5f + r.nextFloat());
                    }
                });

        register("sclerosis", "Склероз", Category.MIND, false, 120, 300,
                "Больной постоянно забывает, где что лежит. Предметы в хотбаре перемешиваются.",
                p -> {
                    if (chance(p, 0.04)) {
                        shuffleHotbar(p);
                        bar(p, "Эээ... а где мой меч?");
                    }
                },
                NOTHING,
                s -> s + " ...эээ, о чём это я?");

        register("butterfingers", "Дырявые руки", Category.MIND, false, 90, 200,
                "Всё валится из рук. Особенно алмазная кирка над лавой.",
                p -> {
                    if (chance(p, 0.04) && !p.getMainHandItem().isEmpty()) {
                        p.drop(false);
                        bar(p, "Упс! Уронили.");
                    }
                });

        register("sleepy", "Спячка", Category.MIND, false, 120, 300,
                "Больной засыпает на ходу. Хррр...",
                p -> {
                    if (chance(p, 0.05)) {
                        effect(p, MobEffects.BLINDNESS, 3, 0);
                        effect(p, MobEffects.SLOWNESS, 3, 3);
                        bar(p, "Хррр... хррр...");
                    }
                });

        // ================= АНОМАЛИИ (лечит аномальный антидот) =================
        register("shrinking", "Синдром Лилипута", Category.ANOMALY, false, 120, 300,
                "Больной уменьшается в два раза. Удобно лазить в норы.",
                p -> scale(p, SHRINK_ID, -0.5),
                p -> unscale(p, SHRINK_ID),
                null);

        register("gigantism", "Гигантизм", Category.ANOMALY, false, 120, 300,
                "Больной становится огромным. Прямо как Лана Дель Рей.",
                p -> scale(p, GIANT_ID, 0.7),
                p -> unscale(p, GIANT_ID),
                null);

        register("levitosis", "Левитоз", Category.ANOMALY, false, 90, 200,
                "Больного периодически уносит вверх. Держитесь за потолок.",
                p -> { if (chance(p, 0.06)) effect(p, MobEffects.LEVITATION, 2, 1); });

        register("teleportitis", "Телепортит", Category.ANOMALY, false, 90, 200,
                "Больного случайно телепортирует на несколько блоков. Как хорус, только без хоруса.",
                p -> { if (chance(p, 0.05)) teleport(p); });

        register("magnetism", "Магнетизм", Category.ANOMALY, false, 120, 240,
                "К больному притягиваются все предметы вокруг. Полезная болезнь? Нет, просто странная.",
                p -> magnet(p));

        register("static", "Статичка", Category.ANOMALY, true, 90, 200,
                "Больной бьёт током всех, кто рядом. И себя тоже немного.",
                p -> { if (chance(p, 0.08)) shock(p); });

        register("bunny_fever", "Заячья лихорадка", Category.ANOMALY, false, 90, 200,
                "Больной прыгает как заяц и не может остановиться.",
                p -> {
                    effect(p, MobEffects.JUMP_BOOST, 3, 3);
                    effect(p, MobEffects.SPEED, 3, 1);
                    if (p.onGround() && chance(p, 0.5)) push(p, 0, 0.5, 0);
                });

        register("see_through_pox", "Прозрачная оспа", Category.ANOMALY, true, 90, 200,
                "Больной периодически становится невидимым. Броня — нет.",
                p -> { if (chance(p, 0.10)) effect(p, MobEffects.INVISIBILITY, 4, 0); });

        register("frost_flu", "Ледяная простуда", Category.ANOMALY, true, 90, 200,
                "Больной замерзает даже в пустыне. Из носа сыплются снежки.",
                p -> {
                    p.setTicksFrozen(Math.min(p.getTicksFrozen() + 12, p.getTicksRequiredToFreeze() + 20));
                    if (chance(p, 0.3)) particles(p, ParticleTypes.SNOWFLAKE, 6);
                    if (chance(p, 0.04)) drop(p, new ItemStack(Items.SNOWBALL));
                });

        register("musical", "Музыкальная болезнь", Category.ANOMALY, false, 90, 200,
                "Внутри больного играет нотный блок. Громко. Постоянно.",
                p -> {
                    if (chance(p, 0.5)) {
                        soundHolder(p, p.getRandom().nextBoolean() ? SoundEvents.NOTE_BLOCK_PLING : SoundEvents.NOTE_BLOCK_BASS,
                                1.0f, 0.5f + p.getRandom().nextFloat() * 1.5f);
                        particles(p, ParticleTypes.NOTE, 1);
                    }
                });

    // ================= СПЛИТ ПЕРСОНАЛИТИ (случайное заражение 30% — лечит только SCP-500) =================
    register("split_personality", "Раздвоение личности", Category.ANOMALY, false, 0, 0,
            "ВАШ МОЗГ РАЗДЕЛЕН НА ДВЕ ЛИЧНОСТИ! ПЕРВАЯ ХОЧЕТ СПАТЬ, ВТОРАЯ — БИТЬ КОГДА-НИБУДЬ Кого-ЛИБО. ШАНС ЗАРАЗИТЬСЯ СЛУЧАЙНО: 30%. ЛЕЧИТСЯ ТОЛЬКО SCP-500.",
            p -> {
                int tick = p.tickCount;
                
                // Эффект потери контроля — замедление взаимодействия каждые ~10 секунд
                if ((tick % 20) == 0 && !p.isSpectator()) {
                    // Добавляем эффект СЛАБОСТИ как маркер "неконтролируемого состояния"
                    effect(p, net.minecraft.world.effect.MobEffects.WEAKNESS, 3, 5);
                    
                    ServerLevel level = p.level();
                    if (level instanceof ServerLevel ls) {
                        // Найти случайную цель в радиусе 9 блоков вокруг больного
                        Vec3 center = p.position().add(0, 1.6, 0);
                        net.minecraft.world.phys.AABB searchAABB = new net.minecraft.world.phys.AABB(center, center).inflate(9);
                        
                        // Получаем всех живых сущностей в области поиска
                        java.util.List<net.minecraft.world.entity.Entity> entitiesList = ls.getEntities(e -> !e.isSpectator(), searchAABB, s -> true);
                        
                        if (!entitiesList.isEmpty()) {
                            net.minecraft.world.entity.Entity target = entitiesList.get(p.getRandom().nextInt(entitiesList.size()));
                            
                            // Атакуем только если это другой игрок или моб (не вражеский моб, но можно бить зомби)
                            if (target instanceof net.minecraft.world.entity.player.Player other) {
                                bar(other, "Вас атакует альтер-эго пациента!");
                                
                                // Наносим урон в диапазоне 2.0 - 6.0 в зависимости от здоровья
                                float damage = Math.min(2.0f + (p.getHealth() - p.getMaxHealth()) / 10, 6.0f);
                                
                                // Создаём источник магического урона и наносим его
                                net.minecraft.world.damaging.DamageSource source = target.damageSources().magic();
                                if (!target.hasCustomNameComponent()) {
                                    target.setCustomName(Component.literal("Альтер-Эго").withStyle(net.minecraft.ChatFormatting.RED));
                                }
                                target.hurt(source, damage);
                                
                                bar(p, String.format("Атака на %s! Урон: %.1f", target.getName().getString(), damage));
                            } else if (target instanceof net.minecraft.world.entity.LivingEntity mob) {
                                // Можно бить и мобов, но с меньшим урором
                                float mobDamage = Math.min(1.5f + (p.getHealth() - p.getMaxHealth()) / 20, 4.0f);
                                target.hurt(target.damageSources().magic(), mobDamage);
                            }
                        }
                    }
                } else {
                    // Каждую секунду выводит сообщение
                    bar(p, "АЛЬТЕР-ЕГО ИЩЕТ КУДА БЫ ПОЙТИ...");
                }
            },
            // Выздоровление — вызывается через инъекцию из SCP-500 или когда болезнь «заканчивается» (но она вечная)
            p -> {
                cureSplitPersonality(p);
                bar(p, "✨ АЛЬТЕР-ЕГО УШЛЁТ! ВЫ ВЕРНУЛИСЬ К СЕБЕ!");
            }, null, true);

    // ================= БОЛЕЗНИ ИЗ РЕАЛЬНОЙ ЖИЗНИ =================
        RealDiseases.registerAll();
    }

    // ------------------------------------------------------------------
    //  Помощники для симптомов
    // ------------------------------------------------------------------
    static boolean chance(ServerPlayer p, double c) {
        return p.getRandom().nextDouble() < c * Config.symptomFrequency;
    }

    public static void bar(ServerPlayer p, String text) {
        p.sendOverlayMessage(Component.literal(text));
    }

    static void effect(ServerPlayer p, Holder<MobEffect> effect, int seconds, int amp) {
        p.addEffect(new MobEffectInstance(effect, seconds * 20 + 10, amp, true, false));
    }

    static void particles(ServerPlayer p, ParticleOptions type, int count) {
        p.level().sendParticles(type, p.getX(), p.getEyeY(), p.getZ(), count, 0.3, 0.3, 0.3, 0.02);
    }

    static void sound(ServerPlayer p, SoundEvent sound, float vol, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, vol, pitch);
    }

    static void soundHolder(ServerPlayer p, Holder<SoundEvent> sound, float vol, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, vol, pitch);
    }

    static void privateSound(ServerPlayer p, SoundEvent sound, Vec3 pos) {
        p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.HOSTILE,
                pos.x, pos.y, pos.z, 1.0f, 1.0f, p.getRandom().nextLong()));
    }

    static void push(ServerPlayer p, double x, double y, double z) {
        p.push(x, y, z);
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    static void hurt(ServerPlayer p, float amount) {
        if (p.getHealth() > amount + 1.0f) {
            p.hurtServer(p.level(), p.damageSources().magic(), amount);
        }
    }

    static void drop(ServerPlayer p, ItemStack stack) {
        p.spawnAtLocation(p.level(), stack);
    }

    public static void sneeze(ServerPlayer p, double power) {
        Vec3 look = p.getLookAngle();
        push(p, -look.x * power, 0.2, -look.z * power);
        p.level().sendParticles(ParticleTypes.SNEEZE, p.getX() + look.x, p.getEyeY(), p.getZ() + look.z,
                15, 0.2, 0.2, 0.2, 0.1);
        sound(p, SoundEvents.PANDA_SNEEZE, 1.5f, 1.0f);
        bar(p, "АПЧХИ!");
    }

    static void fireSneeze(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        ServerLevel level = p.level();
        level.sendParticles(ParticleTypes.FLAME, p.getX() + look.x, p.getEyeY(), p.getZ() + look.z,
                25, 0.3, 0.3, 0.3, 0.08);
        sound(p, SoundEvents.BLAZE_SHOOT, 1.0f, 1.2f);
        Vec3 center = p.getEyePosition().add(look.scale(2.0));
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(center, center).inflate(1.5), e -> e != p)) {
            e.setRemainingFireTicks(60);
        }
        bar(p, "АПЧХИ! (огнём)");
    }

    static void gasAttack(ServerPlayer p) {
        ServerLevel level = p.level();
        level.sendParticles(ParticleTypes.NOXIOUS_GAS_CLOUD, p.getX(), p.getY() + 0.4, p.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
        level.sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 0.4, p.getZ(), 20, 0.5, 0.2, 0.5, 0.02);
        sound(p, SoundEvents.PLAYER_BURP, 1.5f, 0.3f);
        push(p, 0, 0.7, 0);
        for (Player other : level.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(4), o -> o != p)) {
            other.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0));
            other.sendOverlayMessage(Component.literal("Фууу! " + p.getName().getString() + " испортил воздух!"));
        }
        bar(p, "ПФФФРРР! Газовая тяга!");
    }

    static void growMushroom(ServerPlayer p) {
        ServerLevel level = p.level();
        if (!Config.allowGriefing || !level.getGameRules().get(GameRules.MOB_GRIEFING)) return;
        RandomSource r = p.getRandom();
        BlockPos pos = p.blockPosition().offset(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
        BlockState mushroom = (r.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState();
        if (level.isEmptyBlock(pos) && mushroom.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, mushroom);
        }
    }

    static void shuffleHotbar(ServerPlayer p) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < 9; i++) items.add(p.getInventory().getItem(i));
        Collections.shuffle(items, new java.util.Random(p.getRandom().nextLong()));
        for (int i = 0; i < 9; i++) p.getInventory().setItem(i, items.get(i));
    }

    static void scale(ServerPlayer p, Identifier id, double amount) {
        AttributeInstance attr = p.getAttribute(Attributes.SCALE);
        if (attr != null && attr.getModifier(id) == null) {
            attr.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    static void unscale(ServerPlayer p, Identifier id) {
        AttributeInstance attr = p.getAttribute(Attributes.SCALE);
        if (attr != null) attr.removeModifier(id);
    }

    static void teleport(ServerPlayer p) {
        RandomSource r = p.getRandom();
        for (int i = 0; i < 16; i++) {
            double x = p.getX() + (r.nextDouble() - 0.5) * 16.0;
            double y = p.getY() + (r.nextInt(16) - 8);
            double z = p.getZ() + (r.nextDouble() - 0.5) * 16.0;
            if (p.randomTeleport(x, y, z, true, BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO)) {
                sound(p, SoundEvents.ENDERMAN_TELEPORT, 1.0f, 1.0f);
                bar(p, "Телепортация!");
                return;
            }
        }
    }

    static void magnet(ServerPlayer p) {
        Vec3 target = p.position().add(0, 0.5, 0);
        for (ItemEntity item : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(8))) {
            Vec3 dir = target.subtract(item.position()).normalize().scale(0.4);
            item.setDeltaMovement(dir);
        }
        if (chance(p, 0.2)) particles(p, ParticleTypes.ELECTRIC_SPARK, 4);
    }

    static void shock(ServerPlayer p) {
        ServerLevel level = p.level();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 30, 1.0, 1.0, 1.0, 0.2);
        sound(p, SoundEvents.BEE_STING, 1.0f, 2.0f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(2.5), e -> e != p)) {
            e.hurtServer(level, p.damageSources().magic(), 1.0f);
        }
        hurt(p, 0.5f);
        bar(p, "Бзззт!");
    }

    static String moo(String s) {
        StringBuilder b = new StringBuilder();
        for (String word : s.split(" ")) {
            if (!b.isEmpty()) b.append(' ');
            int n = Math.max(1, Math.min(6, word.length() / 2));
            b.append('М').append("у".repeat(n));
        }
        return b.append('!').toString();
    }

    // ------------------------------------------------------------------
    //  Лечение раздвоения личности (вызывается из SCP-500)
    // ------------------------------------------------------------------
    private static void cureSplitPersonality(ServerPlayer p) {
        bar(p, "✨ АЛЬТЕР-ЕГО УШЛЁТ! ВЫ ВЕРНУЛИСЬ К СЕБЕ!");
        
        // Падение предмета Flesh при излечении
        dropFleshItem(p);
    }

    static void dropFleshItem(ServerPlayer p) {
        // Используем предмет Flesh из PandemicMod, создаём новый ItemStack
        ItemStack flesh = new ItemStack(PandemicMod.FLESH_ITEM.get());
        p.drop(flesh, true);
        bar(p, "Вы сбросили предмет FLESH на землю.");
    }

}
