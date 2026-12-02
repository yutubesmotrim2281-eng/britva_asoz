package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RaidDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int MAX_RENDER_DIST = 160;
   private static final float TEXT_SCALE = 0.04F;
   private final Minecraft minecraft;
   private Collection<BlockPos> raidCenters = Lists.newArrayList();

   private static void renderTextOverBlock(
      PoseStack arg0_m94698405a19aaef5,
      MultiBufferSource arg1_m94698405a19aaef5,
      String arg2_m94698405a19aaef5,
      BlockPos arg3_m94698405a19aaef5,
      int arg4_m94698405a19aaef5
   ) {
      double local5_1_m94698405a19aaef5 = arg3_m94698405a19aaef5.getX() + 0.5;
      double local7_2_m94698405a19aaef5 = arg3_m94698405a19aaef5.getY() + 1.3;
      double local9_3_m94698405a19aaef5 = arg3_m94698405a19aaef5.getZ() + 0.5;
      DebugRenderer.renderFloatingText(
         arg0_m94698405a19aaef5,
         arg1_m94698405a19aaef5,
         arg2_m94698405a19aaef5,
         local5_1_m94698405a19aaef5,
         local7_2_m94698405a19aaef5,
         local9_3_m94698405a19aaef5,
         arg4_m94698405a19aaef5,
         0.04F,
         true,
         0.0F,
         true
      );
   }

   public void setRaidCenters(Collection<BlockPos> arg0_mb4d700eea0c740d3) {
      this.raidCenters = arg0_mb4d700eea0c740d3;
   }

   private static void highlightRaidCenter(PoseStack arg0_m8e082cd2a5462684, MultiBufferSource arg1_m8e082cd2a5462684, BlockPos arg2_m8e082cd2a5462684) {
      DebugRenderer.renderFilledUnitCube(arg0_m8e082cd2a5462684, arg1_m8e082cd2a5462684, arg2_m8e082cd2a5462684, 1.0F, 0.0F, 0.0F, 0.15F);
      renderTextOverBlock(arg0_m8e082cd2a5462684, arg1_m8e082cd2a5462684, "Raid center", arg2_m8e082cd2a5462684, -65536);
   }

   public RaidDebugRenderer(Minecraft arg0_mf8723eed496891a2) {
      this.minecraft = arg0_mf8723eed496891a2;
   }

   private Camera getCamera() {
      return this.minecraft.gameRenderer.getMainCamera();
   }

   @Override
   public void render(
      PoseStack arg0_m142f217e0a21ea6e,
      MultiBufferSource arg1_m142f217e0a21ea6e,
      double arg2_m142f217e0a21ea6e,
      double arg3_m142f217e0a21ea6e,
      double arg4_m142f217e0a21ea6e
   ) {
      BlockPos local9_1_m142f217e0a21ea6e = this.getCamera().getBlockPosition();

      for (BlockPos local11_3_m142f217e0a21ea6e : this.raidCenters) {
         if (local9_1_m142f217e0a21ea6e.closerThan(local11_3_m142f217e0a21ea6e, 160.0)) {
            highlightRaidCenter(arg0_m142f217e0a21ea6e, arg1_m142f217e0a21ea6e, local11_3_m142f217e0a21ea6e);
         }
      }
   }
}
