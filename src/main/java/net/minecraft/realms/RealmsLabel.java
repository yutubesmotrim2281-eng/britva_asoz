package net.minecraft.realms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsLabel implements Renderable {
   private final Component text;
   private final int x;
   private final int y;
   private final int color;

   @Override
   public void render(GuiGraphics arg0_m4457734c7bdd8483, int arg1_m4457734c7bdd8483, int arg2_m4457734c7bdd8483, float arg3_m4457734c7bdd8483) {
      arg0_m4457734c7bdd8483.drawCenteredString(Minecraft.getInstance().font, this.text, this.x, this.y, this.color);
   }

   public RealmsLabel(Component arg0_m235df13444c85d48, int arg1_m235df13444c85d48, int arg2_m235df13444c85d48, int arg3_m235df13444c85d48) {
      this.text = arg0_m235df13444c85d48;
      this.x = arg1_m235df13444c85d48;
      this.y = arg2_m235df13444c85d48;
      this.color = arg3_m235df13444c85d48;
   }

   public Component getText() {
      return this.text;
   }
}
