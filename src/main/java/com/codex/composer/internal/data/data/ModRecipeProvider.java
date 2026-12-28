package com.codex.composer.internal.data.data;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancement.Advancement;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.book.RecipeCategory;

import static net.minecraft.advancement.criterion.InventoryChangedCriterion.Conditions.items;
import static net.minecraft.item.Items.*;
import static com.codex.composer.internal.registry.ModItems.PLUSHIE;

//? if <=1.20.1 {
/*import net.minecraft.data.server.recipe.CookingRecipeJsonBuilder;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.server.recipe.RecipeJsonProvider;

import java.util.function.Consumer;
*///? } else if <=1.21.3 {
/*import net.minecraft.data.server.recipe.CookingRecipeJsonBuilder;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;

import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;
*///? } else {
import net.minecraft.data.recipe.CookingRecipeJsonBuilder;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.ShapedRecipeJsonBuilder;

import java.util.concurrent.CompletableFuture;
import net.minecraft.data.recipe.RecipeGenerator;
//?}

//? if =1.21.3
//import net.minecraft.data.server.recipe.RecipeGenerator;

//? if >=1.21.3
import net.minecraft.registry.RegistryKeys;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;

public class ModRecipeProvider extends FabricRecipeProvider {
    //? if <=1.20.4 {
    /*public ModRecipeProvider(FabricDataOutput output) {
        super(output);
    }
    *///? } else {
    public ModRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> completableFuture) {
        super(output, completableFuture);
    }

    @Override
    public String getName() {
        return "Recipes";
    }
    //?}

    @Override
    //? if <=1.20.1 {
    /*public void generate(Consumer<RecipeJsonProvider> exporter) {
    *///? } elif <1.21.3 {
    /*public void generate(RecipeExporter exporter) {
    *///? } elif <26.3 {
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registries, RecipeExporter exporter) {
    //?} else {
    /*protected RecipeGenerator createRecipeProvider(RegistryWrapper.WrapperLookup registries, Registerable<Recipe<?>> recipes, Registerable<Advancement> advancements) {
    *///? }
        //? if >=1.21.3 {
        //~ if >=26.3 'registries' -> 'recipes'
        //~ if >=26.3 'exporter' -> 'advancements'
        return new RecipeGenerator(registries, exporter) {
            @Override
            public void generate() {
                ShapedRecipeJsonBuilder.create(registries.getOrThrow(RegistryKeys.ITEM), RecipeCategory.DECORATIONS, PLUSHIE)
                        //? } else {
                        /*ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, PLUSHIE)
                         *///? }
                        .pattern("WBW")
                        .pattern("NBP")
                        .pattern("P N")
                        .input('B', BLACK_WOOL)
                        .input('P', PURPLE_WOOL)
                        .input('W', WHITE_WOOL)
                        .input('N', BROWN_WOOL)
                        .criterion("has_wool", items(BLACK_WOOL, PURPLE_WOOL, WHITE_WOOL, BROWN_WOOL))
                        .offerTo(exporter);

                CookingRecipeJsonBuilder.createCampfireCooking(
                        Ingredient.ofItems(PLUSHIE),
                        RecipeCategory.MISC,
                        /*? if <=1.20.1 { *//*AIR*//*? } else { */PLUSHIE/*? }*/,
                        0f,
                        10
                ).criterion("has_plush", items(PLUSHIE)).offerTo(exporter, "cook_plush");

            //? if >=1.21.3 {
            }};
            //? }
    }
}
