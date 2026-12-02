package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.DrownedOuterLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class DrownedRenderer extends AbstractZombieRenderer<Drowned, ZombieRenderState, DrownedModel> {
   private static final ResourceLocation DROWNED_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/drowned.png");

   protected void setupRotations(
      ZombieRenderState arg0_m124cadfd0a320eff, PoseStack arg1_m124cadfd0a320eff, float arg2_m124cadfd0a320eff, float arg3_m124cadfd0a320eff
   ) {
      super.setupRotations(arg0_m124cadfd0a320eff, arg1_m124cadfd0a320eff, arg2_m124cadfd0a320eff, arg3_m124cadfd0a320eff);
      float local5_1_m124cadfd0a320eff = arg0_m124cadfd0a320eff.swimAmount;
      if (local5_1_m124cadfd0a320eff > 0.0F) {
         float local6_2_m124cadfd0a320eff = -10.0F - arg0_m124cadfd0a320eff.xRot;
         float local7_3_m124cadfd0a320eff = Mth.lerp(local5_1_m124cadfd0a320eff, 0.0F, local6_2_m124cadfd0a320eff);
         arg1_m124cadfd0a320eff.rotateAround(
            com.mojang.math.Axis.XP.rotationDegrees(local7_3_m124cadfd0a320eff), 0.0F, arg0_m124cadfd0a320eff.boundingBoxHeight / 2.0F / arg3_m124cadfd0a320eff, 0.0F
         );
      }
   }

   public ZombieRenderState createRenderState() {
      return new ZombieRenderState();
   }

   @Override
   public ResourceLocation getTextureLocation(ZombieRenderState arg0_m5be826cce8940934) {
      return DROWNED_LOCATION;
   }

   protected HumanoidModel.ArmPose getArmPose(Drowned arg0_m428192e292f551ce, HumanoidArm arg1_m428192e292f551ce) {
      ItemStack local3_1_m428192e292f551ce = arg0_m428192e292f551ce.getItemHeldByArm(arg1_m428192e292f551ce);
      return arg0_m428192e292f551ce.getMainArm() == arg1_m428192e292f551ce
            && arg0_m428192e292f551ce.isAggressive()
            && local3_1_m428192e292f551ce.is(Items.TRIDENT)
         ? HumanoidModel.ArmPose.THROW_SPEAR
         : HumanoidModel.ArmPose.EMPTY;
   }

   public DrownedRenderer(EntityRendererProvider.Context arg0_md5c78167a9f88866) {
      super(
         arg0_md5c78167a9f88866,
         new DrownedModel(arg0_md5c78167a9f88866.bakeLayer(ModelLayers.DROWNED)),
         new DrownedModel(arg0_md5c78167a9f88866.bakeLayer(ModelLayers.DROWNED_BABY)),
         new DrownedModel(arg0_md5c78167a9f88866.bakeLayer(ModelLayers.DROWNED_INNER_ARMOR)),
         new DrownedModel(arg0_md5c78167a9f88866.bakeLayer(ModelLayers.DROWNED_OUTER_ARMOR)),
         new DrownedModel(arg0_md5c78167a9f88866.bakeLayer(ModelLayers.DROWNED_BABY_INNER_ARMOR)),
         new DrownedModel(arg0_md5c78167a9f88866.bakeLayer(ModelLayers.DROWNED_BABY_OUTER_ARMOR))
      );
      this.addLayer(new DrownedOuterLayer(this, arg0_md5c78167a9f88866.getModelSet()));
   }
}
