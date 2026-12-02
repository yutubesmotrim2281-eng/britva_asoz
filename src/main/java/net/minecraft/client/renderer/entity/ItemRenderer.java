package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import sg.MatrixUtil;
import sg.HandPoseEditorRenderer;

@OnlyIn(Dist.CLIENT)
public class ItemRenderer {
   public static final ResourceLocation ENCHANTED_GLINT_ENTITY = ResourceLocation.withDefaultNamespace("textures/misc/enchanted_glint_entity.png");
   public static final ResourceLocation ENCHANTED_GLINT_ITEM = ResourceLocation.withDefaultNamespace("textures/misc/enchanted_glint_item.png");
   public static final int GUI_SLOT_CENTER_X = 8;
   public static final int GUI_SLOT_CENTER_Y = 8;
   public static final int ITEM_DECORATION_BLIT_OFFSET = 200;
   public static final float COMPASS_FOIL_UI_SCALE = 0.5F;
   public static final float COMPASS_FOIL_FIRST_PERSON_SCALE = 0.75F;
   public static final float COMPASS_FOIL_TEXTURE_SCALE = 0.0078125F;
   public static final int NO_TINT = -1;
   private final ItemModelResolver resolver;
   private final ItemStackRenderState scratchItemStackRenderState = new ItemStackRenderState();
   private static final Direction[] DIRECTIONS = Direction.values();
   private static final ThreadLocal<RandomSource> MODEL_RANDOM = ThreadLocal.withInitial(RandomSource::create);
   private static boolean britvaRenderItemGui;
   private static boolean britvaSkipEdgeOn;

   public static void renderItem(
      ItemDisplayContext arg0_m6a5044a2445d4e8f,
      PoseStack arg1_m6a5044a2445d4e8f,
      MultiBufferSource arg2_m6a5044a2445d4e8f,
      int arg3_m6a5044a2445d4e8f,
      int arg4_m6a5044a2445d4e8f,
      int[] arg5_m6a5044a2445d4e8f,
      BakedModel arg6_m6a5044a2445d4e8f,
      RenderType arg7_m6a5044a2445d4e8f,
      ItemStackRenderState.FoilType arg8_m6a5044a2445d4e8f
   ) {
      VertexConsumer local9_4_m6a5044a2445d4e8f;
      if (arg8_m6a5044a2445d4e8f == ItemStackRenderState.FoilType.SPECIAL) {
         PoseStack.Pose local10_1_m6a5044a2445d4e8f = arg1_m6a5044a2445d4e8f.last().copy();
         if (arg0_m6a5044a2445d4e8f == ItemDisplayContext.GUI) {
            sg.MatrixUtil.mulComponentWise(local10_1_m6a5044a2445d4e8f.pose(), 0.5F);
         } else if (arg0_m6a5044a2445d4e8f.firstPerson()) {
            sg.MatrixUtil.mulComponentWise(local10_1_m6a5044a2445d4e8f.pose(), 0.75F);
         }

         local9_4_m6a5044a2445d4e8f = getCompassFoilBuffer(arg2_m6a5044a2445d4e8f, arg7_m6a5044a2445d4e8f, local10_1_m6a5044a2445d4e8f);
      } else {
         local9_4_m6a5044a2445d4e8f = getFoilBuffer(
            arg2_m6a5044a2445d4e8f, arg7_m6a5044a2445d4e8f, true, arg8_m6a5044a2445d4e8f != ItemStackRenderState.FoilType.NONE
         );
      }

      renderModelLists(
         arg6_m6a5044a2445d4e8f, arg5_m6a5044a2445d4e8f, arg3_m6a5044a2445d4e8f, arg4_m6a5044a2445d4e8f, arg1_m6a5044a2445d4e8f, local9_4_m6a5044a2445d4e8f
      );
   }

