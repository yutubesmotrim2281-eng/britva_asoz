package net.minecraft.world.item.consume_effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public record TeleportRandomlyConsumeEffect(float diameter) implements ConsumeEffect {
   private static final float DEFAULT_DIAMETER = 16.0F;
   public static final MapCodec<TeleportRandomlyConsumeEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma133da4b4ec8ddeb -> arg0_ma133da4b4ec8ddeb.group(
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("diameter", 16.0F).forGetter(TeleportRandomlyConsumeEffect::diameter)
         )
         .apply(arg0_ma133da4b4ec8ddeb, TeleportRandomlyConsumeEffect::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, TeleportRandomlyConsumeEffect> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.FLOAT, TeleportRandomlyConsumeEffect::diameter, TeleportRandomlyConsumeEffect::new
   );

   @Override
   public ConsumeEffect.Type<TeleportRandomlyConsumeEffect> getType() {
      return ConsumeEffect.Type.TELEPORT_RANDOMLY;
   }

   public TeleportRandomlyConsumeEffect() {
      this(16.0F);
   }

   @Override
   public boolean apply(Level arg0_md25db73929d47b60, ItemStack arg1_md25db73929d47b60, LivingEntity arg2_md25db73929d47b60) {
      boolean local4_1_md25db73929d47b60 = false;

      for (int local5_2_md25db73929d47b60 = 0; local5_2_md25db73929d47b60 < 16; local5_2_md25db73929d47b60++) {
         double local6_3_md25db73929d47b60 = arg2_md25db73929d47b60.getX() + (arg2_md25db73929d47b60.getRandom().nextDouble() - 0.5) * this.diameter;
         double local8_4_md25db73929d47b60 = Mth.clamp(
            arg2_md25db73929d47b60.getY() + (arg2_md25db73929d47b60.getRandom().nextDouble() - 0.5) * this.diameter,
            arg0_md25db73929d47b60.getMinY(),
            arg0_md25db73929d47b60.getMinY() + ((ServerLevel)arg0_md25db73929d47b60).getLogicalHeight() - 1
         );
         double local10_5_md25db73929d47b60 = arg2_md25db73929d47b60.getZ() + (arg2_md25db73929d47b60.getRandom().nextDouble() - 0.5) * this.diameter;
         if (arg2_md25db73929d47b60.isPassenger()) {
            arg2_md25db73929d47b60.stopRiding();
         }

         Vec3 local12_7_md25db73929d47b60 = arg2_md25db73929d47b60.position();
         if (arg2_md25db73929d47b60.randomTeleport(local6_3_md25db73929d47b60, local8_4_md25db73929d47b60, local10_5_md25db73929d47b60, true)) {
            arg0_md25db73929d47b60.gameEvent(GameEvent.TELEPORT, local12_7_md25db73929d47b60, GameEvent.Context.of(arg2_md25db73929d47b60));
            SoundSource local13_9_md25db73929d47b60;
            SoundEvent local14_8_md25db73929d47b60;
            if (arg2_md25db73929d47b60 instanceof Fox) {
               local14_8_md25db73929d47b60 = SoundEvents.FOX_TELEPORT;
               local13_9_md25db73929d47b60 = SoundSource.NEUTRAL;
            } else {
               local14_8_md25db73929d47b60 = SoundEvents.CHORUS_FRUIT_TELEPORT;
               local13_9_md25db73929d47b60 = SoundSource.PLAYERS;
            }

            arg0_md25db73929d47b60.playSound(
               null,
               arg2_md25db73929d47b60.getX(),
               arg2_md25db73929d47b60.getY(),
               arg2_md25db73929d47b60.getZ(),
               local14_8_md25db73929d47b60,
               local13_9_md25db73929d47b60
            );
            arg2_md25db73929d47b60.resetFallDistance();
            local4_1_md25db73929d47b60 = true;
            break;
         }
      }

      if (local4_1_md25db73929d47b60 && arg2_md25db73929d47b60 instanceof Player local5_15_md25db73929d47b60) {
         local5_15_md25db73929d47b60.resetCurrentImpulseContext();
      }

      return local4_1_md25db73929d47b60;
   }
}
