package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;

public class Silverfish extends Monster {
   @Nullable
   private Silverfish.SilverfishWakeUpFriendsGoal friendsGoal;

   public static boolean checkSilverfishSpawnRules(
      EntityType<Silverfish> arg0_mdba4de94d687bce1,
      LevelAccessor arg1_mdba4de94d687bce1,
      EntitySpawnReason arg2_mdba4de94d687bce1,
      BlockPos arg3_mdba4de94d687bce1,
      RandomSource arg4_mdba4de94d687bce1
   ) {
      if (!checkAnyLightMonsterSpawnRules(
         arg0_mdba4de94d687bce1, arg1_mdba4de94d687bce1, arg2_mdba4de94d687bce1, arg3_mdba4de94d687bce1, arg4_mdba4de94d687bce1
      )) {
         return false;
      }

      if (EntitySpawnReason.isSpawner(arg2_mdba4de94d687bce1)) {
         return true;
      }

      Player local5_3_mdba4de94d687bce1 = arg1_mdba4de94d687bce1.getNearestPlayer(
         arg3_mdba4de94d687bce1.getX() + 0.5, arg3_mdba4de94d687bce1.getY() + 0.5, arg3_mdba4de94d687bce1.getZ() + 0.5, 5.0, true
      );
      return local5_3_mdba4de94d687bce1 == null;
   }

   public Silverfish(EntityType<? extends Silverfish> arg0_m8b8c8f08d8e72be5, Level arg1_m8b8c8f08d8e72be5) {
      super(arg0_m8b8c8f08d8e72be5, arg1_m8b8c8f08d8e72be5);
   }

   @Override
   protected void playStepSound(BlockPos arg0_mdc5dc2584e1250c0, BlockState arg1_mdc5dc2584e1250c0) {
      this.playSound(SoundEvents.SILVERFISH_STEP, 0.15F, 1.0F);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SILVERFISH_AMBIENT;
   }

   @Override
   public void setYBodyRot(float arg0_m4b4e0f7897df4325) {
      this.setYRot(arg0_m4b4e0f7897df4325);
      super.setYBodyRot(arg0_m4b4e0f7897df4325);
   }

   @Override
   protected void registerGoals() {
      this.friendsGoal = new Silverfish.SilverfishWakeUpFriendsGoal(this);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
      this.goalSelector.addGoal(3, this.friendsGoal);
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(5, new Silverfish.SilverfishMergeWithStoneGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m83bb722bec41adce, LevelReader arg1_m83bb722bec41adce) {
      return InfestedBlock.isCompatibleHostBlock(arg1_m83bb722bec41adce.getBlockState(arg0_m83bb722bec41adce.below()))
         ? 10.0F
         : super.getWalkTargetValue(arg0_m83bb722bec41adce, arg1_m83bb722bec41adce);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mbe834fe51ab060d4, DamageSource arg1_mbe834fe51ab060d4, float arg2_mbe834fe51ab060d4) {
      if (this.isInvulnerableTo(arg0_mbe834fe51ab060d4, arg1_mbe834fe51ab060d4)) {
         return false;
      }

      if ((arg1_mbe834fe51ab060d4.getEntity() != null || arg1_mbe834fe51ab060d4.is(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH)) && this.friendsGoal != null) {
         this.friendsGoal.notifyHurt();
      }

      return super.hurtServer(arg0_mbe834fe51ab060d4, arg1_mbe834fe51ab060d4, arg2_mbe834fe51ab060d4);
   }

   @Override
   public void tick() {
      this.yBodyRot = this.getYRot();
      super.tick();
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SILVERFISH_DEATH;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mef73e6039a123fb7) {
      return SoundEvents.SILVERFISH_HURT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 1.0);
   }

   static class SilverfishMergeWithStoneGoal extends RandomStrollGoal {
      @Nullable
      private Direction selectedDirection;
      private boolean doMerge;

      @Override
      public void start() {
         if (!this.doMerge) {
            super.start();
         } else {
            Level var1 = this.mob.level();
            BlockPos var2 = BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ()).relative(this.selectedDirection);
            BlockState var3 = var1.getBlockState(var2);
            if (InfestedBlock.isCompatibleHostBlock(var3)) {
               var1.setBlock(var2, InfestedBlock.infestedStateByHost(var3), 3);
               this.mob.spawnAnim();
               this.mob.discard();
            }
         }
      }

