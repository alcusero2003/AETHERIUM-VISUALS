package com.aetherium.visuals.client.menu;

import com.aetherium.visuals.client.mixin.SlotPositionAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Inventario vanilla con distribución y navegación visual AETHERIUM. */
public final class AetheriumInventoryScreen extends InventoryScreen {
    private static final int PURPLE = 0xFFA678E8;
    private static final String[] SECTIONS = {"Razas","Clases","Habilidades","Misiones","Facciones","Clanes","Rangos","Forja","Mundo","Perfil","Bestiario","Monturas","Comercio","Ajustes"};
    private final List<ButtonWidget> nav = new ArrayList<>();
    private int[][] original;

    public AetheriumInventoryScreen() { super(requirePlayer()); }
    private static PlayerEntity requirePlayer() {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) throw new IllegalStateException("AETHERIUM inventory requires an active player");
        return player;
    }

    @Override protected void init() {
        if (client.player.isCreative()) { super.init(); return; }
        backgroundWidth = 440;
        backgroundHeight = 260;
        moveSlots();
        super.init();
        nav.clear();
        for (String section : SECTIONS) {
            nav.add(addDrawableChild(ButtonWidget.builder(Text.literal(section), b -> open(section))
                    .dimensions(0,0,63,14).build()));
        }
        nav.add(addDrawableChild(ButtonWidget.builder(Text.literal("Tema"), b -> AetheriumTheme.next())
                .dimensions(0,0,63,14).build()));
        placeButtons();
    }

    private void placeButtons() {
        for (int i=0;i<nav.size();i++) nav.get(i).setPosition(x+307+(i%2)*65,y+24+(i/2)*15);
    }
    private void moveSlots() {
        if (original==null) {
            original=new int[handler.slots.size()][];
            for(int i=0;i<original.length;i++){ Slot s=handler.slots.get(i); original[i]=new int[]{s.x,s.y}; }
        }
        for(int i=0;i<=45;i++) {
            if(i==0) place(i,250,63);
            else if(i<=4) place(i,170+(i-1)%2*22,52+(i-1)/2*22);
            else if(i<=8) place(i,11,30+(i-5)*22);
            else if(i<=35) place(i,150+(i-9)%9*22,154+(i-9)/9*22);
            else if(i<=44) place(i,150+(i-36)*22,228);
            else place(i,110,30);
        }
    }
    private void place(int i,int sx,int sy) {
        SlotPositionAccessor slot=(SlotPositionAccessor)handler.slots.get(i);
        slot.aetherium$setX(sx); slot.aetherium$setY(sy);
    }
    @Override public void removed() {
        if(original!=null) for(int i=0;i<original.length;i++) place(i,original[i][0],original[i][1]);
        super.removed();
    }
    @Override public void renderBackground(DrawContext c,int mx,int my,float delta) {
        c.fillGradient(0,0,width,height,0xF019172D,0xF0080A14);
        drawBackground(c,delta,mx,my);
    }
    @Override protected void drawBackground(DrawContext c,float delta,int mx,int my) {
        placeButtons();
        AetheriumTheme theme=AetheriumTheme.current();
        theme.draw(c,x,y,backgroundWidth,backgroundHeight);
        c.drawBorder(x+32,y+28,68,120,theme.accent);
        c.fill(x+148,y+222,x+346,y+223,theme.accent);
        for(Slot slot:handler.slots) well(c,slot.x,slot.y,theme.accent);
        well(c,110,52,PURPLE); well(c,110,74,PURPLE);
        c.drawTextWithShadow(textRenderer,"○",x+115,y+56,PURPLE);
        c.drawTextWithShadow(textRenderer,"▣",x+115,y+78,PURPLE);
        InventoryScreen.drawEntity(c,x+33,y+29,x+99,y+147,48,0.0625F,mx,my,client.player);
    }
    private void well(DrawContext c,int sx,int sy,int color) {
        c.fill(x+sx-2,y+sy-2,x+sx+18,y+sy+18,0xE0141026);
        c.drawBorder(x+sx-2,y+sy-2,20,20,color);
    }
    @Override protected void drawForeground(DrawContext c,int mx,int my) {
        AetheriumTheme theme=AetheriumTheme.current();
        c.drawCenteredTextWithShadow(textRenderer,"✦ AETHERIUM ✦",backgroundWidth/2,10,theme.accent);
        c.drawTextWithShadow(textRenderer,"Fabricación",170,38,theme.accent);
        c.drawTextWithShadow(textRenderer,"→",230,67,theme.accent);
        c.drawTextWithShadow(textRenderer,"Mochila",150,140,theme.accent);
        var p=client.player;
        String[] info={p.getName().getString(),"Vida: "+Math.round(p.getHealth()),"Nivel MC: "+p.experienceLevel,
                "Armadura: "+p.getArmor(),"Raza: datos del servidor","Clase: datos del servidor","Dinero: datos del servidor"};
        for(int i=0;i<info.length;i++) c.drawTextWithShadow(textRenderer,info[i],12,156+i*13,0xFFF0EAF7);
    }
    private void open(String section) {
        if(client==null||client.player==null)return;
        client.player.closeHandledScreen();
        switch(section) {
            case "Razas" -> client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.RACES));
            case "Clases" -> client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.CLASSES));
            case "Perfil" -> client.setScreen(new AetheriumCharacterScreen(AetheriumCharacterScreen.Tab.PROFILE));
            case "Habilidades" -> client.setScreen(new AetheriumSkillsScreen());
            default -> {
                AetheriumInventoryScreen back=new AetheriumInventoryScreen();
                client.setScreen(AetheriumCatalogScreen.has(section)
                        ? new AetheriumCatalogScreen(back,section) : new AetheriumSectionScreen(back,section));
            }
        }
    }
    @Override public void close() {
        if(client!=null&&client.player!=null) client.player.closeHandledScreen();
        super.close();
    }
    @Override public boolean shouldPause(){return false;}
}