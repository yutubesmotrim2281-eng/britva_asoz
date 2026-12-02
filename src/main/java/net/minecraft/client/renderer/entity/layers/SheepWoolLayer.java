package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SheepWoolLayer extends RenderLayer<SheepRenderState, SheepModel> {
   private static final ResourceLocation SHEEP_FUR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep_fur.png");
   private final EntityModel<SheepRenderState> adultModel;
   private final EntityModel<SheepRenderState> babyModel;

   public void render(
      PoseStack arg0_mce3e1e06fd116765,
      MultiBufferSource arg1_mce3e1e06fd116765,
      int arg2_mce3e1e06fd116765,
      SheepRenderState arg3_mce3e1e06fd116765,
      float arg4_mce3e1e06fd116765,
      float arg5_mce3e1e06fd116765
   ) {
      if (!arg3_mce3e1e06fd116765.isSheared) {
         EntityModel<SheepRenderState> local7_3_mce3e1e06fd116765 = arg3_mce3e1e06fd116765.isBaby ? this.babyModel : this.adultModel;
         if (arg3_mce3e1e06fd116765.isInvisible) {
            if (arg3_mce3e1e06fd116765.appearsGlowing) {
               local7_3_mce3e1e06fd116765.setupAnim(arg3_mce3e1e06fd116765);
               VertexConsumer local8_4_mce3e1e06fd116765 = arg1_mce3e1e06fd116765.getBuffer(RenderType.outline(SHEEP_FUR_LOCATION));
               local7_3_mce3e1e06fd116765.renderToBuffer(
                  arg0_mce3e1e06fd116765,
                  local8_4_mce3e1e06fd116765,
                  arg2_mce3e1e06fd116765,
                  LivingEntityRenderer.getOverlayCoords(arg3_mce3e1e06fd116765, 0.0F),
                  -16777216
               );
            }
         } else {
            int local8_16_mce3e1e06fd116765;
            if (arg3_mce3e1e06fd116765.customName != null && "jeb_".equals(arg3_mce3e1e06fd116765.customName.getString())) {
               int local9_7_mce3e1e06fd116765 = 25;
               int local10_8_mce3e1e06fd116765 = Mth.floor(arg3_mce3e1e06fd116765.ageInTicks);
               int local11_9_mce3e1e06fd116765 = local10_8_mce3e1e06fd116765 / 25 + arg3_mce3e1e06fd116765.id;
               int local12_10_mce3e1e06fd116765 = DyeColor.values().length;
               int local13_11_mce3e1e06fd116765 = local11_9_mce3e1e06fd116765 % local12_10_mce3e1e06fd116765;
               int local14_12_mce3e1e06fd116765 = (local11_9_mce3e1e06fd116765 + 1) % local12_10_mce3e1e06fd116765;
               float local15_13_mce3e1e06fd116765 = (local10_8_mce3e1e06fd116765 % 25 + Mth.frac(arg3_mce3e1e06fd116765.ageInTicks)) / 25.0F;
               int local16_14_mce3e1e06fd116765 = Sheep.getColor(DyeColor.byId(local13_11_mce3e1e06fd116765));
               int local17_15_mce3e1e06fd116765 = Sheep.getColor(DyeColor.byId(local14_12_mce3e1e06fd116765));
               local8_16_mce3e1e06fd116765 = ARGB.lerp(local15_13_mce3e1e06fd116765, local16_14_mce3e1e06fd116765, local17_15_mce3e1e06fd116765);
            } else {
               local8_16_mce3e1e06fd116765 = Sheep.getColor(arg3_mce3e1e06fd116765.woolColor);
            }

            coloredCutoutModelCopyLayerRender(
               local7_3_mce3e1e06fd116765,
               SHEEP_FUR_LOCATION,
               arg0_mce3e1e06fd116765,
               arg1_mce3e1e06fd116765,
               arg2_mce3e1e06fd116765,
               arg3_mce3e1e06fd116765,
               local8_16_mce3e1e06fd116765
            );
         }
      }
   }

   public SheepWoolLayer(RenderLayerParent<SheepRenderState, SheepModel> arg0_me2057ed6e95b919c, EntityModelSet arg1_me2057ed6e95b919c) {
      super(arg0_me2057ed6e95b919c);
      this.adultModel = new SheepFurModel(arg1_me2057ed6e95b919c.bakeLayer(ModelLayers.SHEEP_WOOL));
      this.babyModel = new SheepFurModel(arg1_me2057ed6e95b919c.bakeLayer(ModelLayers.SHEEP_BABY_WOOL));
   }
}
