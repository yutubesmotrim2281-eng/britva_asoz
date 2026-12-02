package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DecoratedPotSpecialRenderer implements SpecialModelRenderer<PotDecorations> {
   private final DecoratedPotRenderer decoratedPotRenderer;

   public DecoratedPotSpecialRenderer(DecoratedPotRenderer arg0_m7f40421462ca781b) {
      this.decoratedPotRenderer = arg0_m7f40421462ca781b;
   }

   public void render(
      @Nullable PotDecorations arg0_m7c2111b5634e6b72,
      ItemDisplayContext arg1_m7c2111b5634e6b72,
      PoseStack arg2_m7c2111b5634e6b72,
      MultiBufferSource arg3_m7c2111b5634e6b72,
      int arg4_m7c2111b5634e6b72,
      int arg5_m7c2111b5634e6b72,
      boolean arg6_m7c2111b5634e6b72
   ) {
      this.decoratedPotRenderer
         .renderInHand(
            arg2_m7c2111b5634e6b72,
            arg3_m7c2111b5634e6b72,
            arg4_m7c2111b5634e6b72,
            arg5_m7c2111b5634e6b72,
            Objects.requireNonNullElse(arg0_m7c2111b5634e6b72, PotDecorations.EMPTY)
         );
   }

   @Nullable
   public PotDecorations extractArgument(ItemStack arg0_mb966a9d020c9f07b) {
      return arg0_mb966a9d020c9f07b.get(DataComponents.POT_DECORATIONS);
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<DecoratedPotSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new DecoratedPotSpecialRenderer.Unbaked());

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         return new DecoratedPotSpecialRenderer(new DecoratedPotRenderer(var1));
      }

      @Override
      public MapCodec<DecoratedPotSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
