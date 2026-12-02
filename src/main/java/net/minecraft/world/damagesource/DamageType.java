package net.minecraft.world.damagesource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;

public record DamageType(String msgId, DamageScaling scaling, float exhaustion, DamageEffects effects, DeathMessageType deathMessageType) {
   public static final Codec<DamageType> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_m78bab0ab20ee8278 -> arg0_m78bab0ab20ee8278.group(
            Codec.STRING.fieldOf("message_id").forGetter(DamageType::msgId),
            DamageScaling.CODEC.fieldOf("scaling").forGetter(DamageType::scaling),
            Codec.FLOAT.fieldOf("exhaustion").forGetter(DamageType::exhaustion),
            DamageEffects.CODEC.optionalFieldOf("effects", DamageEffects.HURT).forGetter(DamageType::effects),
            DeathMessageType.CODEC.optionalFieldOf("death_message_type", DeathMessageType.DEFAULT).forGetter(DamageType::deathMessageType)
         )
         .apply(arg0_m78bab0ab20ee8278, DamageType::new)
   );
   public static final Codec<Holder<DamageType>> CODEC = RegistryFixedCodec.create(Registries.DAMAGE_TYPE);
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<DamageType>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.DAMAGE_TYPE);

   public DamageType(String arg0_mc606bb170ce636cb, float arg1_mc606bb170ce636cb, DamageEffects arg2_mc606bb170ce636cb) {
      this(arg0_mc606bb170ce636cb, DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, arg1_mc606bb170ce636cb, arg2_mc606bb170ce636cb);
   }

   public DamageType(String arg0_m261f5dfb7471179d, DamageScaling arg1_m261f5dfb7471179d, float arg2_m261f5dfb7471179d) {
      this(arg0_m261f5dfb7471179d, arg1_m261f5dfb7471179d, arg2_m261f5dfb7471179d, DamageEffects.HURT, DeathMessageType.DEFAULT);
   }

   public DamageType(String arg0_m12800d3f7c7e0753, float arg1_m12800d3f7c7e0753) {
      this(arg0_m12800d3f7c7e0753, DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, arg1_m12800d3f7c7e0753);
   }

   public DamageType(String arg0_md884a5ade4ef29da, DamageScaling arg1_md884a5ade4ef29da, float arg2_md884a5ade4ef29da, DamageEffects arg3_md884a5ade4ef29da) {
      this(arg0_md884a5ade4ef29da, arg1_md884a5ade4ef29da, arg2_md884a5ade4ef29da, arg3_md884a5ade4ef29da, DeathMessageType.DEFAULT);
   }
}
