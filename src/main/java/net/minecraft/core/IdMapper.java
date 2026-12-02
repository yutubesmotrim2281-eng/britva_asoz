package net.minecraft.core;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;

public class IdMapper<T> implements IdMap<T> {
   private int nextId;
   private final Reference2IntMap<T> tToId;
   private final List<T> idToT;

   @Nullable
   @Override
   public final T byId(int arg0_m8cdafcabb14c5523) {
      return arg0_m8cdafcabb14c5523 >= 0 && arg0_m8cdafcabb14c5523 < this.idToT.size() ? this.idToT.get(arg0_m8cdafcabb14c5523) : null;
   }

   public void add(T arg0_me4f751b3f79e9d6b) {
      this.addMapping(arg0_me4f751b3f79e9d6b, this.nextId);
   }

   public boolean contains(int arg0_m047c2fe2a63021f3) {
      return this.byId(arg0_m047c2fe2a63021f3) != null;
   }

   @Override
   public int getId(T arg0_m388c0f717b2267fb) {
      return this.tToId.getInt(arg0_m388c0f717b2267fb);
   }

   @Override
   public Iterator<T> iterator() {
      return Iterators.filter(this.idToT.iterator(), Objects::nonNull);
   }

   public IdMapper() {
      this(512);
   }

   @Override
   public int size() {
      return this.tToId.size();
   }

   public IdMapper(int arg0_mcb64f30f2e0ed073) {
      this.idToT = Lists.newArrayListWithExpectedSize(arg0_mcb64f30f2e0ed073);
      this.tToId = new Reference2IntOpenHashMap<>(arg0_mcb64f30f2e0ed073);
      this.tToId.defaultReturnValue(-1);
   }

   public void addMapping(T arg0_mb421143a721d1df4, int arg1_mb421143a721d1df4) {
      this.tToId.put(arg0_mb421143a721d1df4, arg1_mb421143a721d1df4);

      while (this.idToT.size() <= arg1_mb421143a721d1df4) {
         this.idToT.add(null);
      }

      this.idToT.set(arg1_mb421143a721d1df4, arg0_mb421143a721d1df4);
      if (this.nextId <= arg1_mb421143a721d1df4) {
         this.nextId = arg1_mb421143a721d1df4 + 1;
      }
   }
}
