package com.aetherium.visuals.client.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SkillMenuState {
    public record Skill(String id, String name, String description, int unlockLevel, int energyCost, int cooldown) {}
    public static String classId = "";
    public static String className = "Sin clase";
    public static int level = 1;
    public static final List<Skill> skills = new ArrayList<>();
    public static final Map<Integer, String> slots = new HashMap<>();

    private SkillMenuState() {}

    public static void update(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            classId = root.get("classId").getAsString();
            className = root.get("className").getAsString();
            level = root.get("level").getAsInt();
            skills.clear();
            root.getAsJsonArray("skills").forEach(element -> {
                JsonObject item = element.getAsJsonObject();
                skills.add(new Skill(item.get("id").getAsString(), item.get("name").getAsString(),
                        item.get("description").getAsString(), item.get("unlockLevel").getAsInt(),
                        item.get("energyCost").getAsInt(), item.get("cooldown").getAsInt()));
            });
            slots.clear();
            JsonObject equipped = root.getAsJsonObject("slots");
            for (int i = 1; i <= 9; i++) {
                slots.put(i, equipped.has(String.valueOf(i)) ? equipped.get(String.valueOf(i)).getAsString() : "");
            }
        } catch (RuntimeException ignored) {
            skills.clear();
            slots.clear();
        }
    }

    public static String equippedName(int slot) {
        String id = slots.getOrDefault(slot, "");
        return skills.stream().filter(skill -> skill.id().equals(id)).map(Skill::name).findFirst().orElse("Vacía");
    }
}
