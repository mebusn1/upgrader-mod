package com.example.upgrader;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Використання: апгрейдер в одній руці, предмет для прокачки в іншій, ПКМ.
 * Вибір цілі: /upgrader choose <предмет>. Ціна = рівні досвіду.
 */
public class UpgraderItem extends Item {
    /** Обрана ціль для кожного гравця (зберігається до перезапуску сервера). */
    public static final Map<UUID, String> CHOICE = new HashMap<>();

    public UpgraderItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        if (world.isClient()) return ActionResult.SUCCESS;

        Hand other = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack target = player.getStackInHand(other);
        if (target.isEmpty()) {
            player.sendMessage(Text.literal("Візьми предмет для прокачки в іншу руку."), true);
            return ActionResult.FAIL;
        }

        String fromId = Registries.ITEM.getId(target.getItem()).toString();
        List<UpgradeConfig.Entry> options = UpgradeConfig.optionsFor(fromId);
        if (options.isEmpty()) {
            player.sendMessage(Text.literal("Цей предмет не можна прокачати."), true);
            return ActionResult.FAIL;
        }

        String wanted = CHOICE.get(player.getUuid());
        UpgradeConfig.Entry entry = options.get(0);
        for (UpgradeConfig.Entry e : options) {
            if (e.to.equals(wanted)) { entry = e; break; }
        }

        boolean free = player.isCreative();
        if (!free && player.experienceLevel < entry.price) {
            player.sendMessage(Text.literal("Потрібно рівнів досвіду: " + entry.price), true);
            return ActionResult.FAIL;
        }

        net.minecraft.util.Identifier toId = net.minecraft.util.Identifier.tryParse(entry.to);
        if (toId == null || !Registries.ITEM.containsId(toId)) {
            player.sendMessage(Text.literal("Помилка в конфігу: невідомий предмет " + entry.to), true);
            return ActionResult.FAIL;
        }

        if (!free) player.addExperienceLevels(-entry.price);
        ItemStack result = new ItemStack(Registries.ITEM.get(toId), target.getCount());
        player.setStackInHand(other, result);
        player.sendMessage(Text.literal("Прокачано: " + result.getName().getString()
                + (free ? "" : " (-" + entry.price + " рів.)")), true);
        return ActionResult.SUCCESS;
    }
}
