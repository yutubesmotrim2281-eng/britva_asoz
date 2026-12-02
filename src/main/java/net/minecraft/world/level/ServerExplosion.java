package net.minecraft.world.level;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ServerExplosion implements Explosion {
   private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new ExplosionDamageCalculator();
   private static final int MAX_DROPS_PER_COMBINED_STACK = 16;
   private static final float LARGE_EXPLOSION_RADIUS = 2.0F;
   private final boolean fire;
   private final Explosion.BlockInteraction blockInteraction;
   private final ServerLevel level;
   private final Vec3 center;
   @Nullable
   private final Entity source;
   private final float radius;
   private final DamageSource damageSource;
   private final ExplosionDamageCalculator damageCalculator;
   private final Map<Player, Vec3> hitPlayers = new HashMap<>();

   public ServerExplosion(
      ServerLevel arg0_mdf05e9cce9d2271f,
      @Nullable Entity arg1_mdf05e9cce9d2271f,
      @Nullable DamageSource arg2_mdf05e9cce9d2271f,
      @Nullable ExplosionDamageCalculator arg3_mdf05e9cce9d2271f,
      Vec3 arg4_mdf05e9cce9d2271f,
      float arg5_mdf05e9cce9d2271f,
      boolean arg6_mdf05e9cce9d2271f,
      Explosion.BlockInteraction arg7_mdf05e9cce9d2271f
   ) {
      this.level = arg0_mdf05e9cce9d2271f;
      this.source = arg1_mdf05e9cce9d2271f;
      this.radius = arg5_mdf05e9cce9d2271f;
      this.center = arg4_mdf05e9cce9d2271f;
      this.fire = arg6_mdf05e9cce9d2271f;
      this.blockInteraction = arg7_mdf05e9cce9d2271f;
      this.damageSource = arg2_mdf05e9cce9d2271f == null ? arg0_mdf05e9cce9d2271f.damageSources().explosion(this) : arg2_mdf05e9cce9d2271f;
      this.damageCalculator = arg3_mdf05e9cce9d2271f == null ? this.makeDamageCalculator(arg1_mdf05e9cce9d2271f) : arg3_mdf05e9cce9d2271f;
   }

   @Override
   public boolean shouldAffectBlocklikeEntities() {
      boolean local1_1_m83ed09b259ca59a1 = this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
      boolean local2_5_m83ed09b259ca59a1 = this.source == null || !this.source.isInWater();
      boolean local3_9_m83ed09b259ca59a1 = this.source == null
         || this.source.getType() != EntityType.BREEZE_WIND_CHARGE && this.source.getType() != EntityType.WIND_CHARGE;
      return local1_1_m83ed09b259ca59a1
         ? local2_5_m83ed09b259ca59a1 && local3_9_m83ed09b259ca59a1
         : this.blockInteraction.shouldAffectBlocklikeEntities() && local2_5_m83ed09b259ca59a1 && local3_9_m83ed09b259ca59a1;
   }

   private boolean interactsWithBlocks() {
      return this.blockInteraction != Explosion.BlockInteraction.KEEP;
   }

   private static void addOrAppendStack(
      List<ServerExplosion.StackCollector> arg0_m1b0e0a8c5533c54c, ItemStack arg1_m1b0e0a8c5533c54c, BlockPos arg2_m1b0e0a8c5533c54c
   ) {
      for (ServerExplosion.StackCollector local4_2_m1b0e0a8c5533c54c : arg0_m1b0e0a8c5533c54c) {
         local4_2_m1b0e0a8c5533c54c.tryMerge(arg1_m1b0e0a8c5533c54c);
         if (arg1_m1b0e0a8c5533c54c.isEmpty()) {
            return;
         }
      }

      arg0_m1b0e0a8c5533c54c.add(new ServerExplosion.StackCollector(arg2_m1b0e0a8c5533c54c, arg1_m1b0e0a8c5533c54c));
   }

   @Nullable
   @Override
   public LivingEntity getIndirectSourceEntity() {
      return Explosion.getIndirectSourceEntity(this.source);
   }

   @Override
   public Explosion.BlockInteraction getBlockInteraction() {
      return this.blockInteraction;
   }

   private void createFire(List<BlockPos> arg0_m8d3f711789ca8cb0) {
      for (BlockPos local3_2_m8d3f711789ca8cb0 : arg0_m8d3f711789ca8cb0) {
         if (this.level.random.nextInt(3) == 0
            && this.level.getBlockState(local3_2_m8d3f711789ca8cb0).isAir()
            && this.level.getBlockState(local3_2_m8d3f711789ca8cb0.below()).isSolidRender()) {
            this.level.setBlockAndUpdate(local3_2_m8d3f711789ca8cb0, BaseFireBlock.getState(this.level, local3_2_m8d3f711789ca8cb0));
         }
      }
   }

   public void explode() {
      this.level.gameEvent(this.source, GameEvent.EXPLODE, this.center);
      List<BlockPos> local1_1_m7a62cd1281cc3f31 = this.calculateExplodedPositions();
      this.hurtEntities();
      if (this.interactsWithBlocks()) {
         ProfilerFiller local2_2_m7a62cd1281cc3f31 = Profiler.get();
         local2_2_m7a62cd1281cc3f31.push("explosion_blocks");
         this.interactWithBlocks(local1_1_m7a62cd1281cc3f31);
         local2_2_m7a62cd1281cc3f31.pop();
      }

      if (this.fire) {
         this.createFire(local1_1_m7a62cd1281cc3f31);
      }
   }

   @Override
   public ServerLevel level() {
      return this.level;
   }

   public Map<Player, Vec3> getHitPlayers() {
      return this.hitPlayers;
   }

   public boolean isSmall() {
      return this.radius < 2.0F || !this.interactsWithBlocks();
   }

   private void hurtEntities() {
      float local1_1_m795e8aab0e0c4723 = this.radius * 2.0F;
      int local2_2_m795e8aab0e0c4723 = Mth.floor(this.center.x - local1_1_m795e8aab0e0c4723 - 1.0);
      int local3_3_m795e8aab0e0c4723 = Mth.floor(this.center.x + local1_1_m795e8aab0e0c4723 + 1.0);
      int local4_4_m795e8aab0e0c4723 = Mth.floor(this.center.y - local1_1_m795e8aab0e0c4723 - 1.0);
      int local5_5_m795e8aab0e0c4723 = Mth.floor(this.center.y + local1_1_m795e8aab0e0c4723 + 1.0);
      int local6_6_m795e8aab0e0c4723 = Mth.floor(this.center.z - local1_1_m795e8aab0e0c4723 - 1.0);
      int local7_7_m795e8aab0e0c4723 = Mth.floor(this.center.z + local1_1_m795e8aab0e0c4723 + 1.0);

      for (Entity local9_9_m795e8aab0e0c4723 : this.level
         .getEntities(
            this.source,
            new AABB(
               local2_2_m795e8aab0e0c4723,
               local4_4_m795e8aab0e0c4723,
               local6_6_m795e8aab0e0c4723,
               local3_3_m795e8aab0e0c4723,
               local5_5_m795e8aab0e0c4723,
               local7_7_m795e8aab0e0c4723
            )
         )) {
         if (!local9_9_m795e8aab0e0c4723.ignoreExplosion(this)) {
            double local10_10_m795e8aab0e0c4723 = Math.sqrt(local9_9_m795e8aab0e0c4723.distanceToSqr(this.center)) / local1_1_m795e8aab0e0c4723;
            if (local10_10_m795e8aab0e0c4723 <= 1.0) {
               double local12_11_m795e8aab0e0c4723 = local9_9_m795e8aab0e0c4723.getX() - this.center.x;
               double local14_14_m795e8aab0e0c4723 = (
                     local9_9_m795e8aab0e0c4723 instanceof PrimedTnt ? local9_9_m795e8aab0e0c4723.getY() : local9_9_m795e8aab0e0c4723.getEyeY()
                  )
                  - this.center.y;
               double local16_15_m795e8aab0e0c4723 = local9_9_m795e8aab0e0c4723.getZ() - this.center.z;
               double local18_16_m795e8aab0e0c4723 = Math.sqrt(
                  local12_11_m795e8aab0e0c4723 * local12_11_m795e8aab0e0c4723
                     + local14_14_m795e8aab0e0c4723 * local14_14_m795e8aab0e0c4723
                     + local16_15_m795e8aab0e0c4723 * local16_15_m795e8aab0e0c4723
               );
               if (local18_16_m795e8aab0e0c4723 != 0.0) {
                  local12_11_m795e8aab0e0c4723 /= local18_16_m795e8aab0e0c4723;
                  local14_14_m795e8aab0e0c4723 /= local18_16_m795e8aab0e0c4723;
                  local16_15_m795e8aab0e0c4723 /= local18_16_m795e8aab0e0c4723;
                  boolean local20_17_m795e8aab0e0c4723 = this.damageCalculator.shouldDamageEntity(this, local9_9_m795e8aab0e0c4723);
                  float local21_18_m795e8aab0e0c4723 = this.damageCalculator.getKnockbackMultiplier(local9_9_m795e8aab0e0c4723);
                  float local22_21_m795e8aab0e0c4723 = !local20_17_m795e8aab0e0c4723 && local21_18_m795e8aab0e0c4723 == 0.0F
                     ? 0.0F
                     : getSeenPercent(this.center, local9_9_m795e8aab0e0c4723);
                  if (local20_17_m795e8aab0e0c4723) {
                     local9_9_m795e8aab0e0c4723.hurtServer(
                        this.level,
                        this.damageSource,
                        this.damageCalculator.getEntityDamageAmount(this, local9_9_m795e8aab0e0c4723, local22_21_m795e8aab0e0c4723)
                     );
                  }

                  double local23_23_m795e8aab0e0c4723 = (1.0 - local10_10_m795e8aab0e0c4723) * local22_21_m795e8aab0e0c4723 * local21_18_m795e8aab0e0c4723;
                  double local25_25_m795e8aab0e0c4723;
                  if (local9_9_m795e8aab0e0c4723 instanceof LivingEntity local27_24_m795e8aab0e0c4723) {
                     local25_25_m795e8aab0e0c4723 = local23_23_m795e8aab0e0c4723
                        * (1.0 - local27_24_m795e8aab0e0c4723.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE));
                  } else {
                     local25_25_m795e8aab0e0c4723 = local23_23_m795e8aab0e0c4723;
                  }

                  local12_11_m795e8aab0e0c4723 *= local25_25_m795e8aab0e0c4723;
                  local14_14_m795e8aab0e0c4723 *= local25_25_m795e8aab0e0c4723;
                  local16_15_m795e8aab0e0c4723 *= local25_25_m795e8aab0e0c4723;
                  Vec3 local27_28_m795e8aab0e0c4723 = new Vec3(local12_11_m795e8aab0e0c4723, local14_14_m795e8aab0e0c4723, local16_15_m795e8aab0e0c4723);
                  local9_9_m795e8aab0e0c4723.push(local27_28_m795e8aab0e0c4723);
                  if (local9_9_m795e8aab0e0c4723 instanceof Player local28_29_m795e8aab0e0c4723
                     && !local28_29_m795e8aab0e0c4723.isSpectator()
                     && (!local28_29_m795e8aab0e0c4723.isCreative() || !local28_29_m795e8aab0e0c4723.getAbilities().flying)) {
                     this.hitPlayers.put(local28_29_m795e8aab0e0c4723, local27_28_m795e8aab0e0c4723);
                  }

                  local9_9_m795e8aab0e0c4723.onExplosionHit(this.source);
               }
            }
         }
      }
   }

   @Override
   public Vec3 center() {
      return this.center;
   }

   private List<BlockPos> calculateExplodedPositions() {
      Set<BlockPos> local1_1_mad9da2c87c38d17c = new HashSet<>();
      int local2_2_mad9da2c87c38d17c = 16;

      for (int local3_3_mad9da2c87c38d17c = 0; local3_3_mad9da2c87c38d17c < 16; local3_3_mad9da2c87c38d17c++) {
         for (int local4_4_mad9da2c87c38d17c = 0; local4_4_mad9da2c87c38d17c < 16; local4_4_mad9da2c87c38d17c++) {
            for (int local5_5_mad9da2c87c38d17c = 0; local5_5_mad9da2c87c38d17c < 16; local5_5_mad9da2c87c38d17c++) {
               if (local3_3_mad9da2c87c38d17c == 0
                  || local3_3_mad9da2c87c38d17c == 15
                  || local4_4_mad9da2c87c38d17c == 0
                  || local4_4_mad9da2c87c38d17c == 15
                  || local5_5_mad9da2c87c38d17c == 0
                  || local5_5_mad9da2c87c38d17c == 15) {
                  double local6_7_mad9da2c87c38d17c = local3_3_mad9da2c87c38d17c / 15.0F * 2.0F - 1.0F;
                  double local8_8_mad9da2c87c38d17c = local4_4_mad9da2c87c38d17c / 15.0F * 2.0F - 1.0F;
                  double local10_9_mad9da2c87c38d17c = local5_5_mad9da2c87c38d17c / 15.0F * 2.0F - 1.0F;
                  double local12_10_mad9da2c87c38d17c = Math.sqrt(
                     local6_7_mad9da2c87c38d17c * local6_7_mad9da2c87c38d17c
                        + local8_8_mad9da2c87c38d17c * local8_8_mad9da2c87c38d17c
                        + local10_9_mad9da2c87c38d17c * local10_9_mad9da2c87c38d17c
                  );
                  local6_7_mad9da2c87c38d17c /= local12_10_mad9da2c87c38d17c;
                  local8_8_mad9da2c87c38d17c /= local12_10_mad9da2c87c38d17c;
                  local10_9_mad9da2c87c38d17c /= local12_10_mad9da2c87c38d17c;
                  float local14_11_mad9da2c87c38d17c = this.radius * (0.7F + this.level.random.nextFloat() * 0.6F);
                  double local15_12_mad9da2c87c38d17c = this.center.x;
                  double local17_13_mad9da2c87c38d17c = this.center.y;
                  double local19_14_mad9da2c87c38d17c = this.center.z;
                  float local21_15_mad9da2c87c38d17c = 0.3F;

                  while (local14_11_mad9da2c87c38d17c > 0.0F) {
                     BlockPos local22_16_mad9da2c87c38d17c = BlockPos.containing(
                        local15_12_mad9da2c87c38d17c, local17_13_mad9da2c87c38d17c, local19_14_mad9da2c87c38d17c
                     );
                     BlockState local23_17_mad9da2c87c38d17c = this.level.getBlockState(local22_16_mad9da2c87c38d17c);
                     FluidState local24_18_mad9da2c87c38d17c = this.level.getFluidState(local22_16_mad9da2c87c38d17c);
                     if (!this.level.isInWorldBounds(local22_16_mad9da2c87c38d17c)) {
                        break;
                     }

                     Optional<Float> local25_20_mad9da2c87c38d17c = this.damageCalculator
                        .getBlockExplosionResistance(this, this.level, local22_16_mad9da2c87c38d17c, local23_17_mad9da2c87c38d17c, local24_18_mad9da2c87c38d17c);
                     if (local25_20_mad9da2c87c38d17c.isPresent()) {
                        local14_11_mad9da2c87c38d17c -= (local25_20_mad9da2c87c38d17c.get() + 0.3F) * 0.3F;
                     }

                     if (local14_11_mad9da2c87c38d17c > 0.0F
                        && this.damageCalculator
                           .shouldBlockExplode(this, this.level, local22_16_mad9da2c87c38d17c, local23_17_mad9da2c87c38d17c, local14_11_mad9da2c87c38d17c)) {
                        local1_1_mad9da2c87c38d17c.add(local22_16_mad9da2c87c38d17c);
                     }

                     local15_12_mad9da2c87c38d17c += local6_7_mad9da2c87c38d17c * 0.3F;
                     local17_13_mad9da2c87c38d17c += local8_8_mad9da2c87c38d17c * 0.3F;
                     local19_14_mad9da2c87c38d17c += local10_9_mad9da2c87c38d17c * 0.3F;
                     local14_11_mad9da2c87c38d17c -= 0.22500001F;
                  }
               }
            }
         }
      }

      return new ObjectArrayList<>(local1_1_mad9da2c87c38d17c);
   }

   private void interactWithBlocks(List<BlockPos> arg0_mee3856ce7ff6d762) {
      List<ServerExplosion.StackCollector> local2_1_mee3856ce7ff6d762 = new ArrayList<>();
      Util.shuffle(arg0_mee3856ce7ff6d762, this.level.random);

      for (BlockPos local4_3_mee3856ce7ff6d762 : arg0_mee3856ce7ff6d762) {
         this.level
            .getBlockState(local4_3_mee3856ce7ff6d762)
            .onExplosionHit(
               this.level,
               local4_3_mee3856ce7ff6d762,
               this,
               (arg1_m116c41262e9009b2, arg2_m116c41262e9009b2) -> addOrAppendStack(local2_1_mee3856ce7ff6d762, arg1_m116c41262e9009b2, arg2_m116c41262e9009b2)
            );
      }

      for (ServerExplosion.StackCollector local4_7_mee3856ce7ff6d762 : local2_1_mee3856ce7ff6d762) {
         Block.popResource(this.level, local4_7_mee3856ce7ff6d762.pos, local4_7_mee3856ce7ff6d762.stack);
      }
   }

   @Override
   public boolean canTriggerBlocks() {
      if (this.blockInteraction != Explosion.BlockInteraction.TRIGGER_BLOCK) {
         return false;
      } else {
         return this.source != null && this.source.getType() == EntityType.BREEZE_WIND_CHARGE
            ? this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
            : true;
      }
   }

   private ExplosionDamageCalculator makeDamageCalculator(@Nullable Entity arg0_me5af2ec76318dc2a) {
      return arg0_me5af2ec76318dc2a == null ? EXPLOSION_DAMAGE_CALCULATOR : new EntityBasedExplosionDamageCalculator(arg0_me5af2ec76318dc2a);
   }

   public static float getSeenPercent(Vec3 arg0_m3517d3b655b5973b, Entity arg1_m3517d3b655b5973b) {
      AABB local2_1_m3517d3b655b5973b = arg1_m3517d3b655b5973b.getBoundingBox();
      double local3_2_m3517d3b655b5973b = 1.0 / ((local2_1_m3517d3b655b5973b.maxX - local2_1_m3517d3b655b5973b.minX) * 2.0 + 1.0);
      double local5_3_m3517d3b655b5973b = 1.0 / ((local2_1_m3517d3b655b5973b.maxY - local2_1_m3517d3b655b5973b.minY) * 2.0 + 1.0);
      double local7_4_m3517d3b655b5973b = 1.0 / ((local2_1_m3517d3b655b5973b.maxZ - local2_1_m3517d3b655b5973b.minZ) * 2.0 + 1.0);
      double local9_5_m3517d3b655b5973b = (1.0 - Math.floor(1.0 / local3_2_m3517d3b655b5973b) * local3_2_m3517d3b655b5973b) / 2.0;
      double local11_6_m3517d3b655b5973b = (1.0 - Math.floor(1.0 / local7_4_m3517d3b655b5973b) * local7_4_m3517d3b655b5973b) / 2.0;
      if (!(local3_2_m3517d3b655b5973b < 0.0) && !(local5_3_m3517d3b655b5973b < 0.0) && !(local7_4_m3517d3b655b5973b < 0.0)) {
         int local13_7_m3517d3b655b5973b = 0;
         int local14_8_m3517d3b655b5973b = 0;

         for (double local15_9_m3517d3b655b5973b = 0.0; local15_9_m3517d3b655b5973b <= 1.0; local15_9_m3517d3b655b5973b += local3_2_m3517d3b655b5973b) {
            for (double local17_10_m3517d3b655b5973b = 0.0; local17_10_m3517d3b655b5973b <= 1.0; local17_10_m3517d3b655b5973b += local5_3_m3517d3b655b5973b) {
               for (double local19_11_m3517d3b655b5973b = 0.0; local19_11_m3517d3b655b5973b <= 1.0; local19_11_m3517d3b655b5973b += local7_4_m3517d3b655b5973b) {
                  double local21_12_m3517d3b655b5973b = Mth.lerp(local15_9_m3517d3b655b5973b, local2_1_m3517d3b655b5973b.minX, local2_1_m3517d3b655b5973b.maxX);
                  double local23_13_m3517d3b655b5973b = Mth.lerp(local17_10_m3517d3b655b5973b, local2_1_m3517d3b655b5973b.minY, local2_1_m3517d3b655b5973b.maxY);
                  double local25_14_m3517d3b655b5973b = Mth.lerp(local19_11_m3517d3b655b5973b, local2_1_m3517d3b655b5973b.minZ, local2_1_m3517d3b655b5973b.maxZ);
                  Vec3 local27_15_m3517d3b655b5973b = new Vec3(
                     local21_12_m3517d3b655b5973b + local9_5_m3517d3b655b5973b,
                     local23_13_m3517d3b655b5973b,
                     local25_14_m3517d3b655b5973b + local11_6_m3517d3b655b5973b
                  );
                  if (arg1_m3517d3b655b5973b.level()
                        .clip(
                           new ClipContext(
                              local27_15_m3517d3b655b5973b, arg0_m3517d3b655b5973b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arg1_m3517d3b655b5973b
                           )
                        )
                        .getType()
                     == HitResult.Type.MISS) {
                     local13_7_m3517d3b655b5973b++;
                  }

                  local14_8_m3517d3b655b5973b++;
               }
            }
         }

         return (float)local13_7_m3517d3b655b5973b / local14_8_m3517d3b655b5973b;
      } else {
         return 0.0F;
      }
   }

   public DamageSource getDamageSource() {
      return this.damageSource;
   }

   @Override
   public float radius() {
      return this.radius;
   }

   @Nullable
   @Override
   public Entity getDirectSourceEntity() {
      return this.source;
   }

   static class StackCollector {
      final BlockPos pos;
      ItemStack stack;

      StackCollector(BlockPos var1, ItemStack var2) {
         this.pos = var1;
         this.stack = var2;
      }

      public void tryMerge(ItemStack var1) {
         if (ItemEntity.areMergable(this.stack, var1)) {
            this.stack = ItemEntity.merge(this.stack, var1, 16);
         }
      }
   }
}
