package com.eternia.legends.player;

import com.eternia.legends.magic.Element;
import com.eternia.legends.race.Bonus;
import com.eternia.legends.race.Branch;
import com.eternia.legends.race.Evolution;
import com.eternia.legends.race.Lineage;
import com.eternia.legends.race.Race;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;

public class PlayerData {
    private static final int DATA_VERSION = 5;

    private int level = 1;
    private int xp = 0;
    private int points = 0;
    private float mana = Progression.maxMana(1, 0);
    private final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);

    private Race race;
    private Branch branch;
    private Lineage lineage;
    private int unlocked;      // un bit por linaje
    private int cooldown;      // segundos restantes
    private final int[] kills = new int[Lineage.values().length];

    public int stamina;                 // aguante de vuelo en ticks
    public boolean flightGranted;       // no se guarda
    public int fxTicks;                 // no se guarda
    private String regionId = "";       // current region banner; no se guarda

    public String regionId() { return regionId; }
    public void setRegionId(String id) { regionId = id == null ? "" : id; }

    public int maxStamina() {
        if (race == null) return 0;
        int base = switch (race) {
            case ANGEL -> 200;
            case DEMONIO -> 140;
            case DRAGONOIDE -> 120;
            default -> 0;
        };
        return base + base * (Evolution.stage(level) - 1) / 2;
    }

    private int knownElements;          // un bit por elemento
    private Element element;
    private int spell;                  // 0..2
    private final int[] masteryXp = new int[Element.values().length];
    public boolean gotGrimoire;
    public final long[] spellReady = new long[3];   // no se guarda
    public Element lastElement;                     // no se guarda
    public long lastCast = -1000;                   // no se guarda
    public long lastSpellCastTick = Long.MIN_VALUE; // evita doble lanzamiento en el mismo tick

    public Element element() { return element; }
    public int spell() { return spell; }
    public boolean knows(Element e) { return (knownElements & (1 << e.ordinal())) != 0; }
    public boolean hasMagic() { return knownElements != 0; }
    public int mastery(Element e) { return Element.mastery(masteryXp[e.ordinal()]); }
    public int masteryXp(Element e) { return masteryXp[e.ordinal()]; }
    public void spendMana(int amount) { mana = Math.max(0, mana - amount); }

    public void learn(Element e) {
        knownElements |= 1 << e.ordinal();
        if (element == null) element = e;
    }

    public boolean select(Element e, int index) {
        if (!knows(e) || index < 0 || index > 2) return false;
        element = e;
        spell = index;
        return true;
    }

    /** Siguiente hechizo; al pasar el tercero salta al siguiente elemento conocido. */
    public void cycleSpell() {
        if (element == null) return;
        if (++spell <= 2) return;
        spell = 0;
        Element[] all = Element.values();
        for (int i = 1; i <= all.length; i++) {
            Element next = all[(element.ordinal() + i) % all.length];
            if (knows(next)) { element = next; return; }
        }
    }

    public void nextSpell() { spell = (spell + 1) % 3; }

    public void nextElement() {
        if (element == null) return;
        Element[] all = Element.values();
        for (int i = 1; i <= all.length; i++) {
            Element next = all[(element.ordinal() + i) % all.length];
            if (knows(next)) { element = next; return; }
        }
    }

    /** true si sube la maestria. */
    public boolean addMasteryXp(Element e, int amount) {
        int before = mastery(e);
        masteryXp[e.ordinal()] += amount;
        return mastery(e) > before;
    }

    public int quest;
    public int questProgress;
    public String guidedMission = "";
    public int guidedMissionProgress;
    public int guidedMissionCompleted;
    public boolean guidedMissionReady;
    public boolean hasGuidedWaypoint;
    public int guidedWaypointX;
    public int guidedWaypointY;
    public int guidedWaypointZ;
    private int heatExposure;
    private int coldExposure;

    public int heatExposure() { return heatExposure; }
    public int coldExposure() { return coldExposure; }

    public boolean setHeatExposure(int value) {
        int next = Math.max(0, Math.min(100, value));
        if (next == heatExposure) return false;
        heatExposure = next;
        return true;
    }

    public boolean setColdExposure(int value) {
        int next = Math.max(0, Math.min(100, value));
        if (next == coldExposure) return false;
        coldExposure = next;
        return true;
    }

    public BlockPos guidedWaypoint() {
        return hasGuidedWaypoint ? new BlockPos(guidedWaypointX, guidedWaypointY, guidedWaypointZ) : null;
    }

    public void setGuidedWaypoint(BlockPos pos) {
        hasGuidedWaypoint = pos != null;
        if (pos != null) {
            guidedWaypointX = pos.getX();
            guidedWaypointY = pos.getY();
            guidedWaypointZ = pos.getZ();
        }
    }

    public Race race() { return race; }
    public Branch branch() { return branch; }
    public Lineage lineage() { return lineage; }
    public int cooldown() { return cooldown; }
    public Bonus bonus() { return Evolution.total(race, branch, lineage, level); }
    public void setRace(Race r) { race = r; mana = maxMana(); }
    public void setBranch(Branch b) { branch = b; }
    public void setLineage(Lineage l) { lineage = l; mana = Math.min(mana, maxMana()); }
    public boolean has(Lineage l) { return (unlocked & (1 << l.ordinal())) != 0; }

    /** true si el linaje es nuevo. */
    public boolean unlock(Lineage l) {
        if (has(l)) return false;
        unlocked |= 1 << l.ordinal();
        return true;
    }

    /** Cuenta una victoria; true si con ella se descubre el linaje. */
    public boolean countKill(Lineage l) {
        return ++kills[l.ordinal()] >= l.goal && unlock(l);
    }

    public void useAbility(int cost, int seconds) {
        mana = Math.max(0, mana - cost);
        cooldown = seconds;
    }

    public boolean tickCooldown() {
        if (cooldown <= 0) return false;
        cooldown--;
        return true;
    }

    public int level() { return level; }
    public int xp() { return xp; }
    public int points() { return points; }
    public float mana() { return mana; }
    public int stat(Stat s) { return stats.getOrDefault(s, 0); }
    public int maxMana() { return Math.max(20, Progression.maxMana(level, stat(Stat.ESPIRITU)) + bonus().mana()); }

    /** Devuelve cuantos niveles se subieron. */
    public int addXp(int amount) {
        if (amount <= 0 || level >= Progression.MAX_LEVEL) return 0;
        long total = (long) xp + amount;
        int gained = 0;
        while (level < Progression.MAX_LEVEL && total >= Progression.xpForNextLevel(level)) {
            total -= Progression.xpForNextLevel(level);
            level++;
            points += Progression.POINTS_PER_LEVEL;
            gained++;
        }
        xp = level >= Progression.MAX_LEVEL ? 0 : (int) total;
        if (gained > 0) mana = maxMana();
        return gained;
    }

    public boolean spend(Stat s, int amount) {
        if (amount <= 0 || amount > points || stat(s) + amount > Progression.MAX_ATTRIBUTE) return false;
        points -= amount;
        stats.put(s, stat(s) + amount);
        return true;
    }

    public boolean regenMana() {
        return regenMana(0.0f);
    }

    public boolean regenMana(float flatBonus) {
        float next = Math.min(maxMana(), mana + Progression.manaPerSecond(stat(Stat.ESPIRITU))
                + bonus().regen() + Math.max(0.0f, flatBonus));
        if (next == mana) return false;
        mana = next;
        return true;
    }

    public void reset() {
        load(new CompoundTag());
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("version", DATA_VERSION);
        tag.putInt("level", level);
        tag.putInt("xp", xp);
        tag.putInt("points", points);
        tag.putFloat("mana", mana);
        for (Stat s : Stat.values()) tag.putInt(s.id(), stat(s));
        tag.putString("race", race == null ? "" : race.id());
        tag.putString("branch", branch == null ? "" : branch.id());
        tag.putString("lineage", lineage == null ? "" : lineage.id());
        tag.putInt("unlocked", unlocked);
        tag.putInt("cooldown", cooldown);
        tag.putInt("stamina", stamina);
        tag.putInt("quest", quest);
        tag.putInt("quest_progress", questProgress);
        tag.putString("guided_mission", guidedMission);
        tag.putInt("guided_mission_progress", guidedMissionProgress);
        tag.putInt("guided_mission_completed", guidedMissionCompleted);
        tag.putInt("heat_exposure", heatExposure);
        tag.putInt("cold_exposure", coldExposure);
        tag.putBoolean("guided_mission_ready", guidedMissionReady);
        tag.putBoolean("guided_waypoint_set", hasGuidedWaypoint);
        if (hasGuidedWaypoint) {
            tag.putInt("guided_waypoint_x", guidedWaypointX);
            tag.putInt("guided_waypoint_y", guidedWaypointY);
            tag.putInt("guided_waypoint_z", guidedWaypointZ);
        }
        tag.putInt("elements", knownElements);
        tag.putString("element", element == null ? "" : element.id());
        tag.putInt("spell", spell);
        for (int i = 0; i < 3; i++) tag.putLong("ready" + i, spellReady[i]);
        tag.putBoolean("grimoire", gotGrimoire);
        for (Element e : Element.values()) tag.putInt("magic_" + e.id(), masteryXp[e.ordinal()]);
        for (Lineage l : Lineage.values()) tag.putInt("kills_" + l.id(), kills[l.ordinal()]);
        return tag;
    }

    public void load(CompoundTag tag) {
        regionId = "";
        lastSpellCastTick = Long.MIN_VALUE;
        level = Math.max(1, Math.min(Progression.MAX_LEVEL, tag.getInt("level")));
        xp = Math.max(0, tag.getInt("xp"));
        points = Math.max(0, tag.getInt("points"));
        stats.clear();
        for (Stat s : Stat.values()) stats.put(s, tag.getInt(s.id()));
        race = Race.byId(tag.getString("race"));
        branch = Branch.byId(tag.getString("branch"));
        lineage = Lineage.byId(tag.getString("lineage"));
        unlocked = tag.getInt("unlocked");
        cooldown = tag.getInt("cooldown");
        stamina = tag.getInt("stamina");
        quest = tag.getInt("quest");
        questProgress = tag.getInt("quest_progress");
        guidedMission = tag.getString("guided_mission");
        guidedMissionProgress = Math.max(0, tag.getInt("guided_mission_progress"));
        guidedMissionCompleted = tag.getInt("guided_mission_completed");
        heatExposure = Math.max(0, Math.min(100, tag.getInt("heat_exposure")));
        coldExposure = Math.max(0, Math.min(100, tag.getInt("cold_exposure")));
        guidedMissionReady = tag.getBoolean("guided_mission_ready");
        hasGuidedWaypoint = tag.getBoolean("guided_waypoint_set");
        guidedWaypointX = tag.getInt("guided_waypoint_x");
        guidedWaypointY = tag.getInt("guided_waypoint_y");
        guidedWaypointZ = tag.getInt("guided_waypoint_z");
        knownElements = tag.getInt("elements");
        element = Element.byId(tag.getString("element"));
        spell = Math.max(0, Math.min(2, tag.getInt("spell")));
        gotGrimoire = tag.getBoolean("grimoire");
        for (int i = 0; i < 3; i++) spellReady[i] = tag.getLong("ready" + i);
        for (Element e : Element.values()) masteryXp[e.ordinal()] = tag.getInt("magic_" + e.id());
        for (Lineage l : Lineage.values()) kills[l.ordinal()] = tag.getInt("kills_" + l.id());
        mana = tag.contains("mana") ? tag.getFloat("mana") : maxMana();
    }
}
