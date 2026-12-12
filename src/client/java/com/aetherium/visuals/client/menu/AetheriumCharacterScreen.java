package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.network.CharacterMenuNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.List;

public final class AetheriumCharacterScreen extends Screen {
    public enum Tab { PROFILE, RACES, CLASSES }
    private static final int GOLD = 0xFFD8B45A;
    private final Tab tab;
    private int page = 0;
    private boolean requested = false;
    private int left, top, panelWidth, panelHeight;
    public AetheriumCharacterScreen(Tab tab) { super(Text.literal("AETHERIUM · Personaje")); this.tab = tab; }
    @Override protected void init() {
        panelWidth = Math.min(430, width - 12); panelHeight = Math.min(270, height - 12);
        left = (width-panelWidth)/2; top=(height-panelHeight)/2;
        if (!requested) { requested = true; CharacterMenuNetworking.requestProfile(); }
        addDrawableChild(ButtonWidget.builder(Text.literal("Perfil"), b -> open(Tab.PROFILE)).dimensions(left+10,top+10,70,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Razas"), b -> open(Tab.RACES)).dimensions(left+86,top+10,70,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Clases"), b -> open(Tab.CLASSES)).dimensions(left+162,top+10,70,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Volver"), b -> { if(client!=null) client.setScreen(new AetheriumInventoryScreen()); }).dimensions(left+panelWidth-82,top+10,72,20).build());
        if (tab != Tab.PROFILE) {
            List<CharacterMenuState.Option> options = tab == Tab.RACES ? CharacterMenuState.races : CharacterMenuState.classes;
            int start = page * 7;
            for (int i=0;i<7 && start+i<options.size();i++) {
                CharacterMenuState.Option option=options.get(start+i);
                addDrawableChild(ButtonWidget.builder(Text.literal(option.name()), b -> {
                    CharacterMenuNetworking.select(tab == Tab.RACES ? "race" : "class", option.id());
                    CharacterMenuNetworking.requestProfile();
                }).dimensions(left+12,top+42+i*25,panelWidth-24,21).build());
            }
            addDrawableChild(ButtonWidget.builder(Text.literal("Anterior"), b -> { page=Math.max(0,page-1); clearAndInit(); })
                    .dimensions(left+12,top+panelHeight-30,76,18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Siguiente"), b -> { page = Math.min(page + 1, Math.max(0, (options.size() - 1) / 7)); clearAndInit(); })
                    .dimensions(left+panelWidth-88,top+panelHeight-30,76,18).build());
        }
    }
    private void open(Tab next) { if(client!=null) client.setScreen(new AetheriumCharacterScreen(next)); }
    public void refreshFromServer() { clearAndInit(); }
    private void clearAndInit() { clearChildren(); init(); }
    @Override public void renderBackground(DrawContext context,int mouseX,int mouseY,float delta) {
        super.renderBackground(context,mouseX,mouseY,delta);
        context.fillGradient(left,top,left+panelWidth,top+panelHeight,0xF01B1438,0xF0090914);
        context.drawBorder(left,top,panelWidth,panelHeight,GOLD);
    }
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta) {
        super.render(context,mouseX,mouseY,delta);
        context.drawCenteredTextWithShadow(textRenderer,title,width/2,top+16,GOLD);
        if(tab==Tab.PROFILE) {
            int y=top+52;
            String[] lines={"Jugador: "+CharacterMenuState.playerName,"Raza: "+CharacterMenuState.raceName,
                    "Bonificación: "+CharacterMenuState.raceBonus,"Pasiva racial: "+CharacterMenuState.racePassive,
                    "Clase: "+CharacterMenuState.className,"Categoría: "+CharacterMenuState.classCategory,
                    "Nivel de clase: "+CharacterMenuState.classLevel+" · XP: "+CharacterMenuState.classXp,
                    "Activa: "+CharacterMenuState.classActive,"Pasiva: "+CharacterMenuState.classPassive,
                    CharacterMenuState.canSelect ? "Puedes seleccionar raza y clase." : "No tienes permiso para cambiar tu selección."};
            for(String line:lines) { context.drawTextWithShadow(textRenderer,line,left+16,y,0xFFFFFFFF); y+=18; }
            context.drawTextWithShadow(textRenderer,"Rango, clan y divinidad se gestionan por separado.",left+16,top+panelHeight-24,0xFFB9B9B9);
        } else {
            List<CharacterMenuState.Option> options=tab==Tab.RACES?CharacterMenuState.races:CharacterMenuState.classes;
            String current=tab==Tab.RACES?CharacterMenuState.raceId:CharacterMenuState.classId;
            context.drawTextWithShadow(textRenderer,"Catálogo: "+options.size()+" · Página "+(page+1),left+14,top+34,GOLD);
            int index=page*7;
            if(index<options.size()) {
                CharacterMenuState.Option selected=options.get(index);
                context.drawTextWithShadow(textRenderer,"Actual: "+current,left+14,top+panelHeight-48,0xFFFFFFFF);
                context.drawTextWithShadow(textRenderer,selected.description(),left+14,top+panelHeight-64,0xFFCCCCCC);
            }
        }
    }
    @Override public boolean shouldPause(){return false;}
}