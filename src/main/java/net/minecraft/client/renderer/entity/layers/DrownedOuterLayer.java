package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DrownedOuterLayer extends RenderLayer<ZombieRenderState, DrownedModel> {
   private static final ResourceLocation DROWNED_OUTER_LAYER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/drowned_outer_layer.png");
   private final DrownedModel model;
   private final DrownedModel babyModel;

   public DrownedOuterLayer(RenderLayerParent<ZombieRenderState, DrownedModel> arg0_m4216664261ef3d12, EntityModelSet arg1_m4216664261ef3d12) {
      super(arg0_m4216664261ef3d12);
      this.model = new DrownedModel(arg1_m4216664261ef3d12.bakeLayer(ModelLayers.DROWNED_OUTER_LAYER));
      this.babyModel = new DrownedModel(arg1_m4216664261ef3d12.bakeLayer(ModelLayers.DROWNED_BABY_OUTER_LAYER));
   }

   public void render(
      PoseStack arg0_m2948ecb80087370f,
      MultiBufferSource arg1_m2948ecb80087370f,
      int arg2_m2948ecb80087370f,
      ZombieRenderState arg3_m2948ecb80087370f,
      float arg4_m2948ecb80087370f,
      float arg5_m2948ecb80087370f
   ) {
      DrownedModel local7_3_m2948ecb80087370f = arg3_m2948ecb80087370f.isBaby ? this.babyModel : this.model;
      coloredCutoutModelCopyLayerRender(
         local7_3_m2948ecb80087370f,
         DROWNED_OUTER_LAYER_LOCATION,
         arg0_m2948ecb80087370f,
         arg1_m2948ecb80087370f,
         arg2_m2948ecb80087370f,
         arg3_m2948ecb80087370f,
         -1
      );
   }
}
