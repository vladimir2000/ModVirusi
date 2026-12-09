package ru.pandemic.disease;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import ru.pandemic.item.ThermometerItem;

import java.util.Collection;
import java.util.stream.Stream;

/**
 * Команды:
 *   /disease list                         — список всех болезней
 *   /disease check [игрок]                — диагноз
 *   /disease infect <игроки> <болезнь|random> — заразить (нужен OP)
 *   /disease cure <игроки> [болезнь]      — вылечить (нужен OP)
 *   /disease vaccinate <игроки> <секунды> — иммунитет ко всему (нужен OP)
 */
public final class DiseaseCommands {
    private DiseaseCommands() {}

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        if (System.getProperty("pandemic.dump") != null) dump(System.getProperty("pandemic.dump"));
        d.register(Commands.literal("disease")
                .then(Commands.literal("list").executes(DiseaseCommands::list)
                        .then(Commands.argument("category", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .suggests((ctx, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(Category.values()).map(x -> x.name().toLowerCase()), b))
                                .executes(DiseaseCommands::listCategory)))
                .then(Commands.literal("check")
                        .executes(c -> check(c.getSource(), c.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(c -> check(c.getSource(), EntityArgument.getPlayer(c, "target")))))
                .then(Commands.literal("infect")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("disease", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                                Stream.concat(Stream.of("random"), Diseases.all().stream().map(Disease::id)), b))
                                        .executes(DiseaseCommands::infect))))
                .then(Commands.literal("villager")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .then(Commands.argument("disease", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                                Stream.concat(Stream.of("random", "cure"), Diseases.all().stream().map(Disease::id)), b))
                                        .executes(c -> {
                                            String id = StringArgumentType.getString(c, "disease");
                                            int n = 0;
                                            for (var e : EntityArgument.getEntities(c, "targets")) {
                                                if (!(e instanceof net.minecraft.world.entity.npc.villager.Villager v)) continue;
                                                if (id.equals("cure")) { VillagerSickness.cure(v); n++; continue; }
                                                Disease dz = id.equals("random") ? Diseases.randomContagious(v.getRandom()) : Diseases.get(id);
                                                if (dz == null) continue;
                                                VillagerSickness.cure(v);
                                                if (VillagerSickness.infect(v, dz, 1000.0)) n++;
                                            }
                                            final int fn = n;
                                            c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Жителей затронуто: " + fn), true);
                                            return n;
                                        }))))
                .then(Commands.literal("cure")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(c -> cureAll(c, EntityArgument.getPlayers(c, "targets")))
                                .then(Commands.argument("disease", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Diseases.all().stream().map(Disease::id), b))
                                        .executes(DiseaseCommands::cureOne))))
                .then(Commands.literal("vaccinate")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 360000))
                                        .executes(DiseaseCommands::vaccinate)))));
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        CommandSourceStack src = c.getSource();
        src.sendSuccess(() -> Component.literal("☣ Болезней в моде: " + Diseases.all().size() + " (хронических: "
                + Diseases.all().stream().filter(Disease::permanent).count() + ")").withStyle(ChatFormatting.DARK_RED), false);
        for (Category cat : Category.values()) {
            long n = Diseases.all().stream().filter(d -> d.category() == cat).count();
            src.sendSuccess(() -> Component.literal("  " + cat.title + ": " + n + "  →  /disease list " + cat.name().toLowerCase()
                    + "  (лечит: " + cat.cureName + ")").withStyle(cat.color), false);
        }
        return Diseases.all().size();
    }

    private static int listCategory(CommandContext<CommandSourceStack> c) {
        CommandSourceStack src = c.getSource();
        String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "category").toUpperCase();
        for (Category cat : Category.values()) {
            if (!cat.name().equals(name)) continue;
            src.sendSuccess(() -> Component.literal(cat.title + " (лечит: " + cat.cureName + ")").withStyle(cat.color, ChatFormatting.BOLD), false);
            for (Disease dis : Diseases.all()) {
                if (dis.category() != cat) continue;
                src.sendSuccess(() -> Component.literal("  " + dis.id() + " — ").withStyle(ChatFormatting.GRAY)
                        .append(dis.displayName())
                        .append(Component.literal((dis.contagious() ? " (заразная)" : "") + (dis.permanent() ? " (хроническая)" : "")).withStyle(ChatFormatting.DARK_GRAY)), false);
            }
            return 1;
        }
        src.sendFailure(Component.literal("Нет такой категории: " + name.toLowerCase()));
        return 0;
    }

    private static int check(CommandSourceStack src, ServerPlayer target) throws CommandSyntaxException {
        if (src.getEntity() instanceof ServerPlayer doctor) {
            ThermometerItem.report(doctor, target);
        } else {
            src.sendSuccess(() -> Component.literal(target.getName().getString() + ": " + DiseaseData.active(target).keySet().stream()
                    .map(Disease::name).toList()), false);
        }
        return 1;
    }

    private static int infect(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(c, "targets");
        String id = StringArgumentType.getString(c, "disease");
        int n = 0;
        for (ServerPlayer p : targets) {
            Disease d = id.equals("random") ? Diseases.random(p.getRandom()) : Diseases.get(id);
            if (d == null) {
                c.getSource().sendFailure(Component.literal("Нет такой болезни: " + id + ". Смотри /disease list"));
                return 0;
            }
            if (DiseaseData.infect(p, d, "по воле администратора", true)) n++;
        }
        int count = n;
        c.getSource().sendSuccess(() -> Component.literal("Заражено игроков: " + count), true);
        return n;
    }

    private static int cureAll(CommandContext<CommandSourceStack> c, Collection<ServerPlayer> targets) {
        int n = 0;
        for (ServerPlayer p : targets) n += DiseaseData.cureAll(p, false);
        int count = n;
        c.getSource().sendSuccess(() -> Component.literal("Вылечено болезней: " + count), true);
        return n;
    }

    private static int cureOne(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Disease d = Diseases.get(StringArgumentType.getString(c, "disease"));
        if (d == null) {
            c.getSource().sendFailure(Component.literal("Нет такой болезни. Смотри /disease list"));
            return 0;
        }
        int n = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
            if (DiseaseData.has(p, d)) {
                DiseaseData.cure(p, d, false);
                n++;
            }
        }
        int count = n;
        c.getSource().sendSuccess(() -> Component.literal("Вылечено игроков: " + count), true);
        return n;
    }

    private static int vaccinate(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        int sec = IntegerArgumentType.getInteger(c, "seconds");
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
            DiseaseData.vaccinate(p, sec);
            p.sendSystemMessage(Component.literal("💉 Вы привиты на " + DiseaseData.formatTime(sec)).withStyle(ChatFormatting.AQUA));
        }
        return 1;
    }

    /** Для разработчика: -Dpandemic.dump=файл выгружает список болезней в TSV. */
    private static void dump(String file) {
        StringBuilder sb = new StringBuilder();
        for (Disease dis : Diseases.all())
            sb.append(dis.id()).append('\t').append(dis.name()).append('\t').append(dis.category().name()).append('\t')
              .append(dis.contagious()).append('\t').append(dis.permanent()).append('\t')
              .append(dis.description().replace('\t', ' ').replace('\n', ' ')).append('\t').append(dis.cureText()).append('\n');
        try { java.nio.file.Files.writeString(java.nio.file.Path.of(file), sb.toString()); } catch (java.io.IOException ignored) {}
    }
}
