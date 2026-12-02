package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.client.model.geom.EntityModelSet;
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
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class DecoratedPotRenderer implements BlockEntityRenderer<DecoratedPotBlockEntity> {
   private static final String NECK = "neck";
   private static final String FRONT = "front";
   private static final String BACK = "back";
   private static final String LEFT = "left";
   private static final String RIGHT = "right";
   private static final String TOP = "top";
   private static final String BOTTOM = "bottom";
   private final ModelPart neck;
   private final ModelPart frontSide;
   private final ModelPart backSide;
   private final ModelPart leftSide;
   private final ModelPart rightSide;
   private final ModelPart top;
   private final ModelPart bottom;
   private static final float WOBBLE_AMPLITUDE = 0.125F;

   private static Material getSideMaterial(Optional<Item> arg0_m6dfaebc8836f0289) {
      if (arg0_m6dfaebc8836f0289.isPresent()) {
         Material local1_1_m6dfaebc8836f0289 = Sheets.getDecoratedPotMaterial(DecoratedPotPatterns.getPatternFromItem(arg0_m6dfaebc8836f0289.get()));
         if (local1_1_m6dfaebc8836f0289 != null) {
            return local1_1_m6dfaebc8836f0289;
         }
      }

      return Sheets.DECORATED_POT_SIDE;
   }

   public DecoratedPotRenderer(EntityModelSet arg0_mc1ece1907ada1a22) {
      ModelPart local2_1_mc1ece1907ada1a22 = arg0_mc1ece1907ada1a22.bakeLayer(ModelLayers.DECORATED_POT_BASE);
      this.neck = local2_1_mc1ece1907ada1a22.getChild("neck");
      this.top = local2_1_mc1ece1907ada1a22.getChild("top");
      this.bottom = local2_1_mc1ece1907ada1a22.getChild("bottom");
      ModelPart local3_2_mc1ece1907ada1a22 = arg0_mc1ece1907ada1a22.bakeLayer(ModelLayers.DECORATED_POT_SIDES);
      this.frontSide = local3_2_mc1ece1907ada1a22.getChild("front");
      this.backSide = local3_2_mc1ece1907ada1a22.getChild("back");
      this.leftSide = local3_2_mc1ece1907ada1a22.getChild("left");
      this.rightSide = local3_2_mc1ece1907ada1a22.getChild("right");
   }

   private void renderSide(
      ModelPart arg0_m65b4561ca19e555f,
      PoseStack arg1_m65b4561ca19e555f,
      MultiBufferSource arg2_m65b4561ca19e555f,
      int arg3_m65b4561ca19e555f,
      int arg4_m65b4561ca19e555f,
      Material arg5_m65b4561ca19e555f
   ) {
      arg0_m65b4561ca19e555f.render(
         arg1_m65b4561ca19e555f, arg5_m65b4561ca19e555f.buffer(arg2_m65b4561ca19e555f, RenderType::entitySolid), arg3_m65b4561ca19e555f, arg4_m65b4561ca19e555f
      );
   }

   public static LayerDefinition createSidesLayer() {
      MeshDefinition local0_0_mafbc7efa57b7c4ed = new MeshDefinition();
      PartDefinition local1_1_mafbc7efa57b7c4ed = local0_0_mafbc7efa57b7c4ed.getRoot();
      CubeListBuilder local2_2_mafbc7efa57b7c4ed = CubeListBuilder.create()
         .texOffs(1, 0)
         .addBox(0.0F, 0.0F, 0.0F, 14.0F, 16.0F, 0.0F, EnumSet.of(Direction.NORTH));
      local1_1_mafbc7efa57b7c4ed.addOrReplaceChild(
         "back", local2_2_mafbc7efa57b7c4ed, PartPose.offsetAndRotation(15.0F, 16.0F, 1.0F, 0.0F, 0.0F, (float) Math.PI)
      );
      local1_1_mafbc7efa57b7c4ed.addOrReplaceChild(
         "left", local2_2_mafbc7efa57b7c4ed, PartPose.offsetAndRotation(1.0F, 16.0F, 1.0F, 0.0F, (float) (-Math.PI / 2), (float) Math.PI)
      );
      local1_1_mafbc7efa57b7c4ed.addOrReplaceChild(
         "right", local2_2_mafbc7efa57b7c4ed, PartPose.offsetAndRotation(15.0F, 16.0F, 15.0F, 0.0F, (float) (Math.PI / 2), (float) Math.PI)
      );
      local1_1_mafbc7efa57b7c4ed.addOrReplaceChild(
         "front", local2_2_mafbc7efa57b7c4ed, PartPose.offsetAndRotation(1.0F, 16.0F, 15.0F, (float) Math.PI, 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_mafbc7efa57b7c4ed, 16, 16);
   }

   public static LayerDefinition createBaseLayer() {
      MeshDefinition local0_0_m4609c233f4d36309 = new MeshDefinition();
      PartDefinition local1_1_m4609c233f4d36309 = local0_0_m4609c233f4d36309.getRoot();
      CubeDeformation local2_2_m4609c233f4d36309 = new CubeDeformation(0.2F);
      CubeDeformation local3_3_m4609c233f4d36309 = new CubeDeformation(-0.1F);
      local1_1_m4609c233f4d36309.addOrReplaceChild(
         "neck",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(4.0F, 17.0F, 4.0F, 8.0F, 3.0F, 8.0F, local3_3_m4609c233f4d36309)
            .texOffs(0, 5)
            .addBox(5.0F, 20.0F, 5.0F, 6.0F, 1.0F, 6.0F, local2_2_m4609c233f4d36309),
         PartPose.offsetAndRotation(0.0F, 37.0F, 16.0F, (float) Math.PI, 0.0F, 0.0F)
      );
      CubeListBuilder local4_4_m4609c233f4d36309 = CubeListBuilder.create().texOffs(-14, 13).addBox(0.0F, 0.0F, 0.0F, 14.0F, 0.0F, 14.0F);
      local1_1_m4609c233f4d36309.addOrReplaceChild("top", local4_4_m4609c233f4d36309, PartPose.offsetAndRotation(1.0F, 16.0F, 1.0F, 0.0F, 0.0F, 0.0F));
      local1_1_m4609c233f4d36309.addOrReplaceChild("bottom", local4_4_m4609c233f4d36309, PartPose.offsetAndRotation(1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(local0_0_m4609c233f4d36309, 32, 32);
   }

   public void renderInHand(
      PoseStack arg0_mc8816508b32f1818,
      MultiBufferSource arg1_mc8816508b32f1818,
      int arg2_mc8816508b32f1818,
      int arg3_mc8816508b32f1818,
      PotDecorations arg4_mc8816508b32f1818
   ) {
      this.render(arg0_mc8816508b32f1818, arg1_mc8816508b32f1818, arg2_mc8816508b32f1818, arg3_mc8816508b32f1818, arg4_mc8816508b32f1818);
   }

   public void render(
      DecoratedPotBlockEntity arg0_mabc5ee9f36c52c98,
      float arg1_mabc5ee9f36c52c98,
      PoseStack arg2_mabc5ee9f36c52c98,
      MultiBufferSource arg3_mabc5ee9f36c52c98,
      int arg4_mabc5ee9f36c52c98,
      int arg5_mabc5ee9f36c52c98
   ) {
      arg2_mabc5ee9f36c52c98.pushPose();
      Direction local7_1_mabc5ee9f36c52c98 = arg0_mabc5ee9f36c52c98.getDirection();
      arg2_mabc5ee9f36c52c98.translate(0.5, 0.0, 0.5);
      arg2_mabc5ee9f36c52c98.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - local7_1_mabc5ee9f36c52c98.toYRot()));
      arg2_mabc5ee9f36c52c98.translate(-0.5, 0.0, -0.5);
      DecoratedPotBlockEntity.WobbleStyle local8_2_mabc5ee9f36c52c98 = arg0_mabc5ee9f36c52c98.lastWobbleStyle;
      if (local8_2_mabc5ee9f36c52c98 != null && arg0_mabc5ee9f36c52c98.getLevel() != null) {
         float local9_3_mabc5ee9f36c52c98 = (
               (float)(arg0_mabc5ee9f36c52c98.getLevel().getGameTime() - arg0_mabc5ee9f36c52c98.wobbleStartedAtTick) + arg1_mabc5ee9f36c52c98
            )
            / local8_2_mabc5ee9f36c52c98.duration;
         if (local9_3_mabc5ee9f36c52c98 >= 0.0F && local9_3_mabc5ee9f36c52c98 <= 1.0F) {
            if (local8_2_mabc5ee9f36c52c98 == DecoratedPotBlockEntity.WobbleStyle.POSITIVE) {
               float local10_4_mabc5ee9f36c52c98 = 0.015625F;
               float local11_5_mabc5ee9f36c52c98 = local9_3_mabc5ee9f36c52c98 * (float) (Math.PI * 2);
               float local12_6_mabc5ee9f36c52c98 = -1.5F * (Mth.cos(local11_5_mabc5ee9f36c52c98) + 0.5F) * Mth.sin(local11_5_mabc5ee9f36c52c98 / 2.0F);
               arg2_mabc5ee9f36c52c98.rotateAround(com.mojang.math.Axis.XP.rotation(local12_6_mabc5ee9f36c52c98 * 0.015625F), 0.5F, 0.0F, 0.5F);
               float local13_7_mabc5ee9f36c52c98 = Mth.sin(local11_5_mabc5ee9f36c52c98);
               arg2_mabc5ee9f36c52c98.rotateAround(com.mojang.math.Axis.ZP.rotation(local13_7_mabc5ee9f36c52c98 * 0.015625F), 0.5F, 0.0F, 0.5F);
            } else {
               float local10_10_mabc5ee9f36c52c98 = Mth.sin(-local9_3_mabc5ee9f36c52c98 * 3.0F * (float) Math.PI) * 0.125F;
               float local11_11_mabc5ee9f36c52c98 = 1.0F - local9_3_mabc5ee9f36c52c98;
               arg2_mabc5ee9f36c52c98.rotateAround(com.mojang.math.Axis.YP.rotation(local10_10_mabc5ee9f36c52c98 * local11_11_mabc5ee9f36c52c98), 0.5F, 0.0F, 0.5F);
            }
         }
      }

      this.render(arg2_mabc5ee9f36c52c98, arg3_mabc5ee9f36c52c98, arg4_mabc5ee9f36c52c98, arg5_mabc5ee9f36c52c98, arg0_mabc5ee9f36c52c98.getDecorations());
      arg2_mabc5ee9f36c52c98.popPose();
   }

   private void render(
      PoseStack arg0_mf035d960a28035f4,
      MultiBufferSource arg1_mf035d960a28035f4,
      int arg2_mf035d960a28035f4,
      int arg3_mf035d960a28035f4,
      PotDecorations arg4_mf035d960a28035f4
   ) {
      VertexConsumer local6_1_mf035d960a28035f4 = Sheets.DECORATED_POT_BASE.buffer(arg1_mf035d960a28035f4, RenderType::entitySolid);
      this.neck.render(arg0_mf035d960a28035f4, local6_1_mf035d960a28035f4, arg2_mf035d960a28035f4, arg3_mf035d960a28035f4);
      this.top.render(arg0_mf035d960a28035f4, local6_1_mf035d960a28035f4, arg2_mf035d960a28035f4, arg3_mf035d960a28035f4);
      this.bottom.render(arg0_mf035d960a28035f4, local6_1_mf035d960a28035f4, arg2_mf035d960a28035f4, arg3_mf035d960a28035f4);
      this.renderSide(
         this.frontSide,
         arg0_mf035d960a28035f4,
         arg1_mf035d960a28035f4,
         arg2_mf035d960a28035f4,
         arg3_mf035d960a28035f4,
         getSideMaterial(arg4_mf035d960a28035f4.front())
      );
      this.renderSide(
         this.backSide,
         arg0_mf035d960a28035f4,
         arg1_mf035d960a28035f4,
         arg2_mf035d960a28035f4,
         arg3_mf035d960a28035f4,
         getSideMaterial(arg4_mf035d960a28035f4.back())
      );
      this.renderSide(
         this.leftSide,
         arg0_mf035d960a28035f4,
         arg1_mf035d960a28035f4,
         arg2_mf035d960a28035f4,
         arg3_mf035d960a28035f4,
         getSideMaterial(arg4_mf035d960a28035f4.left())
      );
      this.renderSide(
         this.rightSide,
         arg0_mf035d960a28035f4,
         arg1_mf035d960a28035f4,
         arg2_mf035d960a28035f4,
         arg3_mf035d960a28035f4,
         getSideMaterial(arg4_mf035d960a28035f4.right())
      );
   }

   public DecoratedPotRenderer(BlockEntityRendererProvider.Context arg0_m040faf5325e217d8) {
      this(arg0_m040faf5325e217d8.getModelSet());
   }
}
