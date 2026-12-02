package net.minecraft.client.gui.screens.inventory;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CyclingSlotBackground {
   private static final int ICON_CHANGE_TICK_RATE = 30;
   private static final int ICON_SIZE = 16;
   private static final int ICON_TRANSITION_TICK_DURATION = 4;
   private final int slotIndex;
   private List<ResourceLocation> icons = List.of();
   private int tick;
   private int iconIndex;

   private float getIconTransitionTransparency(float arg0_ma7b7a3271a6521e3) {
      float local2_1_ma7b7a3271a6521e3 = this.tick % 30 + arg0_ma7b7a3271a6521e3;
      return Math.min(local2_1_ma7b7a3271a6521e3, 4.0F) / 4.0F;
   }

   public void render(
      AbstractContainerMenu arg0_m88c58650f05d342a,
      GuiGraphics arg1_m88c58650f05d342a,
      float arg2_m88c58650f05d342a,
      int arg3_m88c58650f05d342a,
      int arg4_m88c58650f05d342a
   ) {
      Slot local6_1_m88c58650f05d342a = arg0_m88c58650f05d342a.getSlot(this.slotIndex);
      if (!this.icons.isEmpty() && !local6_1_m88c58650f05d342a.hasItem()) {
         boolean local7_4_m88c58650f05d342a = this.icons.size() > 1 && this.tick >= 30;
         float local8_7_m88c58650f05d342a = local7_4_m88c58650f05d342a ? this.getIconTransitionTransparency(arg2_m88c58650f05d342a) : 1.0F;
         if (local8_7_m88c58650f05d342a < 1.0F) {
            int local9_8_m88c58650f05d342a = Math.floorMod(this.iconIndex - 1, this.icons.size());
            this.renderIcon(
               local6_1_m88c58650f05d342a,
               this.icons.get(local9_8_m88c58650f05d342a),
               1.0F - local8_7_m88c58650f05d342a,
               arg1_m88c58650f05d342a,
               arg3_m88c58650f05d342a,
               arg4_m88c58650f05d342a
            );
         }

         this.renderIcon(
            local6_1_m88c58650f05d342a,
            this.icons.get(this.iconIndex),
            local8_7_m88c58650f05d342a,
            arg1_m88c58650f05d342a,
            arg3_m88c58650f05d342a,
            arg4_m88c58650f05d342a
         );
      }
   }

   public void tick(List<ResourceLocation> arg0_m0318d5091a01666a) {
      if (!this.icons.equals(arg0_m0318d5091a01666a)) {
         this.icons = arg0_m0318d5091a01666a;
         this.iconIndex = 0;
      }

      if (!this.icons.isEmpty() && ++this.tick % 30 == 0) {
         this.iconIndex = (this.iconIndex + 1) % this.icons.size();
      }
   }

   private void renderIcon(
      Slot arg0_m8759edf5a570aa50,
      ResourceLocation arg1_m8759edf5a570aa50,
      float arg2_m8759edf5a570aa50,
      GuiGraphics arg3_m8759edf5a570aa50,
      int arg4_m8759edf5a570aa50,
      int arg5_m8759edf5a570aa50
   ) {
      arg3_m8759edf5a570aa50.blitSprite(
         RenderType::guiTextured,
         arg1_m8759edf5a570aa50,
         arg4_m8759edf5a570aa50 + arg0_m8759edf5a570aa50.x,
         arg5_m8759edf5a570aa50 + arg0_m8759edf5a570aa50.y,
         16,
         16,
         ARGB.white(arg2_m8759edf5a570aa50)
      );
   }

   public CyclingSlotBackground(int arg0_m0c62aec43af3c004) {
      this.slotIndex = arg0_m0c62aec43af3c004;
   }
}
