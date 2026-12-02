package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.SquidModel;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.GlowSquid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GlowSquidRenderer extends SquidRenderer<GlowSquid> {
   private static final ResourceLocation GLOW_SQUID_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/squid/glow_squid.png");

   public GlowSquidRenderer(EntityRendererProvider.Context arg0_m96939eb2230cee29, SquidModel arg1_m96939eb2230cee29, SquidModel arg2_m96939eb2230cee29) {
      super(arg0_m96939eb2230cee29, arg1_m96939eb2230cee29, arg2_m96939eb2230cee29);
   }

   @Override
   public ResourceLocation getTextureLocation(SquidRenderState arg0_mf5508c5d991c36c8) {
      return GLOW_SQUID_LOCATION;
   }

   protected int getBlockLightLevel(GlowSquid arg0_m88ee0d6e33b2e20d, BlockPos arg1_m88ee0d6e33b2e20d) {
      int local3_1_m88ee0d6e33b2e20d = (int)Mth.clampedLerp(0.0F, 15.0F, 1.0F - arg0_m88ee0d6e33b2e20d.getDarkTicksRemaining() / 10.0F);
      return local3_1_m88ee0d6e33b2e20d == 15
         ? 15
         : Math.max(local3_1_m88ee0d6e33b2e20d, super.getBlockLightLevel(arg0_m88ee0d6e33b2e20d, arg1_m88ee0d6e33b2e20d));
   }
}
