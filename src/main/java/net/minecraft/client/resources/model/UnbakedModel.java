package net.minecraft.client.resources.model;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface UnbakedModel extends ResolvableModel {
   boolean DEFAULT_AMBIENT_OCCLUSION = true;
   UnbakedModel.GuiLight DEFAULT_GUI_LIGHT = UnbakedModel.GuiLight.SIDE;

   static BakedModel bakeWithTopModelValues(UnbakedModel arg0_mf132e08194ffce9a, ModelBaker arg1_mf132e08194ffce9a, ModelState arg2_mf132e08194ffce9a) {
      TextureSlots local3_1_mf132e08194ffce9a = getTopTextureSlots(arg0_mf132e08194ffce9a, arg1_mf132e08194ffce9a.rootName());
      boolean local4_2_mf132e08194ffce9a = getTopAmbientOcclusion(arg0_mf132e08194ffce9a);
      boolean local5_3_mf132e08194ffce9a = getTopGuiLight(arg0_mf132e08194ffce9a).lightLikeBlock();
      ItemTransforms local6_4_mf132e08194ffce9a = getTopTransforms(arg0_mf132e08194ffce9a);
      return arg0_mf132e08194ffce9a.bake(
         local3_1_mf132e08194ffce9a,
         arg1_mf132e08194ffce9a,
         arg2_mf132e08194ffce9a,
         local4_2_mf132e08194ffce9a,
         local5_3_mf132e08194ffce9a,
         local6_4_mf132e08194ffce9a
      );
   }

   @Nullable
   default UnbakedModel getParent() {
      return null;
   }

   default TextureSlots.Data getTextureSlots() {
      return TextureSlots.Data.EMPTY;
   }

   @Nullable
   default Boolean getAmbientOcclusion() {
      return null;
   }

   static TextureSlots getTopTextureSlots(UnbakedModel arg0_md8d0323da26f08f5, ModelDebugName arg1_md8d0323da26f08f5) {
      TextureSlots.Resolver local2_1_md8d0323da26f08f5 = new TextureSlots.Resolver();

      while (arg0_md8d0323da26f08f5 != null) {
         local2_1_md8d0323da26f08f5.addLast(arg0_md8d0323da26f08f5.getTextureSlots());
         arg0_md8d0323da26f08f5 = arg0_md8d0323da26f08f5.getParent();
      }

      return local2_1_md8d0323da26f08f5.resolve(arg1_md8d0323da26f08f5);
   }

   static ItemTransform getTopTransform(UnbakedModel arg0_mfb80b5b8a147fe58, ItemDisplayContext arg1_mfb80b5b8a147fe58) {
      while (arg0_mfb80b5b8a147fe58 != null) {
         ItemTransforms local2_1_mfb80b5b8a147fe58 = arg0_mfb80b5b8a147fe58.getTransforms();
         if (local2_1_mfb80b5b8a147fe58 != null) {
            ItemTransform local3_2_mfb80b5b8a147fe58 = local2_1_mfb80b5b8a147fe58.getTransform(arg1_mfb80b5b8a147fe58);
            if (local3_2_mfb80b5b8a147fe58 != ItemTransform.NO_TRANSFORM) {
               return local3_2_mfb80b5b8a147fe58;
            }
         }

         arg0_mfb80b5b8a147fe58 = arg0_mfb80b5b8a147fe58.getParent();
      }

      return ItemTransform.NO_TRANSFORM;
   }

   @Nullable
   default ItemTransforms getTransforms() {
      return null;
   }

   static ItemTransforms getTopTransforms(UnbakedModel arg0_m024b2d5cda154902) {
      ItemTransform local1_1_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
      ItemTransform local2_2_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
      ItemTransform local3_3_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
      ItemTransform local4_4_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
      ItemTransform local5_5_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.HEAD);
      ItemTransform local6_6_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.GUI);
      ItemTransform local7_7_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.GROUND);
      ItemTransform local8_8_m024b2d5cda154902 = getTopTransform(arg0_m024b2d5cda154902, ItemDisplayContext.FIXED);
      return new ItemTransforms(
         local1_1_m024b2d5cda154902,
         local2_2_m024b2d5cda154902,
         local3_3_m024b2d5cda154902,
         local4_4_m024b2d5cda154902,
         local5_5_m024b2d5cda154902,
         local6_6_m024b2d5cda154902,
         local7_7_m024b2d5cda154902,
         local8_8_m024b2d5cda154902
      );
   }

   static UnbakedModel.GuiLight getTopGuiLight(UnbakedModel arg0_m3c679e487a61c196) {
      while (arg0_m3c679e487a61c196 != null) {
         UnbakedModel.GuiLight local1_1_m3c679e487a61c196 = arg0_m3c679e487a61c196.getGuiLight();
         if (local1_1_m3c679e487a61c196 != null) {
            return local1_1_m3c679e487a61c196;
         }

         arg0_m3c679e487a61c196 = arg0_m3c679e487a61c196.getParent();
      }

      return DEFAULT_GUI_LIGHT;
   }

   @Nullable
   default UnbakedModel.GuiLight getGuiLight() {
      return null;
   }

   BakedModel bake(TextureSlots var1, ModelBaker var2, ModelState var3, boolean var4, boolean var5, ItemTransforms var6);

   static boolean getTopAmbientOcclusion(UnbakedModel arg0_mfeabc40ac8f2f3c6) {
      while (arg0_mfeabc40ac8f2f3c6 != null) {
         Boolean local1_1_mfeabc40ac8f2f3c6 = arg0_mfeabc40ac8f2f3c6.getAmbientOcclusion();
         if (local1_1_mfeabc40ac8f2f3c6 != null) {
            return local1_1_mfeabc40ac8f2f3c6;
         }

         arg0_mfeabc40ac8f2f3c6 = arg0_mfeabc40ac8f2f3c6.getParent();
      }

      return true;
   }

   @OnlyIn(Dist.CLIENT)
   enum GuiLight {
      FRONT("front"),
      SIDE("side");

      private final String name;

      GuiLight(String var3) {
         this.name = var3;
      }

      public static UnbakedModel.GuiLight getByName(String var0) {
         for (UnbakedModel.GuiLight var4 : values()) {
            if (var4.name.equals(var0)) {
               return var4;
            }
         }

         throw new IllegalArgumentException("Invalid gui light: " + var0);
      }

      public boolean lightLikeBlock() {
         return this == SIDE;
      }
   }
}
