package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TrialSpawnerRenderer implements BlockEntityRenderer<TrialSpawnerBlockEntity> {
   private final EntityRenderDispatcher entityRenderer;

   public void render(
      TrialSpawnerBlockEntity arg0_m3b155135b4fb411a,
      float arg1_m3b155135b4fb411a,
      PoseStack arg2_m3b155135b4fb411a,
      MultiBufferSource arg3_m3b155135b4fb411a,
      int arg4_m3b155135b4fb411a,
      int arg5_m3b155135b4fb411a
   ) {
      Level local7_1_m3b155135b4fb411a = arg0_m3b155135b4fb411a.getLevel();
      if (local7_1_m3b155135b4fb411a != null) {
         TrialSpawner local8_2_m3b155135b4fb411a = arg0_m3b155135b4fb411a.getTrialSpawner();
         TrialSpawnerData local9_3_m3b155135b4fb411a = local8_2_m3b155135b4fb411a.getData();
         Entity local10_4_m3b155135b4fb411a = local9_3_m3b155135b4fb411a.getOrCreateDisplayEntity(
            local8_2_m3b155135b4fb411a, local7_1_m3b155135b4fb411a, local8_2_m3b155135b4fb411a.getState()
         );
         if (local10_4_m3b155135b4fb411a != null) {
            SpawnerRenderer.renderEntityInSpawner(
               arg1_m3b155135b4fb411a,
               arg2_m3b155135b4fb411a,
               arg3_m3b155135b4fb411a,
               arg4_m3b155135b4fb411a,
               local10_4_m3b155135b4fb411a,
               this.entityRenderer,
               local9_3_m3b155135b4fb411a.getOSpin(),
               local9_3_m3b155135b4fb411a.getSpin()
            );
         }
      }
   }

   public TrialSpawnerRenderer(BlockEntityRendererProvider.Context arg0_mba37e1eb49e40499) {
      this.entityRenderer = arg0_mba37e1eb49e40499.getEntityRenderer();
   }
}
