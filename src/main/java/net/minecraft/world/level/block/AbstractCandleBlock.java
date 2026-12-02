package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractCandleBlock extends Block {
   public static final int LIGHT_PER_CANDLE = 3;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;

   protected abstract Iterable<Vec3> getParticleOffsets(BlockState var1);

   public static boolean isLit(BlockState arg0_mf63f5acd5a11662e) {
      return arg0_mf63f5acd5a11662e.hasProperty(LIT)
         && (arg0_mf63f5acd5a11662e.is(BlockTags.CANDLES) || arg0_mf63f5acd5a11662e.is(BlockTags.CANDLE_CAKES))
         && arg0_mf63f5acd5a11662e.getValue(LIT);
   }

   private static void addParticlesAndSound(Level arg0_ma27e5d5ad8d45476, Vec3 arg1_ma27e5d5ad8d45476, RandomSource arg2_ma27e5d5ad8d45476) {
      float local3_1_ma27e5d5ad8d45476 = arg2_ma27e5d5ad8d45476.nextFloat();
      if (local3_1_ma27e5d5ad8d45476 < 0.3F) {
         arg0_ma27e5d5ad8d45476.addParticle(ParticleTypes.SMOKE, arg1_ma27e5d5ad8d45476.x, arg1_ma27e5d5ad8d45476.y, arg1_ma27e5d5ad8d45476.z, 0.0, 0.0, 0.0);
         if (local3_1_ma27e5d5ad8d45476 < 0.17F) {
            arg0_ma27e5d5ad8d45476.playLocalSound(
               arg1_ma27e5d5ad8d45476.x + 0.5,
               arg1_ma27e5d5ad8d45476.y + 0.5,
               arg1_ma27e5d5ad8d45476.z + 0.5,
               SoundEvents.CANDLE_AMBIENT,
               SoundSource.BLOCKS,
               1.0F + arg2_ma27e5d5ad8d45476.nextFloat(),
               arg2_ma27e5d5ad8d45476.nextFloat() * 0.7F + 0.3F,
               false
            );
         }
      }

      arg0_ma27e5d5ad8d45476.addParticle(ParticleTypes.SMALL_FLAME, arg1_ma27e5d5ad8d45476.x, arg1_ma27e5d5ad8d45476.y, arg1_ma27e5d5ad8d45476.z, 0.0, 0.0, 0.0);
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m50a17a4855f08eea,
      ServerLevel arg1_m50a17a4855f08eea,
      BlockPos arg2_m50a17a4855f08eea,
      Explosion arg3_m50a17a4855f08eea,
      BiConsumer<ItemStack, BlockPos> arg4_m50a17a4855f08eea
   ) {
      if (arg3_m50a17a4855f08eea.canTriggerBlocks() && arg0_m50a17a4855f08eea.getValue(LIT)) {
         extinguish(null, arg0_m50a17a4855f08eea, arg1_m50a17a4855f08eea, arg2_m50a17a4855f08eea);
      }

      super.onExplosionHit(arg0_m50a17a4855f08eea, arg1_m50a17a4855f08eea, arg2_m50a17a4855f08eea, arg3_m50a17a4855f08eea, arg4_m50a17a4855f08eea);
   }

   protected boolean canBeLit(BlockState arg0_md56af6f568f7f8ed) {
      return !arg0_md56af6f568f7f8ed.getValue(LIT);
   }

   @Override
   protected void onProjectileHit(
      Level arg0_m543acdc79f9848f3, BlockState arg1_m543acdc79f9848f3, BlockHitResult arg2_m543acdc79f9848f3, Projectile arg3_m543acdc79f9848f3
   ) {
      if (!arg0_m543acdc79f9848f3.isClientSide && arg3_m543acdc79f9848f3.isOnFire() && this.canBeLit(arg1_m543acdc79f9848f3)) {
         setLit(arg0_m543acdc79f9848f3, arg1_m543acdc79f9848f3, arg2_m543acdc79f9848f3.getBlockPos(), true);
      }
   }

   @Override
   protected abstract MapCodec<? extends AbstractCandleBlock> codec();

   private static void setLit(
      LevelAccessor arg0_m722b7474495338cf, BlockState arg1_m722b7474495338cf, BlockPos arg2_m722b7474495338cf, boolean arg3_m722b7474495338cf
   ) {
      arg0_m722b7474495338cf.setBlock(arg2_m722b7474495338cf, arg1_m722b7474495338cf.setValue(LIT, arg3_m722b7474495338cf), 11);
   }

   protected AbstractCandleBlock(BlockBehaviour.Properties arg0_mbcbfb8517816f64c) {
      super(arg0_mbcbfb8517816f64c);
   }

   public static void extinguish(
      @Nullable Player arg0_mbfa464936f794060, BlockState arg1_mbfa464936f794060, LevelAccessor arg2_mbfa464936f794060, BlockPos arg3_mbfa464936f794060
   ) {
      setLit(arg2_mbfa464936f794060, arg1_mbfa464936f794060, arg3_mbfa464936f794060, false);
      if (arg1_mbfa464936f794060.getBlock() instanceof AbstractCandleBlock) {
         ((AbstractCandleBlock)arg1_mbfa464936f794060.getBlock())
            .getParticleOffsets(arg1_mbfa464936f794060)
            .forEach(
               arg2_me005bfd1ac9060d9 -> arg2_mbfa464936f794060.addParticle(
                  ParticleTypes.SMOKE,
                  arg3_mbfa464936f794060.getX() + arg2_me005bfd1ac9060d9.x(),
                  arg3_mbfa464936f794060.getY() + arg2_me005bfd1ac9060d9.y(),
                  arg3_mbfa464936f794060.getZ() + arg2_me005bfd1ac9060d9.z(),
                  0.0,
                  0.1F,
                  0.0
               )
            );
      }

      arg2_mbfa464936f794060.playSound(null, arg3_mbfa464936f794060, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
      arg2_mbfa464936f794060.gameEvent(arg0_mbfa464936f794060, GameEvent.BLOCK_CHANGE, arg3_mbfa464936f794060);
   }

   @Override
   public void animateTick(
      BlockState arg0_ma9a1ae6c00aa12ef, Level arg1_ma9a1ae6c00aa12ef, BlockPos arg2_ma9a1ae6c00aa12ef, RandomSource arg3_ma9a1ae6c00aa12ef
   ) {
      if (arg0_ma9a1ae6c00aa12ef.getValue(LIT)) {
         this.getParticleOffsets(arg0_ma9a1ae6c00aa12ef)
            .forEach(
               arg3_me10abd02c22b4d8a -> addParticlesAndSound(
                  arg1_ma9a1ae6c00aa12ef,
                  arg3_me10abd02c22b4d8a.add(arg2_ma9a1ae6c00aa12ef.getX(), arg2_ma9a1ae6c00aa12ef.getY(), arg2_ma9a1ae6c00aa12ef.getZ()),
                  arg3_ma9a1ae6c00aa12ef
               )
            );
      }
   }
}
