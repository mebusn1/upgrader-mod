package com.example.upgrader;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class UpgraderMod implements ModInitializer {
    public static final String MOD_ID = "upgrader";
    public static Item UPGRADER;

    @Override
    public void onInitialize() {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "upgrader"));
        UPGRADER = Registry.register(Registries.ITEM, key,
                new UpgraderItem(new Item.Settings().registryKey(key).maxCount(1)));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(UPGRADER));

        UpgradeConfig.load();
        CommandRegistrationCallback.EVENT.register(UpgraderCommands::register);
    }
}
