package com.shermansplanet.otherverse.binding;
import net.minecraft.core.registries.BuiltInRegistries;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LootHelper extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new com.google.gson.GsonBuilder().create(); // only reads raw JSON
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final HashMap<Item, List<EntityType<?>>> entitiesThatDropItem = new HashMap<>();

    public LootHelper() {
        super(GSON, "loot_table"); // folder renamed in 1.21
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager, ProfilerFiller filler) {
        entitiesThatDropItem.clear();
        for (var et : BuiltInRegistries.ENTITY_TYPE) {
            var dropCount = 0;
            var lootTable = map.get(et.getDefaultLootTable().location());
            if (lootTable == null) {
                continue;
            }
            JsonObject table = lootTable.getAsJsonObject();
            if (!table.has("pools")) {
                continue;
            }
            for (var pool : table.get("pools").getAsJsonArray()) {
                if (!pool.getAsJsonObject().has("entries")) {
                    continue;
                }
                for (var entry : pool.getAsJsonObject().get("entries").getAsJsonArray()) {
                    if (!entry.getAsJsonObject().get("type").getAsString().equals("minecraft:item")) {
                        continue;
                    }
                    var name = entry.getAsJsonObject().get("name").getAsString();
                    var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(name));
                    addItemToType(item, et);
                    dropCount++;
                }
            }
        }
        for (var item : BuiltInRegistries.ITEM) {
            if (item.getDefaultInstance().is(ItemTags.WOOL)) addItemToType(item, EntityType.SHEEP);
        }
    }

    private void addItemToType(Item item, EntityType et) {
        if (!entitiesThatDropItem.containsKey(item)) {
            entitiesThatDropItem.put(item, new ArrayList<>());
        }
        entitiesThatDropItem.get(item).add(et);
    }

}
