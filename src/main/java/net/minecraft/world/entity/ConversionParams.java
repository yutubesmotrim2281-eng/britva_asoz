package net.minecraft.world.entity;

import javax.annotation.Nullable;
import net.minecraft.world.scores.PlayerTeam;

public record ConversionParams(ConversionType type, boolean keepEquipment, boolean preserveCanPickUpLoot, @Nullable PlayerTeam team) {
   public static ConversionParams single(Mob arg0_m2ed1e1ffc5185c6d, boolean arg1_m2ed1e1ffc5185c6d, boolean arg2_m2ed1e1ffc5185c6d) {
      return new ConversionParams(ConversionType.SINGLE, arg1_m2ed1e1ffc5185c6d, arg2_m2ed1e1ffc5185c6d, arg0_m2ed1e1ffc5185c6d.getTeam());
   }

   @FunctionalInterface
   public interface AfterConversion<T extends Mob> {
      void finalizeConversion(T var1);
   }
}
