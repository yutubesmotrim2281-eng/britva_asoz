package net.minecraft.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ItemStackRenderState {
   ItemDisplayContext displayContext = ItemDisplayContext.NONE;
   boolean isLeftHand;
   private int activeLayerCount;
   private ItemStackRenderState.LayerRenderState[] layers = new ItemStackRenderState.LayerRenderState[]{new ItemStackRenderState.LayerRenderState()};

   public ItemTransform transform() {
      return this.firstLayer().transform();
   }

   public boolean usesBlockLight() {
      return this.firstLayer().usesBlockLight();
   }

   public boolean isGui3d() {
      return this.firstLayer().isGui3d();
   }

   public void clear() {
      this.displayContext = ItemDisplayContext.NONE;
      this.isLeftHand = false;

      for (int local1_1_m8a64ec13a6f8ce67 = 0; local1_1_m8a64ec13a6f8ce67 < this.activeLayerCount; local1_1_m8a64ec13a6f8ce67++) {
         this.layers[local1_1_m8a64ec13a6f8ce67].clear();
      }

      this.activeLayerCount = 0;
   }

   public void render(PoseStack arg0_ma2a2ac47f987032a, MultiBufferSource arg1_ma2a2ac47f987032a, int arg2_ma2a2ac47f987032a, int arg3_ma2a2ac47f987032a) {
      for (int local5_1_ma2a2ac47f987032a = 0; local5_1_ma2a2ac47f987032a < this.activeLayerCount; local5_1_ma2a2ac47f987032a++) {
         this.layers[local5_1_ma2a2ac47f987032a].render(arg0_ma2a2ac47f987032a, arg1_ma2a2ac47f987032a, arg2_ma2a2ac47f987032a, arg3_ma2a2ac47f987032a);
      }
   }

   @Nullable
   public TextureAtlasSprite pickParticleIcon(RandomSource arg0_mbc51a185b1cda782) {
      if (this.activeLayerCount == 0) {
         return null;
      }

      BakedModel local2_2_mbc51a185b1cda782 = this.layers[arg0_mbc51a185b1cda782.nextInt(this.activeLayerCount)].model;
      return local2_2_mbc51a185b1cda782 == null ? null : local2_2_mbc51a185b1cda782.getParticleIcon();
   }

   public boolean isEmpty() {
      return this.activeLayerCount == 0;
   }

   public void ensureCapacity(int arg0_m0b017198cae53bd1) {
      int local2_1_m0b017198cae53bd1 = this.layers.length;
      int local3_2_m0b017198cae53bd1 = this.activeLayerCount + arg0_m0b017198cae53bd1;
      if (local3_2_m0b017198cae53bd1 > local2_1_m0b017198cae53bd1) {
         this.layers = Arrays.copyOf(this.layers, local3_2_m0b017198cae53bd1);

         for (int local4_3_m0b017198cae53bd1 = local2_1_m0b017198cae53bd1;
            local4_3_m0b017198cae53bd1 < local3_2_m0b017198cae53bd1;
            local4_3_m0b017198cae53bd1++
         ) {
            this.layers[local4_3_m0b017198cae53bd1] = new ItemStackRenderState.LayerRenderState();
         }
      }
   }

   public ItemStackRenderState.LayerRenderState newLayer() {
      this.ensureCapacity(1);
      return this.layers[this.activeLayerCount++];
   }

   private ItemStackRenderState.LayerRenderState firstLayer() {
      return this.layers[0];
   }

   @OnlyIn(Dist.CLIENT)
   public enum FoilType {
      NONE,
      STANDARD,
      SPECIAL;
   }

   @OnlyIn(Dist.CLIENT)
   public class LayerRenderState {
      @Nullable
      BakedModel model;
      @Nullable
      private RenderType renderType;
      private ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.NONE;
      private int[] tintLayers = new int[0];
      @Nullable
      private SpecialModelRenderer<Object> specialRenderer;
      @Nullable
      private Object argumentForSpecialRendering;

      ItemTransform transform() {
         return this.model != null ? this.model.getTransforms().getTransform(ItemStackRenderState.this.displayContext) : ItemTransform.NO_TRANSFORM;
      }

      public <T> void setupSpecialModel(SpecialModelRenderer<T> arg0_mb09c01315eb2cec5, @Nullable T arg1_mb09c01315eb2cec5, BakedModel arg2_mb09c01315eb2cec5) {
         this.model = arg2_mb09c01315eb2cec5;
         this.specialRenderer = eraseSpecialRenderer(arg0_mb09c01315eb2cec5);
         this.argumentForSpecialRendering = arg1_mb09c01315eb2cec5;
      }

      boolean isGui3d() {
         return this.model != null && this.model.isGui3d();
      }

      public int[] prepareTintLayers(int arg0_m6f2c98666ac3f450) {
         if (arg0_m6f2c98666ac3f450 > this.tintLayers.length) {
            this.tintLayers = new int[arg0_m6f2c98666ac3f450];
            Arrays.fill(this.tintLayers, -1);
         }

         return this.tintLayers;
      }

      public void clear() {
         this.model = null;
         this.renderType = null;
         this.foilType = ItemStackRenderState.FoilType.NONE;
         this.specialRenderer = null;
         this.argumentForSpecialRendering = null;
         Arrays.fill(this.tintLayers, -1);
      }

      void render(PoseStack arg0_mcac1e9604cc6f932, MultiBufferSource arg1_mcac1e9604cc6f932, int arg2_mcac1e9604cc6f932, int arg3_mcac1e9604cc6f932) {
         arg0_mcac1e9604cc6f932.pushPose();
         this.transform().apply(ItemStackRenderState.this.isLeftHand, arg0_mcac1e9604cc6f932);
         arg0_mcac1e9604cc6f932.translate(-0.5F, -0.5F, -0.5F);
         if (this.specialRenderer != null) {
            this.specialRenderer
               .render(
                  this.argumentForSpecialRendering,
                  ItemStackRenderState.this.displayContext,
                  arg0_mcac1e9604cc6f932,
                  arg1_mcac1e9604cc6f932,
                  arg2_mcac1e9604cc6f932,
                  arg3_mcac1e9604cc6f932,
                  this.foilType != ItemStackRenderState.FoilType.NONE
               );
         } else if (this.model != null) {
            ItemRenderer.renderItem(
               ItemStackRenderState.this.displayContext,
               arg0_mcac1e9604cc6f932,
               arg1_mcac1e9604cc6f932,
               arg2_mcac1e9604cc6f932,
               arg3_mcac1e9604cc6f932,
               this.tintLayers,
               this.model,
               this.renderType,
               this.foilType
            );
         }

         arg0_mcac1e9604cc6f932.popPose();
      }

      public void setFoilType(ItemStackRenderState.FoilType arg0_m5df5aebcd3436657) {
         this.foilType = arg0_m5df5aebcd3436657;
      }

      private static SpecialModelRenderer<Object> eraseSpecialRenderer(SpecialModelRenderer<?> arg0_m233f1f5634f03f06) {
         return (SpecialModelRenderer<Object>)arg0_m233f1f5634f03f06;
      }

      public void setupBlockModel(BakedModel arg0_m79f8e05bae30302b, RenderType arg1_m79f8e05bae30302b) {
         this.model = arg0_m79f8e05bae30302b;
         this.renderType = arg1_m79f8e05bae30302b;
      }

      boolean usesBlockLight() {
         return this.model != null && this.model.usesBlockLight();
      }
   }
}
