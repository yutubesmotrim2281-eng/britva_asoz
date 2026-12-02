package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TheEndGatewayRenderer extends TheEndPortalRenderer<TheEndGatewayBlockEntity> {
   private static final ResourceLocation BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_gateway_beam.png");

   @Override
   protected RenderType renderType() {
      return RenderType.endGateway();
   }

   public void render(
      TheEndGatewayBlockEntity arg0_md9eb372ab3e26ad4,
      float arg1_md9eb372ab3e26ad4,
      PoseStack arg2_md9eb372ab3e26ad4,
      MultiBufferSource arg3_md9eb372ab3e26ad4,
      int arg4_md9eb372ab3e26ad4,
      int arg5_md9eb372ab3e26ad4
   ) {
      if (arg0_md9eb372ab3e26ad4.isSpawning() || arg0_md9eb372ab3e26ad4.isCoolingDown()) {
         float local7_4_md9eb372ab3e26ad4 = arg0_md9eb372ab3e26ad4.isSpawning()
            ? arg0_md9eb372ab3e26ad4.getSpawnPercent(arg1_md9eb372ab3e26ad4)
            : arg0_md9eb372ab3e26ad4.getCooldownPercent(arg1_md9eb372ab3e26ad4);
         double local8_7_md9eb372ab3e26ad4 = arg0_md9eb372ab3e26ad4.isSpawning() ? arg0_md9eb372ab3e26ad4.getLevel().getMaxY() : 50.0;
         local7_4_md9eb372ab3e26ad4 = Mth.sin(local7_4_md9eb372ab3e26ad4 * (float) Math.PI);
         int local10_8_md9eb372ab3e26ad4 = Mth.floor(local7_4_md9eb372ab3e26ad4 * local8_7_md9eb372ab3e26ad4);
         int local11_11_md9eb372ab3e26ad4 = arg0_md9eb372ab3e26ad4.isSpawning()
            ? DyeColor.MAGENTA.getTextureDiffuseColor()
            : DyeColor.PURPLE.getTextureDiffuseColor();
         long local12_12_md9eb372ab3e26ad4 = arg0_md9eb372ab3e26ad4.getLevel().getGameTime();
         BeaconRenderer.renderBeaconBeam(
            arg2_md9eb372ab3e26ad4,
            arg3_md9eb372ab3e26ad4,
            BEAM_LOCATION,
            arg1_md9eb372ab3e26ad4,
            local7_4_md9eb372ab3e26ad4,
            local12_12_md9eb372ab3e26ad4,
            -local10_8_md9eb372ab3e26ad4,
            local10_8_md9eb372ab3e26ad4 * 2,
            local11_11_md9eb372ab3e26ad4,
            0.15F,
            0.175F
         );
      }

      super.render(
         arg0_md9eb372ab3e26ad4, arg1_md9eb372ab3e26ad4, arg2_md9eb372ab3e26ad4, arg3_md9eb372ab3e26ad4, arg4_md9eb372ab3e26ad4, arg5_md9eb372ab3e26ad4
      );
   }

   public TheEndGatewayRenderer(BlockEntityRendererProvider.Context arg0_me3a8617e4758718f) {
      super(arg0_me3a8617e4758718f);
   }

   @Override
   public int getViewDistance() {
      return 256;
   }

   @Override
   protected float getOffsetDown() {
      return 0.0F;
   }

   @Override
   protected float getOffsetUp() {
      return 1.0F;
   }
}
