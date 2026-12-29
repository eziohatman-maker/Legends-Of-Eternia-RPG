package com.eternia.legends.command;

import com.eternia.legends.ability.Abilities;
import com.eternia.legends.magic.Element;
import com.eternia.legends.magic.Magic;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.quest.GuidedMissions;
import com.eternia.legends.race.Branch;
import com.eternia.legends.race.Evolution;
import com.eternia.legends.race.Lineage;
import com.eternia.legends.race.Race;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import com.eternia.legends.player.PlayerProgress;
import com.eternia.legends.player.Stat;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import com.eternia.legends.event.QuestGiverEvents;

public final class EterniaCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> upgrade = Commands.literal("subir");
        for (Stat stat : Stat.values()) {
            upgrade.then(Commands.literal(stat.id())
                    .executes(c -> spend(c.getSource(), stat, 1))
                    .then(Commands.argument("puntos", IntegerArgumentType.integer(1, 100))
                            .executes(c -> spend(c.getSource(), stat,
                                    IntegerArgumentType.getInteger(c, "puntos")))));
        }

        LiteralArgumentBuilder<CommandSourceStack> race = Commands.literal("raza")
                .requires(s -> s.hasPermission(2));
        for (Race r : Race.values()) {
            race.then(Commands.literal(r.id()).executes(c -> chooseRace(c.getSource(), r)));
        }
        LiteralArgumentBuilder<CommandSourceStack> branch = Commands.literal("rama");
        for (Branch b : Branch.values()) {
            branch.then(Commands.literal(b.id()).executes(c -> chooseBranch(c.getSource(), b)));
        }
        LiteralArgumentBuilder<CommandSourceStack> lineage = Commands.literal("linaje")
                .executes(c -> lineageMenu(c.getSource().getPlayerOrException()));
        for (Lineage l : Lineage.values()) {
            lineage.then(Commands.literal(l.id()).executes(c -> chooseLineage(c.getSource(), l)));
        }

        LiteralArgumentBuilder<CommandSourceStack> magic = Commands.literal("magia");
        for (Element e : Element.values()) {
            LiteralArgumentBuilder<CommandSourceStack> one = Commands.literal(e.id())
                    .executes(c -> selectSpell(c.getSource(), e, 0));
            for (int i = 1; i <= 3; i++) {
                int index = i - 1;
                one.then(Commands.literal(String.valueOf(i)).executes(c -> selectSpell(c.getSource(), e, index)));
            }
            magic.then(one);
        }

        dispatcher.register(Commands.literal("eternia")
                .then(Commands.literal("ciclo")
                        .then(Commands.literal("hechizo").executes(c -> cycle(c.getSource(), false)))
                        .then(Commands.literal("elemento").executes(c -> cycle(c.getSource(), true))))
                .then(magic)
                .then(Commands.literal("lanzar").executes(c -> {
                    Magic.cast(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(race).then(branch).then(lineage)
                .then(Commands.literal("habilidad").executes(c -> {
                    Abilities.use(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("stats").executes(c -> show(c.getSource())))
                .then(Commands.literal("mision")
                        .executes(c -> {
                            GuidedMissions.talk(c.getSource().getPlayerOrException());
                            return 1;
                        })
                        .then(Commands.literal("aceptar")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(c -> GuidedMissions.accept(
                                                c.getSource().getPlayerOrException(),
                                                StringArgumentType.getString(c, "id")) ? 1 : 0)))
                        .then(Commands.literal("seguir").executes(c ->
                                GuidedMissions.follow(c.getSource().getPlayerOrException()) ? 1 : 0))
                        .then(Commands.literal("reclamar").executes(c ->
                                GuidedMissions.claim(c.getSource().getPlayerOrException()) ? 1 : 0))
                        .then(Commands.literal("abandonar").executes(c ->
                                GuidedMissions.abandon(c.getSource().getPlayerOrException()) ? 1 : 0)))
                .then(Commands.literal("guia").requires(s -> s.hasPermission(2))
                        .executes(c -> spawnGuide(c.getSource().getPlayerOrException())))
                .then(upgrade)
                .then(Commands.literal("xp").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 1_000_000))
                                .executes(c -> {
                                    PlayerProgress.grantXp(c.getSource().getPlayerOrException(),
                                            IntegerArgumentType.getInteger(c, "cantidad"));
                                    return 1;
                                })))
                .then(Commands.literal("reiniciar").requires(s -> s.hasPermission(2))
                        .executes(c -> {
                            ServerPlayer player = c.getSource().getPlayerOrException();
                            player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(d -> d.reset());
                            com.eternia.legends.player.Destiny.roll(player);
                            return 1;
                        })));
    }

    private static int spawnGuide(ServerPlayer player) {
        Villager guide = EntityType.VILLAGER.create(player.serverLevel());
        if (guide == null) return 0;
        guide.moveTo(player.getX() + 1, player.getY(), player.getZ(), player.getYRot(), 0);
        guide.setVillagerData(guide.getVillagerData().setProfession(VillagerProfession.CARTOGRAPHER).setLevel(5));
        guide.setCustomName(Component.translatable("npc.eternia.wayfarer"));
        guide.setCustomNameVisible(true);
        guide.setPersistenceRequired();
        guide.setNoAi(true);
        guide.setInvulnerable(true);
        QuestGiverEvents.markQuestgiver(guide);
        return player.serverLevel().addFreshEntity(guide) ? 1 : 0;
    }

    private static MutableComponent button(Component label, String command) {
        return Component.literal("[").append(label).append("]").withStyle(style -> style
                .withColor(ChatFormatting.GOLD)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static int lineageMenu(ServerPlayer player) {
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(d -> {
            for (Lineage l : Lineage.values()) {
                String key = "lineage.eternia." + l.id();
                MutableComponent line = d.has(l)
                        ? button(Component.translatable(key), "/eternia linaje " + l.id())
                        : Component.translatable(key).withStyle(ChatFormatting.GRAY);
                player.sendSystemMessage(line.append(" - ").append(Component.translatable(key + ".desc")));
            }
        });
        return 1;
    }

    private static PlayerData data(ServerPlayer player) {
        return player.getCapability(PlayerDataProvider.CAPABILITY).orElse(new PlayerData());
    }

    private static int fail(CommandSourceStack source, String key) {
        source.sendFailure(Component.translatable(key));
        return 0;
    }

    /** Solo para pruebas (requiere trucos). */
    private static int chooseRace(CommandSourceStack source, Race race) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        data(player).setRace(race);
        PlayerProgress.refresh(player);
        return show(source);
    }

    private static int selectSpell(CommandSourceStack source, Element element, int index) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData d = data(player);
        if (!d.select(element, index)) return fail(source, "message.eternia.not_learned");
        Network.sync(player, d);
        return 1;
    }

    private static int cycle(CommandSourceStack source, boolean element) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData d = data(player);
        if (element) d.nextElement(); else d.nextSpell();
        Network.sync(player, d);
        return 1;
    }

    private static int chooseBranch(CommandSourceStack source, Branch branch) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData d = data(player);
        if (d.race() == null || d.level() < Evolution.BRANCH_LEVEL || d.branch() != null) {
            return fail(source, "message.eternia.branch_unavailable");
        }
        d.setBranch(branch);
        PlayerProgress.refresh(player);
        return show(source);
    }

    private static int chooseLineage(CommandSourceStack source, Lineage lineage) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData d = data(player);
        if (!d.has(lineage)) return fail(source, "message.eternia.lineage_locked");
        d.setLineage(lineage);
        PlayerProgress.refresh(player);
        return show(source);
    }

    private static int show(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(d -> {
            source.sendSuccess(() -> Component.translatable("message.eternia.summary",
                    d.level(), d.xp(), com.eternia.legends.player.Progression.xpForNextLevel(d.level()),
                    (int) d.mana(), d.maxMana(), d.points()), false);
            Component none = Component.translatable("message.eternia.none");
            source.sendSuccess(() -> Component.translatable("message.eternia.identity",
                    d.race() == null ? none : Component.translatable("race.eternia." + d.race().id()),
                    Evolution.stage(d.level()),
                    d.branch() == null ? none : Component.translatable("branch.eternia." + d.branch().id()),
                    d.lineage() == null ? none : Component.translatable("lineage.eternia." + d.lineage().id())), false);
            for (Stat s : Stat.values()) {
                source.sendSuccess(() -> Component.translatable("stat.eternia." + s.id())
                        .append(": " + d.stat(s)), false);
            }
        });
        return 1;
    }

    private static int spend(CommandSourceStack source, Stat stat, int amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean ok = player.getCapability(PlayerDataProvider.CAPABILITY)
                .map(d -> d.spend(stat, amount)).orElse(false);
        if (!ok) {
            source.sendFailure(Component.translatable("message.eternia.cannot_spend"));
            return 0;
        }
        PlayerProgress.refresh(player);
        return show(source);
    }

    private EterniaCommand() {}
}
