package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BookModel extends Model {
   private static final String LEFT_PAGES = "left_pages";
   private static final String RIGHT_PAGES = "right_pages";
   private static final String FLIP_PAGE_1 = "flip_page1";
   private static final String FLIP_PAGE_2 = "flip_page2";
   private final ModelPart leftLid;
   private final ModelPart rightLid;
   private final ModelPart leftPages;
   private final ModelPart rightPages;
   private final ModelPart flipPage1;
   private final ModelPart flipPage2;

   public void setupAnim(float arg0_m9ae742c5123efbc1, float arg1_m9ae742c5123efbc1, float arg2_m9ae742c5123efbc1, float arg3_m9ae742c5123efbc1) {
      float local5_1_m9ae742c5123efbc1 = (Mth.sin(arg0_m9ae742c5123efbc1 * 0.02F) * 0.1F + 1.25F) * arg3_m9ae742c5123efbc1;
      this.leftLid.yRot = (float) Math.PI + local5_1_m9ae742c5123efbc1;
      this.rightLid.yRot = -local5_1_m9ae742c5123efbc1;
      this.leftPages.yRot = local5_1_m9ae742c5123efbc1;
      this.rightPages.yRot = -local5_1_m9ae742c5123efbc1;
      this.flipPage1.yRot = local5_1_m9ae742c5123efbc1 - local5_1_m9ae742c5123efbc1 * 2.0F * arg1_m9ae742c5123efbc1;
      this.flipPage2.yRot = local5_1_m9ae742c5123efbc1 - local5_1_m9ae742c5123efbc1 * 2.0F * arg2_m9ae742c5123efbc1;
      this.leftPages.x = Mth.sin(local5_1_m9ae742c5123efbc1);
      this.rightPages.x = Mth.sin(local5_1_m9ae742c5123efbc1);
      this.flipPage1.x = Mth.sin(local5_1_m9ae742c5123efbc1);
      this.flipPage2.x = Mth.sin(local5_1_m9ae742c5123efbc1);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m6f4d7079cbe51e03 = new MeshDefinition();
      PartDefinition local1_1_m6f4d7079cbe51e03 = local0_0_m6f4d7079cbe51e03.getRoot();
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild(
         "left_lid", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -0.005F, 6.0F, 10.0F, 0.005F), PartPose.offset(0.0F, 0.0F, -1.0F)
      );
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild(
         "right_lid", CubeListBuilder.create().texOffs(16, 0).addBox(0.0F, -5.0F, -0.005F, 6.0F, 10.0F, 0.005F), PartPose.offset(0.0F, 0.0F, 1.0F)
      );
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild(
         "seam", CubeListBuilder.create().texOffs(12, 0).addBox(-1.0F, -5.0F, 0.0F, 2.0F, 10.0F, 0.005F), PartPose.rotation(0.0F, (float) (Math.PI / 2), 0.0F)
      );
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild(
         "left_pages", CubeListBuilder.create().texOffs(0, 10).addBox(0.0F, -4.0F, -0.99F, 5.0F, 8.0F, 1.0F), PartPose.ZERO
      );
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild(
         "right_pages", CubeListBuilder.create().texOffs(12, 10).addBox(0.0F, -4.0F, -0.01F, 5.0F, 8.0F, 1.0F), PartPose.ZERO
      );
      CubeListBuilder local2_2_m6f4d7079cbe51e03 = CubeListBuilder.create().texOffs(24, 10).addBox(0.0F, -4.0F, 0.0F, 5.0F, 8.0F, 0.005F);
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild("flip_page1", local2_2_m6f4d7079cbe51e03, PartPose.ZERO);
      local1_1_m6f4d7079cbe51e03.addOrReplaceChild("flip_page2", local2_2_m6f4d7079cbe51e03, PartPose.ZERO);
      return LayerDefinition.create(local0_0_m6f4d7079cbe51e03, 64, 32);
   }

   public BookModel(ModelPart arg0_m074f43cef1ad0640) {
      super(arg0_m074f43cef1ad0640, RenderType::entitySolid);
      this.leftLid = arg0_m074f43cef1ad0640.getChild("left_lid");
      this.rightLid = arg0_m074f43cef1ad0640.getChild("right_lid");
      this.leftPages = arg0_m074f43cef1ad0640.getChild("left_pages");
      this.rightPages = arg0_m074f43cef1ad0640.getChild("right_pages");
      this.flipPage1 = arg0_m074f43cef1ad0640.getChild("flip_page1");
      this.flipPage2 = arg0_m074f43cef1ad0640.getChild("flip_page2");
   }
}
