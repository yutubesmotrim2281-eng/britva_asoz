package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.EndFeatures;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class TheEndGatewayBlockEntity extends TheEndPortalBlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SPAWN_TIME = 200;
   private static final int COOLDOWN_TIME = 40;
   private static final int ATTENTION_INTERVAL = 2400;
   private static final int EVENT_COOLDOWN = 1;
   private static final int GATEWAY_HEIGHT_ABOVE_SURFACE = 10;
   private long age;
   private int teleportCooldown;
   @Nullable
   private BlockPos exitPortal;
   private boolean exactTeleport;

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider arg0_m30f7ef4c6a0ba776) {
      return this.saveCustomOnly(arg0_m30f7ef4c6a0ba776);
   }

   public boolean isCoolingDown() {
      return this.teleportCooldown > 0;
   }

   public static void triggerCooldown(
      Level arg0_me990538e45cafbb7, BlockPos arg1_me990538e45cafbb7, BlockState arg2_me990538e45cafbb7, TheEndGatewayBlockEntity arg3_me990538e45cafbb7
   ) {
      if (!arg0_me990538e45cafbb7.isClientSide) {
         arg3_me990538e45cafbb7.teleportCooldown = 40;
         arg0_me990538e45cafbb7.blockEvent(arg1_me990538e45cafbb7, arg2_me990538e45cafbb7.getBlock(), 1, 0);
         setChanged(arg0_me990538e45cafbb7, arg1_me990538e45cafbb7, arg2_me990538e45cafbb7);
      }
   }

   public boolean isSpawning() {
      return this.age < 200L;
   }

   private static BlockPos findOrCreateValidTeleportPos(ServerLevel arg0_m81d7a7f711c99c83, BlockPos arg1_m81d7a7f711c99c83) {
      Vec3 local2_1_m81d7a7f711c99c83 = findExitPortalXZPosTentative(arg0_m81d7a7f711c99c83, arg1_m81d7a7f711c99c83);
      LevelChunk local3_2_m81d7a7f711c99c83 = getChunk(arg0_m81d7a7f711c99c83, local2_1_m81d7a7f711c99c83);
      BlockPos local4_3_m81d7a7f711c99c83 = findValidSpawnInChunk(local3_2_m81d7a7f711c99c83);
      if (local4_3_m81d7a7f711c99c83 == null) {
         BlockPos local5_4_m81d7a7f711c99c83 = BlockPos.containing(local2_1_m81d7a7f711c99c83.x + 0.5, 75.0, local2_1_m81d7a7f711c99c83.z + 0.5);
         LOGGER.debug("Failed to find a suitable block to teleport to, spawning an island on {}", local5_4_m81d7a7f711c99c83);
         arg0_m81d7a7f711c99c83.registryAccess()
            .lookup(Registries.CONFIGURED_FEATURE)
            .flatMap(arg0_m4a4bd9c6bcb37fbe -> arg0_m4a4bd9c6bcb37fbe.get(EndFeatures.END_ISLAND))
            .ifPresent(
               arg2_mccb7c83970b8ef02 -> arg2_mccb7c83970b8ef02.value()
                  .place(
                     arg0_m81d7a7f711c99c83,
                     arg0_m81d7a7f711c99c83.getChunkSource().getGenerator(),
                     RandomSource.create(local5_4_m81d7a7f711c99c83.asLong()),
                     local5_4_m81d7a7f711c99c83
                  )
            );
         local4_3_m81d7a7f711c99c83 = local5_4_m81d7a7f711c99c83;
      } else {
         LOGGER.debug("Found suitable block to teleport to: {}", local4_3_m81d7a7f711c99c83);
      }

      return findTallestBlock(arg0_m81d7a7f711c99c83, local4_3_m81d7a7f711c99c83, 16, true);
   }

   public static void beamAnimationTick(
      Level arg0_m810169ded1ad7e58, BlockPos arg1_m810169ded1ad7e58, BlockState arg2_m810169ded1ad7e58, TheEndGatewayBlockEntity arg3_m810169ded1ad7e58
   ) {
      arg3_m810169ded1ad7e58.age++;
      if (arg3_m810169ded1ad7e58.isCoolingDown()) {
         arg3_m810169ded1ad7e58.teleportCooldown--;
      }
   }

   public TheEndGatewayBlockEntity(BlockPos arg0_m55c21c9c55b4891f, BlockState arg1_m55c21c9c55b4891f) {
      super(BlockEntityType.END_GATEWAY, arg0_m55c21c9c55b4891f, arg1_m55c21c9c55b4891f);
   }

   private static Vec3 findExitPortalXZPosTentative(ServerLevel arg0_m47b92893931aec33, BlockPos arg1_m47b92893931aec33) {
      Vec3 local2_1_m47b92893931aec33 = new Vec3(arg1_m47b92893931aec33.getX(), 0.0, arg1_m47b92893931aec33.getZ()).normalize();
      int local3_2_m47b92893931aec33 = 1024;
      Vec3 local4_3_m47b92893931aec33 = local2_1_m47b92893931aec33.scale(1024.0);

      for (int local5_4_m47b92893931aec33 = 16;
         !isChunkEmpty(arg0_m47b92893931aec33, local4_3_m47b92893931aec33) && local5_4_m47b92893931aec33-- > 0;
         local4_3_m47b92893931aec33 = local4_3_m47b92893931aec33.add(local2_1_m47b92893931aec33.scale(-16.0))
      ) {
         LOGGER.debug("Skipping backwards past nonempty chunk at {}", local4_3_m47b92893931aec33);
      }

      for (int local5_6_m47b92893931aec33 = 16;
         isChunkEmpty(arg0_m47b92893931aec33, local4_3_m47b92893931aec33) && local5_6_m47b92893931aec33-- > 0;
         local4_3_m47b92893931aec33 = local4_3_m47b92893931aec33.add(local2_1_m47b92893931aec33.scale(16.0))
      ) {
         LOGGER.debug("Skipping forward past empty chunk at {}", local4_3_m47b92893931aec33);
      }

      LOGGER.debug("Found chunk at {}", local4_3_m47b92893931aec33);
      return local4_3_m47b92893931aec33;
   }

   @Override
   public boolean shouldRenderFace(Direction arg0_mb05df322880c1332) {
      return Block.shouldRenderFace(this.getBlockState(), this.level.getBlockState(this.getBlockPos().relative(arg0_mb05df322880c1332)), arg0_mb05df322880c1332);
   }

   @Nullable
   public Vec3 getPortalPosition(ServerLevel arg0_mf7d6553022f0cd44, BlockPos arg1_mf7d6553022f0cd44) {
      if (this.exitPortal == null && arg0_mf7d6553022f0cd44.dimension() == Level.END) {
         BlockPos local3_1_mf7d6553022f0cd44 = findOrCreateValidTeleportPos(arg0_mf7d6553022f0cd44, arg1_mf7d6553022f0cd44);
         local3_1_mf7d6553022f0cd44 = local3_1_mf7d6553022f0cd44.above(10);
         LOGGER.debug("Creating portal at {}", local3_1_mf7d6553022f0cd44);
         spawnGatewayPortal(arg0_mf7d6553022f0cd44, local3_1_mf7d6553022f0cd44, EndGatewayConfiguration.knownExit(arg1_mf7d6553022f0cd44, false));
         this.setExitPosition(local3_1_mf7d6553022f0cd44, this.exactTeleport);
      }

      if (this.exitPortal != null) {
         BlockPos local3_5_mf7d6553022f0cd44 = this.exactTeleport ? this.exitPortal : findExitPosition(arg0_mf7d6553022f0cd44, this.exitPortal);
         return local3_5_mf7d6553022f0cd44.getBottomCenter();
      } else {
         return null;
      }
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m3a57858e3652d80f, HolderLookup.Provider arg1_m3a57858e3652d80f) {
      super.loadAdditional(arg0_m3a57858e3652d80f, arg1_m3a57858e3652d80f);
      this.age = arg0_m3a57858e3652d80f.getLong("Age");
      NbtUtils.readBlockPos(arg0_m3a57858e3652d80f, "exit_portal")
         .filter(Level::isInSpawnableBounds)
         .ifPresent(arg0_m084098b13cbe5252 -> this.exitPortal = arg0_m084098b13cbe5252);
      this.exactTeleport = arg0_m3a57858e3652d80f.getBoolean("ExactTeleport");
   }

   @Override
   public boolean triggerEvent(int arg0_mcf15d678e975dbbb, int arg1_mcf15d678e975dbbb) {
      if (arg0_mcf15d678e975dbbb == 1) {
         this.teleportCooldown = 40;
         return true;
      } else {
         return super.triggerEvent(arg0_mcf15d678e975dbbb, arg1_mcf15d678e975dbbb);
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   private static void spawnGatewayPortal(ServerLevel arg0_mb900d9f4f2ad2e0b, BlockPos arg1_mb900d9f4f2ad2e0b, EndGatewayConfiguration arg2_mb900d9f4f2ad2e0b) {
      Feature.END_GATEWAY
         .place(
            arg2_mb900d9f4f2ad2e0b,
            arg0_mb900d9f4f2ad2e0b,
            arg0_mb900d9f4f2ad2e0b.getChunkSource().getGenerator(),
            RandomSource.create(),
            arg1_mb900d9f4f2ad2e0b
         );
   }

   private static boolean isChunkEmpty(ServerLevel arg0_m680acd7c86dbb61a, Vec3 arg1_m680acd7c86dbb61a) {
      return getChunk(arg0_m680acd7c86dbb61a, arg1_m680acd7c86dbb61a).getHighestFilledSectionIndex() == -1;
   }

   @Nullable
   private static BlockPos findValidSpawnInChunk(LevelChunk arg0_m3fb6c838276f7fdc) {
      ChunkPos local1_1_m3fb6c838276f7fdc = arg0_m3fb6c838276f7fdc.getPos();
      BlockPos local2_2_m3fb6c838276f7fdc = new BlockPos(local1_1_m3fb6c838276f7fdc.getMinBlockX(), 30, local1_1_m3fb6c838276f7fdc.getMinBlockZ());
      int local3_3_m3fb6c838276f7fdc = arg0_m3fb6c838276f7fdc.getHighestSectionPosition() + 16 - 1;
      BlockPos local4_4_m3fb6c838276f7fdc = new BlockPos(
         local1_1_m3fb6c838276f7fdc.getMaxBlockX(), local3_3_m3fb6c838276f7fdc, local1_1_m3fb6c838276f7fdc.getMaxBlockZ()
      );
      BlockPos local5_5_m3fb6c838276f7fdc = null;
      double local6_6_m3fb6c838276f7fdc = 0.0;

      for (BlockPos local9_8_m3fb6c838276f7fdc : BlockPos.betweenClosed(local2_2_m3fb6c838276f7fdc, local4_4_m3fb6c838276f7fdc)) {
         BlockState local10_9_m3fb6c838276f7fdc = arg0_m3fb6c838276f7fdc.getBlockState(local9_8_m3fb6c838276f7fdc);
         BlockPos local11_10_m3fb6c838276f7fdc = local9_8_m3fb6c838276f7fdc.above();
         BlockPos local12_11_m3fb6c838276f7fdc = local9_8_m3fb6c838276f7fdc.above(2);
         if (local10_9_m3fb6c838276f7fdc.is(Blocks.END_STONE)
            && !arg0_m3fb6c838276f7fdc.getBlockState(local11_10_m3fb6c838276f7fdc)
               .isCollisionShapeFullBlock(arg0_m3fb6c838276f7fdc, local11_10_m3fb6c838276f7fdc)
            && !arg0_m3fb6c838276f7fdc.getBlockState(local12_11_m3fb6c838276f7fdc)
               .isCollisionShapeFullBlock(arg0_m3fb6c838276f7fdc, local12_11_m3fb6c838276f7fdc)) {
            double local13_12_m3fb6c838276f7fdc = local9_8_m3fb6c838276f7fdc.distToCenterSqr(0.0, 0.0, 0.0);
            if (local5_5_m3fb6c838276f7fdc == null || local13_12_m3fb6c838276f7fdc < local6_6_m3fb6c838276f7fdc) {
               local5_5_m3fb6c838276f7fdc = local9_8_m3fb6c838276f7fdc;
               local6_6_m3fb6c838276f7fdc = local13_12_m3fb6c838276f7fdc;
            }
         }
      }

      return local5_5_m3fb6c838276f7fdc;
   }

   public float getSpawnPercent(float arg0_m38df4880479e999e) {
      return Mth.clamp(((float)this.age + arg0_m38df4880479e999e) / 200.0F, 0.0F, 1.0F);
   }

   private static BlockPos findExitPosition(Level arg0_m76c091e969852fdc, BlockPos arg1_m76c091e969852fdc) {
      BlockPos local2_1_m76c091e969852fdc = findTallestBlock(arg0_m76c091e969852fdc, arg1_m76c091e969852fdc.offset(0, 2, 0), 5, false);
      LOGGER.debug("Best exit position for portal at {} is {}", arg1_m76c091e969852fdc, local2_1_m76c091e969852fdc);
      return local2_1_m76c091e969852fdc.above();
   }

   public static void portalTick(
      Level arg0_mc2f7b1fb23b62de5, BlockPos arg1_mc2f7b1fb23b62de5, BlockState arg2_mc2f7b1fb23b62de5, TheEndGatewayBlockEntity arg3_mc2f7b1fb23b62de5
   ) {
      boolean local4_1_mc2f7b1fb23b62de5 = arg3_mc2f7b1fb23b62de5.isSpawning();
      boolean local5_2_mc2f7b1fb23b62de5 = arg3_mc2f7b1fb23b62de5.isCoolingDown();
      arg3_mc2f7b1fb23b62de5.age++;
      if (local5_2_mc2f7b1fb23b62de5) {
         arg3_mc2f7b1fb23b62de5.teleportCooldown--;
      } else if (arg3_mc2f7b1fb23b62de5.age % 2400L == 0L) {
         triggerCooldown(arg0_mc2f7b1fb23b62de5, arg1_mc2f7b1fb23b62de5, arg2_mc2f7b1fb23b62de5, arg3_mc2f7b1fb23b62de5);
      }

      if (local4_1_mc2f7b1fb23b62de5 != arg3_mc2f7b1fb23b62de5.isSpawning() || local5_2_mc2f7b1fb23b62de5 != arg3_mc2f7b1fb23b62de5.isCoolingDown()) {
         setChanged(arg0_mc2f7b1fb23b62de5, arg1_mc2f7b1fb23b62de5, arg2_mc2f7b1fb23b62de5);
      }
   }

   public float getCooldownPercent(float arg0_me44a57ab40555c85) {
      return 1.0F - Mth.clamp((this.teleportCooldown - arg0_me44a57ab40555c85) / 40.0F, 0.0F, 1.0F);
   }

   public int getParticleAmount() {
      int local1_1_m2f1a6bdadf9449dc = 0;

      for (Direction local5_3_m2f1a6bdadf9449dc : Direction.values()) {
         local1_1_m2f1a6bdadf9449dc += this.shouldRenderFace(local5_3_m2f1a6bdadf9449dc) ? 1 : 0;
      }

      return local1_1_m2f1a6bdadf9449dc;
   }

   private static LevelChunk getChunk(Level arg0_me423436356ebed2f, Vec3 arg1_me423436356ebed2f) {
      return arg0_me423436356ebed2f.getChunk(Mth.floor(arg1_me423436356ebed2f.x / 16.0), Mth.floor(arg1_me423436356ebed2f.z / 16.0));
   }

   private static BlockPos findTallestBlock(
      BlockGetter arg0_m8456c0a524a280ae, BlockPos arg1_m8456c0a524a280ae, int arg2_m8456c0a524a280ae, boolean arg3_m8456c0a524a280ae
   ) {
      BlockPos local4_1_m8456c0a524a280ae = null;

      for (int local5_2_m8456c0a524a280ae = -arg2_m8456c0a524a280ae; local5_2_m8456c0a524a280ae <= arg2_m8456c0a524a280ae; local5_2_m8456c0a524a280ae++) {
         for (int local6_3_m8456c0a524a280ae = -arg2_m8456c0a524a280ae; local6_3_m8456c0a524a280ae <= arg2_m8456c0a524a280ae; local6_3_m8456c0a524a280ae++) {
            if (local5_2_m8456c0a524a280ae != 0 || local6_3_m8456c0a524a280ae != 0 || arg3_m8456c0a524a280ae) {
               for (int local7_5_m8456c0a524a280ae = arg0_m8456c0a524a280ae.getMaxY();
                  local7_5_m8456c0a524a280ae > (local4_1_m8456c0a524a280ae == null ? arg0_m8456c0a524a280ae.getMinY() : local4_1_m8456c0a524a280ae.getY());
                  local7_5_m8456c0a524a280ae--
               ) {
                  BlockPos local8_8_m8456c0a524a280ae = new BlockPos(
                     arg1_m8456c0a524a280ae.getX() + local5_2_m8456c0a524a280ae,
                     local7_5_m8456c0a524a280ae,
                     arg1_m8456c0a524a280ae.getZ() + local6_3_m8456c0a524a280ae
                  );
                  BlockState local9_9_m8456c0a524a280ae = arg0_m8456c0a524a280ae.getBlockState(local8_8_m8456c0a524a280ae);
                  if (local9_9_m8456c0a524a280ae.isCollisionShapeFullBlock(arg0_m8456c0a524a280ae, local8_8_m8456c0a524a280ae)
                     && (arg3_m8456c0a524a280ae || !local9_9_m8456c0a524a280ae.is(Blocks.BEDROCK))) {
                     local4_1_m8456c0a524a280ae = local8_8_m8456c0a524a280ae;
                     break;
                  }
               }
            }
         }
      }

      return local4_1_m8456c0a524a280ae == null ? arg1_m8456c0a524a280ae : local4_1_m8456c0a524a280ae;
   }

   public void setExitPosition(BlockPos arg0_madbea8a72ae844dd, boolean arg1_madbea8a72ae844dd) {
      this.exactTeleport = arg1_madbea8a72ae844dd;
      this.exitPortal = arg0_madbea8a72ae844dd;
      this.setChanged();
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_md3c79c39dfeb49d3, HolderLookup.Provider arg1_md3c79c39dfeb49d3) {
      super.saveAdditional(arg0_md3c79c39dfeb49d3, arg1_md3c79c39dfeb49d3);
      arg0_md3c79c39dfeb49d3.putLong("Age", this.age);
      if (this.exitPortal != null) {
         arg0_md3c79c39dfeb49d3.put("exit_portal", NbtUtils.writeBlockPos(this.exitPortal));
      }

      if (this.exactTeleport) {
         arg0_md3c79c39dfeb49d3.putBoolean("ExactTeleport", true);
      }
   }
}
