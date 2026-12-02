package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import javax.annotation.Nullable;

public class SortedArraySet<T> extends AbstractSet<T> {
   private static final int DEFAULT_INITIAL_CAPACITY = 10;
   private final Comparator<T> comparator;
   T[] contents;
   int size;

   @Override
   public void clear() {
      Arrays.fill(this.contents, 0, this.size, null);
      this.size = 0;
   }

   @Override
   public boolean remove(Object arg0_mdb8ce1759c3145f8) {
      int local2_1_mdb8ce1759c3145f8 = this.findIndex((T)arg0_mdb8ce1759c3145f8);
      if (local2_1_mdb8ce1759c3145f8 >= 0) {
         this.removeInternal(local2_1_mdb8ce1759c3145f8);
         return true;
      } else {
         return false;
      }
   }

   private static int getInsertionPosition(int arg0_mbefaddbbb54826a9) {
      return -arg0_mbefaddbbb54826a9 - 1;
   }

   @Override
   public <U> U[] toArray(U[] arg0_m0b8e4ee392900ad2) {
      if (arg0_m0b8e4ee392900ad2.length < this.size) {
         return (U[])Arrays.copyOf(this.contents, this.size, (Class<? extends T[]>)arg0_m0b8e4ee392900ad2.getClass());
      }

      System.arraycopy(this.contents, 0, arg0_m0b8e4ee392900ad2, 0, this.size);
      if (arg0_m0b8e4ee392900ad2.length > this.size) {
         arg0_m0b8e4ee392900ad2[this.size] = null;
      }

      return arg0_m0b8e4ee392900ad2;
   }

   @Override
   public Object[] toArray() {
      return Arrays.copyOf(this.contents, this.size, Object[].class);
   }

   void removeInternal(int arg0_m8364b9ee8735b760) {
      this.size--;
      if (arg0_m8364b9ee8735b760 != this.size) {
         System.arraycopy(this.contents, arg0_m8364b9ee8735b760 + 1, this.contents, arg0_m8364b9ee8735b760, this.size - arg0_m8364b9ee8735b760);
      }

      this.contents[this.size] = null;
   }

   @Override
   public boolean contains(Object arg0_mde668984211a20a2) {
      int local2_1_mde668984211a20a2 = this.findIndex((T)arg0_mde668984211a20a2);
      return local2_1_mde668984211a20a2 >= 0;
   }

   private void addInternal(T arg0_m5fe81c53f80a2027, int arg1_m5fe81c53f80a2027) {
      this.grow(this.size + 1);
      if (arg1_m5fe81c53f80a2027 != this.size) {
         System.arraycopy(this.contents, arg1_m5fe81c53f80a2027, this.contents, arg1_m5fe81c53f80a2027 + 1, this.size - arg1_m5fe81c53f80a2027);
      }

      this.contents[arg1_m5fe81c53f80a2027] = arg0_m5fe81c53f80a2027;
      this.size++;
   }

   @Override
   public Iterator<T> iterator() {
      return new SortedArraySet.ArrayIterator();
   }

   public T first() {
      return this.getInternal(0);
   }

   @Override
   public boolean add(T arg0_m6d10260a859e80d9) {
      int local2_1_m6d10260a859e80d9 = this.findIndex(arg0_m6d10260a859e80d9);
      if (local2_1_m6d10260a859e80d9 >= 0) {
         return false;
      }

      int local3_3_m6d10260a859e80d9 = getInsertionPosition(local2_1_m6d10260a859e80d9);
      this.addInternal(arg0_m6d10260a859e80d9, local3_3_m6d10260a859e80d9);
      return true;
   }

   private SortedArraySet(int arg0_md1e19bcd675e5157, Comparator<T> arg1_md1e19bcd675e5157) {
      this.comparator = arg1_md1e19bcd675e5157;
      if (arg0_md1e19bcd675e5157 < 0) {
         throw new IllegalArgumentException("Initial capacity (" + arg0_md1e19bcd675e5157 + ") is negative");
      }

      this.contents = (T[])castRawArray(new Object[arg0_md1e19bcd675e5157]);
   }

   public static <T> SortedArraySet<T> create(Comparator<T> arg0_mda684f56895c81f1) {
      return create(arg0_mda684f56895c81f1, 10);
   }

