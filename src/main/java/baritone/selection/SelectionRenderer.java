package baritone.selection;

import baritone.Baritone;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.listener.AbstractGameEventListener;
import baritone.api.selection.ISelection;
import baritone.utils.IRenderer;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.AABB;

public class SelectionRenderer implements AbstractGameEventListener, IRenderer {
   public static final double SELECTION_BOX_EXPANSION = 0.005;
   private final SelectionManager manager;

   @Override
   public void onRenderPass(RenderEvent arg0_m956f51c4412a3d5e) {
      renderSelections(arg0_m956f51c4412a3d5e.getModelViewStack(), this.manager.getSelections());
   }

   public static void renderSelections(PoseStack arg0_mb2a9b3c03f6b50e9, ISelection[] arg1_mb2a9b3c03f6b50e9) {
      float local2_1_mb2a9b3c03f6b50e9 = settings.selectionOpacity.value;
      boolean local3_2_mb2a9b3c03f6b50e9 = settings.renderSelectionIgnoreDepth.value;
      float local4_3_mb2a9b3c03f6b50e9 = settings.selectionLineWidth.value;
      if (settings.renderSelection.value && arg1_mb2a9b3c03f6b50e9.length != 0) {
         BufferBuilder local5_6_mb2a9b3c03f6b50e9 = IRenderer.startLines(
            settings.colorSelection.value, local2_1_mb2a9b3c03f6b50e9, local4_3_mb2a9b3c03f6b50e9, local3_2_mb2a9b3c03f6b50e9
         );

         for (ISelection local9_8_mb2a9b3c03f6b50e9 : arg1_mb2a9b3c03f6b50e9) {
            IRenderer.emitAABB(local5_6_mb2a9b3c03f6b50e9, arg0_mb2a9b3c03f6b50e9, local9_8_mb2a9b3c03f6b50e9.aabb(), 0.005);
         }

         if (settings.renderSelectionCorners.value) {
            IRenderer.glColor(settings.colorSelectionPos1.value, local2_1_mb2a9b3c03f6b50e9);

            for (ISelection local9_12_mb2a9b3c03f6b50e9 : arg1_mb2a9b3c03f6b50e9) {
               IRenderer.emitAABB(local5_6_mb2a9b3c03f6b50e9, arg0_mb2a9b3c03f6b50e9, new AABB(local9_12_mb2a9b3c03f6b50e9.pos1()));
            }

            IRenderer.glColor(settings.colorSelectionPos2.value, local2_1_mb2a9b3c03f6b50e9);

            for (ISelection local9_16_mb2a9b3c03f6b50e9 : arg1_mb2a9b3c03f6b50e9) {
               IRenderer.emitAABB(local5_6_mb2a9b3c03f6b50e9, arg0_mb2a9b3c03f6b50e9, new AABB(local9_16_mb2a9b3c03f6b50e9.pos2()));
            }
         }

         IRenderer.endLines(local5_6_mb2a9b3c03f6b50e9, local3_2_mb2a9b3c03f6b50e9);
      }
   }

   SelectionRenderer(Baritone arg0_me8d80da90d4ac3b5, SelectionManager arg1_me8d80da90d4ac3b5) {
      this.manager = arg1_me8d80da90d4ac3b5;
      arg0_me8d80da90d4ac3b5.getGameEventHandler().registerEventListener(this);
   }
}
