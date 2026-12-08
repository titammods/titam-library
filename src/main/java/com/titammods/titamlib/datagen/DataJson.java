package com.titammods.titamlib.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.Map;

public class DataJson {

    public static final String CONDITIONS = "neoforge:conditions";

    private DataJson() {}

    public static JsonArray array(List<String> values) {
        JsonArray array = new JsonArray();
        for (String value : values) array.add(value);
        return array;
    }

    public static JsonObject object(Map<String, String> values) {
        JsonObject json = new JsonObject();
        values.forEach(json::addProperty);
        return json;
    }

    public static JsonObject item(String id, int count) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("count", count);
        return json;
    }

    public static JsonObject item(String id, int count, JsonObject components) {
        JsonObject json = item(id, count);
        json.add("components", components);
        return json;
    }

    public static JsonObject fluid(String id, int amount) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("amount", amount);
        return json;
    }

    public static JsonObject modLoaded(String modId) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "neoforge:mod_loaded");
        json.addProperty("modid", modId);
        return json;
    }

    public static JsonObject or(List<JsonObject> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        JsonObject json = new JsonObject();
        json.addProperty("type", "neoforge:or");
        json.add("values", array);
        return json;
    }

    public static JsonObject anyModLoaded(List<String> modIds) {
        return modIds.size() == 1 ? modLoaded(modIds.get(0)) : or(modIds.stream().map(DataJson::modLoaded).toList());
    }

    public static JsonObject withConditions(JsonObject json, List<JsonObject> conditions) {
        if (conditions.isEmpty()) return json;
        JsonArray array = new JsonArray();
        conditions.forEach(array::add);
        json.add(CONDITIONS, array);
        return json;
    }

    public static JsonObject shaped(List<String> rows, Map<String, String> key, JsonObject result) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:crafting_shaped");
        json.addProperty("category", "misc");
        json.add("pattern", array(rows));
        json.add("key", object(key));
        json.add("result", result);
        return json;
    }

    public static JsonObject shapeless(List<String> ingredients, JsonObject result) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:crafting_shapeless");
        json.addProperty("category", "misc");
        json.add("ingredients", array(ingredients));
        json.add("result", result);
        return json;
    }

    public static JsonObject stonecutting(String ingredient, JsonObject result) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:stonecutting");
        json.addProperty("ingredient", ingredient);
        json.add("result", result);
        return json;
    }

    public static JsonObject componentsIngredient(String item, JsonObject components) {
        JsonObject json = new JsonObject();
        json.addProperty("neoforge:ingredient_type", "neoforge:components");
        json.add("components", components);
        json.addProperty("items", item);
        json.addProperty("strict", false);
        return json;
    }

    public static JsonObject blockSelfDrop(String block) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", block);
        JsonArray entries = new JsonArray();
        entries.add(entry);

        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:survives_explosion");
        JsonArray conditions = new JsonArray();
        conditions.add(condition);

        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("entries", entries);
        pool.add("conditions", conditions);
        JsonArray pools = new JsonArray();
        pools.add(pool);

        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:block");
        json.add("pools", pools);
        return json;
    }

    public static JsonObject tag(List<String> values) {
        JsonObject json = new JsonObject();
        json.add("values", array(values));
        return json;
    }

    public static JsonObject model(String parent, Map<String, String> textures) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", parent);
        json.add("textures", object(textures));
        return json;
    }

    public static JsonObject layeredModel(String parent, List<String> layers) {
        JsonObject textures = new JsonObject();
        for (int i = 0; i < layers.size(); i++) textures.addProperty("layer" + i, layers.get(i));
        JsonObject json = new JsonObject();
        json.addProperty("parent", parent);
        json.add("textures", textures);
        return json;
    }

    public static JsonObject tint(String type, int index) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.addProperty("index", index);
        return json;
    }

    public static JsonObject clientModel(String model, List<JsonObject> tints) {
        JsonObject inner = new JsonObject();
        inner.addProperty("type", "minecraft:model");
        inner.addProperty("model", model);
        if (!tints.isEmpty()) {
            JsonArray array = new JsonArray();
            tints.forEach(array::add);
            inner.add("tints", array);
        }
        JsonObject json = new JsonObject();
        json.add("model", inner);
        return json;
    }

    public static JsonObject clientModel(String model) {
        return clientModel(model, List.of());
    }

    public static JsonObject clientSpecial(String base, String specialType) {
        JsonObject special = new JsonObject();
        special.addProperty("type", specialType);
        JsonObject inner = new JsonObject();
        inner.addProperty("type", "minecraft:special");
        inner.addProperty("base", base);
        inner.add("model", special);
        JsonObject json = new JsonObject();
        json.add("model", inner);
        return json;
    }
}
