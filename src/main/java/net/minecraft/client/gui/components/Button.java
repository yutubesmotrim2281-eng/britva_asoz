package net.minecraft.client.gui.components;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Button extends AbstractButton {
   public static final int SMALL_WIDTH = 120;
   public static final int DEFAULT_WIDTH = 150;
   public static final int BIG_WIDTH = 200;
   public static final int DEFAULT_HEIGHT = 20;
   public static final int DEFAULT_SPACING = 8;
   protected static final Button.CreateNarration DEFAULT_NARRATION = arg0_mfbfa82f2e97cddfd -> arg0_mfbfa82f2e97cddfd.get();
   protected final Button.OnPress onPress;
   protected final Button.CreateNarration createNarration;

   public static Button.Builder builder(Component arg0_m50679927ae8093bc, Button.OnPress arg1_m50679927ae8093bc) {
      return new Button.Builder(arg0_m50679927ae8093bc, arg1_m50679927ae8093bc);
   }

   @Override
   public void onPress() {
      this.onPress.onPress(this);
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      return this.createNarration.createNarrationMessage(() -> super.createNarrationMessage());
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_me4d5fa917075e141) {
      this.defaultButtonNarrationText(arg0_me4d5fa917075e141);
   }

   public Button(
      int arg0_me394d651f90596dc,
      int arg1_me394d651f90596dc,
      int arg2_me394d651f90596dc,
      int arg3_me394d651f90596dc,
      Component arg4_me394d651f90596dc,
      Button.OnPress arg5_me394d651f90596dc,
      Button.CreateNarration arg6_me394d651f90596dc
   ) {
      super(arg0_me394d651f90596dc, arg1_me394d651f90596dc, arg2_me394d651f90596dc, arg3_me394d651f90596dc, arg4_me394d651f90596dc);
      this.onPress = arg5_me394d651f90596dc;
      this.createNarration = arg6_me394d651f90596dc;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final Component message;
      private final Button.OnPress onPress;
      @Nullable
      private Tooltip tooltip;
      private int x;
      private int y;
      private int width = 150;
      private int height = 20;
      private Button.CreateNarration createNarration = Button.DEFAULT_NARRATION;

      public Button.Builder createNarration(Button.CreateNarration arg0_m8246be48d70f7113) {
         this.createNarration = arg0_m8246be48d70f7113;
         return this;
      }

      public Button.Builder tooltip(@Nullable Tooltip arg0_m8bcd6f20be7cc50e) {
         this.tooltip = arg0_m8bcd6f20be7cc50e;
         return this;
      }

      public Builder(Component arg0_m9911255bd53c2ee5, Button.OnPress arg1_m9911255bd53c2ee5) {
         this.message = arg0_m9911255bd53c2ee5;
         this.onPress = arg1_m9911255bd53c2ee5;
      }

      public Button.Builder bounds(int arg0_m10d5ecf9f478d680, int arg1_m10d5ecf9f478d680, int arg2_m10d5ecf9f478d680, int arg3_m10d5ecf9f478d680) {
         return this.pos(arg0_m10d5ecf9f478d680, arg1_m10d5ecf9f478d680).size(arg2_m10d5ecf9f478d680, arg3_m10d5ecf9f478d680);
      }

      public Button.Builder width(int arg0_mad2c3b31610db1cb) {
         this.width = arg0_mad2c3b31610db1cb;
         return this;
      }

      public Button.Builder pos(int arg0_maf736d3e04d7cccd, int arg1_maf736d3e04d7cccd) {
         this.x = arg0_maf736d3e04d7cccd;
         this.y = arg1_maf736d3e04d7cccd;
         return this;
      }

      public Button.Builder size(int arg0_mdf343b14b11a44fb, int arg1_mdf343b14b11a44fb) {
         this.width = arg0_mdf343b14b11a44fb;
         this.height = arg1_mdf343b14b11a44fb;
         return this;
      }

      public Button build() {
         Button local1_1_m1ec0d20f781bc0ab = new Button(this.x, this.y, this.width, this.height, this.message, this.onPress, this.createNarration);
         local1_1_m1ec0d20f781bc0ab.setTooltip(this.tooltip);
         return local1_1_m1ec0d20f781bc0ab;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface CreateNarration {
      MutableComponent createNarrationMessage(Supplier<MutableComponent> var1);
   }

   @OnlyIn(Dist.CLIENT)
   public interface OnPress {
      void onPress(Button var1);
   }
}
