package net.minecraft.world.entity.ai.attributes;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class Attribute {
   public static final Codec<Holder<Attribute>> CODEC = BuiltInRegistries.ATTRIBUTE.holderByNameCodec();
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Attribute>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE);
   private final double defaultValue;
   private boolean syncable;
   private final String descriptionId;
   private Attribute.Sentiment sentiment = Attribute.Sentiment.POSITIVE;

   public Attribute setSentiment(Attribute.Sentiment arg0_m4c70c3caeaf7dd70) {
      this.sentiment = arg0_m4c70c3caeaf7dd70;
      return this;
   }

   public boolean isClientSyncable() {
      return this.syncable;
   }

   protected Attribute(String arg0_m0e9da3d83bc19f21, double arg1_m0e9da3d83bc19f21) {
      this.defaultValue = arg1_m0e9da3d83bc19f21;
      this.descriptionId = arg0_m0e9da3d83bc19f21;
   }

   public Attribute setSyncable(boolean arg0_m33ec240c07319272) {
      this.syncable = arg0_m33ec240c07319272;
      return this;
   }

   public double getDefaultValue() {
      return this.defaultValue;
   }

   public String getDescriptionId() {
      return this.descriptionId;
   }

   public double sanitizeValue(double arg0_m3f01e844305fc2bf) {
      return arg0_m3f01e844305fc2bf;
   }

   public ChatFormatting getStyle(boolean arg0_m42fbb000246f0499) {
      return this.sentiment.getStyle(arg0_m42fbb000246f0499);
   }

   public enum Sentiment {
      POSITIVE,
      NEUTRAL,
      NEGATIVE;

      public ChatFormatting getStyle(boolean arg0_mc7e29e24cc4366ef) {
         return switch (this) {
            case POSITIVE -> arg0_mc7e29e24cc4366ef ? ChatFormatting.BLUE : ChatFormatting.RED;
            case NEUTRAL -> ChatFormatting.GRAY;
            case NEGATIVE -> arg0_mc7e29e24cc4366ef ? ChatFormatting.RED : ChatFormatting.BLUE;
         };
      }
   }
}
