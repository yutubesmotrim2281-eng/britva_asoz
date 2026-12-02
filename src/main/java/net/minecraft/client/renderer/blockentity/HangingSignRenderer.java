package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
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
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class HangingSignRenderer extends AbstractSignRenderer {
   private static final String PLANK = "plank";
   private static final String V_CHAINS = "vChains";
   private static final String NORMAL_CHAINS = "normalChains";
   private static final String CHAIN_L_1 = "chainL1";
   private static final String CHAIN_L_2 = "chainL2";
   private static final String CHAIN_R_1 = "chainR1";
   private static final String CHAIN_R_2 = "chainR2";
   private static final String BOARD = "board";
   private static final float MODEL_RENDER_SCALE = 1.0F;
   private static final float TEXT_RENDER_SCALE = 0.9F;
   private static final Vec3 TEXT_OFFSET = new Vec3(0.0, -0.32F, 0.073F);
   private final Map<HangingSignRenderer.ModelKey, Model> hangingSignModels;

   public static Model createSignModel(
      EntityModelSet arg0_m2825265354773c53, WoodType arg1_m2825265354773c53, HangingSignRenderer.AttachmentType arg2_m2825265354773c53
   ) {
      return new Model.Simple(
         arg0_m2825265354773c53.bakeLayer(ModelLayers.createHangingSignModelName(arg1_m2825265354773c53, arg2_m2825265354773c53)),
         RenderType::entityCutoutNoCull
      );
   }

   public static LayerDefinition createHangingSignLayer(HangingSignRenderer.AttachmentType arg0_m127e4c4fc7895005) {
      MeshDefinition local1_1_m127e4c4fc7895005 = new MeshDefinition();
      PartDefinition local2_2_m127e4c4fc7895005 = local1_1_m127e4c4fc7895005.getRoot();
      local2_2_m127e4c4fc7895005.addOrReplaceChild(
         "board", CubeListBuilder.create().texOffs(0, 12).addBox(-7.0F, 0.0F, -1.0F, 14.0F, 10.0F, 2.0F), PartPose.ZERO
      );
      if (arg0_m127e4c4fc7895005 == HangingSignRenderer.AttachmentType.WALL) {
         local2_2_m127e4c4fc7895005.addOrReplaceChild(
            "plank", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -2.0F, 16.0F, 2.0F, 4.0F), PartPose.ZERO
         );
      }

      if (arg0_m127e4c4fc7895005 == HangingSignRenderer.AttachmentType.WALL || arg0_m127e4c4fc7895005 == HangingSignRenderer.AttachmentType.CEILING) {
         PartDefinition local3_5_m127e4c4fc7895005 = local2_2_m127e4c4fc7895005.addOrReplaceChild("normalChains", CubeListBuilder.create(), PartPose.ZERO);
         local3_5_m127e4c4fc7895005.addOrReplaceChild(
            "chainL1",
            CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
         );
         local3_5_m127e4c4fc7895005.addOrReplaceChild(
            "chainL2",
            CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
         );
         local3_5_m127e4c4fc7895005.addOrReplaceChild(
            "chainR1",
            CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
         );
         local3_5_m127e4c4fc7895005.addOrReplaceChild(
            "chainR2",
            CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
         );
      }

      if (arg0_m127e4c4fc7895005 == HangingSignRenderer.AttachmentType.CEILING_MIDDLE) {
         local2_2_m127e4c4fc7895005.addOrReplaceChild(
            "vChains", CubeListBuilder.create().texOffs(14, 6).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 0.0F), PartPose.ZERO
         );
      }

      return LayerDefinition.create(local1_1_m127e4c4fc7895005, 64, 32);
   }

   @Override
   protected float getSignTextRenderScale() {
      return 0.9F;
   }

   @Override
   protected void translateSign(PoseStack arg0_m46c3cedb31fe2f7a, float arg1_m46c3cedb31fe2f7a, BlockState arg2_m46c3cedb31fe2f7a) {
      translateBase(arg0_m46c3cedb31fe2f7a, arg1_m46c3cedb31fe2f7a);
   }

   private static void translateBase(PoseStack arg0_mdf3d7549237ac73c, float arg1_mdf3d7549237ac73c) {
      arg0_mdf3d7549237ac73c.translate(0.5, 0.9375, 0.5);
      arg0_mdf3d7549237ac73c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg1_mdf3d7549237ac73c));
      arg0_mdf3d7549237ac73c.translate(0.0F, -0.3125F, 0.0F);
   }

   public static void renderInHand(
      PoseStack arg0_m0c9388246d0b3b31,
      MultiBufferSource arg1_m0c9388246d0b3b31,
      int arg2_m0c9388246d0b3b31,
      int arg3_m0c9388246d0b3b31,
      Model arg4_m0c9388246d0b3b31,
      Material arg5_m0c9388246d0b3b31
   ) {
      arg0_m0c9388246d0b3b31.pushPose();
      translateBase(arg0_m0c9388246d0b3b31, 0.0F);
      arg0_m0c9388246d0b3b31.scale(1.0F, -1.0F, -1.0F);
      VertexConsumer local6_1_m0c9388246d0b3b31 = arg5_m0c9388246d0b3b31.buffer(arg1_m0c9388246d0b3b31, arg4_m0c9388246d0b3b31::renderType);
      arg4_m0c9388246d0b3b31.renderToBuffer(arg0_m0c9388246d0b3b31, local6_1_m0c9388246d0b3b31, arg2_m0c9388246d0b3b31, arg3_m0c9388246d0b3b31);
      arg0_m0c9388246d0b3b31.popPose();
   }

   @Override
   protected Material getSignMaterial(WoodType arg0_md87acca0c5726286) {
      return Sheets.getHangingSignMaterial(arg0_md87acca0c5726286);
   }

   public HangingSignRenderer(BlockEntityRendererProvider.Context arg0_m053e72e8115f66ea) {
      super(arg0_m053e72e8115f66ea);
      Stream<HangingSignRenderer.ModelKey> local2_1_m053e72e8115f66ea = WoodType.values()
         .flatMap(
            arg0_mc7fa60d2d28de644 -> Arrays.stream(HangingSignRenderer.AttachmentType.values())
               .map(arg1_m92a37e38007d495f -> new HangingSignRenderer.ModelKey(arg0_mc7fa60d2d28de644, arg1_m92a37e38007d495f))
         );
      this.hangingSignModels = local2_1_m053e72e8115f66ea.collect(
         ImmutableMap.toImmutableMap(
            arg0_md9be22d7b51211a9 -> (HangingSignRenderer.ModelKey)arg0_md9be22d7b51211a9,
            arg1_mae82be6f3bfb1473 -> createSignModel(
               arg0_m053e72e8115f66ea.getModelSet(), arg1_mae82be6f3bfb1473.woodType, arg1_mae82be6f3bfb1473.attachmentType
            )
         )
      );
   }

   @Override
   protected Vec3 getTextOffset() {
      return TEXT_OFFSET;
   }

   @Override
   protected Model getSignModel(BlockState arg0_mc2a03c8579eb9039, WoodType arg1_mc2a03c8579eb9039) {
      HangingSignRenderer.AttachmentType local3_1_mc2a03c8579eb9039 = HangingSignRenderer.AttachmentType.byBlockState(arg0_mc2a03c8579eb9039);
      return this.hangingSignModels.get(new HangingSignRenderer.ModelKey(arg1_mc2a03c8579eb9039, local3_1_mc2a03c8579eb9039));
   }

   @Override
   protected float getSignModelRenderScale() {
      return 1.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public enum AttachmentType implements StringRepresentable {
      WALL("wall"),
      CEILING("ceiling"),
      CEILING_MIDDLE("ceiling_middle");

      private final String name;

      AttachmentType(String var3) {
         this.name = var3;
      }

      public static HangingSignRenderer.AttachmentType byBlockState(BlockState var0) {
         if (var0.getBlock() instanceof CeilingHangingSignBlock) {
            return var0.getValue(BlockStateProperties.ATTACHED) ? CEILING_MIDDLE : CEILING;
         } else {
            return WALL;
         }
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record ModelKey(WoodType woodType, HangingSignRenderer.AttachmentType attachmentType) {
   }
}
