package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class ConduitRenderer implements BlockEntityRenderer<ConduitBlockEntity> {
   public static final Material SHELL_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/conduit/base"));
   public static final Material ACTIVE_SHELL_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/conduit/cage"));
   public static final Material WIND_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/conduit/wind"));
   public static final Material VERTICAL_WIND_TEXTURE = new Material(
      TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/conduit/wind_vertical")
   );
   public static final Material OPEN_EYE_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/conduit/open_eye"));
   public static final Material CLOSED_EYE_TEXTURE = new Material(
      TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("entity/conduit/closed_eye")
   );
   private final ModelPart eye;
   private final ModelPart wind;
   private final ModelPart shell;
   private final ModelPart cage;
   private final BlockEntityRenderDispatcher renderer;

   public void render(
      ConduitBlockEntity arg0_mbe4e98711e5b29ef,
      float arg1_mbe4e98711e5b29ef,
      PoseStack arg2_mbe4e98711e5b29ef,
      MultiBufferSource arg3_mbe4e98711e5b29ef,
      int arg4_mbe4e98711e5b29ef,
      int arg5_mbe4e98711e5b29ef
   ) {
      float local7_1_mbe4e98711e5b29ef = arg0_mbe4e98711e5b29ef.tickCount + arg1_mbe4e98711e5b29ef;
      if (!arg0_mbe4e98711e5b29ef.isActive()) {
         float local8_2_mbe4e98711e5b29ef = arg0_mbe4e98711e5b29ef.getActiveRotation(0.0F);
         VertexConsumer local9_3_mbe4e98711e5b29ef = SHELL_TEXTURE.buffer(arg3_mbe4e98711e5b29ef, RenderType::entitySolid);
         arg2_mbe4e98711e5b29ef.pushPose();
         arg2_mbe4e98711e5b29ef.translate(0.5F, 0.5F, 0.5F);
         arg2_mbe4e98711e5b29ef.mulPose(new Quaternionf().rotationY(local8_2_mbe4e98711e5b29ef * (float) (Math.PI / 180.0)));
         this.shell.render(arg2_mbe4e98711e5b29ef, local9_3_mbe4e98711e5b29ef, arg4_mbe4e98711e5b29ef, arg5_mbe4e98711e5b29ef);
         arg2_mbe4e98711e5b29ef.popPose();
      } else {
         float local8_6_mbe4e98711e5b29ef = arg0_mbe4e98711e5b29ef.getActiveRotation(arg1_mbe4e98711e5b29ef) * (180.0F / (float)Math.PI);
         float local9_7_mbe4e98711e5b29ef = Mth.sin(local7_1_mbe4e98711e5b29ef * 0.1F) / 2.0F + 0.5F;
         local9_7_mbe4e98711e5b29ef = local9_7_mbe4e98711e5b29ef * local9_7_mbe4e98711e5b29ef + local9_7_mbe4e98711e5b29ef;
         arg2_mbe4e98711e5b29ef.pushPose();
         arg2_mbe4e98711e5b29ef.translate(0.5F, 0.3F + local9_7_mbe4e98711e5b29ef * 0.2F, 0.5F);
         Vector3f local10_8_mbe4e98711e5b29ef = new Vector3f(0.5F, 1.0F, 0.5F).normalize();
         arg2_mbe4e98711e5b29ef.mulPose(new Quaternionf().rotationAxis(local8_6_mbe4e98711e5b29ef * (float) (Math.PI / 180.0), local10_8_mbe4e98711e5b29ef));
         this.cage
            .render(
               arg2_mbe4e98711e5b29ef,
               ACTIVE_SHELL_TEXTURE.buffer(arg3_mbe4e98711e5b29ef, RenderType::entityCutoutNoCull),
               arg4_mbe4e98711e5b29ef,
               arg5_mbe4e98711e5b29ef
            );
         arg2_mbe4e98711e5b29ef.popPose();
         int local11_9_mbe4e98711e5b29ef = arg0_mbe4e98711e5b29ef.tickCount / 66 % 3;
         arg2_mbe4e98711e5b29ef.pushPose();
         arg2_mbe4e98711e5b29ef.translate(0.5F, 0.5F, 0.5F);
         if (local11_9_mbe4e98711e5b29ef == 1) {
            arg2_mbe4e98711e5b29ef.mulPose(new Quaternionf().rotationX((float) (Math.PI / 2)));
         } else if (local11_9_mbe4e98711e5b29ef == 2) {
            arg2_mbe4e98711e5b29ef.mulPose(new Quaternionf().rotationZ((float) (Math.PI / 2)));
         }

         VertexConsumer local12_14_mbe4e98711e5b29ef = (local11_9_mbe4e98711e5b29ef == 1 ? VERTICAL_WIND_TEXTURE : WIND_TEXTURE)
            .buffer(arg3_mbe4e98711e5b29ef, RenderType::entityCutoutNoCull);
         this.wind.render(arg2_mbe4e98711e5b29ef, local12_14_mbe4e98711e5b29ef, arg4_mbe4e98711e5b29ef, arg5_mbe4e98711e5b29ef);
         arg2_mbe4e98711e5b29ef.popPose();
         arg2_mbe4e98711e5b29ef.pushPose();
         arg2_mbe4e98711e5b29ef.translate(0.5F, 0.5F, 0.5F);
         arg2_mbe4e98711e5b29ef.scale(0.875F, 0.875F, 0.875F);
         arg2_mbe4e98711e5b29ef.mulPose(new Quaternionf().rotationXYZ((float) Math.PI, 0.0F, (float) Math.PI));
         this.wind.render(arg2_mbe4e98711e5b29ef, local12_14_mbe4e98711e5b29ef, arg4_mbe4e98711e5b29ef, arg5_mbe4e98711e5b29ef);
         arg2_mbe4e98711e5b29ef.popPose();
         Camera local13_15_mbe4e98711e5b29ef = this.renderer.camera;
         arg2_mbe4e98711e5b29ef.pushPose();
         arg2_mbe4e98711e5b29ef.translate(0.5F, 0.3F + local9_7_mbe4e98711e5b29ef * 0.2F, 0.5F);
         arg2_mbe4e98711e5b29ef.scale(0.5F, 0.5F, 0.5F);
         float local14_16_mbe4e98711e5b29ef = -local13_15_mbe4e98711e5b29ef.getYRot();
         arg2_mbe4e98711e5b29ef.mulPose(
            new Quaternionf()
               .rotationYXZ(
                  local14_16_mbe4e98711e5b29ef * (float) (Math.PI / 180.0), local13_15_mbe4e98711e5b29ef.getXRot() * (float) (Math.PI / 180.0), (float) Math.PI
               )
         );
         float local15_17_mbe4e98711e5b29ef = 1.3333334F;
         arg2_mbe4e98711e5b29ef.scale(1.3333334F, 1.3333334F, 1.3333334F);
         this.eye
            .render(
               arg2_mbe4e98711e5b29ef,
               (arg0_mbe4e98711e5b29ef.isHunting() ? OPEN_EYE_TEXTURE : CLOSED_EYE_TEXTURE).buffer(arg3_mbe4e98711e5b29ef, RenderType::entityCutoutNoCull),
               arg4_mbe4e98711e5b29ef,
               arg5_mbe4e98711e5b29ef
            );
         arg2_mbe4e98711e5b29ef.popPose();
      }
   }

   public ConduitRenderer(BlockEntityRendererProvider.Context arg0_m811d6a2c67f19cd4) {
      this.renderer = arg0_m811d6a2c67f19cd4.getBlockEntityRenderDispatcher();
      this.eye = arg0_m811d6a2c67f19cd4.bakeLayer(ModelLayers.CONDUIT_EYE);
      this.wind = arg0_m811d6a2c67f19cd4.bakeLayer(ModelLayers.CONDUIT_WIND);
      this.shell = arg0_m811d6a2c67f19cd4.bakeLayer(ModelLayers.CONDUIT_SHELL);
      this.cage = arg0_m811d6a2c67f19cd4.bakeLayer(ModelLayers.CONDUIT_CAGE);
   }

   public static LayerDefinition createEyeLayer() {
      MeshDefinition local0_0_m6f1820c794e55367 = new MeshDefinition();
      PartDefinition local1_1_m6f1820c794e55367 = local0_0_m6f1820c794e55367.getRoot();
      local1_1_m6f1820c794e55367.addOrReplaceChild(
         "eye", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.ZERO
      );
      return LayerDefinition.create(local0_0_m6f1820c794e55367, 16, 16);
   }

   public static LayerDefinition createWindLayer() {
      MeshDefinition local0_0_mdbba5e8a2a5ad298 = new MeshDefinition();
      PartDefinition local1_1_mdbba5e8a2a5ad298 = local0_0_mdbba5e8a2a5ad298.getRoot();
      local1_1_mdbba5e8a2a5ad298.addOrReplaceChild(
         "wind", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.ZERO
      );
      return LayerDefinition.create(local0_0_mdbba5e8a2a5ad298, 64, 32);
   }

   public static LayerDefinition createShellLayer() {
      MeshDefinition local0_0_ma25627bef3ab0531 = new MeshDefinition();
      PartDefinition local1_1_ma25627bef3ab0531 = local0_0_ma25627bef3ab0531.getRoot();
      local1_1_ma25627bef3ab0531.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
      return LayerDefinition.create(local0_0_ma25627bef3ab0531, 32, 16);
   }

   public static LayerDefinition createCageLayer() {
      MeshDefinition local0_0_ma12b0f07b400545d = new MeshDefinition();
      PartDefinition local1_1_ma12b0f07b400545d = local0_0_ma12b0f07b400545d.getRoot();
      local1_1_ma12b0f07b400545d.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      return LayerDefinition.create(local0_0_ma12b0f07b400545d, 32, 16);
   }
}
