package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import org.slf4j.Logger;

public class SculkSensorBlockEntity extends BlockEntity implements VibrationSystem, GameEventListener.Provider<VibrationSystem.Listener> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private VibrationSystem.Data vibrationData;
   private final VibrationSystem.Listener vibrationListener;
   private final VibrationSystem.User vibrationUser = this.createVibrationUser();
   private int lastVibrationFrequency;

   public int getLastVibrationFrequency() {
      return this.lastVibrationFrequency;
   }

   @Override
   public VibrationSystem.User getVibrationUser() {
      return this.vibrationUser;
   }

   public void setLastVibrationFrequency(int arg0_mcbb37b68670f3926) {
      this.lastVibrationFrequency = arg0_mcbb37b68670f3926;
   }

   protected SculkSensorBlockEntity(BlockEntityType<?> arg0_m8e76ca6e161acd4e, BlockPos arg1_m8e76ca6e161acd4e, BlockState arg2_m8e76ca6e161acd4e) {
      super(arg0_m8e76ca6e161acd4e, arg1_m8e76ca6e161acd4e, arg2_m8e76ca6e161acd4e);
      this.vibrationData = new VibrationSystem.Data();
      this.vibrationListener = new VibrationSystem.Listener(this);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m5a40fe42316f5444, HolderLookup.Provider arg1_m5a40fe42316f5444) {
      super.loadAdditional(arg0_m5a40fe42316f5444, arg1_m5a40fe42316f5444);
      this.lastVibrationFrequency = arg0_m5a40fe42316f5444.getInt("last_vibration_frequency");
      RegistryOps<Tag> local3_1_m5a40fe42316f5444 = arg1_m5a40fe42316f5444.createSerializationContext(NbtOps.INSTANCE);
      if (arg0_m5a40fe42316f5444.contains("listener", 10)) {
         VibrationSystem.Data.CODEC
            .parse(local3_1_m5a40fe42316f5444, arg0_m5a40fe42316f5444.getCompound("listener"))
            .resultOrPartial(arg0_m37d70c5bb3ce986d -> LOGGER.error("Failed to parse vibration listener for Sculk Sensor: '{}'", arg0_m37d70c5bb3ce986d))
            .ifPresent(arg0_mb48b9d0a0027930a -> this.vibrationData = arg0_mb48b9d0a0027930a);
      }
   }

   public VibrationSystem.Listener getListener() {
      return this.vibrationListener;
   }

   public VibrationSystem.User createVibrationUser() {
      return new SculkSensorBlockEntity.VibrationUser(this.getBlockPos());
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_mdbcfc201cd391575, HolderLookup.Provider arg1_mdbcfc201cd391575) {
      super.saveAdditional(arg0_mdbcfc201cd391575, arg1_mdbcfc201cd391575);
      arg0_mdbcfc201cd391575.putInt("last_vibration_frequency", this.lastVibrationFrequency);
      RegistryOps<Tag> local3_1_mdbcfc201cd391575 = arg1_mdbcfc201cd391575.createSerializationContext(NbtOps.INSTANCE);
      VibrationSystem.Data.CODEC
         .encodeStart(local3_1_mdbcfc201cd391575, this.vibrationData)
         .resultOrPartial(arg0_m0ed7dde2985120a0 -> LOGGER.error("Failed to encode vibration listener for Sculk Sensor: '{}'", arg0_m0ed7dde2985120a0))
         .ifPresent(arg1_m45632ba5f4a9caf8 -> arg0_mdbcfc201cd391575.put("listener", arg1_m45632ba5f4a9caf8));
   }

   @Override
   public VibrationSystem.Data getVibrationData() {
      return this.vibrationData;
   }

   public SculkSensorBlockEntity(BlockPos arg0_mb5cd06e9d0643cf9, BlockState arg1_mb5cd06e9d0643cf9) {
      this(BlockEntityType.SCULK_SENSOR, arg0_mb5cd06e9d0643cf9, arg1_mb5cd06e9d0643cf9);
   }

   protected class VibrationUser implements VibrationSystem.User {
      public static final int LISTENER_RANGE = 8;
      protected final BlockPos blockPos;
      private final PositionSource positionSource;

      @Override
      public boolean canTriggerAvoidVibration() {
         return true;
      }

      @Override
      public PositionSource getPositionSource() {
         return this.positionSource;
      }

      @Override
      public void onReceiveVibration(
         ServerLevel arg0_m68d395963edff52d,
         BlockPos arg1_m68d395963edff52d,
         Holder<GameEvent> arg2_m68d395963edff52d,
         @Nullable Entity arg3_m68d395963edff52d,
         @Nullable Entity arg4_m68d395963edff52d,
         float arg5_m68d395963edff52d
      ) {
         BlockState local7_1_m68d395963edff52d = SculkSensorBlockEntity.this.getBlockState();
         if (SculkSensorBlock.canActivate(local7_1_m68d395963edff52d)) {
            SculkSensorBlockEntity.this.setLastVibrationFrequency(VibrationSystem.getGameEventFrequency(arg2_m68d395963edff52d));
            int local8_2_m68d395963edff52d = VibrationSystem.getRedstoneStrengthForDistance(arg5_m68d395963edff52d, this.getListenerRadius());
            if (local7_1_m68d395963edff52d.getBlock() instanceof SculkSensorBlock local9_3_m68d395963edff52d) {
               local9_3_m68d395963edff52d.activate(
                  arg3_m68d395963edff52d,
                  arg0_m68d395963edff52d,
                  this.blockPos,
                  local7_1_m68d395963edff52d,
                  local8_2_m68d395963edff52d,
                  SculkSensorBlockEntity.this.getLastVibrationFrequency()
               );
            }
         }
      }

      public VibrationUser(BlockPos arg1_m05c545feb3051f31) {
         this.blockPos = arg1_m05c545feb3051f31;
         this.positionSource = new BlockPositionSource(arg1_m05c545feb3051f31);
      }

      @Override
      public int getListenerRadius() {
         return 8;
      }

      @Override
      public boolean canReceiveVibration(
         ServerLevel arg0_m7720472b291dc707,
         BlockPos arg1_m7720472b291dc707,
         Holder<GameEvent> arg2_m7720472b291dc707,
         @Nullable GameEvent.Context arg3_m7720472b291dc707
      ) {
         return arg1_m7720472b291dc707.equals(this.blockPos)
               && (arg2_m7720472b291dc707.is(GameEvent.BLOCK_DESTROY) || arg2_m7720472b291dc707.is(GameEvent.BLOCK_PLACE))
            ? false
            : SculkSensorBlock.canActivate(SculkSensorBlockEntity.this.getBlockState());
      }

      @Override
      public boolean requiresAdjacentChunksToBeTicking() {
         return true;
      }

      @Override
      public void onDataChanged() {
         SculkSensorBlockEntity.this.setChanged();
      }
   }
}
