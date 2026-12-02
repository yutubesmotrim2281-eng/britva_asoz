package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HumanoidArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>, A extends HumanoidModel<S>> extends RenderLayer<S, M> {
   private final A innerModel;
   private final A outerModel;
   private final A innerModelBaby;
   private final A outerModelBaby;
   private final EquipmentLayerRenderer equipmentRenderer;

   public HumanoidArmorLayer(
      RenderLayerParent<S, M> arg0_m42ee6789887b312c, A arg1_m42ee6789887b312c, A arg2_m42ee6789887b312c, EquipmentLayerRenderer arg3_m42ee6789887b312c
   ) {
      this(arg0_m42ee6789887b312c, arg1_m42ee6789887b312c, arg2_m42ee6789887b312c, arg1_m42ee6789887b312c, arg2_m42ee6789887b312c, arg3_m42ee6789887b312c);
   }

   protected void setPartVisibility(A arg0_m6cf5c5e31a0c8685, EquipmentSlot arg1_m6cf5c5e31a0c8685) {
      arg0_m6cf5c5e31a0c8685.setAllVisible(false);
      switch (arg1_m6cf5c5e31a0c8685) {
         case HEAD:
            arg0_m6cf5c5e31a0c8685.head.visible = true;
            arg0_m6cf5c5e31a0c8685.hat.visible = true;
            break;
         case CHEST:
            arg0_m6cf5c5e31a0c8685.body.visible = true;
            arg0_m6cf5c5e31a0c8685.rightArm.visible = true;
            arg0_m6cf5c5e31a0c8685.leftArm.visible = true;
            break;
         case LEGS:
            arg0_m6cf5c5e31a0c8685.body.visible = true;
            arg0_m6cf5c5e31a0c8685.rightLeg.visible = true;
            arg0_m6cf5c5e31a0c8685.leftLeg.visible = true;
            break;
         case FEET:
            arg0_m6cf5c5e31a0c8685.rightLeg.visible = true;
            arg0_m6cf5c5e31a0c8685.leftLeg.visible = true;
      }
   }

   private static boolean shouldRender(Equippable arg0_mdc1a733656fabe76, EquipmentSlot arg1_mdc1a733656fabe76) {
      return arg0_mdc1a733656fabe76.assetId().isPresent() && arg0_mdc1a733656fabe76.slot() == arg1_mdc1a733656fabe76;
   }

   private boolean usesInnerModel(EquipmentSlot arg0_m85dd3ecf52ddc5fe) {
      return arg0_m85dd3ecf52ddc5fe == EquipmentSlot.LEGS;
   }

   public void render(
      PoseStack arg0_m5cbc5d8b55c0930a,
      MultiBufferSource arg1_m5cbc5d8b55c0930a,
      int arg2_m5cbc5d8b55c0930a,
      S arg3_m5cbc5d8b55c0930a,
      float arg4_m5cbc5d8b55c0930a,
      float arg5_m5cbc5d8b55c0930a
   ) {
      this.renderArmorPiece(
         arg0_m5cbc5d8b55c0930a,
         arg1_m5cbc5d8b55c0930a,
         arg3_m5cbc5d8b55c0930a.chestEquipment,
         EquipmentSlot.CHEST,
         arg2_m5cbc5d8b55c0930a,
         this.getArmorModel(arg3_m5cbc5d8b55c0930a, EquipmentSlot.CHEST)
      );
      this.renderArmorPiece(
         arg0_m5cbc5d8b55c0930a,
         arg1_m5cbc5d8b55c0930a,
         arg3_m5cbc5d8b55c0930a.legsEquipment,
         EquipmentSlot.LEGS,
         arg2_m5cbc5d8b55c0930a,
         this.getArmorModel(arg3_m5cbc5d8b55c0930a, EquipmentSlot.LEGS)
      );
      this.renderArmorPiece(
         arg0_m5cbc5d8b55c0930a,
         arg1_m5cbc5d8b55c0930a,
         arg3_m5cbc5d8b55c0930a.feetEquipment,
         EquipmentSlot.FEET,
         arg2_m5cbc5d8b55c0930a,
         this.getArmorModel(arg3_m5cbc5d8b55c0930a, EquipmentSlot.FEET)
      );
      this.renderArmorPiece(
         arg0_m5cbc5d8b55c0930a,
         arg1_m5cbc5d8b55c0930a,
         arg3_m5cbc5d8b55c0930a.headEquipment,
         EquipmentSlot.HEAD,
         arg2_m5cbc5d8b55c0930a,
         this.getArmorModel(arg3_m5cbc5d8b55c0930a, EquipmentSlot.HEAD)
      );
   }

   public static boolean shouldRender(ItemStack arg0_mb1063bb299695761, EquipmentSlot arg1_mb1063bb299695761) {
      Equippable local2_1_mb1063bb299695761 = arg0_mb1063bb299695761.get(DataComponents.EQUIPPABLE);
      return local2_1_mb1063bb299695761 != null && shouldRender(local2_1_mb1063bb299695761, arg1_mb1063bb299695761);
   }

   private A getArmorModel(S arg0_m3eb42fdd510cd118, EquipmentSlot arg1_m3eb42fdd510cd118) {
      if (this.usesInnerModel(arg1_m3eb42fdd510cd118)) {
         return arg0_m3eb42fdd510cd118.isBaby ? this.innerModelBaby : this.innerModel;
      } else {
         return arg0_m3eb42fdd510cd118.isBaby ? this.outerModelBaby : this.outerModel;
      }
   }

   private void renderArmorPiece(
      PoseStack arg0_me1f9478e63132275,
      MultiBufferSource arg1_me1f9478e63132275,
      ItemStack arg2_me1f9478e63132275,
      EquipmentSlot arg3_me1f9478e63132275,
      int arg4_me1f9478e63132275,
      A arg5_me1f9478e63132275
   ) {
      Equippable local7_1_me1f9478e63132275 = arg2_me1f9478e63132275.get(DataComponents.EQUIPPABLE);
      if (local7_1_me1f9478e63132275 != null && shouldRender(local7_1_me1f9478e63132275, arg3_me1f9478e63132275)) {
         this.getParentModel().copyPropertiesTo(arg5_me1f9478e63132275);
         this.setPartVisibility(arg5_me1f9478e63132275, arg3_me1f9478e63132275);
         EquipmentClientInfo.LayerType local8_4_me1f9478e63132275 = this.usesInnerModel(arg3_me1f9478e63132275)
            ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS
            : EquipmentClientInfo.LayerType.HUMANOID;
         this.equipmentRenderer
            .renderLayers(
               local8_4_me1f9478e63132275,
               local7_1_me1f9478e63132275.assetId().orElseThrow(),
               arg5_me1f9478e63132275,
               arg2_me1f9478e63132275,
               arg0_me1f9478e63132275,
               arg1_me1f9478e63132275,
               arg4_me1f9478e63132275
            );
      }
   }

   public HumanoidArmorLayer(
      RenderLayerParent<S, M> arg0_m2765443ba680ebca,
      A arg1_m2765443ba680ebca,
      A arg2_m2765443ba680ebca,
      A arg3_m2765443ba680ebca,
      A arg4_m2765443ba680ebca,
      EquipmentLayerRenderer arg5_m2765443ba680ebca
   ) {
      super(arg0_m2765443ba680ebca);
      this.innerModel = arg1_m2765443ba680ebca;
      this.outerModel = arg2_m2765443ba680ebca;
      this.innerModelBaby = arg3_m2765443ba680ebca;
      this.outerModelBaby = arg4_m2765443ba680ebca;
      this.equipmentRenderer = arg5_m2765443ba680ebca;
   }
}
