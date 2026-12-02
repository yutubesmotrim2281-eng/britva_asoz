package baritone.api.event.events.type;

public class Overrideable<T> {
   private T value;
   private boolean modified;

   public T get() {
      return this.value;
   }

   public Overrideable(T arg0_m480bab88e3885f11) {
      this.value = arg0_m480bab88e3885f11;
   }

   @Override
   public String toString() {
      return String.format("Overrideable{modified=%b,value=%s}", this.modified, this.value.toString());
   }

   public boolean wasModified() {
      return this.modified;
   }

   public void set(T arg0_m7afa7876fde37d45) {
      this.value = arg0_m7afa7876fde37d45;
      this.modified = true;
   }
}
