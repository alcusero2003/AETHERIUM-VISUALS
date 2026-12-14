package com.aetherium.visuals.client.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

public final class CharacterMenuState {
    public record Option(String id, String name, String description, String detail, String passive) {}
    public static String playerName = "";
    public static String raceId = "", raceName = "Sin elegir", raceDescription = "", raceBonus = "—", racePassive = "—";
    public static String classId = "", className = "Sin elegir", classCategory = "—", classDescription = "", classActive = "—", classPassive = "—";
    public static int classLevel = 1, classXp = 0;
    public static boolean canSelect = false;
    public static boolean profileReceived = false;
    public static final List<Option> races = new ArrayList<>(), classes = new ArrayList<>();
    private CharacterMenuState() {}

    public static void updateProfile(String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        playerName = str(o,"playerName"); raceId = str(o,"raceId"); raceName = str(o,"raceName");
        raceDescription = str(o,"raceDescription"); raceBonus = str(o,"raceBonus"); racePassive = str(o,"racePassive");
        classId = str(o,"classId"); className = str(o,"className"); classCategory = str(o,"classCategory");
        classDescription = str(o,"classDescription"); classActive = str(o,"classActive"); classPassive = str(o,"classPassive");
        classLevel = o.has("classLevel") ? o.get("classLevel").getAsInt() : 1;
        classXp = o.has("classXp") ? o.get("classXp").getAsInt() : 0;
        canSelect = o.has("canSelect") && o.get("canSelect").getAsBoolean();
        profileReceived = true;
    }
    public static void updateCatalog(String json, boolean raceCatalog) {
        List<Option> target = raceCatalog ? races : classes;
        target.clear();
        JsonParser.parseString(json).getAsJsonArray().forEach(e -> {
            JsonObject o = e.getAsJsonObject();
            target.add(new Option(str(o,"id"), str(o,"name"), str(o,"description"), str(o,"detail"), str(o,"passive")));
        });
    }
    private static String str(JsonObject o, String key) { return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : ""; }
}
