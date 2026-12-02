package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public interface DensityFunction {
   Codec<DensityFunction> DIRECT_CODEC = DensityFunctions.DIRECT_CODEC;
   Codec<Holder<DensityFunction>> CODEC = RegistryFileCodec.create(Registries.DENSITY_FUNCTION, DIRECT_CODEC);
   Codec<DensityFunction> HOLDER_HELPER_CODEC = CODEC.xmap(
      DensityFunctions.HolderHolder::new,
      arg0_m6cfd3845e833a180 -> arg0_m6cfd3845e833a180 instanceof DensityFunctions.HolderHolder local1_1_m6cfd3845e833a180
         ? local1_1_m6cfd3845e833a180.function()
         : new Holder.Direct<>(arg0_m6cfd3845e833a180)
   );

   DensityFunction mapAll(DensityFunction.Visitor var1);

   default DensityFunction abs() {
      return DensityFunctions.map(this, DensityFunctions.Mapped.Type.ABS);
   }

   default DensityFunction quarterNegative() {
      return DensityFunctions.map(this, DensityFunctions.Mapped.Type.QUARTER_NEGATIVE);
   }

   default DensityFunction cube() {
      return DensityFunctions.map(this, DensityFunctions.Mapped.Type.CUBE);
   }

   KeyDispatchDataCodec<? extends DensityFunction> codec();

   default DensityFunction halfNegative() {
      return DensityFunctions.map(this, DensityFunctions.Mapped.Type.HALF_NEGATIVE);
   }

   default DensityFunction square() {
      return DensityFunctions.map(this, DensityFunctions.Mapped.Type.SQUARE);
   }

   double maxValue();

   default DensityFunction clamp(double arg0_m8b228d7e8ed0d07c, double arg1_m8b228d7e8ed0d07c) {
      return new DensityFunctions.Clamp(this, arg0_m8b228d7e8ed0d07c, arg1_m8b228d7e8ed0d07c);
   }

   double minValue();

   void fillArray(double[] var1, DensityFunction.ContextProvider var2);

   double compute(DensityFunction.FunctionContext var1);

   default DensityFunction squeeze() {
      return DensityFunctions.map(this, DensityFunctions.Mapped.Type.SQUEEZE);
   }

   interface ContextProvider {
      void fillAllDirectly(double[] var1, DensityFunction var2);

      DensityFunction.FunctionContext forIndex(int var1);
   }

   interface FunctionContext {
      int blockY();

      int blockZ();

      int blockX();

      default Blender getBlender() {
         return Blender.empty();
      }
   }

   record NoiseHolder(Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise noise) {
      public static final Codec<DensityFunction.NoiseHolder> CODEC = NormalNoise.NoiseParameters.CODEC
         .xmap(
            arg0_md50a4165afdfa462 -> new DensityFunction.NoiseHolder((Holder<NormalNoise.NoiseParameters>)arg0_md50a4165afdfa462, null),
            DensityFunction.NoiseHolder::noiseData
         );

      public NoiseHolder(Holder<NormalNoise.NoiseParameters> arg0_ma77c48cf55c5c16d) {
         this(arg0_ma77c48cf55c5c16d, null);
      }

      public double maxValue() {
         return this.noise == null ? 2.0 : this.noise.maxValue();
      }

      public double getValue(double arg0_mb622b20263610670, double arg1_mb622b20263610670, double arg2_mb622b20263610670) {
         return this.noise == null ? 0.0 : this.noise.getValue(arg0_mb622b20263610670, arg1_mb622b20263610670, arg2_mb622b20263610670);
      }
   }

   interface SimpleFunction extends DensityFunction {
      @Override
      default void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         var2.fillAllDirectly(var1, this);
      }

      @Override
      default DensityFunction mapAll(DensityFunction.Visitor var1) {
         return var1.apply(this);
      }
   }

   record SinglePointContext(int blockX, int blockY, int blockZ) implements DensityFunction.FunctionContext {
   }

   interface Visitor {
      DensityFunction apply(DensityFunction var1);

      default DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder var1) {
         return var1;
      }
   }
}
