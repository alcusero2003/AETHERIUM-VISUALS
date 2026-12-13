package com.aetherium.visuals.client.menu;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Paneles informativos para secciones todavía no conectadas al servidor. */
public final class AetheriumSectionScreen extends Screen {
  private final Screen parent; private final String section;
  public AetheriumSectionScreen(Screen parent,String section){super(Text.literal(section));this.parent=parent;this.section=section;}
  @Override protected void init(){
    if(section.equals("Ajustes")) addDrawableChild(ButtonWidget.builder(Text.literal("Cambiar tema"),b->AetheriumTheme.next())
      .dimensions(width/2-60,100,120,20).build());
    addDrawableChild(ButtonWidget.builder(Text.literal("Volver"),b->close()).dimensions(width/2-50,height-30,100,20).build());
  }
  private int color(){return switch(section){
    case "Misiones"->0xFF173524; case "Facciones"->0xFF3A1018; case "Clanes"->0xFF102B45;
    case "Rangos"->0xFF3A2D0C; case "Forja"->0xFF3A1B08; case "Mundo"->0xFF0C3335; default->0xFF2A1940;};}
  private List<String> lines(){
    List<String> out=new ArrayList<>(); var p=client.player;
    switch(section){
      case "Perfil"->{out.add("Nombre: "+p.getName().getString());out.add("Vida: "+Math.round(p.getHealth())+" / "+Math.round(p.getMaxHealth()));out.add("Armadura: "+p.getArmor());out.add("Nivel de Minecraft: "+p.experienceLevel);}
      case "Mundo"->{out.add("Dimensión: "+p.getWorld().getRegistryKey().getValue());out.add("Posición: "+p.getBlockPos().toShortString());}
      case "Forja"->{add(out,"Mano",p.getMainHandStack());add(out,"Casco",p.getEquippedStack(EquipmentSlot.HEAD));add(out,"Pecho",p.getEquippedStack(EquipmentSlot.CHEST));add(out,"Piernas",p.getEquippedStack(EquipmentSlot.LEGS));add(out,"Botas",p.getEquippedStack(EquipmentSlot.FEET));out.add("Forja avanzada: pendiente de conexión al servidor.");}
      case "Ajustes"->out.add("Tema actual: "+AetheriumTheme.current().label);
      default->{out.add(section+": pendiente de conectar con el servidor.");out.add("No se muestran datos inventados.");}
    } return out;
  }
  private void add(List<String> out,String label,ItemStack stack){
    if(stack.isEmpty()){out.add(label+": vacío");return;}
    String wear=stack.isDamageable()?" ("+(stack.getMaxDamage()-stack.getDamage())+"/"+stack.getMaxDamage()+")":"";
    out.add(label+": "+stack.getName().getString()+wear);
  }
  @Override public void renderBackground(DrawContext c,int mx,int my,float delta){
    c.fillGradient(0,0,width,height,color(),0xFF080A14); c.drawBorder(12,12,width-24,height-48,0xFFE8C77A);
  }
  @Override public void render(DrawContext c,int mx,int my,float delta){
    super.render(c,mx,my,delta); c.drawCenteredTextWithShadow(textRenderer,"✦ "+section.toUpperCase()+" ✦",width/2,28,0xFFE8C77A);
    if(client==null||client.player==null)return; List<String> values=lines();
    for(int i=0;i<values.size();i++)c.drawCenteredTextWithShadow(textRenderer,values.get(i),width/2,60+i*18,0xFFF0EAF7);
  }
  @Override public void close(){if(client!=null)client.setScreen(parent);}
  @Override public boolean shouldPause(){return false;}
}