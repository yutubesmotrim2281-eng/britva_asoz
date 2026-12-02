package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShulkerBoxSpecialRenderer implements NoDataSpecialModelRenderer {
   private final ShulkerBoxRenderer shulkerBoxRenderer;
   private final float openness;
   private final Direction orientation;
   private final Material material;

   @Override
   public void render(
      ItemDisplayContext arg0_ma06f1eb335fb9d27,
      PoseStack arg1_ma06f1eb335fb9d27,
      MultiBufferSource arg2_ma06f1eb335fb9d27,
      int arg3_ma06f1eb335fb9d27,
      int arg4_ma06f1eb335fb9d27,
      boolean arg5_ma06f1eb335fb9d27
   ) {
      this.shulkerBoxRenderer
         .render(arg1_ma06f1eb335fb9d27, arg2_ma06f1eb335fb9d27, arg3_ma06f1eb335fb9d27, arg4_ma06f1eb335fb9d27, this.orientation, this.openness, this.material);
   }

   public ShulkerBoxSpecialRenderer(
      ShulkerBoxRenderer arg0_m39c377ece09d6fa5, float arg1_m39c377ece09d6fa5, Direction arg2_m39c377ece09d6fa5, Material arg3_m39c377ece09d6fa5
   ) {
      this.shulkerBoxRenderer = arg0_m39c377ece09d6fa5;
      this.openness = arg1_m39c377ece09d6fa5;
      this.orientation = arg2_m39c377ece09d6fa5;
      this.material = arg3_m39c377ece09d6fa5;
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(ResourceLocation texture, float openness, Direction orientation) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<ShulkerBoxSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mcabcd5bf71874dff -> arg0_mcabcd5bf71874dff.group(
               ResourceLocation.CODEC.fieldOf("texture").forGetter(ShulkerBoxSpecialRenderer.Unbaked::texture),
               Codec.FLOAT.optionalFieldOf("openness", 0.0F).forGetter(ShulkerBoxSpecialRenderer.Unbaked::openness),
               Direction.CODEC.optionalFieldOf("orientation", Direction.UP).forGetter(ShulkerBoxSpecialRenderer.Unbaked::orientation)
            )
            .apply(arg0_mcabcd5bf71874dff, ShulkerBoxSpecialRenderer.Unbaked::new)
      );

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet arg0_m5e86d2d774702d46) {
         return new ShulkerBoxSpecialRenderer(
            new ShulkerBoxRenderer(arg0_m5e86d2d774702d46), this.openness, this.orientation, Sheets.createShulkerMaterial(this.texture)
         );
      }

      public Unbaked() {
         this(ResourceLocation.withDefaultNamespace("shulker"), 0.0F, Direction.UP);
      }

      @Override
      public MapCodec<ShulkerBoxSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      public Unbaked(DyeColor arg0_m614ff8bf46896292) {
         this(Sheets.colorToShulkerMaterial(arg0_m614ff8bf46896292), 0.0F, Direction.UP);
      }
   }
}
