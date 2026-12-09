package ru.pandemic.disease;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import ru.pandemic.network.PandemicNetwork;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Внешний вид больного: у каждой болезни свой цвет кожи (видят все игроки),
 * у сыпных болезней — пятна, плюс цветные частицы вокруг тела.
 */
public final class Appearance {
    private Appearance() {}

    /** Бит 24 в цвете = «пятна/сыпь». */
    public static final int SPOTS = 1 << 24;
    /** Биты 25..30 — номер «метки» на скине (фурункул на лице, гипс, повязка...). */
    public static final int MARK_SHIFT = 25;

    /** Все метки. Порядок важен: номер = индекс. Текстуры: textures/entity/marks/<имя>.png (tools/marks.py). */
    public static final String[] MARKS = {
            "", "boil", "red_nose", "snot", "swollen_cheeks", "blue_lips", "yellow_eyes", "red_eyes", "dark_circles",
            "tears", "head_bandage", "eye_patch", "cataract", "stitches", "arm_cast", "leg_cast", "foam", "vomit",
            "sweat", "flushed", "bruises", "frostbite", "pimples", "tumor", "bald", "ribs", "bloated", "glasses",
            "glowing_eyes", "zombie", "warts", "rash_hands", "mask", "ear_cotton", "cold_sore", "horn", "lice",
            "cow_spots", "whiskers", "bunny_teeth", "dragon_nose", "hairy", "heterochromia", "scratches", "bark",
            "stone", "sunburn", "rainbow_vomit", "gangrene", "thermometer", "burn"
    };

    private static final Map<String, Integer> MARK_OF = new HashMap<>();

    static void mark(String mark, String... ids) {
        int idx = List.of(MARKS).indexOf(mark);
        if (idx <= 0) throw new IllegalArgumentException(mark);
        for (String id : ids) MARK_OF.put(id, idx);
    }

    public static int markOf(int look) { return (look >>> MARK_SHIFT) & 0x3F; }

    private static final Map<String, Integer> COLORS = new HashMap<>();
    private static final Set<String> SPOTTED = new HashSet<>();
    private static final Set<UUID> WAS_SICK = new HashSet<>();

    static void color(int rgb, String... ids) { for (String id : ids) COLORS.put(id, rgb); }
    static void spots(String... ids) { SPOTTED.addAll(List.of(ids)); }

    static {
        // жёлтые
        color(0xE8D020, "hepatitis_a", "hepatitis_b", "hepatitis_c", "hepatitis_e", "yellow_fever", "gilbert", "cirrhosis_mild",
                "cancer_liver", "fatty_liver", "cholecystitis", "gallstones", "leptospirosis", "cancer_pancreas");
        // синие
        color(0x4060E0, "argyria", "methemoglobinemia", "hypothermia", "frost_flu", "raynaud", "cold_urticaria", "air", "asthma");
        // красные
        color(0xE02020, "measles", "scarlet_fever", "rubella", "fifth_disease", "erysipelas", "hypertension", "hypertensive_crisis",
                "heat_stroke", "erythromelalgia", "sunburn", "photodermatosis", "rocky_mountain", "roseola", "tachycardia", "nosebleed");
        // зелёные
        color(0x40C040, "zombification", "slime_flu", "varicella", "chicken_pox", "nausea", "seasick", "food_poisoning",
                "norovirus", "rotavirus", "gangrene", "mold", "rainbow_vomit");
        // бледные / серые
        color(0xE8E8F0, "tuberculosis", "anemia", "leukemia", "cancer_blood", "vitiligo", "hypotension", "chronic_hypotension",
                "fainting", "cotard", "walking_corpse", "lethargy", "plague", "sepsis", "mercury_poisoning", "cancer_bone");
        // оранжевые
        color(0xFF8A20, "carotenemia", "dragon_flu", "fire", "pellagra");
        // фиолетовые
        color(0xA040E0, "alisost", "teleportitis", "levitosis", "magnetism", "hiccup_levitation", "lyme", "cyanosis");
        // коричневые / чёрные
        color(0x6B4020, "cancer_skin", "leprosy", "ichthyosis", "tree_man", "stone_man", "dysentery", "cholera", "constipation", "shit_syndrome");
        // розовые
        color(0xFF80C0, "glowitis", "bunny_fever", "stendhal", "toxoplasmosis", "heart_attack_mini");

        spots("measles", "varicella", "chicken_pox", "rubella", "smallpox", "monkeypox", "cowpox", "scarlet_fever", "see_through_pox",
                "typhus", "roseola", "coxsackie", "hand_foot_mouth", "shingles", "impetigo", "streptoderma", "psoriasis", "vitiligo",
                "ringworm", "pityriasis", "molluscum", "warts", "rocky_mountain", "leprosy", "itch", "scabies", "lice",
                "cancer_skin", "papilloma", "dengue", "anthrax", "plague", "dermographism", "staph", "acne");
    }

