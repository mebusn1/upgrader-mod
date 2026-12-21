package com.example.upgrader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Список апгрейдів: config/upgrader.json. Кожен запис = "з чого", "у що", "ціна в рівнях досвіду". */
public class UpgradeConfig {
    public static class Entry {
        public String from;
        public String to;
        public int price;
        public Entry() {}
        public Entry(String from, String to, int price) { this.from = from; this.to = to; this.price = price; }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("upgrader.json");
    public static List<Entry> entries = new ArrayList<>();

    public static void load() {
        try {
            if (!Files.exists(FILE)) {
                entries = defaults();
                Files.writeString(FILE, GSON.toJson(entries));
            } else {
                List<Entry> loaded = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Entry>>() {}.getType());
                entries = loaded != null ? loaded : new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            entries = defaults();
        }
    }

    public static List<Entry> optionsFor(String fromId) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) if (e.from.equals(fromId)) out.add(e);
        return out;
    }

    private static List<Entry> defaults() {
        List<Entry> l = new ArrayList<>();
        l.add(new Entry("minecraft:wooden_sword", "minecraft:stone_sword", 1));
        l.add(new Entry("minecraft:stone_sword", "minecraft:iron_sword", 3));
        l.add(new Entry("minecraft:iron_sword", "minecraft:diamond_sword", 8));
        l.add(new Entry("minecraft:iron_sword", "minecraft:golden_sword", 4));
        l.add(new Entry("minecraft:diamond_sword", "minecraft:netherite_sword", 20));
        l.add(new Entry("minecraft:wooden_pickaxe", "minecraft:stone_pickaxe", 1));
        l.add(new Entry("minecraft:stone_pickaxe", "minecraft:iron_pickaxe", 3));
        l.add(new Entry("minecraft:iron_pickaxe", "minecraft:diamond_pickaxe", 8));
        l.add(new Entry("minecraft:diamond_pickaxe", "minecraft:netherite_pickaxe", 20));
        l.add(new Entry("minecraft:iron_ingot", "minecraft:gold_ingot", 2));
        l.add(new Entry("minecraft:iron_ingot", "minecraft:diamond", 10));
        l.add(new Entry("minecraft:diamond", "minecraft:netherite_ingot", 25));
        return l;
    }
}
