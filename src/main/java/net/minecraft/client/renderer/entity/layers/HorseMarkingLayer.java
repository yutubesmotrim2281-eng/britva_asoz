package net.minecraft.client.renderer.entity.layers;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HorseMarkingLayer extends RenderLayer<HorseRenderState, HorseModel> {
   private static final Map<Markings, ResourceLocation> LOCATION_BY_MARKINGS = Util.make(Maps.newEnumMap(Markings.class), arg0_m8819e7eb8c9d1d89 -> {
      arg0_m8819e7eb8c9d1d89.put(Markings.NONE, null);
      arg0_m8819e7eb8c9d1d89.put(Markings.WHITE, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_white.png"));
      arg0_m8819e7eb8c9d1d89.put(Markings.WHITE_FIELD, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_whitefield.png"));
      arg0_m8819e7eb8c9d1d89.put(Markings.WHITE_DOTS, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_whitedots.png"));
      arg0_m8819e7eb8c9d1d89.put(Markings.BLACK_DOTS, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_blackdots.png"));
   });

   public void render(
      PoseStack arg0_m4946c9780500ebc3,
      MultiBufferSource arg1_m4946c9780500ebc3,
      int arg2_m4946c9780500ebc3,
      HorseRenderState arg3_m4946c9780500ebc3,
      float arg4_m4946c9780500ebc3,
      float arg5_m4946c9780500ebc3
   ) {
      ResourceLocation local7_1_m4946c9780500ebc3 = LOCATION_BY_MARKINGS.get(arg3_m4946c9780500ebc3.markings);
      if (local7_1_m4946c9780500ebc3 != null && !arg3_m4946c9780500ebc3.isInvisible) {
         VertexConsumer local8_2_m4946c9780500ebc3 = arg1_m4946c9780500ebc3.getBuffer(RenderType.entityTranslucent(local7_1_m4946c9780500ebc3));
         this.getParentModel()
            .renderToBuffer(
               arg0_m4946c9780500ebc3, local8_2_m4946c9780500ebc3, arg2_m4946c9780500ebc3, LivingEntityRenderer.getOverlayCoords(arg3_m4946c9780500ebc3, 0.0F)
            );
      }
   }

   public HorseMarkingLayer(RenderLayerParent<HorseRenderState, HorseModel> arg0_m5f344e37501562e3) {
      super(arg0_m5f344e37501562e3);
   }
}
