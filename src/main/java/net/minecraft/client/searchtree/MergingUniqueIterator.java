package net.minecraft.client.searchtree;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import com.google.common.collect.PeekingIterator;
import java.util.Comparator;
import java.util.Iterator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MergingUniqueIterator<T> extends AbstractIterator<T> {
   private final PeekingIterator<T> firstIterator;
   private final PeekingIterator<T> secondIterator;
   private final Comparator<T> comparator;

   @Override
   protected T computeNext() {
      boolean local1_3_me32a62ae5d8b1fc2 = !this.firstIterator.hasNext();
      boolean local2_6_me32a62ae5d8b1fc2 = !this.secondIterator.hasNext();
      if (local1_3_me32a62ae5d8b1fc2 && local2_6_me32a62ae5d8b1fc2) {
         return this.endOfData();
      }

      if (local1_3_me32a62ae5d8b1fc2) {
         return this.secondIterator.next();
      }

      if (local2_6_me32a62ae5d8b1fc2) {
         return this.firstIterator.next();
      }

      int local3_10_me32a62ae5d8b1fc2 = this.comparator.compare(this.firstIterator.peek(), this.secondIterator.peek());
      if (local3_10_me32a62ae5d8b1fc2 == 0) {
         this.secondIterator.next();
      }

      return local3_10_me32a62ae5d8b1fc2 <= 0 ? this.firstIterator.next() : this.secondIterator.next();
   }

   public MergingUniqueIterator(Iterator<T> arg0_m0b074fa894844301, Iterator<T> arg1_m0b074fa894844301, Comparator<T> arg2_m0b074fa894844301) {
      this.firstIterator = Iterators.peekingIterator(arg0_m0b074fa894844301);
      this.secondIterator = Iterators.peekingIterator(arg1_m0b074fa894844301);
      this.comparator = arg2_m0b074fa894844301;
   }
}
