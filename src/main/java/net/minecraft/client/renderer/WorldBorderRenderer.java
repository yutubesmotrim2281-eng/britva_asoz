package net.minecraft.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
public class WorldBorderRenderer {
   public static final ResourceLocation FORCEFIELD_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/forcefield.png");

   public void render(WorldBorder arg0_m618ff0e2de48ad47, Vec3 arg1_m618ff0e2de48ad47, double arg2_m618ff0e2de48ad47, double arg3_m618ff0e2de48ad47) {
      double local7_1_m618ff0e2de48ad47 = arg0_m618ff0e2de48ad47.getMinX();
      double local9_2_m618ff0e2de48ad47 = arg0_m618ff0e2de48ad47.getMaxX();
      double local11_3_m618ff0e2de48ad47 = arg0_m618ff0e2de48ad47.getMinZ();
      double local13_4_m618ff0e2de48ad47 = arg0_m618ff0e2de48ad47.getMaxZ();
      if (!(arg1_m618ff0e2de48ad47.x < local9_2_m618ff0e2de48ad47 - arg2_m618ff0e2de48ad47)
         || !(arg1_m618ff0e2de48ad47.x > local7_1_m618ff0e2de48ad47 + arg2_m618ff0e2de48ad47)
         || !(arg1_m618ff0e2de48ad47.z < local13_4_m618ff0e2de48ad47 - arg2_m618ff0e2de48ad47)
         || !(arg1_m618ff0e2de48ad47.z > local11_3_m618ff0e2de48ad47 + arg2_m618ff0e2de48ad47)) {
         double local15_6_m618ff0e2de48ad47 = 1.0
            - arg0_m618ff0e2de48ad47.getDistanceToBorder(arg1_m618ff0e2de48ad47.x, arg1_m618ff0e2de48ad47.z) / arg2_m618ff0e2de48ad47;
         local15_6_m618ff0e2de48ad47 = Math.pow(local15_6_m618ff0e2de48ad47, 4.0);
         local15_6_m618ff0e2de48ad47 = Mth.clamp(local15_6_m618ff0e2de48ad47, 0.0, 1.0);
         double local17_7_m618ff0e2de48ad47 = arg1_m618ff0e2de48ad47.x;
         double local19_8_m618ff0e2de48ad47 = arg1_m618ff0e2de48ad47.z;
         float local21_9_m618ff0e2de48ad47 = (float)arg3_m618ff0e2de48ad47;
         RenderType local22_10_m618ff0e2de48ad47 = RenderType.worldBorder(Minecraft.useShaderTransparency());
         local22_10_m618ff0e2de48ad47.setupRenderState();
         int local23_11_m618ff0e2de48ad47 = arg0_m618ff0e2de48ad47.getStatus().getColor();
         float local24_12_m618ff0e2de48ad47 = ARGB.red(local23_11_m618ff0e2de48ad47) / 255.0F;
         float local25_13_m618ff0e2de48ad47 = ARGB.green(local23_11_m618ff0e2de48ad47) / 255.0F;
         float local26_14_m618ff0e2de48ad47 = ARGB.blue(local23_11_m618ff0e2de48ad47) / 255.0F;
         RenderSystem.setShaderColor(
            local24_12_m618ff0e2de48ad47, local25_13_m618ff0e2de48ad47, local26_14_m618ff0e2de48ad47, (float)local15_6_m618ff0e2de48ad47
         );
         float local27_15_m618ff0e2de48ad47 = (float)(Util.getMillis() % 3000L) / 3000.0F;
         float local28_16_m618ff0e2de48ad47 = (float)(-Mth.frac(arg1_m618ff0e2de48ad47.y * 0.5));
         float local29_17_m618ff0e2de48ad47 = local28_16_m618ff0e2de48ad47 + local21_9_m618ff0e2de48ad47;
         BufferBuilder local30_18_m618ff0e2de48ad47 = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
         double local31_19_m618ff0e2de48ad47 = Math.max(Mth.floor(local19_8_m618ff0e2de48ad47 - arg2_m618ff0e2de48ad47), local11_3_m618ff0e2de48ad47);
         double local33_20_m618ff0e2de48ad47 = Math.min(Mth.ceil(local19_8_m618ff0e2de48ad47 + arg2_m618ff0e2de48ad47), local13_4_m618ff0e2de48ad47);
         float local35_21_m618ff0e2de48ad47 = (Mth.floor(local31_19_m618ff0e2de48ad47) & 1) * 0.5F;
         if (local17_7_m618ff0e2de48ad47 > local9_2_m618ff0e2de48ad47 - arg2_m618ff0e2de48ad47) {
            float local36_22_m618ff0e2de48ad47 = local35_21_m618ff0e2de48ad47;

            for (double local37_23_m618ff0e2de48ad47 = local31_19_m618ff0e2de48ad47;
               local37_23_m618ff0e2de48ad47 < local33_20_m618ff0e2de48ad47;
               local36_22_m618ff0e2de48ad47 += 0.5F
            ) {
               double local39_24_m618ff0e2de48ad47 = Math.min(1.0, local33_20_m618ff0e2de48ad47 - local37_23_m618ff0e2de48ad47);
               float local41_25_m618ff0e2de48ad47 = (float)local39_24_m618ff0e2de48ad47 * 0.5F;
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local9_2_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local37_23_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 - local36_22_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47);
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local9_2_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local37_23_m618ff0e2de48ad47 + local39_24_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 - (local41_25_m618ff0e2de48ad47 + local36_22_m618ff0e2de48ad47),
                     local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local9_2_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local37_23_m618ff0e2de48ad47 + local39_24_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 - (local41_25_m618ff0e2de48ad47 + local36_22_m618ff0e2de48ad47),
                     local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local9_2_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local37_23_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 - local36_22_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47);
               local37_23_m618ff0e2de48ad47++;
            }
         }

