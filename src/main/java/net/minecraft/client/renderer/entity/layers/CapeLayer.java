package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerCapeModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CapeLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
   private final HumanoidModel<PlayerRenderState> model;
   private final EquipmentAssetManager equipmentAssets;

   private boolean hasLayer(ItemStack arg0_m5320475eb7ac3986, EquipmentClientInfo.LayerType arg1_m5320475eb7ac3986) {
      Equippable local3_1_m5320475eb7ac3986 = arg0_m5320475eb7ac3986.get(DataComponents.EQUIPPABLE);
      if (local3_1_m5320475eb7ac3986 != null && !local3_1_m5320475eb7ac3986.assetId().isEmpty()) {
         EquipmentClientInfo local4_2_m5320475eb7ac3986 = this.equipmentAssets.get(local3_1_m5320475eb7ac3986.assetId().get());
         return !local4_2_m5320475eb7ac3986.getLayers(arg1_m5320475eb7ac3986).isEmpty();
      } else {
         return false;
      }
   }

   public CapeLayer(
      RenderLayerParent<PlayerRenderState, PlayerModel> arg0_mb12ba3a96e9e459a,
      EntityModelSet arg1_mb12ba3a96e9e459a,
      EquipmentAssetManager arg2_mb12ba3a96e9e459a
   ) {
      super(arg0_mb12ba3a96e9e459a);
      this.model = new PlayerCapeModel<>(arg1_mb12ba3a96e9e459a.bakeLayer(ModelLayers.PLAYER_CAPE));
      this.equipmentAssets = arg2_mb12ba3a96e9e459a;
   }

   public void render(
      PoseStack arg0_m97b2092c0718ac63,
      MultiBufferSource arg1_m97b2092c0718ac63,
      int arg2_m97b2092c0718ac63,
      PlayerRenderState arg3_m97b2092c0718ac63,
      float arg4_m97b2092c0718ac63,
      float arg5_m97b2092c0718ac63
   ) {
      if (!arg3_m97b2092c0718ac63.isInvisible && arg3_m97b2092c0718ac63.showCape) {
         PlayerSkin local7_1_m97b2092c0718ac63 = arg3_m97b2092c0718ac63.skin;
         if (local7_1_m97b2092c0718ac63.capeTexture() != null && !this.hasLayer(arg3_m97b2092c0718ac63.chestEquipment, EquipmentClientInfo.LayerType.WINGS)) {
            arg0_m97b2092c0718ac63.pushPose();
            if (this.hasLayer(arg3_m97b2092c0718ac63.chestEquipment, EquipmentClientInfo.LayerType.HUMANOID)) {
               arg0_m97b2092c0718ac63.translate(0.0F, -0.053125F, 0.06875F);
            }

            VertexConsumer local8_3_m97b2092c0718ac63 = arg1_m97b2092c0718ac63.getBuffer(RenderType.entitySolid(local7_1_m97b2092c0718ac63.capeTexture()));
            this.getParentModel().copyPropertiesTo(this.model);
            this.model.setupAnim(arg3_m97b2092c0718ac63);
            this.model.renderToBuffer(arg0_m97b2092c0718ac63, local8_3_m97b2092c0718ac63, arg2_m97b2092c0718ac63, OverlayTexture.NO_OVERLAY);
            arg0_m97b2092c0718ac63.popPose();
         }
      }
   }
}
