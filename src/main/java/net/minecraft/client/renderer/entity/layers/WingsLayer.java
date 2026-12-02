package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WingsLayer<S extends HumanoidRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   private final ElytraModel elytraModel;
   private final ElytraModel elytraBabyModel;
   private final EquipmentLayerRenderer equipmentRenderer;

   public void render(
      PoseStack arg0_m77798292258fdceb,
      MultiBufferSource arg1_m77798292258fdceb,
      int arg2_m77798292258fdceb,
      S arg3_m77798292258fdceb,
      float arg4_m77798292258fdceb,
      float arg5_m77798292258fdceb
   ) {
      ItemStack local7_1_m77798292258fdceb = arg3_m77798292258fdceb.chestEquipment;
      Equippable local8_2_m77798292258fdceb = local7_1_m77798292258fdceb.get(DataComponents.EQUIPPABLE);
      if (local8_2_m77798292258fdceb != null && !local8_2_m77798292258fdceb.assetId().isEmpty()) {
         ResourceLocation local9_3_m77798292258fdceb = getPlayerElytraTexture(arg3_m77798292258fdceb);
         ElytraModel local10_6_m77798292258fdceb = arg3_m77798292258fdceb.isBaby ? this.elytraBabyModel : this.elytraModel;
         arg0_m77798292258fdceb.pushPose();
         arg0_m77798292258fdceb.translate(0.0F, 0.0F, 0.125F);
         local10_6_m77798292258fdceb.setupAnim(arg3_m77798292258fdceb);
         this.equipmentRenderer
            .renderLayers(
               EquipmentClientInfo.LayerType.WINGS,
               local8_2_m77798292258fdceb.assetId().get(),
               local10_6_m77798292258fdceb,
               local7_1_m77798292258fdceb,
               arg0_m77798292258fdceb,
               arg1_m77798292258fdceb,
               arg2_m77798292258fdceb,
               local9_3_m77798292258fdceb
            );
         arg0_m77798292258fdceb.popPose();
      }
   }

   @Nullable
   private static ResourceLocation getPlayerElytraTexture(HumanoidRenderState arg0_m932916c77e82024d) {
      if (arg0_m932916c77e82024d instanceof PlayerRenderState local1_1_m932916c77e82024d) {
         PlayerSkin local2_2_m932916c77e82024d = local1_1_m932916c77e82024d.skin;
         if (local2_2_m932916c77e82024d.elytraTexture() != null) {
            return local2_2_m932916c77e82024d.elytraTexture();
         }

         if (local2_2_m932916c77e82024d.capeTexture() != null && local1_1_m932916c77e82024d.showCape) {
            return local2_2_m932916c77e82024d.capeTexture();
         }
      }

      return null;
   }

   public WingsLayer(RenderLayerParent<S, M> arg0_m3dab19726dde79f7, EntityModelSet arg1_m3dab19726dde79f7, EquipmentLayerRenderer arg2_m3dab19726dde79f7) {
      super(arg0_m3dab19726dde79f7);
      this.elytraModel = new ElytraModel(arg1_m3dab19726dde79f7.bakeLayer(ModelLayers.ELYTRA));
      this.elytraBabyModel = new ElytraModel(arg1_m3dab19726dde79f7.bakeLayer(ModelLayers.ELYTRA_BABY));
      this.equipmentRenderer = arg2_m3dab19726dde79f7;
   }
}
