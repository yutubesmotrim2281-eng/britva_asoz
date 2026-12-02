package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class SculkShriekerBlockEntity extends BlockEntity implements GameEventListener.Provider<VibrationSystem.Listener>, VibrationSystem {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int WARNING_SOUND_RADIUS = 10;
   private static final int WARDEN_SPAWN_ATTEMPTS = 20;
   private static final int WARDEN_SPAWN_RANGE_XZ = 5;
   private static final int WARDEN_SPAWN_RANGE_Y = 6;
   private static final int DARKNESS_RADIUS = 40;
   private static final int SHRIEKING_TICKS = 90;
   private static final Int2ObjectMap<SoundEvent> SOUND_BY_LEVEL = Util.make(new Int2ObjectOpenHashMap<>(), arg0_m896e13b3711b2c7f -> {
      arg0_m896e13b3711b2c7f.put(1, SoundEvents.WARDEN_NEARBY_CLOSE);
      arg0_m896e13b3711b2c7f.put(2, SoundEvents.WARDEN_NEARBY_CLOSER);
      arg0_m896e13b3711b2c7f.put(3, SoundEvents.WARDEN_NEARBY_CLOSEST);
      arg0_m896e13b3711b2c7f.put(4, SoundEvents.WARDEN_LISTENING_ANGRY);
   });
   private int warningLevel;
   private final VibrationSystem.User vibrationUser = new SculkShriekerBlockEntity.VibrationUser();
   private VibrationSystem.Data vibrationData = new VibrationSystem.Data();
   private final VibrationSystem.Listener vibrationListener = new VibrationSystem.Listener(this);

   public SculkShriekerBlockEntity(BlockPos arg0_m1c4ad6c1922fa53f, BlockState arg1_m1c4ad6c1922fa53f) {
      super(BlockEntityType.SCULK_SHRIEKER, arg0_m1c4ad6c1922fa53f, arg1_m1c4ad6c1922fa53f);
   }

   private boolean trySummonWarden(ServerLevel arg0_m36e1e6c16c0b7758) {
      return this.warningLevel < 4
         ? false
         : SpawnUtil.trySpawnMob(
               EntityType.WARDEN,
               EntitySpawnReason.TRIGGERED,
               arg0_m36e1e6c16c0b7758,
               this.getBlockPos(),
               20,
               5,
               6,
               SpawnUtil.Strategy.ON_TOP_OF_COLLIDER,
               false
            )
            .isPresent();
   }

   public void tryShriek(ServerLevel arg0_m65f2a9eea23cc10e, @Nullable ServerPlayer arg1_m65f2a9eea23cc10e) {
      if (arg1_m65f2a9eea23cc10e != null) {
         BlockState local3_1_m65f2a9eea23cc10e = this.getBlockState();
         if (!local3_1_m65f2a9eea23cc10e.getValue(SculkShriekerBlock.SHRIEKING)) {
            this.warningLevel = 0;
            if (!this.canRespond(arg0_m65f2a9eea23cc10e) || this.tryToWarn(arg0_m65f2a9eea23cc10e, arg1_m65f2a9eea23cc10e)) {
               this.shriek(arg0_m65f2a9eea23cc10e, arg1_m65f2a9eea23cc10e);
            }
         }
      }
   }

   public void tryRespond(ServerLevel arg0_m798d9c2e846d055f) {
      if (this.canRespond(arg0_m798d9c2e846d055f) && this.warningLevel > 0) {
         if (!this.trySummonWarden(arg0_m798d9c2e846d055f)) {
            this.playWardenReplySound(arg0_m798d9c2e846d055f);
         }

         Warden.applyDarknessAround(arg0_m798d9c2e846d055f, Vec3.atCenterOf(this.getBlockPos()), null, 40);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_md130ca983da98a3f, HolderLookup.Provider arg1_md130ca983da98a3f) {
      super.saveAdditional(arg0_md130ca983da98a3f, arg1_md130ca983da98a3f);
      arg0_md130ca983da98a3f.putInt("warning_level", this.warningLevel);
      RegistryOps<Tag> local3_1_md130ca983da98a3f = arg1_md130ca983da98a3f.createSerializationContext(NbtOps.INSTANCE);
      VibrationSystem.Data.CODEC
         .encodeStart(local3_1_md130ca983da98a3f, this.vibrationData)
         .resultOrPartial(arg0_mc3ec273dbee09b2c -> LOGGER.error("Failed to encode vibration listener for Sculk Shrieker: '{}'", arg0_mc3ec273dbee09b2c))
         .ifPresent(arg1_m1245a595236bd7c5 -> arg0_md130ca983da98a3f.put("listener", arg1_m1245a595236bd7c5));
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_md759ecbcf9b27fd8, HolderLookup.Provider arg1_md759ecbcf9b27fd8) {
      super.loadAdditional(arg0_md759ecbcf9b27fd8, arg1_md759ecbcf9b27fd8);
      if (arg0_md759ecbcf9b27fd8.contains("warning_level", 99)) {
         this.warningLevel = arg0_md759ecbcf9b27fd8.getInt("warning_level");
      }

      RegistryOps<Tag> local3_2_md759ecbcf9b27fd8 = arg1_md759ecbcf9b27fd8.createSerializationContext(NbtOps.INSTANCE);
      if (arg0_md759ecbcf9b27fd8.contains("listener", 10)) {
         VibrationSystem.Data.CODEC
            .parse(local3_2_md759ecbcf9b27fd8, arg0_md759ecbcf9b27fd8.getCompound("listener"))
            .resultOrPartial(arg0_me246c208f780f08d -> LOGGER.error("Failed to parse vibration listener for Sculk Shrieker: '{}'", arg0_me246c208f780f08d))
            .ifPresent(arg0_m77f4b6f67447338a -> this.vibrationData = arg0_m77f4b6f67447338a);
      }
   }

   private boolean tryToWarn(ServerLevel arg0_mbc34aad72ecde884, ServerPlayer arg1_mbc34aad72ecde884) {
      OptionalInt local3_1_mbc34aad72ecde884 = WardenSpawnTracker.tryWarn(arg0_mbc34aad72ecde884, this.getBlockPos(), arg1_mbc34aad72ecde884);
      local3_1_mbc34aad72ecde884.ifPresent(arg0_mbcbf5dd26c9016ee -> this.warningLevel = arg0_mbcbf5dd26c9016ee);
      return local3_1_mbc34aad72ecde884.isPresent();
   }

   @Override
   public VibrationSystem.Data getVibrationData() {
      return this.vibrationData;
   }

   @Override
   public VibrationSystem.User getVibrationUser() {
      return this.vibrationUser;
   }

   public VibrationSystem.Listener getListener() {
      return this.vibrationListener;
   }

   private boolean canRespond(ServerLevel arg0_me6938f7ffee78021) {
      return this.getBlockState().getValue(SculkShriekerBlock.CAN_SUMMON)
         && arg0_me6938f7ffee78021.getDifficulty() != Difficulty.PEACEFUL
         && arg0_me6938f7ffee78021.getGameRules().getBoolean(GameRules.RULE_DO_WARDEN_SPAWNING);
   }

   private void shriek(ServerLevel arg0_m8e7837f01e3b59c1, @Nullable Entity arg1_m8e7837f01e3b59c1) {
      BlockPos local3_1_m8e7837f01e3b59c1 = this.getBlockPos();
      BlockState local4_2_m8e7837f01e3b59c1 = this.getBlockState();
      arg0_m8e7837f01e3b59c1.setBlock(local3_1_m8e7837f01e3b59c1, local4_2_m8e7837f01e3b59c1.setValue(SculkShriekerBlock.SHRIEKING, true), 2);
      arg0_m8e7837f01e3b59c1.scheduleTick(local3_1_m8e7837f01e3b59c1, local4_2_m8e7837f01e3b59c1.getBlock(), 90);
      arg0_m8e7837f01e3b59c1.levelEvent(3007, local3_1_m8e7837f01e3b59c1, 0);
      arg0_m8e7837f01e3b59c1.gameEvent(GameEvent.SHRIEK, local3_1_m8e7837f01e3b59c1, GameEvent.Context.of(arg1_m8e7837f01e3b59c1));
   }

   private void playWardenReplySound(Level arg0_mdd31e469ffd80549) {
      SoundEvent local2_1_mdd31e469ffd80549 = SOUND_BY_LEVEL.get(this.warningLevel);
      if (local2_1_mdd31e469ffd80549 != null) {
         BlockPos local3_2_mdd31e469ffd80549 = this.getBlockPos();
         int local4_3_mdd31e469ffd80549 = local3_2_mdd31e469ffd80549.getX() + Mth.randomBetweenInclusive(arg0_mdd31e469ffd80549.random, -10, 10);
         int local5_4_mdd31e469ffd80549 = local3_2_mdd31e469ffd80549.getY() + Mth.randomBetweenInclusive(arg0_mdd31e469ffd80549.random, -10, 10);
         int local6_5_mdd31e469ffd80549 = local3_2_mdd31e469ffd80549.getZ() + Mth.randomBetweenInclusive(arg0_mdd31e469ffd80549.random, -10, 10);
         arg0_mdd31e469ffd80549.playSound(
            null,
            local4_3_mdd31e469ffd80549,
            local5_4_mdd31e469ffd80549,
            local6_5_mdd31e469ffd80549,
            local2_1_mdd31e469ffd80549,
            SoundSource.HOSTILE,
            5.0F,
            1.0F
         );
      }
   }

   @Nullable
   public static ServerPlayer tryGetPlayer(@Nullable Entity arg0_ma307f1a73f963bfb) {
      if (arg0_ma307f1a73f963bfb instanceof ServerPlayer) {
         return (ServerPlayer)arg0_ma307f1a73f963bfb;
      }

      if (arg0_ma307f1a73f963bfb != null) {
         LivingEntity local1_2_ma307f1a73f963bfb = arg0_ma307f1a73f963bfb.getControllingPassenger();
         if (local1_2_ma307f1a73f963bfb instanceof ServerPlayer) {
            return (ServerPlayer)local1_2_ma307f1a73f963bfb;
         }
      }

      if (arg0_ma307f1a73f963bfb instanceof Projectile local1_4_ma307f1a73f963bfb) {
         Entity local2_5_ma307f1a73f963bfb = local1_4_ma307f1a73f963bfb.getOwner();
         if (local2_5_ma307f1a73f963bfb instanceof ServerPlayer) {
            return (ServerPlayer)local2_5_ma307f1a73f963bfb;
         }
      }

      if (arg0_ma307f1a73f963bfb instanceof ItemEntity local1_7_ma307f1a73f963bfb) {
         Entity local2_8_ma307f1a73f963bfb = local1_7_ma307f1a73f963bfb.getOwner();
         if (local2_8_ma307f1a73f963bfb instanceof ServerPlayer) {
            return (ServerPlayer)local2_8_ma307f1a73f963bfb;
         }
      }

      return null;
   }

   class VibrationUser implements VibrationSystem.User {
      private static final int LISTENER_RADIUS = 8;
      private final PositionSource positionSource = new BlockPositionSource(SculkShriekerBlockEntity.this.worldPosition);

      @Override
      public int getListenerRadius() {
         return 8;
      }

      @Override
      public void onReceiveVibration(
         ServerLevel arg0_mf1190a43e0e42003,
         BlockPos arg1_mf1190a43e0e42003,
         Holder<GameEvent> arg2_mf1190a43e0e42003,
         @Nullable Entity arg3_mf1190a43e0e42003,
         @Nullable Entity arg4_mf1190a43e0e42003,
         float arg5_mf1190a43e0e42003
      ) {
         SculkShriekerBlockEntity.this.tryShriek(
            arg0_mf1190a43e0e42003, SculkShriekerBlockEntity.tryGetPlayer(arg4_mf1190a43e0e42003 != null ? arg4_mf1190a43e0e42003 : arg3_mf1190a43e0e42003)
         );
      }

      @Override
      public boolean canReceiveVibration(
         ServerLevel arg0_m2bcdc16cf007702d,
         BlockPos arg1_m2bcdc16cf007702d,
         Holder<GameEvent> arg2_m2bcdc16cf007702d,
         GameEvent.Context arg3_m2bcdc16cf007702d
      ) {
         return !SculkShriekerBlockEntity.this.getBlockState().getValue(SculkShriekerBlock.SHRIEKING)
            && SculkShriekerBlockEntity.tryGetPlayer(arg3_m2bcdc16cf007702d.sourceEntity()) != null;
      }

      @Override
      public boolean requiresAdjacentChunksToBeTicking() {
         return true;
      }

      @Override
      public PositionSource getPositionSource() {
         return this.positionSource;
      }

      public VibrationUser() {
      }

      @Override
      public void onDataChanged() {
         SculkShriekerBlockEntity.this.setChanged();
      }

      @Override
      public TagKey<GameEvent> getListenableEvents() {
         return GameEventTags.SHRIEKER_CAN_LISTEN;
      }
   }
}
