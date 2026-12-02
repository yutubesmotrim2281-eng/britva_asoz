package net.minecraft.world.ticks;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;

public class ProtoChunkTicks<T> implements SerializableTickContainer<T>, TickContainerAccess<T> {
   private final List<SavedTick<T>> ticks = Lists.newArrayList();
   private final Set<SavedTick<?>> ticksPerPosition = new ObjectOpenCustomHashSet<>(SavedTick.UNIQUE_TICK_HASH);

   public List<SavedTick<T>> scheduledTicks() {
      return List.copyOf(this.ticks);
   }

   private void schedule(SavedTick<T> arg0_m42c88ab99db88c49) {
      if (this.ticksPerPosition.add(arg0_m42c88ab99db88c49)) {
         this.ticks.add(arg0_m42c88ab99db88c49);
      }
   }

   @Override
   public List<SavedTick<T>> pack(long arg0_md46fbc7b43249e82) {
      return this.ticks;
   }

   @Override
   public int count() {
      return this.ticks.size();
   }

   public static <T> ProtoChunkTicks<T> load(List<SavedTick<T>> arg0_m5002df47cf04b0bc) {
      ProtoChunkTicks<T> local1_1_m5002df47cf04b0bc = new ProtoChunkTicks<>();
      arg0_m5002df47cf04b0bc.forEach(local1_1_m5002df47cf04b0bc::schedule);
      return local1_1_m5002df47cf04b0bc;
   }

   @Override
   public void schedule(ScheduledTick<T> arg0_mfc0f59f029ae542a) {
      SavedTick<T> local2_1_mfc0f59f029ae542a = new SavedTick<>(
         arg0_mfc0f59f029ae542a.type(), arg0_mfc0f59f029ae542a.pos(), 0, arg0_mfc0f59f029ae542a.priority()
      );
      this.schedule(local2_1_mfc0f59f029ae542a);
   }

   @Override
   public boolean hasScheduledTick(BlockPos arg0_m4300b3815e44c6a7, T arg1_m4300b3815e44c6a7) {
      return this.ticksPerPosition.contains(SavedTick.probe(arg1_m4300b3815e44c6a7, arg0_m4300b3815e44c6a7));
   }
}
