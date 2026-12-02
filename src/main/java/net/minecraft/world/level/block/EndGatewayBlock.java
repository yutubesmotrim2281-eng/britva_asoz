package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public class EndGatewayBlock extends BaseEntityBlock implements Portal {
   public static final MapCodec<EndGatewayBlock> CODEC = simpleCodec(EndGatewayBlock::new);

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m855446767255f7b8, BlockState arg1_m855446767255f7b8) {
      return new TheEndGatewayBlockEntity(arg0_m855446767255f7b8, arg1_m855446767255f7b8);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m1a7ab436ca1ff18d, BlockState arg1_m1a7ab436ca1ff18d, BlockEntityType<T> arg2_m1a7ab436ca1ff18d
   ) {
      return createTickerHelper(
         arg2_m1a7ab436ca1ff18d,
         BlockEntityType.END_GATEWAY,
         arg0_m1a7ab436ca1ff18d.isClientSide ? TheEndGatewayBlockEntity::beamAnimationTick : TheEndGatewayBlockEntity::portalTick
      );
   }

   @Override
   protected void entityInside(BlockState arg0_mbe7d7b1815113b53, Level arg1_mbe7d7b1815113b53, BlockPos arg2_mbe7d7b1815113b53, Entity arg3_mbe7d7b1815113b53) {
      if (arg3_mbe7d7b1815113b53.canUsePortal(false)
         && !arg1_mbe7d7b1815113b53.isClientSide
         && arg1_mbe7d7b1815113b53.getBlockEntity(arg2_mbe7d7b1815113b53) instanceof TheEndGatewayBlockEntity local5_1_mbe7d7b1815113b53
         && !local5_1_mbe7d7b1815113b53.isCoolingDown()) {
         arg3_mbe7d7b1815113b53.setAsInsidePortal(this, arg2_mbe7d7b1815113b53);
         TheEndGatewayBlockEntity.triggerCooldown(arg1_mbe7d7b1815113b53, arg2_mbe7d7b1815113b53, arg0_mbe7d7b1815113b53, local5_1_mbe7d7b1815113b53);
      }
   }

   @Nullable
   @Override
   public TeleportTransition getPortalDestination(ServerLevel arg0_m8b19a7f52608d306, Entity arg1_m8b19a7f52608d306, BlockPos arg2_m8b19a7f52608d306) {
      if (arg0_m8b19a7f52608d306.getBlockEntity(arg2_m8b19a7f52608d306) instanceof TheEndGatewayBlockEntity local4_1_m8b19a7f52608d306) {
         Vec3 local5_2_m8b19a7f52608d306 = local4_1_m8b19a7f52608d306.getPortalPosition(arg0_m8b19a7f52608d306, arg2_m8b19a7f52608d306);
         if (local5_2_m8b19a7f52608d306 == null) {
            return null;
         } else {
            return arg1_m8b19a7f52608d306 instanceof ThrownEnderpearl
               ? new TeleportTransition(
                  arg0_m8b19a7f52608d306, local5_2_m8b19a7f52608d306, Vec3.ZERO, 0.0F, 0.0F, Set.of(), TeleportTransition.PLACE_PORTAL_TICKET
               )
               : new TeleportTransition(
                  arg0_m8b19a7f52608d306,
                  local5_2_m8b19a7f52608d306,
                  Vec3.ZERO,
                  0.0F,
                  0.0F,
                  Relative.union(Relative.DELTA, Relative.ROTATION),
                  TeleportTransition.PLACE_PORTAL_TICKET
               );
         }
      } else {
         return null;
      }
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m733aecfe9215d978, BlockPos arg1_m733aecfe9215d978, BlockState arg2_m733aecfe9215d978, boolean arg3_m733aecfe9215d978
   ) {
      return ItemStack.EMPTY;
   }

   @Override
   public MapCodec<EndGatewayBlock> codec() {
      return CODEC;
   }

   protected EndGatewayBlock(BlockBehaviour.Properties arg0_maafbcf7e7d36bab8) {
      super(arg0_maafbcf7e7d36bab8);
   }

   @Override
   public void animateTick(
      BlockState arg0_mb038fde29f8bd070, Level arg1_mb038fde29f8bd070, BlockPos arg2_mb038fde29f8bd070, RandomSource arg3_mb038fde29f8bd070
   ) {
      BlockEntity local5_1_mb038fde29f8bd070 = arg1_mb038fde29f8bd070.getBlockEntity(arg2_mb038fde29f8bd070);
      if (local5_1_mb038fde29f8bd070 instanceof TheEndGatewayBlockEntity) {
         int local6_2_mb038fde29f8bd070 = ((TheEndGatewayBlockEntity)local5_1_mb038fde29f8bd070).getParticleAmount();

         for (int local7_3_mb038fde29f8bd070 = 0; local7_3_mb038fde29f8bd070 < local6_2_mb038fde29f8bd070; local7_3_mb038fde29f8bd070++) {
            double local8_4_mb038fde29f8bd070 = arg2_mb038fde29f8bd070.getX() + arg3_mb038fde29f8bd070.nextDouble();
            double local10_5_mb038fde29f8bd070 = arg2_mb038fde29f8bd070.getY() + arg3_mb038fde29f8bd070.nextDouble();
            double local12_6_mb038fde29f8bd070 = arg2_mb038fde29f8bd070.getZ() + arg3_mb038fde29f8bd070.nextDouble();
            double local14_7_mb038fde29f8bd070 = (arg3_mb038fde29f8bd070.nextDouble() - 0.5) * 0.5;
            double local16_8_mb038fde29f8bd070 = (arg3_mb038fde29f8bd070.nextDouble() - 0.5) * 0.5;
            double local18_9_mb038fde29f8bd070 = (arg3_mb038fde29f8bd070.nextDouble() - 0.5) * 0.5;
            int local20_10_mb038fde29f8bd070 = arg3_mb038fde29f8bd070.nextInt(2) * 2 - 1;
            if (arg3_mb038fde29f8bd070.nextBoolean()) {
               local12_6_mb038fde29f8bd070 = arg2_mb038fde29f8bd070.getZ() + 0.5 + 0.25 * local20_10_mb038fde29f8bd070;
               local18_9_mb038fde29f8bd070 = arg3_mb038fde29f8bd070.nextFloat() * 2.0F * local20_10_mb038fde29f8bd070;
            } else {
               local8_4_mb038fde29f8bd070 = arg2_mb038fde29f8bd070.getX() + 0.5 + 0.25 * local20_10_mb038fde29f8bd070;
               local14_7_mb038fde29f8bd070 = arg3_mb038fde29f8bd070.nextFloat() * 2.0F * local20_10_mb038fde29f8bd070;
            }

            arg1_mb038fde29f8bd070.addParticle(
               ParticleTypes.PORTAL,
               local8_4_mb038fde29f8bd070,
               local10_5_mb038fde29f8bd070,
               local12_6_mb038fde29f8bd070,
               local14_7_mb038fde29f8bd070,
               local16_8_mb038fde29f8bd070,
               local18_9_mb038fde29f8bd070
            );
         }
      }
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_md83357b521559e16, Fluid arg1_md83357b521559e16) {
      return false;
   }

   @Override
   protected RenderShape getRenderShape(BlockState arg0_m67a2ef2e012ec81f) {
      return RenderShape.INVISIBLE;
   }
}
