package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;

@OnlyIn(Dist.CLIENT)
public class PostChain {
   public static final ResourceLocation MAIN_TARGET_ID = ResourceLocation.withDefaultNamespace("main");
   private final List<PostPass> passes;
   private final Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets;
   private final Set<ResourceLocation> externalTargets;

   private PostChain(
      List<PostPass> arg0_m86980dab435cb22a,
      Map<ResourceLocation, PostChainConfig.InternalTarget> arg1_m86980dab435cb22a,
      Set<ResourceLocation> arg2_m86980dab435cb22a
   ) {
      this.passes = arg0_m86980dab435cb22a;
      this.internalTargets = arg1_m86980dab435cb22a;
      this.externalTargets = arg2_m86980dab435cb22a;
   }

   public static PostChain load(
      PostChainConfig arg0_mec68c2b1e4bc8c90,
      TextureManager arg1_mec68c2b1e4bc8c90,
      ShaderManager arg2_mec68c2b1e4bc8c90,
      Set<ResourceLocation> arg3_mec68c2b1e4bc8c90
   ) throws ShaderManager.CompilationException {
      Stream<ResourceLocation> local4_1_mec68c2b1e4bc8c90 = arg0_mec68c2b1e4bc8c90.passes()
         .stream()
         .flatMap(arg0_m69edc3ef43be8203 -> arg0_m69edc3ef43be8203.inputs().stream())
         .flatMap(arg0_m942094314983f8c5 -> arg0_m942094314983f8c5.referencedTargets().stream());
      Set<ResourceLocation> local5_2_mec68c2b1e4bc8c90 = local4_1_mec68c2b1e4bc8c90.filter(
            arg1_m92f9bed3f9742899 -> !arg0_mec68c2b1e4bc8c90.internalTargets().containsKey(arg1_m92f9bed3f9742899)
         )
         .collect(Collectors.toSet());
      Set<ResourceLocation> local6_3_mec68c2b1e4bc8c90 = Sets.difference(local5_2_mec68c2b1e4bc8c90, arg3_mec68c2b1e4bc8c90);
      if (!local6_3_mec68c2b1e4bc8c90.isEmpty()) {
         throw new ShaderManager.CompilationException("Referenced external targets are not available in this context: " + local6_3_mec68c2b1e4bc8c90);
      }

      Builder<PostPass> local7_5_mec68c2b1e4bc8c90 = ImmutableList.builder();

      for (PostChainConfig.Pass local9_7_mec68c2b1e4bc8c90 : arg0_mec68c2b1e4bc8c90.passes()) {
         local7_5_mec68c2b1e4bc8c90.add(createPass(arg1_mec68c2b1e4bc8c90, arg2_mec68c2b1e4bc8c90, local9_7_mec68c2b1e4bc8c90));
      }

      return new PostChain(local7_5_mec68c2b1e4bc8c90.build(), arg0_mec68c2b1e4bc8c90.internalTargets(), local5_2_mec68c2b1e4bc8c90);
   }

