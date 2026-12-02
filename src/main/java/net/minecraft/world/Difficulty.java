package net.minecraft.world;

import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum Difficulty implements StringRepresentable {
   PEACEFUL(0, "peaceful"),
   EASY(1, "easy"),
   NORMAL(2, "normal"),
   HARD(3, "hard");

   public static final StringRepresentable.EnumCodec<Difficulty> CODEC = StringRepresentable.fromEnum(Difficulty::values);
   private static final IntFunction<Difficulty> BY_ID = ByIdMap.continuous(Difficulty::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
   private final int id;
   private final String key;

   Difficulty(int arg2_mb6d621200d6596c3, String arg3_mb6d621200d6596c3) {
      this.id = arg2_mb6d621200d6596c3;
      this.key = arg3_mb6d621200d6596c3;
   }

   public int getId() {
      return this.id;
   }

   public Component getDisplayName() {
      return Component.translatable("options.difficulty." + this.key);
   }

   public Component getInfo() {
      return Component.translatable("options.difficulty." + this.key + ".info");
   }

   public static Difficulty byId(int arg0_m2d0aa0013130767b) {
      return BY_ID.apply(arg0_m2d0aa0013130767b);
   }

   @Nullable
   public static Difficulty byName(String arg0_mc551bb153b653c09) {
      return CODEC.byName(arg0_mc551bb153b653c09);
   }

   public String getKey() {
      return this.key;
   }

   @Override
   public String getSerializedName() {
      return this.key;
   }
}
