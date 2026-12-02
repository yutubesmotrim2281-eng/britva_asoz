package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.phys.Vec3;

public record SpawnParticlesEffect(
   ParticleOptions particle,
   SpawnParticlesEffect.PositionSource horizontalPosition,
   SpawnParticlesEffect.PositionSource verticalPosition,
   SpawnParticlesEffect.VelocitySource horizontalVelocity,
   SpawnParticlesEffect.VelocitySource verticalVelocity,
   FloatProvider speed
) implements EnchantmentEntityEffect {
   public static final MapCodec<SpawnParticlesEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m2f1e42a1dc3df648 -> arg0_m2f1e42a1dc3df648.group(
            ParticleTypes.CODEC.fieldOf("particle").forGetter(SpawnParticlesEffect::particle),
            SpawnParticlesEffect.PositionSource.CODEC.fieldOf("horizontal_position").forGetter(SpawnParticlesEffect::horizontalPosition),
            SpawnParticlesEffect.PositionSource.CODEC.fieldOf("vertical_position").forGetter(SpawnParticlesEffect::verticalPosition),
            SpawnParticlesEffect.VelocitySource.CODEC.fieldOf("horizontal_velocity").forGetter(SpawnParticlesEffect::horizontalVelocity),
            SpawnParticlesEffect.VelocitySource.CODEC.fieldOf("vertical_velocity").forGetter(SpawnParticlesEffect::verticalVelocity),
            FloatProvider.CODEC.optionalFieldOf("speed", ConstantFloat.ZERO).forGetter(SpawnParticlesEffect::speed)
         )
         .apply(arg0_m2f1e42a1dc3df648, SpawnParticlesEffect::new)
   );

   @Override
   public void apply(
      ServerLevel arg0_m72e6f6f496b69962,
      int arg1_m72e6f6f496b69962,
      EnchantedItemInUse arg2_m72e6f6f496b69962,
      Entity arg3_m72e6f6f496b69962,
      Vec3 arg4_m72e6f6f496b69962
   ) {
      RandomSource local6_1_m72e6f6f496b69962 = arg3_m72e6f6f496b69962.getRandom();
      Vec3 local7_2_m72e6f6f496b69962 = arg3_m72e6f6f496b69962.getKnownMovement();
      float local8_3_m72e6f6f496b69962 = arg3_m72e6f6f496b69962.getBbWidth();
      float local9_4_m72e6f6f496b69962 = arg3_m72e6f6f496b69962.getBbHeight();
      arg0_m72e6f6f496b69962.sendParticles(
         this.particle,
         this.horizontalPosition.getCoordinate(arg4_m72e6f6f496b69962.x(), arg4_m72e6f6f496b69962.x(), local8_3_m72e6f6f496b69962, local6_1_m72e6f6f496b69962),
         this.verticalPosition
            .getCoordinate(
               arg4_m72e6f6f496b69962.y(),
               arg4_m72e6f6f496b69962.y() + local9_4_m72e6f6f496b69962 / 2.0F,
               local9_4_m72e6f6f496b69962,
               local6_1_m72e6f6f496b69962
            ),
         this.horizontalPosition.getCoordinate(arg4_m72e6f6f496b69962.z(), arg4_m72e6f6f496b69962.z(), local8_3_m72e6f6f496b69962, local6_1_m72e6f6f496b69962),
         0,
         this.horizontalVelocity.getVelocity(local7_2_m72e6f6f496b69962.x(), local6_1_m72e6f6f496b69962),
         this.verticalVelocity.getVelocity(local7_2_m72e6f6f496b69962.y(), local6_1_m72e6f6f496b69962),
         this.horizontalVelocity.getVelocity(local7_2_m72e6f6f496b69962.z(), local6_1_m72e6f6f496b69962),
         this.speed.sample(local6_1_m72e6f6f496b69962)
      );
   }

   @Override
   public MapCodec<SpawnParticlesEffect> codec() {
      return CODEC;
   }

   public static SpawnParticlesEffect.PositionSource offsetFromEntityPosition(float arg0_mbf9f79ced40dcacc) {
      return new SpawnParticlesEffect.PositionSource(SpawnParticlesEffect.PositionSourceType.ENTITY_POSITION, arg0_mbf9f79ced40dcacc, 1.0F);
   }

   public static SpawnParticlesEffect.PositionSource inBoundingBox() {
      return new SpawnParticlesEffect.PositionSource(SpawnParticlesEffect.PositionSourceType.BOUNDING_BOX, 0.0F, 1.0F);
   }

   public static SpawnParticlesEffect.VelocitySource movementScaled(float arg0_m8d1f5343d433ed62) {
      return new SpawnParticlesEffect.VelocitySource(arg0_m8d1f5343d433ed62, ConstantFloat.ZERO);
   }

   public static SpawnParticlesEffect.VelocitySource fixedVelocity(FloatProvider arg0_m1c77ec6ff7a33084) {
      return new SpawnParticlesEffect.VelocitySource(0.0F, arg0_m1c77ec6ff7a33084);
   }

   public record PositionSource(SpawnParticlesEffect.PositionSourceType type, float offset, float scale) {
      public static final MapCodec<SpawnParticlesEffect.PositionSource> CODEC = RecordCodecBuilder.<SpawnParticlesEffect.PositionSource>mapCodec(
            arg0_mb4fe2e484066b65b -> arg0_mb4fe2e484066b65b.group(
                  SpawnParticlesEffect.PositionSourceType.CODEC.fieldOf("type").forGetter(SpawnParticlesEffect.PositionSource::type),
                  Codec.FLOAT.optionalFieldOf("offset", 0.0F).forGetter(SpawnParticlesEffect.PositionSource::offset),
                  ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("scale", 1.0F).forGetter(SpawnParticlesEffect.PositionSource::scale)
               )
               .apply(arg0_mb4fe2e484066b65b, SpawnParticlesEffect.PositionSource::new)
         )
         .validate(
            arg0_m69247ae2d6f585b8 -> arg0_m69247ae2d6f585b8.type() == SpawnParticlesEffect.PositionSourceType.ENTITY_POSITION
                  && arg0_m69247ae2d6f585b8.scale() != 1.0F
               ? DataResult.error(() -> "Cannot scale an entity position coordinate source")
               : DataResult.success(arg0_m69247ae2d6f585b8)
         );

      public double getCoordinate(
         double arg0_mc7ee57decb5ab06d, double arg1_mc7ee57decb5ab06d, float arg2_mc7ee57decb5ab06d, RandomSource arg3_mc7ee57decb5ab06d
      ) {
         return this.type.getCoordinate(arg0_mc7ee57decb5ab06d, arg1_mc7ee57decb5ab06d, arg2_mc7ee57decb5ab06d * this.scale, arg3_mc7ee57decb5ab06d)
            + this.offset;
      }
   }

   public enum PositionSourceType implements StringRepresentable {
      ENTITY_POSITION(
         "entity_position", (arg0_mbb745387d2eb1042, arg1_mbb745387d2eb1042, arg2_mbb745387d2eb1042, arg3_mbb745387d2eb1042) -> arg0_mbb745387d2eb1042
      ),
      BOUNDING_BOX(
         "in_bounding_box",
         (arg0_mb86262439e28dbcb, arg1_mb86262439e28dbcb, arg2_mb86262439e28dbcb, arg3_mb86262439e28dbcb) -> arg1_mb86262439e28dbcb
            + (arg3_mb86262439e28dbcb.nextDouble() - 0.5) * arg2_mb86262439e28dbcb
      );

      public static final Codec<SpawnParticlesEffect.PositionSourceType> CODEC = StringRepresentable.fromEnum(SpawnParticlesEffect.PositionSourceType::values);
      private final String id;
      private final SpawnParticlesEffect.PositionSourceType.CoordinateSource source;

      PositionSourceType(String arg2_ma723f8c8763301e9, SpawnParticlesEffect.PositionSourceType.CoordinateSource arg3_ma723f8c8763301e9) {
         this.id = arg2_ma723f8c8763301e9;
         this.source = arg3_ma723f8c8763301e9;
      }

      public double getCoordinate(
         double arg0_mffb58d1418075ba7, double arg1_mffb58d1418075ba7, float arg2_mffb58d1418075ba7, RandomSource arg3_mffb58d1418075ba7
      ) {
         return this.source.getCoordinate(arg0_mffb58d1418075ba7, arg1_mffb58d1418075ba7, arg2_mffb58d1418075ba7, arg3_mffb58d1418075ba7);
      }

      @Override
      public String getSerializedName() {
         return this.id;
      }

      @FunctionalInterface
      interface CoordinateSource {
         double getCoordinate(double var1, double var3, float var5, RandomSource var6);
      }
   }

   public record VelocitySource(float movementScale, FloatProvider base) {
      public static final MapCodec<SpawnParticlesEffect.VelocitySource> CODEC = RecordCodecBuilder.mapCodec(
         arg0_mfba25fe6af765c1a -> arg0_mfba25fe6af765c1a.group(
               Codec.FLOAT.optionalFieldOf("movement_scale", 0.0F).forGetter(SpawnParticlesEffect.VelocitySource::movementScale),
               FloatProvider.CODEC.optionalFieldOf("base", ConstantFloat.ZERO).forGetter(SpawnParticlesEffect.VelocitySource::base)
            )
            .apply(arg0_mfba25fe6af765c1a, SpawnParticlesEffect.VelocitySource::new)
      );

      public double getVelocity(double arg0_m8c6f6113756ce36b, RandomSource arg1_m8c6f6113756ce36b) {
         return arg0_m8c6f6113756ce36b * this.movementScale + this.base.sample(arg1_m8c6f6113756ce36b);
      }
   }
}
