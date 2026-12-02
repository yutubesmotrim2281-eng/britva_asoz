package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;

public class ArrayListDeque<T> extends AbstractList<T> implements ListAndDeque<T> {
   private static final int MIN_GROWTH = 1;
   private Object[] contents;
   private int head;
   private int size;

   public ArrayListDeque() {
      this(1);
   }

   @Override
   public ListAndDeque<T> reversed() {
      return new ArrayListDeque.ReversedView(this);
   }

   @Override
   public boolean offerFirst(T arg0_mf5277c272acf9f35) {
      this.addFirst(arg0_mf5277c272acf9f35);
      return true;
   }

   @Override
   public boolean removeLastOccurrence(Object arg0_mbb380eacb7e79679) {
      for (int local2_1_mbb380eacb7e79679 = this.size - 1; local2_1_mbb380eacb7e79679 >= 0; local2_1_mbb380eacb7e79679--) {
         T local3_2_mbb380eacb7e79679 = this.get(local2_1_mbb380eacb7e79679);
         if (Objects.equals(arg0_mbb380eacb7e79679, local3_2_mbb380eacb7e79679)) {
            this.remove(local2_1_mbb380eacb7e79679);
            return true;
         }
      }

      return false;
   }

   private void verifyIndexInRange(int arg0_mc41344f1b0e05b18) {
      verifyIndexInRange(arg0_mc41344f1b0e05b18, this.size);
   }

   @Override
   public void addLast(T arg0_mc319a5e078cfa13d) {
      this.add(this.size, arg0_mc319a5e078cfa13d);
   }

   private T getInner(int arg0_mc8a5d0073d7ae238) {
      return (T)this.contents[arg0_mc8a5d0073d7ae238];
   }

   private static void verifyIndexInRange(int arg0_mf1b15dc29b2ee306, int arg1_mf1b15dc29b2ee306) {
      if (arg0_mf1b15dc29b2ee306 < 0 || arg0_mf1b15dc29b2ee306 >= arg1_mf1b15dc29b2ee306) {
         throw new IndexOutOfBoundsException(arg0_mf1b15dc29b2ee306);
      }
   }

   private void copyCount(Object[] arg0_mee518bd558d3086a, int arg1_mee518bd558d3086a) {
      for (int local3_1_mee518bd558d3086a = 0; local3_1_mee518bd558d3086a < arg1_mee518bd558d3086a; local3_1_mee518bd558d3086a++) {
         arg0_mee518bd558d3086a[local3_1_mee518bd558d3086a] = this.get(local3_1_mee518bd558d3086a);
      }
   }

   @Override
   public T getFirst() {
      if (this.size == 0) {
         throw new NoSuchElementException();
      } else {
         return this.get(0);
      }
   }

   @Override
   public boolean removeFirstOccurrence(Object arg0_m5fb8130452e672fb) {
      for (int local2_1_m5fb8130452e672fb = 0; local2_1_m5fb8130452e672fb < this.size; local2_1_m5fb8130452e672fb++) {
         T local3_2_m5fb8130452e672fb = this.get(local2_1_m5fb8130452e672fb);
         if (Objects.equals(arg0_m5fb8130452e672fb, local3_2_m5fb8130452e672fb)) {
            this.remove(local2_1_m5fb8130452e672fb);
            return true;
         }
      }

      return false;
   }

   @Override
   public T set(int arg0_mb7b03ef67b8cf442, T arg1_mb7b03ef67b8cf442) {
      this.verifyIndexInRange(arg0_mb7b03ef67b8cf442);
      Objects.requireNonNull(arg1_mb7b03ef67b8cf442);
      int local3_1_mb7b03ef67b8cf442 = this.getIndex(arg0_mb7b03ef67b8cf442);
      T local4_2_mb7b03ef67b8cf442 = this.getInner(local3_1_mb7b03ef67b8cf442);
      this.contents[local3_1_mb7b03ef67b8cf442] = arg1_mb7b03ef67b8cf442;
      return local4_2_mb7b03ef67b8cf442;
   }

