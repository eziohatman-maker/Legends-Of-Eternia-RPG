package com.eternia.legends.entity;

import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;

/** Controladores comunes: reposo, caminar, morir y ataque disparado desde el servidor. */
public final class GeckoAnims {
    public static <T extends LivingEntity & GeoEntity> void register(
            T entity, String name, AnimatableManager.ControllerRegistrar controllers) {
        RawAnimation idle = RawAnimation.begin().thenLoop("animation." + name + ".idle");
        RawAnimation walk = RawAnimation.begin().thenLoop("animation." + name + ".walk");
        RawAnimation death = RawAnimation.begin().thenPlayAndHold("animation." + name + ".death");
        RawAnimation attack = RawAnimation.begin().thenPlay("animation." + name + ".attack");

        controllers.add(new AnimationController<>(entity, "main", 4, state -> state.setAndContinue(
                entity.isDeadOrDying() ? death : state.isMoving() ? walk : idle)));
        controllers.add(new AnimationController<>(entity, "attack", 2,
                state -> software.bernie.geckolib.core.object.PlayState.STOP)
                .triggerableAnim("attack", attack));
    }

    private GeckoAnims() {}
}