    static {
        mark("boil", "furuncle", "abscess", "atheroma", "staph", "panaritium", "cellulitis", "anthrax", "actinomycosis", "nocardiosis", "glanders", "melioidosis");
        mark("snot", "common_cold", "rhinitis", "chronic_rhinitis", "sinusitis", "sneezles", "rsv", "adenovirus", "parainfluenza", "photic_sneeze", "exploding_sneeze", "allergy", "cat_allergy");
        mark("red_nose", "flu", "arvi", "frost_flu", "alcohol_poisoning", "hangover", "auto_brewery", "rhinovirus", "nosebleed");
        mark("swollen_cheeks", "mumps", "tonsils_big", "tonsillitis", "wisdom_tooth", "periodontitis", "caries", "gingivitis", "diphtheria", "mononucleosis", "vincent_angina", "acromegaly", "overeating");
        mark("blue_lips", "asthma", "croup", "whooping_cough", "pertussis_adult", "pulmonary_hypertension", "methemoglobinemia", "hypothermia", "pneumonia", "viral_pneumonia", "chlamydia_pneumonia", "mycoplasma", "air", "carbon_monoxide", "angina_pectoris");
        mark("yellow_eyes", "hepatitis_a", "hepatitis_b", "hepatitis_c", "hepatitis_e", "gilbert", "cirrhosis_mild", "cancer_liver", "cancer_pancreas", "yellow_fever", "leptospirosis", "fatty_liver", "cholecystitis", "gallstones", "malaria", "opisthorchiasis");
        mark("red_eyes", "conjunctivitis", "stye", "blepharitis", "demodicosis", "glaucoma", "insomnia_acute", "hay_fever", "aquagenic_urticaria", "kyasanur", "omsk_fever", "lassa", "intracranial");
        mark("dark_circles", "insomnia", "chronic_fatigue", "burnout", "sleepy", "narcolepsy", "lethargy", "sleep_paralysis", "seasonal_depression", "anemia", "sleepwalking", "yawning", "snoring", "deja_vu", "cotard", "hypotension", "chronic_hypotension", "orthostatic", "vsd");
        mark("tears", "panic_attack", "hypochondria", "stockholm", "paris_syndrome", "onion", "trichinosis");
        mark("head_bandage", "concussion", "migraine", "migraine_aura", "tension_headache", "exploding_head", "cancer_brain", "vertigo", "amnesia", "dementia_joke", "sclerosis", "meningococcal", "bacterial_meningitis", "viral_meningitis", "tick_encephalitis", "japanese_encephalitis");
        mark("eye_patch", "pirate", "cancer_eye", "trachoma", "foreign_object", "akinetopsia");
        mark("cataract", "cataract", "prosopagnosia", "river_blindness");
        mark("glasses", "myopia", "dyslexia", "hyperthymesia", "ocd");
        mark("stitches", "appendicitis", "appendicitis_acute", "hernia", "cancer_stomach", "cancer_colon", "cancer_kidney", "cancer_ovarian", "cancer_breast", "cancer_prostate", "cancer_bladder", "cyst", "polyp", "adenoma", "kidney_stones", "ulcer", "pancreatitis", "paraproctitis", "hemorrhoids", "splinter");
        mark("arm_cast", "broken_arm", "dislocation", "osteomyelitis", "cancer_bone", "cancer_myeloma", "butterfingers", "tremor", "alien_hand", "phantom_pain");
        mark("leg_cast", "broken_leg", "gout", "bunion", "ingrown_nail", "flat_feet", "sciatica", "arthritis", "callus", "restless_legs", "varicose", "varicose_acute", "thrombosis", "dracunculiasis", "filariasis", "polio");
        mark("foam", "rabies", "tetanus", "botulism", "foot_and_mouth", "werewolf_syndrome");
        mark("rainbow_vomit", "rainbow_vomit", "glowitis");
        mark("vomit", "food_poisoning", "seasick", "norovirus", "rotavirus", "gastroenteritis", "mushroom_poisoning", "cholera", "salmonellosis", "e_coli", "campylobacter", "listeriosis", "giardiasis", "gastritis", "chronic_gastritis", "acid_reflux", "heartburn", "esophagitis", "celiac", "lactose_intolerance", "food_allergy", "nausea", "astrovirus", "yersiniosis", "amoebiasis", "cryptosporidiosis", "dysentery", "typhoid", "lead_poisoning", "mercury_poisoning", "altitude_sickness", "meniere");
        mark("sweat", "dengue", "heat_stroke", "hyperhidrosis", "bromhidrosis", "tuberculosis", "brucellosis", "sepsis", "hypoglycemia", "sugar_crash", "diabetes", "endocarditis", "q_fever", "relapsing_fever", "chikungunya", "zika", "west_nile", "rift_valley", "onyong_nyong", "ross_river", "pappataci", "dehydration", "tularemia", "psittacosis", "legionellosis", "bird_flu", "swine_flu", "tachycardia", "arrhythmia", "chronic_arrhythmia", "heart_attack_mini", "decompression", "weather_sensitivity", "bradycardia", "fainting");
        mark("flushed", "scarlet_fever", "fifth_disease", "rubella", "roseola", "hypertension", "hypertensive_crisis", "erysipelas", "erysipeloid", "rocky_mountain", "heat_allergy", "erythromelalgia", "stendhal", "atherosclerosis", "fever");
        mark("sunburn", "photodermatosis", "sunburn", "cancer_skin");
        mark("bruises", "ebola", "marburg", "cchf", "cancer_blood", "scurvy", "hantavirus", "cancer_lymphoma", "hemophobia", "dance_plague");
        mark("frostbite", "frostbite", "raynaud", "cold_urticaria", "chionophobia");
        mark("pimples", "seborrhea", "molluscum", "impetigo", "streptoderma", "pityriasis", "candidiasis", "trypophobia", "acne", "smallpox", "monkeypox", "cowpox");
        mark("cold_sore", "herpes", "herpangina", "coxsackie", "cancer_tongue", "aphasia", "stutter");
        mark("tumor", "cancer_thyroid", "cancer_larynx", "cancer_esophagus", "lipoma", "hygroma", "echinococcosis", "cancer_mesothelioma");
        mark("mask", "covid", "sars", "mers", "bronchitis", "laryngitis", "tracheitis", "pharyngitis", "metapneumovirus", "aspergillosis", "histoplasmosis", "cancer_lung", "plague", "nipah", "smallpox_mask");
        mark("horn", "cutaneous_horn");
        mark("bald", "ringworm", "progeria_joke", "alopecia");
        mark("lice", "lice", "scabies", "myiasis");
        mark("ribs", "anorexia", "tapeworm", "beriberi", "pellagra", "walking_corpse", "ascariasis", "diphyllobothriasis", "pinworms", "worms", "toxocariasis", "chagas", "sleeping_sickness", "leishmaniasis", "schistosomiasis", "rickets", "hunger");
        mark("bloated", "bloating", "turbo_gas", "ibs", "constipation", "dysbacteriosis", "bottomless", "crohn", "colitis", "duodenitis", "helicobacter", "diarrhea", "peanut_allergy", "pyelonephritis", "cystitis", "cancer_ovarian_b");
        mark("glowing_eyes", "teleportitis", "static", "magnetism", "synesthesia", "alisost", "jerusalem_syndrome", "musical", "levitosis", "hiccup_levitation", "see_through_pox", "capgras", "fregoli", "hyperosmia");
        mark("zombie", "zombification", "slime_flu", "necrophobia");
        mark("gangrene", "gangrene", "leprosy");
        mark("warts", "warts", "papilloma");
        mark("rash_hands", "hand_foot_mouth", "athletes_foot", "dermographism", "onychomycosis", "itch", "mold", "toxoplasmosis");
        mark("scratches", "cat_scratch", "bartonellosis", "rat_bite_fever", "rat_fever", "musophobia", "cynophobia", "ornithophobia");
        mark("ear_cotton", "tinnitus", "otitis", "mastoiditis", "hyperacusis", "reverse_speech", "echolalia", "foreign_accent");
        mark("cow_spots", "moo");
        mark("whiskers", "meow");
        mark("bunny_teeth", "bunny_fever");
        mark("dragon_nose", "dragon_flu");
        mark("hairy", "hypertrichosis", "uncombable_hair");
        mark("heterochromia", "heterochromia");
        mark("bark", "tree_man", "ichthyosis", "psoriasis");
        mark("stone", "stone_man", "catalepsy", "argyria");
        mark("thermometer", "measles", "varicella", "chicken_pox", "shingles", "goat_cough", "hiccups", "chronic_hiccup", "capslock", "logorrhea", "tourette_mild");
    }

