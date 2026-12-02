package net.minecraft.client.searchtree;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import com.google.common.collect.PeekingIterator;
import java.util.Comparator;
import java.util.Iterator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IntersectionIterator<T> extends AbstractIterator<T> {
   private final PeekingIterator<T> firstIterator;
   private final PeekingIterator<T> secondIterator;
   private final Comparator<T> comparator;

   public IntersectionIterator(Iterator<T> arg0_m32cf87ed88b37618, Iterator<T> arg1_m32cf87ed88b37618, Comparator<T> arg2_m32cf87ed88b37618) {
      this.firstIterator = Iterators.peekingIterator(arg0_m32cf87ed88b37618);
      this.secondIterator = Iterators.peekingIterator(arg1_m32cf87ed88b37618);
      this.comparator = arg2_m32cf87ed88b37618;
   }

   @Override
   protected T computeNext() {
      while (this.firstIterator.hasNext() && this.secondIterator.hasNext()) {
         int local1_1_m661b0ce3f6a2a516 = this.comparator.compare(this.firstIterator.peek(), this.secondIterator.peek());
         if (local1_1_m661b0ce3f6a2a516 == 0) {
            this.secondIterator.next();
            return this.firstIterator.next();
         }

         if (local1_1_m661b0ce3f6a2a516 < 0) {
            this.firstIterator.next();
         } else {
            this.secondIterator.next();
         }
      }

      return this.endOfData();
   }
}
