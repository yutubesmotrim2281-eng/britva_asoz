package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombifiedPiglinRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ZombifiedPiglinModel extends AbstractPiglinModel<ZombifiedPiglinRenderState> {
   public void setupAnim(ZombifiedPiglinRenderState arg0_m35a46dd74a7ffe2d) {
      super.setupAnim(arg0_m35a46dd74a7ffe2d);
      AnimationUtils.animateZombieArms(
         this.leftArm, this.rightArm, arg0_m35a46dd74a7ffe2d.isAggressive, arg0_m35a46dd74a7ffe2d.attackTime, arg0_m35a46dd74a7ffe2d.ageInTicks
      );
   }

   @Override
   public void setAllVisible(boolean arg0_m4214ca4ce9715d3f) {
      super.setAllVisible(arg0_m4214ca4ce9715d3f);
      this.leftSleeve.visible = arg0_m4214ca4ce9715d3f;
      this.rightSleeve.visible = arg0_m4214ca4ce9715d3f;
      this.leftPants.visible = arg0_m4214ca4ce9715d3f;
      this.rightPants.visible = arg0_m4214ca4ce9715d3f;
      this.jacket.visible = arg0_m4214ca4ce9715d3f;
   }

   public ZombifiedPiglinModel(ModelPart arg0_m2889af5746882893) {
      super(arg0_m2889af5746882893);
   }
}
