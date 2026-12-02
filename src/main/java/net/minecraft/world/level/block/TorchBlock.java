package net.minecraft.world.level.block;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class TorchBlock extends BaseTorchBlock {
   protected static final MapCodec<SimpleParticleType> PARTICLE_OPTIONS_FIELD = BuiltInRegistries.PARTICLE_TYPE
      .byNameCodec()
      .comapFlatMap(
         arg0_m30731b4127065ce8 -> arg0_m30731b4127065ce8 instanceof SimpleParticleType local1_1_m30731b4127065ce8
            ? DataResult.success(local1_1_m30731b4127065ce8)
            : DataResult.error(() -> "Not a SimpleParticleType: " + arg0_m30731b4127065ce8),
         arg0_m5c69a30d76724bf8 -> (ParticleType<?>)arg0_m5c69a30d76724bf8
      )
      .fieldOf("particle_options");
   public static final MapCodec<TorchBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md080dbae96d281d8 -> arg0_md080dbae96d281d8.group(
            PARTICLE_OPTIONS_FIELD.forGetter(arg0_mc161e7588c9ab80c -> arg0_mc161e7588c9ab80c.flameParticle), propertiesCodec()
         )
         .apply(arg0_md080dbae96d281d8, TorchBlock::new)
   );
   protected final SimpleParticleType flameParticle;

   @Override
   public MapCodec<? extends TorchBlock> codec() {
      return CODEC;
   }

   @Override
   public void animateTick(
      BlockState arg0_m68da5df809febb65, Level arg1_m68da5df809febb65, BlockPos arg2_m68da5df809febb65, RandomSource arg3_m68da5df809febb65
   ) {
      double local5_1_m68da5df809febb65 = arg2_m68da5df809febb65.getX() + 0.5;
      double local7_2_m68da5df809febb65 = arg2_m68da5df809febb65.getY() + 0.7;
      double local9_3_m68da5df809febb65 = arg2_m68da5df809febb65.getZ() + 0.5;
      arg1_m68da5df809febb65.addParticle(ParticleTypes.SMOKE, local5_1_m68da5df809febb65, local7_2_m68da5df809febb65, local9_3_m68da5df809febb65, 0.0, 0.0, 0.0);
      arg1_m68da5df809febb65.addParticle(this.flameParticle, local5_1_m68da5df809febb65, local7_2_m68da5df809febb65, local9_3_m68da5df809febb65, 0.0, 0.0, 0.0);
   }

   protected TorchBlock(SimpleParticleType arg0_m41d9728b0e74acaf, BlockBehaviour.Properties arg1_m41d9728b0e74acaf) {
      super(arg1_m41d9728b0e74acaf);
      this.flameParticle = arg0_m41d9728b0e74acaf;
   }
}
