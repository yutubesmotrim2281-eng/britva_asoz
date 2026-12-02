package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class BedRenderer implements BlockEntityRenderer<BedBlockEntity> {
   private final Model headModel;
   private final Model footModel;

   public BedRenderer(BlockEntityRendererProvider.Context arg0_mde4ef63f93aacb1d) {
      this(arg0_mde4ef63f93aacb1d.getModelSet());
   }

   public void renderInHand(
      PoseStack arg0_m25039219498701f3,
      MultiBufferSource arg1_m25039219498701f3,
      int arg2_m25039219498701f3,
      int arg3_m25039219498701f3,
      Material arg4_m25039219498701f3
   ) {
      this.renderPiece(
         arg0_m25039219498701f3,
         arg1_m25039219498701f3,
         this.headModel,
         Direction.SOUTH,
         arg4_m25039219498701f3,
         arg2_m25039219498701f3,
         arg3_m25039219498701f3,
         false
      );
      this.renderPiece(
         arg0_m25039219498701f3,
         arg1_m25039219498701f3,
         this.footModel,
         Direction.SOUTH,
         arg4_m25039219498701f3,
         arg2_m25039219498701f3,
         arg3_m25039219498701f3,
         true
      );
   }

   private void renderPiece(
      PoseStack arg0_m8cd7622b95e8c4a8,
      MultiBufferSource arg1_m8cd7622b95e8c4a8,
      Model arg2_m8cd7622b95e8c4a8,
      Direction arg3_m8cd7622b95e8c4a8,
      Material arg4_m8cd7622b95e8c4a8,
      int arg5_m8cd7622b95e8c4a8,
      int arg6_m8cd7622b95e8c4a8,
      boolean arg7_m8cd7622b95e8c4a8
   ) {
      arg0_m8cd7622b95e8c4a8.pushPose();
      arg0_m8cd7622b95e8c4a8.translate(0.0F, 0.5625F, arg7_m8cd7622b95e8c4a8 ? -1.0F : 0.0F);
      arg0_m8cd7622b95e8c4a8.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
      arg0_m8cd7622b95e8c4a8.translate(0.5F, 0.5F, 0.5F);
      arg0_m8cd7622b95e8c4a8.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F + arg3_m8cd7622b95e8c4a8.toYRot()));
      arg0_m8cd7622b95e8c4a8.translate(-0.5F, -0.5F, -0.5F);
      VertexConsumer local9_3_m8cd7622b95e8c4a8 = arg4_m8cd7622b95e8c4a8.buffer(arg1_m8cd7622b95e8c4a8, RenderType::entitySolid);
      arg2_m8cd7622b95e8c4a8.renderToBuffer(arg0_m8cd7622b95e8c4a8, local9_3_m8cd7622b95e8c4a8, arg5_m8cd7622b95e8c4a8, arg6_m8cd7622b95e8c4a8);
      arg0_m8cd7622b95e8c4a8.popPose();
   }

   public void render(
      BedBlockEntity arg0_m7f1ee926059cc64a,
      float arg1_m7f1ee926059cc64a,
      PoseStack arg2_m7f1ee926059cc64a,
      MultiBufferSource arg3_m7f1ee926059cc64a,
      int arg4_m7f1ee926059cc64a,
      int arg5_m7f1ee926059cc64a
   ) {
      Level local7_1_m7f1ee926059cc64a = arg0_m7f1ee926059cc64a.getLevel();
      if (local7_1_m7f1ee926059cc64a != null) {
         Material local8_2_m7f1ee926059cc64a = Sheets.getBedMaterial(arg0_m7f1ee926059cc64a.getColor());
         BlockState local9_3_m7f1ee926059cc64a = arg0_m7f1ee926059cc64a.getBlockState();
         DoubleBlockCombiner.NeighborCombineResult<? extends BedBlockEntity> local10_4_m7f1ee926059cc64a = DoubleBlockCombiner.combineWithNeigbour(
            BlockEntityType.BED,
            BedBlock::getBlockType,
            BedBlock::getConnectedDirection,
            ChestBlock.FACING,
            local9_3_m7f1ee926059cc64a,
            local7_1_m7f1ee926059cc64a,
            arg0_m7f1ee926059cc64a.getBlockPos(),
            (arg0_md0b946ecdcf86418, arg1_md0b946ecdcf86418) -> false
         );
         int local11_5_m7f1ee926059cc64a = local10_4_m7f1ee926059cc64a.apply(new BrightnessCombiner<>()).get(arg4_m7f1ee926059cc64a);
         this.renderPiece(
            arg2_m7f1ee926059cc64a,
            arg3_m7f1ee926059cc64a,
            local9_3_m7f1ee926059cc64a.getValue(BedBlock.PART) == BedPart.HEAD ? this.headModel : this.footModel,
            local9_3_m7f1ee926059cc64a.getValue(BedBlock.FACING),
            local8_2_m7f1ee926059cc64a,
            local11_5_m7f1ee926059cc64a,
            arg5_m7f1ee926059cc64a,
            false
         );
      }
   }

   public static LayerDefinition createHeadLayer() {
      MeshDefinition local0_0_m32782b8725f2c052 = new MeshDefinition();
      PartDefinition local1_1_m32782b8725f2c052 = local0_0_m32782b8725f2c052.getRoot();
      local1_1_m32782b8725f2c052.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 6.0F), PartPose.ZERO);
      local1_1_m32782b8725f2c052.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(50, 6).addBox(0.0F, 6.0F, 0.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, (float) (Math.PI / 2))
      );
      local1_1_m32782b8725f2c052.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(50, 18).addBox(-16.0F, 6.0F, 0.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, (float) Math.PI)
      );
      return LayerDefinition.create(local0_0_m32782b8725f2c052, 64, 64);
   }

   public static LayerDefinition createFootLayer() {
      MeshDefinition local0_0_m939b4d5b68a99b97 = new MeshDefinition();
      PartDefinition local1_1_m939b4d5b68a99b97 = local0_0_m939b4d5b68a99b97.getRoot();
      local1_1_m939b4d5b68a99b97.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 6.0F), PartPose.ZERO);
      local1_1_m939b4d5b68a99b97.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(50, 0).addBox(0.0F, 6.0F, -16.0F, 3.0F, 3.0F, 3.0F), PartPose.rotation((float) (Math.PI / 2), 0.0F, 0.0F)
      );
      local1_1_m939b4d5b68a99b97.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(50, 12).addBox(-16.0F, 6.0F, -16.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, (float) (Math.PI * 3.0 / 2.0))
      );
      return LayerDefinition.create(local0_0_m939b4d5b68a99b97, 64, 64);
   }

   public BedRenderer(EntityModelSet arg0_mad70d14863747a7d) {
      this.headModel = new Model.Simple(arg0_mad70d14863747a7d.bakeLayer(ModelLayers.BED_HEAD), RenderType::entitySolid);
      this.footModel = new Model.Simple(arg0_mad70d14863747a7d.bakeLayer(ModelLayers.BED_FOOT), RenderType::entitySolid);
   }
}
