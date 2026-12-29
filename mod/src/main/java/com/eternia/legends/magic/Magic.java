package com.eternia.legends.magic;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.player.Stat;
import com.eternia.legends.quest.Quest;
import com.eternia.legends.quest.Quests;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Lanzamiento de hechizos en el servidor: proyectiles, explosiones y definitivas animadas. */
@Mod.EventBusSubscriber(modid = Eternia.MODID)
public final class Magic {

    /** Hechizo en vuelo o en curso. */
    private static final class Spell {
        ServerPlayer caster;
        ServerLevel level;
        Element element;
        int kind;          // 0 proyectil, 1 explosion, 2 definitiva
        float power;
        Vec3 pos;
        Vec3 step;
        int age;
    }

    private static final List<Spell> ACTIVE = new ArrayList<>();

    public static void cast(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            Element element = data.element();
            if (element == null) { say(player, Component.translatable("message.eternia.no_element")); return; }
            int kind = data.spell();
            int mastery = data.mastery(element);
            long now = player.level().getGameTime();
            if (mastery < Element.REQUIRED_MASTERY[kind]) {
                say(player, Component.translatable("message.eternia.need_mastery", Element.REQUIRED_MASTERY[kind]));
                return;
            }
            long wait = data.spellReady[kind] - now;
            if (wait > 0 && wait <= Element.COOLDOWN_SECONDS[kind] * 20L) {
                say(player, Component.translatable("message.eternia.cooldown", (wait + 19) / 20));
                return;
            }
            int mana = Element.MANA[kind];
            if (data.mana() < mana) { say(player, Component.translatable("message.eternia.no_mana", mana)); return; }
            if (element.healthCost > 0 && !player.isCreative()) {
                if (player.getHealth() <= element.healthCost) {
                    say(player, Component.translatable("message.eternia.no_health"));
                    return;
                }
                player.setHealth(player.getHealth() - element.healthCost);
            }

            Combo combo = now - data.lastCast <= 80 ? Combo.of(data.lastElement, element) : null;
            float power = element.damage * (1 + 0.2f * (mastery - 1)) + data.stat(Stat.ESPIRITU) * 0.05f;
            if (combo != null) power *= combo.multiplier;
            data.lastElement = element;
            data.lastCast = now;
            data.spendMana(mana);
            data.spellReady[kind] = now + Element.COOLDOWN_SECONDS[kind] * 20L;
            addMastery(player, data, element, 1);
            Network.sync(player, data);
            Quests.progress(player, Quest.Type.CAST);
            if (element == Element.CRYSTAL) Quests.progress(player, Quest.Type.CRYSTAL_CAST);

            Spell s = new Spell();
            s.caster = player;
            s.level = (ServerLevel) player.level();
            s.element = element;
            s.kind = kind;
            s.power = power;
            s.pos = player.getEyePosition().add(0, -0.25, 0);
            s.step = player.getLookAngle().scale(1.2);
            ACTIVE.add(s);
            player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            sound(s.level, player.position(), element);
            String key = "spell.eternia." + element.id() + "." + (kind + 1);
            say(player, combo == null ? Component.translatable(key)
                    : Component.translatable("combo.eternia." + combo.id()));
        });
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE.isEmpty()) return;
        for (Iterator<Spell> it = ACTIVE.iterator(); it.hasNext(); ) {
            Spell s = it.next();
            boolean done = !s.caster.isAlive() || s.caster.hasDisconnected() || s.caster.level() != s.level;
            if (!done) {
                done = switch (s.kind) {
                    case 0 -> bolt(s);
                    case 1 -> nova(s);
                    default -> ultimate(s);
                };
                s.age++;
            }
            if (done) it.remove();
        }
    }

    private static boolean bolt(Spell s) {
        Vec3 next = s.pos.add(s.step);
        HitResult wall = s.level.clip(new ClipContext(s.pos, next, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, s.caster));
        for (int i = 0; i < 4; i++) {
            Vec3 p = s.pos.add(s.step.scale(i / 4.0));
            double a = s.age * 1.6 + i * 0.4;
            s.level.sendParticles(dust(s.element, 1.3f), p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
            s.level.sendParticles(trail(s.element), p.x + Math.cos(a) * 0.25, p.y + Math.sin(a) * 0.25,
                    p.z, 1, 0, 0, 0, 0);
        }
        for (LivingEntity target : enemies(s, new AABB(s.pos, next).inflate(0.8))) {
            hit(s, target, s.power);
            burst(s, target.getBoundingBox().getCenter(), 25);
            return true;
        }
        if (wall.getType() != HitResult.Type.MISS || s.age > 24) {
            burst(s, wall.getType() != HitResult.Type.MISS ? wall.getLocation() : next, 15);
            return true;
        }
        s.pos = next;
        return false;
    }

    private static boolean nova(Spell s) {
        if (s.age == 0) s.pos = s.caster.position();
        double radius = 0.6 + s.age * 0.55;
        ring(s, radius, 0.25, 32);
        if (s.age == 4) {
            for (LivingEntity target : enemies(s, new AABB(s.pos, s.pos).inflate(5.5, 3, 5.5))) {
                hit(s, target, s.power * 1.4f);
            }
        }
        return s.age >= 9;
    }

    private static boolean ultimate(Spell s) {
        if (s.age == 0) s.pos = s.caster.position();
        // Circulo magico que se carga y luego estalla.
        if (s.age < 20) {
            ring(s, 4, 0.1, 40);
            ring(s, 2, 0.1 + s.age * 0.15, 20);
            return false;
        }
        double radius = (s.age - 19) * 1.1;
        ring(s, radius, 0.5, 48);
        ring(s, radius * 0.7, 2.0, 32);
        if (s.age % 8 == 4) {
            for (LivingEntity target : enemies(s, new AABB(s.pos, s.pos).inflate(10, 5, 10))) {
                hit(s, target, s.power * 1.5f);
                burst(s, target.getBoundingBox().getCenter(), 20);
                if (s.element == Element.RAYO) lightning(s.level, target.position());
                if (s.element == Element.ESPACIO_TIEMPO) effect(target, MobEffects.MOVEMENT_SLOWDOWN, 120, 6);
            }
            if (s.element == Element.LUZ || s.element == Element.NATURALEZA) s.caster.heal(6);
        }
        return s.age >= 32;
    }

    private static List<LivingEntity> enemies(Spell s, AABB box) {
        return s.level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Enemy && e.isAlive());
    }

    private static void hit(Spell s, LivingEntity target, float power) {
        if (s.element == Element.LUZ && target.getMobType() == MobType.UNDEAD) power *= 2;
        target.invulnerableTime = 0;
        target.hurt(s.caster.damageSources().indirectMagic(s.caster, s.caster), power);
        switch (s.element) {
            case FUEGO -> target.setSecondsOnFire(5);
            case AGUA -> { target.clearFire(); push(s, target, 1.4, 0.3); }
            case HIELO -> { effect(target, MobEffects.MOVEMENT_SLOWDOWN, 100, 2); target.setTicksFrozen(300); }
            case RAYO -> { effect(target, MobEffects.WEAKNESS, 80, 0); if (s.kind > 0) lightning(s.level, target.position()); }
            case VIENTO -> push(s, target, 0.8, 0.9);
            case TIERRA -> { effect(target, MobEffects.MOVEMENT_SLOWDOWN, 60, 3); push(s, target, 0.5, 0.4); }
            case NATURALEZA -> { effect(target, MobEffects.POISON, 120, 1); s.caster.heal(1); }
            case LUZ -> { effect(target, MobEffects.GLOWING, 100, 0); s.caster.heal(1); }
            case OSCURIDAD -> { effect(target, MobEffects.WEAKNESS, 120, 1); effect(target, MobEffects.BLINDNESS, 80, 0); }
            case SANGRE -> s.caster.heal(power * 0.4f);
            case ALMAS -> effect(target, MobEffects.WITHER, 100, 1);
            case ESPACIO_TIEMPO -> effect(target, MobEffects.LEVITATION, 40, 1);
            case PROHIBIDA -> { effect(target, MobEffects.WITHER, 100, 2); effect(target, MobEffects.GLOWING, 60, 0); }
            case CRYSTAL -> {
                effect(target, MobEffects.GLOWING, 120, 0);
                if (s.kind > 0) effect(target, MobEffects.MOVEMENT_SLOWDOWN, 80, 1);
            }
        }
        s.caster.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            addMastery(s.caster, data, s.element, 2);
            Network.sync(s.caster, data);
        });
    }

    private static void addMastery(ServerPlayer player, PlayerData data, Element element, int amount) {
        if (data.addMasteryXp(element, amount)) {
            player.sendSystemMessage(Component.translatable("message.eternia.mastery",
                    Component.translatable("element.eternia." + element.id()), data.mastery(element)));
            player.playNotifySound(ModRegistry.SOUND_DISCOVERY.get(), SoundSource.PLAYERS, 1f, 1.3f);
        }
    }

    private static void effect(LivingEntity target, MobEffect effect, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier));
    }

    private static void push(Spell s, LivingEntity target, double force, double up) {
        Vec3 away = target.position().subtract(s.caster.position()).normalize().scale(force);
        target.push(away.x, up, away.z);
        target.hurtMarked = true;
    }

    private static void lightning(ServerLevel level, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(at);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    private static void ring(Spell s, double radius, double height, int points) {
        for (int i = 0; i < points; i++) {
            double a = i * 2 * Math.PI / points + s.age * 0.12;
            s.level.sendParticles(i % 3 == 0 ? trail(s.element) : dust(s.element, 1.6f),
                    s.pos.x + Math.cos(a) * radius, s.pos.y + height, s.pos.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private static void burst(Spell s, Vec3 at, int count) {
        s.level.sendParticles(trail(s.element), at.x, at.y, at.z, count, 0.3, 0.3, 0.3, 0.08);
        s.level.sendParticles(dust(s.element, 2f), at.x, at.y, at.z, count, 0.5, 0.5, 0.5, 0);
    }

    private static ParticleOptions dust(Element e, float size) {
        return new DustParticleOptions(new Vector3f(((e.color >> 16) & 255) / 255f,
                ((e.color >> 8) & 255) / 255f, (e.color & 255) / 255f), size);
    }

    private static ParticleOptions trail(Element e) {
        return switch (e) {
            case FUEGO -> ParticleTypes.FLAME;
            case AGUA -> ParticleTypes.SPLASH;
            case HIELO -> ParticleTypes.SNOWFLAKE;
            case RAYO -> ParticleTypes.ELECTRIC_SPARK;
            case VIENTO -> ParticleTypes.CLOUD;
            case TIERRA -> ParticleTypes.CRIT;
            case NATURALEZA -> ParticleTypes.HAPPY_VILLAGER;
            case LUZ -> ParticleTypes.END_ROD;
            case OSCURIDAD -> ParticleTypes.SQUID_INK;
            case SANGRE -> ParticleTypes.DAMAGE_INDICATOR;
            case ALMAS -> ParticleTypes.SOUL_FIRE_FLAME;
            case ESPACIO_TIEMPO -> ParticleTypes.PORTAL;
            case PROHIBIDA -> ParticleTypes.WITCH;
            case CRYSTAL -> ParticleTypes.END_ROD;
        };
    }

    private static void sound(ServerLevel level, Vec3 at, Element e) {
        SoundEvent sound = switch (e) {
            case FUEGO, TIERRA -> ModRegistry.SOUND_SPELL_FIRE.get();
            case AGUA, HIELO, VIENTO -> ModRegistry.SOUND_SPELL_FROST.get();
            case RAYO -> ModRegistry.SOUND_SPELL_ZAP.get();
            case OSCURIDAD, SANGRE, ALMAS, PROHIBIDA -> ModRegistry.SOUND_SPELL_DARK.get();
            case CRYSTAL -> ModRegistry.SOUND_DISCOVERY.get();
            default -> ModRegistry.SOUND_CAST.get();
        };
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 1f, 1f);
    }

    private static void say(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    private Magic() {}
}
