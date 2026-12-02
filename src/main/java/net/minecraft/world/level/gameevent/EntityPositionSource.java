package net.minecraft.world.level.gameevent;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntityPositionSource implements PositionSource {
   public static final MapCodec<EntityPositionSource> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1ca245457d71c1ae -> arg0_m1ca245457d71c1ae.group(
            UUIDUtil.CODEC.fieldOf("source_entity").forGetter(EntityPositionSource::getUuid),
            Codec.FLOAT.fieldOf("y_offset").orElse(0.0F).forGetter(arg0_m65c4580f266ded07 -> arg0_m65c4580f266ded07.yOffset)
         )
         .apply(
            arg0_m1ca245457d71c1ae,
            (arg0_m49524be29606125c, arg1_m49524be29606125c) -> new EntityPositionSource(
               Either.right(Either.left(arg0_m49524be29606125c)), arg1_m49524be29606125c
            )
         )
   );
   public static final StreamCodec<ByteBuf, EntityPositionSource> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      EntityPositionSource::getId,
      ByteBufCodecs.FLOAT,
      arg0_meda640ef02554a4a -> arg0_meda640ef02554a4a.yOffset,
      (arg0_mb0d8ca271b9c5146, arg1_mb0d8ca271b9c5146) -> new EntityPositionSource(Either.right(Either.right(arg0_mb0d8ca271b9c5146)), arg1_mb0d8ca271b9c5146)
   );
   private Either<Entity, Either<UUID, Integer>> entityOrUuidOrId;
   private final float yOffset;

   private EntityPositionSource(Either<Entity, Either<UUID, Integer>> arg0_mf1589a5d6f0c79d3, float arg1_mf1589a5d6f0c79d3) {
      this.entityOrUuidOrId = arg0_mf1589a5d6f0c79d3;
      this.yOffset = arg1_mf1589a5d6f0c79d3;
   }

   private UUID getUuid() {
      return this.entityOrUuidOrId.map(Entity::getUUID, arg0_m8883b40806a1337a -> arg0_m8883b40806a1337a.map(Function.identity(), arg0_m6eab69aa0af59d68 -> {
         throw new RuntimeException("Unable to get entityId from uuid");
      }));
   }

   @Override
   public Optional<Vec3> getPosition(Level arg0_m9815ddaf96c9276f) {
      if (this.entityOrUuidOrId.left().isEmpty()) {
         this.resolveEntity(arg0_m9815ddaf96c9276f);
      }

      return this.entityOrUuidOrId.left().map(arg0_maff2349d2e9d8669 -> arg0_maff2349d2e9d8669.position().add(0.0, this.yOffset, 0.0));
   }

   private int getId() {
      return this.entityOrUuidOrId.map(Entity::getId, arg0_ma1ffdf4fb01ba2fc -> arg0_ma1ffdf4fb01ba2fc.map(arg0_m558c820b1116d3f0 -> {
         throw new IllegalStateException("Unable to get entityId from uuid");
      }, Function.identity()));
   }

   private void resolveEntity(Level arg0_m4d5b4fd5826b5e9c) {
      this.entityOrUuidOrId
         .map(
            Optional::of,
            arg1_m9f7bf7116327a0ab -> Optional.ofNullable(
               arg1_m9f7bf7116327a0ab.map(
                  arg1_mc1e583f8481c3970 -> arg0_m4d5b4fd5826b5e9c instanceof ServerLevel local2_1_mc1e583f8481c3970
                     ? local2_1_mc1e583f8481c3970.getEntity(arg1_mc1e583f8481c3970)
                     : null,
                  arg0_m4d5b4fd5826b5e9c::getEntity
               )
            )
         )
         .ifPresent(arg0_m321301f96783f892 -> this.entityOrUuidOrId = Either.left(arg0_m321301f96783f892));
   }

   public EntityPositionSource(Entity arg0_md1568ed9d9c7d832, float arg1_md1568ed9d9c7d832) {
      this(Either.left(arg0_md1568ed9d9c7d832), arg1_md1568ed9d9c7d832);
   }

   @Override
   public PositionSourceType<EntityPositionSource> getType() {
      return PositionSourceType.ENTITY;
   }

   public static class Type implements PositionSourceType<EntityPositionSource> {
      @Override
      public StreamCodec<ByteBuf, EntityPositionSource> streamCodec() {
         return EntityPositionSource.STREAM_CODEC;
      }

      @Override
      public MapCodec<EntityPositionSource> codec() {
         return EntityPositionSource.CODEC;
      }
   }
}
