package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.model.ArmorStandModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ArmorStandRenderer extends LivingEntityRenderer<ArmorStand, ArmorStandRenderState, ArmorStandArmorModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/armorstand/wood.png");
   private final ArmorStandArmorModel bigModel = this.getModel();
   private final ArmorStandArmorModel smallModel;

   public ArmorStandRenderState createRenderState() {
      return new ArmorStandRenderState();
   }

   public ArmorStandRenderer(EntityRendererProvider.Context arg0_m047d00812373c4ac) {
      super(arg0_m047d00812373c4ac, new ArmorStandModel(arg0_m047d00812373c4ac.bakeLayer(ModelLayers.ARMOR_STAND)), 0.0F);
      this.smallModel = new ArmorStandModel(arg0_m047d00812373c4ac.bakeLayer(ModelLayers.ARMOR_STAND_SMALL));
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new ArmorStandArmorModel(arg0_m047d00812373c4ac.bakeLayer(ModelLayers.ARMOR_STAND_INNER_ARMOR)),
            new ArmorStandArmorModel(arg0_m047d00812373c4ac.bakeLayer(ModelLayers.ARMOR_STAND_OUTER_ARMOR)),
            new ArmorStandArmorModel(arg0_m047d00812373c4ac.bakeLayer(ModelLayers.ARMOR_STAND_SMALL_INNER_ARMOR)),
            new ArmorStandArmorModel(arg0_m047d00812373c4ac.bakeLayer(ModelLayers.ARMOR_STAND_SMALL_OUTER_ARMOR)),
            arg0_m047d00812373c4ac.getEquipmentRenderer()
         )
      );
      this.addLayer(new ItemInHandLayer<>(this));
      this.addLayer(new WingsLayer<>(this, arg0_m047d00812373c4ac.getModelSet(), arg0_m047d00812373c4ac.getEquipmentRenderer()));
      this.addLayer(new CustomHeadLayer<>(this, arg0_m047d00812373c4ac.getModelSet()));
   }

   protected boolean shouldShowName(ArmorStand arg0_m7896c3983f8324f5, double arg1_m7896c3983f8324f5) {
      return arg0_m7896c3983f8324f5.isCustomNameVisible();
   }

   @Nullable
   protected RenderType getRenderType(
      ArmorStandRenderState arg0_m755ed583f5ebe1f0, boolean arg1_m755ed583f5ebe1f0, boolean arg2_m755ed583f5ebe1f0, boolean arg3_m755ed583f5ebe1f0
   ) {
      if (!arg0_m755ed583f5ebe1f0.isMarker) {
         return super.getRenderType(arg0_m755ed583f5ebe1f0, arg1_m755ed583f5ebe1f0, arg2_m755ed583f5ebe1f0, arg3_m755ed583f5ebe1f0);
      } else {
         ResourceLocation local5_2_m755ed583f5ebe1f0 = this.getTextureLocation(arg0_m755ed583f5ebe1f0);
         if (arg2_m755ed583f5ebe1f0) {
            return RenderType.entityTranslucent(local5_2_m755ed583f5ebe1f0, false);
         } else {
            return arg1_m755ed583f5ebe1f0 ? RenderType.entityCutoutNoCull(local5_2_m755ed583f5ebe1f0, false) : null;
         }
      }
   }

   public ResourceLocation getTextureLocation(ArmorStandRenderState arg0_medf424a9effab0e9) {
      return DEFAULT_SKIN_LOCATION;
   }

   public void render(
      ArmorStandRenderState arg0_m71e5ab3090b4a5c8, PoseStack arg1_m71e5ab3090b4a5c8, MultiBufferSource arg2_m71e5ab3090b4a5c8, int arg3_m71e5ab3090b4a5c8
   ) {
      this.model = arg0_m71e5ab3090b4a5c8.isSmall ? this.smallModel : this.bigModel;
      super.render(arg0_m71e5ab3090b4a5c8, arg1_m71e5ab3090b4a5c8, arg2_m71e5ab3090b4a5c8, arg3_m71e5ab3090b4a5c8);
   }

   public void extractRenderState(ArmorStand arg0_md1bdb20152c8292f, ArmorStandRenderState arg1_md1bdb20152c8292f, float arg2_md1bdb20152c8292f) {
      super.extractRenderState(arg0_md1bdb20152c8292f, arg1_md1bdb20152c8292f, arg2_md1bdb20152c8292f);
      HumanoidMobRenderer.extractHumanoidRenderState(arg0_md1bdb20152c8292f, arg1_md1bdb20152c8292f, arg2_md1bdb20152c8292f, this.itemModelResolver);
      arg1_md1bdb20152c8292f.yRot = Mth.rotLerp(arg2_md1bdb20152c8292f, arg0_md1bdb20152c8292f.yRotO, arg0_md1bdb20152c8292f.getYRot());
      arg1_md1bdb20152c8292f.isMarker = arg0_md1bdb20152c8292f.isMarker();
      arg1_md1bdb20152c8292f.isSmall = arg0_md1bdb20152c8292f.isSmall();
      arg1_md1bdb20152c8292f.showArms = arg0_md1bdb20152c8292f.showArms();
      arg1_md1bdb20152c8292f.showBasePlate = arg0_md1bdb20152c8292f.showBasePlate();
      arg1_md1bdb20152c8292f.bodyPose = arg0_md1bdb20152c8292f.getBodyPose();
      arg1_md1bdb20152c8292f.headPose = arg0_md1bdb20152c8292f.getHeadPose();
      arg1_md1bdb20152c8292f.leftArmPose = arg0_md1bdb20152c8292f.getLeftArmPose();
      arg1_md1bdb20152c8292f.rightArmPose = arg0_md1bdb20152c8292f.getRightArmPose();
      arg1_md1bdb20152c8292f.leftLegPose = arg0_md1bdb20152c8292f.getLeftLegPose();
      arg1_md1bdb20152c8292f.rightLegPose = arg0_md1bdb20152c8292f.getRightLegPose();
      arg1_md1bdb20152c8292f.wiggle = (float)(arg0_md1bdb20152c8292f.level().getGameTime() - arg0_md1bdb20152c8292f.lastHit) + arg2_md1bdb20152c8292f;
   }

   protected void setupRotations(
      ArmorStandRenderState arg0_m3a9ce1517629c46c, PoseStack arg1_m3a9ce1517629c46c, float arg2_m3a9ce1517629c46c, float arg3_m3a9ce1517629c46c
   ) {
      arg1_m3a9ce1517629c46c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - arg2_m3a9ce1517629c46c));
      if (arg0_m3a9ce1517629c46c.wiggle < 5.0F) {
         arg1_m3a9ce1517629c46c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(Mth.sin(arg0_m3a9ce1517629c46c.wiggle / 1.5F * (float) Math.PI) * 3.0F));
      }
   }
}
