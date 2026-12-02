package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public record VibrationInfo(
   Holder<GameEvent> gameEvent, float distance, Vec3 pos, @Nullable UUID uuid, @Nullable UUID projectileOwnerUuid, @Nullable Entity entity
) {
   public static final Codec<VibrationInfo> CODEC = RecordCodecBuilder.create(
      arg0_mbe73e0d856200a68 -> arg0_mbe73e0d856200a68.group(
            GameEvent.CODEC.fieldOf("game_event").forGetter(VibrationInfo::gameEvent),
            Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("distance").forGetter(VibrationInfo::distance),
            Vec3.CODEC.fieldOf("pos").forGetter(VibrationInfo::pos),
            UUIDUtil.CODEC.lenientOptionalFieldOf("source").forGetter(arg0_mcca14f25bf3a7ce8 -> Optional.ofNullable(arg0_mcca14f25bf3a7ce8.uuid())),
            UUIDUtil.CODEC
               .lenientOptionalFieldOf("projectile_owner")
               .forGetter(arg0_md1dc4f8568daa4f1 -> Optional.ofNullable(arg0_md1dc4f8568daa4f1.projectileOwnerUuid()))
         )
         .apply(
            arg0_mbe73e0d856200a68,
            (arg0_m6780ca0c06ef9ef5, arg1_m6780ca0c06ef9ef5, arg2_m6780ca0c06ef9ef5, arg3_m6780ca0c06ef9ef5, arg4_m6780ca0c06ef9ef5) -> new VibrationInfo(
               arg0_m6780ca0c06ef9ef5, arg1_m6780ca0c06ef9ef5, arg2_m6780ca0c06ef9ef5, arg3_m6780ca0c06ef9ef5.orElse(null), arg4_m6780ca0c06ef9ef5.orElse(null)
            )
         )
   );

   public VibrationInfo(
      Holder<GameEvent> arg0_m33afabc1cadf94cc,
      float arg1_m33afabc1cadf94cc,
      Vec3 arg2_m33afabc1cadf94cc,
      @Nullable UUID arg3_m33afabc1cadf94cc,
      @Nullable UUID arg4_m33afabc1cadf94cc
   ) {
      this(arg0_m33afabc1cadf94cc, arg1_m33afabc1cadf94cc, arg2_m33afabc1cadf94cc, arg3_m33afabc1cadf94cc, arg4_m33afabc1cadf94cc, null);
   }

   public Optional<Entity> getEntity(ServerLevel arg0_me173ab27eb714b6f) {
      return Optional.ofNullable(this.entity).or(() -> Optional.ofNullable(this.uuid).map(arg0_me173ab27eb714b6f::getEntity));
   }

   @Nullable
   private static UUID getProjectileOwner(@Nullable Entity arg0_m068de2e856e671d3) {
      return arg0_m068de2e856e671d3 instanceof Projectile local1_1_m068de2e856e671d3 && local1_1_m068de2e856e671d3.getOwner() != null
         ? local1_1_m068de2e856e671d3.getOwner().getUUID()
         : null;
   }

   public Optional<Entity> getProjectileOwner(ServerLevel arg0_m5438a28b4282a78d) {
      return this.getEntity(arg0_m5438a28b4282a78d)
         .filter(arg0_me08e36013dbc368e -> arg0_me08e36013dbc368e instanceof Projectile)
         .map(arg0_m84ad1c059e40a671 -> (Projectile)arg0_m84ad1c059e40a671)
         .map(Projectile::getOwner)
         .or(() -> Optional.ofNullable(this.projectileOwnerUuid).map(arg0_m5438a28b4282a78d::getEntity));
   }

   public VibrationInfo(
      Holder<GameEvent> arg0_m2c532987dbe2b9c0, float arg1_m2c532987dbe2b9c0, Vec3 arg2_m2c532987dbe2b9c0, @Nullable Entity arg3_m2c532987dbe2b9c0
   ) {
      this(
         arg0_m2c532987dbe2b9c0,
         arg1_m2c532987dbe2b9c0,
         arg2_m2c532987dbe2b9c0,
         arg3_m2c532987dbe2b9c0 == null ? null : arg3_m2c532987dbe2b9c0.getUUID(),
         getProjectileOwner(arg3_m2c532987dbe2b9c0),
         arg3_m2c532987dbe2b9c0
      );
   }
}
