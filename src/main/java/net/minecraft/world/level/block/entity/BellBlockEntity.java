package net.minecraft.world.level.block.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.mutable.MutableInt;

public class BellBlockEntity extends BlockEntity {
   private static final int DURATION = 50;
   private static final int GLOW_DURATION = 60;
   private static final int MIN_TICKS_BETWEEN_SEARCHES = 60;
   private static final int MAX_RESONATION_TICKS = 40;
   private static final int TICKS_BEFORE_RESONATION = 5;
   private static final int SEARCH_RADIUS = 48;
   private static final int HEAR_BELL_RADIUS = 32;
   private static final int HIGHLIGHT_RAIDERS_RADIUS = 48;
   private long lastRingTimestamp;
   public int ticks;
   public boolean shaking;
   public Direction clickDirection;
   private List<LivingEntity> nearbyEntities;
   private boolean resonating;
   private int resonationTicks;

   private void updateEntities() {
      BlockPos local1_1_ma8360f2663ee4f3f = this.getBlockPos();
      if (this.level.getGameTime() > this.lastRingTimestamp + 60L || this.nearbyEntities == null) {
         this.lastRingTimestamp = this.level.getGameTime();
         AABB local2_3_ma8360f2663ee4f3f = new AABB(local1_1_ma8360f2663ee4f3f).inflate(48.0);
         this.nearbyEntities = this.level.getEntitiesOfClass(LivingEntity.class, local2_3_ma8360f2663ee4f3f);
      }

      if (!this.level.isClientSide) {
         for (LivingEntity local3_6_ma8360f2663ee4f3f : this.nearbyEntities) {
            if (local3_6_ma8360f2663ee4f3f.isAlive()
               && !local3_6_ma8360f2663ee4f3f.isRemoved()
               && local1_1_ma8360f2663ee4f3f.closerToCenterThan(local3_6_ma8360f2663ee4f3f.position(), 32.0)) {
               local3_6_ma8360f2663ee4f3f.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, this.level.getGameTime());
            }
         }
      }
   }

   @Override
   public boolean triggerEvent(int arg0_m67aafdbabb6b50d0, int arg1_m67aafdbabb6b50d0) {
      if (arg0_m67aafdbabb6b50d0 == 1) {
         this.updateEntities();
         this.resonationTicks = 0;
         this.clickDirection = Direction.from3DDataValue(arg1_m67aafdbabb6b50d0);
         this.ticks = 0;
         this.shaking = true;
         return true;
      } else {
         return super.triggerEvent(arg0_m67aafdbabb6b50d0, arg1_m67aafdbabb6b50d0);
      }
   }

   private static void glow(LivingEntity arg0_m8d33bdced52589eb) {
      arg0_m8d33bdced52589eb.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60));
   }

   public BellBlockEntity(BlockPos arg0_m2599bd0f5d4019d2, BlockState arg1_m2599bd0f5d4019d2) {
      super(BlockEntityType.BELL, arg0_m2599bd0f5d4019d2, arg1_m2599bd0f5d4019d2);
   }

   private static void showBellParticles(Level arg0_m32920c4be581d52d, BlockPos arg1_m32920c4be581d52d, List<LivingEntity> arg2_m32920c4be581d52d) {
      MutableInt local3_1_m32920c4be581d52d = new MutableInt(16700985);
      int local4_2_m32920c4be581d52d = (int)arg2_m32920c4be581d52d.stream()
         .filter(arg1_m5e087de8cb3cbb1d -> arg1_m32920c4be581d52d.closerToCenterThan(arg1_m5e087de8cb3cbb1d.position(), 48.0))
         .count();
      arg2_m32920c4be581d52d.stream()
         .filter(arg1_me3eeaaffda5e3d7d -> isRaiderWithinRange(arg1_m32920c4be581d52d, arg1_me3eeaaffda5e3d7d))
         .forEach(
            arg4_me104f54c819eac5c -> {
               float local5_1_me104f54c819eac5c = 1.0F;
               double local6_2_me104f54c819eac5c = Math.sqrt(
                  (arg4_me104f54c819eac5c.getX() - arg1_m32920c4be581d52d.getX()) * (arg4_me104f54c819eac5c.getX() - arg1_m32920c4be581d52d.getX())
                     + (arg4_me104f54c819eac5c.getZ() - arg1_m32920c4be581d52d.getZ()) * (arg4_me104f54c819eac5c.getZ() - arg1_m32920c4be581d52d.getZ())
               );
               double local8_3_me104f54c819eac5c = arg1_m32920c4be581d52d.getX() + 0.5F
                  + 1.0 / local6_2_me104f54c819eac5c * (arg4_me104f54c819eac5c.getX() - arg1_m32920c4be581d52d.getX());
               double local10_4_me104f54c819eac5c = arg1_m32920c4be581d52d.getZ() + 0.5F
                  + 1.0 / local6_2_me104f54c819eac5c * (arg4_me104f54c819eac5c.getZ() - arg1_m32920c4be581d52d.getZ());
               int local12_5_me104f54c819eac5c = Mth.clamp((local4_2_m32920c4be581d52d - 21) / -2, 3, 15);

               for (int local13_6_me104f54c819eac5c = 0; local13_6_me104f54c819eac5c < local12_5_me104f54c819eac5c; local13_6_me104f54c819eac5c++) {
                  int local14_7_me104f54c819eac5c = local3_1_m32920c4be581d52d.addAndGet(5);
                  arg0_m32920c4be581d52d.addParticle(
                     ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, local14_7_me104f54c819eac5c),
                     local8_3_me104f54c819eac5c,
                     arg1_m32920c4be581d52d.getY() + 0.5F,
                     local10_4_me104f54c819eac5c,
                     0.0,
                     0.0,
                     0.0
                  );
               }
            }
         );
   }

   public void onHit(Direction arg0_m6ada10fe4fcf63c0) {
      BlockPos local2_1_m6ada10fe4fcf63c0 = this.getBlockPos();
      this.clickDirection = arg0_m6ada10fe4fcf63c0;
      if (this.shaking) {
         this.ticks = 0;
      } else {
         this.shaking = true;
      }

      this.level.blockEvent(local2_1_m6ada10fe4fcf63c0, this.getBlockState().getBlock(), 1, arg0_m6ada10fe4fcf63c0.get3DDataValue());
   }

   private static boolean isRaiderWithinRange(BlockPos arg0_mfbd9fed1e9e3cbf5, LivingEntity arg1_mfbd9fed1e9e3cbf5) {
      return arg1_mfbd9fed1e9e3cbf5.isAlive()
         && !arg1_mfbd9fed1e9e3cbf5.isRemoved()
         && arg0_mfbd9fed1e9e3cbf5.closerToCenterThan(arg1_mfbd9fed1e9e3cbf5.position(), 48.0)
         && arg1_mfbd9fed1e9e3cbf5.getType().is(EntityTypeTags.RAIDERS);
   }

   private static boolean areRaidersNearby(BlockPos arg0_mae3313e719f9830d, List<LivingEntity> arg1_mae3313e719f9830d) {
      for (LivingEntity local3_2_mae3313e719f9830d : arg1_mae3313e719f9830d) {
         if (local3_2_mae3313e719f9830d.isAlive()
            && !local3_2_mae3313e719f9830d.isRemoved()
            && arg0_mae3313e719f9830d.closerToCenterThan(local3_2_mae3313e719f9830d.position(), 32.0)
            && local3_2_mae3313e719f9830d.getType().is(EntityTypeTags.RAIDERS)) {
            return true;
         }
      }

      return false;
   }

   private static void tick(
      Level arg0_m868920cd431471af,
      BlockPos arg1_m868920cd431471af,
      BlockState arg2_m868920cd431471af,
      BellBlockEntity arg3_m868920cd431471af,
      BellBlockEntity.ResonationEndAction arg4_m868920cd431471af
   ) {
      if (arg3_m868920cd431471af.shaking) {
         arg3_m868920cd431471af.ticks++;
      }

      if (arg3_m868920cd431471af.ticks >= 50) {
         arg3_m868920cd431471af.shaking = false;
         arg3_m868920cd431471af.ticks = 0;
      }

      if (arg3_m868920cd431471af.ticks >= 5
         && arg3_m868920cd431471af.resonationTicks == 0
         && areRaidersNearby(arg1_m868920cd431471af, arg3_m868920cd431471af.nearbyEntities)) {
         arg3_m868920cd431471af.resonating = true;
         arg0_m868920cd431471af.playSound((Player)null, arg1_m868920cd431471af, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      if (arg3_m868920cd431471af.resonating) {
         if (arg3_m868920cd431471af.resonationTicks < 40) {
            arg3_m868920cd431471af.resonationTicks++;
         } else {
            arg4_m868920cd431471af.run(arg0_m868920cd431471af, arg1_m868920cd431471af, arg3_m868920cd431471af.nearbyEntities);
            arg3_m868920cd431471af.resonating = false;
         }
      }
   }

   public static void clientTick(
      Level arg0_md11320cd846bd589, BlockPos arg1_md11320cd846bd589, BlockState arg2_md11320cd846bd589, BellBlockEntity arg3_md11320cd846bd589
   ) {
      tick(arg0_md11320cd846bd589, arg1_md11320cd846bd589, arg2_md11320cd846bd589, arg3_md11320cd846bd589, BellBlockEntity::showBellParticles);
   }

   private static void makeRaidersGlow(Level arg0_m766bfbb2ca7e7b27, BlockPos arg1_m766bfbb2ca7e7b27, List<LivingEntity> arg2_m766bfbb2ca7e7b27) {
      arg2_m766bfbb2ca7e7b27.stream()
         .filter(arg1_m5ca6d002a1197a34 -> isRaiderWithinRange(arg1_m766bfbb2ca7e7b27, arg1_m5ca6d002a1197a34))
         .forEach(BellBlockEntity::glow);
   }

   public static void serverTick(
      Level arg0_m2e648bd258773707, BlockPos arg1_m2e648bd258773707, BlockState arg2_m2e648bd258773707, BellBlockEntity arg3_m2e648bd258773707
   ) {
      tick(arg0_m2e648bd258773707, arg1_m2e648bd258773707, arg2_m2e648bd258773707, arg3_m2e648bd258773707, BellBlockEntity::makeRaidersGlow);
   }

   @FunctionalInterface
   interface ResonationEndAction {
      void run(Level var1, BlockPos var2, List<LivingEntity> var3);
   }
}