    /** Метка по умолчанию для типа болезни, чтобы каждая болезнь была заметна. */
    private static final String[] CATEGORY_MARK = {"sweat", "pimples", "vomit", "dark_circles", "glowing_eyes", "flushed", "stitches"};

    private static final float[] CATEGORY_HUE = {
            0.20f, // VIRUS
            0.33f, // BACTERIA
            0.10f, // STOMACH
            0.75f, // MIND
            0.85f, // ANOMALY
            0.00f, // PRESSURE
            0.95f, // SURGERY
    };

    /** RGB-цвет кожи для болезни (+бит SPOTS). */
    public static int look(Disease d) {
        Integer c = COLORS.get(d.id());
        int rgb;
        if (c != null) {
            rgb = c;
        } else {
            int h = d.id().hashCode();
            int ord = d.category().ordinal();
            float hue = (ord < CATEGORY_HUE.length ? CATEGORY_HUE[ord] : 0.5f) + ((h & 0xFF) / 255f - 0.5f) * 0.25f;
            float sat = 0.55f + ((h >> 8) & 0x3F) / 255f;
            float val = 0.75f + ((h >> 14) & 0x3F) / 400f;
            rgb = java.awt.Color.HSBtoRGB((hue + 1f) % 1f, Math.min(sat, 0.9f), Math.min(val, 1f)) & 0xFFFFFF;
        }
        Integer m = MARK_OF.get(d.id());
        int ord = d.category().ordinal();
        int mark = m != null ? m : (d.id().contains("phobia") ? List.of(MARKS).indexOf("tears")
                : List.of(MARKS).indexOf(ord < CATEGORY_MARK.length ? CATEGORY_MARK[ord] : "sweat"));
        rgb |= (mark & 0x3F) << MARK_SHIFT;
        return SPOTTED.contains(d.id()) ? rgb | SPOTS : rgb;
    }

    /** Вызывается раз в секунду из тика игрока. */
    public static void tick(ServerPlayer p) {
        Map<Disease, Integer> active = DiseaseData.active(p);
        List<Integer> looks = new ArrayList<>();
        for (Disease d : active.keySet()) looks.add(look(d));

        // частицы вокруг тела (максимум 3 болезни, чтобы не превратить игрока в салют)
        for (int i = 0; i < Math.min(3, looks.size()); i++) {
            int rgb = looks.get(i) & 0xFFFFFF;
            p.level().sendParticles(new DustParticleOptions(rgb, 0.9f), p.getX(), p.getY() + 1.0, p.getZ(),
                    2, 0.35, 0.55, 0.35, 0.0);
        }

        if (p.tickCount % 40 != 0) return;
        boolean sick = !looks.isEmpty();
        if (!sick && !WAS_SICK.remove(p.getUUID())) return;
        if (sick) WAS_SICK.add(p.getUUID());
        int[] arr = looks.stream().limit(8).mapToInt(Integer::intValue).toArray();
        PandemicNetwork.CHANNEL.send(new PandemicNetwork.LookPacket(p.getId(), arr),
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(p));
    }
}
