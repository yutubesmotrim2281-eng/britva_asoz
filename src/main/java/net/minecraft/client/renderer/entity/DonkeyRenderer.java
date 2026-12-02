package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.DonkeyModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DonkeyRenderer<T extends AbstractChestedHorse> extends AbstractHorseRenderer<T, DonkeyRenderState, DonkeyModel> {
   public static final ResourceLocation DONKEY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/horse/donkey.png");
   public static final ResourceLocation MULE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/horse/mule.png");
   private final ResourceLocation texture;

   public DonkeyRenderState createRenderState() {
      return new DonkeyRenderState();
   }

   public DonkeyRenderer(
      EntityRendererProvider.Context arg0_m7fc857ec7d6b984c,
      ModelLayerLocation arg1_m7fc857ec7d6b984c,
      ModelLayerLocation arg2_m7fc857ec7d6b984c,
      boolean arg3_m7fc857ec7d6b984c
   ) {
      super(
         arg0_m7fc857ec7d6b984c,
         new DonkeyModel(arg0_m7fc857ec7d6b984c.bakeLayer(arg1_m7fc857ec7d6b984c)),
         new DonkeyModel(arg0_m7fc857ec7d6b984c.bakeLayer(arg2_m7fc857ec7d6b984c))
      );
      this.texture = arg3_m7fc857ec7d6b984c ? MULE_TEXTURE : DONKEY_TEXTURE;
   }

   public void extractRenderState(T arg0_mf004bad13ef57ab7, DonkeyRenderState arg1_mf004bad13ef57ab7, float arg2_mf004bad13ef57ab7) {
      super.extractRenderState(arg0_mf004bad13ef57ab7, arg1_mf004bad13ef57ab7, arg2_mf004bad13ef57ab7);
      arg1_mf004bad13ef57ab7.hasChest = arg0_mf004bad13ef57ab7.hasChest();
   }

   public ResourceLocation getTextureLocation(DonkeyRenderState arg0_mb7a7707208beb555) {
      return this.texture;
   }
}
