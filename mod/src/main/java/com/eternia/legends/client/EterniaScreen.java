package com.eternia.legends.client;

import com.eternia.legends.magic.Element;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.Progression;
import com.eternia.legends.player.Stat;
import com.eternia.legends.quest.Quest;
import com.eternia.legends.race.Branch;
import com.eternia.legends.race.Evolution;
import com.eternia.legends.race.Lineage;
import com.eternia.legends.race.Race;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Menu tactil: razas, personaje y linajes. Los botones envian los comandos /eternia. */
public class EterniaScreen extends Screen {
    private static final int W = 280;
    private static final int H = 206;

    private int tab;
    private Race selected = Race.HUMANO;
    private int left;
    private int top;
    private final List<Button> elementButtons = new ArrayList<>();
    private final List<Button> spellButtons = new ArrayList<>();
    private final List<Button> statButtons = new ArrayList<>();
    private final List<Button> branchButtons = new ArrayList<>();
    private final List<Button> lineageButtons = new ArrayList<>();

    public EterniaScreen() {
        super(Component.literal("Legends of Eternia"));
        PlayerData data = ClientPlayerData.get();
        if (data.race() != null) {
            selected = data.race();
            tab = 1;
        }
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        statButtons.clear();
        branchButtons.clear();
        lineageButtons.clear();

        String[] tabs = {"gui.eternia.races", "gui.eternia.character", "gui.eternia.lineages", "gui.eternia.magic", "gui.eternia.quests"};
        for (int i = 0; i < tabs.length; i++) {
            int index = i;
            Button b = button(Component.translatable(tabs[i]), left + 7 + i * 53, top + 18, 52, () -> {
                tab = index;
                rebuildWidgets();
            });
            b.active = i != tab;
        }

        if (tab == 0) {
            for (Race race : Race.values()) {
                int i = race.ordinal();
                button(Component.translatable("race.eternia." + race.id()),
                        left + 8 + (i % 2) * 70, top + 42 + (i / 2) * 22, 68, () -> selected = race);
            }
        } else if (tab == 1) {
            for (Stat stat : Stat.values()) {
                statButtons.add(button(Component.literal("+"), left + 130, top + 70 + stat.ordinal() * 22, 22,
                        () -> command("subir " + stat.id())));
            }
            for (Branch branch : Branch.values()) {
                branchButtons.add(button(Component.translatable("branch.eternia." + branch.id()),
                        left + 8 + branch.ordinal() * 123, top + 178, 121, () -> command("rama " + branch.id())));
            }
        } else if (tab == 3) {
            elementButtons.clear();
            spellButtons.clear();
            for (Element element : Element.values()) {
                int i = element.ordinal();
                elementButtons.add(button(Component.translatable("element.eternia." + element.id()),
                        left + 8 + (i % 2) * 70, top + 42 + (i / 2) * 22, 68,
                        () -> command("magia " + element.id())));
            }
            for (int i = 0; i < 3; i++) {
                int index = i;
                spellButtons.add(button(Component.empty(), left + 150, top + 76 + i * 34, 102, () -> {
                    Element current = ClientPlayerData.get().element();
                    if (current != null) command("magia " + current.id() + " " + (index + 1));
                }));
            }
        } else if (tab == 2) {
            for (Lineage lineage : Lineage.values()) {
                lineageButtons.add(button(Component.translatable("lineage.eternia." + lineage.id()),
                        left + 8, top + 42 + lineage.ordinal() * 26, 100, () -> command("linaje " + lineage.id())));
            }
        }
        tick();
    }

    private Button button(Component label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(new EterniaButton(x, y, w, 20, label, b -> action.run()));
    }

    private void command(String args) {
        if (minecraft != null && minecraft.player != null) minecraft.player.connection.sendCommand("eternia " + args);
    }

