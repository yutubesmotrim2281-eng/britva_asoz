package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class SignRenderer extends AbstractSignRenderer {
   private static final float RENDER_SCALE = 0.6666667F;
   private static final Vec3 TEXT_OFFSET = new Vec3(0.0, 0.33333334F, 0.046666667F);
   private final Map<WoodType, SignRenderer.Models> signModels;

   @Override
   protected void translateSign(PoseStack arg0_m9cf5fda0ad1099d9, float arg1_m9cf5fda0ad1099d9, BlockState arg2_m9cf5fda0ad1099d9) {
      translateBase(arg0_m9cf5fda0ad1099d9, arg1_m9cf5fda0ad1099d9);
      if (!(arg2_m9cf5fda0ad1099d9.getBlock() instanceof StandingSignBlock)) {
         arg0_m9cf5fda0ad1099d9.translate(0.0F, -0.3125F, -0.4375F);
      }
   }

   private static void translateBase(PoseStack arg0_m77936e4d0a1ddfd8, float arg1_m77936e4d0a1ddfd8) {
      arg0_m77936e4d0a1ddfd8.translate(0.5F, 0.5F, 0.5F);
      arg0_m77936e4d0a1ddfd8.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg1_m77936e4d0a1ddfd8));
   }

   public SignRenderer(BlockEntityRendererProvider.Context arg0_m14a46413e5d3312d) {
      super(arg0_m14a46413e5d3312d);
      this.signModels = WoodType.values()
         .collect(
            ImmutableMap.toImmutableMap(
               arg0_m4acd88f32a9f83e6 -> (WoodType)arg0_m4acd88f32a9f83e6,
               arg1_m44c0933291ec30cb -> new SignRenderer.Models(
                  createSignModel(arg0_m14a46413e5d3312d.getModelSet(), arg1_m44c0933291ec30cb, true),
                  createSignModel(arg0_m14a46413e5d3312d.getModelSet(), arg1_m44c0933291ec30cb, false)
               )
            )
         );
   }

   @Override
   protected float getSignModelRenderScale() {
      return 0.6666667F;
   }

   public static void renderInHand(
      PoseStack arg0_m6ef1ac2e321737d6,
      MultiBufferSource arg1_m6ef1ac2e321737d6,
      int arg2_m6ef1ac2e321737d6,
      int arg3_m6ef1ac2e321737d6,
      Model arg4_m6ef1ac2e321737d6,
      Material arg5_m6ef1ac2e321737d6
   ) {
      arg0_m6ef1ac2e321737d6.pushPose();
      translateBase(arg0_m6ef1ac2e321737d6, 0.0F);
      arg0_m6ef1ac2e321737d6.scale(0.6666667F, -0.6666667F, -0.6666667F);
      VertexConsumer local6_1_m6ef1ac2e321737d6 = arg5_m6ef1ac2e321737d6.buffer(arg1_m6ef1ac2e321737d6, arg4_m6ef1ac2e321737d6::renderType);
      arg4_m6ef1ac2e321737d6.renderToBuffer(arg0_m6ef1ac2e321737d6, local6_1_m6ef1ac2e321737d6, arg2_m6ef1ac2e321737d6, arg3_m6ef1ac2e321737d6);
      arg0_m6ef1ac2e321737d6.popPose();
   }

   @Override
   protected Vec3 getTextOffset() {
      return TEXT_OFFSET;
   }

   @Override
   protected Model getSignModel(BlockState arg0_m18ea1f1132e69342, WoodType arg1_m18ea1f1132e69342) {
      SignRenderer.Models local3_1_m18ea1f1132e69342 = this.signModels.get(arg1_m18ea1f1132e69342);
      return arg0_m18ea1f1132e69342.getBlock() instanceof StandingSignBlock ? local3_1_m18ea1f1132e69342.standing() : local3_1_m18ea1f1132e69342.wall();
   }

   @Override
   protected Material getSignMaterial(WoodType arg0_mb40e16eace9bccc7) {
      return Sheets.getSignMaterial(arg0_mb40e16eace9bccc7);
   }

   public static LayerDefinition createSignLayer(boolean arg0_md45419a748b882a5) {
      MeshDefinition local1_1_md45419a748b882a5 = new MeshDefinition();
      PartDefinition local2_2_md45419a748b882a5 = local1_1_md45419a748b882a5.getRoot();
      local2_2_md45419a748b882a5.addOrReplaceChild(
         "sign", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F), PartPose.ZERO
      );
      if (arg0_md45419a748b882a5) {
         local2_2_md45419a748b882a5.addOrReplaceChild(
            "stick", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.ZERO
         );
      }

      return LayerDefinition.create(local1_1_md45419a748b882a5, 64, 32);
   }

   public static Model createSignModel(EntityModelSet arg0_m04dcca68fbe73231, WoodType arg1_m04dcca68fbe73231, boolean arg2_m04dcca68fbe73231) {
      ModelLayerLocation local3_3_m04dcca68fbe73231 = arg2_m04dcca68fbe73231
         ? ModelLayers.createStandingSignModelName(arg1_m04dcca68fbe73231)
         : ModelLayers.createWallSignModelName(arg1_m04dcca68fbe73231);
      return new Model.Simple(arg0_m04dcca68fbe73231.bakeLayer(local3_3_m04dcca68fbe73231), RenderType::entityCutoutNoCull);
   }

   @Override
   protected float getSignTextRenderScale() {
      return 0.6666667F;
   }

   @OnlyIn(Dist.CLIENT)
   record Models(Model standing, Model wall) {
   }
}
