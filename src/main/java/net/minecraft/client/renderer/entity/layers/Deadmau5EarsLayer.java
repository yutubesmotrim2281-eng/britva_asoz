package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerEarsModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Deadmau5EarsLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
   private final HumanoidModel<PlayerRenderState> model;

   public void render(
      PoseStack arg0_m1bcce9612d325009,
      MultiBufferSource arg1_m1bcce9612d325009,
      int arg2_m1bcce9612d325009,
      PlayerRenderState arg3_m1bcce9612d325009,
      float arg4_m1bcce9612d325009,
      float arg5_m1bcce9612d325009
   ) {
      if ("deadmau5".equals(arg3_m1bcce9612d325009.name) && !arg3_m1bcce9612d325009.isInvisible) {
         VertexConsumer local7_1_m1bcce9612d325009 = arg1_m1bcce9612d325009.getBuffer(RenderType.entitySolid(arg3_m1bcce9612d325009.skin.texture()));
         int local8_2_m1bcce9612d325009 = LivingEntityRenderer.getOverlayCoords(arg3_m1bcce9612d325009, 0.0F);
         this.getParentModel().copyPropertiesTo(this.model);
         this.model.setupAnim(arg3_m1bcce9612d325009);
         this.model.renderToBuffer(arg0_m1bcce9612d325009, local7_1_m1bcce9612d325009, arg2_m1bcce9612d325009, local8_2_m1bcce9612d325009);
      }
   }

   public Deadmau5EarsLayer(RenderLayerParent<PlayerRenderState, PlayerModel> arg0_mf2be82871f6eaa99, EntityModelSet arg1_mf2be82871f6eaa99) {
      super(arg0_mf2be82871f6eaa99);
      this.model = new PlayerEarsModel(arg1_mf2be82871f6eaa99.bakeLayer(ModelLayers.PLAYER_EARS));
   }
}
