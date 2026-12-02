package net.minecraft.client.renderer.block.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.SpriteGetter;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class ItemModelGenerator implements UnbakedModel {
   public static final ResourceLocation GENERATED_ITEM_MODEL_ID = ResourceLocation.withDefaultNamespace("builtin/generated");
   public static final List<String> LAYERS = List.of("layer0", "layer1", "layer2", "layer3", "layer4");
   private static final float MIN_Z = 7.5F;
   private static final float MAX_Z = 8.5F;
   private static final TextureSlots.Data TEXTURE_SLOTS = new TextureSlots.Data.Builder().addReference("particle", "layer0").build();

   private BakedModel bake(
      TextureSlots arg0_me89f30651c8f1df1,
      SpriteGetter arg1_me89f30651c8f1df1,
      ModelState arg2_me89f30651c8f1df1,
      boolean arg3_me89f30651c8f1df1,
      boolean arg4_me89f30651c8f1df1,
      ItemTransforms arg5_me89f30651c8f1df1
   ) {
      TextureSlots.Data.Builder local7_1_me89f30651c8f1df1 = new TextureSlots.Data.Builder();
      List<BlockElement> local8_2_me89f30651c8f1df1 = new ArrayList<>();

      for (int local9_3_me89f30651c8f1df1 = 0; local9_3_me89f30651c8f1df1 < LAYERS.size(); local9_3_me89f30651c8f1df1++) {
         String local10_4_me89f30651c8f1df1 = LAYERS.get(local9_3_me89f30651c8f1df1);
         Material local11_5_me89f30651c8f1df1 = arg0_me89f30651c8f1df1.getMaterial(local10_4_me89f30651c8f1df1);
         if (local11_5_me89f30651c8f1df1 == null) {
            break;
         }

         local7_1_me89f30651c8f1df1.addTexture(local10_4_me89f30651c8f1df1, local11_5_me89f30651c8f1df1);
         SpriteContents local12_7_me89f30651c8f1df1 = arg1_me89f30651c8f1df1.get(local11_5_me89f30651c8f1df1).contents();
         local8_2_me89f30651c8f1df1.addAll(this.processFrames(local9_3_me89f30651c8f1df1, local10_4_me89f30651c8f1df1, local12_7_me89f30651c8f1df1));
      }

      return SimpleBakedModel.bakeElements(
         local8_2_me89f30651c8f1df1,
         arg0_me89f30651c8f1df1,
         arg1_me89f30651c8f1df1,
         arg2_me89f30651c8f1df1,
         arg3_me89f30651c8f1df1,
         arg4_me89f30651c8f1df1,
         false,
         arg5_me89f30651c8f1df1
      );
   }

   private void checkTransition(
      ItemModelGenerator.SpanFacing arg0_m6454b938dcb563ff,
      List<ItemModelGenerator.Span> arg1_m6454b938dcb563ff,
      SpriteContents arg2_m6454b938dcb563ff,
      int arg3_m6454b938dcb563ff,
      int arg4_m6454b938dcb563ff,
      int arg5_m6454b938dcb563ff,
      int arg6_m6454b938dcb563ff,
      int arg7_m6454b938dcb563ff,
      boolean arg8_m6454b938dcb563ff
   ) {
      boolean local10_3_m6454b938dcb563ff = this.isTransparent(
            arg2_m6454b938dcb563ff,
            arg3_m6454b938dcb563ff,
            arg4_m6454b938dcb563ff + arg0_m6454b938dcb563ff.getXOffset(),
            arg5_m6454b938dcb563ff + arg0_m6454b938dcb563ff.getYOffset(),
            arg6_m6454b938dcb563ff,
            arg7_m6454b938dcb563ff
         )
         && arg8_m6454b938dcb563ff;
      if (local10_3_m6454b938dcb563ff) {
         this.createOrExpandSpan(arg1_m6454b938dcb563ff, arg0_m6454b938dcb563ff, arg4_m6454b938dcb563ff, arg5_m6454b938dcb563ff);
      }
   }

   private List<BlockElement> processFrames(int arg0_m5c568d95a04fcca0, String arg1_m5c568d95a04fcca0, SpriteContents arg2_m5c568d95a04fcca0) {
      Map<Direction, BlockElementFace> local4_1_m5c568d95a04fcca0 = Map.of(
         Direction.SOUTH,
         new BlockElementFace(null, arg0_m5c568d95a04fcca0, arg1_m5c568d95a04fcca0, new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)),
         Direction.NORTH,
         new BlockElementFace(null, arg0_m5c568d95a04fcca0, arg1_m5c568d95a04fcca0, new BlockFaceUV(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0))
      );
      List<BlockElement> local5_2_m5c568d95a04fcca0 = new ArrayList<>();
      local5_2_m5c568d95a04fcca0.add(new BlockElement(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), local4_1_m5c568d95a04fcca0));
      local5_2_m5c568d95a04fcca0.addAll(this.createSideElements(arg2_m5c568d95a04fcca0, arg1_m5c568d95a04fcca0, arg0_m5c568d95a04fcca0));
      return local5_2_m5c568d95a04fcca0;
   }

   @Override
   public BakedModel bake(
      TextureSlots arg0_mb2bc40366026efa9,
      ModelBaker arg1_mb2bc40366026efa9,
      ModelState arg2_mb2bc40366026efa9,
      boolean arg3_mb2bc40366026efa9,
      boolean arg4_mb2bc40366026efa9,
      ItemTransforms arg5_mb2bc40366026efa9
   ) {
      return this.bake(
         arg0_mb2bc40366026efa9,
         arg1_mb2bc40366026efa9.sprites(),
         arg2_mb2bc40366026efa9,
         arg3_mb2bc40366026efa9,
         arg4_mb2bc40366026efa9,
         arg5_mb2bc40366026efa9
      );
   }

   private List<ItemModelGenerator.Span> getSpans(SpriteContents arg0_m98d61af05b8045b5) {
      int local2_1_m98d61af05b8045b5 = arg0_m98d61af05b8045b5.width();
      int local3_2_m98d61af05b8045b5 = arg0_m98d61af05b8045b5.height();
      List<ItemModelGenerator.Span> local4_3_m98d61af05b8045b5 = new ArrayList<>();
      arg0_m98d61af05b8045b5.getUniqueFrames()
         .forEach(
            arg4_m89c02dc8b7b90243 -> {
               for (int local6_1_m89c02dc8b7b90243 = 0; local6_1_m89c02dc8b7b90243 < local3_2_m98d61af05b8045b5; local6_1_m89c02dc8b7b90243++) {
                  for (int local7_2_m89c02dc8b7b90243 = 0; local7_2_m89c02dc8b7b90243 < local2_1_m98d61af05b8045b5; local7_2_m89c02dc8b7b90243++) {
                     boolean local8_5_m89c02dc8b7b90243 = !this.isTransparent(
                        arg0_m98d61af05b8045b5,
                        arg4_m89c02dc8b7b90243,
                        local7_2_m89c02dc8b7b90243,
                        local6_1_m89c02dc8b7b90243,
                        local2_1_m98d61af05b8045b5,
                        local3_2_m98d61af05b8045b5
                     );
                     this.checkTransition(
                        ItemModelGenerator.SpanFacing.UP,
                        local4_3_m98d61af05b8045b5,
                        arg0_m98d61af05b8045b5,
                        arg4_m89c02dc8b7b90243,
                        local7_2_m89c02dc8b7b90243,
                        local6_1_m89c02dc8b7b90243,
                        local2_1_m98d61af05b8045b5,
                        local3_2_m98d61af05b8045b5,
                        local8_5_m89c02dc8b7b90243
                     );
                     this.checkTransition(
                        ItemModelGenerator.SpanFacing.DOWN,
                        local4_3_m98d61af05b8045b5,
                        arg0_m98d61af05b8045b5,
                        arg4_m89c02dc8b7b90243,
                        local7_2_m89c02dc8b7b90243,
                        local6_1_m89c02dc8b7b90243,
                        local2_1_m98d61af05b8045b5,
                        local3_2_m98d61af05b8045b5,
                        local8_5_m89c02dc8b7b90243
                     );
                     this.checkTransition(
                        ItemModelGenerator.SpanFacing.LEFT,
                        local4_3_m98d61af05b8045b5,
                        arg0_m98d61af05b8045b5,
                        arg4_m89c02dc8b7b90243,
                        local7_2_m89c02dc8b7b90243,
                        local6_1_m89c02dc8b7b90243,
                        local2_1_m98d61af05b8045b5,
                        local3_2_m98d61af05b8045b5,
                        local8_5_m89c02dc8b7b90243
                     );
                     this.checkTransition(
                        ItemModelGenerator.SpanFacing.RIGHT,
                        local4_3_m98d61af05b8045b5,
                        arg0_m98d61af05b8045b5,
                        arg4_m89c02dc8b7b90243,
                        local7_2_m89c02dc8b7b90243,
                        local6_1_m89c02dc8b7b90243,
                        local2_1_m98d61af05b8045b5,
                        local3_2_m98d61af05b8045b5,
                        local8_5_m89c02dc8b7b90243
                     );
                  }
               }
            }
         );
      return local4_3_m98d61af05b8045b5;
   }

   @Override
   public void resolveDependencies(ResolvableModel.Resolver arg0_me7e5b45441abb896) {
   }

   @Override
   public TextureSlots.Data getTextureSlots() {
      return TEXTURE_SLOTS;
   }

   private void createOrExpandSpan(
      List<ItemModelGenerator.Span> arg0_m2016119dbf9dd283,
      ItemModelGenerator.SpanFacing arg1_m2016119dbf9dd283,
      int arg2_m2016119dbf9dd283,
      int arg3_m2016119dbf9dd283
   ) {
      ItemModelGenerator.Span local5_1_m2016119dbf9dd283 = null;

      for (ItemModelGenerator.Span local7_3_m2016119dbf9dd283 : arg0_m2016119dbf9dd283) {
         if (local7_3_m2016119dbf9dd283.getFacing() == arg1_m2016119dbf9dd283) {
            int local8_6_m2016119dbf9dd283 = arg1_m2016119dbf9dd283.isHorizontal() ? arg3_m2016119dbf9dd283 : arg2_m2016119dbf9dd283;
            if (local7_3_m2016119dbf9dd283.getAnchor() == local8_6_m2016119dbf9dd283) {
               local5_1_m2016119dbf9dd283 = local7_3_m2016119dbf9dd283;
               break;
            }
         }
      }

      int local6_11_m2016119dbf9dd283 = arg1_m2016119dbf9dd283.isHorizontal() ? arg3_m2016119dbf9dd283 : arg2_m2016119dbf9dd283;
      int local7_14_m2016119dbf9dd283 = arg1_m2016119dbf9dd283.isHorizontal() ? arg2_m2016119dbf9dd283 : arg3_m2016119dbf9dd283;
      if (local5_1_m2016119dbf9dd283 == null) {
         arg0_m2016119dbf9dd283.add(new ItemModelGenerator.Span(arg1_m2016119dbf9dd283, local7_14_m2016119dbf9dd283, local6_11_m2016119dbf9dd283));
      } else {
         local5_1_m2016119dbf9dd283.expand(local7_14_m2016119dbf9dd283);
      }
   }

   private boolean isTransparent(
      SpriteContents arg0_m5ea37eabdd04b5bc,
      int arg1_m5ea37eabdd04b5bc,
      int arg2_m5ea37eabdd04b5bc,
      int arg3_m5ea37eabdd04b5bc,
      int arg4_m5ea37eabdd04b5bc,
      int arg5_m5ea37eabdd04b5bc
   ) {
      return arg2_m5ea37eabdd04b5bc >= 0
            && arg3_m5ea37eabdd04b5bc >= 0
            && arg2_m5ea37eabdd04b5bc < arg4_m5ea37eabdd04b5bc
            && arg3_m5ea37eabdd04b5bc < arg5_m5ea37eabdd04b5bc
         ? arg0_m5ea37eabdd04b5bc.isTransparent(arg1_m5ea37eabdd04b5bc, arg2_m5ea37eabdd04b5bc, arg3_m5ea37eabdd04b5bc)
         : true;
   }

   @Nullable
   @Override
   public UnbakedModel.GuiLight getGuiLight() {
      return UnbakedModel.GuiLight.FRONT;
   }

   private List<BlockElement> createSideElements(SpriteContents arg0_mc30403e00c008978, String arg1_mc30403e00c008978, int arg2_mc30403e00c008978) {
      float local4_1_mc30403e00c008978 = arg0_mc30403e00c008978.width();
      float local5_2_mc30403e00c008978 = arg0_mc30403e00c008978.height();
      List<BlockElement> local6_3_mc30403e00c008978 = new ArrayList<>();

      for (ItemModelGenerator.Span local8_5_mc30403e00c008978 : this.getSpans(arg0_mc30403e00c008978)) {
         float local9_6_mc30403e00c008978 = 0.0F;
         float local10_7_mc30403e00c008978 = 0.0F;
         float local11_8_mc30403e00c008978 = 0.0F;
         float local12_9_mc30403e00c008978 = 0.0F;
         float local13_10_mc30403e00c008978 = 0.0F;
         float local14_11_mc30403e00c008978 = 0.0F;
         float local15_12_mc30403e00c008978 = 0.0F;
         float local16_13_mc30403e00c008978 = 0.0F;
         float local17_14_mc30403e00c008978 = 16.0F / local4_1_mc30403e00c008978;
         float local18_15_mc30403e00c008978 = 16.0F / local5_2_mc30403e00c008978;
         float local19_16_mc30403e00c008978 = local8_5_mc30403e00c008978.getMin();
         float local20_17_mc30403e00c008978 = local8_5_mc30403e00c008978.getMax();
         float local21_18_mc30403e00c008978 = local8_5_mc30403e00c008978.getAnchor();
         ItemModelGenerator.SpanFacing local22_19_mc30403e00c008978 = local8_5_mc30403e00c008978.getFacing();
         switch (local22_19_mc30403e00c008978) {
            case UP:
               local13_10_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local9_6_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local11_8_mc30403e00c008978 = local14_11_mc30403e00c008978 = local20_17_mc30403e00c008978 + 1.0F;
               local15_12_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local10_7_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local12_9_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local16_13_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               break;
            case DOWN:
               local15_12_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local16_13_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               local13_10_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local9_6_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local11_8_mc30403e00c008978 = local14_11_mc30403e00c008978 = local20_17_mc30403e00c008978 + 1.0F;
               local10_7_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               local12_9_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               break;
            case LEFT:
               local13_10_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local9_6_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local11_8_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local14_11_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               local16_13_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local10_7_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local12_9_mc30403e00c008978 = local15_12_mc30403e00c008978 = local20_17_mc30403e00c008978 + 1.0F;
               break;
            case RIGHT:
               local13_10_mc30403e00c008978 = local21_18_mc30403e00c008978;
               local14_11_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               local9_6_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               local11_8_mc30403e00c008978 = local21_18_mc30403e00c008978 + 1.0F;
               local16_13_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local10_7_mc30403e00c008978 = local19_16_mc30403e00c008978;
               local12_9_mc30403e00c008978 = local15_12_mc30403e00c008978 = local20_17_mc30403e00c008978 + 1.0F;
         }

         local9_6_mc30403e00c008978 *= local17_14_mc30403e00c008978;
         local11_8_mc30403e00c008978 *= local17_14_mc30403e00c008978;
         local10_7_mc30403e00c008978 *= local18_15_mc30403e00c008978;
         local12_9_mc30403e00c008978 *= local18_15_mc30403e00c008978;
         local10_7_mc30403e00c008978 = 16.0F - local10_7_mc30403e00c008978;
         local12_9_mc30403e00c008978 = 16.0F - local12_9_mc30403e00c008978;
         local13_10_mc30403e00c008978 *= local17_14_mc30403e00c008978;
         local14_11_mc30403e00c008978 *= local17_14_mc30403e00c008978;
         local15_12_mc30403e00c008978 *= local18_15_mc30403e00c008978;
         local16_13_mc30403e00c008978 *= local18_15_mc30403e00c008978;
         Map<Direction, BlockElementFace> local23_25_mc30403e00c008978 = Map.of(
            local22_19_mc30403e00c008978.getDirection(),
            new BlockElementFace(
               null,
               arg2_mc30403e00c008978,
               arg1_mc30403e00c008978,
               new BlockFaceUV(
                  new float[]{local13_10_mc30403e00c008978, local15_12_mc30403e00c008978, local14_11_mc30403e00c008978, local16_13_mc30403e00c008978}, 0
               )
            )
         );
         switch (local22_19_mc30403e00c008978) {
            case UP:
               local6_3_mc30403e00c008978.add(
                  new BlockElement(
                     new Vector3f(local9_6_mc30403e00c008978, local10_7_mc30403e00c008978, 7.5F),
                     new Vector3f(local11_8_mc30403e00c008978, local10_7_mc30403e00c008978, 8.5F),
                     local23_25_mc30403e00c008978
                  )
               );
               break;
            case DOWN:
               local6_3_mc30403e00c008978.add(
                  new BlockElement(
                     new Vector3f(local9_6_mc30403e00c008978, local12_9_mc30403e00c008978, 7.5F),
                     new Vector3f(local11_8_mc30403e00c008978, local12_9_mc30403e00c008978, 8.5F),
                     local23_25_mc30403e00c008978
                  )
               );
               break;
            case LEFT:
               local6_3_mc30403e00c008978.add(
                  new BlockElement(
                     new Vector3f(local9_6_mc30403e00c008978, local10_7_mc30403e00c008978, 7.5F),
                     new Vector3f(local9_6_mc30403e00c008978, local12_9_mc30403e00c008978, 8.5F),
                     local23_25_mc30403e00c008978
                  )
               );
               break;
            case RIGHT:
               local6_3_mc30403e00c008978.add(
                  new BlockElement(
                     new Vector3f(local11_8_mc30403e00c008978, local10_7_mc30403e00c008978, 7.5F),
                     new Vector3f(local11_8_mc30403e00c008978, local12_9_mc30403e00c008978, 8.5F),
                     local23_25_mc30403e00c008978
                  )
               );
         }
      }

      return local6_3_mc30403e00c008978;
   }

   @OnlyIn(Dist.CLIENT)
   static class Span {
      private final ItemModelGenerator.SpanFacing facing;
      private int min;
      private int max;
      private final int anchor;

      public int getMin() {
         return this.min;
      }

      public int getAnchor() {
         return this.anchor;
      }

      public Span(ItemModelGenerator.SpanFacing arg0_mbe9b2c2586331ab3, int arg1_mbe9b2c2586331ab3, int arg2_mbe9b2c2586331ab3) {
         this.facing = arg0_mbe9b2c2586331ab3;
         this.min = arg1_mbe9b2c2586331ab3;
         this.max = arg1_mbe9b2c2586331ab3;
         this.anchor = arg2_mbe9b2c2586331ab3;
      }

      public int getMax() {
         return this.max;
      }

      public void expand(int arg0_mc46b63406be75e54) {
         if (arg0_mc46b63406be75e54 < this.min) {
            this.min = arg0_mc46b63406be75e54;
         } else if (arg0_mc46b63406be75e54 > this.max) {
            this.max = arg0_mc46b63406be75e54;
         }
      }

      public ItemModelGenerator.SpanFacing getFacing() {
         return this.facing;
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum SpanFacing {
      UP(Direction.UP, 0, -1),
      DOWN(Direction.DOWN, 0, 1),
      LEFT(Direction.EAST, -1, 0),
      RIGHT(Direction.WEST, 1, 0);

      private final Direction direction;
      private final int xOffset;
      private final int yOffset;

      SpanFacing(Direction arg2_m6c9bad1f4ed50737, int arg3_m6c9bad1f4ed50737, int arg4_m6c9bad1f4ed50737) {
         this.direction = arg2_m6c9bad1f4ed50737;
         this.xOffset = arg3_m6c9bad1f4ed50737;
         this.yOffset = arg4_m6c9bad1f4ed50737;
      }

      public Direction getDirection() {
         return this.direction;
      }

      public int getXOffset() {
         return this.xOffset;
      }

      public int getYOffset() {
         return this.yOffset;
      }

      boolean isHorizontal() {
         return this == DOWN || this == UP;
      }
   }
}
