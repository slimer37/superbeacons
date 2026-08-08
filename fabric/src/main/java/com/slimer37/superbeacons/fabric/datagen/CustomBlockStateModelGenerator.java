package com.slimer37.superbeacons.fabric.datagen;

import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Optional;

import static com.slimer37.superbeacons.SuperBeacons.id;

public class CustomBlockStateModelGenerator {
    public static final ModelTemplate BEACON = block("super_beacon");

    private static ModelTemplate block(String parent, TextureSlot... requiredTextureKeys) {
        return new ModelTemplate(Optional.of(id("block/" + parent)), Optional.empty(), requiredTextureKeys);
    }

    public static void createBeacon(Block beaconBlock, BlockModelGenerators generator) {
        ResourceLocation modelId = ModelLocationUtils.getModelLocation(beaconBlock);
        generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(beaconBlock, Variant.variant().with(VariantProperties.MODEL, modelId)));

        BEACON.create(beaconBlock,
                new TextureMapping().putForced(CustomTextureSlots.BEACON_BASE, TextureMapping.getBlockTexture(Blocks.NETHERITE_BLOCK)),
                generator.modelOutput);
    }
}