   @Override
   public boolean equals(Object arg0_m3175ca86ca7050dd) {
      if (this == arg0_m3175ca86ca7050dd) {
         return true;
      } else {
         return arg0_m3175ca86ca7050dd instanceof SortedArraySet<?> local2_2_m3175ca86ca7050dd && this.comparator.equals(local2_2_m3175ca86ca7050dd.comparator)
            ? this.size == local2_2_m3175ca86ca7050dd.size && Arrays.equals(this.contents, local2_2_m3175ca86ca7050dd.contents)
            : super.equals(arg0_m3175ca86ca7050dd);
      }
   }

   private static <T> T[] castRawArray(Object[] arg0_md8fa7fb0797e9df3) {
      return (T[])arg0_md8fa7fb0797e9df3;
   }

   private int findIndex(T arg0_mae5fc65bc9f38edc) {
      return Arrays.binarySearch(this.contents, 0, this.size, arg0_mae5fc65bc9f38edc, this.comparator);
   }

   public static <T> SortedArraySet<T> create(Comparator<T> arg0_m88615fe88574fdd5, int arg1_m88615fe88574fdd5) {
      return new SortedArraySet<>(arg1_m88615fe88574fdd5, arg0_m88615fe88574fdd5);
   }

   public static <T extends Comparable<T>> SortedArraySet<T> create() {
      return create(10);
   }

   private T getInternal(int arg0_m1c91a4c337ee15ab) {
      return this.contents[arg0_m1c91a4c337ee15ab];
   }

   public T addOrGet(T arg0_m8627366401e1910c) {
      int local2_1_m8627366401e1910c = this.findIndex(arg0_m8627366401e1910c);
      if (local2_1_m8627366401e1910c >= 0) {
         return this.getInternal(local2_1_m8627366401e1910c);
      }

      this.addInternal(arg0_m8627366401e1910c, getInsertionPosition(local2_1_m8627366401e1910c));
      return arg0_m8627366401e1910c;
   }

   private void grow(int arg0_mf7fdd3cf73a856e4) {
      if (arg0_mf7fdd3cf73a856e4 > this.contents.length) {
         if (this.contents != ObjectArrays.DEFAULT_EMPTY_ARRAY) {
            arg0_mf7fdd3cf73a856e4 = (int)Math.max(Math.min((long)this.contents.length + (this.contents.length >> 1), 2147483639L), arg0_mf7fdd3cf73a856e4);
         } else if (arg0_mf7fdd3cf73a856e4 < 10) {
            arg0_mf7fdd3cf73a856e4 = 10;
         }

         Object[] local2_3_mf7fdd3cf73a856e4 = new Object[arg0_mf7fdd3cf73a856e4];
         System.arraycopy(this.contents, 0, local2_3_mf7fdd3cf73a856e4, 0, this.size);
         this.contents = (T[])castRawArray(local2_3_mf7fdd3cf73a856e4);
      }
   }

   public T last() {
      return this.getInternal(this.size - 1);
   }

   @Nullable
   public T get(T arg0_m8ec9a4277e6ed013) {
      int local2_1_m8ec9a4277e6ed013 = this.findIndex(arg0_m8ec9a4277e6ed013);
      return local2_1_m8ec9a4277e6ed013 >= 0 ? this.getInternal(local2_1_m8ec9a4277e6ed013) : null;
   }

   public static <T extends Comparable<T>> SortedArraySet<T> create(int arg0_m94d37ee0718f5727) {
      return new SortedArraySet<T>(arg0_m94d37ee0718f5727, Comparator.<T>naturalOrder());
   }

   @Override
   public int size() {
      return this.size;
   }

   class ArrayIterator implements Iterator<T> {
      private int index;
      private int last = -1;

      @Override
      public T next() {
         if (this.index >= SortedArraySet.this.size) {
            throw new NoSuchElementException();
         }

         this.last = this.index++;
         return SortedArraySet.this.contents[this.last];
      }

      @Override
      public void remove() {
         if (this.last == -1) {
            throw new IllegalStateException();
         }

         SortedArraySet.this.removeInternal(this.last);
         this.index--;
         this.last = -1;
      }

      @Override
      public boolean hasNext() {
         return this.index < SortedArraySet.this.size;
      }
   }
}
