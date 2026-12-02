package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class ShapeRenderer {
   public static void renderLineBox(
      PoseStack arg0_m5232fbe5a6218846,
      VertexConsumer arg1_m5232fbe5a6218846,
      AABB arg2_m5232fbe5a6218846,
      float arg3_m5232fbe5a6218846,
      float arg4_m5232fbe5a6218846,
      float arg5_m5232fbe5a6218846,
      float arg6_m5232fbe5a6218846
   ) {
      renderLineBox(
         arg0_m5232fbe5a6218846,
         arg1_m5232fbe5a6218846,
         arg2_m5232fbe5a6218846.minX,
         arg2_m5232fbe5a6218846.minY,
         arg2_m5232fbe5a6218846.minZ,
         arg2_m5232fbe5a6218846.maxX,
         arg2_m5232fbe5a6218846.maxY,
         arg2_m5232fbe5a6218846.maxZ,
         arg3_m5232fbe5a6218846,
         arg4_m5232fbe5a6218846,
         arg5_m5232fbe5a6218846,
         arg6_m5232fbe5a6218846,
         arg3_m5232fbe5a6218846,
         arg4_m5232fbe5a6218846,
         arg5_m5232fbe5a6218846
      );
   }

   public static void renderLineBox(
      PoseStack arg0_m1f5314e7d696e81c,
      VertexConsumer arg1_m1f5314e7d696e81c,
      double arg2_m1f5314e7d696e81c,
      double arg3_m1f5314e7d696e81c,
      double arg4_m1f5314e7d696e81c,
      double arg5_m1f5314e7d696e81c,
      double arg6_m1f5314e7d696e81c,
      double arg7_m1f5314e7d696e81c,
      float arg8_m1f5314e7d696e81c,
      float arg9_m1f5314e7d696e81c,
      float arg10_m1f5314e7d696e81c,
      float arg11_m1f5314e7d696e81c
   ) {
      renderLineBox(
         arg0_m1f5314e7d696e81c,
         arg1_m1f5314e7d696e81c,
         arg2_m1f5314e7d696e81c,
         arg3_m1f5314e7d696e81c,
         arg4_m1f5314e7d696e81c,
         arg5_m1f5314e7d696e81c,
         arg6_m1f5314e7d696e81c,
         arg7_m1f5314e7d696e81c,
         arg8_m1f5314e7d696e81c,
         arg9_m1f5314e7d696e81c,
         arg10_m1f5314e7d696e81c,
         arg11_m1f5314e7d696e81c,
         arg8_m1f5314e7d696e81c,
         arg9_m1f5314e7d696e81c,
         arg10_m1f5314e7d696e81c
      );
   }

   public static void renderFace(
      PoseStack arg0_m678a9d374b263fa6,
      VertexConsumer arg1_m678a9d374b263fa6,
      Direction arg2_m678a9d374b263fa6,
      float arg3_m678a9d374b263fa6,
      float arg4_m678a9d374b263fa6,
      float arg5_m678a9d374b263fa6,
      float arg6_m678a9d374b263fa6,
      float arg7_m678a9d374b263fa6,
      float arg8_m678a9d374b263fa6,
      float arg9_m678a9d374b263fa6,
      float arg10_m678a9d374b263fa6,
      float arg11_m678a9d374b263fa6,
      float arg12_m678a9d374b263fa6
   ) {
      Matrix4f local13_1_m678a9d374b263fa6 = arg0_m678a9d374b263fa6.last().pose();
      switch (arg2_m678a9d374b263fa6) {
         case DOWN:
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            break;
         case UP:
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            break;
         case NORTH:
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            break;
         case SOUTH:
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            break;
         case WEST:
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg3_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            break;
         case EAST:
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg5_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg7_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
            arg1_m678a9d374b263fa6.addVertex(local13_1_m678a9d374b263fa6, arg6_m678a9d374b263fa6, arg4_m678a9d374b263fa6, arg8_m678a9d374b263fa6)
               .setColor(arg9_m678a9d374b263fa6, arg10_m678a9d374b263fa6, arg11_m678a9d374b263fa6, arg12_m678a9d374b263fa6);
      }
   }

   public static void renderLineBox(
      PoseStack arg0_m8bebe30bb0f92848,
      VertexConsumer arg1_m8bebe30bb0f92848,
      double arg2_m8bebe30bb0f92848,
      double arg3_m8bebe30bb0f92848,
      double arg4_m8bebe30bb0f92848,
      double arg5_m8bebe30bb0f92848,
      double arg6_m8bebe30bb0f92848,
      double arg7_m8bebe30bb0f92848,
      float arg8_m8bebe30bb0f92848,
      float arg9_m8bebe30bb0f92848,
      float arg10_m8bebe30bb0f92848,
      float arg11_m8bebe30bb0f92848,
      float arg12_m8bebe30bb0f92848,
      float arg13_m8bebe30bb0f92848,
      float arg14_m8bebe30bb0f92848
   ) {
      PoseStack.Pose local21_1_m8bebe30bb0f92848 = arg0_m8bebe30bb0f92848.last();
      float local22_2_m8bebe30bb0f92848 = (float)arg2_m8bebe30bb0f92848;
      float local23_3_m8bebe30bb0f92848 = (float)arg3_m8bebe30bb0f92848;
      float local24_4_m8bebe30bb0f92848 = (float)arg4_m8bebe30bb0f92848;
      float local25_5_m8bebe30bb0f92848 = (float)arg5_m8bebe30bb0f92848;
      float local26_6_m8bebe30bb0f92848 = (float)arg6_m8bebe30bb0f92848;
      float local27_7_m8bebe30bb0f92848 = (float)arg7_m8bebe30bb0f92848;
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg13_m8bebe30bb0f92848, arg14_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg13_m8bebe30bb0f92848, arg14_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg12_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg14_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg12_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg14_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg12_m8bebe30bb0f92848, arg13_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, 1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg12_m8bebe30bb0f92848, arg13_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, 1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, -1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, -1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, 1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, 1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, -1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, -1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, -1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, -1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local22_2_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 1.0F, 0.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local23_3_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 1.0F, 0.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local24_4_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, 1.0F);
      arg1_m8bebe30bb0f92848.addVertex(local21_1_m8bebe30bb0f92848, local25_5_m8bebe30bb0f92848, local26_6_m8bebe30bb0f92848, local27_7_m8bebe30bb0f92848)
         .setColor(arg8_m8bebe30bb0f92848, arg9_m8bebe30bb0f92848, arg10_m8bebe30bb0f92848, arg11_m8bebe30bb0f92848)
         .setNormal(local21_1_m8bebe30bb0f92848, 0.0F, 0.0F, 1.0F);
   }

   public static void renderShape(
      PoseStack arg0_m943884fe357aa065,
      VertexConsumer arg1_m943884fe357aa065,
      VoxelShape arg2_m943884fe357aa065,
      double arg3_m943884fe357aa065,
      double arg4_m943884fe357aa065,
      double arg5_m943884fe357aa065,
      int arg6_m943884fe357aa065
   ) {
      PoseStack.Pose local10_1_m943884fe357aa065 = arg0_m943884fe357aa065.last();
      arg2_m943884fe357aa065.forAllEdges(
         (arg6_m7239cde88e232d2e, arg7_m7239cde88e232d2e, arg8_m7239cde88e232d2e, arg9_m7239cde88e232d2e, arg10_m7239cde88e232d2e, arg11_m7239cde88e232d2e) -> {
            Vector3f local21_1_m7239cde88e232d2e = new Vector3f(
                  (float)(arg9_m7239cde88e232d2e - arg6_m7239cde88e232d2e),
                  (float)(arg10_m7239cde88e232d2e - arg7_m7239cde88e232d2e),
                  (float)(arg11_m7239cde88e232d2e - arg8_m7239cde88e232d2e)
               )
               .normalize();
            arg1_m943884fe357aa065.addVertex(
                  local10_1_m943884fe357aa065,
                  (float)(arg6_m7239cde88e232d2e + arg3_m943884fe357aa065),
                  (float)(arg7_m7239cde88e232d2e + arg4_m943884fe357aa065),
                  (float)(arg8_m7239cde88e232d2e + arg5_m943884fe357aa065)
               )
               .setColor(arg6_m943884fe357aa065)
               .setNormal(local10_1_m943884fe357aa065, local21_1_m7239cde88e232d2e);
            arg1_m943884fe357aa065.addVertex(
                  local10_1_m943884fe357aa065,
                  (float)(arg9_m7239cde88e232d2e + arg3_m943884fe357aa065),
                  (float)(arg10_m7239cde88e232d2e + arg4_m943884fe357aa065),
                  (float)(arg11_m7239cde88e232d2e + arg5_m943884fe357aa065)
               )
               .setColor(arg6_m943884fe357aa065)
               .setNormal(local10_1_m943884fe357aa065, local21_1_m7239cde88e232d2e);
         }
      );
   }

   public static void renderVector(
      PoseStack arg0_mf9f27e4652112c97,
      VertexConsumer arg1_mf9f27e4652112c97,
      Vector3f arg2_mf9f27e4652112c97,
      Vec3 arg3_mf9f27e4652112c97,
      int arg4_mf9f27e4652112c97
   ) {
      PoseStack.Pose local5_1_mf9f27e4652112c97 = arg0_mf9f27e4652112c97.last();
      arg1_mf9f27e4652112c97.addVertex(local5_1_mf9f27e4652112c97, arg2_mf9f27e4652112c97)
         .setColor(arg4_mf9f27e4652112c97)
         .setNormal(local5_1_mf9f27e4652112c97, (float)arg3_mf9f27e4652112c97.x, (float)arg3_mf9f27e4652112c97.y, (float)arg3_mf9f27e4652112c97.z);
      arg1_mf9f27e4652112c97.addVertex(
            local5_1_mf9f27e4652112c97,
            (float)(arg2_mf9f27e4652112c97.x() + arg3_mf9f27e4652112c97.x),
            (float)(arg2_mf9f27e4652112c97.y() + arg3_mf9f27e4652112c97.y),
            (float)(arg2_mf9f27e4652112c97.z() + arg3_mf9f27e4652112c97.z)
         )
         .setColor(arg4_mf9f27e4652112c97)
         .setNormal(local5_1_mf9f27e4652112c97, (float)arg3_mf9f27e4652112c97.x, (float)arg3_mf9f27e4652112c97.y, (float)arg3_mf9f27e4652112c97.z);
   }

   public static void addChainedFilledBoxVertices(
      PoseStack arg0_m16f7bd8cd5a1c5fb,
      VertexConsumer arg1_m16f7bd8cd5a1c5fb,
      double arg2_m16f7bd8cd5a1c5fb,
      double arg3_m16f7bd8cd5a1c5fb,
      double arg4_m16f7bd8cd5a1c5fb,
      double arg5_m16f7bd8cd5a1c5fb,
      double arg6_m16f7bd8cd5a1c5fb,
      double arg7_m16f7bd8cd5a1c5fb,
      float arg8_m16f7bd8cd5a1c5fb,
      float arg9_m16f7bd8cd5a1c5fb,
      float arg10_m16f7bd8cd5a1c5fb,
      float arg11_m16f7bd8cd5a1c5fb
   ) {
      addChainedFilledBoxVertices(
         arg0_m16f7bd8cd5a1c5fb,
         arg1_m16f7bd8cd5a1c5fb,
         (float)arg2_m16f7bd8cd5a1c5fb,
         (float)arg3_m16f7bd8cd5a1c5fb,
         (float)arg4_m16f7bd8cd5a1c5fb,
         (float)arg5_m16f7bd8cd5a1c5fb,
         (float)arg6_m16f7bd8cd5a1c5fb,
         (float)arg7_m16f7bd8cd5a1c5fb,
         arg8_m16f7bd8cd5a1c5fb,
         arg9_m16f7bd8cd5a1c5fb,
         arg10_m16f7bd8cd5a1c5fb,
         arg11_m16f7bd8cd5a1c5fb
      );
   }

   public static void addChainedFilledBoxVertices(
      PoseStack arg0_m6e7bdc73e07c6827,
      VertexConsumer arg1_m6e7bdc73e07c6827,
      float arg2_m6e7bdc73e07c6827,
      float arg3_m6e7bdc73e07c6827,
      float arg4_m6e7bdc73e07c6827,
      float arg5_m6e7bdc73e07c6827,
      float arg6_m6e7bdc73e07c6827,
      float arg7_m6e7bdc73e07c6827,
      float arg8_m6e7bdc73e07c6827,
      float arg9_m6e7bdc73e07c6827,
      float arg10_m6e7bdc73e07c6827,
      float arg11_m6e7bdc73e07c6827
   ) {
      Matrix4f local12_1_m6e7bdc73e07c6827 = arg0_m6e7bdc73e07c6827.last().pose();
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg3_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg2_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg4_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
      arg1_m6e7bdc73e07c6827.addVertex(local12_1_m6e7bdc73e07c6827, arg5_m6e7bdc73e07c6827, arg6_m6e7bdc73e07c6827, arg7_m6e7bdc73e07c6827)
         .setColor(arg8_m6e7bdc73e07c6827, arg9_m6e7bdc73e07c6827, arg10_m6e7bdc73e07c6827, arg11_m6e7bdc73e07c6827);
   }
}
