package net.minecraft.client.renderer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ShaderProgramConfig(
   ResourceLocation vertex,
   ResourceLocation fragment,
   List<ShaderProgramConfig.Sampler> samplers,
   List<ShaderProgramConfig.Uniform> uniforms,
   ShaderDefines defines
) {
   public static final Codec<ShaderProgramConfig> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
            ResourceLocation.CODEC.fieldOf("vertex").forGetter(ShaderProgramConfig::vertex),
            ResourceLocation.CODEC.fieldOf("fragment").forGetter(ShaderProgramConfig::fragment),
            ShaderProgramConfig.Sampler.CODEC.listOf().optionalFieldOf("samplers", List.of()).forGetter(ShaderProgramConfig::samplers),
            ShaderProgramConfig.Uniform.CODEC.listOf().optionalFieldOf("uniforms", List.of()).forGetter(ShaderProgramConfig::uniforms),
            ShaderDefines.CODEC.optionalFieldOf("defines", ShaderDefines.EMPTY).forGetter(ShaderProgramConfig::defines)
         )
         .apply(var0, ShaderProgramConfig::new)
   );

   @OnlyIn(Dist.CLIENT)
   public record Sampler(String name) {
      public static final Codec<ShaderProgramConfig.Sampler> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(Codec.STRING.fieldOf("name").forGetter(ShaderProgramConfig.Sampler::name)).apply(var0, ShaderProgramConfig.Sampler::new)
      );
   }

   @OnlyIn(Dist.CLIENT)
   public record Uniform(String name, String type, int count, List<Float> values) {
      public static final Codec<ShaderProgramConfig.Uniform> CODEC = RecordCodecBuilder.<ShaderProgramConfig.Uniform>create(
            arg0_m5b94964a13e01086 -> arg0_m5b94964a13e01086.group(
                  Codec.STRING.fieldOf("name").forGetter(ShaderProgramConfig.Uniform::name),
                  Codec.STRING.fieldOf("type").forGetter(ShaderProgramConfig.Uniform::type),
                  Codec.INT.fieldOf("count").forGetter(ShaderProgramConfig.Uniform::count),
                  Codec.FLOAT.listOf().fieldOf("values").forGetter(ShaderProgramConfig.Uniform::values)
               )
               .apply(arg0_m5b94964a13e01086, ShaderProgramConfig.Uniform::new)
         )
         .validate(ShaderProgramConfig.Uniform::validate);

      private static DataResult<ShaderProgramConfig.Uniform> validate(ShaderProgramConfig.Uniform arg0_m523b89613eca6021) {
         int local1_1_m523b89613eca6021 = arg0_m523b89613eca6021.count;
         int local2_2_m523b89613eca6021 = arg0_m523b89613eca6021.values.size();
         return local2_2_m523b89613eca6021 != local1_1_m523b89613eca6021 && local2_2_m523b89613eca6021 > 1
            ? DataResult.error(
               () -> "Invalid amount of uniform values specified (expected " + local1_1_m523b89613eca6021 + ", found " + local2_2_m523b89613eca6021 + ")"
            )
            : DataResult.success(arg0_m523b89613eca6021);
      }
   }
}
