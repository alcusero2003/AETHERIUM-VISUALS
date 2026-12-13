package com.aetherium.visuals.client.menu;

import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** List and detail card. Entries are editable drafts until the server sends real ones. */
public final class AetheriumCatalogScreen extends Screen {
    // name|description|trait, separated by ';'
    private static final Map<String, String> DATA = Map.of(
            "Comercio", "Mercado central|Compra y vende materiales.|Comercio general;Armería|Armas y armaduras.|Equipo;Alquimista|Pociones e ingredientes.|Consumibles;Establo|Monturas y cuidados.|Criaturas",
            "Razas", "Humano|Versátil y adaptable.|Más experiencia;Elfo|Afinidad con la magia y los bosques.|Más maná;Enano|Maestro de la piedra y la forja.|Más defensa;Dragónido|Sangre de dragón.|Resistencia al fuego;Celestial|Hijo de los cielos.|Curación mejorada;Demonio|Heredero del abismo.|Más daño;Kitsune|Espíritu zorro.|Más velocidad;Espíritu|Ser etéreo.|Menos daño de caída",
            "Clases", "Guerrero|Combate cuerpo a cuerpo.|Golpe poderoso, Grito de guerra;Mago|Domina los elementos.|Bola de fuego, Barrera;Arquero|Ataca a distancia.|Flecha perforante, Lluvia de flechas;Asesino|Sigilo y golpes certeros.|Paso sombrío, Golpe crítico;Sanador|Protege a sus aliados.|Luz curativa, Bendición;Invocador|Lucha junto a criaturas.|Familiar, Pacto espiritual;Herrero|Crea y mejora equipo.|Temple, Reparación;Guardián|El escudo del grupo.|Muralla, Provocar",
            "Habilidades", "Golpe poderoso|Un impacto que empuja al enemigo.|Guerrero;Bola de fuego|Proyectil que quema.|Mago;Flecha perforante|Atraviesa varios objetivos.|Arquero;Paso sombrío|Desplazamiento corto.|Asesino;Luz curativa|Recupera vida de un aliado.|Sanador;Muralla|Reduce el daño recibido.|Guardián",
            "Misiones", "Primeros pasos|Recorre la ciudad inicial.|Principiante;El bosque susurra|Investiga las luces del bosque.|Exploración;Acero y brasas|Reúne minerales para el herrero.|Oficio;La sombra del dragón|Sigue el rastro en las montañas.|Épica",
            "Facciones", "Orden del Alba|Defensores de la luz.|Celestial;Corte Abisal|Pactos y poder.|Demoníaca;Clan del Loto|Disciplina oriental.|Neutral;Círculo del Bosque|Guardianes de la naturaleza.|Élfica",
            "Rangos", "Rango F|Recién registrado.|Inicio;Rango E|Aprendiz.|Encargos simples;Rango D|Aventurero.|Cacerías;Rango C|Veterano.|Mazmorras;Rango B|Experto.|Misiones de élite;Rango A|Héroe.|Jefes;Rango S|Leyenda.|Desafíos míticos",
            "Dioses", "Diosa del Alba|Señora de la luz.|Vida;Dios de la Forja|Padre del metal.|Creación;Diosa Lunar Olvidada|Guarda los secretos.|Misterio;Señor del Abismo|Reina bajo la tierra.|Caos",
            "Bestiario", "Kitsune de nueve colas|Zorro sabio y esquivo.|Mítica;Dragón ancestral|Custodia las cumbres.|Legendaria;Fénix|Renace de sus cenizas.|Legendaria;Lobo espiritual|Caza bajo la luna.|Rara",
            "Monturas", "Corcel celeste|Caballo de crines luminosas.|Terrestre;Grifo|Cazador de los cielos.|Aérea;Ciervo de sakura|Sereno y veloz.|Terrestre;Dragón menor|Cría leal.|Aérea");
    private final Screen parent;
    private final String section;
    private final String[] entries;
    private int selected, left, top, w, h;

    public AetheriumCatalogScreen(Screen parent, String section) {
        super(Text.literal(section));
        this.parent = parent;
        this.section = section;
        this.entries = DATA.get(section).split(";");
    }

    public static boolean has(String section) {
        return DATA.containsKey(section);
    }

    @Override
    protected void init() {
        w = Math.min(440, width - 10);
        h = Math.min(260, height - 10);
        left = (width - w) / 2;
        top = (height - h) / 2;
        for (int i = 0; i < entries.length; i++) {
            int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(entries[i].split("\\|")[0]), b -> selected = index)
                    .dimensions(left + 10, top + 30 + i * 22, 130, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b -> close())
                .dimensions(left + w - 90, top + h - 28, 80, 20).build());
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xD0050510);
        AetheriumTheme theme = AetheriumTheme.current();
        theme.draw(c, left, top, w, h);
        c.drawBorder(left + 150, top + 30, w - 160, h - 66, theme.accent);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int accent = AetheriumTheme.current().accent;
        String[] entry = entries[selected].split("\\|");
        int x = left + 162, textWidth = w - 184;
        c.drawCenteredTextWithShadow(textRenderer, "✦ " + section.toUpperCase() + " ✦", width / 2, top + 12, accent);
        c.getMatrices().push();
        c.getMatrices().translate(x, top + 46, 0);
        c.getMatrices().scale(1.5F, 1.5F, 1);
        c.drawTextWithShadow(textRenderer, entry[0], 0, 0, accent);
        c.getMatrices().pop();
        c.drawWrappedText(textRenderer, Text.literal(entry[1]), x, top + 76, textWidth, 0xFFFFFFFF, true);
        c.drawWrappedText(textRenderer, Text.literal("Rasgo: " + entry[2]), x, top + 112, textWidth, accent, true);
        c.drawWrappedText(textRenderer, Text.literal("Propuesta: todavía no tiene efecto en el juego."),
                x, top + h - 62, textWidth, 0xFFB0A8C0, true);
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