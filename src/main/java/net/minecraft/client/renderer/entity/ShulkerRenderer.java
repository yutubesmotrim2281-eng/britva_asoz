package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ShulkerRenderer extends MobRenderer<Shulker, ShulkerRenderState, ShulkerModel> {
   private static final ResourceLocation DEFAULT_TEXTURE_LOCATION = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION
      .texture()
      .withPath(arg0_m2a3ef567061b1492 -> "textures/" + arg0_m2a3ef567061b1492 + ".png");
   private static final ResourceLocation[] TEXTURE_LOCATION = Sheets.SHULKER_TEXTURE_LOCATION
      .stream()
      .map(arg0_m8362f026a9662984 -> arg0_m8362f026a9662984.texture().withPath(arg0_m83de19833437781b -> "textures/" + arg0_m83de19833437781b + ".png"))
      .toArray(ResourceLocation[]::new);

   public boolean shouldRender(
      Shulker arg0_mb490103c83b38f30,
      Frustum arg1_mb490103c83b38f30,
      double arg2_mb490103c83b38f30,
      double arg3_mb490103c83b38f30,
      double arg4_mb490103c83b38f30
   ) {
      if (super.shouldRender(arg0_mb490103c83b38f30, arg1_mb490103c83b38f30, arg2_mb490103c83b38f30, arg3_mb490103c83b38f30, arg4_mb490103c83b38f30)) {
         return true;
      }

      Vec3 local9_2_mb490103c83b38f30 = arg0_mb490103c83b38f30.getRenderPosition(0.0F);
      if (local9_2_mb490103c83b38f30 == null) {
         return false;
      }

      EntityType<?> local10_4_mb490103c83b38f30 = arg0_mb490103c83b38f30.getType();
      float local11_5_mb490103c83b38f30 = local10_4_mb490103c83b38f30.getHeight() / 2.0F;
      float local12_6_mb490103c83b38f30 = local10_4_mb490103c83b38f30.getWidth() / 2.0F;
      Vec3 local13_7_mb490103c83b38f30 = Vec3.atBottomCenterOf(arg0_mb490103c83b38f30.blockPosition());
      return arg1_mb490103c83b38f30.isVisible(
         new AABB(
               local9_2_mb490103c83b38f30.x,
               local9_2_mb490103c83b38f30.y + local11_5_mb490103c83b38f30,
               local9_2_mb490103c83b38f30.z,
               local13_7_mb490103c83b38f30.x,
               local13_7_mb490103c83b38f30.y + local11_5_mb490103c83b38f30,
               local13_7_mb490103c83b38f30.z
            )
            .inflate(local12_6_mb490103c83b38f30, local11_5_mb490103c83b38f30, local12_6_mb490103c83b38f30)
      );
   }

   public ResourceLocation getTextureLocation(ShulkerRenderState arg0_md5536f325e289bec) {
      return getTextureLocation(arg0_md5536f325e289bec.color);
   }

   public void extractRenderState(Shulker arg0_m0cb2a4dc6036cc82, ShulkerRenderState arg1_m0cb2a4dc6036cc82, float arg2_m0cb2a4dc6036cc82) {
      super.extractRenderState(arg0_m0cb2a4dc6036cc82, arg1_m0cb2a4dc6036cc82, arg2_m0cb2a4dc6036cc82);
      arg1_m0cb2a4dc6036cc82.renderOffset = Objects.requireNonNullElse(arg0_m0cb2a4dc6036cc82.getRenderPosition(arg2_m0cb2a4dc6036cc82), Vec3.ZERO);
      arg1_m0cb2a4dc6036cc82.color = arg0_m0cb2a4dc6036cc82.getColor();
      arg1_m0cb2a4dc6036cc82.peekAmount = arg0_m0cb2a4dc6036cc82.getClientPeekAmount(arg2_m0cb2a4dc6036cc82);
      arg1_m0cb2a4dc6036cc82.yHeadRot = arg0_m0cb2a4dc6036cc82.yHeadRot;
      arg1_m0cb2a4dc6036cc82.yBodyRot = arg0_m0cb2a4dc6036cc82.yBodyRot;
      arg1_m0cb2a4dc6036cc82.attachFace = arg0_m0cb2a4dc6036cc82.getAttachFace();
   }

   public Vec3 getRenderOffset(ShulkerRenderState arg0_me46cba795eff1427) {
      return arg0_me46cba795eff1427.renderOffset;
   }

   public static ResourceLocation getTextureLocation(@Nullable DyeColor arg0_ma55887f67fcec7e5) {
      return arg0_ma55887f67fcec7e5 == null ? DEFAULT_TEXTURE_LOCATION : TEXTURE_LOCATION[arg0_ma55887f67fcec7e5.getId()];
   }

   public ShulkerRenderer(EntityRendererProvider.Context arg0_m7269c4e5452f6ae0) {
      super(arg0_m7269c4e5452f6ae0, new ShulkerModel(arg0_m7269c4e5452f6ae0.bakeLayer(ModelLayers.SHULKER)), 0.0F);
   }

   protected void setupRotations(
      ShulkerRenderState arg0_ma2f4c23022bf0b68, PoseStack arg1_ma2f4c23022bf0b68, float arg2_ma2f4c23022bf0b68, float arg3_ma2f4c23022bf0b68
   ) {
      super.setupRotations(arg0_ma2f4c23022bf0b68, arg1_ma2f4c23022bf0b68, arg2_ma2f4c23022bf0b68 + 180.0F, arg3_ma2f4c23022bf0b68);
      arg1_ma2f4c23022bf0b68.rotateAround(arg0_ma2f4c23022bf0b68.attachFace.getOpposite().getRotation(), 0.0F, 0.5F, 0.0F);
   }

   public ShulkerRenderState createRenderState() {
      return new ShulkerRenderState();
   }
}
