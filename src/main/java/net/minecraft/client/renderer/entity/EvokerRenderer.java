package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EvokerRenderer<T extends SpellcasterIllager> extends IllagerRenderer<T, EvokerRenderState> {
   private static final ResourceLocation EVOKER_ILLAGER = ResourceLocation.withDefaultNamespace("textures/entity/illager/evoker.png");

   public EvokerRenderState createRenderState() {
      return new EvokerRenderState();
   }

   public void extractRenderState(T arg0_m169f571e84260fe7, EvokerRenderState arg1_m169f571e84260fe7, float arg2_m169f571e84260fe7) {
      super.extractRenderState(arg0_m169f571e84260fe7, arg1_m169f571e84260fe7, arg2_m169f571e84260fe7);
      arg1_m169f571e84260fe7.isCastingSpell = arg0_m169f571e84260fe7.isCastingSpell();
   }

   public ResourceLocation getTextureLocation(EvokerRenderState arg0_m9d062b652b405394) {
      return EVOKER_ILLAGER;
   }

   public EvokerRenderer(EntityRendererProvider.Context arg0_me6e0a3d150338600) {
      super(arg0_me6e0a3d150338600, new IllagerModel<>(arg0_me6e0a3d150338600.bakeLayer(ModelLayers.EVOKER)), 0.5F);
      this.addLayer(
         new ItemInHandLayer<EvokerRenderState, IllagerModel<EvokerRenderState>>(this) {
            public void render(
               PoseStack arg0_m4d63a26aa660e981,
               MultiBufferSource arg1_m4d63a26aa660e981,
               int arg2_m4d63a26aa660e981,
               EvokerRenderState arg3_m4d63a26aa660e981,
               float arg4_m4d63a26aa660e981,
               float arg5_m4d63a26aa660e981
            ) {
               if (arg3_m4d63a26aa660e981.isCastingSpell) {
                  super.render(
                     arg0_m4d63a26aa660e981,
                     arg1_m4d63a26aa660e981,
                     arg2_m4d63a26aa660e981,
                     arg3_m4d63a26aa660e981,
                     arg4_m4d63a26aa660e981,
                     arg5_m4d63a26aa660e981
                  );
               }
            }
         }
      );
   }
}
