package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.Optionull;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;

public class SculkCatalystBlockEntity extends BlockEntity implements GameEventListener.Provider<SculkCatalystBlockEntity.CatalystListener> {
   private final SculkCatalystBlockEntity.CatalystListener catalystListener;

   public SculkCatalystBlockEntity(BlockPos var1, BlockState var2) {
      super(BlockEntityType.SCULK_CATALYST, var1, var2);
      this.catalystListener = new SculkCatalystBlockEntity.CatalystListener(var2, new BlockPositionSource(var1));
   }

   public SculkCatalystBlockEntity.CatalystListener getListener() {
      return this.catalystListener;
   }

   @Override
   protected void loadAdditional(CompoundTag var1, HolderLookup.Provider var2) {
      super.loadAdditional(var1, var2);
      this.catalystListener.sculkSpreader.load(var1);
   }

   public static void serverTick(Level var0, BlockPos var1, BlockState var2, SculkCatalystBlockEntity var3) {
      var3.catalystListener.getSculkSpreader().updateCursors(var0, var1, var0.getRandom(), true);
   }

   @Override
   protected void saveAdditional(CompoundTag var1, HolderLookup.Provider var2) {
      this.catalystListener.sculkSpreader.save(var1);
      super.saveAdditional(var1, var2);
   }

   public static class CatalystListener implements GameEventListener {
      public static final int PULSE_TICKS = 8;
      final SculkSpreader sculkSpreader;
      private final BlockState blockState;
      private final PositionSource positionSource;

      @Override
      public GameEventListener.DeliveryMode getDeliveryMode() {
         return GameEventListener.DeliveryMode.BY_DISTANCE;
      }

      @Override
      public boolean handleGameEvent(
         ServerLevel arg0_m62d7556131ec6e2e, Holder<GameEvent> arg1_m62d7556131ec6e2e, GameEvent.Context arg2_m62d7556131ec6e2e, Vec3 arg3_m62d7556131ec6e2e
      ) {
         if (arg1_m62d7556131ec6e2e.is(GameEvent.ENTITY_DIE) && arg2_m62d7556131ec6e2e.sourceEntity() instanceof LivingEntity local5_1_m62d7556131ec6e2e) {
            if (!local5_1_m62d7556131ec6e2e.wasExperienceConsumed()) {
               DamageSource local6_2_m62d7556131ec6e2e = local5_1_m62d7556131ec6e2e.getLastDamageSource();
               int local7_3_m62d7556131ec6e2e = local5_1_m62d7556131ec6e2e.getExperienceReward(
                  arg0_m62d7556131ec6e2e, Optionull.map(local6_2_m62d7556131ec6e2e, DamageSource::getEntity)
               );
               if (local5_1_m62d7556131ec6e2e.shouldDropExperience() && local7_3_m62d7556131ec6e2e > 0) {
                  this.sculkSpreader.addCursors(BlockPos.containing(arg3_m62d7556131ec6e2e.relative(Direction.UP, 0.5)), local7_3_m62d7556131ec6e2e);
                  this.tryAwardItSpreadsAdvancement(arg0_m62d7556131ec6e2e, local5_1_m62d7556131ec6e2e);
               }

               local5_1_m62d7556131ec6e2e.skipDropExperience();
               this.positionSource
                  .getPosition(arg0_m62d7556131ec6e2e)
                  .ifPresent(
                     arg1_m798c2b2fcad6b7ed -> this.bloom(
                        arg0_m62d7556131ec6e2e, BlockPos.containing(arg1_m798c2b2fcad6b7ed), this.blockState, arg0_m62d7556131ec6e2e.getRandom()
                     )
                  );
            }

            return true;
         } else {
            return false;
         }
      }

      @Override
      public int getListenerRadius() {
         return 8;
      }

      private void tryAwardItSpreadsAdvancement(Level arg0_m861d4bd631dd8377, LivingEntity arg1_m861d4bd631dd8377) {
         if (arg1_m861d4bd631dd8377.getLastHurtByMob() instanceof ServerPlayer local3_1_m861d4bd631dd8377) {
            DamageSource local4_4_m861d4bd631dd8377 = arg1_m861d4bd631dd8377.getLastDamageSource() == null
               ? arg0_m861d4bd631dd8377.damageSources().playerAttack(local3_1_m861d4bd631dd8377)
               : arg1_m861d4bd631dd8377.getLastDamageSource();
            CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.trigger(local3_1_m861d4bd631dd8377, arg1_m861d4bd631dd8377, local4_4_m861d4bd631dd8377);
         }
      }

      public CatalystListener(BlockState arg0_m3c1cae4dd26b3101, PositionSource arg1_m3c1cae4dd26b3101) {
         this.blockState = arg0_m3c1cae4dd26b3101;
         this.positionSource = arg1_m3c1cae4dd26b3101;
         this.sculkSpreader = SculkSpreader.createLevelSpreader();
      }

      @VisibleForTesting
      public SculkSpreader getSculkSpreader() {
         return this.sculkSpreader;
      }

      private void bloom(
         ServerLevel arg0_m015cca7f90e75b06, BlockPos arg1_m015cca7f90e75b06, BlockState arg2_m015cca7f90e75b06, RandomSource arg3_m015cca7f90e75b06
      ) {
         arg0_m015cca7f90e75b06.setBlock(arg1_m015cca7f90e75b06, arg2_m015cca7f90e75b06.setValue(SculkCatalystBlock.PULSE, true), 3);
         arg0_m015cca7f90e75b06.scheduleTick(arg1_m015cca7f90e75b06, arg2_m015cca7f90e75b06.getBlock(), 8);
         arg0_m015cca7f90e75b06.sendParticles(
            ParticleTypes.SCULK_SOUL,
            arg1_m015cca7f90e75b06.getX() + 0.5,
            arg1_m015cca7f90e75b06.getY() + 1.15,
            arg1_m015cca7f90e75b06.getZ() + 0.5,
            2,
            0.2,
            0.0,
            0.2,
            0.0
         );
         arg0_m015cca7f90e75b06.playSound(
            (Player)null, arg1_m015cca7f90e75b06, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 2.0F, 0.6F + arg3_m015cca7f90e75b06.nextFloat() * 0.4F
         );
      }

      @Override
      public PositionSource getListenerSource() {
         return this.positionSource;
      }
   }
}
