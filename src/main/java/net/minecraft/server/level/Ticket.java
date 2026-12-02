package net.minecraft.server.level;

import java.util.Objects;

public final class Ticket<T> implements Comparable<Ticket<?>> {
   private final TicketType<T> type;
   private final int ticketLevel;
   private final T key;
   private long createdTick;

   public int getTicketLevel() {
      return this.ticketLevel;
   }

   public int compareTo(Ticket<?> arg0_md59eab799d1924e6) {
      int local2_1_md59eab799d1924e6 = Integer.compare(this.ticketLevel, arg0_md59eab799d1924e6.ticketLevel);
      if (local2_1_md59eab799d1924e6 != 0) {
         return local2_1_md59eab799d1924e6;
      }

      int local3_3_md59eab799d1924e6 = Integer.compare(System.identityHashCode(this.type), System.identityHashCode(arg0_md59eab799d1924e6.type));
      return local3_3_md59eab799d1924e6 != 0 ? local3_3_md59eab799d1924e6 : this.type.getComparator().compare(this.key, (T)arg0_md59eab799d1924e6.key);
   }

   public TicketType<T> getType() {
      return this.type;
   }

   protected void setCreatedTick(long arg0_m40a8961fcb483a59) {
      this.createdTick = arg0_m40a8961fcb483a59;
   }

   protected Ticket(TicketType<T> arg0_m48c1a2c46c57a552, int arg1_m48c1a2c46c57a552, T arg2_m48c1a2c46c57a552) {
      this.type = arg0_m48c1a2c46c57a552;
      this.ticketLevel = arg1_m48c1a2c46c57a552;
      this.key = arg2_m48c1a2c46c57a552;
   }

   @Override
   public String toString() {
      return "Ticket[" + this.type + " " + this.ticketLevel + " (" + this.key + ")] at " + this.createdTick;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.type, this.ticketLevel, this.key);
   }

   @Override
   public boolean equals(Object arg0_m182b8895db415ce6) {
      if (this == arg0_m182b8895db415ce6) {
         return true;
      } else {
         return arg0_m182b8895db415ce6 instanceof Ticket<?> local2_2_m182b8895db415ce6
            ? this.ticketLevel == local2_2_m182b8895db415ce6.ticketLevel
               && Objects.equals(this.type, local2_2_m182b8895db415ce6.type)
               && Objects.equals(this.key, local2_2_m182b8895db415ce6.key)
            : false;
      }
   }

   protected boolean timedOut(long arg0_maa0a5bfcfc5f7a67) {
      long local3_1_maa0a5bfcfc5f7a67 = this.type.timeout();
      return local3_1_maa0a5bfcfc5f7a67 != 0L && arg0_maa0a5bfcfc5f7a67 - this.createdTick > local3_1_maa0a5bfcfc5f7a67;
   }
}