   public static VertexConsumer getArmorFoilBuffer(MultiBufferSource arg0_m1328325fbe3b0a63, RenderType arg1_m1328325fbe3b0a63, boolean arg2_m1328325fbe3b0a63) {
      return arg2_m1328325fbe3b0a63
         ? VertexMultiConsumer.create(arg0_m1328325fbe3b0a63.getBuffer(RenderType.armorEntityGlint()), arg0_m1328325fbe3b0a63.getBuffer(arg1_m1328325fbe3b0a63))
         : arg0_m1328325fbe3b0a63.getBuffer(arg1_m1328325fbe3b0a63);
   }

   private static VertexConsumer getCompassFoilBuffer(
      MultiBufferSource arg0_mb630df39f9f01595, RenderType arg1_mb630df39f9f01595, PoseStack.Pose arg2_mb630df39f9f01595
   ) {
      return VertexMultiConsumer.create(
         new com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator(arg0_mb630df39f9f01595.getBuffer(RenderType.glint()), arg2_mb630df39f9f01595, 0.0078125F),
         arg0_mb630df39f9f01595.getBuffer(arg1_mb630df39f9f01595)
      );
   }

   private static void renderQuadList(
      PoseStack arg0_me09543d0459a57c7,
      VertexConsumer arg1_me09543d0459a57c7,
      List<BakedQuad> arg2_me09543d0459a57c7,
      int[] arg3_me09543d0459a57c7,
      int arg4_me09543d0459a57c7,
      int arg5_me09543d0459a57c7
   ) {
      PoseStack.Pose local6_1_me09543d0459a57c7 = arg0_me09543d0459a57c7.last();
      boolean local7_4_me09543d0459a57c7 = britvaSkipEdgeOn && britvaAxisAligned(local6_1_me09543d0459a57c7.pose());

      for (BakedQuad local9_6_me09543d0459a57c7 : arg2_me09543d0459a57c7) {
         if (!local7_4_me09543d0459a57c7 || !britvaEdgeOn(local9_6_me09543d0459a57c7.getVertices())) {
            float local10_9_me09543d0459a57c7;
            float local11_10_me09543d0459a57c7;
            float local12_11_me09543d0459a57c7;
            float local13_12_me09543d0459a57c7;
            if (local9_6_me09543d0459a57c7.isTinted()) {
               int local14_8_me09543d0459a57c7 = getLayerColorSafe(arg3_me09543d0459a57c7, local9_6_me09543d0459a57c7.getTintIndex());
               local10_9_me09543d0459a57c7 = ARGB.alpha(local14_8_me09543d0459a57c7) / 255.0F;
               local11_10_me09543d0459a57c7 = ARGB.red(local14_8_me09543d0459a57c7) / 255.0F;
               local12_11_me09543d0459a57c7 = ARGB.green(local14_8_me09543d0459a57c7) / 255.0F;
               local13_12_me09543d0459a57c7 = ARGB.blue(local14_8_me09543d0459a57c7) / 255.0F;
            } else {
               local10_9_me09543d0459a57c7 = 1.0F;
               local11_10_me09543d0459a57c7 = 1.0F;
               local12_11_me09543d0459a57c7 = 1.0F;
               local13_12_me09543d0459a57c7 = 1.0F;
            }

            arg1_me09543d0459a57c7.putBulkData(
               local6_1_me09543d0459a57c7,
               local9_6_me09543d0459a57c7,
               local11_10_me09543d0459a57c7,
               local12_11_me09543d0459a57c7,
               local13_12_me09543d0459a57c7,
               local10_9_me09543d0459a57c7,
               arg4_me09543d0459a57c7,
               arg5_me09543d0459a57c7
            );
         }
      }
   }

