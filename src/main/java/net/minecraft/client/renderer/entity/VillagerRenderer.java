package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VillagerRenderer extends AgeableMobRenderer<Villager, VillagerRenderState, VillagerModel> {
   private static final ResourceLocation VILLAGER_BASE_SKIN = ResourceLocation.withDefaultNamespace("textures/entity/villager/villager.png");
   public static final CustomHeadLayer.Transforms CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(-0.1171875F, -0.07421875F, 1.0F);

   public VillagerRenderer(EntityRendererProvider.Context arg0_m8e2963a4e3f39b8c) {
      super(
         arg0_m8e2963a4e3f39b8c,
         new VillagerModel(arg0_m8e2963a4e3f39b8c.bakeLayer(ModelLayers.VILLAGER)),
         new VillagerModel(arg0_m8e2963a4e3f39b8c.bakeLayer(ModelLayers.VILLAGER_BABY)),
         0.5F
      );
      this.addLayer(new CustomHeadLayer<>(this, arg0_m8e2963a4e3f39b8c.getModelSet(), CUSTOM_HEAD_TRANSFORMS));
      this.addLayer(new VillagerProfessionLayer<>(this, arg0_m8e2963a4e3f39b8c.getResourceManager(), "villager"));
      this.addLayer(new CrossedArmsItemLayer<>(this));
   }

   public VillagerRenderState createRenderState() {
      return new VillagerRenderState();
   }

   public void extractRenderState(Villager arg0_m70fad842b186aa42, VillagerRenderState arg1_m70fad842b186aa42, float arg2_m70fad842b186aa42) {
      super.extractRenderState(arg0_m70fad842b186aa42, arg1_m70fad842b186aa42, arg2_m70fad842b186aa42);
      HoldingEntityRenderState.extractHoldingEntityRenderState(arg0_m70fad842b186aa42, arg1_m70fad842b186aa42, this.itemModelResolver);
      arg1_m70fad842b186aa42.isUnhappy = arg0_m70fad842b186aa42.getUnhappyCounter() > 0;
      arg1_m70fad842b186aa42.villagerData = arg0_m70fad842b186aa42.getVillagerData();
   }

   public ResourceLocation getTextureLocation(VillagerRenderState arg0_m69cf116d31691fe0) {
      return VILLAGER_BASE_SKIN;
   }

   protected float getShadowRadius(VillagerRenderState arg0_m232256634bb377d1) {
      float local2_1_m232256634bb377d1 = super.getShadowRadius(arg0_m232256634bb377d1);
      return arg0_m232256634bb377d1.isBaby ? local2_1_m232256634bb377d1 * 0.5F : local2_1_m232256634bb377d1;
   }
}
