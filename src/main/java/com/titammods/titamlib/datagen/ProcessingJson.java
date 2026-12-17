package com.titammods.titamlib.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.Map;

public class ProcessingJson {

    public static final String HEATED = "heated";
    public static final String SUPERHEATED = "superheated";

    private ProcessingJson() {}

    public static JsonArray array(JsonElement... values) {
        JsonArray array = new JsonArray();
        for (JsonElement value : values) array.add(value);
        return array;
    }

    public static JsonArray array(List<? extends JsonElement> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }

    public static JsonObject recipe(String type, JsonArray ingredients, JsonArray results) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        json.add("ingredients", ingredients);
        json.add("results", results);
        return json;
    }

    public static JsonObject heat(JsonObject json, String heat) {
        json.addProperty("heat_requirement", heat);
        return json;
    }

    public static JsonObject heated(JsonObject json) {
        return heat(json, HEATED);
    }

    public static JsonObject superheated(JsonObject json) {
        return heat(json, SUPERHEATED);
    }

    public static JsonObject time(JsonObject json, int ticks) {
        json.addProperty("processing_time", ticks);
        return json;
    }

    public static JsonObject item(String value) {
        return DataJson.ingredient(value);
    }

    public static JsonObject fluid(String value, int amount) {
        JsonObject json = new JsonObject();
        if (value.startsWith("#")) {
            json.addProperty("type", "neoforge:tag");
            json.addProperty("amount", amount);
            json.addProperty("tag", value.substring(1));
        } else {
            json.addProperty("type", "neoforge:single");
            json.addProperty("amount", amount);
            json.addProperty("fluid", value);
        }
        return json;
    }

    public static JsonObject fluid(String fluid, int amount, JsonObject components) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "neoforge:components");
        json.addProperty("amount", amount);
        json.add("components", components);
        json.addProperty("fluids", fluid);
        return json;
    }

    public static JsonObject result(String id) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        return json;
    }

    public static JsonObject result(String id, int count) {
        return count == 1 ? result(id) : DataJson.item(id, count);
    }

    public static JsonObject chance(String id, int count, float chance) {
        JsonObject json = result(id, count);
        json.addProperty("chance", chance);
        return json;
    }

    public static JsonObject fluidResult(String id, int amount) {
        return DataJson.fluid(id, amount);
    }

    public static JsonObject fluidResult(String id, int amount, JsonObject components) {
        JsonObject json = DataJson.fluid(id, amount);
        json.add("components", components);
        return json;
    }

    public static JsonObject mechanicalCrafting(List<String> rows, Map<String, String> key, JsonObject result, boolean mirrored) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "create:mechanical_crafting");
        json.addProperty("accept_mirrored", mirrored);
        json.addProperty("category", "misc");
        json.add("pattern", DataJson.array(rows));
        json.add("key", DataJson.ingredientKey(key));
        json.add("result", result);
        return json;
    }
}
