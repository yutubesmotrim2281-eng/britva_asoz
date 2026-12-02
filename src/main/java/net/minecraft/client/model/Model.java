package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public abstract class Model {
   private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
   protected final ModelPart root;
   protected final Function<ResourceLocation, RenderType> renderType;
   private final List<ModelPart> allParts;

   protected void animate(
      AnimationState arg0_me3f3aabf09f67300, AnimationDefinition arg1_me3f3aabf09f67300, float arg2_me3f3aabf09f67300, float arg3_me3f3aabf09f67300
   ) {
      arg0_me3f3aabf09f67300.ifStarted(
         arg3_m41893a762123c7d0 -> KeyframeAnimations.animate(
            this,
            arg1_me3f3aabf09f67300,
            (long)((float)arg3_m41893a762123c7d0.getTimeInMillis(arg2_me3f3aabf09f67300) * arg3_me3f3aabf09f67300),
            1.0F,
            ANIMATION_VECTOR_CACHE
         )
      );
   }

   public Model(ModelPart arg0_mecf5ed764dac66f2, Function<ResourceLocation, RenderType> arg1_mecf5ed764dac66f2) {
      this.root = arg0_mecf5ed764dac66f2;
      this.renderType = arg1_mecf5ed764dac66f2;
      this.allParts = arg0_mecf5ed764dac66f2.getAllParts().toList();
   }

   public final ModelPart root() {
      return this.root;
   }

   public final RenderType renderType(ResourceLocation arg0_m286831530c3f96c1) {
      return this.renderType.apply(arg0_m286831530c3f96c1);
   }

   public final void renderToBuffer(
      PoseStack arg0_m2293fd861dbc81f4,
      VertexConsumer arg1_m2293fd861dbc81f4,
      int arg2_m2293fd861dbc81f4,
      int arg3_m2293fd861dbc81f4,
      int arg4_m2293fd861dbc81f4
   ) {
      this.root().render(arg0_m2293fd861dbc81f4, arg1_m2293fd861dbc81f4, arg2_m2293fd861dbc81f4, arg3_m2293fd861dbc81f4, arg4_m2293fd861dbc81f4);
   }

   public final void renderToBuffer(
      PoseStack arg0_m096d7f7bd2065d33, VertexConsumer arg1_m096d7f7bd2065d33, int arg2_m096d7f7bd2065d33, int arg3_m096d7f7bd2065d33
   ) {
      this.renderToBuffer(arg0_m096d7f7bd2065d33, arg1_m096d7f7bd2065d33, arg2_m096d7f7bd2065d33, arg3_m096d7f7bd2065d33, -1);
   }

   public Optional<ModelPart> getAnyDescendantWithName(String arg0_m9cdeaf5d26e54453) {
      return arg0_m9cdeaf5d26e54453.equals("root")
         ? Optional.of(this.root())
         : this.root()
            .getAllParts()
            .filter(arg1_m5b58e2d2fa841275 -> arg1_m5b58e2d2fa841275.hasChild(arg0_m9cdeaf5d26e54453))
            .findFirst()
            .map(arg1_m64f937d4658f7d10 -> arg1_m64f937d4658f7d10.getChild(arg0_m9cdeaf5d26e54453));
   }

   protected void animate(AnimationState arg0_ma496352aad2a2e58, AnimationDefinition arg1_ma496352aad2a2e58, float arg2_ma496352aad2a2e58) {
      this.animate(arg0_ma496352aad2a2e58, arg1_ma496352aad2a2e58, arg2_ma496352aad2a2e58, 1.0F);
   }

   protected void applyStatic(AnimationDefinition arg0_m25f993d689ddaf41) {
      KeyframeAnimations.animate(this, arg0_m25f993d689ddaf41, 0L, 1.0F, ANIMATION_VECTOR_CACHE);
   }

   public final List<ModelPart> allParts() {
      return this.allParts;
   }

   public final void resetPose() {
      for (ModelPart local2_2_m2a3f7e18aaa450f9 : this.allParts) {
         local2_2_m2a3f7e18aaa450f9.resetPose();
      }
   }

   protected void animateWalk(
      AnimationDefinition arg0_m2d09236c0086df62,
      float arg1_m2d09236c0086df62,
      float arg2_m2d09236c0086df62,
      float arg3_m2d09236c0086df62,
      float arg4_m2d09236c0086df62
   ) {
      long local6_1_m2d09236c0086df62 = (long)(arg1_m2d09236c0086df62 * 50.0F * arg3_m2d09236c0086df62);
      float local8_2_m2d09236c0086df62 = Math.min(arg2_m2d09236c0086df62 * arg4_m2d09236c0086df62, 1.0F);
      KeyframeAnimations.animate(this, arg0_m2d09236c0086df62, local6_1_m2d09236c0086df62, local8_2_m2d09236c0086df62, ANIMATION_VECTOR_CACHE);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Simple extends Model {
      public Simple(ModelPart var1, Function<ResourceLocation, RenderType> var2) {
         super(var1, var2);
      }
   }
}
