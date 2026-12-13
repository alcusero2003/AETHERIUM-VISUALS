package com.aetherium.visuals.client.menu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Sections outside the catalog. Only shows data the client really has. */
public final class AetheriumSectionScreen extends Screen {
    private final Screen parent;
    private final String section;

    public AetheriumSectionScreen(Screen parent, String section) {
        super(Text.literal(section));
        this.parent = parent;
        this.section = section;
    }

    @Override
    protected void init() {
        if (section.equals("Ajustes")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Cambiar tema"), b -> AetheriumTheme.next())
                    .dimensions(width / 2 - 60, 100, 120, 20).build());
        }
        if (section.equals("Ajustes")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Animaciones sí/no"),
                    b -> AetheriumHubScreen.toggleAnimations())
                    .dimensions(width / 2 - 60, 124, 120, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b -> close())
                .dimensions(width / 2 - 50, height - 30, 100, 20).build());
    }

    private int color() {
        return switch (section) {
            case "Misiones" -> 0xFF173524;
            case "Facciones" -> 0xFF3A1018;
            case "Clanes" -> 0xFF102B45;
            case "Rangos" -> 0xFF3A2D0C;
            case "Forja" -> 0xFF3A1B08;
            case "Mundo" -> 0xFF0C3335;
            default -> 0xFF2A1940;
        };
    }

    private List<String> lines() {
        List<String> out = new ArrayList<>();
        var player = client.player;
        switch (section) {
            case "Perfil" -> {
                out.add("Nombre: " + player.getName().getString());
                out.add("Vida: " + Math.round(player.getHealth()) + " / " + Math.round(player.getMaxHealth()));
                out.add("Armadura: " + player.getArmor());
                out.add("Nivel de Minecraft: " + player.experienceLevel);
            }
            case "Mundo" -> {
                out.add("Dimensión: " + player.getWorld().getRegistryKey().getValue());
                out.add("Posición: " + player.getBlockPos().toShortString());
            }
            case "Forja" -> {
                add(out, "Mano", player.getMainHandStack());
                add(out, "Casco", player.getEquippedStack(EquipmentSlot.HEAD));
                add(out, "Pecho", player.getEquippedStack(EquipmentSlot.CHEST));
                add(out, "Piernas", player.getEquippedStack(EquipmentSlot.LEGS));
                add(out, "Botas", player.getEquippedStack(EquipmentSlot.FEET));
                out.add("Forjar y mejorar: pendiente del servidor");
            }
            case "Ajustes" -> out.add("Tema actual: " + AetheriumTheme.current().label);
            default -> {
                out.add(section + ": pendiente de conectar con el servidor.");
                out.add("Todavía no hay datos para mostrar.");
            }
        }
        return out;
    }

    private void add(List<String> out, String label, ItemStack stack) {
        if (stack.isEmpty()) {
            out.add(label + ": vacío");
            return;
        }
        String wear = stack.isDamageable()
                ? " (" + (stack.getMaxDamage() - stack.getDamage()) + "/" + stack.getMaxDamage() + ")" : "";
        out.add(label + ": " + stack.getName().getString() + wear);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, color(), 0xFF080A14);
        context.drawBorder(12, 12, width - 24, height - 48, 0xFFE8C77A);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "✦ " + section.toUpperCase() + " ✦",
                width / 2, 28, 0xFFE8C77A);
        if (client == null || client.player == null) return;
        List<String> lines = lines();
        for (int i = 0; i < lines.size(); i++) {
            context.drawCenteredTextWithShadow(textRenderer, lines.get(i), width / 2, 60 + i * 18, 0xFFF0EAF7);
        }
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}