package net.minecraft.client;

import java.util.function.IntFunction;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.OptionEnum;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum AttackIndicatorStatus implements OptionEnum {
   OFF(0, "options.off"),
   CROSSHAIR(1, "options.attack.crosshair"),
   HOTBAR(2, "options.attack.hotbar");

   private static final IntFunction<AttackIndicatorStatus> BY_ID = ByIdMap.continuous(AttackIndicatorStatus::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String key;

   AttackIndicatorStatus(int arg2_mcfe3bcd75766c96b, String arg3_mcfe3bcd75766c96b) {
      this.id = arg2_mcfe3bcd75766c96b;
      this.key = arg3_mcfe3bcd75766c96b;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   public static AttackIndicatorStatus byId(int arg0_m6c58d54a17e18a44) {
      return BY_ID.apply(arg0_m6c58d54a17e18a44);
   }
}