   private static boolean britvaEdgeOn(int[] arg0_m8983fdf1a446bd9a) {
      if (arg0_m8983fdf1a446bd9a.length != 32) {
         return false;
      }

      float local1_2_m8983fdf1a446bd9a = Float.intBitsToFloat(arg0_m8983fdf1a446bd9a[0]);
      float local2_3_m8983fdf1a446bd9a = Float.intBitsToFloat(arg0_m8983fdf1a446bd9a[1]);
      boolean local3_4_m8983fdf1a446bd9a = true;
      boolean local4_5_m8983fdf1a446bd9a = true;

      for (int local5_6_m8983fdf1a446bd9a = 1; local5_6_m8983fdf1a446bd9a < 4; local5_6_m8983fdf1a446bd9a++) {
         if (Float.intBitsToFloat(arg0_m8983fdf1a446bd9a[local5_6_m8983fdf1a446bd9a * 8]) != local1_2_m8983fdf1a446bd9a) {
            local3_4_m8983fdf1a446bd9a = false;
         }

         if (Float.intBitsToFloat(arg0_m8983fdf1a446bd9a[local5_6_m8983fdf1a446bd9a * 8 + 1]) != local2_3_m8983fdf1a446bd9a) {
            local4_5_m8983fdf1a446bd9a = false;
         }
      }

      return local3_4_m8983fdf1a446bd9a || local4_5_m8983fdf1a446bd9a;
   }

   public void renderStatic(
      @Nullable LivingEntity arg0_mfae254a90ccf19c1,
      ItemStack arg1_mfae254a90ccf19c1,
      ItemDisplayContext arg2_mfae254a90ccf19c1,
      boolean arg3_mfae254a90ccf19c1,
      PoseStack arg4_mfae254a90ccf19c1,
      MultiBufferSource arg5_mfae254a90ccf19c1,
      @Nullable Level arg6_mfae254a90ccf19c1,
      int arg7_mfae254a90ccf19c1,
      int arg8_mfae254a90ccf19c1,
      int arg9_mfae254a90ccf19c1
   ) {
      this.resolver
         .updateForTopItem(
            this.scratchItemStackRenderState,
            arg1_mfae254a90ccf19c1,
            arg2_mfae254a90ccf19c1,
            arg3_mfae254a90ccf19c1,
            arg6_mfae254a90ccf19c1,
            arg0_mfae254a90ccf19c1,
            arg9_mfae254a90ccf19c1
         );
      if (sg.HandPoseEditorRenderer.shouldCapture(arg2_mfae254a90ccf19c1)) {
         this.scratchItemStackRenderState
            .render(arg4_mfae254a90ccf19c1, sg.HandPoseEditorRenderer.beginCapture(arg5_mfae254a90ccf19c1), arg7_mfae254a90ccf19c1, arg8_mfae254a90ccf19c1);
         sg.HandPoseEditorRenderer.endCapture(arg3_mfae254a90ccf19c1);
      } else {
         this.scratchItemStackRenderState.render(arg4_mfae254a90ccf19c1, arg5_mfae254a90ccf19c1, arg7_mfae254a90ccf19c1, arg8_mfae254a90ccf19c1);
      }
   }

   private static int getLayerColorSafe(int[] arg0_m64fa1deeb2506c2f, int arg1_m64fa1deeb2506c2f) {
      return arg1_m64fa1deeb2506c2f >= arg0_m64fa1deeb2506c2f.length ? -1 : arg0_m64fa1deeb2506c2f[arg1_m64fa1deeb2506c2f];
   }

   public void renderStatic(
      ItemStack arg0_m64ac71c8defeed2a,
      ItemDisplayContext arg1_m64ac71c8defeed2a,
      int arg2_m64ac71c8defeed2a,
      int arg3_m64ac71c8defeed2a,
      PoseStack arg4_m64ac71c8defeed2a,
      MultiBufferSource arg5_m64ac71c8defeed2a,
      @Nullable Level arg6_m64ac71c8defeed2a,
      int arg7_m64ac71c8defeed2a
   ) {
      this.renderStatic(
         null,
         arg0_m64ac71c8defeed2a,
         arg1_m64ac71c8defeed2a,
         false,
         arg4_m64ac71c8defeed2a,
         arg5_m64ac71c8defeed2a,
         arg6_m64ac71c8defeed2a,
         arg2_m64ac71c8defeed2a,
         arg3_m64ac71c8defeed2a,
         arg7_m64ac71c8defeed2a
      );
   }

