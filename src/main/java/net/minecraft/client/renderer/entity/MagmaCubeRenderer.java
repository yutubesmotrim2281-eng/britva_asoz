package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.LavaSlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MagmaCubeRenderer extends MobRenderer<MagmaCube, SlimeRenderState, LavaSlimeModel> {
   private static final ResourceLocation MAGMACUBE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/slime/magmacube.png");

   public ResourceLocation getTextureLocation(SlimeRenderState arg0_me6b2e4b3def2e389) {
      return MAGMACUBE_LOCATION;
   }

   protected float getShadowRadius(SlimeRenderState arg0_m02c4f2ec05188c0a) {
      return arg0_m02c4f2ec05188c0a.size * 0.25F;
   }

   public void extractRenderState(MagmaCube arg0_mf1ea2fce3ee637e7, SlimeRenderState arg1_mf1ea2fce3ee637e7, float arg2_mf1ea2fce3ee637e7) {
      super.extractRenderState(arg0_mf1ea2fce3ee637e7, arg1_mf1ea2fce3ee637e7, arg2_mf1ea2fce3ee637e7);
      arg1_mf1ea2fce3ee637e7.squish = Mth.lerp(arg2_mf1ea2fce3ee637e7, arg0_mf1ea2fce3ee637e7.oSquish, arg0_mf1ea2fce3ee637e7.squish);
      arg1_mf1ea2fce3ee637e7.size = arg0_mf1ea2fce3ee637e7.getSize();
   }

   public MagmaCubeRenderer(EntityRendererProvider.Context arg0_mc5b36ba61a253e76) {
      super(arg0_mc5b36ba61a253e76, new LavaSlimeModel(arg0_mc5b36ba61a253e76.bakeLayer(ModelLayers.MAGMA_CUBE)), 0.25F);
   }

   protected int getBlockLightLevel(MagmaCube arg0_m000576653122c884, BlockPos arg1_m000576653122c884) {
      return 15;
   }

   public SlimeRenderState createRenderState() {
      return new SlimeRenderState();
   }

   protected void scale(SlimeRenderState arg0_m374c5cbbffbb3c0a, PoseStack arg1_m374c5cbbffbb3c0a) {
      int local3_1_m374c5cbbffbb3c0a = arg0_m374c5cbbffbb3c0a.size;
      float local4_2_m374c5cbbffbb3c0a = arg0_m374c5cbbffbb3c0a.squish / (local3_1_m374c5cbbffbb3c0a * 0.5F + 1.0F);
      float local5_3_m374c5cbbffbb3c0a = 1.0F / (local4_2_m374c5cbbffbb3c0a + 1.0F);
      arg1_m374c5cbbffbb3c0a.scale(
         local5_3_m374c5cbbffbb3c0a * local3_1_m374c5cbbffbb3c0a,
         1.0F / local5_3_m374c5cbbffbb3c0a * local3_1_m374c5cbbffbb3c0a,
         local5_3_m374c5cbbffbb3c0a * local3_1_m374c5cbbffbb3c0a
      );
   }
}
