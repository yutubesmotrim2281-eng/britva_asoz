package net.minecraft.world.item.consume_effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record ApplyStatusEffectsConsumeEffect(List<MobEffectInstance> effects, float probability) implements ConsumeEffect {
   public static final MapCodec<ApplyStatusEffectsConsumeEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf2ef06a96ce88a3d -> arg0_mf2ef06a96ce88a3d.group(
            MobEffectInstance.CODEC.listOf().fieldOf("effects").forGetter(ApplyStatusEffectsConsumeEffect::effects),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("probability", 1.0F).forGetter(ApplyStatusEffectsConsumeEffect::probability)
         )
         .apply(arg0_mf2ef06a96ce88a3d, ApplyStatusEffectsConsumeEffect::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ApplyStatusEffectsConsumeEffect> STREAM_CODEC = StreamCodec.composite(
      MobEffectInstance.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ApplyStatusEffectsConsumeEffect::effects,
      ByteBufCodecs.FLOAT,
      ApplyStatusEffectsConsumeEffect::probability,
      ApplyStatusEffectsConsumeEffect::new
   );

   @Override
   public ConsumeEffect.Type<ApplyStatusEffectsConsumeEffect> getType() {
      return ConsumeEffect.Type.APPLY_EFFECTS;
   }

   public ApplyStatusEffectsConsumeEffect(MobEffectInstance arg0_m66dc34e82bb0c04f) {
      this(arg0_m66dc34e82bb0c04f, 1.0F);
   }

   public ApplyStatusEffectsConsumeEffect(List<MobEffectInstance> arg0_m2dfdce5bf701aa39) {
      this(arg0_m2dfdce5bf701aa39, 1.0F);
   }

   @Override
   public boolean apply(Level arg0_m551ac27c0f2a47a1, ItemStack arg1_m551ac27c0f2a47a1, LivingEntity arg2_m551ac27c0f2a47a1) {
      if (arg2_m551ac27c0f2a47a1.getRandom().nextFloat() >= this.probability) {
         return false;
      }

      boolean local4_2_m551ac27c0f2a47a1 = false;

      for (MobEffectInstance local6_4_m551ac27c0f2a47a1 : this.effects) {
         if (arg2_m551ac27c0f2a47a1.addEffect(new MobEffectInstance(local6_4_m551ac27c0f2a47a1))) {
            local4_2_m551ac27c0f2a47a1 = true;
         }
      }

      return local4_2_m551ac27c0f2a47a1;
   }

   public ApplyStatusEffectsConsumeEffect(MobEffectInstance arg0_m03e5af17a48a3709, float arg1_m03e5af17a48a3709) {
      this(List.of(arg0_m03e5af17a48a3709), arg1_m03e5af17a48a3709);
   }
}
