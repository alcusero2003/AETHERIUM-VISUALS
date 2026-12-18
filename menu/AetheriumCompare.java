package com.aetherium.visuals.client.menu;

import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Adds "compared with what you wear" lines to tooltips in the AETHERIUM inventory. */
public final class AetheriumCompare {
    private AetheriumCompare() {}

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || !(client.currentScreen instanceof AetheriumInventoryScreen)) return;
            var equippable = stack.get(DataComponentTypes.EQUIPPABLE);
            EquipmentSlot slot;
            if (equippable != null) slot = equippable.slot();
            else if (total(stack, EntityAttributes.ATTACK_DAMAGE) != 0) slot = EquipmentSlot.MAINHAND;
            else return;

            ItemStack worn = client.player.getEquippedStack(slot);
            if (worn == stack) return;
            if (worn.isEmpty()) {
                lines.add(Text.literal("No llevas nada en ese espacio").formatted(Formatting.GRAY));
                return;
            }
            lines.add(Text.literal("Frente a: ").append(worn.getName()).formatted(Formatting.GOLD));
            compare(lines, "Armadura", stack, worn, EntityAttributes.ARMOR);
            compare(lines, "Dureza", stack, worn, EntityAttributes.ARMOR_TOUGHNESS);
            compare(lines, "Daño base", stack, worn, EntityAttributes.ATTACK_DAMAGE);
            if (stack.isDamageable() && worn.isDamageable()) {
                line(lines, "Durabilidad",
                        (stack.getMaxDamage() - stack.getDamage()) - (worn.getMaxDamage() - worn.getDamage()));
            }
        });
    }

    private static double total(ItemStack stack, RegistryEntry<EntityAttribute> attribute) {
        var component = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        if (component == null) return 0;
        double sum = 0;
        for (var entry : component.modifiers()) {
            if (entry.attribute().equals(attribute)) sum += entry.modifier().value();
        }
        return sum;
    }

    private static void compare(List<Text> lines, String label, ItemStack next, ItemStack worn,
                                RegistryEntry<EntityAttribute> attribute) {
        double a = total(next, attribute);
        double b = total(worn, attribute);
        if (a != 0 || b != 0) line(lines, label, a - b);
    }

    private static void line(List<Text> lines, String label, double difference) {
        String value = difference == Math.rint(difference)
                ? String.valueOf((long) difference) : String.format("%.1f", difference);
        String sign = difference > 0 ? "+" : "";
        Formatting color = difference > 0 ? Formatting.GREEN : difference < 0 ? Formatting.RED : Formatting.GRAY;
        lines.add(Text.literal(label + ": " + sign + value).formatted(color));
    }
}
