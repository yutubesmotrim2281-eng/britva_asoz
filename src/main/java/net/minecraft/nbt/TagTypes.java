package net.minecraft.nbt;

public class TagTypes {
   private static final TagType<?>[] TYPES = new TagType[]{
      EndTag.TYPE,
      ByteTag.TYPE,
      ShortTag.TYPE,
      IntTag.TYPE,
      LongTag.TYPE,
      FloatTag.TYPE,
      DoubleTag.TYPE,
      ByteArrayTag.TYPE,
      StringTag.TYPE,
      ListTag.TYPE,
      CompoundTag.TYPE,
      IntArrayTag.TYPE,
      LongArrayTag.TYPE
   };

   public static TagType<?> getType(int arg0_m5ca686a84b070449) {
      return arg0_m5ca686a84b070449 >= 0 && arg0_m5ca686a84b070449 < TYPES.length
         ? TYPES[arg0_m5ca686a84b070449]
         : TagType.createInvalid(arg0_m5ca686a84b070449);
   }
}
