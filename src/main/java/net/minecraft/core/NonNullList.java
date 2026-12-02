package net.minecraft.core;

import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.Validate;

public class NonNullList<E> extends AbstractList<E> {
   private final List<E> list;
   @Nullable
   private final E defaultValue;

   @Override
   public int size() {
      return this.list.size();
   }

   public static <E> NonNullList<E> withSize(int arg0_m5875ca3c30fd76af, E arg1_m5875ca3c30fd76af) {
      Validate.notNull(arg1_m5875ca3c30fd76af);
      Object[] local2_1_m5875ca3c30fd76af = new Object[arg0_m5875ca3c30fd76af];
      Arrays.fill(local2_1_m5875ca3c30fd76af, arg1_m5875ca3c30fd76af);
      return new NonNullList<>(Arrays.asList((E[])local2_1_m5875ca3c30fd76af), arg1_m5875ca3c30fd76af);
   }

   public static <E> NonNullList<E> create() {
      return new NonNullList<>(Lists.newArrayList(), null);
   }

   protected NonNullList(List<E> arg0_mcfb6c3008999f8ab, @Nullable E arg1_mcfb6c3008999f8ab) {
      this.list = arg0_mcfb6c3008999f8ab;
      this.defaultValue = arg1_mcfb6c3008999f8ab;
   }

   public static <E> NonNullList<E> createWithCapacity(int arg0_m820be5b554e77d44) {
      return new NonNullList<>(Lists.newArrayListWithCapacity(arg0_m820be5b554e77d44), null);
   }

   @Override
   public E set(int arg0_m4f8d20dd4be3b815, E arg1_m4f8d20dd4be3b815) {
      Validate.notNull(arg1_m4f8d20dd4be3b815);
      return this.list.set(arg0_m4f8d20dd4be3b815, arg1_m4f8d20dd4be3b815);
   }

   @Override
   public void clear() {
      if (this.defaultValue == null) {
         super.clear();
      } else {
         for (int local1_2_m2d7613551bc966fa = 0; local1_2_m2d7613551bc966fa < this.size(); local1_2_m2d7613551bc966fa++) {
            this.set(local1_2_m2d7613551bc966fa, this.defaultValue);
         }
      }
   }

   @SafeVarargs
   public static <E> NonNullList<E> of(E arg0_m911fdd268820f76f, E... arg1_m911fdd268820f76f) {
      return new NonNullList<>(Arrays.asList(arg1_m911fdd268820f76f), arg0_m911fdd268820f76f);
   }

   @Override
   public void add(int arg0_m2900e0eccbaec637, E arg1_m2900e0eccbaec637) {
      Validate.notNull(arg1_m2900e0eccbaec637);
      this.list.add(arg0_m2900e0eccbaec637, arg1_m2900e0eccbaec637);
   }

   @Nonnull
   @Override
   public E get(int arg0_mfeddb42669dec351) {
      return this.list.get(arg0_mfeddb42669dec351);
   }

   @Override
   public E remove(int arg0_m6531f303948dd1e9) {
      return this.list.remove(arg0_m6531f303948dd1e9);
   }
}
