package baritone.api.utils;

import baritone.api.cache.IWorldData;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public interface IPlayerContext {
   IPlayerController playerController();

   default Optional<BlockPos> getSelectedBlock() {
      HitResult local1_1_mf3c1bfdec1690e41 = this.objectMouseOver();
      return local1_1_mf3c1bfdec1690e41 != null && local1_1_mf3c1bfdec1690e41.getType() == HitResult.Type.BLOCK
         ? Optional.of(((BlockHitResult)local1_1_mf3c1bfdec1690e41).getBlockPos())
         : Optional.empty();
   }

   default Vec3 playerMotion() {
      return this.player().getDeltaMovement();
   }

   default Rotation playerRotations() {
      return new Rotation(this.player().getYRot(), this.player().getXRot());
   }

   @Deprecated
   static double eyeHeight(boolean arg0_mb674872d3890de06) {
      return arg0_mb674872d3890de06 ? 1.27 : 1.62;
   }

   default Iterable<Entity> entities() {
      return ((ClientLevel)this.world()).entitiesForRendering();
   }

   Level world();

   HitResult objectMouseOver();

   default Vec3 playerFeetAsVec() {
      return new Vec3(this.player().position().x, this.player().position().y, this.player().position().z);
   }

   BetterBlockPos viewerPos();

   Minecraft minecraft();

   default BetterBlockPos playerFeet() {
      BetterBlockPos local1_1_m7b0d7d115d24656f = new BetterBlockPos(
         this.player().position().x, this.player().position().y + 0.1251, this.player().position().z
      );

      try {
         if (this.world().getBlockState(local1_1_m7b0d7d115d24656f).getBlock() instanceof SlabBlock) {
            return local1_1_m7b0d7d115d24656f.above();
         }

         if (this.world().getBlockState(local1_1_m7b0d7d115d24656f).getBlock() instanceof SculkSensorBlock) {
            return local1_1_m7b0d7d115d24656f.above();
         }

         if (!this.player().onGround() && this.player().isInWater()) {
            BetterBlockPos local2_6_m7b0d7d115d24656f = new BetterBlockPos(this.player().position().x, this.player().position().y, this.player().position().z);
            if (!this.world().getFluidState(local2_6_m7b0d7d115d24656f).isEmpty()) {
               for (int local3_7_m7b0d7d115d24656f = 0;
                  local3_7_m7b0d7d115d24656f < 3 && !this.world().getFluidState(local2_6_m7b0d7d115d24656f.above()).isEmpty();
                  local3_7_m7b0d7d115d24656f++
               ) {
                  local2_6_m7b0d7d115d24656f = local2_6_m7b0d7d115d24656f.above();
               }

               return local2_6_m7b0d7d115d24656f;
            }
         }
      } catch (NullPointerException var4) {
      }

      return local1_1_m7b0d7d115d24656f;
   }

   default Vec3 playerHead() {
      return new Vec3(this.player().position().x, this.player().position().y + this.player().getEyeHeight(), this.player().position().z);
   }

   IWorldData worldData();

   default Stream<Entity> entitiesStream() {
      return StreamSupport.stream(this.entities().spliterator(), false);
   }

   LocalPlayer player();

   default boolean isLookingAt(BlockPos arg0_md3a4f5ef0d8a186c) {
      return this.getSelectedBlock().equals(Optional.of(arg0_md3a4f5ef0d8a186c));
   }
}
