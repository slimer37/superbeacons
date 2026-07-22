package com.slimer37.superbeacons.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.slimer37.superbeacons.SuperBeacons;
import com.slimer37.superbeacons.block.ModBlocks;
import com.slimer37.superbeacons.item.ModItems;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;
import static net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    public void buildRecipes(RecipeOutput exporter) {
        shaped(RecipeCategory.MISC, ModBlocks.KILO_BEACON)
                .pattern("GGG")
                .pattern("G#G")
                .pattern("NNN")
                .define('#', ModBlocks.NETHER_STAR_BLOCK)
                .define('G', Items.GLASS)
                .define('N', Items.NETHERITE_BLOCK)
                .unlockedBy(getHasName(ModBlocks.NETHER_STAR_BLOCK), has(ModBlocks.NETHER_STAR_BLOCK))
                .save(exporter);

        shaped(RecipeCategory.MISC, ModBlocks.NETHER_STAR_BLOCK)
                .pattern("SSS")
                .pattern("SSS")
                .pattern("SSS")
                .define('S', Items.NETHER_STAR)
                .unlockedBy(getHasName(Items.NETHER_STAR), has(Items.NETHER_STAR))
                .save(exporter, "compress_nether_star_block");

        shapeless(RecipeCategory.MISC, Items.NETHER_STAR, 9)
                .requires(ModBlocks.NETHER_STAR_BLOCK)
                .unlockedBy(getHasName(ModBlocks.NETHER_STAR_BLOCK), has(ModBlocks.NETHER_STAR_BLOCK))
                .save(exporter, "decompress_nether_star_block");
    }

    @Override
    public String getName() {
        return SuperBeacons.MOD_ID;
    }
}
