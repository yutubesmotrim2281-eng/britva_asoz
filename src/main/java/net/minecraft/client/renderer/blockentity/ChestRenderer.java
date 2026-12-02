package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Calendar;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<T> {
   private final ChestModel singleModel;
   private final ChestModel doubleLeftModel;
   private final ChestModel doubleRightModel;
   private final boolean xmasTextures = xmasTextures();

   @Override
   public void render(
      T arg0_m12917c57e723432e,
      float arg1_m12917c57e723432e,
      PoseStack arg2_m12917c57e723432e,
      MultiBufferSource arg3_m12917c57e723432e,
      int arg4_m12917c57e723432e,
      int arg5_m12917c57e723432e
   ) {
      Level local7_1_m12917c57e723432e = arg0_m12917c57e723432e.getLevel();
      boolean local8_4_m12917c57e723432e = local7_1_m12917c57e723432e != null;
      BlockState local9_7_m12917c57e723432e = local8_4_m12917c57e723432e
         ? arg0_m12917c57e723432e.getBlockState()
         : Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
      ChestType local10_10_m12917c57e723432e = local9_7_m12917c57e723432e.hasProperty(ChestBlock.TYPE)
         ? local9_7_m12917c57e723432e.getValue(ChestBlock.TYPE)
         : ChestType.SINGLE;
      if (local9_7_m12917c57e723432e.getBlock() instanceof AbstractChestBlock<?> local11_11_m12917c57e723432e) {
         boolean local12_14_m12917c57e723432e = local10_10_m12917c57e723432e != ChestType.SINGLE;
         arg2_m12917c57e723432e.pushPose();
         float local13_15_m12917c57e723432e = local9_7_m12917c57e723432e.getValue(ChestBlock.FACING).toYRot();
         arg2_m12917c57e723432e.translate(0.5F, 0.5F, 0.5F);
         arg2_m12917c57e723432e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-local13_15_m12917c57e723432e));
         arg2_m12917c57e723432e.translate(-0.5F, -0.5F, -0.5F);
         DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> local14_16_m12917c57e723432e;
         if (local8_4_m12917c57e723432e) {
            local14_16_m12917c57e723432e = local11_11_m12917c57e723432e.combine(
               local9_7_m12917c57e723432e, local7_1_m12917c57e723432e, arg0_m12917c57e723432e.getBlockPos(), true
            );
         } else {
            local14_16_m12917c57e723432e = DoubleBlockCombiner.Combiner::acceptNone;
         }

         float local15_19_m12917c57e723432e = local14_16_m12917c57e723432e.apply(ChestBlock.opennessCombiner(arg0_m12917c57e723432e))
            .get(arg1_m12917c57e723432e);
         local15_19_m12917c57e723432e = 1.0F - local15_19_m12917c57e723432e;
         local15_19_m12917c57e723432e = 1.0F - local15_19_m12917c57e723432e * local15_19_m12917c57e723432e * local15_19_m12917c57e723432e;
         int local16_20_m12917c57e723432e = local14_16_m12917c57e723432e.apply(new BrightnessCombiner<>()).applyAsInt(arg4_m12917c57e723432e);
         Material local17_21_m12917c57e723432e = Sheets.chooseMaterial(arg0_m12917c57e723432e, local10_10_m12917c57e723432e, this.xmasTextures);
         VertexConsumer local18_22_m12917c57e723432e = local17_21_m12917c57e723432e.buffer(arg3_m12917c57e723432e, RenderType::entityCutout);
         if (local12_14_m12917c57e723432e) {
            if (local10_10_m12917c57e723432e == ChestType.LEFT) {
               this.render(
                  arg2_m12917c57e723432e,
                  local18_22_m12917c57e723432e,
                  this.doubleLeftModel,
                  local15_19_m12917c57e723432e,
                  local16_20_m12917c57e723432e,
                  arg5_m12917c57e723432e
               );
            } else {
               this.render(
                  arg2_m12917c57e723432e,
                  local18_22_m12917c57e723432e,
                  this.doubleRightModel,
                  local15_19_m12917c57e723432e,
                  local16_20_m12917c57e723432e,
                  arg5_m12917c57e723432e
               );
            }
         } else {
            this.render(
               arg2_m12917c57e723432e,
               local18_22_m12917c57e723432e,
               this.singleModel,
               local15_19_m12917c57e723432e,
               local16_20_m12917c57e723432e,
               arg5_m12917c57e723432e
            );
         }

         arg2_m12917c57e723432e.popPose();
      }
   }

   private void render(
      PoseStack arg0_m2cdcb43d1559fb5d,
      VertexConsumer arg1_m2cdcb43d1559fb5d,
      ChestModel arg2_m2cdcb43d1559fb5d,
      float arg3_m2cdcb43d1559fb5d,
      int arg4_m2cdcb43d1559fb5d,
      int arg5_m2cdcb43d1559fb5d
   ) {
      arg2_m2cdcb43d1559fb5d.setupAnim(arg3_m2cdcb43d1559fb5d);
      arg2_m2cdcb43d1559fb5d.renderToBuffer(arg0_m2cdcb43d1559fb5d, arg1_m2cdcb43d1559fb5d, arg4_m2cdcb43d1559fb5d, arg5_m2cdcb43d1559fb5d);
   }

   public static boolean xmasTextures() {
      Calendar local0_0_m23ecce9ca6c5192c = Calendar.getInstance();
      return local0_0_m23ecce9ca6c5192c.get(2) + 1 == 12 && local0_0_m23ecce9ca6c5192c.get(5) >= 24 && local0_0_m23ecce9ca6c5192c.get(5) <= 26;
   }

   public ChestRenderer(BlockEntityRendererProvider.Context arg0_m545c02c34aff5110) {
      this.singleModel = new ChestModel(arg0_m545c02c34aff5110.bakeLayer(ModelLayers.CHEST));
      this.doubleLeftModel = new ChestModel(arg0_m545c02c34aff5110.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT));
      this.doubleRightModel = new ChestModel(arg0_m545c02c34aff5110.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT));
   }
}
