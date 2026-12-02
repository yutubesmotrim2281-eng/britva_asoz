package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.WindChargeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WindChargeRenderer extends EntityRenderer<AbstractWindCharge, EntityRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/wind_charge.png");
   private final WindChargeModel model;

   protected float xOffset(float arg0_maf1f157ee6eefed7) {
      return arg0_maf1f157ee6eefed7 * 0.03F;
   }

   public WindChargeRenderer(EntityRendererProvider.Context arg0_me19f4de16f1599c6) {
      super(arg0_me19f4de16f1599c6);
      this.model = new WindChargeModel(arg0_me19f4de16f1599c6.bakeLayer(ModelLayers.WIND_CHARGE));
   }

   @Override
   public void render(
      EntityRenderState arg0_m189c780222ac6edb, PoseStack arg1_m189c780222ac6edb, MultiBufferSource arg2_m189c780222ac6edb, int arg3_m189c780222ac6edb
   ) {
      VertexConsumer local5_1_m189c780222ac6edb = arg2_m189c780222ac6edb.getBuffer(
         RenderType.breezeWind(TEXTURE_LOCATION, this.xOffset(arg0_m189c780222ac6edb.ageInTicks) % 1.0F, 0.0F)
      );
      this.model.setupAnim(arg0_m189c780222ac6edb);
      this.model.renderToBuffer(arg1_m189c780222ac6edb, local5_1_m189c780222ac6edb, arg3_m189c780222ac6edb, OverlayTexture.NO_OVERLAY);
      super.render(arg0_m189c780222ac6edb, arg1_m189c780222ac6edb, arg2_m189c780222ac6edb, arg3_m189c780222ac6edb);
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }
}
