package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HangingSignSpecialRenderer implements NoDataSpecialModelRenderer {
   private final Model model;
   private final Material material;

   public HangingSignSpecialRenderer(Model arg0_m11a6fe951e2af5a0, Material arg1_m11a6fe951e2af5a0) {
      this.model = arg0_m11a6fe951e2af5a0;
      this.material = arg1_m11a6fe951e2af5a0;
   }

   @Override
   public void render(
      ItemDisplayContext arg0_mc856256bace9edb3,
      PoseStack arg1_mc856256bace9edb3,
      MultiBufferSource arg2_mc856256bace9edb3,
      int arg3_mc856256bace9edb3,
      int arg4_mc856256bace9edb3,
      boolean arg5_mc856256bace9edb3
   ) {
      HangingSignRenderer.renderInHand(
         arg1_mc856256bace9edb3, arg2_mc856256bace9edb3, arg3_mc856256bace9edb3, arg4_mc856256bace9edb3, this.model, this.material
      );
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(WoodType woodType, Optional<ResourceLocation> texture) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<HangingSignSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               WoodType.CODEC.fieldOf("wood_type").forGetter(HangingSignSpecialRenderer.Unbaked::woodType),
               ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(HangingSignSpecialRenderer.Unbaked::texture)
            )
            .apply(var0, HangingSignSpecialRenderer.Unbaked::new)
      );

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         Model var2 = HangingSignRenderer.createSignModel(var1, this.woodType, HangingSignRenderer.AttachmentType.CEILING_MIDDLE);
         Material var3 = this.texture.<Material>map(Sheets::createHangingSignMaterial).orElseGet(() -> Sheets.getHangingSignMaterial(this.woodType));
         return new HangingSignSpecialRenderer(var2, var3);
      }

      public Unbaked(WoodType var1) {
         this(var1, Optional.empty());
      }

      @Override
      public MapCodec<HangingSignSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }
   }
}
