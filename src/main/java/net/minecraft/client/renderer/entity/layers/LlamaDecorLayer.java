package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.item.equipment.EquipmentAsset;

@OnlyIn(Dist.CLIENT)
public class LlamaDecorLayer extends RenderLayer<LlamaRenderState, LlamaModel> {
   private final LlamaModel adultModel;
   private final LlamaModel babyModel;
   private final EquipmentLayerRenderer equipmentRenderer;

   public void render(
      PoseStack arg0_m4d8fff20296afdb3,
      MultiBufferSource arg1_m4d8fff20296afdb3,
      int arg2_m4d8fff20296afdb3,
      LlamaRenderState arg3_m4d8fff20296afdb3,
      float arg4_m4d8fff20296afdb3,
      float arg5_m4d8fff20296afdb3
   ) {
      ItemStack local7_1_m4d8fff20296afdb3 = arg3_m4d8fff20296afdb3.bodyItem;
      Equippable local8_2_m4d8fff20296afdb3 = local7_1_m4d8fff20296afdb3.get(DataComponents.EQUIPPABLE);
      if (local8_2_m4d8fff20296afdb3 != null && local8_2_m4d8fff20296afdb3.assetId().isPresent()) {
         this.renderEquipment(
            arg0_m4d8fff20296afdb3,
            arg1_m4d8fff20296afdb3,
            arg3_m4d8fff20296afdb3,
            local7_1_m4d8fff20296afdb3,
            local8_2_m4d8fff20296afdb3.assetId().get(),
            arg2_m4d8fff20296afdb3
         );
      } else if (arg3_m4d8fff20296afdb3.isTraderLlama) {
         this.renderEquipment(
            arg0_m4d8fff20296afdb3, arg1_m4d8fff20296afdb3, arg3_m4d8fff20296afdb3, ItemStack.EMPTY, EquipmentAssets.TRADER_LLAMA, arg2_m4d8fff20296afdb3
         );
      }
   }

   private void renderEquipment(
      PoseStack arg0_mce706a0dd6c63646,
      MultiBufferSource arg1_mce706a0dd6c63646,
      LlamaRenderState arg2_mce706a0dd6c63646,
      ItemStack arg3_mce706a0dd6c63646,
      ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> arg4_mce706a0dd6c63646,
      int arg5_mce706a0dd6c63646
   ) {
      LlamaModel local7_3_mce706a0dd6c63646 = arg2_mce706a0dd6c63646.isBaby ? this.babyModel : this.adultModel;
      local7_3_mce706a0dd6c63646.setupAnim(arg2_mce706a0dd6c63646);
      this.equipmentRenderer
         .renderLayers(
            EquipmentClientInfo.LayerType.LLAMA_BODY,
            arg4_mce706a0dd6c63646,
            local7_3_mce706a0dd6c63646,
            arg3_mce706a0dd6c63646,
            arg0_mce706a0dd6c63646,
            arg1_mce706a0dd6c63646,
            arg5_mce706a0dd6c63646
         );
   }

   public LlamaDecorLayer(
      RenderLayerParent<LlamaRenderState, LlamaModel> arg0_m5136d9087f73a61b,
      EntityModelSet arg1_m5136d9087f73a61b,
      EquipmentLayerRenderer arg2_m5136d9087f73a61b
   ) {
      super(arg0_m5136d9087f73a61b);
      this.equipmentRenderer = arg2_m5136d9087f73a61b;
      this.adultModel = new LlamaModel(arg1_m5136d9087f73a61b.bakeLayer(ModelLayers.LLAMA_DECOR));
      this.babyModel = new LlamaModel(arg1_m5136d9087f73a61b.bakeLayer(ModelLayers.LLAMA_BABY_DECOR));
   }
}
