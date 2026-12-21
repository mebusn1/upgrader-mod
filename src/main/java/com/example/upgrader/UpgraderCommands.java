package com.example.upgrader;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.ItemStackArgumentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

public class UpgraderCommands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("upgrader")
                // /upgrader give — видає предмет-апгрейдер
                .then(CommandManager.literal("give").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    p.getInventory().offerOrDrop(new ItemStack(UpgraderMod.UPGRADER));
                    ctx.getSource().sendFeedback(() -> Text.literal("Видано апгрейдер."), false);
                    return 1;
                }))
                // /upgrader choose <предмет> — у що саме прокачувати
                .then(CommandManager.literal("choose")
                        .then(CommandManager.argument("item", ItemStackArgumentType.itemStack(registryAccess))
                                .executes(ctx -> {
                                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                    Item item = ItemStackArgumentType.getItemStackArgument(ctx, "item").getItem();
                                    String id = Registries.ITEM.getId(item).toString();
                                    UpgraderItem.CHOICE.put(p.getUuid(), id);
                                    ctx.getSource().sendFeedback(() -> Text.literal("Ціль прокачки: " + id), false);
                                    return 1;
                                })))
                // /upgrader list — що можна зробити з предмета в основній руці + ціни
                .then(CommandManager.literal("list").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    String from = Registries.ITEM.getId(p.getMainHandStack().getItem()).toString();
                    List<UpgradeConfig.Entry> opts = UpgradeConfig.optionsFor(from);
                    if (opts.isEmpty()) {
                        ctx.getSource().sendFeedback(() -> Text.literal("Для " + from + " апгрейдів немає."), false);
                        return 0;
                    }
                    for (UpgradeConfig.Entry e : opts) {
                        ctx.getSource().sendFeedback(
                                () -> Text.literal(e.from + " -> " + e.to + " : " + e.price + " рів."), false);
                    }
                    return opts.size();
                }))
                // /upgrader reload — перечитати config/upgrader.json
                .then(CommandManager.literal("reload").executes(ctx -> {
                    UpgradeConfig.load();
                    ctx.getSource().sendFeedback(() -> Text.literal("Конфіг перезавантажено."), false);
                    return 1;
                })));
    }
}
