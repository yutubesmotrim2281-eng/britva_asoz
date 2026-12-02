package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BedRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BedSpecialRenderer implements NoDataSpecialModelRenderer {
   private final BedRenderer bedRenderer;
   private final Material material;

   @Override
   public void render(
      ItemDisplayContext arg0_md0ef222785ffd663,
      PoseStack arg1_md0ef222785ffd663,
      MultiBufferSource arg2_md0ef222785ffd663,
      int arg3_md0ef222785ffd663,
      int arg4_md0ef222785ffd663,
      boolean arg5_md0ef222785ffd663
   ) {
      this.bedRenderer.renderInHand(arg1_md0ef222785ffd663, arg2_md0ef222785ffd663, arg3_md0ef222785ffd663, arg4_md0ef222785ffd663, this.material);
   }

   public BedSpecialRenderer(BedRenderer arg0_m1ca3f41ecd63e3f6, Material arg1_m1ca3f41ecd63e3f6) {
      this.bedRenderer = arg0_m1ca3f41ecd63e3f6;
      this.material = arg1_m1ca3f41ecd63e3f6;
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(ResourceLocation texture) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<BedSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(ResourceLocation.CODEC.fieldOf("texture").forGetter(BedSpecialRenderer.Unbaked::texture))
            .apply(var0, BedSpecialRenderer.Unbaked::new)
      );

      @Override
      public MapCodec<BedSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         return new BedSpecialRenderer(new BedRenderer(var1), Sheets.createBedMaterial(this.texture));
      }

      public Unbaked(DyeColor var1) {
         this(Sheets.colorToResourceMaterial(var1));
      }
   }
}
