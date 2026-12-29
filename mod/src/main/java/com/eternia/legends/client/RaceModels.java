package com.eternia.legends.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Geometria en pixeles. Cabeza: x -4..4, y -8..0. Torso: y 0..12, z -2..2 (espalda = +z).
 * Brazo: x -3..1 (derecho), y -2..10. La y positiva va hacia abajo.
 */
public class RaceModels {
    private final ModelPart baked;
    private final MeshDefinition mesh = new MeshDefinition();

    RaceModels() {
        add("ears", cubes()
                .addBox(4, -5, -1, 2, 2, 1).addBox(6, -6, -1, 2, 2, 1).addBox(8, -7.5f, -1, 1, 2, 1)
                .addBox(-6, -5, -1, 2, 2, 1).addBox(-8, -6, -1, 2, 2, 1).addBox(-9, -7.5f, -1, 1, 2, 1));
        add("leaf_crown", cubes()
                .addBox(-4.6f, -7.5f, -4.6f, 9, 1, 1).addBox(-4.6f, -7.5f, -4, 1, 1, 8).addBox(3.6f, -7.5f, -4, 1, 1, 8)
                .addBox(-3.5f, -9, -4.8f, 2, 2, 0).addBox(-1, -10, -4.8f, 2, 3, 0).addBox(1.5f, -9, -4.8f, 2, 2, 0));
        add("hair", cubes()
                .addBox(-4.5f, -8.6f, -4.5f, 9, 2, 9).addBox(-4.5f, -7, 3.6f, 9, 11, 1)
                .addBox(-4.7f, -7, 0, 1, 9, 4).addBox(3.7f, -7, 0, 1, 9, 4));
        add("horns", cubes()
                .addBox(2, -10, -4, 3, 3, 3).addBox(3.5f, -12, -3, 2, 3, 2).addBox(4.5f, -15, -2, 1, 3, 1)
                .addBox(4.5f, -16, -3, 1, 1, 1)
                .addBox(-5, -10, -4, 3, 3, 3).addBox(-5.5f, -12, -3, 2, 3, 2).addBox(-5.5f, -15, -2, 1, 3, 1)
                .addBox(-5.5f, -16, -3, 1, 1, 1));
        add("dragon_head", cubes()
                .addBox(2, -9, -1, 2, 2, 4).addBox(2.5f, -10, 2, 1, 2, 4).addBox(-4, -9, -1, 2, 2, 4)
                .addBox(-3.5f, -10, 2, 1, 2, 4).addBox(-1, -10, -3, 2, 2, 2).addBox(-1, -10, 1, 2, 2, 2)
                .addBox(-3, -3, -5.5f, 6, 2, 2));
        add("animal_ears", cubes()
                .addBox(1.5f, -11, -2, 3, 3, 1).addBox(2.5f, -13, -2, 2, 2, 1)
                .addBox(-4.5f, -11, -2, 3, 3, 1).addBox(-4.5f, -13, -2, 2, 2, 1));
        add("snout", cubes().addBox(-2, -3, -6, 4, 3, 2));
        add("beard", cubes()
                .addBox(-4.3f, -3, -5, 8.6f, 4, 1).addBox(-3, 1, -5.2f, 6, 3, 1)
                .addBox(-3, 4, -5.2f, 2, 4, 1).addBox(1, 4, -5.2f, 2, 4, 1));
        add("helmet", cubes()
                .addBox(-4.6f, -9, -4.6f, 9.2f, 3, 9.2f).addBox(-0.7f, -6, -5, 1.4f, 3, 1));
        add("helmet_horns", cubes()
                .addBox(4.5f, -8, -1, 3, 2, 2).addBox(6.5f, -11, -1, 1, 3, 2)
                .addBox(-7.5f, -8, -1, 3, 2, 2).addBox(-7.5f, -11, -1, 1, 3, 2));
        add("circlet", cubes()
                .addBox(-4.5f, -7, -4.6f, 9, 1, 1).addBox(-4.6f, -7, -4, 1, 1, 8).addBox(3.6f, -7, -4, 1, 1, 8));
        add("gem", cubes().addBox(-1, -8, -5, 2, 2, 1));
        add("eyes", cubes()
                .addBox(-3, -4, -4.2f, 2, 1, 0).addBox(1, -4, -4.2f, 2, 1, 0));
        add("halo", cubes()
                .addBox(-3, 0, -5, 6, 1, 1).addBox(-3, 0, 4, 6, 1, 1).addBox(-5, 0, -3, 1, 1, 6)
                .addBox(4, 0, -3, 1, 1, 6).addBox(-4, 0, -4, 1, 1, 1).addBox(3, 0, -4, 1, 1, 1)
                .addBox(-4, 0, 3, 1, 1, 1).addBox(3, 0, 3, 1, 1, 1));

        // Alas: armazon (huesos) y membrana o plumas por separado.
        add("bat_bones", cubes()
                .addBox(0, -5, 0, 9, 2, 1).addBox(8, -8, 0, 8, 2, 1).addBox(15, -9, 0, 6, 1, 1)
                .addBox(8, -7, 0, 1, 10, 1).addBox(15, -8, 0, 1, 11, 1).addBox(20, -9, 0, 1, 8, 1));
        add("bat_membrane", cubes()
                .addBox(1, -3, 0.5f, 7, 11, 0).addBox(9, -6, 0.5f, 6, 12, 0).addBox(16, -8, 0.5f, 4, 10, 0)
                .addBox(2, 8, 0.5f, 3, 2, 0).addBox(10, 6, 0.5f, 3, 2, 0));
        add("angel_bones", cubes().addBox(0, -5, 0, 8, 3, 2).addBox(7, -8, 0, 8, 3, 2).addBox(14, -9, 0, 7, 2, 1));
        add("angel_feathers", cubes()
                .addBox(1, -2, 0.2f, 3, 8, 0).addBox(3, -2, 0.5f, 3, 11, 0).addBox(6, -3, 0.8f, 3, 13, 0)
                .addBox(8, -5, 0.2f, 3, 15, 0).addBox(10, -5, 0.5f, 3, 13, 0).addBox(12, -6, 0.8f, 3, 12, 0)
                .addBox(14, -7, 0.2f, 3, 11, 0).addBox(16, -8, 0.5f, 3, 9, 0).addBox(18, -8, 0.8f, 3, 6, 0));

        add("cape", cubes().addBox(-4.5f, 0, 0, 9, 16, 0.5f));
        add("spikes", cubes()
                .addBox(-0.5f, 1, 2, 1, 2, 2).addBox(-0.5f, 4, 2, 1, 2, 3).addBox(-0.5f, 7, 2, 1, 2, 2));
        add("ribs", cubes()
                .addBox(-3.5f, 2, -2.4f, 7, 1, 0).addBox(-3.5f, 4, -2.4f, 7, 1, 0)
                .addBox(-3, 6, -2.4f, 6, 1, 0).addBox(-0.5f, 1, -2.5f, 1, 8, 0));
        add("soul_core", cubes().addBox(-1.5f, 3, -2.6f, 3, 3, 0));
        add("shoulders", cubes()
                .addBox(3.5f, -1, -3, 6, 3, 6).addBox(-9.5f, -1, -3, 6, 3, 6));
        add("belt", cubes().addBox(-4.4f, 9, -2.4f, 8.8f, 2, 4.8f));
        add("claws_right", cubes().addBox(-3, 10, -2, 1, 3, 1).addBox(-1.5f, 10, -2, 1, 3, 1).addBox(0, 10, -2, 1, 3, 1));
        add("claws_left", cubes().addBox(-1, 10, -2, 1, 3, 1).addBox(0.5f, 10, -2, 1, 3, 1).addBox(2, 10, -2, 1, 3, 1));
        add("wisp", cubes().addBox(-1, -1, -1, 2, 2, 2).addBox(-0.5f, -2, -0.5f, 1, 1, 1));

        PartDefinition tail = mesh.getRoot().addOrReplaceChild("tail",
                cubes().addBox(-1.5f, -1.5f, 0, 3, 3, 6), PartPose.offset(0, 11, 2));
        PartDefinition mid = tail.addOrReplaceChild("mid",
                cubes().addBox(-1, -1, 0, 2, 2, 6), PartPose.offset(0, 0, 6));
        mid.addOrReplaceChild("tip",
                cubes().addBox(-0.5f, -0.5f, 0, 1, 1, 5).addBox(-1.5f, -1, 4, 3, 2, 3), PartPose.offset(0, 0, 6));

        baked = LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    ModelPart get(String name) { return baked.getChild(name); }

    private static CubeListBuilder cubes() { return CubeListBuilder.create().texOffs(0, 0); }

    private void add(String name, CubeListBuilder cubes) {
        mesh.getRoot().addOrReplaceChild(name, cubes, PartPose.ZERO);
    }
}
