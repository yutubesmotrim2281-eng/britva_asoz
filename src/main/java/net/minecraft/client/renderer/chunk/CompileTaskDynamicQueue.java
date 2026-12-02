package net.minecraft.client.renderer.chunk;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.ListIterator;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CompileTaskDynamicQueue {
   private static final int MAX_RECOMPILE_QUOTA = 2;
   private int recompileQuota = 2;
   private final List<SectionRenderDispatcher.RenderSection.CompileTask> tasks = new ObjectArrayList<>();

   @Nullable
   public synchronized SectionRenderDispatcher.RenderSection.CompileTask poll(Vec3 arg0_mcb215d165515eeeb) {
      int local2_1_mcb215d165515eeeb = -1;
      int local3_2_mcb215d165515eeeb = -1;
      double local4_3_mcb215d165515eeeb = Double.MAX_VALUE;
      double local6_4_mcb215d165515eeeb = Double.MAX_VALUE;
      ListIterator<SectionRenderDispatcher.RenderSection.CompileTask> local8_5_mcb215d165515eeeb = this.tasks.listIterator();

      while (local8_5_mcb215d165515eeeb.hasNext()) {
         int local9_6_mcb215d165515eeeb = local8_5_mcb215d165515eeeb.nextIndex();
         SectionRenderDispatcher.RenderSection.CompileTask local10_7_mcb215d165515eeeb = local8_5_mcb215d165515eeeb.next();
         if (local10_7_mcb215d165515eeeb.isCancelled.get()) {
            local8_5_mcb215d165515eeeb.remove();
         } else {
            double local11_9_mcb215d165515eeeb = local10_7_mcb215d165515eeeb.getOrigin().distToCenterSqr(arg0_mcb215d165515eeeb);
            if (!local10_7_mcb215d165515eeeb.isRecompile() && local11_9_mcb215d165515eeeb < local4_3_mcb215d165515eeeb) {
               local4_3_mcb215d165515eeeb = local11_9_mcb215d165515eeeb;
               local2_1_mcb215d165515eeeb = local9_6_mcb215d165515eeeb;
            }

            if (local10_7_mcb215d165515eeeb.isRecompile() && local11_9_mcb215d165515eeeb < local6_4_mcb215d165515eeeb) {
               local6_4_mcb215d165515eeeb = local11_9_mcb215d165515eeeb;
               local3_2_mcb215d165515eeeb = local9_6_mcb215d165515eeeb;
            }
         }
      }

      boolean local9_15_mcb215d165515eeeb = local3_2_mcb215d165515eeeb >= 0;
      boolean local10_18_mcb215d165515eeeb = local2_1_mcb215d165515eeeb >= 0;
      if (local9_15_mcb215d165515eeeb && (!local10_18_mcb215d165515eeeb || this.recompileQuota > 0 && local6_4_mcb215d165515eeeb < local4_3_mcb215d165515eeeb)) {
         this.recompileQuota--;
         return this.removeTaskByIndex(local3_2_mcb215d165515eeeb);
      } else {
         this.recompileQuota = 2;
         return this.removeTaskByIndex(local2_1_mcb215d165515eeeb);
      }
   }

   public synchronized void clear() {
      for (SectionRenderDispatcher.RenderSection.CompileTask local2_2_m4a20f7ca3e33a93a : this.tasks) {
         local2_2_m4a20f7ca3e33a93a.cancel();
      }

      this.tasks.clear();
   }

   @Nullable
   private SectionRenderDispatcher.RenderSection.CompileTask removeTaskByIndex(int arg0_mf9e67cec53e8420f) {
      return arg0_mf9e67cec53e8420f >= 0 ? this.tasks.remove(arg0_mf9e67cec53e8420f) : null;
   }

   public int size() {
      return this.tasks.size();
   }

   public synchronized void add(SectionRenderDispatcher.RenderSection.CompileTask arg0_m6baa712796559c6d) {
      this.tasks.add(arg0_m6baa712796559c6d);
   }
}
