package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ItemEntityRenderer extends EntityRenderer<ItemEntity, ItemEntityRenderState> {
   private static final float ITEM_BUNDLE_OFFSET_SCALE = 0.15F;
   private static final float FLAT_ITEM_BUNDLE_OFFSET_X = 0.0F;
   private static final float FLAT_ITEM_BUNDLE_OFFSET_Y = 0.0F;
   private static final float FLAT_ITEM_BUNDLE_OFFSET_Z = 0.09375F;
   private final ItemModelResolver itemModelResolver;
   private final RandomSource random = RandomSource.create();

   public ItemEntityRenderState createRenderState() {
      return new ItemEntityRenderState();
   }

   public void extractRenderState(ItemEntity arg0_me71c4b1b46e15b01, ItemEntityRenderState arg1_me71c4b1b46e15b01, float arg2_me71c4b1b46e15b01) {
      super.extractRenderState(arg0_me71c4b1b46e15b01, arg1_me71c4b1b46e15b01, arg2_me71c4b1b46e15b01);
      arg1_me71c4b1b46e15b01.ageInTicks = arg0_me71c4b1b46e15b01.getAge() + arg2_me71c4b1b46e15b01;
      arg1_me71c4b1b46e15b01.bobOffset = arg0_me71c4b1b46e15b01.bobOffs;
      arg1_me71c4b1b46e15b01.extractItemGroupRenderState(arg0_me71c4b1b46e15b01, arg0_me71c4b1b46e15b01.getItem(), this.itemModelResolver);
   }

   public ItemEntityRenderer(EntityRendererProvider.Context arg0_m8a372f1b731512b4) {
      super(arg0_m8a372f1b731512b4);
      this.itemModelResolver = arg0_m8a372f1b731512b4.getItemModelResolver();
      this.shadowRadius = 0.15F;
      this.shadowStrength = 0.75F;
   }

   public void render(
      ItemEntityRenderState arg0_m06227d620a832d8d, PoseStack arg1_m06227d620a832d8d, MultiBufferSource arg2_m06227d620a832d8d, int arg3_m06227d620a832d8d
   ) {
      if (!arg0_m06227d620a832d8d.item.isEmpty()) {
         arg1_m06227d620a832d8d.pushPose();
         float local5_1_m06227d620a832d8d = 0.25F;
         float local6_2_m06227d620a832d8d = Mth.sin(arg0_m06227d620a832d8d.ageInTicks / 10.0F + arg0_m06227d620a832d8d.bobOffset) * 0.1F + 0.1F;
         float local7_3_m06227d620a832d8d = arg0_m06227d620a832d8d.item.transform().scale.y();
         arg1_m06227d620a832d8d.translate(0.0F, local6_2_m06227d620a832d8d + 0.25F * local7_3_m06227d620a832d8d, 0.0F);
         float local8_4_m06227d620a832d8d = ItemEntity.getSpin(arg0_m06227d620a832d8d.ageInTicks, arg0_m06227d620a832d8d.bobOffset);
         arg1_m06227d620a832d8d.mulPose(com.mojang.math.Axis.YP.rotation(local8_4_m06227d620a832d8d));
         renderMultipleFromCount(arg1_m06227d620a832d8d, arg2_m06227d620a832d8d, arg3_m06227d620a832d8d, arg0_m06227d620a832d8d, this.random);
         arg1_m06227d620a832d8d.popPose();
         super.render(arg0_m06227d620a832d8d, arg1_m06227d620a832d8d, arg2_m06227d620a832d8d, arg3_m06227d620a832d8d);
      }
   }

   public static void renderMultipleFromCount(
      PoseStack arg0_m806dbcc6b3c90641,
      MultiBufferSource arg1_m806dbcc6b3c90641,
      int arg2_m806dbcc6b3c90641,
      ItemClusterRenderState arg3_m806dbcc6b3c90641,
      RandomSource arg4_m806dbcc6b3c90641
   ) {
      arg4_m806dbcc6b3c90641.setSeed(arg3_m806dbcc6b3c90641.seed);
      int local5_1_m806dbcc6b3c90641 = arg3_m806dbcc6b3c90641.count;
      ItemStackRenderState local6_2_m806dbcc6b3c90641 = arg3_m806dbcc6b3c90641.item;
      boolean local7_3_m806dbcc6b3c90641 = local6_2_m806dbcc6b3c90641.isGui3d();
      float local8_4_m806dbcc6b3c90641 = local6_2_m806dbcc6b3c90641.transform().scale.x();
      float local9_5_m806dbcc6b3c90641 = local6_2_m806dbcc6b3c90641.transform().scale.y();
      float local10_6_m806dbcc6b3c90641 = local6_2_m806dbcc6b3c90641.transform().scale.z();
      if (!local7_3_m806dbcc6b3c90641) {
         float local11_7_m806dbcc6b3c90641 = -0.0F * (local5_1_m806dbcc6b3c90641 - 1) * 0.5F * local8_4_m806dbcc6b3c90641;
         float local12_8_m806dbcc6b3c90641 = -0.0F * (local5_1_m806dbcc6b3c90641 - 1) * 0.5F * local9_5_m806dbcc6b3c90641;
         float local13_9_m806dbcc6b3c90641 = -0.09375F * (local5_1_m806dbcc6b3c90641 - 1) * 0.5F * local10_6_m806dbcc6b3c90641;
         arg0_m806dbcc6b3c90641.translate(local11_7_m806dbcc6b3c90641, local12_8_m806dbcc6b3c90641, local13_9_m806dbcc6b3c90641);
      }

      for (int local11_11_m806dbcc6b3c90641 = 0; local11_11_m806dbcc6b3c90641 < local5_1_m806dbcc6b3c90641; local11_11_m806dbcc6b3c90641++) {
         arg0_m806dbcc6b3c90641.pushPose();
         if (local11_11_m806dbcc6b3c90641 > 0) {
            if (local7_3_m806dbcc6b3c90641) {
               float local12_12_m806dbcc6b3c90641 = (arg4_m806dbcc6b3c90641.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float local13_13_m806dbcc6b3c90641 = (arg4_m806dbcc6b3c90641.nextFloat() * 2.0F - 1.0F) * 0.15F;
               float local14_14_m806dbcc6b3c90641 = (arg4_m806dbcc6b3c90641.nextFloat() * 2.0F - 1.0F) * 0.15F;
               arg0_m806dbcc6b3c90641.translate(local12_12_m806dbcc6b3c90641, local13_13_m806dbcc6b3c90641, local14_14_m806dbcc6b3c90641);
            } else {
               float local12_17_m806dbcc6b3c90641 = (arg4_m806dbcc6b3c90641.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
               float local13_18_m806dbcc6b3c90641 = (arg4_m806dbcc6b3c90641.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
               arg0_m806dbcc6b3c90641.translate(local12_17_m806dbcc6b3c90641, local13_18_m806dbcc6b3c90641, 0.0F);
            }
         }

         local6_2_m806dbcc6b3c90641.render(arg0_m806dbcc6b3c90641, arg1_m806dbcc6b3c90641, arg2_m806dbcc6b3c90641, OverlayTexture.NO_OVERLAY);
         arg0_m806dbcc6b3c90641.popPose();
         if (!local7_3_m806dbcc6b3c90641) {
            arg0_m806dbcc6b3c90641.translate(0.0F * local8_4_m806dbcc6b3c90641, 0.0F * local9_5_m806dbcc6b3c90641, 0.09375F * local10_6_m806dbcc6b3c90641);
         }
      }
   }
}