   @Override
   public void forEach(Consumer<? super T> arg0_ma37f931b53054bf7) {
      for (int local2_1_ma37f931b53054bf7 = 0; local2_1_ma37f931b53054bf7 < this.size; local2_1_ma37f931b53054bf7++) {
         arg0_ma37f931b53054bf7.accept(this.get(local2_1_ma37f931b53054bf7));
      }
   }

   @Override
   public boolean removeIf(Predicate<? super T> arg0_mde11150747ff0a0f) {
      int local2_1_mde11150747ff0a0f = 0;

      for (int local3_2_mde11150747ff0a0f = 0; local3_2_mde11150747ff0a0f < this.size; local3_2_mde11150747ff0a0f++) {
         T local4_3_mde11150747ff0a0f = this.get(local3_2_mde11150747ff0a0f);
         if (arg0_mde11150747ff0a0f.test(local4_3_mde11150747ff0a0f)) {
            local2_1_mde11150747ff0a0f++;
         } else if (local2_1_mde11150747ff0a0f != 0) {
            this.contents[this.getIndex(local3_2_mde11150747ff0a0f - local2_1_mde11150747ff0a0f)] = local4_3_mde11150747ff0a0f;
            this.contents[this.getIndex(local3_2_mde11150747ff0a0f)] = null;
         }
      }

      this.modCount += local2_1_mde11150747ff0a0f;
      this.size -= local2_1_mde11150747ff0a0f;
      return local2_1_mde11150747ff0a0f != 0;
   }

   @Override
   public T getLast() {
      if (this.size == 0) {
         throw new NoSuchElementException();
      } else {
         return this.get(this.size - 1);
      }
   }

   @Override
   public void addFirst(T arg0_m733fc26e719aad90) {
      this.add(0, arg0_m733fc26e719aad90);
   }

   @Nullable
   @Override
   public T peekFirst() {
      return this.size == 0 ? null : this.getFirst();
   }

   public ArrayListDeque(int arg0_m70e931df2daeb6af) {
      this.contents = new Object[arg0_m70e931df2daeb6af];
      this.head = 0;
      this.size = 0;
   }

   @Nullable
   @Override
   public T pollFirst() {
      return this.size == 0 ? null : this.removeFirst();
   }

   @Override
   public boolean offerLast(T arg0_m8b8a47b4383cfa0f) {
      this.addLast(arg0_m8b8a47b4383cfa0f);
      return true;
   }

   @Override
   public void replaceAll(UnaryOperator<T> arg0_m53e7c5a60a2f83ef) {
      for (int local2_1_m53e7c5a60a2f83ef = 0; local2_1_m53e7c5a60a2f83ef < this.size; local2_1_m53e7c5a60a2f83ef++) {
         int local3_2_m53e7c5a60a2f83ef = this.getIndex(local2_1_m53e7c5a60a2f83ef);
         this.contents[local3_2_m53e7c5a60a2f83ef] = Objects.requireNonNull(arg0_m53e7c5a60a2f83ef.apply(this.getInner(local2_1_m53e7c5a60a2f83ef)));
      }
   }

   @Override
   public T remove(int arg0_mf263cc7f103e2ce3) {
      this.verifyIndexInRange(arg0_mf263cc7f103e2ce3);
      int local2_1_mf263cc7f103e2ce3 = this.getIndex(arg0_mf263cc7f103e2ce3);
      T local3_2_mf263cc7f103e2ce3 = this.getInner(local2_1_mf263cc7f103e2ce3);
      if (arg0_mf263cc7f103e2ce3 == 0) {
         this.contents[local2_1_mf263cc7f103e2ce3] = null;
         this.head++;
      } else if (arg0_mf263cc7f103e2ce3 == this.size - 1) {
         this.contents[local2_1_mf263cc7f103e2ce3] = null;
      } else {
         for (int local4_5_mf263cc7f103e2ce3 = arg0_mf263cc7f103e2ce3 + 1; local4_5_mf263cc7f103e2ce3 < this.size; local4_5_mf263cc7f103e2ce3++) {
            this.contents[this.getIndex(local4_5_mf263cc7f103e2ce3 - 1)] = this.get(local4_5_mf263cc7f103e2ce3);
         }

         this.contents[this.getIndex(this.size - 1)] = null;
      }

      this.modCount++;
      this.size--;
      return local3_2_mf263cc7f103e2ce3;
   }

