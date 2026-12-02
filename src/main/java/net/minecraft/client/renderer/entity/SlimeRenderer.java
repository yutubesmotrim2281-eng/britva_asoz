package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Slime;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SlimeRenderer extends MobRenderer<Slime, SlimeRenderState, SlimeModel> {
   public static final ResourceLocation SLIME_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/slime/slime.png");

   public SlimeRenderState createRenderState() {
      return new SlimeRenderState();
   }

   public SlimeRenderer(EntityRendererProvider.Context arg0_md8d2e8149c5a06c8) {
      super(arg0_md8d2e8149c5a06c8, new SlimeModel(arg0_md8d2e8149c5a06c8.bakeLayer(ModelLayers.SLIME)), 0.25F);
      this.addLayer(new SlimeOuterLayer(this, arg0_md8d2e8149c5a06c8.getModelSet()));
   }

   protected float getShadowRadius(SlimeRenderState arg0_m8bbe6b5d2ffb256c) {
      return arg0_m8bbe6b5d2ffb256c.size * 0.25F;
   }

   public void extractRenderState(Slime arg0_mfa80ccba76eef502, SlimeRenderState arg1_mfa80ccba76eef502, float arg2_mfa80ccba76eef502) {
      super.extractRenderState(arg0_mfa80ccba76eef502, arg1_mfa80ccba76eef502, arg2_mfa80ccba76eef502);
      arg1_mfa80ccba76eef502.squish = Mth.lerp(arg2_mfa80ccba76eef502, arg0_mfa80ccba76eef502.oSquish, arg0_mfa80ccba76eef502.squish);
      arg1_mfa80ccba76eef502.size = arg0_mfa80ccba76eef502.getSize();
   }

   protected void scale(SlimeRenderState arg0_mb09468ac300d9894, PoseStack arg1_mb09468ac300d9894) {
      float local3_1_mb09468ac300d9894 = 0.999F;
      arg1_mb09468ac300d9894.scale(0.999F, 0.999F, 0.999F);
      arg1_mb09468ac300d9894.translate(0.0F, 0.001F, 0.0F);
      float local4_2_mb09468ac300d9894 = arg0_mb09468ac300d9894.size;
      float local5_3_mb09468ac300d9894 = arg0_mb09468ac300d9894.squish / (local4_2_mb09468ac300d9894 * 0.5F + 1.0F);
      float local6_4_mb09468ac300d9894 = 1.0F / (local5_3_mb09468ac300d9894 + 1.0F);
      arg1_mb09468ac300d9894.scale(
         local6_4_mb09468ac300d9894 * local4_2_mb09468ac300d9894,
         1.0F / local6_4_mb09468ac300d9894 * local4_2_mb09468ac300d9894,
         local6_4_mb09468ac300d9894 * local4_2_mb09468ac300d9894
      );
   }

   public ResourceLocation getTextureLocation(SlimeRenderState arg0_mf7df67de1856cfad) {
      return SLIME_LOCATION;
   }
}