   private static PostPass createPass(TextureManager arg0_m46369d9141914a4f, ShaderManager arg1_m46369d9141914a4f, PostChainConfig.Pass arg2_m46369d9141914a4f) throws ShaderManager.CompilationException {
      CompiledShaderProgram local3_1_m46369d9141914a4f = arg1_m46369d9141914a4f.getProgramForLoading(arg2_m46369d9141914a4f.program());

      for (PostChainConfig.Uniform local5_3_m46369d9141914a4f : arg2_m46369d9141914a4f.uniforms()) {
         String local6_4_m46369d9141914a4f = local5_3_m46369d9141914a4f.name();
         if (local3_1_m46369d9141914a4f.getUniform(local6_4_m46369d9141914a4f) == null) {
            throw new ShaderManager.CompilationException(
               "Uniform '" + local6_4_m46369d9141914a4f + "' does not exist for " + arg2_m46369d9141914a4f.programId()
            );
         }
      }

      String local4_7_m46369d9141914a4f = arg2_m46369d9141914a4f.programId().toString();
      PostPass local5_8_m46369d9141914a4f = new PostPass(
         local4_7_m46369d9141914a4f, local3_1_m46369d9141914a4f, arg2_m46369d9141914a4f.outputTarget(), arg2_m46369d9141914a4f.uniforms()
      );

      for (PostChainConfig.Input local7_10_m46369d9141914a4f : arg2_m46369d9141914a4f.inputs()) {
         switch (local7_10_m46369d9141914a4f) {
            case PostChainConfig.TextureInput local10_13_m46369d9141914a4f:
               try {
                  String local11_14_m46369d9141914a4f = local10_13_m46369d9141914a4f.samplerName();
                  ResourceLocation local12_15_m46369d9141914a4f = local10_13_m46369d9141914a4f.location();
                  int local13_16_m46369d9141914a4f = local10_13_m46369d9141914a4f.width();
                  int local14_17_m46369d9141914a4f = local10_13_m46369d9141914a4f.height();
                  boolean local15_18_m46369d9141914a4f = local10_13_m46369d9141914a4f.bilinear();
                  AbstractTexture local16_19_m46369d9141914a4f = arg0_m46369d9141914a4f.getTexture(
                     local12_15_m46369d9141914a4f.withPath(arg0_maafe961db38ef136 -> "textures/effect/" + arg0_maafe961db38ef136 + ".png")
                  );
                  local16_19_m46369d9141914a4f.setFilter(local15_18_m46369d9141914a4f, false);
                  local5_8_m46369d9141914a4f.addInput(
                     new PostPass.TextureInput(
                        local11_14_m46369d9141914a4f, local16_19_m46369d9141914a4f, local13_16_m46369d9141914a4f, local14_17_m46369d9141914a4f
                     )
                  );
                  break;
               } catch (Throwable local11_22_m46369d9141914a4f) {
                  throw new MatchException(local11_22_m46369d9141914a4f.toString(), local11_22_m46369d9141914a4f);
               }
            case PostChainConfig.TargetInput local11_24_m46369d9141914a4f:
               try {
                  String local12_25_m46369d9141914a4f = local11_24_m46369d9141914a4f.samplerName();
                  ResourceLocation local13_26_m46369d9141914a4f = local11_24_m46369d9141914a4f.targetId();
                  boolean local14_27_m46369d9141914a4f = local11_24_m46369d9141914a4f.useDepthBuffer();
                  boolean local15_28_m46369d9141914a4f = local11_24_m46369d9141914a4f.bilinear();
                  local5_8_m46369d9141914a4f.addInput(
                     new PostPass.TargetInput(
                        local12_25_m46369d9141914a4f, local13_26_m46369d9141914a4f, local14_27_m46369d9141914a4f, local15_28_m46369d9141914a4f
                     )
                  );
                  break;
               } catch (Throwable local12_31_m46369d9141914a4f) {
                  throw new MatchException(local12_31_m46369d9141914a4f.toString(), local12_31_m46369d9141914a4f);
               }
            default:
               throw new MatchException(null, null);
         }
      }

      return local5_8_m46369d9141914a4f;
   }

   @Deprecated
   public void process(RenderTarget arg0_m46234be0ead25404, GraphicsResourceAllocator arg1_m46234be0ead25404) {
      FrameGraphBuilder local3_1_m46234be0ead25404 = new FrameGraphBuilder();
      PostChain.TargetBundle local4_2_m46234be0ead25404 = PostChain.TargetBundle.of(
         MAIN_TARGET_ID, local3_1_m46234be0ead25404.importExternal("main", arg0_m46234be0ead25404)
      );
      this.addToFrame(local3_1_m46234be0ead25404, arg0_m46234be0ead25404.width, arg0_m46234be0ead25404.height, local4_2_m46234be0ead25404);
      local3_1_m46234be0ead25404.execute(arg1_m46234be0ead25404);
   }

   public void setUniform(String arg0_m92c528a3258934f2, float arg1_m92c528a3258934f2) {
      for (PostPass local4_2_m92c528a3258934f2 : this.passes) {
         local4_2_m92c528a3258934f2.getShader().safeGetUniform(arg0_m92c528a3258934f2).set(arg1_m92c528a3258934f2);
      }
   }

