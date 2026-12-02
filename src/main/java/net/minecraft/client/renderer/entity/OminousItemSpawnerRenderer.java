package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class OminousItemSpawnerRenderer extends EntityRenderer<OminousItemSpawner, ItemClusterRenderState> {
   private static final float ROTATION_SPEED = 40.0F;
   private static final int TICKS_SCALING = 50;
   private final ItemModelResolver itemModelResolver;
   private final RandomSource random = RandomSource.create();

   public ItemClusterRenderState createRenderState() {
      return new ItemClusterRenderState();
   }

   public void extractRenderState(OminousItemSpawner arg0_m1e721ede7c6de898, ItemClusterRenderState arg1_m1e721ede7c6de898, float arg2_m1e721ede7c6de898) {
      super.extractRenderState(arg0_m1e721ede7c6de898, arg1_m1e721ede7c6de898, arg2_m1e721ede7c6de898);
      ItemStack local4_1_m1e721ede7c6de898 = arg0_m1e721ede7c6de898.getItem();
      arg1_m1e721ede7c6de898.extractItemGroupRenderState(arg0_m1e721ede7c6de898, local4_1_m1e721ede7c6de898, this.itemModelResolver);
   }

   public void render(
      ItemClusterRenderState arg0_mef0b829401c317a8, PoseStack arg1_mef0b829401c317a8, MultiBufferSource arg2_mef0b829401c317a8, int arg3_mef0b829401c317a8
   ) {
      if (!arg0_mef0b829401c317a8.item.isEmpty()) {
         arg1_mef0b829401c317a8.pushPose();
         if (arg0_mef0b829401c317a8.ageInTicks <= 50.0F) {
            float local5_1_mef0b829401c317a8 = Math.min(arg0_mef0b829401c317a8.ageInTicks, 50.0F) / 50.0F;
            arg1_mef0b829401c317a8.scale(local5_1_mef0b829401c317a8, local5_1_mef0b829401c317a8, local5_1_mef0b829401c317a8);
         }

         float local5_3_mef0b829401c317a8 = Mth.wrapDegrees(arg0_mef0b829401c317a8.ageInTicks * 40.0F);
         arg1_mef0b829401c317a8.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local5_3_mef0b829401c317a8));
         ItemEntityRenderer.renderMultipleFromCount(arg1_mef0b829401c317a8, arg2_mef0b829401c317a8, 15728880, arg0_mef0b829401c317a8, this.random);
         arg1_mef0b829401c317a8.popPose();
      }
   }

   protected OminousItemSpawnerRenderer(EntityRendererProvider.Context arg0_m77c56c99c4508508) {
      super(arg0_m77c56c99c4508508);
      this.itemModelResolver = arg0_m77c56c99c4508508.getItemModelResolver();
   }
}
