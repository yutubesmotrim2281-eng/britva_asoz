package net.minecraft.client;

import com.mojang.serialization.Codec;
import net.minecraft.util.OptionEnum;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum InactivityFpsLimit implements OptionEnum, StringRepresentable {
   MINIMIZED(0, "minimized", "options.inactivityFpsLimit.minimized"),
   AFK(1, "afk", "options.inactivityFpsLimit.afk");

   public static final Codec<InactivityFpsLimit> CODEC = StringRepresentable.fromEnum(InactivityFpsLimit::values);
   private final int id;
   private final String serializedName;
   private final String key;

   InactivityFpsLimit(int arg2_mdedf7d5480235e7a, String arg3_mdedf7d5480235e7a, String arg4_mdedf7d5480235e7a) {
      this.id = arg2_mdedf7d5480235e7a;
      this.serializedName = arg3_mdedf7d5480235e7a;
      this.key = arg4_mdedf7d5480235e7a;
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
   public String getSerializedName() {
      return this.serializedName;
   }
}
