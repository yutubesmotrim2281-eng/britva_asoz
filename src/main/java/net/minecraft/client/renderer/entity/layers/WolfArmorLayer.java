package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WolfArmorLayer extends RenderLayer<WolfRenderState, WolfModel> {
   private final WolfModel adultModel;
   private final WolfModel babyModel;
   private final EquipmentLayerRenderer equipmentRenderer;
   private static final Map<Crackiness.Level, ResourceLocation> ARMOR_CRACK_LOCATIONS = Map.of(
      Crackiness.Level.LOW,
      ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_low.png"),
      Crackiness.Level.MEDIUM,
      ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_medium.png"),
      Crackiness.Level.HIGH,
      ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_high.png")
   );

   private void maybeRenderCracks(
      PoseStack arg0_mcd3860aaca513977,
      MultiBufferSource arg1_mcd3860aaca513977,
      int arg2_mcd3860aaca513977,
      ItemStack arg3_mcd3860aaca513977,
      Model arg4_mcd3860aaca513977
   ) {
      Crackiness.Level local6_1_mcd3860aaca513977 = Crackiness.WOLF_ARMOR.byDamage(arg3_mcd3860aaca513977);
      if (local6_1_mcd3860aaca513977 != Crackiness.Level.NONE) {
         ResourceLocation local7_2_mcd3860aaca513977 = ARMOR_CRACK_LOCATIONS.get(local6_1_mcd3860aaca513977);
         VertexConsumer local8_3_mcd3860aaca513977 = arg1_mcd3860aaca513977.getBuffer(RenderType.armorTranslucent(local7_2_mcd3860aaca513977));
         arg4_mcd3860aaca513977.renderToBuffer(arg0_mcd3860aaca513977, local8_3_mcd3860aaca513977, arg2_mcd3860aaca513977, OverlayTexture.NO_OVERLAY);
      }
   }

   public void render(
      PoseStack arg0_m333299ee66d9e399,
      MultiBufferSource arg1_m333299ee66d9e399,
      int arg2_m333299ee66d9e399,
      WolfRenderState arg3_m333299ee66d9e399,
      float arg4_m333299ee66d9e399,
      float arg5_m333299ee66d9e399
   ) {
      ItemStack local7_1_m333299ee66d9e399 = arg3_m333299ee66d9e399.bodyArmorItem;
      Equippable local8_2_m333299ee66d9e399 = local7_1_m333299ee66d9e399.get(DataComponents.EQUIPPABLE);
      if (local8_2_m333299ee66d9e399 != null && !local8_2_m333299ee66d9e399.assetId().isEmpty()) {
         WolfModel local9_5_m333299ee66d9e399 = arg3_m333299ee66d9e399.isBaby ? this.babyModel : this.adultModel;
         local9_5_m333299ee66d9e399.setupAnim(arg3_m333299ee66d9e399);
         this.equipmentRenderer
            .renderLayers(
               EquipmentClientInfo.LayerType.WOLF_BODY,
               local8_2_m333299ee66d9e399.assetId().get(),
               local9_5_m333299ee66d9e399,
               local7_1_m333299ee66d9e399,
               arg0_m333299ee66d9e399,
               arg1_m333299ee66d9e399,
               arg2_m333299ee66d9e399
            );
         this.maybeRenderCracks(arg0_m333299ee66d9e399, arg1_m333299ee66d9e399, arg2_m333299ee66d9e399, local7_1_m333299ee66d9e399, local9_5_m333299ee66d9e399);
      }
   }

   public WolfArmorLayer(
      RenderLayerParent<WolfRenderState, WolfModel> arg0_m48d90496ad206488,
      EntityModelSet arg1_m48d90496ad206488,
      EquipmentLayerRenderer arg2_m48d90496ad206488
   ) {
      super(arg0_m48d90496ad206488);
      this.adultModel = new WolfModel(arg1_m48d90496ad206488.bakeLayer(ModelLayers.WOLF_ARMOR));
      this.babyModel = new WolfModel(arg1_m48d90496ad206488.bakeLayer(ModelLayers.WOLF_BABY_ARMOR));
      this.equipmentRenderer = arg2_m48d90496ad206488;
   }
}
