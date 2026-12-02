package net.minecraft.nbt;

public abstract class NumericTag implements Tag {
   public abstract short getAsShort();

   @Override
   public String toString() {
      return this.getAsString();
   }

   public abstract long getAsLong();

   public abstract byte getAsByte();

   public abstract int getAsInt();

   public abstract Number getAsNumber();

   protected NumericTag() {
   }

   public abstract double getAsDouble();

   public abstract float getAsFloat();
}
