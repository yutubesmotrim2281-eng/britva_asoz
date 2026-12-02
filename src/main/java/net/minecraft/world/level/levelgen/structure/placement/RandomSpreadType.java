package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

public enum RandomSpreadType implements StringRepresentable {
   LINEAR("linear"),
   TRIANGULAR("triangular");

   public static final Codec<RandomSpreadType> CODEC = StringRepresentable.fromEnum(RandomSpreadType::values);
   private final String id;

   RandomSpreadType(String arg2_md48d33fb42c90f0f) {
      this.id = arg2_md48d33fb42c90f0f;
   }

   @Override
   public String getSerializedName() {
      return this.id;
   }

   public int evaluate(RandomSource arg0_m25319dde486c5fe2, int arg1_m25319dde486c5fe2) {
      return switch (this) {
         case LINEAR -> arg0_m25319dde486c5fe2.nextInt(arg1_m25319dde486c5fe2);
         case TRIANGULAR -> (arg0_m25319dde486c5fe2.nextInt(arg1_m25319dde486c5fe2) + arg0_m25319dde486c5fe2.nextInt(arg1_m25319dde486c5fe2)) / 2;
      };
   }
}
