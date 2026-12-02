package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.PositionSource;

public class VibrationParticleOption implements ParticleOptions {
   private static final Codec<PositionSource> SAFE_POSITION_SOURCE_CODEC = PositionSource.CODEC
      .validate(
         arg0_m6604fe7a22493118 -> arg0_m6604fe7a22493118 instanceof EntityPositionSource
            ? DataResult.error(() -> "Entity position sources are not allowed")
            : DataResult.success(arg0_m6604fe7a22493118)
      );
   public static final MapCodec<VibrationParticleOption> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m53e562b349fc7ffc -> arg0_m53e562b349fc7ffc.group(
            SAFE_POSITION_SOURCE_CODEC.fieldOf("destination").forGetter(VibrationParticleOption::getDestination),
            Codec.INT.fieldOf("arrival_in_ticks").forGetter(VibrationParticleOption::getArrivalInTicks)
         )
         .apply(arg0_m53e562b349fc7ffc, VibrationParticleOption::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, VibrationParticleOption> STREAM_CODEC = StreamCodec.composite(
      PositionSource.STREAM_CODEC,
      VibrationParticleOption::getDestination,
      ByteBufCodecs.VAR_INT,
      VibrationParticleOption::getArrivalInTicks,
      VibrationParticleOption::new
   );
   private final PositionSource destination;
   private final int arrivalInTicks;

   public PositionSource getDestination() {
      return this.destination;
   }

   @Override
   public ParticleType<VibrationParticleOption> getType() {
      return ParticleTypes.VIBRATION;
   }

   public VibrationParticleOption(PositionSource arg0_mb80742aa0756ae3a, int arg1_mb80742aa0756ae3a) {
      this.destination = arg0_mb80742aa0756ae3a;
      this.arrivalInTicks = arg1_mb80742aa0756ae3a;
   }

   public int getArrivalInTicks() {
      return this.arrivalInTicks;
   }
}
