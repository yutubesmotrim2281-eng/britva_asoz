package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ZombieVillagerRenderer extends HumanoidMobRenderer<ZombieVillager, ZombieVillagerRenderState, ZombieVillagerModel<ZombieVillagerRenderState>> {
   private static final ResourceLocation ZOMBIE_VILLAGER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie_villager/zombie_villager.png");

   public void extractRenderState(ZombieVillager arg0_m77eb65def6473818, ZombieVillagerRenderState arg1_m77eb65def6473818, float arg2_m77eb65def6473818) {
      super.extractRenderState(arg0_m77eb65def6473818, arg1_m77eb65def6473818, arg2_m77eb65def6473818);
      arg1_m77eb65def6473818.isConverting = arg0_m77eb65def6473818.isConverting();
      arg1_m77eb65def6473818.villagerData = arg0_m77eb65def6473818.getVillagerData();
      arg1_m77eb65def6473818.isAggressive = arg0_m77eb65def6473818.isAggressive();
   }

   public ResourceLocation getTextureLocation(ZombieVillagerRenderState arg0_m681b1bc408249a05) {
      return ZOMBIE_VILLAGER_LOCATION;
   }

   public ZombieVillagerRenderer(EntityRendererProvider.Context arg0_ma8768cbdd45c8d5a) {
      super(
         arg0_ma8768cbdd45c8d5a,
         new ZombieVillagerModel<>(arg0_ma8768cbdd45c8d5a.bakeLayer(ModelLayers.ZOMBIE_VILLAGER)),
         new ZombieVillagerModel<>(arg0_ma8768cbdd45c8d5a.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_BABY)),
         0.5F,
         VillagerRenderer.CUSTOM_HEAD_TRANSFORMS
      );
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            new ZombieVillagerModel(arg0_ma8768cbdd45c8d5a.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_INNER_ARMOR)),
            new ZombieVillagerModel(arg0_ma8768cbdd45c8d5a.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_OUTER_ARMOR)),
            new ZombieVillagerModel(arg0_ma8768cbdd45c8d5a.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_BABY_INNER_ARMOR)),
            new ZombieVillagerModel(arg0_ma8768cbdd45c8d5a.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_BABY_OUTER_ARMOR)),
            arg0_ma8768cbdd45c8d5a.getEquipmentRenderer()
         )
      );
      this.addLayer(new VillagerProfessionLayer<>(this, arg0_ma8768cbdd45c8d5a.getResourceManager(), "zombie_villager"));
   }

   protected boolean isShaking(ZombieVillagerRenderState arg0_m878e5bab56cd2622) {
      return super.isShaking(arg0_m878e5bab56cd2622) || arg0_m878e5bab56cd2622.isConverting;
   }

   public ZombieVillagerRenderState createRenderState() {
      return new ZombieVillagerRenderState();
   }
}
