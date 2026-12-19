package com.aetherium.visuals.client.menu;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Full screen illustration behind the AETHERIUM menus, chosen by section. */
public final class AetheriumArt {
    enum Art {
        CELESTIAL("celestial_girl", "Celestial", 0.52F, 1672, 941),
        DEMON("succubus_demon", "Súcubo", 0.37F, 1672, 941),
        KITSUNE("kitsune_sakura", "Kitsune", 0.36F, 1672, 941),
        LOGO("logo_aetherium", "AETHERIUM", 0.5F, 1280, 720),
        OLVIDADOS("dioses_olvidados", "Dioses olvidados", 0.5F, 1280, 720),
        REINAS("reinas_medievales", "Reinas medievales", 0.5F, 1280, 720),
        CONEJITA("conejita_lunar", "Conejita lunar", 0.35F, 1280, 720),
        CAZADORA("cazadora_dragon", "Cazadora de dragones", 0.5F, 1280, 720),
        ELFA("elfa_bosque", "Elfa del bosque", 0.5F, 1280, 720),
        GATITOS("gatitos", "Gatitos", 0.5F, 1280, 720),
        SOLAR("diosa_solar", "Diosa solar", 0.5F, 1280, 720),
        DUELO("duelo_magico", "Duelo mágico", 0.5F, 1280, 720),
        ORCO("guerrero_orco", "Guerrero orco", 0.5F, 1280, 1024),
        KRAKEN("kraken", "Kraken", 0.5F, 1280, 720),
        CAMPAMENTO("navidad_campamento", "Navidad: campamento", 0.4F, 1280, 720),
        TRAVESURA("navidad_travesura", "Navidad: travesura", 0.6F, 1280, 720),
        PORTAL("portal_vacio", "Portal del Vacío", 0.5F, 1280, 720),
        SENOR("senor_vacio", "Señor del Vacío", 0.5F, 1280, 720),
        ZORRO("kitsune_lunar", "Kitsune lunar", 0.5F, 1280, 720),
        ELFICO("reino_elfico", "Reino élfico", 0.5F, 1280, 720),
        CIUDAD("ciudad_celeste", "Ciudad celeste", 0.5F, 1280, 720),
        NUBES("castillo_nubes", "Castillo de nubes", 0.5F, 1280, 720);

        final Identifier id, thumb;
        final String label;
        final float faceX; // keeps the face visible on narrow screens
        final float ratio;

        Art(String file, String label, float faceX, int width, int height) {
            this.id = Identifier.of("aetherium", "textures/gui/characters/" + file + ".png");
            this.thumb = Identifier.of("aetherium", "textures/gui/thumbs/" + file + ".png");
            this.label = label;
            this.faceX = faceX;
            this.ratio = (float) width / height;
        }
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aetherium_style.txt");
    private static Art chosen = load(); // null = automatic by section

    private static Art load() {
        try {
            return Art.valueOf(Files.readString(FILE).trim());
        } catch (Exception e) {
            return null;
        }
    }

    static Art chosen() {
        return chosen;
    }

    static void choose(Art art) {
        chosen = art;
        try {
            Files.writeString(FILE, art == null ? "AUTO" : art.name());
        } catch (Exception ignored) {
            // Still applies until the game closes.
        }
    }