    @Override
    public void tick() {
        PlayerData data = ClientPlayerData.get();
        for (int i = 0; i < statButtons.size(); i++) {
            statButtons.get(i).active = data.points() > 0 && data.stat(Stat.values()[i]) < Progression.MAX_ATTRIBUTE;
        }
        for (Button b : branchButtons) {
            b.visible = data.race() != null && data.branch() == null && data.level() >= Evolution.BRANCH_LEVEL;
        }
        if (tab == 3) {
            for (int i = 0; i < elementButtons.size(); i++) {
                elementButtons.get(i).active = data.knows(Element.values()[i]);
            }
            for (int i = 0; i < spellButtons.size(); i++) {
                Element current = data.element();
                Button b = spellButtons.get(i);
                b.visible = current != null;
                if (current != null) {
                    b.setMessage(Component.translatable("spell.eternia." + current.id() + "." + (i + 1)));
                    b.active = data.spell() != i && data.mastery(current) >= Element.REQUIRED_MASTERY[i];
                }
            }
        }
        for (int i = 0; i < lineageButtons.size(); i++) {
            Lineage l = Lineage.values()[i];
            lineageButtons.get(i).active = data.has(l) && data.lineage() != l;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        PlayerData data = ClientPlayerData.get();
        int color = RaceColors.of(tab == 0 ? selected : data.race());
        Ui.frame(g, left, top, W, H, color);
        g.fill(left + 20, top + 17, left + W - 20, top + 18, Ui.GOLD_DARK);
        g.drawCenteredString(font, title, width / 2, top + 7, 0xFFFFE28A);

        if (tab == 0) {
            g.drawString(font, Component.translatable("race.eternia." + selected.id()), left + 152, top + 46, color);
            g.drawWordWrap(font, Component.translatable("race.eternia." + selected.id() + ".desc"),
                    left + 152, top + 60, 100, 0xFFD8D4E8);
            g.drawWordWrap(font, Component.translatable("gui.eternia.ability",
                            Component.translatable("ability.eternia." + selected.id()),
                            selected.manaCost, selected.cooldownSeconds),
                    left + 152, top + 122, 100, 0xFF9FD0FF);
        } else if (tab == 1) {
            Component none = Component.translatable("message.eternia.none");
            g.drawString(font, data.race() == null ? none
                    : Component.translatable("race.eternia." + data.race().id()), left + 10, top + 42, color);
            g.drawString(font, Component.translatable("gui.eternia.progress", data.level(), data.xp(),
                    Progression.xpForNextLevel(data.level()), data.points()), left + 10, top + 56, 0xFFFFE28A);
            for (Stat stat : Stat.values()) {
                g.drawString(font, Component.translatable("stat.eternia." + stat.id())
                        .append(": " + data.stat(stat)), left + 10, top + 76 + stat.ordinal() * 22, 0xFFFFFFFF);
            }
            g.drawString(font, Component.translatable("gui.eternia.evolution", Evolution.stage(data.level())),
                    left + 164, top + 76, 0xFFD8D4E8);
            g.drawString(font, data.branch() == null ? none
                    : Component.translatable("branch.eternia." + data.branch().id()), left + 164, top + 92, 0xFFD8D4E8);
            g.drawString(font, data.lineage() == null ? none
                    : Component.translatable("lineage.eternia." + data.lineage().id()), left + 164, top + 108, 0xFFB98CFF);
        } else if (tab == 3) {
            Element current = data.element();
            if (current != null) {
                g.drawString(font, Component.translatable("element.eternia." + current.id()),
                        left + 152, top + 44, 0xFF000000 | current.color);
                g.drawString(font, Component.translatable("gui.eternia.mastery", data.mastery(current)),
                        left + 152, top + 58, 0xFFFFE28A);
                for (int i = 0; i < 3; i++) {
                    g.drawString(font, Component.translatable("gui.eternia.spell_info", Element.MANA[i],
                            Element.REQUIRED_MASTERY[i]), left + 152, top + 98 + i * 34, 0xFF9FD0FF);
                }
            }
        } else if (tab == 4) {
            for (Quest quest : Quest.values()) {
                int i = quest.ordinal();
                boolean done = i < data.quest;
                int shown = done ? quest.goal : i == data.quest ? data.questProgress : 0;
                Component line = Component.translatable("quest.eternia." + quest.id())
                        .append("  " + shown + "/" + quest.goal + "  +" + quest.xp + " XP");
                g.drawString(font, line, left + 10, top + 46 + i * 21,
                        done ? 0xFF6EE08A : i == data.quest ? 0xFFFFE28A : 0xFF8A8A9A);
                g.drawString(font, Component.translatable("quest.eternia." + quest.id() + ".desc"),
                        left + 16, top + 56 + i * 21, 0xFFB8B4CC);
            }
        } else {
            for (Lineage lineage : Lineage.values()) {
                g.drawWordWrap(font, Component.translatable("lineage.eternia." + lineage.id() + ".desc"),
                        left + 114, top + 44 + lineage.ordinal() * 26, 140, data.has(lineage) ? 0xFFFFFFFF : 0xFF8A8A9A);
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