   public void addToFrame(
      FrameGraphBuilder arg0_m1ab5fa7a2d7b7826, int arg1_m1ab5fa7a2d7b7826, int arg2_m1ab5fa7a2d7b7826, PostChain.TargetBundle arg3_m1ab5fa7a2d7b7826
   ) {
      Matrix4f local5_1_m1ab5fa7a2d7b7826 = new Matrix4f().setOrtho(0.0F, arg1_m1ab5fa7a2d7b7826, 0.0F, arg2_m1ab5fa7a2d7b7826, 0.1F, 1000.0F);
      Map<ResourceLocation, ResourceHandle<RenderTarget>> local6_2_m1ab5fa7a2d7b7826 = new HashMap<>(this.internalTargets.size() + this.externalTargets.size());

      for (ResourceLocation local8_4_m1ab5fa7a2d7b7826 : this.externalTargets) {
         local6_2_m1ab5fa7a2d7b7826.put(local8_4_m1ab5fa7a2d7b7826, arg3_m1ab5fa7a2d7b7826.getOrThrow(local8_4_m1ab5fa7a2d7b7826));
      }

      for (Entry<ResourceLocation, PostChainConfig.InternalTarget> local8_8_m1ab5fa7a2d7b7826 : this.internalTargets.entrySet()) {
         ResourceLocation local9_9_m1ab5fa7a2d7b7826 = local8_8_m1ab5fa7a2d7b7826.getKey();
         Objects.requireNonNull(local8_8_m1ab5fa7a2d7b7826.getValue());

         com.mojang.blaze3d.resource.RenderTargetDescriptor local10_17_m1ab5fa7a2d7b7826 = switch ((PostChainConfig.InternalTarget)local8_8_m1ab5fa7a2d7b7826.getValue()) {
            case PostChainConfig.FixedSizedTarget local13_12_m1ab5fa7a2d7b7826 -> new com.mojang.blaze3d.resource.RenderTargetDescriptor(
               local13_12_m1ab5fa7a2d7b7826.width(), local13_12_m1ab5fa7a2d7b7826.height(), true
            );
            case PostChainConfig.FullScreenTarget local14_14_m1ab5fa7a2d7b7826 -> new com.mojang.blaze3d.resource.RenderTargetDescriptor(arg1_m1ab5fa7a2d7b7826, arg2_m1ab5fa7a2d7b7826, true);
            default -> throw new MatchException(null, null);
         };
         local6_2_m1ab5fa7a2d7b7826.put(
            local9_9_m1ab5fa7a2d7b7826, arg0_m1ab5fa7a2d7b7826.createInternal(local9_9_m1ab5fa7a2d7b7826.toString(), local10_17_m1ab5fa7a2d7b7826)
         );
      }

      for (PostPass local8_21_m1ab5fa7a2d7b7826 : this.passes) {
         local8_21_m1ab5fa7a2d7b7826.addToFrame(arg0_m1ab5fa7a2d7b7826, local6_2_m1ab5fa7a2d7b7826, local5_1_m1ab5fa7a2d7b7826);
      }

      for (ResourceLocation local8_25_m1ab5fa7a2d7b7826 : this.externalTargets) {
         arg3_m1ab5fa7a2d7b7826.replace(local8_25_m1ab5fa7a2d7b7826, local6_2_m1ab5fa7a2d7b7826.get(local8_25_m1ab5fa7a2d7b7826));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface TargetBundle {
      default ResourceHandle<RenderTarget> getOrThrow(ResourceLocation var1) {
         com.mojang.blaze3d.resource.ResourceHandle<com.mojang.blaze3d.pipeline.RenderTarget> var2 = this.get(var1);
         if (var2 == null) {
            throw new IllegalArgumentException("Missing target with id " + var1);
         } else {
            return var2;
         }
      }

      static PostChain.TargetBundle of(final ResourceLocation var0, final ResourceHandle<RenderTarget> var1) {
         return new PostChain.TargetBundle() {
            private ResourceHandle<RenderTarget> handle = var1;

            @Override
            public void replace(ResourceLocation var1x, ResourceHandle<RenderTarget> var2) {
               if (var1x.equals(var0)) {
                  this.handle = var2;
               } else {
                  throw new IllegalArgumentException("No target with id " + var1x);
               }
            }

            @Nullable
            @Override
            public ResourceHandle<RenderTarget> get(ResourceLocation var1x) {
               return var1x.equals(var0) ? this.handle : null;
            }
         };
      }

      @Nullable
      ResourceHandle<RenderTarget> get(ResourceLocation var1);

      void replace(ResourceLocation var1, ResourceHandle<RenderTarget> var2);
   }
}
