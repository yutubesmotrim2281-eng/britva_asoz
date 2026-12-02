package net.minecraft.client.gui.narration;

import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ScreenNarrationCollector {
   int generation;
   final Map<ScreenNarrationCollector.EntryKey, ScreenNarrationCollector.NarrationEntry> entries = Maps.newTreeMap(
      Comparator.<ScreenNarrationCollector.EntryKey, NarratedElementType>comparing(arg0_m9c3f26a5f9fdf2b8 -> arg0_m9c3f26a5f9fdf2b8.type)
         .thenComparing(arg0_m82950827ec03bf42 -> arg0_m82950827ec03bf42.depth)
   );

   public String collectNarrationText(boolean arg0_m7c58e2922a3251e0) {
      final StringBuilder local2_1_m7c58e2922a3251e0 = new StringBuilder();
      Consumer<String> local3_2_m7c58e2922a3251e0 = new Consumer<String>() {
         private boolean firstEntry = true;

         public void accept(String var1) {
            if (!this.firstEntry) {
               local2_1_m7c58e2922a3251e0.append(". ");
            }

            this.firstEntry = false;
            local2_1_m7c58e2922a3251e0.append(var1);
         }
      };
      this.entries.forEach((arg2_mcbfa289c4dd15f83, arg3_mcbfa289c4dd15f83) -> {
         if (arg3_mcbfa289c4dd15f83.generation == this.generation && (arg0_m7c58e2922a3251e0 || !arg3_mcbfa289c4dd15f83.alreadyNarrated)) {
            arg3_mcbfa289c4dd15f83.contents.getText(local3_2_m7c58e2922a3251e0);
            arg3_mcbfa289c4dd15f83.alreadyNarrated = true;
         }
      });
      return local2_1_m7c58e2922a3251e0.toString();
   }

   public void update(Consumer<NarrationElementOutput> arg0_m233cf613eca3e59e) {
      this.generation++;
      arg0_m233cf613eca3e59e.accept(new ScreenNarrationCollector.Output(0));
   }

   @OnlyIn(Dist.CLIENT)
   static class EntryKey {
      final NarratedElementType type;
      final int depth;

      EntryKey(NarratedElementType arg0_mc4a3170aabb0058e, int arg1_mc4a3170aabb0058e) {
         this.type = arg0_mc4a3170aabb0058e;
         this.depth = arg1_mc4a3170aabb0058e;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class NarrationEntry {
      NarrationThunk<?> contents = NarrationThunk.EMPTY;
      int generation = -1;
      boolean alreadyNarrated;

      public ScreenNarrationCollector.NarrationEntry update(int arg0_m034e3643b325bc6a, NarrationThunk<?> arg1_m034e3643b325bc6a) {
         if (!this.contents.equals(arg1_m034e3643b325bc6a)) {
            this.contents = arg1_m034e3643b325bc6a;
            this.alreadyNarrated = false;
         } else if (this.generation + 1 != arg0_m034e3643b325bc6a) {
            this.alreadyNarrated = false;
         }

         this.generation = arg0_m034e3643b325bc6a;
         return this;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class Output implements NarrationElementOutput {
      private final int depth;

      @Override
      public NarrationElementOutput nest() {
         return ScreenNarrationCollector.this.new Output(this.depth + 1);
      }

      @Override
      public void add(NarratedElementType arg0_m07cf282c4f9bda0c, NarrationThunk<?> arg1_m07cf282c4f9bda0c) {
         ScreenNarrationCollector.this.entries
            .computeIfAbsent(
               new ScreenNarrationCollector.EntryKey(arg0_m07cf282c4f9bda0c, this.depth),
               arg0_me61113988c5b331e -> new ScreenNarrationCollector.NarrationEntry()
            )
            .update(ScreenNarrationCollector.this.generation, arg1_m07cf282c4f9bda0c);
      }

      Output(int arg1_m8af78df0671351f1) {
         this.depth = arg1_m8af78df0671351f1;
      }
   }
}
