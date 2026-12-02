package net.minecraft.client.renderer;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

@OnlyIn(Dist.CLIENT)
public record PostChainConfig(Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets, List<PostChainConfig.Pass> passes) {
   public static final Codec<PostChainConfig> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(
            Codec.unboundedMap(ResourceLocation.CODEC, PostChainConfig.InternalTarget.CODEC)
               .optionalFieldOf("targets", Map.of())
               .forGetter(PostChainConfig::internalTargets),
            PostChainConfig.Pass.CODEC.listOf().optionalFieldOf("passes", List.of()).forGetter(PostChainConfig::passes)
         )
         .apply(var0, PostChainConfig::new)
   );

   @OnlyIn(Dist.CLIENT)
   public record FixedSizedTarget(int width, int height) implements PostChainConfig.InternalTarget {
      public static final Codec<PostChainConfig.FixedSizedTarget> CODEC = RecordCodecBuilder.create(
         arg0_m82bf07760f410bb1 -> arg0_m82bf07760f410bb1.group(
               ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(PostChainConfig.FixedSizedTarget::width),
               ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(PostChainConfig.FixedSizedTarget::height)
            )
            .apply(arg0_m82bf07760f410bb1, PostChainConfig.FixedSizedTarget::new)
      );
   }

   @OnlyIn(Dist.CLIENT)
   public record FullScreenTarget() implements PostChainConfig.InternalTarget {
      public static final Codec<PostChainConfig.FullScreenTarget> CODEC = Codec.unit(PostChainConfig.FullScreenTarget::new);
   }

   @OnlyIn(Dist.CLIENT)
   public sealed interface Input permits PostChainConfig.TextureInput, PostChainConfig.TargetInput {
      Codec<PostChainConfig.Input> CODEC = Codec.xor(PostChainConfig.TextureInput.CODEC, PostChainConfig.TargetInput.CODEC)
         .xmap(arg0_m3af0fb493d7f59e3 -> arg0_m3af0fb493d7f59e3.map(Function.identity(), Function.identity()), arg0_mc4832232b37e0a8c -> {
            Objects.requireNonNull(arg0_mc4832232b37e0a8c);

            return switch (arg0_mc4832232b37e0a8c) {
               case PostChainConfig.TextureInput local3_4_mc4832232b37e0a8c -> Either.left(local3_4_mc4832232b37e0a8c);
               case PostChainConfig.TargetInput local4_6_mc4832232b37e0a8c -> Either.right(local4_6_mc4832232b37e0a8c);
               default -> throw new MatchException(null, null);
            };
         });

      Set<ResourceLocation> referencedTargets();

      String samplerName();
   }

   @OnlyIn(Dist.CLIENT)
   public sealed interface InternalTarget permits PostChainConfig.FullScreenTarget, PostChainConfig.FixedSizedTarget {
      Codec<PostChainConfig.InternalTarget> CODEC = Codec.either(PostChainConfig.FixedSizedTarget.CODEC, PostChainConfig.FullScreenTarget.CODEC)
         .xmap(arg0_m6791593b653fe363 -> arg0_m6791593b653fe363.map(Function.identity(), Function.identity()), arg0_m44911ad165b70090 -> {
            Objects.requireNonNull(arg0_m44911ad165b70090);

            return switch (arg0_m44911ad165b70090) {
               case PostChainConfig.FixedSizedTarget local3_4_m44911ad165b70090 -> Either.left(local3_4_m44911ad165b70090);
               case PostChainConfig.FullScreenTarget local4_6_m44911ad165b70090 -> Either.right(local4_6_m44911ad165b70090);
               default -> throw new MatchException(null, null);
            };
         });
   }

   @OnlyIn(Dist.CLIENT)
   public record Pass(ResourceLocation programId, List<PostChainConfig.Input> inputs, ResourceLocation outputTarget, List<PostChainConfig.Uniform> uniforms) {
      private static final Codec<List<PostChainConfig.Input>> INPUTS_CODEC = PostChainConfig.Input.CODEC.listOf().validate(var0 -> {
         ObjectArraySet var1 = new ObjectArraySet(var0.size());

         for (PostChainConfig.Input var3 : var0) {
            if (!var1.add(var3.samplerName())) {
               return DataResult.error(() -> "Encountered repeated sampler name: " + var3.samplerName());
            }
         }

         return DataResult.success(var0);
      });
      public static final Codec<PostChainConfig.Pass> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               ResourceLocation.CODEC.fieldOf("program").forGetter(PostChainConfig.Pass::programId),
               INPUTS_CODEC.optionalFieldOf("inputs", List.of()).forGetter(PostChainConfig.Pass::inputs),
               ResourceLocation.CODEC.fieldOf("output").forGetter(PostChainConfig.Pass::outputTarget),
               PostChainConfig.Uniform.CODEC.listOf().optionalFieldOf("uniforms", List.of()).forGetter(PostChainConfig.Pass::uniforms)
            )
            .apply(var0, PostChainConfig.Pass::new)
      );

      public ShaderProgram program() {
         return new ShaderProgram(this.programId, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION, ShaderDefines.EMPTY);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record TargetInput(String samplerName, ResourceLocation targetId, boolean useDepthBuffer, boolean bilinear) implements PostChainConfig.Input {
      public static final Codec<PostChainConfig.TargetInput> CODEC = RecordCodecBuilder.create(
         arg0_m2bc77760693b3fc0 -> arg0_m2bc77760693b3fc0.group(
               Codec.STRING.fieldOf("sampler_name").forGetter(PostChainConfig.TargetInput::samplerName),
               ResourceLocation.CODEC.fieldOf("target").forGetter(PostChainConfig.TargetInput::targetId),
               Codec.BOOL.optionalFieldOf("use_depth_buffer", false).forGetter(PostChainConfig.TargetInput::useDepthBuffer),
               Codec.BOOL.optionalFieldOf("bilinear", false).forGetter(PostChainConfig.TargetInput::bilinear)
            )
            .apply(arg0_m2bc77760693b3fc0, PostChainConfig.TargetInput::new)
      );

      @Override
      public Set<ResourceLocation> referencedTargets() {
         return Set.of(this.targetId);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record TextureInput(String samplerName, ResourceLocation location, int width, int height, boolean bilinear) implements PostChainConfig.Input {
      public static final Codec<PostChainConfig.TextureInput> CODEC = RecordCodecBuilder.create(
         arg0_m6dfb34ac641d4d4c -> arg0_m6dfb34ac641d4d4c.group(
               Codec.STRING.fieldOf("sampler_name").forGetter(PostChainConfig.TextureInput::samplerName),
               ResourceLocation.CODEC.fieldOf("location").forGetter(PostChainConfig.TextureInput::location),
               ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(PostChainConfig.TextureInput::width),
               ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(PostChainConfig.TextureInput::height),
               Codec.BOOL.optionalFieldOf("bilinear", false).forGetter(PostChainConfig.TextureInput::bilinear)
            )
            .apply(arg0_m6dfb34ac641d4d4c, PostChainConfig.TextureInput::new)
      );

      @Override
      public Set<ResourceLocation> referencedTargets() {
         return Set.of();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record Uniform(String name, List<Float> values) {
      public static final Codec<PostChainConfig.Uniform> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               Codec.STRING.fieldOf("name").forGetter(PostChainConfig.Uniform::name),
               Codec.FLOAT.sizeLimitedListOf(4).fieldOf("values").forGetter(PostChainConfig.Uniform::values)
            )
            .apply(var0, PostChainConfig.Uniform::new)
      );
   }
}
