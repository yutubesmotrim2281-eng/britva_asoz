package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

public class TntBlock extends Block {
   public static final MapCodec<TntBlock> CODEC = simpleCodec(TntBlock::new);
   public static final BooleanProperty UNSTABLE = BlockStateProperties.UNSTABLE;

   private static void explode(Level arg0_m2f4454e1a16d3b3d, BlockPos arg1_m2f4454e1a16d3b3d, @Nullable LivingEntity arg2_m2f4454e1a16d3b3d) {
      if (!arg0_m2f4454e1a16d3b3d.isClientSide) {
         PrimedTnt local3_1_m2f4454e1a16d3b3d = new PrimedTnt(
            arg0_m2f4454e1a16d3b3d,
            arg1_m2f4454e1a16d3b3d.getX() + 0.5,
            arg1_m2f4454e1a16d3b3d.getY(),
            arg1_m2f4454e1a16d3b3d.getZ() + 0.5,
            arg2_m2f4454e1a16d3b3d
         );
         arg0_m2f4454e1a16d3b3d.addFreshEntity(local3_1_m2f4454e1a16d3b3d);
         arg0_m2f4454e1a16d3b3d.playSound(
            null,
            local3_1_m2f4454e1a16d3b3d.getX(),
            local3_1_m2f4454e1a16d3b3d.getY(),
            local3_1_m2f4454e1a16d3b3d.getZ(),
            SoundEvents.TNT_PRIMED,
            SoundSource.BLOCKS,
            1.0F,
            1.0F
         );
         arg0_m2f4454e1a16d3b3d.gameEvent(arg2_m2f4454e1a16d3b3d, GameEvent.PRIME_FUSE, arg1_m2f4454e1a16d3b3d);
      }
   }

