package net.minecraft.util;

import java.io.Serializable;
import java.util.Deque;
import java.util.List;
import java.util.RandomAccess;
import javax.annotation.Nullable;

public interface ListAndDeque<T> extends RandomAccess, List<T>, Cloneable, Serializable, Deque<T> {
   @Override
   T getLast();

   @Override
   default T remove() {
      return this.removeFirst();
   }

   @Nullable
   @Override
   default T peek() {
      return this.peekFirst();
   }

   ListAndDeque<T> reversed();

   @Override
   default T element() {
      return this.getFirst();
   }

   @Override
   void addLast(T var1);

   @Nullable
   @Override
   default T poll() {
      return this.pollFirst();
   }

   @Override
   default boolean offer(T var1) {
      return this.offerLast((T)var1);
   }

   @Override
   void addFirst(T var1);

   @Override
   default T pop() {
      return this.removeFirst();
   }

   @Override
   T removeLast();

   @Override
   T getFirst();

   @Override
   T removeFirst();

   @Override
   default void push(T var1) {
      this.addFirst((T)var1);
   }
}
