package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HorseArmorLayer extends RenderLayer<HorseRenderState, HorseModel> {
   private final HorseModel adultModel;
   private final HorseModel babyModel;
   private final EquipmentLayerRenderer equipmentRenderer;

   public HorseArmorLayer(
      RenderLayerParent<HorseRenderState, HorseModel> arg0_ma712d3336ea98c73,
      EntityModelSet arg1_ma712d3336ea98c73,
      EquipmentLayerRenderer arg2_ma712d3336ea98c73
   ) {
      super(arg0_ma712d3336ea98c73);
      this.equipmentRenderer = arg2_ma712d3336ea98c73;
      this.adultModel = new HorseModel(arg1_ma712d3336ea98c73.bakeLayer(ModelLayers.HORSE_ARMOR));
      this.babyModel = new HorseModel(arg1_ma712d3336ea98c73.bakeLayer(ModelLayers.HORSE_BABY_ARMOR));
   }

   public void render(
      PoseStack arg0_mc2b0bc1d85b3dcb1,
      MultiBufferSource arg1_mc2b0bc1d85b3dcb1,
      int arg2_mc2b0bc1d85b3dcb1,
      HorseRenderState arg3_mc2b0bc1d85b3dcb1,
      float arg4_mc2b0bc1d85b3dcb1,
      float arg5_mc2b0bc1d85b3dcb1
   ) {
      ItemStack local7_1_mc2b0bc1d85b3dcb1 = arg3_mc2b0bc1d85b3dcb1.bodyArmorItem;
      Equippable local8_2_mc2b0bc1d85b3dcb1 = local7_1_mc2b0bc1d85b3dcb1.get(DataComponents.EQUIPPABLE);
      if (local8_2_mc2b0bc1d85b3dcb1 != null && !local8_2_mc2b0bc1d85b3dcb1.assetId().isEmpty()) {
         HorseModel local9_5_mc2b0bc1d85b3dcb1 = arg3_mc2b0bc1d85b3dcb1.isBaby ? this.babyModel : this.adultModel;
         local9_5_mc2b0bc1d85b3dcb1.setupAnim(arg3_mc2b0bc1d85b3dcb1);
         this.equipmentRenderer
            .renderLayers(
               EquipmentClientInfo.LayerType.HORSE_BODY,
               local8_2_mc2b0bc1d85b3dcb1.assetId().get(),
               local9_5_mc2b0bc1d85b3dcb1,
               local7_1_mc2b0bc1d85b3dcb1,
               arg0_mc2b0bc1d85b3dcb1,
               arg1_mc2b0bc1d85b3dcb1,
               arg2_mc2b0bc1d85b3dcb1
            );
      }
   }
}
