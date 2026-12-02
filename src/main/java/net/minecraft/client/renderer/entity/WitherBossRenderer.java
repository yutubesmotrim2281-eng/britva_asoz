package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.WitherBossModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.WitherArmorLayer;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WitherBossRenderer extends MobRenderer<WitherBoss, WitherRenderState, WitherBossModel> {
   private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation WITHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither.png");

   public WitherBossRenderer(EntityRendererProvider.Context arg0_mfeff7b059959c16e) {
      super(arg0_mfeff7b059959c16e, new WitherBossModel(arg0_mfeff7b059959c16e.bakeLayer(ModelLayers.WITHER)), 1.0F);
      this.addLayer(new WitherArmorLayer(this, arg0_mfeff7b059959c16e.getModelSet()));
   }

   protected void scale(WitherRenderState arg0_m125ee4fdee46ae20, PoseStack arg1_m125ee4fdee46ae20) {
      float local3_1_m125ee4fdee46ae20 = 2.0F;
      if (arg0_m125ee4fdee46ae20.invulnerableTicks > 0.0F) {
         local3_1_m125ee4fdee46ae20 -= arg0_m125ee4fdee46ae20.invulnerableTicks / 220.0F * 0.5F;
      }

      arg1_m125ee4fdee46ae20.scale(local3_1_m125ee4fdee46ae20, local3_1_m125ee4fdee46ae20, local3_1_m125ee4fdee46ae20);
   }

   public void extractRenderState(WitherBoss arg0_m6a9e62513d42aac0, WitherRenderState arg1_m6a9e62513d42aac0, float arg2_m6a9e62513d42aac0) {
      super.extractRenderState(arg0_m6a9e62513d42aac0, arg1_m6a9e62513d42aac0, arg2_m6a9e62513d42aac0);
      int local4_1_m6a9e62513d42aac0 = arg0_m6a9e62513d42aac0.getInvulnerableTicks();
      arg1_m6a9e62513d42aac0.invulnerableTicks = local4_1_m6a9e62513d42aac0 > 0 ? local4_1_m6a9e62513d42aac0 - arg2_m6a9e62513d42aac0 : 0.0F;
      System.arraycopy(arg0_m6a9e62513d42aac0.getHeadXRots(), 0, arg1_m6a9e62513d42aac0.xHeadRots, 0, arg1_m6a9e62513d42aac0.xHeadRots.length);
      System.arraycopy(arg0_m6a9e62513d42aac0.getHeadYRots(), 0, arg1_m6a9e62513d42aac0.yHeadRots, 0, arg1_m6a9e62513d42aac0.yHeadRots.length);
      arg1_m6a9e62513d42aac0.isPowered = arg0_m6a9e62513d42aac0.isPowered();
   }

   protected int getBlockLightLevel(WitherBoss arg0_m555f87ec49097fc2, BlockPos arg1_m555f87ec49097fc2) {
      return 15;
   }

   public ResourceLocation getTextureLocation(WitherRenderState arg0_mc2128f3d91a0acb5) {
      int local2_1_mc2128f3d91a0acb5 = Mth.floor(arg0_mc2128f3d91a0acb5.invulnerableTicks);
      return local2_1_mc2128f3d91a0acb5 <= 0 || local2_1_mc2128f3d91a0acb5 <= 80 && local2_1_mc2128f3d91a0acb5 / 5 % 2 == 1
         ? WITHER_LOCATION
         : WITHER_INVULNERABLE_LOCATION;
   }

   public WitherRenderState createRenderState() {
      return new WitherRenderState();
   }
}