    private AetheriumArt() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!hasArt(screen)) return;
            ScreenEvents.beforeRender(screen).register((current, context, mouseX, mouseY, delta) -> {
                List<ClickableWidget> widgets = Screens.getButtons(current);
                // First widget: drawn above the panel fill, below buttons and text.
                if (widgets.isEmpty() || !(widgets.get(0) instanceof Backdrop)) {
                    widgets.add(0, new Backdrop(current));
                    if (current instanceof AetheriumHubScreen || current.getTitle().getString().equals("Ajustes")) {
                        widgets.add(ButtonWidget.builder(Text.literal("Estilos"),
                                        b -> client.setScreen(new AetheriumGalleryScreen(current)))
                                .dimensions(current.width - 76, 8, 68, 18).build());
                    }
                }
            });
        });
    }

    private static boolean hasArt(Screen s) {
        return s instanceof AetheriumHubScreen || s instanceof AetheriumCatalogScreen
                || s instanceof AetheriumSectionScreen || s instanceof AetheriumCharacterScreen
                || s instanceof AetheriumSkillsScreen || s instanceof AetheriumSkillPickerScreen;
    }

    private static Art forSection(String section) {
        return switch (section) {
            case "AETHERIUM" -> Art.LOGO;
            case "Facciones" -> Art.ORCO;
            case "Habilidades", "Elegir habilidad" -> Art.DUELO;
            case "Forja", "Rangos" -> Art.CAZADORA;
            case "Monturas" -> Art.GATITOS;
            case "Bestiario" -> Art.KRAKEN;
            case "Comercio", "Mundo" -> Art.KITSUNE;
            case "Dioses" -> Art.SOLAR;
            case "Clanes" -> Art.REINAS;
            case "Misiones" -> Art.CELESTIAL;
            default -> byTheme();
        };
    }

    private static Art byTheme() {
        return switch (AetheriumTheme.current()) {
            case DEMONIACO, DEMONIOS, DEMONIAS, DRACONICO -> Art.DEMON;
            case KITSUNE, SAKURA, JAPONES, COREANO, CHINO -> Art.KITSUNE;
            default -> Art.CELESTIAL;
        };
    }

    /** Character screens follow the race the server reports. */
    private static Art byRace() {
        String race = CharacterMenuState.raceName.toLowerCase(Locale.ROOT);
        if (race.contains("demon") || race.contains("súcubo") || race.contains("abis")) return Art.DEMON;
        if (race.contains("kitsune") || race.contains("zorro")) return Art.KITSUNE;
        if (race.contains("elf")) return Art.ELFA;
        if (race.contains("orc")) return Art.ORCO;
        return Art.CELESTIAL;
    }

    public static void draw(DrawContext c, String section, int width, int height) {
        draw(c, chosen != null ? chosen : forSection(section), width, height);
    }

    private static void draw(DrawContext c, Art art, int width, int height) {
        // Cover the screen keeping each image's proportion.
        int w = width;
        int h = Math.round(width / art.ratio);
        if (h < height) {
            h = height;
            w = Math.round(height * art.ratio);
        }
        int x = Math.max(width - w, Math.min(0, Math.round(width / 2F - w * art.faceX)));
        int y = Math.round((height - h) * 0.25F);
        c.drawTexture(RenderLayer::getGuiTextured, art.id, x, y, 0, 0, w, h, w, h);
        c.fill(0, 0, width, height, 0x73050510);
        c.fillGradient(0, 0, width, 40, 0xB0000000, 0x00000000);
        c.fillGradient(0, height - 60, width, height, 0x00000000, 0xC0000000);
        frame(c, width, height, AetheriumTheme.current().accent);
    }

    private static void frame(DrawContext c, int width, int height, int color) {
        c.drawBorder(4, 4, width - 8, height - 8, color);
        for (int[] p : new int[][]{{2, 2}, {width - 9, 2}, {2, height - 9}, {width - 9, height - 9}}) {
            c.fill(p[0], p[1], p[0] + 7, p[1] + 7, color);
        }
    }

    private static final class Backdrop extends ClickableWidget {
        private final Screen screen;

        Backdrop(Screen screen) {
            super(0, 0, screen.width, screen.height, Text.empty());
            this.screen = screen;
            this.active = false; // never takes clicks or focus
        }

        @Override
        protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
            Art art = chosen != null ? chosen
                    : screen instanceof AetheriumCharacterScreen ? byRace() : forSection(screen.getTitle().getString());
            draw(c, art, screen.width, screen.height);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            // Decorative only.
        }
    }
}
