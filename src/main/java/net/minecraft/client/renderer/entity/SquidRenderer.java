package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SquidModel;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Squid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class SquidRenderer<T extends Squid> extends AgeableMobRenderer<T, SquidRenderState, SquidModel> {
   private static final ResourceLocation SQUID_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/squid/squid.png");

   protected void setupRotations(
      SquidRenderState arg0_mdc596057b3d95b2e, PoseStack arg1_mdc596057b3d95b2e, float arg2_mdc596057b3d95b2e, float arg3_mdc596057b3d95b2e
   ) {
      arg1_mdc596057b3d95b2e.translate(0.0F, arg0_mdc596057b3d95b2e.isBaby ? 0.25F : 0.5F, 0.0F);
      arg1_mdc596057b3d95b2e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - arg2_mdc596057b3d95b2e));
      arg1_mdc596057b3d95b2e.mulPose(com.mojang.math.Axis.XP.rotationDegrees(arg0_mdc596057b3d95b2e.xBodyRot));
      arg1_mdc596057b3d95b2e.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg0_mdc596057b3d95b2e.zBodyRot));
      arg1_mdc596057b3d95b2e.translate(0.0F, arg0_mdc596057b3d95b2e.isBaby ? -0.6F : -1.2F, 0.0F);
   }

   public SquidRenderer(EntityRendererProvider.Context arg0_m4f397f150e42a10d, SquidModel arg1_m4f397f150e42a10d, SquidModel arg2_m4f397f150e42a10d) {
      super(arg0_m4f397f150e42a10d, arg1_m4f397f150e42a10d, arg2_m4f397f150e42a10d, 0.7F);
   }

   public SquidRenderState createRenderState() {
      return new SquidRenderState();
   }

   public void extractRenderState(T arg0_mb491ecf850d57d1c, SquidRenderState arg1_mb491ecf850d57d1c, float arg2_mb491ecf850d57d1c) {
      super.extractRenderState(arg0_mb491ecf850d57d1c, arg1_mb491ecf850d57d1c, arg2_mb491ecf850d57d1c);
      arg1_mb491ecf850d57d1c.tentacleAngle = Mth.lerp(arg2_mb491ecf850d57d1c, arg0_mb491ecf850d57d1c.oldTentacleAngle, arg0_mb491ecf850d57d1c.tentacleAngle);
      arg1_mb491ecf850d57d1c.xBodyRot = Mth.lerp(arg2_mb491ecf850d57d1c, arg0_mb491ecf850d57d1c.xBodyRotO, arg0_mb491ecf850d57d1c.xBodyRot);
      arg1_mb491ecf850d57d1c.zBodyRot = Mth.lerp(arg2_mb491ecf850d57d1c, arg0_mb491ecf850d57d1c.zBodyRotO, arg0_mb491ecf850d57d1c.zBodyRot);
   }

   public ResourceLocation getTextureLocation(SquidRenderState arg0_m6346bef81c825969) {
      return SQUID_LOCATION;
   }
}
