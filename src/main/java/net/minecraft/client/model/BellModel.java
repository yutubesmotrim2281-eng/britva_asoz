package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BellModel extends Model {
   private static final String BELL_BODY = "bell_body";
   private final ModelPart bellBody;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m66bfa9b8edb305bc = new MeshDefinition();
      PartDefinition local1_1_m66bfa9b8edb305bc = local0_0_m66bfa9b8edb305bc.getRoot();
      PartDefinition local2_2_m66bfa9b8edb305bc = local1_1_m66bfa9b8edb305bc.addOrReplaceChild(
         "bell_body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offset(8.0F, 12.0F, 8.0F)
      );
      local2_2_m66bfa9b8edb305bc.addOrReplaceChild(
         "bell_base", CubeListBuilder.create().texOffs(0, 13).addBox(4.0F, 4.0F, 4.0F, 8.0F, 2.0F, 8.0F), PartPose.offset(-8.0F, -12.0F, -8.0F)
      );
      return LayerDefinition.create(local0_0_m66bfa9b8edb305bc, 32, 32);
   }

   public BellModel(ModelPart arg0_m173351649c820ac4) {
      super(arg0_m173351649c820ac4, RenderType::entitySolid);
      this.bellBody = arg0_m173351649c820ac4.getChild("bell_body");
   }

   public void setupAnim(BellBlockEntity arg0_m0d5634a0e276f305, float arg1_m0d5634a0e276f305) {
      float local3_1_m0d5634a0e276f305 = arg0_m0d5634a0e276f305.ticks + arg1_m0d5634a0e276f305;
      float local4_2_m0d5634a0e276f305 = 0.0F;
      float local5_3_m0d5634a0e276f305 = 0.0F;
      if (arg0_m0d5634a0e276f305.shaking) {
         float local6_4_m0d5634a0e276f305 = Mth.sin(local3_1_m0d5634a0e276f305 / (float) Math.PI) / (4.0F + local3_1_m0d5634a0e276f305 / 3.0F);
         if (arg0_m0d5634a0e276f305.clickDirection == Direction.NORTH) {
            local4_2_m0d5634a0e276f305 = -local6_4_m0d5634a0e276f305;
         } else if (arg0_m0d5634a0e276f305.clickDirection == Direction.SOUTH) {
            local4_2_m0d5634a0e276f305 = local6_4_m0d5634a0e276f305;
         } else if (arg0_m0d5634a0e276f305.clickDirection == Direction.EAST) {
            local5_3_m0d5634a0e276f305 = -local6_4_m0d5634a0e276f305;
         } else if (arg0_m0d5634a0e276f305.clickDirection == Direction.WEST) {
            local5_3_m0d5634a0e276f305 = local6_4_m0d5634a0e276f305;
         }
      }

      this.bellBody.xRot = local4_2_m0d5634a0e276f305;
      this.bellBody.zRot = local5_3_m0d5634a0e276f305;
   }
}
