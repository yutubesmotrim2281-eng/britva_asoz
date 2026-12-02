package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MapDecorationTextureManager;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.util.Mth;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class MapRenderer {
   private static final float MAP_Z_OFFSET = -0.01F;
   private static final float DECORATION_Z_OFFSET = -0.001F;
   private static final int WIDTH = 128;
   private static final int HEIGHT = 128;
   private final MapTextureManager mapTextureManager;
   private final MapDecorationTextureManager decorationTextures;

   public void extractRenderState(MapId arg0_md1c4d089c16df6f5, MapItemSavedData arg1_md1c4d089c16df6f5, MapRenderState arg2_md1c4d089c16df6f5) {
      arg2_md1c4d089c16df6f5.texture = this.mapTextureManager.prepareMapTexture(arg0_md1c4d089c16df6f5, arg1_md1c4d089c16df6f5);
      arg2_md1c4d089c16df6f5.decorations.clear();

      for (MapDecoration local5_2_md1c4d089c16df6f5 : arg1_md1c4d089c16df6f5.getDecorations()) {
         arg2_md1c4d089c16df6f5.decorations.add(this.extractDecorationRenderState(local5_2_md1c4d089c16df6f5));
      }
   }

   public void render(
      MapRenderState arg0_ma8f51a7694bd69d6,
      PoseStack arg1_ma8f51a7694bd69d6,
      MultiBufferSource arg2_ma8f51a7694bd69d6,
      boolean arg3_ma8f51a7694bd69d6,
      int arg4_ma8f51a7694bd69d6
   ) {
      Matrix4f local6_1_ma8f51a7694bd69d6 = arg1_ma8f51a7694bd69d6.last().pose();
      VertexConsumer local7_2_ma8f51a7694bd69d6 = arg2_ma8f51a7694bd69d6.getBuffer(RenderType.text(arg0_ma8f51a7694bd69d6.texture));
      local7_2_ma8f51a7694bd69d6.addVertex(local6_1_ma8f51a7694bd69d6, 0.0F, 128.0F, -0.01F).setColor(-1).setUv(0.0F, 1.0F).setLight(arg4_ma8f51a7694bd69d6);
      local7_2_ma8f51a7694bd69d6.addVertex(local6_1_ma8f51a7694bd69d6, 128.0F, 128.0F, -0.01F).setColor(-1).setUv(1.0F, 1.0F).setLight(arg4_ma8f51a7694bd69d6);
      local7_2_ma8f51a7694bd69d6.addVertex(local6_1_ma8f51a7694bd69d6, 128.0F, 0.0F, -0.01F).setColor(-1).setUv(1.0F, 0.0F).setLight(arg4_ma8f51a7694bd69d6);
      local7_2_ma8f51a7694bd69d6.addVertex(local6_1_ma8f51a7694bd69d6, 0.0F, 0.0F, -0.01F).setColor(-1).setUv(0.0F, 0.0F).setLight(arg4_ma8f51a7694bd69d6);
      int local8_3_ma8f51a7694bd69d6 = 0;

      for (MapRenderState.MapDecorationRenderState local10_5_ma8f51a7694bd69d6 : arg0_ma8f51a7694bd69d6.decorations) {
         if (!arg3_ma8f51a7694bd69d6 || local10_5_ma8f51a7694bd69d6.renderOnFrame) {
            arg1_ma8f51a7694bd69d6.pushPose();
            arg1_ma8f51a7694bd69d6.translate(local10_5_ma8f51a7694bd69d6.x / 2.0F + 64.0F, local10_5_ma8f51a7694bd69d6.y / 2.0F + 64.0F, -0.02F);
            arg1_ma8f51a7694bd69d6.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local10_5_ma8f51a7694bd69d6.rot * 360 / 16.0F));
            arg1_ma8f51a7694bd69d6.scale(4.0F, 4.0F, 3.0F);
            arg1_ma8f51a7694bd69d6.translate(-0.125F, 0.125F, 0.0F);
            Matrix4f local11_7_ma8f51a7694bd69d6 = arg1_ma8f51a7694bd69d6.last().pose();
            TextureAtlasSprite local12_8_ma8f51a7694bd69d6 = local10_5_ma8f51a7694bd69d6.atlasSprite;
            if (local12_8_ma8f51a7694bd69d6 != null) {
               VertexConsumer local13_9_ma8f51a7694bd69d6 = arg2_ma8f51a7694bd69d6.getBuffer(RenderType.text(local12_8_ma8f51a7694bd69d6.atlasLocation()));
               local13_9_ma8f51a7694bd69d6.addVertex(local11_7_ma8f51a7694bd69d6, -1.0F, 1.0F, local8_3_ma8f51a7694bd69d6 * -0.001F)
                  .setColor(-1)
                  .setUv(local12_8_ma8f51a7694bd69d6.getU0(), local12_8_ma8f51a7694bd69d6.getV0())
                  .setLight(arg4_ma8f51a7694bd69d6);
               local13_9_ma8f51a7694bd69d6.addVertex(local11_7_ma8f51a7694bd69d6, 1.0F, 1.0F, local8_3_ma8f51a7694bd69d6 * -0.001F)
                  .setColor(-1)
                  .setUv(local12_8_ma8f51a7694bd69d6.getU1(), local12_8_ma8f51a7694bd69d6.getV0())
                  .setLight(arg4_ma8f51a7694bd69d6);
               local13_9_ma8f51a7694bd69d6.addVertex(local11_7_ma8f51a7694bd69d6, 1.0F, -1.0F, local8_3_ma8f51a7694bd69d6 * -0.001F)
                  .setColor(-1)
                  .setUv(local12_8_ma8f51a7694bd69d6.getU1(), local12_8_ma8f51a7694bd69d6.getV1())
                  .setLight(arg4_ma8f51a7694bd69d6);
               local13_9_ma8f51a7694bd69d6.addVertex(local11_7_ma8f51a7694bd69d6, -1.0F, -1.0F, local8_3_ma8f51a7694bd69d6 * -0.001F)
                  .setColor(-1)
                  .setUv(local12_8_ma8f51a7694bd69d6.getU0(), local12_8_ma8f51a7694bd69d6.getV1())
                  .setLight(arg4_ma8f51a7694bd69d6);
               arg1_ma8f51a7694bd69d6.popPose();
            }

            if (local10_5_ma8f51a7694bd69d6.name != null) {
               Font local13_11_ma8f51a7694bd69d6 = Minecraft.getInstance().font;
               float local14_12_ma8f51a7694bd69d6 = local13_11_ma8f51a7694bd69d6.width(local10_5_ma8f51a7694bd69d6.name);
               float local15_13_ma8f51a7694bd69d6 = Mth.clamp(25.0F / local14_12_ma8f51a7694bd69d6, 0.0F, 0.6666667F);
               arg1_ma8f51a7694bd69d6.pushPose();
               arg1_ma8f51a7694bd69d6.translate(
                  local10_5_ma8f51a7694bd69d6.x / 2.0F + 64.0F - local14_12_ma8f51a7694bd69d6 * local15_13_ma8f51a7694bd69d6 / 2.0F,
                  local10_5_ma8f51a7694bd69d6.y / 2.0F + 64.0F + 4.0F,
                  -0.025F
               );
               arg1_ma8f51a7694bd69d6.scale(local15_13_ma8f51a7694bd69d6, local15_13_ma8f51a7694bd69d6, 1.0F);
               arg1_ma8f51a7694bd69d6.translate(0.0F, 0.0F, -0.1F);
               local13_11_ma8f51a7694bd69d6.drawInBatch(
                  local10_5_ma8f51a7694bd69d6.name,
                  0.0F,
                  0.0F,
                  -1,
                  false,
                  arg1_ma8f51a7694bd69d6.last().pose(),
                  arg2_ma8f51a7694bd69d6,
                  Font.DisplayMode.NORMAL,
                  Integer.MIN_VALUE,
                  arg4_ma8f51a7694bd69d6,
                  false
               );
               arg1_ma8f51a7694bd69d6.popPose();
            }

            local8_3_ma8f51a7694bd69d6++;
         }
      }
   }

   public MapRenderer(MapDecorationTextureManager arg0_m1cc54fc62ecee1cd, MapTextureManager arg1_m1cc54fc62ecee1cd) {
      this.decorationTextures = arg0_m1cc54fc62ecee1cd;
      this.mapTextureManager = arg1_m1cc54fc62ecee1cd;
   }

   private MapRenderState.MapDecorationRenderState extractDecorationRenderState(MapDecoration arg0_mb7b6f318d2b6472c) {
      MapRenderState.MapDecorationRenderState local2_1_mb7b6f318d2b6472c = new MapRenderState.MapDecorationRenderState();
      local2_1_mb7b6f318d2b6472c.atlasSprite = this.decorationTextures.get(arg0_mb7b6f318d2b6472c);
      local2_1_mb7b6f318d2b6472c.x = arg0_mb7b6f318d2b6472c.x();
      local2_1_mb7b6f318d2b6472c.y = arg0_mb7b6f318d2b6472c.y();
      local2_1_mb7b6f318d2b6472c.rot = arg0_mb7b6f318d2b6472c.rot();
      local2_1_mb7b6f318d2b6472c.name = arg0_mb7b6f318d2b6472c.name().orElse(null);
      local2_1_mb7b6f318d2b6472c.renderOnFrame = arg0_mb7b6f318d2b6472c.renderOnFrame();
      return local2_1_mb7b6f318d2b6472c;
   }
}
