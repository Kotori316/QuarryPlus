package com.yogpc.qp.data

import com.yogpc.qp.machine.exp.ExpModuleItem
import com.yogpc.qp.machine.marker.{ChunkMarkerBlock, FlexibleMarkerBlock}
import com.yogpc.qp.machine.module.{FilterModuleItem, RepeatTickModuleItem}
import com.yogpc.qp.machine.quarry.{QuarryBlock, SolidFuelQuarryBlock}
import com.yogpc.qp.recipe.{FilterModuleExpandRecipe, InstallBedrockModuleRecipe}
import com.yogpc.qp.{PlatformAccess, QuarryPlus}
import net.minecraft.advancements.Advancement
import net.minecraft.core.registries.{BuiltInRegistries, Registries}
import net.minecraft.data.recipes.{RecipeCategory, RecipeProvider}
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.{Identifier, ResourceKey}
import net.minecraft.world.item.crafting.{Ingredient, Recipe as McRecipe}
import net.minecraft.world.item.{Item, Items}

class Recipe(ingredientProvider: IngredientProvider, recipeContext: BootstrapContext[McRecipe[?]], advancementContext: BootstrapContext[Advancement]) extends RecipeProvider(recipeContext, advancementContext) {
  given BootstrapContext[McRecipe[?]] = recipeContext

  given BootstrapContext[Advancement] = advancementContext

  private val ip = ingredientProvider