      @Override
      public boolean canContinueToUse() {
         return this.doMerge ? false : super.canContinueToUse();
      }

      @Override
      public boolean canUse() {
         if (this.mob.getTarget() != null) {
            return false;
         }

         if (!this.mob.getNavigation().isDone()) {
            return false;
         }

         RandomSource var1 = this.mob.getRandom();
         if (getServerLevel(this.mob).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && var1.nextInt(reducedTickDelay(10)) == 0) {
            this.selectedDirection = Direction.getRandom(var1);
            BlockPos var2 = BlockPos.containing(this.mob.getX(), this.mob.getY() + 0.5, this.mob.getZ()).relative(this.selectedDirection);
            BlockState var3 = this.mob.level().getBlockState(var2);
            if (InfestedBlock.isCompatibleHostBlock(var3)) {
               this.doMerge = true;
               return true;
            }
         }

         this.doMerge = false;
         return super.canUse();
      }

      public SilverfishMergeWithStoneGoal(Silverfish var1) {
         super(var1, 1.0, 10);
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
   }

   static class SilverfishWakeUpFriendsGoal extends Goal {
      private final Silverfish silverfish;
      private int lookForFriends;

      public SilverfishWakeUpFriendsGoal(Silverfish arg0_mc79da10a70aa24f8) {
         this.silverfish = arg0_mc79da10a70aa24f8;
      }

      public void notifyHurt() {
         if (this.lookForFriends == 0) {
            this.lookForFriends = this.adjustedTickDelay(20);
         }
      }

      @Override
      public void tick() {
         this.lookForFriends--;
         if (this.lookForFriends <= 0) {
            Level local1_1_m333bca84589ae117 = this.silverfish.level();
            RandomSource local2_2_m333bca84589ae117 = this.silverfish.getRandom();
            BlockPos local3_3_m333bca84589ae117 = this.silverfish.blockPosition();

            for (int local4_4_m333bca84589ae117 = 0;
               local4_4_m333bca84589ae117 <= 5 && local4_4_m333bca84589ae117 >= -5;
               local4_4_m333bca84589ae117 = (local4_4_m333bca84589ae117 <= 0 ? 1 : 0) - local4_4_m333bca84589ae117
            ) {
               for (int local5_5_m333bca84589ae117 = 0;
                  local5_5_m333bca84589ae117 <= 10 && local5_5_m333bca84589ae117 >= -10;
                  local5_5_m333bca84589ae117 = (local5_5_m333bca84589ae117 <= 0 ? 1 : 0) - local5_5_m333bca84589ae117
               ) {
                  for (int local6_6_m333bca84589ae117 = 0;
                     local6_6_m333bca84589ae117 <= 10 && local6_6_m333bca84589ae117 >= -10;
                     local6_6_m333bca84589ae117 = (local6_6_m333bca84589ae117 <= 0 ? 1 : 0) - local6_6_m333bca84589ae117
                  ) {
                     BlockPos local7_7_m333bca84589ae117 = local3_3_m333bca84589ae117.offset(
                        local5_5_m333bca84589ae117, local4_4_m333bca84589ae117, local6_6_m333bca84589ae117
                     );
                     BlockState local8_8_m333bca84589ae117 = local1_1_m333bca84589ae117.getBlockState(local7_7_m333bca84589ae117);
                     Block local9_9_m333bca84589ae117 = local8_8_m333bca84589ae117.getBlock();
                     if (local9_9_m333bca84589ae117 instanceof InfestedBlock) {
                        if (getServerLevel(local1_1_m333bca84589ae117).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                           local1_1_m333bca84589ae117.destroyBlock(local7_7_m333bca84589ae117, true, this.silverfish);
                        } else {
                           local1_1_m333bca84589ae117.setBlock(
                              local7_7_m333bca84589ae117,
                              ((InfestedBlock)local9_9_m333bca84589ae117)
                                 .hostStateByInfested(local1_1_m333bca84589ae117.getBlockState(local7_7_m333bca84589ae117)),
                              3
                           );
                        }

                        if (local2_2_m333bca84589ae117.nextBoolean()) {
                           return;
                        }
                     }
                  }
               }
            }
         }
      }

      @Override
      public boolean canUse() {
         return this.lookForFriends > 0;
      }
   }
}