   private void grow() {
      int local1_1_m3180b9920bc4d037 = this.contents.length + Math.max(this.contents.length >> 1, 1);
      Object[] local2_2_m3180b9920bc4d037 = new Object[local1_1_m3180b9920bc4d037];
      this.copyCount(local2_2_m3180b9920bc4d037, this.size);
      this.head = 0;
      this.contents = local2_2_m3180b9920bc4d037;
   }

   @Override
   public T removeLast() {
      if (this.size == 0) {
         throw new NoSuchElementException();
      } else {
         return this.remove(this.size - 1);
      }
   }

   @Override
   public void add(int arg0_maa0666a0310da28f, T arg1_maa0666a0310da28f) {
      verifyIndexInRange(arg0_maa0666a0310da28f, this.size + 1);
      Objects.requireNonNull(arg1_maa0666a0310da28f);
      if (this.size == this.contents.length) {
         this.grow();
      }

      int local3_2_maa0666a0310da28f = this.getIndex(arg0_maa0666a0310da28f);
      if (arg0_maa0666a0310da28f == this.size) {
         this.contents[local3_2_maa0666a0310da28f] = arg1_maa0666a0310da28f;
      } else if (arg0_maa0666a0310da28f == 0) {
         this.head--;
         if (this.head < 0) {
            this.head = this.head + this.contents.length;
         }

         this.contents[this.getIndex(0)] = arg1_maa0666a0310da28f;
      } else {
         for (int local4_6_maa0666a0310da28f = this.size - 1; local4_6_maa0666a0310da28f >= arg0_maa0666a0310da28f; local4_6_maa0666a0310da28f--) {
            this.contents[this.getIndex(local4_6_maa0666a0310da28f + 1)] = this.contents[this.getIndex(local4_6_maa0666a0310da28f)];
         }

         this.contents[local3_2_maa0666a0310da28f] = arg1_maa0666a0310da28f;
      }

      this.modCount++;
      this.size++;
   }

