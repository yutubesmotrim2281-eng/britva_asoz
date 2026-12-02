package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BannerSpecialRenderer implements SpecialModelRenderer<BannerPatternLayers> {
   private final BannerRenderer bannerRenderer;
   private final DyeColor baseColor;

   public BannerSpecialRenderer(DyeColor arg0_mb47ea48c77ca43a2, BannerRenderer arg1_mb47ea48c77ca43a2) {
      this.bannerRenderer = arg1_mb47ea48c77ca43a2;
      this.baseColor = arg0_mb47ea48c77ca43a2;
   }

   public void render(
      @Nullable BannerPatternLayers arg0_m12e6f5723406aaf5,
      ItemDisplayContext arg1_m12e6f5723406aaf5,
      PoseStack arg2_m12e6f5723406aaf5,
      MultiBufferSource arg3_m12e6f5723406aaf5,
      int arg4_m12e6f5723406aaf5,
      int arg5_m12e6f5723406aaf5,
      boolean arg6_m12e6f5723406aaf5
   ) {
      this.bannerRenderer
         .renderInHand(
            arg2_m12e6f5723406aaf5,
            arg3_m12e6f5723406aaf5,
            arg4_m12e6f5723406aaf5,
            arg5_m12e6f5723406aaf5,
            this.baseColor,
            Objects.requireNonNullElse(arg0_m12e6f5723406aaf5, BannerPatternLayers.EMPTY)
         );
   }

   @Nullable
   public BannerPatternLayers extractArgument(ItemStack arg0_mea3b2b2c4f2386da) {
      return arg0_mea3b2b2c4f2386da.get(DataComponents.BANNER_PATTERNS);
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(DyeColor baseColor) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<BannerSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(DyeColor.CODEC.fieldOf("color").forGetter(BannerSpecialRenderer.Unbaked::baseColor))
            .apply(var0, BannerSpecialRenderer.Unbaked::new)
      );

      @Override
      public MapCodec<BannerSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         return new BannerSpecialRenderer(this.baseColor, new BannerRenderer(var1));
      }
   }
}
