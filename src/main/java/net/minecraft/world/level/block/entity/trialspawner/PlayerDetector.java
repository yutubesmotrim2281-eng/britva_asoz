package net.minecraft.world.level.block.entity.trialspawner;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public interface PlayerDetector {
   PlayerDetector NO_CREATIVE_PLAYERS = (arg0_m457deaf29817e2d7, arg1_m457deaf29817e2d7, arg2_m457deaf29817e2d7, arg3_m457deaf29817e2d7, arg4_m457deaf29817e2d7) -> arg1_m457deaf29817e2d7.getPlayers(
         arg0_m457deaf29817e2d7,
         arg2_m8c4acb20d55b5686 -> arg2_m8c4acb20d55b5686.blockPosition().closerThan(arg2_m457deaf29817e2d7, arg3_m457deaf29817e2d7)
            && !arg2_m8c4acb20d55b5686.isCreative()
            && !arg2_m8c4acb20d55b5686.isSpectator()
      )
      .stream()
      .filter(
         arg3_macdc3fbaae9e5e64 -> !arg4_m457deaf29817e2d7
            || inLineOfSight(arg0_m457deaf29817e2d7, arg2_m457deaf29817e2d7.getCenter(), arg3_macdc3fbaae9e5e64.getEyePosition())
      )
      .map(Entity::getUUID)
      .toList();
   PlayerDetector INCLUDING_CREATIVE_PLAYERS = (arg0_m5c96bd2496758c8c, arg1_m5c96bd2496758c8c, arg2_m5c96bd2496758c8c, arg3_m5c96bd2496758c8c, arg4_m5c96bd2496758c8c) -> arg1_m5c96bd2496758c8c.getPlayers(
         arg0_m5c96bd2496758c8c,
         arg2_md99c6f8f4bcfdad1 -> arg2_md99c6f8f4bcfdad1.blockPosition().closerThan(arg2_m5c96bd2496758c8c, arg3_m5c96bd2496758c8c)
            && !arg2_md99c6f8f4bcfdad1.isSpectator()
      )
      .stream()
      .filter(
         arg3_m110ab7fe13ef7e06 -> !arg4_m5c96bd2496758c8c
            || inLineOfSight(arg0_m5c96bd2496758c8c, arg2_m5c96bd2496758c8c.getCenter(), arg3_m110ab7fe13ef7e06.getEyePosition())
      )
      .map(Entity::getUUID)
      .toList();
   PlayerDetector SHEEP = (arg0_mf07df8de30737c72, arg1_mf07df8de30737c72, arg2_mf07df8de30737c72, arg3_mf07df8de30737c72, arg4_mf07df8de30737c72) -> {
      AABB local6_1_mf07df8de30737c72 = new AABB(arg2_mf07df8de30737c72).inflate(arg3_mf07df8de30737c72);
      return arg1_mf07df8de30737c72.getEntities(arg0_mf07df8de30737c72, EntityType.SHEEP, local6_1_mf07df8de30737c72, LivingEntity::isAlive)
         .stream()
         .filter(
            arg3_m16fcb23fb669ec17 -> !arg4_mf07df8de30737c72
               || inLineOfSight(arg0_mf07df8de30737c72, arg2_mf07df8de30737c72.getCenter(), arg3_m16fcb23fb669ec17.getEyePosition())
         )
         .map(Entity::getUUID)
         .toList();
   };

   private static boolean inLineOfSight(Level arg0_ma1c095f9d377fc86, Vec3 arg1_ma1c095f9d377fc86, Vec3 arg2_ma1c095f9d377fc86) {
      BlockHitResult local3_1_ma1c095f9d377fc86 = arg0_ma1c095f9d377fc86.clip(
         new ClipContext(arg2_ma1c095f9d377fc86, arg1_ma1c095f9d377fc86, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())
      );
      return local3_1_ma1c095f9d377fc86.getBlockPos().equals(BlockPos.containing(arg1_ma1c095f9d377fc86))
         || local3_1_ma1c095f9d377fc86.getType() == HitResult.Type.MISS;
   }

   List<UUID> detect(ServerLevel var1, PlayerDetector.EntitySelector var2, BlockPos var3, double var4, boolean var6);

   interface EntitySelector {
      PlayerDetector.EntitySelector SELECT_FROM_LEVEL = new PlayerDetector.EntitySelector() {
         @Override
         public List<ServerPlayer> getPlayers(ServerLevel var1, Predicate<? super Player> var2) {
            return var1.getPlayers(var2);
         }

         @Override
         public <T extends Entity> List<T> getEntities(ServerLevel var1, EntityTypeTest<Entity, T> var2, AABB var3, Predicate<? super T> var4) {
            return var1.getEntities(var2, var3, var4);
         }
      };

      List<? extends Player> getPlayers(ServerLevel var1, Predicate<? super Player> var2);

      <T extends Entity> List<T> getEntities(ServerLevel var1, EntityTypeTest<Entity, T> var2, AABB var3, Predicate<? super T> var4);

      static PlayerDetector.EntitySelector onlySelectPlayer(Player var0) {
         return onlySelectPlayers(List.of(var0));
      }

      static PlayerDetector.EntitySelector onlySelectPlayers(final List<Player> var0) {
         return new PlayerDetector.EntitySelector() {
            @Override
            public <T extends Entity> List<T> getEntities(ServerLevel var1, EntityTypeTest<Entity, T> var2, AABB var3, Predicate<? super T> var4) {
               return var0.stream().map(var2::tryCast).filter(Objects::nonNull).filter(var4).toList();
            }

            @Override
            public List<Player> getPlayers(ServerLevel var1, Predicate<? super Player> var2) {
               return var0.stream().filter(var2).toList();
            }
         };
      }
   }
}
