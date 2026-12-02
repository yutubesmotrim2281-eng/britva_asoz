package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.SpinAttackEffectModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpinAttackEffectLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
   public static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/trident_riptide.png");
   private final SpinAttackEffectModel model;

   public SpinAttackEffectLayer(RenderLayerParent<PlayerRenderState, PlayerModel> arg0_mf6e48e7ef82e6377, EntityModelSet arg1_mf6e48e7ef82e6377) {
      super(arg0_mf6e48e7ef82e6377);
      this.model = new SpinAttackEffectModel(arg1_mf6e48e7ef82e6377.bakeLayer(ModelLayers.PLAYER_SPIN_ATTACK));
   }

   public void render(
      PoseStack arg0_m4104f60fdd309c49,
      MultiBufferSource arg1_m4104f60fdd309c49,
      int arg2_m4104f60fdd309c49,
      PlayerRenderState arg3_m4104f60fdd309c49,
      float arg4_m4104f60fdd309c49,
      float arg5_m4104f60fdd309c49
   ) {
      if (arg3_m4104f60fdd309c49.isAutoSpinAttack) {
         VertexConsumer local7_1_m4104f60fdd309c49 = arg1_m4104f60fdd309c49.getBuffer(this.model.renderType(TEXTURE));
         this.model.setupAnim(arg3_m4104f60fdd309c49);
         this.model.renderToBuffer(arg0_m4104f60fdd309c49, local7_1_m4104f60fdd309c49, arg2_m4104f60fdd309c49, OverlayTexture.NO_OVERLAY);
      }
   }
}
