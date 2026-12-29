package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.race.Race;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Rasgos 3D animados. Cada raza usa color principal (""), secundario ("_b") y brillo ("_g"). */
public class RaceLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final int FULL_BRIGHT = 15728880;
    private final RaceModels models = new RaceModels();

    private PoseStack pose;
    private MultiBufferSource buffers;
    private Race race;
    private int light;

    public RaceLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    private void main(String part) { draw(models.get(part), "", light); }
    private void alt(String part) { draw(models.get(part), "_b", light); }
    private void glow(String part) { draw(models.get(part), "_g", FULL_BRIGHT); }

    private void draw(ModelPart part, String suffix, int partLight) {
        ResourceLocation texture = new ResourceLocation(Eternia.MODID, "textures/entity/" + race.id() + suffix + ".png");
        part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), partLight, OverlayTexture.NO_OVERLAY);
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource source, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float headYaw, float headPitch) {
        ClientLooks.Look look = ClientLooks.get(player.getUUID());
        if (look == null || look.race() == null || player.isInvisible()) return;
        pose = stack;
        buffers = source;
        light = packedLight;
        race = look.race();

        boolean casting = System.currentTimeMillis() < look.castUntil();
        boolean airborne = !player.onGround() && !player.isInWater();
        float flap = Mth.sin(age * (airborne ? 0.55f : casting ? 0.7f : 0.07f)) * (airborne || casting ? 0.55f : 0.08f);
        float spread = casting ? 0.15f : airborne ? 0.3f : 1.0f;
        float sway = Mth.sin(age * 0.1f) * 0.25f + Mth.sin(limbSwing * 0.66f) * limbSwingAmount * 0.3f;
        float size = 1f + 0.12f * (look.stage() - 1);

        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        switch (race) {
            case HUMANO -> { main("circlet"); glow("gem"); }
            case ELFO -> { main("ears"); alt("leaf_crown"); }
            case ELFO_OSCURO -> { main("ears"); alt("hair"); glow("eyes"); }
            case DEMONIO -> { alt("horns"); glow("eyes"); }
            case DRAGONOIDE -> { alt("dragon_head"); glow("eyes"); }
            case BESTIA -> { main("animal_ears"); alt("snout"); }
            case NO_MUERTO -> { main("horns"); glow("eyes"); }
            case ENANO -> { main("beard"); alt("helmet"); main("helmet_horns"); }
            case ANGEL -> {
                pose.translate(0, -0.75 + Mth.sin(age * 0.07f) * 0.03, 0);
                ModelPart halo = models.get("halo");
                halo.yRot = age * 0.04f;
                draw(halo, "_g", FULL_BRIGHT);
            }
            case ESPIRITU -> glow("eyes");
        }
        pose.popPose();

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        switch (race) {
            case DEMONIO -> { wings("bat_bones", "bat_membrane", spread + flap, flap, size); tail(sway); alt("belt"); }
            case DRAGONOIDE -> { wings("bat_bones", "bat_membrane", spread + flap, flap, size * 1.1f); tail(sway); alt("spikes"); }
            case ANGEL -> { wings("angel_bones", "angel_feathers", spread + flap, flap, size); alt("belt"); }
            case BESTIA -> tail(sway * 1.8f);
            case NO_MUERTO -> { main("ribs"); glow("soul_core"); cape(limbSwingAmount, age, "_b"); }
            case HUMANO -> { cape(limbSwingAmount, age, "_b"); main("belt"); }
            case ELFO -> { cape(limbSwingAmount, age, "_b"); alt("belt"); }
            case ELFO_OSCURO -> { cape(limbSwingAmount, age, ""); glow("gem"); }
            case ENANO -> { alt("shoulders"); main("belt"); }
            case ESPIRITU -> {
                for (int i = 0; i < 5; i++) {
                    float angle = age * 0.08f + i * 6.2831855f / 5;
                    pose.pushPose();
                    pose.translate(Mth.cos(angle) * 0.75, 0.3 + Mth.sin(angle * 2) * 0.2, Mth.sin(angle) * 0.75);
                    pose.scale(size, size, size);
                    glow("wisp");
                    pose.popPose();
                }
                glow("soul_core");
            }
        }
        pose.popPose();

        if (race == Race.BESTIA || race == Race.DRAGONOIDE || race == Race.DEMONIO) {
            pose.pushPose();
            getParentModel().rightArm.translateAndRotate(pose);
            alt("claws_right");
            pose.popPose();
            pose.pushPose();
            getParentModel().leftArm.translateAndRotate(pose);
            alt("claws_left");
            pose.popPose();
        }
    }

    private void wings(String bones, String membrane, float open, float flap, float size) {
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 1.5 / 16, 2.0 / 16, 2.3 / 16);
            pose.scale(side * size, size, size);
            for (String name : new String[]{bones, membrane}) {
                ModelPart part = models.get(name);
                part.yRot = -open;
                part.zRot = -0.12f - flap * 0.35f;
                draw(part, name.equals(bones) ? "_b" : "", light);
            }
            pose.popPose();
        }
    }

    private void cape(float speed, float age, String suffix) {
        pose.pushPose();
        pose.translate(0, 0, 2.3 / 16);
        ModelPart cape = models.get("cape");
        cape.xRot = 0.08f + Math.min(1f, speed) * 0.9f + Mth.sin(age * 0.12f) * 0.04f;
        draw(cape, suffix, light);
        pose.popPose();
    }

    private void tail(float sway) {
        ModelPart tail = models.get("tail");
        tail.xRot = -0.6f;
        tail.yRot = sway;
        ModelPart mid = tail.getChild("mid");
        mid.yRot = sway;
        mid.getChild("tip").yRot = sway;
        draw(tail, "", light);
    }
}
