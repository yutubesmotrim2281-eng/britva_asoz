package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.Util;

public class ClassInstanceMultiMap<T> extends AbstractCollection<T> {
   private final Map<Class<?>, List<T>> byClass = Maps.newHashMap();
   private final Class<T> baseClass;
   private final List<T> allInstances = Lists.newArrayList();

   public <S> Collection<S> find(Class<S> arg0_m08b18e1b0ebde711) {
      if (!this.baseClass.isAssignableFrom(arg0_m08b18e1b0ebde711)) {
         throw new IllegalArgumentException("Don't know how to search for " + arg0_m08b18e1b0ebde711);
      }

      List<? extends T> local2_2_m08b18e1b0ebde711 = this.byClass
         .computeIfAbsent(
            arg0_m08b18e1b0ebde711,
            arg0_m434e72f57bb93ee1 -> this.allInstances.stream().filter(arg0_m434e72f57bb93ee1::isInstance).collect(Util.toMutableList())
         );
      return (Collection<S>)Collections.unmodifiableCollection(local2_2_m08b18e1b0ebde711);
   }

   @Override
   public boolean contains(Object arg0_ma8fc6a1adb847d1b) {
      return this.find(arg0_ma8fc6a1adb847d1b.getClass()).contains(arg0_ma8fc6a1adb847d1b);
   }

   @Override
   public int size() {
      return this.allInstances.size();
   }

   public List<T> getAllInstances() {
      return ImmutableList.copyOf(this.allInstances);
   }

   @Override
   public Iterator<T> iterator() {
      return this.allInstances.isEmpty() ? Collections.emptyIterator() : Iterators.unmodifiableIterator(this.allInstances.iterator());
   }

   @Override
   public boolean remove(Object arg0_m29d1bae52b687704) {
      boolean local2_1_m29d1bae52b687704 = false;

      for (Entry<Class<?>, List<T>> local4_3_m29d1bae52b687704 : this.byClass.entrySet()) {
         if (local4_3_m29d1bae52b687704.getKey().isInstance(arg0_m29d1bae52b687704)) {
            List<T> local5_4_m29d1bae52b687704 = local4_3_m29d1bae52b687704.getValue();
            local2_1_m29d1bae52b687704 |= local5_4_m29d1bae52b687704.remove(arg0_m29d1bae52b687704);
         }
      }

      return local2_1_m29d1bae52b687704;
   }

   public ClassInstanceMultiMap(Class<T> arg0_mc89104bacbc96b4b) {
      this.baseClass = arg0_mc89104bacbc96b4b;
      this.byClass.put(arg0_mc89104bacbc96b4b, this.allInstances);
   }

   @Override
   public boolean add(T arg0_m992aa2b84d171493) {
      boolean local2_1_m992aa2b84d171493 = false;

      for (Entry<Class<?>, List<T>> local4_3_m992aa2b84d171493 : this.byClass.entrySet()) {
         if (local4_3_m992aa2b84d171493.getKey().isInstance(arg0_m992aa2b84d171493)) {
            local2_1_m992aa2b84d171493 |= local4_3_m992aa2b84d171493.getValue().add(arg0_m992aa2b84d171493);
         }
      }

      return local2_1_m992aa2b84d171493;
   }
}
