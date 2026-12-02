package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ParticleLeavesBlock extends LeavesBlock {
   public static final MapCodec<ParticleLeavesBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m4ea1cf15e75d991f -> arg0_m4ea1cf15e75d991f.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("chance").forGetter(arg0_m7826680c73326d83 -> arg0_m7826680c73326d83.chance),
            ParticleTypes.CODEC.fieldOf("particle").forGetter(arg0_m366757f44a0d653e -> arg0_m366757f44a0d653e.particle),
            propertiesCodec()
         )
         .apply(arg0_m4ea1cf15e75d991f, ParticleLeavesBlock::new)
   );
   private final ParticleOptions particle;
   private final int chance;

   @Override
   public void animateTick(
      BlockState arg0_m55d9f5f55e87e794, Level arg1_m55d9f5f55e87e794, BlockPos arg2_m55d9f5f55e87e794, RandomSource arg3_m55d9f5f55e87e794
   ) {
      super.animateTick(arg0_m55d9f5f55e87e794, arg1_m55d9f5f55e87e794, arg2_m55d9f5f55e87e794, arg3_m55d9f5f55e87e794);
      if (arg3_m55d9f5f55e87e794.nextInt(this.chance) == 0) {
         BlockPos local5_1_m55d9f5f55e87e794 = arg2_m55d9f5f55e87e794.below();
         BlockState local6_2_m55d9f5f55e87e794 = arg1_m55d9f5f55e87e794.getBlockState(local5_1_m55d9f5f55e87e794);
         if (!isFaceFull(local6_2_m55d9f5f55e87e794.getCollisionShape(arg1_m55d9f5f55e87e794, local5_1_m55d9f5f55e87e794), Direction.UP)) {
            ParticleUtils.spawnParticleBelow(arg1_m55d9f5f55e87e794, arg2_m55d9f5f55e87e794, arg3_m55d9f5f55e87e794, this.particle);
         }
      }
   }

   public ParticleLeavesBlock(int arg0_m2714f5f5b4e9fe72, ParticleOptions arg1_m2714f5f5b4e9fe72, BlockBehaviour.Properties arg2_m2714f5f5b4e9fe72) {
      super(arg2_m2714f5f5b4e9fe72);
      this.chance = arg0_m2714f5f5b4e9fe72;
      this.particle = arg1_m2714f5f5b4e9fe72;
   }

   @Override
   public MapCodec<ParticleLeavesBlock> codec() {
      return CODEC;
   }
}