   public ItemRenderer(ItemModelResolver arg0_m958318165e323bdf) {
      this.resolver = arg0_m958318165e323bdf;
   }

   public static VertexConsumer getFoilBuffer(
      MultiBufferSource arg0_m7f376978a50684e8, RenderType arg1_m7f376978a50684e8, boolean arg2_m7f376978a50684e8, boolean arg3_m7f376978a50684e8
   ) {
      if (!arg3_m7f376978a50684e8) {
         return arg0_m7f376978a50684e8.getBuffer(arg1_m7f376978a50684e8);
      } else {
         return Minecraft.useShaderTransparency() && arg1_m7f376978a50684e8 == Sheets.translucentItemSheet()
            ? VertexMultiConsumer.create(
               arg0_m7f376978a50684e8.getBuffer(RenderType.glintTranslucent()), arg0_m7f376978a50684e8.getBuffer(arg1_m7f376978a50684e8)
            )
            : VertexMultiConsumer.create(
               arg0_m7f376978a50684e8.getBuffer(arg2_m7f376978a50684e8 ? RenderType.glint() : RenderType.entityGlint()),
               arg0_m7f376978a50684e8.getBuffer(arg1_m7f376978a50684e8)
            );
      }
   }

   private static void renderModelLists(
      BakedModel arg0_m39ebb99cb14d4b73,
      int[] arg1_m39ebb99cb14d4b73,
      int arg2_m39ebb99cb14d4b73,
      int arg3_m39ebb99cb14d4b73,
      PoseStack arg4_m39ebb99cb14d4b73,
      VertexConsumer arg5_m39ebb99cb14d4b73
   ) {
      RandomSource local6_1_m39ebb99cb14d4b73 = MODEL_RANDOM.get();
      long local7_2_m39ebb99cb14d4b73 = 42L;

      for (Direction local12_4_m39ebb99cb14d4b73 : DIRECTIONS) {
         local6_1_m39ebb99cb14d4b73.setSeed(42L);
         renderQuadList(
            arg4_m39ebb99cb14d4b73,
            arg5_m39ebb99cb14d4b73,
            arg0_m39ebb99cb14d4b73.getQuads(null, local12_4_m39ebb99cb14d4b73, local6_1_m39ebb99cb14d4b73),
            arg1_m39ebb99cb14d4b73,
            arg2_m39ebb99cb14d4b73,
            arg3_m39ebb99cb14d4b73
         );
      }

      local6_1_m39ebb99cb14d4b73.setSeed(42L);
      renderQuadList(
         arg4_m39ebb99cb14d4b73,
         arg5_m39ebb99cb14d4b73,
         arg0_m39ebb99cb14d4b73.getQuads(null, null, local6_1_m39ebb99cb14d4b73),
         arg1_m39ebb99cb14d4b73,
         arg2_m39ebb99cb14d4b73,
         arg3_m39ebb99cb14d4b73
      );
   }

   public static boolean isRenderItemGui() {
      return britvaRenderItemGui;
   }

   public static void setSkipEdgeOn(boolean arg0_mbbbdd8d4fd5468bc) {
      britvaSkipEdgeOn = arg0_mbbbdd8d4fd5468bc;
   }

   private static boolean britvaAxisAligned(Matrix4f arg0_mca6a3a73c8d78183) {
      return arg0_mca6a3a73c8d78183.m10() == 0.0F
         && arg0_mca6a3a73c8d78183.m20() == 0.0F
         && arg0_mca6a3a73c8d78183.m01() == 0.0F
         && arg0_mca6a3a73c8d78183.m21() == 0.0F
         && arg0_mca6a3a73c8d78183.m03() == 0.0F
         && arg0_mca6a3a73c8d78183.m13() == 0.0F
         && arg0_mca6a3a73c8d78183.m23() == 0.0F;
   }

   public static void setRenderItemGui(boolean arg0_m97f9b52c05672800) {
      britvaRenderItemGui = arg0_m97f9b52c05672800;
   }
}
