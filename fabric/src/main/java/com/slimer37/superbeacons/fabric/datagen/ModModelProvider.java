package com.slimer37.superbeacons.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelTemplates;
import com.slimer37.superbeacons.block.ModBlocks;
import com.slimer37.superbeacons.item.ModItems;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generator) {
        CustomBlockStateModelGenerator.createBeacon(ModBlocks.KILO_BEACON.asBlock(), generator);
        generator.createTrivialCube(ModBlocks.NETHER_STAR_BLOCK.asBlock());
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
    }

}
