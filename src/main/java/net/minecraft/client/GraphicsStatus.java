package net.minecraft.client;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum GraphicsStatus implements OptionEnum {
   FAST(0, "options.graphics.fast"),
   FANCY(1, "options.graphics.fancy"),
   FABULOUS(2, "options.graphics.fabulous");

   private static final IntFunction<GraphicsStatus> BY_ID = ByIdMap.continuous(GraphicsStatus::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String key;

   GraphicsStatus(int arg2_m537694eb4367715f, String arg3_m537694eb4367715f) {
      this.id = arg2_m537694eb4367715f;
      this.key = arg3_m537694eb4367715f;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   @Override
   public String toString() {
      return switch (this) {
         case FAST -> "fast";
         case FANCY -> "fancy";
         case FABULOUS -> "fabulous";
      };
   }

   public static GraphicsStatus byId(int arg0_mf5d59b48f133774e) {
      return BY_ID.apply(arg0_mf5d59b48f133774e);
   }
}
