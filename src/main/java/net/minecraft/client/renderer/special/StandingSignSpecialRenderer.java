package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StandingSignSpecialRenderer implements NoDataSpecialModelRenderer {
   private final Model model;
   private final Material material;

   public StandingSignSpecialRenderer(Model arg0_mc3dc8012228f97d3, Material arg1_mc3dc8012228f97d3) {
      this.model = arg0_mc3dc8012228f97d3;
      this.material = arg1_mc3dc8012228f97d3;
   }

   @Override
   public void render(
      ItemDisplayContext arg0_m0edd3efbe4a6381e,
      PoseStack arg1_m0edd3efbe4a6381e,
      MultiBufferSource arg2_m0edd3efbe4a6381e,
      int arg3_m0edd3efbe4a6381e,
      int arg4_m0edd3efbe4a6381e,
      boolean arg5_m0edd3efbe4a6381e
   ) {
      SignRenderer.renderInHand(arg1_m0edd3efbe4a6381e, arg2_m0edd3efbe4a6381e, arg3_m0edd3efbe4a6381e, arg4_m0edd3efbe4a6381e, this.model, this.material);
   }

   @OnlyIn(Dist.CLIENT)
   public record Unbaked(WoodType woodType, Optional<ResourceLocation> texture) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<StandingSignSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               WoodType.CODEC.fieldOf("wood_type").forGetter(StandingSignSpecialRenderer.Unbaked::woodType),
               ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(StandingSignSpecialRenderer.Unbaked::texture)
            )
            .apply(var0, StandingSignSpecialRenderer.Unbaked::new)
      );

      @Override
      public MapCodec<StandingSignSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      public Unbaked(WoodType var1) {
         this(var1, Optional.empty());
      }

      @Override
      public SpecialModelRenderer<?> bake(EntityModelSet var1) {
         Model var2 = SignRenderer.createSignModel(var1, this.woodType, true);
         Material var3 = this.texture.<Material>map(Sheets::createSignMaterial).orElseGet(() -> Sheets.getSignMaterial(this.woodType));
         return new StandingSignSpecialRenderer(var2, var3);
      }
   }
}
