package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BrushItem extends Item {
   public static final int ANIMATION_DURATION = 10;
   private static final int USE_DURATION = 200;

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_mfad799eb1303c01c) {
      return ItemUseAnimation.BRUSH;
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m8a1e2ca36da63696) {
      Player local2_1_m8a1e2ca36da63696 = arg0_m8a1e2ca36da63696.getPlayer();
      if (local2_1_m8a1e2ca36da63696 != null && this.calculateHitResult(local2_1_m8a1e2ca36da63696).getType() == HitResult.Type.BLOCK) {
         local2_1_m8a1e2ca36da63696.startUsingItem(arg0_m8a1e2ca36da63696.getHand());
      }

      return InteractionResult.CONSUME;
   }

   private HitResult calculateHitResult(Player arg0_md4cefedd8b2f4da3) {
      return ProjectileUtil.getHitResultOnViewVector(arg0_md4cefedd8b2f4da3, EntitySelector.CAN_BE_PICKED, arg0_md4cefedd8b2f4da3.blockInteractionRange());
   }

   @Override
   public void onUseTick(Level arg0_m8bb9dd43ff988233, LivingEntity arg1_m8bb9dd43ff988233, ItemStack arg2_m8bb9dd43ff988233, int arg3_m8bb9dd43ff988233) {
      if (arg3_m8bb9dd43ff988233 >= 0 && arg1_m8bb9dd43ff988233 instanceof Player local5_1_m8bb9dd43ff988233) {
         HitResult local6_2_m8bb9dd43ff988233 = this.calculateHitResult(local5_1_m8bb9dd43ff988233);
         if (local6_2_m8bb9dd43ff988233 instanceof BlockHitResult local7_3_m8bb9dd43ff988233 && local6_2_m8bb9dd43ff988233.getType() == HitResult.Type.BLOCK) {
            int local8_4_m8bb9dd43ff988233 = this.getUseDuration(arg2_m8bb9dd43ff988233, arg1_m8bb9dd43ff988233) - arg3_m8bb9dd43ff988233 + 1;
            boolean local9_7_m8bb9dd43ff988233 = local8_4_m8bb9dd43ff988233 % 10 == 5;
            if (local9_7_m8bb9dd43ff988233) {
               BlockPos local10_8_m8bb9dd43ff988233 = local7_3_m8bb9dd43ff988233.getBlockPos();
               BlockState local11_9_m8bb9dd43ff988233 = arg0_m8bb9dd43ff988233.getBlockState(local10_8_m8bb9dd43ff988233);
               HumanoidArm local12_12_m8bb9dd43ff988233 = arg1_m8bb9dd43ff988233.getUsedItemHand() == InteractionHand.MAIN_HAND
                  ? local5_1_m8bb9dd43ff988233.getMainArm()
                  : local5_1_m8bb9dd43ff988233.getMainArm().getOpposite();
               if (local11_9_m8bb9dd43ff988233.shouldSpawnTerrainParticles() && local11_9_m8bb9dd43ff988233.getRenderShape() != RenderShape.INVISIBLE) {
                  this.spawnDustParticles(
                     arg0_m8bb9dd43ff988233,
                     local7_3_m8bb9dd43ff988233,
                     local11_9_m8bb9dd43ff988233,
                     arg1_m8bb9dd43ff988233.getViewVector(0.0F),
                     local12_12_m8bb9dd43ff988233
                  );
               }

               SoundEvent local13_15_m8bb9dd43ff988233;
               if (local11_9_m8bb9dd43ff988233.getBlock() instanceof BrushableBlock local14_14_m8bb9dd43ff988233) {
                  local13_15_m8bb9dd43ff988233 = local14_14_m8bb9dd43ff988233.getBrushSound();
               } else {
                  local13_15_m8bb9dd43ff988233 = SoundEvents.BRUSH_GENERIC;
               }

               arg0_m8bb9dd43ff988233.playSound(local5_1_m8bb9dd43ff988233, local10_8_m8bb9dd43ff988233, local13_15_m8bb9dd43ff988233, SoundSource.BLOCKS);
               if (arg0_m8bb9dd43ff988233 instanceof ServerLevel local14_18_m8bb9dd43ff988233
                  && arg0_m8bb9dd43ff988233.getBlockEntity(local10_8_m8bb9dd43ff988233) instanceof BrushableBlockEntity local15_19_m8bb9dd43ff988233) {
                  boolean local16_20_m8bb9dd43ff988233 = local15_19_m8bb9dd43ff988233.brush(
                     arg0_m8bb9dd43ff988233.getGameTime(),
                     local14_18_m8bb9dd43ff988233,
                     local5_1_m8bb9dd43ff988233,
                     local7_3_m8bb9dd43ff988233.getDirection(),
                     arg2_m8bb9dd43ff988233
                  );
                  if (local16_20_m8bb9dd43ff988233) {
                     EquipmentSlot local17_23_m8bb9dd43ff988233 = arg2_m8bb9dd43ff988233.equals(local5_1_m8bb9dd43ff988233.getItemBySlot(EquipmentSlot.OFFHAND))
                        ? EquipmentSlot.OFFHAND
                        : EquipmentSlot.MAINHAND;
                     arg2_m8bb9dd43ff988233.hurtAndBreak(1, local5_1_m8bb9dd43ff988233, local17_23_m8bb9dd43ff988233);
                  }
               }
            }

            return;
         }

         arg1_m8bb9dd43ff988233.releaseUsingItem();
      } else {
         arg1_m8bb9dd43ff988233.releaseUsingItem();
      }
   }

   private void spawnDustParticles(
      Level arg0_m244720447169662a,
      BlockHitResult arg1_m244720447169662a,
      BlockState arg2_m244720447169662a,
      Vec3 arg3_m244720447169662a,
      HumanoidArm arg4_m244720447169662a
   ) {
      double local6_1_m244720447169662a = 3.0;
      int local8_4_m244720447169662a = arg4_m244720447169662a == HumanoidArm.RIGHT ? 1 : -1;
      int local9_5_m244720447169662a = arg0_m244720447169662a.getRandom().nextInt(7, 12);
      BlockParticleOption local10_6_m244720447169662a = new BlockParticleOption(ParticleTypes.BLOCK, arg2_m244720447169662a);
      Direction local11_7_m244720447169662a = arg1_m244720447169662a.getDirection();
      BrushItem.DustParticlesDelta local12_8_m244720447169662a = BrushItem.DustParticlesDelta.fromDirection(arg3_m244720447169662a, local11_7_m244720447169662a);
      Vec3 local13_9_m244720447169662a = arg1_m244720447169662a.getLocation();

      for (int local14_10_m244720447169662a = 0; local14_10_m244720447169662a < local9_5_m244720447169662a; local14_10_m244720447169662a++) {
         arg0_m244720447169662a.addParticle(
            local10_6_m244720447169662a,
            local13_9_m244720447169662a.x - (local11_7_m244720447169662a == Direction.WEST ? 1.0E-6F : 0.0F),
            local13_9_m244720447169662a.y,
            local13_9_m244720447169662a.z - (local11_7_m244720447169662a == Direction.NORTH ? 1.0E-6F : 0.0F),
            local12_8_m244720447169662a.xd() * local8_4_m244720447169662a * 3.0 * arg0_m244720447169662a.getRandom().nextDouble(),
            0.0,
            local12_8_m244720447169662a.zd() * local8_4_m244720447169662a * 3.0 * arg0_m244720447169662a.getRandom().nextDouble()
         );
      }
   }

   @Override
   public int getUseDuration(ItemStack arg0_mffc5dd90cf26d452, LivingEntity arg1_mffc5dd90cf26d452) {
      return 200;
   }

   public BrushItem(Item.Properties arg0_m8dd38649f717501f) {
      super(arg0_m8dd38649f717501f);
   }

   record DustParticlesDelta(double xd, double yd, double zd) {
      private static final double ALONG_SIDE_DELTA = 1.0;
      private static final double OUT_FROM_SIDE_DELTA = 0.1;

      public static BrushItem.DustParticlesDelta fromDirection(Vec3 arg0_m713dbf8b883fe5c3, Direction arg1_m713dbf8b883fe5c3) {
         double local2_1_m713dbf8b883fe5c3 = 0.0;

         return switch (arg1_m713dbf8b883fe5c3) {
            case DOWN, UP -> new BrushItem.DustParticlesDelta(arg0_m713dbf8b883fe5c3.z(), 0.0, -arg0_m713dbf8b883fe5c3.x());
            case NORTH -> new BrushItem.DustParticlesDelta(1.0, 0.0, -0.1);
            case SOUTH -> new BrushItem.DustParticlesDelta(-1.0, 0.0, 0.1);
            case WEST -> new BrushItem.DustParticlesDelta(-0.1, 0.0, -1.0);
            case EAST -> new BrushItem.DustParticlesDelta(0.1, 0.0, 1.0);
         };
      }
   }
}