         if (local17_7_m618ff0e2de48ad47 < local7_1_m618ff0e2de48ad47 + arg2_m618ff0e2de48ad47) {
            float local36_28_m618ff0e2de48ad47 = local35_21_m618ff0e2de48ad47;

            for (double local37_29_m618ff0e2de48ad47 = local31_19_m618ff0e2de48ad47;
               local37_29_m618ff0e2de48ad47 < local33_20_m618ff0e2de48ad47;
               local36_28_m618ff0e2de48ad47 += 0.5F
            ) {
               double local39_30_m618ff0e2de48ad47 = Math.min(1.0, local33_20_m618ff0e2de48ad47 - local37_29_m618ff0e2de48ad47);
               float local41_31_m618ff0e2de48ad47 = (float)local39_30_m618ff0e2de48ad47 * 0.5F;
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local7_1_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local37_29_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 + local36_28_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47);
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local7_1_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local37_29_m618ff0e2de48ad47 + local39_30_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 + local41_31_m618ff0e2de48ad47 + local36_28_m618ff0e2de48ad47,
                     local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local7_1_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local37_29_m618ff0e2de48ad47 + local39_30_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 + local41_31_m618ff0e2de48ad47 + local36_28_m618ff0e2de48ad47,
                     local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local7_1_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local37_29_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 + local36_28_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47);
               local37_29_m618ff0e2de48ad47++;
            }
         }

         local31_19_m618ff0e2de48ad47 = Math.max(Mth.floor(local17_7_m618ff0e2de48ad47 - arg2_m618ff0e2de48ad47), local7_1_m618ff0e2de48ad47);
         local33_20_m618ff0e2de48ad47 = Math.min(Mth.ceil(local17_7_m618ff0e2de48ad47 + arg2_m618ff0e2de48ad47), local9_2_m618ff0e2de48ad47);
         local35_21_m618ff0e2de48ad47 = (Mth.floor(local31_19_m618ff0e2de48ad47) & 1) * 0.5F;
         if (local19_8_m618ff0e2de48ad47 > local13_4_m618ff0e2de48ad47 - arg2_m618ff0e2de48ad47) {
            float local36_34_m618ff0e2de48ad47 = local35_21_m618ff0e2de48ad47;

            for (double local37_35_m618ff0e2de48ad47 = local31_19_m618ff0e2de48ad47;
               local37_35_m618ff0e2de48ad47 < local33_20_m618ff0e2de48ad47;
               local36_34_m618ff0e2de48ad47 += 0.5F
            ) {
               double local39_36_m618ff0e2de48ad47 = Math.min(1.0, local33_20_m618ff0e2de48ad47 - local37_35_m618ff0e2de48ad47);
               float local41_37_m618ff0e2de48ad47 = (float)local39_36_m618ff0e2de48ad47 * 0.5F;
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_35_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local13_4_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 + local36_34_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47);
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_35_m618ff0e2de48ad47 + local39_36_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local13_4_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 + local41_37_m618ff0e2de48ad47 + local36_34_m618ff0e2de48ad47,
                     local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_35_m618ff0e2de48ad47 + local39_36_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local13_4_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 + local41_37_m618ff0e2de48ad47 + local36_34_m618ff0e2de48ad47,
                     local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_35_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local13_4_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 + local36_34_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47);
               local37_35_m618ff0e2de48ad47++;
            }
         }

         if (local19_8_m618ff0e2de48ad47 < local11_3_m618ff0e2de48ad47 + arg2_m618ff0e2de48ad47) {
            float local36_40_m618ff0e2de48ad47 = local35_21_m618ff0e2de48ad47;

            for (double local37_41_m618ff0e2de48ad47 = local31_19_m618ff0e2de48ad47;
               local37_41_m618ff0e2de48ad47 < local33_20_m618ff0e2de48ad47;
               local36_40_m618ff0e2de48ad47 += 0.5F
            ) {
               double local39_42_m618ff0e2de48ad47 = Math.min(1.0, local33_20_m618ff0e2de48ad47 - local37_41_m618ff0e2de48ad47);
               float local41_43_m618ff0e2de48ad47 = (float)local39_42_m618ff0e2de48ad47 * 0.5F;
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_41_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local11_3_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 - local36_40_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47);
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_41_m618ff0e2de48ad47 + local39_42_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     -local21_9_m618ff0e2de48ad47,
                     (float)(local11_3_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 - (local41_43_m618ff0e2de48ad47 + local36_40_m618ff0e2de48ad47),
                     local27_15_m618ff0e2de48ad47 + local29_17_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_41_m618ff0e2de48ad47 + local39_42_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local11_3_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(
                     local27_15_m618ff0e2de48ad47 - (local41_43_m618ff0e2de48ad47 + local36_40_m618ff0e2de48ad47),
                     local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47
                  );
               local30_18_m618ff0e2de48ad47.addVertex(
                     (float)(local37_41_m618ff0e2de48ad47 - local17_7_m618ff0e2de48ad47),
                     local21_9_m618ff0e2de48ad47,
                     (float)(local11_3_m618ff0e2de48ad47 - local19_8_m618ff0e2de48ad47)
                  )
                  .setUv(local27_15_m618ff0e2de48ad47 - local36_40_m618ff0e2de48ad47, local27_15_m618ff0e2de48ad47 + local28_16_m618ff0e2de48ad47);
               local37_41_m618ff0e2de48ad47++;
            }
         }

         MeshData local36_46_m618ff0e2de48ad47 = local30_18_m618ff0e2de48ad47.build();
         if (local36_46_m618ff0e2de48ad47 != null) {
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(local36_46_m618ff0e2de48ad47);
         }

         local22_10_m618ff0e2de48ad47.clearRenderState();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
