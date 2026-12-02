package net.minecraft.client.animation;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record AnimationDefinition(float lengthInSeconds, boolean looping, Map<String, List<AnimationChannel>> boneAnimations) {
   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final float length;
      private final Map<String, List<AnimationChannel>> animationByBone = Maps.newHashMap();
      private boolean looping;

      private Builder(float arg0_m5ab41715c73504e7) {
         this.length = arg0_m5ab41715c73504e7;
      }

      public AnimationDefinition.Builder addAnimation(String arg0_me585523ba2c1d634, AnimationChannel arg1_me585523ba2c1d634) {
         this.animationByBone.computeIfAbsent(arg0_me585523ba2c1d634, arg0_me6eb2bbe784566f8 -> new ArrayList<>()).add(arg1_me585523ba2c1d634);
         return this;
      }

      public AnimationDefinition build() {
         return new AnimationDefinition(this.length, this.looping, this.animationByBone);
      }

      public AnimationDefinition.Builder looping() {
         this.looping = true;
         return this;
      }

      public static AnimationDefinition.Builder withLength(float arg0_mf2eb1d91655cdd61) {
         return new AnimationDefinition.Builder(arg0_mf2eb1d91655cdd61);
      }
   }
}
