package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.WitchModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.WitchItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WitchRenderer extends MobRenderer<Witch, WitchRenderState, WitchModel> {
   private static final ResourceLocation WITCH_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/witch.png");

   public ResourceLocation getTextureLocation(WitchRenderState arg0_me7b4b169272d1234) {
      return WITCH_LOCATION;
   }

   public WitchRenderState createRenderState() {
      return new WitchRenderState();
   }

   public void extractRenderState(Witch arg0_md7edc4e04db698f0, WitchRenderState arg1_md7edc4e04db698f0, float arg2_md7edc4e04db698f0) {
      super.extractRenderState(arg0_md7edc4e04db698f0, arg1_md7edc4e04db698f0, arg2_md7edc4e04db698f0);
      HoldingEntityRenderState.extractHoldingEntityRenderState(arg0_md7edc4e04db698f0, arg1_md7edc4e04db698f0, this.itemModelResolver);
      arg1_md7edc4e04db698f0.entityId = arg0_md7edc4e04db698f0.getId();
      ItemStack local4_1_md7edc4e04db698f0 = arg0_md7edc4e04db698f0.getMainHandItem();
      arg1_md7edc4e04db698f0.isHoldingItem = !local4_1_md7edc4e04db698f0.isEmpty();
      arg1_md7edc4e04db698f0.isHoldingPotion = local4_1_md7edc4e04db698f0.is(Items.POTION);
   }

   public WitchRenderer(EntityRendererProvider.Context arg0_m0712b1e57799fe35) {
      super(arg0_m0712b1e57799fe35, new WitchModel(arg0_m0712b1e57799fe35.bakeLayer(ModelLayers.WITCH)), 0.5F);
      this.addLayer(new WitchItemLayer(this));
   }
}
