package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnerBlockEntity extends BlockEntity implements Spawner {
   private final BaseSpawner spawner = new BaseSpawner() {
      @Override
      public void broadcastEvent(Level arg0_m1b2dbbd7702e0c63, BlockPos arg1_m1b2dbbd7702e0c63, int arg2_m1b2dbbd7702e0c63) {
         arg0_m1b2dbbd7702e0c63.blockEvent(arg1_m1b2dbbd7702e0c63, Blocks.SPAWNER, arg2_m1b2dbbd7702e0c63, 0);
      }

      @Override
      public void setNextSpawnData(@Nullable Level arg0_m95f4334545b46e47, BlockPos arg1_m95f4334545b46e47, SpawnData arg2_m95f4334545b46e47) {
         super.setNextSpawnData(arg0_m95f4334545b46e47, arg1_m95f4334545b46e47, arg2_m95f4334545b46e47);
         if (arg0_m95f4334545b46e47 != null) {
            BlockState local4_1_m95f4334545b46e47 = arg0_m95f4334545b46e47.getBlockState(arg1_m95f4334545b46e47);
            arg0_m95f4334545b46e47.sendBlockUpdated(arg1_m95f4334545b46e47, local4_1_m95f4334545b46e47, local4_1_m95f4334545b46e47, 4);
         }
      }
   };

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_md509c50f0069901a) {
      CompoundTag local2_1_md509c50f0069901a = this.saveCustomOnly(arg0_md509c50f0069901a);
      local2_1_md509c50f0069901a.remove("SpawnPotentials");
      return local2_1_md509c50f0069901a;
   }

   public SpawnerBlockEntity(BlockPos arg0_mf99f86a468e0810e, BlockState arg1_mf99f86a468e0810e) {
      super(BlockEntityType.MOB_SPAWNER, arg0_mf99f86a468e0810e, arg1_mf99f86a468e0810e);
   }

   public static void clientTick(
      Level arg0_maf4189b4faa66b08, BlockPos arg1_maf4189b4faa66b08, BlockState arg2_maf4189b4faa66b08, SpawnerBlockEntity arg3_maf4189b4faa66b08
   ) {
      arg3_maf4189b4faa66b08.spawner.clientTick(arg0_maf4189b4faa66b08, arg1_maf4189b4faa66b08);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m036ccbeea752e67c, HolderLookup.Provider arg1_m036ccbeea752e67c) {
      super.loadAdditional(arg0_m036ccbeea752e67c, arg1_m036ccbeea752e67c);
      this.spawner.load(this.level, this.worldPosition, arg0_m036ccbeea752e67c);
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m288dd943cd36e14b, HolderLookup.Provider arg1_m288dd943cd36e14b) {
      super.saveAdditional(arg0_m288dd943cd36e14b, arg1_m288dd943cd36e14b);
      this.spawner.save(arg0_m288dd943cd36e14b);
   }

   public BaseSpawner getSpawner() {
      return this.spawner;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public static void serverTick(
      Level arg0_m05d84d18332d889e, BlockPos arg1_m05d84d18332d889e, BlockState arg2_m05d84d18332d889e, SpawnerBlockEntity arg3_m05d84d18332d889e
   ) {
      arg3_m05d84d18332d889e.spawner.serverTick((ServerLevel)arg0_m05d84d18332d889e, arg1_m05d84d18332d889e);
   }

   @Override
   public void setEntityId(EntityType<?> arg0_md2c9285f80aecfa5, RandomSource arg1_md2c9285f80aecfa5) {
      this.spawner.setEntityId(arg0_md2c9285f80aecfa5, this.level, arg1_md2c9285f80aecfa5, this.worldPosition);
      this.setChanged();
   }

   @Override
   public boolean triggerEvent(int arg0_mfda7c53bda03fe32, int arg1_mfda7c53bda03fe32) {
      return this.spawner.onEventTriggered(this.level, arg0_mfda7c53bda03fe32) ? true : super.triggerEvent(arg0_mfda7c53bda03fe32, arg1_mfda7c53bda03fe32);
   }
}
