package net.minecraft.client;

import com.mojang.serialization.Codec;
import net.minecraft.util.OptionEnum;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum CloudStatus implements OptionEnum, StringRepresentable {
   OFF(0, "false", "options.off"),
   FAST(1, "fast", "options.clouds.fast"),
   FANCY(2, "true", "options.clouds.fancy");

   public static final Codec<CloudStatus> CODEC = StringRepresentable.fromEnum(CloudStatus::values);
   private final int id;
   private final String legacyName;
   private final String key;

   CloudStatus(int arg2_mc5179d53d2bb4469, String arg3_mc5179d53d2bb4469, String arg4_mc5179d53d2bb4469) {
      this.id = arg2_mc5179d53d2bb4469;
      this.legacyName = arg3_mc5179d53d2bb4469;
      this.key = arg4_mc5179d53d2bb4469;
   }

   @Override
   public String getSerializedName() {
      return this.legacyName;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }
}
