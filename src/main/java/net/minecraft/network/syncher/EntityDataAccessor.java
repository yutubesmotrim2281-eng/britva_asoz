package net.minecraft.network.syncher;

public record EntityDataAccessor<T>(int id, EntityDataSerializer<T> serializer) {
   @Override
   public boolean equals(Object arg0_mbd759bfe5cd5c82d) {
      if (this == arg0_mbd759bfe5cd5c82d) {
         return true;
      } else if (arg0_mbd759bfe5cd5c82d != null && this.getClass() == arg0_mbd759bfe5cd5c82d.getClass()) {
         EntityDataAccessor<?> local2_2_mbd759bfe5cd5c82d = (EntityDataAccessor<?>)arg0_mbd759bfe5cd5c82d;
         return this.id == local2_2_mbd759bfe5cd5c82d.id;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.id;
   }

   @Override
   public String toString() {
      return "<entity data: " + this.id + ">";
   }
}
