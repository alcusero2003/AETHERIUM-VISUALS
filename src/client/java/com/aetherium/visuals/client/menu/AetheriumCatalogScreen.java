package com.aetherium.visuals.client.menu;

import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Catálogos visuales de referencia; no simulan datos confirmados por el servidor. */
public final class AetheriumCatalogScreen extends Screen {
    private static final Map<String,String> DATA=Map.of(
      "Comercio","Mercado central|Compra y vende materiales.|Comercio general;Armería|Armas y armaduras.|Equipo;Alquimista|Pociones e ingredientes.|Consumibles;Establo|Monturas y cuidados.|Criaturas",
      "Razas","Humano|Versátil y adaptable.|Bonos por definir;Elfo|Afinidad con magia y bosques.|Bonos por definir;Enano|Maestro de piedra y forja.|Bonos por definir;Dragónido|Sangre de dragón.|Bonos por definir;Celestial|Linaje celestial.|Bonos por definir;Demonio|Linaje abismal.|Bonos por definir;Kitsune|Espíritu zorro.|Bonos por definir",
      "Clases","Guerrero|Combate cuerpo a cuerpo.|Técnicas físicas;Mago|Domina escuelas arcanas.|Magia elemental;Arquero|Ataques a distancia.|Técnicas de precisión;Asesino|Sigilo y golpes certeros.|Movilidad;Sanador|Protege a sus aliados.|Restauración;Invocador|Vínculos con criaturas.|Invocación;Herrero|Crea y mejora equipo.|Forja;Guardián|Protege al grupo.|Defensa",
      "Misiones","Primeros pasos|Recorre la ciudad inicial.|Exploración;El bosque susurra|Investiga las luces del bosque.|Exploración;Acero y brasas|Reúne minerales para el herrero.|Oficio",
      "Facciones","Orden del Alba|Defensores de la luz.|Celestial;Corte Abisal|Pactos y poder.|Abismal;Clan del Loto|Disciplina oriental.|Neutral;Círculo del Bosque|Guardianes de la naturaleza.|Élfica",
      "Rangos","Rango F|Recién registrado.|Inicio;Rango E|Aprendiz.|Encargos simples;Rango D|Aventurero.|Cacerías;Rango C|Veterano.|Mazmorras;Rango B|Experto.|Élite;Rango A|Héroe.|Jefes;Rango S|Leyenda.|Desafíos;Rango SSS|Élite superior.|Desafíos;Rango SSS+|Rango excepcional.|Desafíos;Legendario|Rango legendario.|Desafíos;Mítico|Rango mítico.|Desafíos",
      "Bestiario","Zafiriel|Zorro blanco con zafiro frontal.|Pasivo;Ciervo Auroral|Criatura de los jardines.|Pasivo;Wyvern de Ceniza|Depredador dracónico.|Hostil",
      "Monturas","Corcel celeste|Caballo de crines luminosas.|Terrestre;Grifo|Cazador de los cielos.|Aérea;Ciervo de sakura|Sereno y veloz.|Terrestre;Dragón menor|Cría leal.|Aérea");
    private final Screen parent; private final String section; private final String[] entries;
    private int selected,left,top,w,h;
    public AetheriumCatalogScreen(Screen parent,String section){
      super(Text.literal(section)); this.parent=parent; this.section=section; this.entries=DATA.get(section).split(";");
    }
    public static boolean has(String section){return DATA.containsKey(section);}
    @Override protected void init(){
      w=Math.min(440,width-10); h=Math.min(260,height-10); left=(width-w)/2; top=(height-h)/2;
      for(int i=0;i<entries.length;i++){final int n=i;
        addDrawableChild(ButtonWidget.builder(Text.literal(entries[i].split("\\|")[0]),b->selected=n)
          .dimensions(left+10,top+30+i*22,130,20).build());
      }
      addDrawableChild(ButtonWidget.builder(Text.literal("Volver"),b->close()).dimensions(left+w-90,top+h-28,80,20).build());
    }
    @Override public void renderBackground(DrawContext c,int mx,int my,float delta){
      c.fill(0,0,width,height,0xD0050510); AetheriumTheme.current().draw(c,left,top,w,h);
      c.drawBorder(left+150,top+30,w-160,h-66,AetheriumTheme.current().accent);
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
      super.render(c,mx,my,delta); int accent=AetheriumTheme.current().accent;
      String[] e=entries[selected].split("\\|"); int tx=left+162,tw=w-184;
      c.drawCenteredTextWithShadow(textRenderer,"✦ "+section.toUpperCase()+" ✦",width/2,top+12,accent);
      c.getMatrices().push(); c.getMatrices().translate(tx,top+46,0); c.getMatrices().scale(1.35F,1.35F,1);
      c.drawTextWithShadow(textRenderer,e[0],0,0,accent); c.getMatrices().pop();
      c.drawWrappedText(textRenderer,Text.literal(e[1]),tx,top+76,tw,0xFFFFFFFF,true);
      c.drawWrappedText(textRenderer,Text.literal("Rasgo: "+e[2]),tx,top+112,tw,accent,true);
      c.drawWrappedText(textRenderer,Text.literal("Contenido ilustrativo: los efectos se definirán y validarán desde el servidor."),
        tx,top+h-62,tw,0xFFB0A8C0,true);
    }
    @Override public void close(){if(client!=null)client.setScreen(parent);}
    @Override public boolean shouldPause(){return false;}
}