  override def buildRecipes(): Unit = {
    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects.markerBlock.get)
      .define('g', ip.glowStoneDust)
      .define('l', ip.lapis)
      .define('r', Items.REDSTONE_TORCH)
      .pattern("glg")
      .pattern("lrl")
      .pattern("gl ")
      .unlockedBy(Items.REDSTONE_TORCH)
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().flexibleMarkerBlock().get())
      .define('g', Items.DYE.green())
      .define('m', PlatformAccess.getAccess.registerObjects.markerBlock.get)
      .pattern("ggg")
      .pattern("mmm")
      .unlockedBy(PlatformAccess.getAccess.registerObjects.markerBlock.get)
      .unlockedBy(Items.DYE.green())
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().flexibleMarkerBlock().get())
      .define('g', Items.DYE.green())
      .define('m', PlatformAccess.getAccess.registerObjects.chunkMarkerBlock.get)
      .pattern("ggg")
      .pattern(" m ")
      .unlockedBy(PlatformAccess.getAccess.registerObjects.chunkMarkerBlock.get)
      .unlockedBy(Items.DYE.green())
      .save(output, modLocKey(FlexibleMarkerBlock.NAME + "_from_" + ChunkMarkerBlock.NAME))

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().chunkMarkerBlock().get())
      .define('r', ip.redStoneDust)
      .define('m', PlatformAccess.getAccess.registerObjects.markerBlock.get)
      .pattern("rrr")
      .pattern("mmm")
      .unlockedBy(PlatformAccess.getAccess.registerObjects.markerBlock.get)
      .unlockedBy(Items.REDSTONE)
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().chunkMarkerBlock().get())
      .define('r', ip.redStoneDust)
      .define('m', PlatformAccess.getAccess.registerObjects.flexibleMarkerBlock.get)
      .pattern("rrr")
      .pattern(" m ")
      .unlockedBy(PlatformAccess.getAccess.registerObjects.flexibleMarkerBlock.get)
      .unlockedBy(Items.REDSTONE)
      .save(output, modLocKey(ChunkMarkerBlock.NAME + "_from_" + FlexibleMarkerBlock.NAME))

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().moverBlock().get())
      .define('d', ip.diamond)
      .define('a', Items.ANVIL)
      .define('g', ip.goldIngot)
      .define('i', ip.ironIngot)
      .define('o', ip.obsidian)
      .define('m', ip.marker)
      .pattern("md ")
      .pattern("igi")
      .pattern("aoa")
      .unlockedBy(Items.ANVIL)
      .unlockedBy(ip.markerTag)
      .unlockedBy(ip.obsidianTag)
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().quarryBlock().get())
      .define('D', Items.DROPPER)
      .define('R', ip.redStoneBlock)
      .define('g', ip.pickaxeForQuarry)
      .define('i', ip.ironIngot)
      .define('o', ip.obsidian)
      .define('m', ip.marker)
      .pattern("ioi")
      .pattern("gDg")
      .pattern("iRm")
      .unlockedBy(ip.markerTag)
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().quarryBlock().get())
      .define('Q', PlatformAccess.getAccess.registerObjects().solidFuelQuarryBlock().get())
      .define('D', Items.DROPPER)
      .define('g', ip.pickaxeForQuarry)
      .define('R', ip.redStoneBlock)
      .define('r', ip.redStoneDust)
      .define('o', ip.obsidian)
      .pattern("DgD")
      .pattern("oQo")
      .pattern("RrR")
      .unlockedBy(PlatformAccess.getAccess.registerObjects().solidFuelQuarryBlock().get())
      .save(recipeOutput, modLocKey(QuarryBlock.NAME + "_from_" + SolidFuelQuarryBlock.NAME))

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().solidFuelQuarryBlock().get())
      .define('D', Items.FURNACE)
      .define('R', ip.redStoneDust)
      .define('g', ip.pickaxeForQuarry)
      .define('i', ip.ironIngot)
      .define('o', Items.REDSTONE_TORCH)
      .define('m', ip.marker)
      .pattern("igi")
      .pattern("oDo")
      .pattern("iRm")
      .unlockedBy(ip.markerTag)
      .unlockedBy(Items.FURNACE)
      .save(recipeOutput)

    shaped(RecipeCategory.MISC, quarryItem("status_checker"))
      .define('g', ip.glass)
      .define('i', ip.ironIngot)
      .define('m', ip.marker)
      .pattern("ggg")
      .pattern("imi")
      .unlockedBy(ip.markerTag)
      .save(output)

    shaped(RecipeCategory.MISC, quarryItem("y_setter"))
      .define('g', ip.glass)
      .define('i', ip.lapis)
      .define('m', ip.marker)
      .pattern("ggg")
      .pattern("imi")
      .unlockedBy(ip.markerTag)
      .save(output)

    shaped(RecipeCategory.MISC, quarryItem("pump_module"))
      .define('g', ip.glass)
      .define('d', Items.DYE.green())
      .define('b', Items.LAVA_BUCKET)
      .define('r', ip.redStoneDust)
      .define('G', ip.goldBlock)
      .define('m', ip.marker)
      .pattern("dgd")
      .pattern("gbg")
      .pattern("rGm")
      .unlockedBy(Items.DYE.green())
      .unlockedBy(ip.markerTag)
      .save(ip.pumpModuleRecipeOutput(output))

    val bedrockModule = quarryItem("remove_bedrock_module")
    {
      val builder = shaped(RecipeCategory.MISC, bedrockModule)
      builder
        .define('o', ip.obsidian)
        .define('m', ip.marker)
      if (PlatformAccess.getAccess.platformName().isFabric) {
        builder
          .pattern("ooo")
          .pattern(" m ")
          .pattern(" m ")
      } else {
        builder
          .define('d', ip.diamondBlock)
          .pattern("ooo")
          .pattern("dmd")
          .pattern("dmd")
      }
      builder
        .unlockedBy(PlatformAccess.getAccess.registerObjects().quarryBlock().get())
        .unlockedBy(ip.obsidianTag)
        .save(output)
    }

    shaped(RecipeCategory.MISC, quarryItem(ExpModuleItem.NAME))
      .define('h', Items.HAY_BLOCK)
      .define('e', ip.enderPearl)
      .define('G', ip.goldBlock)
      .define('m', ip.marker)
      .define('p', Items.POTION)
      .pattern("epe")
      .pattern("mhp")
      .pattern("GhG")
      .unlockedBy(ip.markerTag)
      .save(ip.expModuleRecipeOutput(output))

    shaped(RecipeCategory.MISC, quarryItem(ExpModuleItem.NAME))
      .define('h', Items.HAY_BLOCK)
      .define('e', ip.enderPearl)
      .define('G', ip.goldBlock)
      .define('D', ip.diamondBlock)
      .define('m', ip.marker)
      .define('p', Items.GLASS_BOTTLE)
      .pattern("epe")
      .pattern("mhp")
      .pattern("GhD")
      .unlockedBy(ip.markerTag)
      .save(ip.expModuleRecipeOutput(output), ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(QuarryPlus.modID, ExpModuleItem.NAME + "_from_empty_bottle")))

    InstallBedrockModuleRecipe.builder(PlatformAccess.getAccess.registerObjects().quarryBlock().get())
      .unlockedBy("has_bedrock_module", has(bedrockModule))
      .save(ip.installBedrockModuleQuarryRecipeOutput(output), ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(QuarryPlus.modID, "install_bedrock_module_quarry")))

    shaped(RecipeCategory.MISC, quarryItem(RepeatTickModuleItem.NAME))
      .define('a', ip.amethyst)
      .define('p', Items.PRISMARINE_SHARD)
      .define('m', ip.marker)
      .define('w', Ingredient.of(Items.DRAGON_BREATH))
      .pattern("apa")
      .pattern("pwp")
      .pattern("apm")
      .unlockedBy(ip.markerTag)
      .save(ip.repeatTickModuleRecipeOutput(output))

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().advQuarryBlock().get())
      .define('d', ip.diamondBlock)
      .define('e', ip.emeraldBlock)
      .define('q', PlatformAccess.getAccess.registerObjects().quarryBlock().get())
      .define('i', Items.ENDER_EYE)
      .define('h', Items.DRAGON_HEAD)
      .define('s', ip.netherStar)
      .pattern("dhd")
      .pattern("qsq")
      .pattern("eie")
      .unlockedBy(PlatformAccess.getAccess.registerObjects().quarryBlock().get())
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().advPumpBlock().get())
      .define('i', ip.ironIngot)
      .define('b', Items.BUCKET)
      .define('r', ip.redStoneDust)
      .define('d', ip.diamond)
      .define('m', ip.marker)
      .pattern("ibi")
      .pattern("rdr")
      .pattern("imi")
      .unlockedBy(ip.markerTag)
      .save(output)

    val bookIngredient = Ingredient.of(Items.BOOK, Items.ENCHANTED_BOOK, Items.WRITABLE_BOOK, Items.WRITTEN_BOOK)
    val filterModule = quarryItem(FilterModuleItem.NAME)
    shapeless(RecipeCategory.MISC, filterModule)
      .requires(bookIngredient)
      .requires(bookIngredient)
      .requires(ip.enderPearl)
      .requires(ip.marker)
      .unlockedBy(ip.markerTag)
      .save(ip.filterModuleRecipeOutput(output))

    FilterModuleExpandRecipe.builder()
      .unlockedBy("has_filter_module", has(filterModule))
      .save(ip.filterModuleRecipeOutput(output))

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().placerBlock().get())
      .define('D', Items.DISPENSER)
      .define('R', ip.redStoneDust)
      .define('I', ip.ironIngot)
      .define('M', Items.MOSSY_COBBLESTONE)
      .define('G', ip.goldIngot)
      .define('m', ip.marker)
      .pattern("GDG")
      .pattern("MRM")
      .pattern("MIm")
      .unlockedBy(Items.DISPENSER)
      .save(output)

    shaped(RecipeCategory.MISC, PlatformAccess.getAccess.registerObjects().remotePlacerBlock().get())
      .define('e', ip.enderPearl)
      .define('i', ip.ironIngot)
      .define('d', ip.diamond)
      .define('p', PlatformAccess.getAccess.registerObjects().placerBlock().get())
      .pattern("eie")
      .pattern("dpd")
      .unlockedBy(PlatformAccess.getAccess.registerObjects().placerBlock().get())
      .save(output)
  }

  private def quarryItem(name: String): Item = {
    BuiltInRegistries.ITEM.getValue(modLoc(name))
  }

  private def modLoc(name: String): Identifier = {
    Identifier.fromNamespaceAndPath(QuarryPlus.modID, name)
  }

  private def modLocKey(name: String): ResourceKey[McRecipe[?]] = {
    ResourceKey.create(Registries.RECIPE, modLoc(name))
  }
}