   @Override
   public MapCodec<TntBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mbb979e6176ff76d5) {
      arg0_mbb979e6176ff76d5.add(UNSTABLE);
   }

   @Override
   protected void onPlace(
      BlockState arg0_mb66d7b5a1ef076ad,
      Level arg1_mb66d7b5a1ef076ad,
      BlockPos arg2_mb66d7b5a1ef076ad,
      BlockState arg3_mb66d7b5a1ef076ad,
      boolean arg4_mb66d7b5a1ef076ad
   ) {
      if (!arg3_mb66d7b5a1ef076ad.is(arg0_mb66d7b5a1ef076ad.getBlock()) && arg1_mb66d7b5a1ef076ad.hasNeighborSignal(arg2_mb66d7b5a1ef076ad)) {
         explode(arg1_mb66d7b5a1ef076ad, arg2_mb66d7b5a1ef076ad);
         arg1_mb66d7b5a1ef076ad.removeBlock(arg2_mb66d7b5a1ef076ad, false);
      }
   }

   @Override
   public void wasExploded(ServerLevel arg0_me36137453d4639a6, BlockPos arg1_me36137453d4639a6, Explosion arg2_me36137453d4639a6) {
      PrimedTnt local4_1_me36137453d4639a6 = new PrimedTnt(
         arg0_me36137453d4639a6,
         arg1_me36137453d4639a6.getX() + 0.5,
         arg1_me36137453d4639a6.getY(),
         arg1_me36137453d4639a6.getZ() + 0.5,
         arg2_me36137453d4639a6.getIndirectSourceEntity()
      );
      int local5_2_me36137453d4639a6 = local4_1_me36137453d4639a6.getFuse();
      local4_1_me36137453d4639a6.setFuse((short)(arg0_me36137453d4639a6.random.nextInt(local5_2_me36137453d4639a6 / 4) + local5_2_me36137453d4639a6 / 8));
      arg0_me36137453d4639a6.addFreshEntity(local4_1_me36137453d4639a6);
   }

   @Override
   public boolean dropFromExplosion(Explosion arg0_md0b1271302fc2edd) {
      return false;
   }

   @Override
   protected void onProjectileHit(
      Level arg0_mc1a696ce809c7315, BlockState arg1_mc1a696ce809c7315, BlockHitResult arg2_mc1a696ce809c7315, Projectile arg3_mc1a696ce809c7315
   ) {
      if (arg0_mc1a696ce809c7315 instanceof ServerLevel local5_1_mc1a696ce809c7315) {
         BlockPos local6_2_mc1a696ce809c7315 = arg2_mc1a696ce809c7315.getBlockPos();
         Entity local7_3_mc1a696ce809c7315 = arg3_mc1a696ce809c7315.getOwner();
         if (arg3_mc1a696ce809c7315.isOnFire() && arg3_mc1a696ce809c7315.mayInteract(local5_1_mc1a696ce809c7315, local6_2_mc1a696ce809c7315)) {
            explode(
               arg0_mc1a696ce809c7315,
               local6_2_mc1a696ce809c7315,
               local7_3_mc1a696ce809c7315 instanceof LivingEntity ? (LivingEntity)local7_3_mc1a696ce809c7315 : null
            );
            arg0_mc1a696ce809c7315.removeBlock(local6_2_mc1a696ce809c7315, false);
         }
      }
   }

   public TntBlock(BlockBehaviour.Properties arg0_m8fbcaeebb47f7623) {
      super(arg0_m8fbcaeebb47f7623);
      this.registerDefaultState(this.defaultBlockState().setValue(UNSTABLE, false));
   }

   public static void explode(Level arg0_mcbc590e11bf0b050, BlockPos arg1_mcbc590e11bf0b050) {
      explode(arg0_mcbc590e11bf0b050, arg1_mcbc590e11bf0b050, null);
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_md894e0883b886e00,
      Level arg1_md894e0883b886e00,
      BlockPos arg2_md894e0883b886e00,
      Block arg3_md894e0883b886e00,
      @Nullable Orientation arg4_md894e0883b886e00,
      boolean arg5_md894e0883b886e00
   ) {
      if (arg1_md894e0883b886e00.hasNeighborSignal(arg2_md894e0883b886e00)) {
         explode(arg1_md894e0883b886e00, arg2_md894e0883b886e00);
         arg1_md894e0883b886e00.removeBlock(arg2_md894e0883b886e00, false);
      }
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m5161bca5bf10207e, BlockPos arg1_m5161bca5bf10207e, BlockState arg2_m5161bca5bf10207e, Player arg3_m5161bca5bf10207e
   ) {
      if (!arg0_m5161bca5bf10207e.isClientSide() && !arg3_m5161bca5bf10207e.isCreative() && arg2_m5161bca5bf10207e.getValue(UNSTABLE)) {
         explode(arg0_m5161bca5bf10207e, arg1_m5161bca5bf10207e);
      }

      return super.playerWillDestroy(arg0_m5161bca5bf10207e, arg1_m5161bca5bf10207e, arg2_m5161bca5bf10207e, arg3_m5161bca5bf10207e);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m35a5306fcb5a1b98,
      BlockState arg1_m35a5306fcb5a1b98,
      Level arg2_m35a5306fcb5a1b98,
      BlockPos arg3_m35a5306fcb5a1b98,
      Player arg4_m35a5306fcb5a1b98,
      InteractionHand arg5_m35a5306fcb5a1b98,
      BlockHitResult arg6_m35a5306fcb5a1b98
   ) {
      if (!arg0_m35a5306fcb5a1b98.is(Items.FLINT_AND_STEEL) && !arg0_m35a5306fcb5a1b98.is(Items.FIRE_CHARGE)) {
         return super.useItemOn(
            arg0_m35a5306fcb5a1b98,
            arg1_m35a5306fcb5a1b98,
            arg2_m35a5306fcb5a1b98,
            arg3_m35a5306fcb5a1b98,
            arg4_m35a5306fcb5a1b98,
            arg5_m35a5306fcb5a1b98,
            arg6_m35a5306fcb5a1b98
         );
      }

      explode(arg2_m35a5306fcb5a1b98, arg3_m35a5306fcb5a1b98, arg4_m35a5306fcb5a1b98);
      arg2_m35a5306fcb5a1b98.setBlock(arg3_m35a5306fcb5a1b98, Blocks.AIR.defaultBlockState(), 11);
      Item local8_2_m35a5306fcb5a1b98 = arg0_m35a5306fcb5a1b98.getItem();
      if (arg0_m35a5306fcb5a1b98.is(Items.FLINT_AND_STEEL)) {
         arg0_m35a5306fcb5a1b98.hurtAndBreak(1, arg4_m35a5306fcb5a1b98, LivingEntity.getSlotForHand(arg5_m35a5306fcb5a1b98));
      } else {
         arg0_m35a5306fcb5a1b98.consume(1, arg4_m35a5306fcb5a1b98);
      }

      arg4_m35a5306fcb5a1b98.awardStat(Stats.ITEM_USED.get(local8_2_m35a5306fcb5a1b98));
      return InteractionResult.SUCCESS;
   }
}
