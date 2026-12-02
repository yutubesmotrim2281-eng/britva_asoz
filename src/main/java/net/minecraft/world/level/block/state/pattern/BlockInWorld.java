package net.minecraft.world.level.block.state.pattern;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockInWorld {
   private final LevelReader level;
   private final BlockPos pos;
   private final boolean loadChunks;
   @Nullable
   private BlockState state;
   @Nullable
   private BlockEntity entity;
   private boolean cachedEntity;

   public LevelReader getLevel() {
      return this.level;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockState getState() {
      if (this.state == null && (this.loadChunks || this.level.hasChunkAt(this.pos))) {
         this.state = this.level.getBlockState(this.pos);
      }

      return this.state;
   }

   public static Predicate<BlockInWorld> hasState(Predicate<BlockState> arg0_mabf87dc529094551) {
      return arg1_m06365504080884cf -> arg1_m06365504080884cf != null && arg0_mabf87dc529094551.test(arg1_m06365504080884cf.getState());
   }

   @Nullable
   public BlockEntity getEntity() {
      if (this.entity == null && !this.cachedEntity) {
         this.entity = this.level.getBlockEntity(this.pos);
         this.cachedEntity = true;
      }

      return this.entity;
   }

   public BlockInWorld(LevelReader arg0_m45664b698656973d, BlockPos arg1_m45664b698656973d, boolean arg2_m45664b698656973d) {
      this.level = arg0_m45664b698656973d;
      this.pos = arg1_m45664b698656973d.immutable();
      this.loadChunks = arg2_m45664b698656973d;
   }
}
