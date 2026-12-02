package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WitherRoseBlock extends FlowerBlock {
   public static final MapCodec<WitherRoseBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mbd6df632e1e12141 -> arg0_mbd6df632e1e12141.group(EFFECTS_FIELD.forGetter(FlowerBlock::getSuspiciousEffects), propertiesCodec())
         .apply(arg0_mbd6df632e1e12141, WitherRoseBlock::new)
   );

   public WitherRoseBlock(SuspiciousStewEffects arg0_m8e351a7b61f2d8aa, BlockBehaviour.Properties arg1_m8e351a7b61f2d8aa) {
      super(arg0_m8e351a7b61f2d8aa, arg1_m8e351a7b61f2d8aa);
   }

   public WitherRoseBlock(Holder<MobEffect> arg0_m709a0c46c69b8ec4, float arg1_m709a0c46c69b8ec4, BlockBehaviour.Properties arg2_m709a0c46c69b8ec4) {
      this(makeEffectList(arg0_m709a0c46c69b8ec4, arg1_m709a0c46c69b8ec4), arg2_m709a0c46c69b8ec4);
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_m7ed69a564f7c23f8, BlockGetter arg1_m7ed69a564f7c23f8, BlockPos arg2_m7ed69a564f7c23f8) {
      return super.mayPlaceOn(arg0_m7ed69a564f7c23f8, arg1_m7ed69a564f7c23f8, arg2_m7ed69a564f7c23f8)
         || arg0_m7ed69a564f7c23f8.is(Blocks.NETHERRACK)
         || arg0_m7ed69a564f7c23f8.is(Blocks.SOUL_SAND)
         || arg0_m7ed69a564f7c23f8.is(Blocks.SOUL_SOIL);
   }

   @Override
   public MapCodec<WitherRoseBlock> codec() {
      return CODEC;
   }

   @Override
   public void animateTick(
      BlockState arg0_mcba95d362b03985d, Level arg1_mcba95d362b03985d, BlockPos arg2_mcba95d362b03985d, RandomSource arg3_mcba95d362b03985d
   ) {
      VoxelShape local5_1_mcba95d362b03985d = this.getShape(arg0_mcba95d362b03985d, arg1_mcba95d362b03985d, arg2_mcba95d362b03985d, CollisionContext.empty());
      Vec3 local6_2_mcba95d362b03985d = local5_1_mcba95d362b03985d.bounds().getCenter();
      double local7_3_mcba95d362b03985d = arg2_mcba95d362b03985d.getX() + local6_2_mcba95d362b03985d.x;
      double local9_4_mcba95d362b03985d = arg2_mcba95d362b03985d.getZ() + local6_2_mcba95d362b03985d.z;

      for (int local11_5_mcba95d362b03985d = 0; local11_5_mcba95d362b03985d < 3; local11_5_mcba95d362b03985d++) {
         if (arg3_mcba95d362b03985d.nextBoolean()) {
            arg1_mcba95d362b03985d.addParticle(
               ParticleTypes.SMOKE,
               local7_3_mcba95d362b03985d + arg3_mcba95d362b03985d.nextDouble() / 5.0,
               arg2_mcba95d362b03985d.getY() + (0.5 - arg3_mcba95d362b03985d.nextDouble()),
               local9_4_mcba95d362b03985d + arg3_mcba95d362b03985d.nextDouble() / 5.0,
               0.0,
               0.0,
               0.0
            );
         }
      }
   }

   @Override
   protected void entityInside(BlockState arg0_m88f3d6a83862c32d, Level arg1_m88f3d6a83862c32d, BlockPos arg2_m88f3d6a83862c32d, Entity arg3_m88f3d6a83862c32d) {
      if (arg1_m88f3d6a83862c32d instanceof ServerLevel local5_1_m88f3d6a83862c32d
         && arg1_m88f3d6a83862c32d.getDifficulty() != Difficulty.PEACEFUL
         && arg3_m88f3d6a83862c32d instanceof LivingEntity local6_2_m88f3d6a83862c32d
         && !local6_2_m88f3d6a83862c32d.isInvulnerableTo(local5_1_m88f3d6a83862c32d, arg1_m88f3d6a83862c32d.damageSources().wither())) {
         local6_2_m88f3d6a83862c32d.addEffect(this.getBeeInteractionEffect());
      }
   }

   @Override
   public MobEffectInstance getBeeInteractionEffect() {
      return new MobEffectInstance(MobEffects.WITHER, 40);
   }
}
