package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.AbstractEquineModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UndeadHorseRenderer extends AbstractHorseRenderer<AbstractHorse, EquineRenderState, AbstractEquineModel<EquineRenderState>> {
   private static final ResourceLocation ZOMBIE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_zombie.png");
   private static final ResourceLocation SKELETON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_skeleton.png");
   private final ResourceLocation texture;

   public UndeadHorseRenderer(
      EntityRendererProvider.Context arg0_md702814ea8213e61,
      ModelLayerLocation arg1_md702814ea8213e61,
      ModelLayerLocation arg2_md702814ea8213e61,
      boolean arg3_md702814ea8213e61
   ) {
      super(
         arg0_md702814ea8213e61,
         new HorseModel(arg0_md702814ea8213e61.bakeLayer(arg1_md702814ea8213e61)),
         new HorseModel(arg0_md702814ea8213e61.bakeLayer(arg2_md702814ea8213e61))
      );
      this.texture = arg3_md702814ea8213e61 ? SKELETON_TEXTURE : ZOMBIE_TEXTURE;
   }

   public EquineRenderState createRenderState() {
      return new EquineRenderState();
   }

   public ResourceLocation getTextureLocation(EquineRenderState arg0_ma1ce67ea7f33d18a) {
      return this.texture;
   }
}