   @VisibleForTesting
   public int capacity() {
      return this.contents.length;
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public T get(int arg0_m34b0a68f868b9343) {
      this.verifyIndexInRange(arg0_m34b0a68f868b9343);
      return this.getInner(this.getIndex(arg0_m34b0a68f868b9343));
   }

   @Nullable
   @Override
   public T peekLast() {
      return this.size == 0 ? null : this.getLast();
   }

   @Override
   public Iterator<T> descendingIterator() {
      return new ArrayListDeque.DescendingIterator();
   }

   private int getIndex(int arg0_mc65b7ce964149b9f) {
      return (arg0_mc65b7ce964149b9f + this.head) % this.contents.length;
   }

   @Override
   public T removeFirst() {
      if (this.size == 0) {
         throw new NoSuchElementException();
      } else {
         return this.remove(0);
      }
   }

   @Nullable
   @Override
   public T pollLast() {
      return this.size == 0 ? null : this.removeLast();
   }

   class DescendingIterator implements Iterator<T> {
      private int index = ArrayListDeque.this.size() - 1;

      @Override
      public void remove() {
         ArrayListDeque.this.remove(this.index + 1);
      }

      @Override
      public T next() {
         return ArrayListDeque.this.get(this.index--);
      }

      @Override
      public boolean hasNext() {
         return this.index >= 0;
      }

      public DescendingIterator() {
      }
   }

   class ReversedView extends AbstractList<T> implements ListAndDeque<T> {
      private final ArrayListDeque<T> source;

      @Override
      public T set(int arg0_m3836715b8480514f, T arg1_m3836715b8480514f) {
         return this.source.set(this.reverseIndex(arg0_m3836715b8480514f), arg1_m3836715b8480514f);
      }

      @Override
      public boolean removeFirstOccurrence(Object arg0_m55c471f7fe284afd) {
         return this.source.removeLastOccurrence(arg0_m55c471f7fe284afd);
      }

      @Override
      public int indexOf(Object arg0_m77d7e1df740161b8) {
         return this.reverseIndex(this.source.lastIndexOf(arg0_m77d7e1df740161b8));
      }

      @Override
      public Iterator<T> iterator() {
         return this.source.descendingIterator();
      }

      public ReversedView(ArrayListDeque<T> arg1_mb6052122ca0706fb) {
         this.source = arg1_mb6052122ca0706fb;
      }

      @Override
      public void addFirst(T arg0_m98b1c17130c23449) {
         this.source.addLast(arg0_m98b1c17130c23449);
      }

      @Override
      public T removeLast() {
         return this.source.removeFirst();
      }

      private int reverseIndex(int arg0_me6078bae81088566) {
         return arg0_me6078bae81088566 == -1 ? -1 : this.source.size() - 1 - arg0_me6078bae81088566;
      }

      @Override
      public T pollLast() {
         return this.source.pollFirst();
      }

      @Override
      public boolean contains(Object arg0_m8fefad3de1a70334) {
         return this.source.contains(arg0_m8fefad3de1a70334);
      }

      @Override
      public T getFirst() {
         return this.source.getLast();
      }

      @Override
      public T remove(int arg0_m82013b9d25ce5567) {
         return this.source.remove(this.reverseIndex(arg0_m82013b9d25ce5567));
      }

      @Override
      public T pollFirst() {
         return this.source.pollLast();
      }

      @Override
      public boolean offerLast(T arg0_mcf5571fef7fae28a) {
         return this.source.offerFirst(arg0_mcf5571fef7fae28a);
      }

      @Override
      public T getLast() {
         return this.source.getFirst();
      }

      @Override
      public boolean offerFirst(T arg0_m5c981a86f3b33c09) {
         return this.source.offerLast(arg0_m5c981a86f3b33c09);
      }

      @Override
      public T peekFirst() {
         return this.source.peekLast();
      }

      @Override
      public int size() {
         return this.source.size();
      }

      @Override
      public T get(int arg0_m0d55e41f28d8510b) {
         return this.source.get(this.reverseIndex(arg0_m0d55e41f28d8510b));
      }

      @Override
      public void clear() {
         this.source.clear();
      }

      @Override
      public int lastIndexOf(Object arg0_mb46391a552bb7382) {
         return this.reverseIndex(this.source.indexOf(arg0_mb46391a552bb7382));
      }

      @Override
      public boolean removeLastOccurrence(Object arg0_md1443c11be82844e) {
         return this.source.removeFirstOccurrence(arg0_md1443c11be82844e);
      }

      @Override
      public T peekLast() {
         return this.source.peekFirst();
      }

      @Override
      public Iterator<T> descendingIterator() {
         return this.source.iterator();
      }

      @Override
      public void addLast(T arg0_mf2fa175ed2675319) {
         this.source.addFirst(arg0_mf2fa175ed2675319);
      }

      @Override
      public List<T> subList(int arg0_mb84d2d7721c87370, int arg1_mb84d2d7721c87370) {
         return this.source.subList(this.reverseIndex(arg1_mb84d2d7721c87370) + 1, this.reverseIndex(arg0_mb84d2d7721c87370) + 1).reversed();
      }

      @Override
      public boolean isEmpty() {
         return this.source.isEmpty();
      }

      @Override
      public T removeFirst() {
         return this.source.removeLast();
      }

      @Override
      public ListAndDeque<T> reversed() {
         return this.source;
      }

      @Override
      public void add(int arg0_m7c87054a0e0e5887, T arg1_m7c87054a0e0e5887) {
         this.source.add(this.reverseIndex(arg0_m7c87054a0e0e5887) + 1, arg1_m7c87054a0e0e5887);
      }
   }
}
