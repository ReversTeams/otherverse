package com.shermansplanet.otherverse.integrations.jei;
import net.minecraft.world.item.SpawnEggItem;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.*;
import com.shermansplanet.otherverse.artifacts.BiomeCodeAssigner;
import com.shermansplanet.otherverse.binding.FleshbindingManager;
import com.shermansplanet.otherverse.binding.IdolItem;
import com.shermansplanet.otherverse.binding.MobBindingInfluenceUtils;
import com.shermansplanet.otherverse.binding.MobTransfusions;
import com.shermansplanet.otherverse.registries.OtherverseItems;
import com.shermansplanet.otherverse.spirits.SpiritLabeler;
import com.shermansplanet.otherverse.spirits.SpiritTransfusions;
import com.shermansplanet.otherverse.spirits.Spirits;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import java.util.List;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import com.shermansplanet.otherverse.DistExecutor;
import com.shermansplanet.otherverse.net.PacketContext;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Supplier;

@JeiPlugin
public class OtherverseJeiPlugin implements IModPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static IRecipeRegistration registry;
    // 1.21 port: registration objects are locked once JEI (or TooManyRecipeViewers) finishes loading plugins.
    // Practice-world recipes usually arrive later (from the server), so they go through the runtime instead.
    private static boolean inRegistration = false;
    private static IJeiRuntime runtime;

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    private static <T> void add(RecipeType<T> type, List<T> recipes) {
        if (recipes.isEmpty()) return;
        try {
            if (inRegistration && registry != null) registry.addRecipes(type, recipes);
            else if (runtime != null) runtime.getRecipeManager().addRecipes(type, recipes);
            else LOGGER.warn("Pact Magic: no JEI registration or runtime available for {}", type.getUid());
        } catch (Exception e) {
            LOGGER.warn("Pact Magic: recipe viewer rejected {} recipes: {}", type.getUid(), e.toString());
        }
    }
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "jei_plugin");

    public static void handleWorldUpdate(PracticeWorldUpdateMessage msg, Supplier<PacketContext> ctx) {
        SpiritLabeler.SPIRIT_TYPE_OF.data = msg.spiritMappings();
        SpiritTransfusions.ALL_SPIRIT_TRANSFUSIONS.data = msg.spiritTransfusions();
        MobTransfusions.ALL_MOB_TRANSFUSIONS.data = msg.mobTransfusions();
        MobBindingInfluenceUtils.putFoodsAndInfluences(msg.bindings());
        MobBindingInfluenceUtils.mobSpirits = msg.mobSpirits();
        BiomeCodeAssigner.biomeCodes = msg.biomeCodes();
        PracticeWorldManager.worldSetUp = true;
        if (PracticeWorldManager.noJeiPending) {
            addPracticeRecipes();
        }
    }

    public static void tryAddEgg(IRecipeLayoutBuilder builder, ItemStack input) {
        if (!input.is(OtherverseItems.IDOL.get())) return;
        var egg = SpawnEggItem.byId(IdolItem.getType(input));
        if (egg == null) return;
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStack(egg.getDefaultInstance());
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(egg.getDefaultInstance());
    }

    private static final ISubtypeInterpreter<ItemStack> CUSTOM_DATA_SUBTYPES = new ISubtypeInterpreter<>() {
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            return stack.get(DataComponents.CUSTOM_DATA);
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            var data = stack.get(DataComponents.CUSTOM_DATA);
            return data == null ? "" : data.toString();
        }
    };

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // useNbtForSubtypes was removed in JEI 19: compare the custom_data component instead
        registration.registerSubtypeInterpreter(OtherverseItems.IDOL.get(), CUSTOM_DATA_SUBTYPES);
        registration.registerSubtypeInterpreter(OtherverseItems.CHALK.get(), CUSTOM_DATA_SUBTYPES);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(OtherverseItems.BIOME_BRAZIER.get(), BiomeCodeRecipeCategory.TYPE);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        registry.addRecipeCategories(
                new SpiritExtractionRecipeCategory(registry.getJeiHelpers().getGuiHelper()));
        registry.addRecipeCategories(
                new BindingRecipeCategory(registry.getJeiHelpers().getGuiHelper()));
        registry.addRecipeCategories(
                new TransfusionRecipeCategory(registry.getJeiHelpers().getGuiHelper()));
        registry.addRecipeCategories(
                new ColorTransfusionRecipeCategory(registry.getJeiHelpers().getGuiHelper()));
        registry.addRecipeCategories(
                new SmeltingTransfusionRecipeCategory(registry.getJeiHelpers().getGuiHelper()));
        registry.addRecipeCategories(
                new BiomeCodeRecipeCategory(registry.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        LOGGER.debug("REGISTERING RECIPES...");
        registry = r;
        if (!PracticeWorldManager.worldSetUp) {
            PracticeWorldManager.noJeiPending = true;
            return;
        }
        inRegistration = true;
        try {
            addPracticeRecipes();
        } finally {
            inRegistration = false;
        }
    }

    public static void addPracticeRecipes() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
        {
            LOGGER.debug("CLIENT CHECK");
            OtherverseClientPacketHandler.ensureRunOnClient(()-> {
                //debugPracticeRecipes();
                LOGGER.debug("ADDING PRACTICE RECIPES...");
                if (PracticeWorldManager.jeiInitialized) return;
                var colorRecipes = new ArrayList<TransfusionRecipe>();
                var smeltingRecipes = new ArrayList<TransfusionRecipe>();
                add(SpiritExtractionRecipeCategory.TYPE, SpiritLabeler.GenerateRecipes());
                add(TransfusionRecipeCategory.TYPE, SpiritTransfusions.GenerateRecipes(colorRecipes, smeltingRecipes));
                add(TransfusionRecipeCategory.TYPE, MobTransfusions.GenerateRecipes(smeltingRecipes));
                add(ColorTransfusionRecipeCategory.TYPE, colorRecipes);
                add(SmeltingTransfusionRecipeCategory.TYPE, smeltingRecipes);
                add(BindingRecipeCategory.TYPE, MobBindingInfluenceUtils.GenerateRecipes());
                add(BiomeCodeRecipeCategory.TYPE, BiomeCodeAssigner.GenerateRecipes());
                FleshbindingManager.addWoodTextures();
                LOGGER.debug("PRACTICE RECIPES ADDED");
                PracticeWorldManager.jeiInitialized = true;
                LOGGER.debug("JEI SET AS INITIALIZED");
            });
        });
    }

    private static void debugPracticeRecipes() {
        var pairs = new ArrayList<Pair<Integer, String>>();
        for (var spiritTransfusion : SpiritTransfusions.ALL_SPIRIT_TRANSFUSIONS.data.entrySet()) {
            var input = spiritTransfusion.getKey();
            for (var val : spiritTransfusion.getValue()) {
                if (val.spiritType() == Spirits.PHLOGISTON) continue;
                var output = val.output().getItem();
                pairs.add(debugRecipe(input, val.price(), output));
            }
        }
        for (var mobTransfusion : MobTransfusions.ALL_MOB_TRANSFUSIONS.data.entrySet()) {
            var input = mobTransfusion.getKey().item;
            for (var val : mobTransfusion.getValue()) {
                if (val.entityTypes().contains(EntityType.BLAZE)) continue;
                var output = val.destItem().getItem();
                pairs.add(debugRecipe(input, val.price(), output));
            }
        }
        pairs.sort(Comparator.comparingInt(Pair::getFirst));
        for (var pair : pairs) {
            LOGGER.debug("TRANSFUSION RECIPE DELTA (" + pair.getFirst() + "): " + pair.getSecond());
        }
    }

    private static Pair<Integer, String> debugRecipe(Item input, int price, Item output) {
        var inputSpirits = getSpiritCount(input);
        var outputSpirits = getSpiritCount(output);
        return new Pair<>(outputSpirits - inputSpirits - price, input + " (" + inputSpirits + ")  -(" + price + ")-> " + output + " (" + outputSpirits + ")");
    }

    private static int getSpiritCount(Item input) {
        var total = 0;
        for (var spiritAmount : SpiritLabeler.getSpiritsFor(input).entrySet()) {
            total += spiritAmount.getValue();
        }
        return total;
    }
}
