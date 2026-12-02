package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShieldSpecialRenderer implements SpecialModelRenderer<DataComponentMap> {
   private final ShieldModel model;

   public void render(
      @Nullable DataComponentMap arg0_m74700a9e8ff42fce,
      ItemDisplayContext arg1_m74700a9e8ff42fce,
      PoseStack arg2_m74700a9e8ff42fce,
      MultiBufferSource arg3_m74700a9e8ff42fce,
      int arg4_m74700a9e8ff42fce,
      int arg5_m74700a9e8ff42fce,
      boolean arg6_m74700a9e8ff42fce
   ) {
      BannerPatternLayers local8_3_m74700a9e8ff42fce = arg0_m74700a9e8ff42fce != null
         ? arg0_m74700a9e8ff42fce.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
         : BannerPatternLayers.EMPTY;
      DyeColor local9_6_m74700a9e8ff42fce = arg0_m74700a9e8ff42fce != null ? arg0_m74700a9e8ff42fce.get(DataComponents.BASE_COLOR) : null;
      boolean local10_10_m74700a9e8ff42fce = !local8_3_m74700a9e8ff42fce.layers().isEmpty() || local9_6_m74700a9e8ff42fce != null;
      arg2_m74700a9e8ff42fce.pushPose();
      arg2_m74700a9e8ff42fce.scale(1.0F, -1.0F, -1.0F);
      Material local11_13_m74700a9e8ff42fce = local10_10_m74700a9e8ff42fce ? ModelBakery.SHIELD_BASE : ModelBakery.NO_PATTERN_SHIELD;
      VertexConsumer local12_16_m74700a9e8ff42fce = local11_13_m74700a9e8ff42fce.sprite()
         .wrap(
            ItemRenderer.getFoilBuffer(
               arg3_m74700a9e8ff42fce,
               this.model.renderType(local11_13_m74700a9e8ff42fce.atlasLocation()),
               arg1_m74700a9e8ff42fce == ItemDisplayContext.GUI,
               arg6_m74700a9e8ff42fce
            )
         );
      this.model.handle().render(arg2_m74700a9e8ff42fce, local12_16_m74700a9e8ff42fce, arg4_m74700a9e8ff42fce, arg5_m74700a9e8ff42fce);
      if (local10_10_m74700a9e8ff42fce) {
         BannerRenderer.renderPatterns(
            arg2_m74700a9e8ff42fce,
            arg3_m74700a9e8ff42fce,
            arg4_m74700a9e8ff42fce,
            arg5_m74700a9e8ff42fce,
            this.model.plate(),
            local11_13_m74700a9e8ff42fce,
            false,
            Objects.requireNonNullElse(local9_6_m74700a9e8ff42fce, DyeColor.WHITE),
            local8_3_m74700a9e8ff42fce,
            arg6_m74700a9e8ff42fce,
            false
         );
      } else {
         this.model.plate().render(arg2_m74700a9e8ff42fce, local12_16_m74700a9e8ff42fce, arg4_m74700a9e8ff42fce, arg5_m74700a9e8ff42fce);
      }

      arg2_m74700a9e8ff42fce.popPose();
   }

   @Nullable
   public DataComponentMap extractArgument(ItemStack arg0_m17dfe81b7959d6bf) {
      return arg0_m17dfe81b7959d6bf.immutableComponents();
   }

   public ShieldSpecialRenderer(ShieldModel arg0_mf336798c758383ea) {
      this.model = arg0_mf336798c758383ea;
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final ShieldSpecialRenderer.Unbaked INSTANCE = new ShieldSpecialRenderer.Unbaked();
      public static final MapCodec<ShieldSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

      @Override
      public MapCodec<ShieldSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         return new ShieldSpecialRenderer(new ShieldModel(var1.bakeLayer(ModelLayers.SHIELD)));
      }
   }
}
