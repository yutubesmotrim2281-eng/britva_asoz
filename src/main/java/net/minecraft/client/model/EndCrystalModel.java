package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class EndCrystalModel extends EntityModel<EndCrystalRenderState> {
   private static final String OUTER_GLASS = "outer_glass";
   private static final String INNER_GLASS = "inner_glass";
   private static final String BASE = "base";
   private static final float SIN_45 = (float)Math.sin(Math.PI / 4);
   public final ModelPart base;
   public final ModelPart outerGlass;
   public final ModelPart innerGlass;
   public final ModelPart cube;

   public EndCrystalModel(ModelPart arg0_m82ec7d99caf1c846) {
      super(arg0_m82ec7d99caf1c846);
      this.base = arg0_m82ec7d99caf1c846.getChild("base");
      this.outerGlass = arg0_m82ec7d99caf1c846.getChild("outer_glass");
      this.innerGlass = this.outerGlass.getChild("inner_glass");
      this.cube = this.innerGlass.getChild("cube");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mbc438252f092671a = new MeshDefinition();
      PartDefinition local1_1_mbc438252f092671a = local0_0_mbc438252f092671a.getRoot();
      float local2_2_mbc438252f092671a = 0.875F;
      CubeListBuilder local3_3_mbc438252f092671a = CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
      PartDefinition local4_4_mbc438252f092671a = local1_1_mbc438252f092671a.addOrReplaceChild(
         "outer_glass", local3_3_mbc438252f092671a, PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition local5_5_mbc438252f092671a = local4_4_mbc438252f092671a.addOrReplaceChild(
         "inner_glass", local3_3_mbc438252f092671a, PartPose.ZERO.withScale(0.875F)
      );
      local5_5_mbc438252f092671a.addOrReplaceChild(
         "cube", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO.withScale(0.765625F)
      );
      local1_1_mbc438252f092671a.addOrReplaceChild(
         "base", CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 4.0F, 12.0F), PartPose.ZERO
      );
      return LayerDefinition.create(local0_0_mbc438252f092671a, 64, 32);
   }

   public void setupAnim(EndCrystalRenderState arg0_m2735bb1c2757ee52) {
      super.setupAnim(arg0_m2735bb1c2757ee52);
      this.base.visible = arg0_m2735bb1c2757ee52.showsBottom;
      float local2_1_m2735bb1c2757ee52 = arg0_m2735bb1c2757ee52.ageInTicks * 3.0F;
      float local3_2_m2735bb1c2757ee52 = EndCrystalRenderer.getY(arg0_m2735bb1c2757ee52.ageInTicks) * 16.0F;
      this.outerGlass.y += local3_2_m2735bb1c2757ee52 / 2.0F;
      this.outerGlass.rotateBy(com.mojang.math.Axis.YP.rotationDegrees(local2_1_m2735bb1c2757ee52).rotateAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45));
      this.innerGlass
         .rotateBy(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45).rotateY(local2_1_m2735bb1c2757ee52 * (float) (Math.PI / 180.0)));
      this.cube
         .rotateBy(new Quaternionf().setAngleAxis((float) (Math.PI / 3), SIN_45, 0.0F, SIN_45).rotateY(local2_1_m2735bb1c2757ee52 * (float) (Math.PI / 180.0)));
   }
}
