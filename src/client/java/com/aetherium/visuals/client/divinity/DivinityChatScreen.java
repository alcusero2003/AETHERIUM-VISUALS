package com.aetherium.visuals.client.divinity;

import com.aetherium.visuals.client.menu.AetheriumTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.*;

/**
 * Read-only player view of public divine conversations and personal notices.
 * Private tabs are created only after the server confirms an accepted invitation.
 * No player input is exposed on the Divinities tab.
 */
public final class DivinityChatScreen extends Screen {
    private record Message(String sender, String body, long createdAt) {}
    private static final List<String> FIXED_TABS = List.of("General", "Divinidades", "Notificaciones");
    private static final Map<String, List<Message>> MESSAGES = new LinkedHashMap<>();
    private static final Set<String> PRIVATE_TABS = new LinkedHashSet<>();
    private static String selected = "General";

    static {
        for (String tab : FIXED_TABS) MESSAGES.put(tab, new ArrayList<>());
    }

    private final Screen parent;
    private int left, top, panelWidth, panelHeight;

    public DivinityChatScreen(Screen parent) {
        super(Text.literal("Comunicaciones de AETHERIUM"));
        this.parent = parent;
    }

    /** Called by the future authenticated S2C payload handler. */
    public static synchronized void appendMessage(String tab, String sender, String body) {
        if (!MESSAGES.containsKey(tab)) return;
        MESSAGES.get(tab).add(new Message(sender, body, System.currentTimeMillis()));
        trim(tab);
    }

    public static synchronized void appendNotification(String sender, String body) {
        MESSAGES.get("Notificaciones").add(new Message(sender, body, System.currentTimeMillis()));
        trim("Notificaciones");
    }

    /** The server calls this only after a player accepts an entity's private-chat invitation. */
    public static synchronized void openAcceptedPrivateTab(String entityName) {
        if (entityName == null || entityName.isBlank()) return;
        PRIVATE_TABS.add(entityName);
        MESSAGES.computeIfAbsent(entityName, ignored -> new ArrayList<>());
        selected = entityName;
    }

    public static synchronized void appendPrivateMessage(String entityName, String sender, String body) {
        if (!PRIVATE_TABS.contains(entityName)) return;
        MESSAGES.get(entityName).add(new Message(sender, body, System.currentTimeMillis()));
        trim(entityName);
    }

    private static void trim(String tab) {
        List<Message> list = MESSAGES.get(tab);
        while (list != null && list.size() > 100) list.remove(0);
    }

    @Override protected void init() {
        panelWidth = Math.min(520, width - 16);
        panelHeight = Math.min(330, height - 16);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        List<String> tabs = new ArrayList<>(FIXED_TABS);
        synchronized (DivinityChatScreen.class) { tabs.addAll(PRIVATE_TABS); }
        int gap = 4;
        int tabWidth = Math.max(62, Math.min(104, (panelWidth - 24 - gap * (tabs.size() - 1)) / tabs.size()));
        int x = left + 12;
        for (String tab : tabs) {
            final String name = tab;
            addDrawableChild(ButtonWidget.builder(Text.literal(tab), b -> {
                selected = name;
                clearAndInit();
            }).dimensions(x, top + 28, tabWidth, 20).build());
            x += tabWidth + gap;
            if (x + tabWidth > left + panelWidth - 8) break;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> close())
                .dimensions(left + panelWidth - 76, top + panelHeight - 28, 64, 18).build());
    }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        AetheriumTheme.current().draw(c, 0, 0, width, height);
        c.fill(left, top, left + panelWidth, top + panelHeight, 0xE0090C1B);
        c.drawBorder(left, top, panelWidth, panelHeight, AetheriumTheme.current().accent);
    }

    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, "✦ COMUNICACIONES DE AETHERIUM ✦", width / 2, top + 9,
                AetheriumTheme.current().accent);
        c.drawTextWithShadow(textRenderer, selected, left + 14, top + 56, 0xFFFFDFA0);
        if ("Divinidades".equals(selected)) {
            c.drawTextWithShadow(textRenderer, "Vista pública · solo lectura para jugadores", left + 14, top + 70, 0xFFB8B5C8);
        } else if (PRIVATE_TABS.contains(selected)) {
            c.drawTextWithShadow(textRenderer, "Conversación privada aceptada · acceso individual", left + 14, top + 70, 0xFFB8B5C8);
        }
        List<Message> messages;
        synchronized (DivinityChatScreen.class) { messages = List.copyOf(MESSAGES.getOrDefault(selected, List.of())); }
        int y = top + 92;
        int max = Math.max(1, (panelHeight - 130) / 22);
        int start = Math.max(0, messages.size() - max);
        for (int i = start; i < messages.size(); i++) {
            Message m = messages.get(i);
            c.drawTextWithShadow(textRenderer, "§b" + m.sender() + " §8» §f" + m.body(),
                    left + 14, y, 0xFFFFFFFF);
            y += 22;
        }
        if (messages.isEmpty()) {
            c.drawCenteredTextWithShadow(textRenderer, "Esperando comunicaciones del servidor…",
                    width / 2, top + panelHeight / 2, 0xFFB8B5C8);
        }
        if ("Divinidades".equals(selected)) {
            c.drawCenteredTextWithShadow(textRenderer, "Los mortales no pueden escribir en el chat divino.",
                    width / 2, top + panelHeight - 48, 0xFFFFC9A0);
        }
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
