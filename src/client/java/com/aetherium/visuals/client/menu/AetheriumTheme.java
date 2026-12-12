package com.aetherium.visuals.client.menu;

import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

public enum AetheriumTheme {
    CELESTIAL("Celestial", 0xFF1B2A5E, 0xFFF2D27A),
    DEMONIACO("Demoníaco", 0xFF2A0610, 0xFFFF4D5E),
    DRACONICO("Dracónico", 0xFF2B1206, 0xFFFF9A3C),
    DIOSES_OLVIDADOS("Dioses olvidados", 0xFF1E2422, 0xFF9BBFA8),
    DIOSAS_OLVIDADAS("Diosas olvidadas", 0xFF241B33, 0xFFC3A6E8),
    DIOSES("Dioses", 0xFF2E2408, 0xFFFFE08A),
    DIOSAS("Diosas", 0xFF3A1430, 0xFFFFB8DE),
    DEMONIOS("Demonios", 0xFF17050A, 0xFFC9303F),
    DEMONIAS("Demonias", 0xFF240626, 0xFFE45BD0),
    CONSTELACION_M("Constelación él", 0xFF07122E, 0xFF7FC4FF),
    CONSTELACION_F("Constelación ella", 0xFF160B30, 0xFFB9A2FF),
    ESPIRITUS("Espíritus", 0xFF052A2C, 0xFF8DF5E4),
    KITSUNE("Zorro de 9 colas", 0xFF3A1605, 0xFFFFB45C),
    BESTIAS("Bestias míticas", 0xFF102414, 0xFF9BE27A),
    SAKURA("Sakura", 0xFF3B1B2A, 0xFFFFC1D6),
    JAPONES("Japonés", 0xFF2A0C0C, 0xFFF06449),
    COREANO("Coreano", 0xFF0B2233, 0xFF6FD3C1),
    CHINO("Chino", 0xFF3A0A06, 0xFFF5C542),
    EUROPEO("Europeo", 0xFF14213A, 0xFFC9D1E0),
    MEDIEVAL("Medieval", 0xFF24190F, 0xFFC8A36A);

    public final String label;
    public final int background;
    public final int accent;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aetherium_theme.txt");
    private static AetheriumTheme current;

    AetheriumTheme(String label, int background, int accent) {
        this.label = label;
        this.background = background;
        this.accent = accent;
    }

    public static AetheriumTheme current() {
        if (current == null) {
            try {
                current = valueOf(Files.readString(FILE).trim());
            } catch (Exception e) {
                current = CELESTIAL;
            }
        }
        return current;
    }

    public static void next() {
        current = values()[(current().ordinal() + 1) % values().length];
        try {
            Files.writeString(FILE, current.name());
        } catch (Exception ignored) {
        }
    }

    /** Fondo de la apariencia; si existe su PNG, lo dibuja encima. */
    public void draw(DrawContext c, int x, int y, int w, int h) {
        c.fillGradient(x, y, x + w, y + h, background, 0xFF090914);
        Identifier image = Identifier.of("aetherium_visuals",
                "textures/gui/themes/" + name().toLowerCase(java.util.Locale.ROOT) + ".png");
        if (MinecraftClient.getInstance().getResourceManager().getResource(image).isPresent()) {
            c.drawTexture(RenderLayer::getGuiTextured, image, x, y, 0, 0, w, h, w, h);
            c.fill(x, y, x + w, y + h, 0x66000000);
        }
        c.drawBorder(x, y, w, h, accent);
    }
}
