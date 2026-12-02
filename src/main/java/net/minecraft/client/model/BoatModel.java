package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BoatModel extends AbstractBoatModel {
   private static final int BOTTOM_WIDTH = 28;
   private static final int WIDTH = 32;
   private static final int DEPTH = 6;
   private static final int LENGTH = 20;
   private static final int Y_OFFSET = 4;
   private static final String WATER_PATCH = "water_patch";
   private static final String BACK = "back";
   private static final String FRONT = "front";
   private static final String RIGHT = "right";
   private static final String LEFT = "left";

   private static void addCommonParts(PartDefinition arg0_m47e842ebd7bb012b) {
      int local1_1_m47e842ebd7bb012b = 16;
      int local2_2_m47e842ebd7bb012b = 14;
      int local3_3_m47e842ebd7bb012b = 10;
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "bottom",
         CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, 3.0F, 1.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "back",
         CubeListBuilder.create().texOffs(0, 19).addBox(-13.0F, -7.0F, -1.0F, 18.0F, 6.0F, 2.0F),
         PartPose.offsetAndRotation(-15.0F, 4.0F, 4.0F, 0.0F, (float) (Math.PI * 3.0 / 2.0), 0.0F)
      );
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "front",
         CubeListBuilder.create().texOffs(0, 27).addBox(-8.0F, -7.0F, -1.0F, 16.0F, 6.0F, 2.0F),
         PartPose.offsetAndRotation(15.0F, 4.0F, 0.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "right",
         CubeListBuilder.create().texOffs(0, 35).addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 4.0F, -9.0F, 0.0F, (float) Math.PI, 0.0F)
      );
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "left", CubeListBuilder.create().texOffs(0, 43).addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 4.0F, 9.0F)
      );
      int local4_4_m47e842ebd7bb012b = 20;
      int local5_5_m47e842ebd7bb012b = 7;
      int local6_6_m47e842ebd7bb012b = 6;
      float local7_7_m47e842ebd7bb012b = -5.0F;
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "left_paddle",
         CubeListBuilder.create().texOffs(62, 0).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
         PartPose.offsetAndRotation(3.0F, -5.0F, 9.0F, 0.0F, 0.0F, (float) (Math.PI / 16))
      );
      arg0_m47e842ebd7bb012b.addOrReplaceChild(
         "right_paddle",
         CubeListBuilder.create().texOffs(62, 20).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
         PartPose.offsetAndRotation(3.0F, -5.0F, -9.0F, 0.0F, (float) Math.PI, (float) (Math.PI / 16))
      );
   }

   public static LayerDefinition createWaterPatch() {
      MeshDefinition local0_0_m1293921750fc76fc = new MeshDefinition();
      PartDefinition local1_1_m1293921750fc76fc = local0_0_m1293921750fc76fc.getRoot();
      local1_1_m1293921750fc76fc.addOrReplaceChild(
         "water_patch",
         CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m1293921750fc76fc, 0, 0);
   }

   public static LayerDefinition createBoatModel() {
      MeshDefinition local0_0_m470b23c5385e7e30 = new MeshDefinition();
      PartDefinition local1_1_m470b23c5385e7e30 = local0_0_m470b23c5385e7e30.getRoot();
      addCommonParts(local1_1_m470b23c5385e7e30);
      return LayerDefinition.create(local0_0_m470b23c5385e7e30, 128, 64);
   }

   public BoatModel(ModelPart arg0_m9760191c63147dbd) {
      super(arg0_m9760191c63147dbd);
   }

   public static LayerDefinition createChestBoatModel() {
      MeshDefinition local0_0_m04b8b9f51dffc0ee = new MeshDefinition();
      PartDefinition local1_1_m04b8b9f51dffc0ee = local0_0_m04b8b9f51dffc0ee.getRoot();
      addCommonParts(local1_1_m04b8b9f51dffc0ee);
      local1_1_m04b8b9f51dffc0ee.addOrReplaceChild(
         "chest_bottom",
         CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 12.0F, 8.0F, 12.0F),
         PartPose.offsetAndRotation(-2.0F, -5.0F, -6.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      local1_1_m04b8b9f51dffc0ee.addOrReplaceChild(
         "chest_lid",
         CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 12.0F, 4.0F, 12.0F),
         PartPose.offsetAndRotation(-2.0F, -9.0F, -6.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      local1_1_m04b8b9f51dffc0ee.addOrReplaceChild(
         "chest_lock",
         CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F),
         PartPose.offsetAndRotation(-1.0F, -6.0F, -1.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      return LayerDefinition.create(local0_0_m04b8b9f51dffc0ee, 128, 128);
   }
}
