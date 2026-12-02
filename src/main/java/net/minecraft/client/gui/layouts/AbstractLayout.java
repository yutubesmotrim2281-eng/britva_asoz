package net.minecraft.client.gui.layouts;

import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractLayout implements Layout {
   private int x;
   private int y;
   protected int width;
   protected int height;

   @Override
   public int getX() {
      return this.x;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   public AbstractLayout(int arg0_mec139317a5d2f4a7, int arg1_mec139317a5d2f4a7, int arg2_mec139317a5d2f4a7, int arg3_mec139317a5d2f4a7) {
      this.x = arg0_mec139317a5d2f4a7;
      this.y = arg1_mec139317a5d2f4a7;
      this.width = arg2_mec139317a5d2f4a7;
      this.height = arg3_mec139317a5d2f4a7;
   }

   @Override
   public int getY() {
      return this.y;
   }

   @Override
   public void setX(int arg0_me024e93ce0c45cef) {
      this.visitChildren(arg1_me53925cec63c5770 -> {
         int local3_1_me53925cec63c5770 = arg1_me53925cec63c5770.getX() + (arg0_me024e93ce0c45cef - this.getX());
         arg1_me53925cec63c5770.setX(local3_1_me53925cec63c5770);
      });
      this.x = arg0_me024e93ce0c45cef;
   }

   @Override
   public void setY(int arg0_md8c2b796a4c0acfb) {
      this.visitChildren(arg1_md997c273c4f24838 -> {
         int local3_1_md997c273c4f24838 = arg1_md997c273c4f24838.getY() + (arg0_md8c2b796a4c0acfb - this.getY());
         arg1_md997c273c4f24838.setY(local3_1_md997c273c4f24838);
      });
      this.y = arg0_md8c2b796a4c0acfb;
   }

   @OnlyIn(Dist.CLIENT)
   protected abstract static class AbstractChildWrapper {
      public final LayoutElement child;
      public final LayoutSettings.LayoutSettingsImpl layoutSettings;

      public void setX(int arg0_m7cc6035face349d3, int arg1_m7cc6035face349d3) {
         float local3_1_m7cc6035face349d3 = this.layoutSettings.paddingLeft;
         float local4_2_m7cc6035face349d3 = arg1_m7cc6035face349d3 - this.child.getWidth() - this.layoutSettings.paddingRight;
         int local5_3_m7cc6035face349d3 = (int)Mth.lerp(this.layoutSettings.xAlignment, local3_1_m7cc6035face349d3, local4_2_m7cc6035face349d3);
         this.child.setX(local5_3_m7cc6035face349d3 + arg0_m7cc6035face349d3);
      }

      public void setY(int arg0_mc5f358bd26e203b1, int arg1_mc5f358bd26e203b1) {
         float local3_1_mc5f358bd26e203b1 = this.layoutSettings.paddingTop;
         float local4_2_mc5f358bd26e203b1 = arg1_mc5f358bd26e203b1 - this.child.getHeight() - this.layoutSettings.paddingBottom;
         int local5_3_mc5f358bd26e203b1 = Math.round(Mth.lerp(this.layoutSettings.yAlignment, local3_1_mc5f358bd26e203b1, local4_2_mc5f358bd26e203b1));
         this.child.setY(local5_3_mc5f358bd26e203b1 + arg0_mc5f358bd26e203b1);
      }

      public int getHeight() {
         return this.child.getHeight() + this.layoutSettings.paddingTop + this.layoutSettings.paddingBottom;
      }

      protected AbstractChildWrapper(LayoutElement arg0_mca6063ab81b1a8f7, LayoutSettings arg1_mca6063ab81b1a8f7) {
         this.child = arg0_mca6063ab81b1a8f7;
         this.layoutSettings = arg1_mca6063ab81b1a8f7.getExposed();
      }

      public int getWidth() {
         return this.child.getWidth() + this.layoutSettings.paddingLeft + this.layoutSettings.paddingRight;
      }
   }
}
