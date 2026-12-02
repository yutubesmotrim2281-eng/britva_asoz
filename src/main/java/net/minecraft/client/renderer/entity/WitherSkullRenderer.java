package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.WitherSkullRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WitherSkullRenderer extends EntityRenderer<WitherSkull, WitherSkullRenderState> {
   private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation WITHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither.png");
   private final SkullModel model;

   public void extractRenderState(WitherSkull arg0_m0f2df96dbd2fc98b, WitherSkullRenderState arg1_m0f2df96dbd2fc98b, float arg2_m0f2df96dbd2fc98b) {
      super.extractRenderState(arg0_m0f2df96dbd2fc98b, arg1_m0f2df96dbd2fc98b, arg2_m0f2df96dbd2fc98b);
      arg1_m0f2df96dbd2fc98b.isDangerous = arg0_m0f2df96dbd2fc98b.isDangerous();
      arg1_m0f2df96dbd2fc98b.yRot = arg0_m0f2df96dbd2fc98b.getYRot(arg2_m0f2df96dbd2fc98b);
      arg1_m0f2df96dbd2fc98b.xRot = arg0_m0f2df96dbd2fc98b.getXRot(arg2_m0f2df96dbd2fc98b);
   }

   public static LayerDefinition createSkullLayer() {
      MeshDefinition local0_0_m17c4f4e3a83721ed = new MeshDefinition();
      PartDefinition local1_1_m17c4f4e3a83721ed = local0_0_m17c4f4e3a83721ed.getRoot();
      local1_1_m17c4f4e3a83721ed.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 35).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      return LayerDefinition.create(local0_0_m17c4f4e3a83721ed, 64, 64);
   }

   public void render(
      WitherSkullRenderState arg0_m1fb1debddf3c1398, PoseStack arg1_m1fb1debddf3c1398, MultiBufferSource arg2_m1fb1debddf3c1398, int arg3_m1fb1debddf3c1398
   ) {
      arg1_m1fb1debddf3c1398.pushPose();
      arg1_m1fb1debddf3c1398.scale(-1.0F, -1.0F, 1.0F);
      VertexConsumer local5_1_m1fb1debddf3c1398 = arg2_m1fb1debddf3c1398.getBuffer(this.model.renderType(this.getTextureLocation(arg0_m1fb1debddf3c1398)));
      this.model.setupAnim(0.0F, arg0_m1fb1debddf3c1398.yRot, arg0_m1fb1debddf3c1398.xRot);
      this.model.renderToBuffer(arg1_m1fb1debddf3c1398, local5_1_m1fb1debddf3c1398, arg3_m1fb1debddf3c1398, OverlayTexture.NO_OVERLAY);
      arg1_m1fb1debddf3c1398.popPose();
      super.render(arg0_m1fb1debddf3c1398, arg1_m1fb1debddf3c1398, arg2_m1fb1debddf3c1398, arg3_m1fb1debddf3c1398);
   }

   private ResourceLocation getTextureLocation(WitherSkullRenderState arg0_mb13f9b278b9bd75f) {
      return arg0_mb13f9b278b9bd75f.isDangerous ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
   }

   protected int getBlockLightLevel(WitherSkull arg0_m5bd79828ca284c3e, BlockPos arg1_m5bd79828ca284c3e) {
      return 15;
   }

   public WitherSkullRenderState createRenderState() {
      return new WitherSkullRenderState();
   }

   public WitherSkullRenderer(EntityRendererProvider.Context arg0_m5068dc87cdb0a691) {
      super(arg0_m5068dc87cdb0a691);
      this.model = new SkullModel(arg0_m5068dc87cdb0a691.bakeLayer(ModelLayers.WITHER_SKULL));
   }
}
