package net.minecraft.nbt;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.nbt.NbtFormatException;

public class ListTag extends CollectionTag<Tag> {
   private static final int SELF_SIZE_IN_BYTES = 37;
   public static final TagType<ListTag> TYPE = new TagType.VariableSize<ListTag>() {
      @Override
      public void skip(DataInput arg0_me9bb0c5eb470b88a, NbtAccounter arg1_me9bb0c5eb470b88a) throws IOException {
         arg1_me9bb0c5eb470b88a.pushDepth();

         try {
            TagType<?> local3_2_me9bb0c5eb470b88a = TagTypes.getType(arg0_me9bb0c5eb470b88a.readByte());
            int local4_3_me9bb0c5eb470b88a = arg0_me9bb0c5eb470b88a.readInt();
            local3_2_me9bb0c5eb470b88a.skip(arg0_me9bb0c5eb470b88a, local4_3_me9bb0c5eb470b88a, arg1_me9bb0c5eb470b88a);
         } finally {
            arg1_me9bb0c5eb470b88a.popDepth();
         }
      }

      @Override
      public String getName() {
         return "LIST";
      }

      private static StreamTagVisitor.ValueResult parseList(
         DataInput arg0_m6b3830edac795f11, StreamTagVisitor arg1_m6b3830edac795f11, NbtAccounter arg2_m6b3830edac795f11
      ) throws IOException {
         arg2_m6b3830edac795f11.accountBytes(37L);
         TagType<?> local3_1_m6b3830edac795f11 = TagTypes.getType(arg0_m6b3830edac795f11.readByte());
         int local4_2_m6b3830edac795f11 = arg0_m6b3830edac795f11.readInt();
         switch (arg1_m6b3830edac795f11.visitList(local3_1_m6b3830edac795f11, local4_2_m6b3830edac795f11)) {
            case HALT:
               return StreamTagVisitor.ValueResult.HALT;
            case BREAK:
               local3_1_m6b3830edac795f11.skip(arg0_m6b3830edac795f11, local4_2_m6b3830edac795f11, arg2_m6b3830edac795f11);
               return arg1_m6b3830edac795f11.visitContainerEnd();
            default:
               arg2_m6b3830edac795f11.accountBytes(4L, local4_2_m6b3830edac795f11);
               int local5_6_m6b3830edac795f11 = 0;

               while (true) {
                  label42: {
                     if (local5_6_m6b3830edac795f11 < local4_2_m6b3830edac795f11) {
                        switch (arg1_m6b3830edac795f11.visitElement(local3_1_m6b3830edac795f11, local5_6_m6b3830edac795f11)) {
                           case HALT:
                              return StreamTagVisitor.ValueResult.HALT;
                           case BREAK:
                              local3_1_m6b3830edac795f11.skip(arg0_m6b3830edac795f11, arg2_m6b3830edac795f11);
                              break;
                           case SKIP:
                              local3_1_m6b3830edac795f11.skip(arg0_m6b3830edac795f11, arg2_m6b3830edac795f11);
                              break label42;
                           default:
                              switch (local3_1_m6b3830edac795f11.parse(arg0_m6b3830edac795f11, arg1_m6b3830edac795f11, arg2_m6b3830edac795f11)) {
                                 case HALT:
                                    return StreamTagVisitor.ValueResult.HALT;
                                 case BREAK:
                                    break;
                                 default:
                                    break label42;
                              }
                        }
                     }

                     int local6_15_m6b3830edac795f11 = local4_2_m6b3830edac795f11 - 1 - local5_6_m6b3830edac795f11;
                     if (local6_15_m6b3830edac795f11 > 0) {
                        local3_1_m6b3830edac795f11.skip(arg0_m6b3830edac795f11, local6_15_m6b3830edac795f11, arg2_m6b3830edac795f11);
                     }

                     return arg1_m6b3830edac795f11.visitContainerEnd();
                  }

                  local5_6_m6b3830edac795f11++;
               }
         }
      }

      @Override
      public String getPrettyName() {
         return "TAG_List";
      }

      public ListTag load(DataInput arg0_m96df12134f6971e2, NbtAccounter arg1_m96df12134f6971e2) throws IOException {
         arg1_m96df12134f6971e2.pushDepth();

         ListTag local3_2_m96df12134f6971e2;
         try {
            local3_2_m96df12134f6971e2 = loadList(arg0_m96df12134f6971e2, arg1_m96df12134f6971e2);
         } finally {
            arg1_m96df12134f6971e2.popDepth();
         }

         return local3_2_m96df12134f6971e2;
      }

      @Override
      public StreamTagVisitor.ValueResult parse(DataInput arg0_m31bbd8bc80c3931c, StreamTagVisitor arg1_m31bbd8bc80c3931c, NbtAccounter arg2_m31bbd8bc80c3931c) throws IOException {
         arg2_m31bbd8bc80c3931c.pushDepth();

         StreamTagVisitor.ValueResult local4_2_m31bbd8bc80c3931c;
         try {
            local4_2_m31bbd8bc80c3931c = parseList(arg0_m31bbd8bc80c3931c, arg1_m31bbd8bc80c3931c, arg2_m31bbd8bc80c3931c);
         } finally {
            arg2_m31bbd8bc80c3931c.popDepth();
         }

         return local4_2_m31bbd8bc80c3931c;
      }

      private static ListTag loadList(DataInput arg0_m1c68ec2a60f3ec75, NbtAccounter arg1_m1c68ec2a60f3ec75) throws IOException {
         arg1_m1c68ec2a60f3ec75.accountBytes(37L);
         byte local2_1_m1c68ec2a60f3ec75 = arg0_m1c68ec2a60f3ec75.readByte();
         int local3_2_m1c68ec2a60f3ec75 = arg0_m1c68ec2a60f3ec75.readInt();
         if (local2_1_m1c68ec2a60f3ec75 == 0 && local3_2_m1c68ec2a60f3ec75 > 0) {
            throw new net.minecraft.nbt.NbtFormatException("Missing type on ListTag");
         }

         arg1_m1c68ec2a60f3ec75.accountBytes(4L, local3_2_m1c68ec2a60f3ec75);
         TagType<?> local4_4_m1c68ec2a60f3ec75 = TagTypes.getType(local2_1_m1c68ec2a60f3ec75);
         List<Tag> local5_5_m1c68ec2a60f3ec75 = Lists.newArrayListWithCapacity(local3_2_m1c68ec2a60f3ec75);

         for (int local6_6_m1c68ec2a60f3ec75 = 0; local6_6_m1c68ec2a60f3ec75 < local3_2_m1c68ec2a60f3ec75; local6_6_m1c68ec2a60f3ec75++) {
            local5_5_m1c68ec2a60f3ec75.add(local4_4_m1c68ec2a60f3ec75.load(arg0_m1c68ec2a60f3ec75, arg1_m1c68ec2a60f3ec75));
         }

         return new ListTag(local5_5_m1c68ec2a60f3ec75, local2_1_m1c68ec2a60f3ec75);
      }
   };
   private final List<Tag> list;
   private byte type;

   public int getInt(int arg0_mbe36f7130c8a93d7) {
      if (arg0_mbe36f7130c8a93d7 >= 0 && arg0_mbe36f7130c8a93d7 < this.list.size()) {
         Tag local2_1_mbe36f7130c8a93d7 = this.list.get(arg0_mbe36f7130c8a93d7);
         if (local2_1_mbe36f7130c8a93d7.getId() == 3) {
            return ((IntTag)local2_1_mbe36f7130c8a93d7).getAsInt();
         }
      }

      return 0;
   }

   public short getShort(int arg0_m492097807ff8cb13) {
      if (arg0_m492097807ff8cb13 >= 0 && arg0_m492097807ff8cb13 < this.list.size()) {
         Tag local2_1_m492097807ff8cb13 = this.list.get(arg0_m492097807ff8cb13);
         if (local2_1_m492097807ff8cb13.getId() == 2) {
            return ((ShortTag)local2_1_m492097807ff8cb13).getAsShort();
         }
      }

      return 0;
   }

   public String getString(int arg0_m03d7ede1e924e429) {
      if (arg0_m03d7ede1e924e429 >= 0 && arg0_m03d7ede1e924e429 < this.list.size()) {
         Tag local2_1_m03d7ede1e924e429 = this.list.get(arg0_m03d7ede1e924e429);
         return local2_1_m03d7ede1e924e429.getId() == 8 ? local2_1_m03d7ede1e924e429.getAsString() : local2_1_m03d7ede1e924e429.toString();
      } else {
         return "";
      }
   }

   @Override
   public String toString() {
      return this.getAsString();
   }

   @Override
   public boolean equals(Object arg0_mfa60b3764a42c769) {
      return this == arg0_mfa60b3764a42c769
         ? true
         : arg0_mfa60b3764a42c769 instanceof ListTag && Objects.equals(this.list, ((ListTag)arg0_mfa60b3764a42c769).list);
   }

   @Override
   public void write(DataOutput arg0_mb45e6ece65c3593e) throws IOException {
      if (this.list.isEmpty()) {
         this.type = 0;
      } else {
         this.type = this.list.get(0).getId();
      }

      arg0_mb45e6ece65c3593e.writeByte(this.type);
      arg0_mb45e6ece65c3593e.writeInt(this.list.size());

      for (Tag local3_4_mb45e6ece65c3593e : this.list) {
         local3_4_mb45e6ece65c3593e.write(arg0_mb45e6ece65c3593e);
      }
   }

   @Override
   public StreamTagVisitor.ValueResult accept(StreamTagVisitor arg0_m6d53ccb4a21c7650) {
      switch (arg0_m6d53ccb4a21c7650.visitList(TagTypes.getType(this.type), this.list.size())) {
         case HALT:
            return StreamTagVisitor.ValueResult.HALT;
         case BREAK:
            return arg0_m6d53ccb4a21c7650.visitContainerEnd();
         default:
            int local2_4_m6d53ccb4a21c7650 = 0;

            while (local2_4_m6d53ccb4a21c7650 < this.list.size()) {
               Tag local3_5_m6d53ccb4a21c7650 = this.list.get(local2_4_m6d53ccb4a21c7650);
               switch (arg0_m6d53ccb4a21c7650.visitElement(local3_5_m6d53ccb4a21c7650.getType(), local2_4_m6d53ccb4a21c7650)) {
                  case HALT:
                     return StreamTagVisitor.ValueResult.HALT;
                  case BREAK:
                     return arg0_m6d53ccb4a21c7650.visitContainerEnd();
                  default:
                     switch (local3_5_m6d53ccb4a21c7650.accept(arg0_m6d53ccb4a21c7650)) {
                        case HALT:
                           return StreamTagVisitor.ValueResult.HALT;
                        case BREAK:
                           return arg0_m6d53ccb4a21c7650.visitContainerEnd();
                     }
                  case SKIP:
                     local2_4_m6d53ccb4a21c7650++;
               }
            }

            return arg0_m6d53ccb4a21c7650.visitContainerEnd();
      }
   }

   public ListTag() {
      this(Lists.newArrayList(), (byte)0);
   }

   public Tag get(int arg0_m7a4a86694e9596af) {
      return this.list.get(arg0_m7a4a86694e9596af);
   }

   @Override
   public boolean isEmpty() {
      return this.list.isEmpty();
   }

   private boolean updateType(Tag arg0_m6e4e4c6ad20c9336) {
      if (arg0_m6e4e4c6ad20c9336.getId() == 0) {
         return false;
      } else if (this.type == 0) {
         this.type = arg0_m6e4e4c6ad20c9336.getId();
         return true;
      } else {
         return this.type == arg0_m6e4e4c6ad20c9336.getId();
      }
   }

   public float getFloat(int arg0_m6edbf41ef53de10b) {
      if (arg0_m6edbf41ef53de10b >= 0 && arg0_m6edbf41ef53de10b < this.list.size()) {
         Tag local2_1_m6edbf41ef53de10b = this.list.get(arg0_m6edbf41ef53de10b);
         if (local2_1_m6edbf41ef53de10b.getId() == 5) {
            return ((FloatTag)local2_1_m6edbf41ef53de10b).getAsFloat();
         }
      }

      return 0.0F;
   }

   @Override
   public int sizeInBytes() {
      int local1_1_m9dc5fd84c9329c4b = 37;
      local1_1_m9dc5fd84c9329c4b += 4 * this.list.size();

      for (Tag local3_3_m9dc5fd84c9329c4b : this.list) {
         local1_1_m9dc5fd84c9329c4b += local3_3_m9dc5fd84c9329c4b.sizeInBytes();
      }

      return local1_1_m9dc5fd84c9329c4b;
   }

   @Override
   public TagType<ListTag> getType() {
      return TYPE;
   }

   public long[] getLongArray(int arg0_m1bbbfadd921d4d92) {
      if (arg0_m1bbbfadd921d4d92 >= 0 && arg0_m1bbbfadd921d4d92 < this.list.size()) {
         Tag local2_1_m1bbbfadd921d4d92 = this.list.get(arg0_m1bbbfadd921d4d92);
         if (local2_1_m1bbbfadd921d4d92.getId() == 12) {
            return ((LongArrayTag)local2_1_m1bbbfadd921d4d92).getAsLongArray();
         }
      }

      return new long[0];
   }

   @Override
   public byte getElementType() {
      return this.type;
   }

   @Override
   public void accept(TagVisitor arg0_mdfb6558b105b84af) {
      arg0_mdfb6558b105b84af.visitList(this);
   }

   @Override
   public Tag remove(int arg0_m31263c78eb70e34e) {
      Tag local2_1_m31263c78eb70e34e = this.list.remove(arg0_m31263c78eb70e34e);
      this.updateTypeAfterRemove();
      return local2_1_m31263c78eb70e34e;
   }

   @Override
   public boolean setTag(int arg0_mcbc1ce713bbda532, Tag arg1_mcbc1ce713bbda532) {
      if (this.updateType(arg1_mcbc1ce713bbda532)) {
         this.list.set(arg0_mcbc1ce713bbda532, arg1_mcbc1ce713bbda532);
         return true;
      } else {
         return false;
      }
   }

   public CompoundTag getCompound(int arg0_m4a4298fe027c328a) {
      if (arg0_m4a4298fe027c328a >= 0 && arg0_m4a4298fe027c328a < this.list.size()) {
         Tag local2_1_m4a4298fe027c328a = this.list.get(arg0_m4a4298fe027c328a);
         if (local2_1_m4a4298fe027c328a.getId() == 10) {
            return (CompoundTag)local2_1_m4a4298fe027c328a;
         }
      }

      return new CompoundTag();
   }

   @Override
   public int hashCode() {
      return this.list.hashCode();
   }

   public double getDouble(int arg0_ma83991ebb362c27b) {
      if (arg0_ma83991ebb362c27b >= 0 && arg0_ma83991ebb362c27b < this.list.size()) {
         Tag local2_1_ma83991ebb362c27b = this.list.get(arg0_ma83991ebb362c27b);
         if (local2_1_ma83991ebb362c27b.getId() == 6) {
            return ((DoubleTag)local2_1_ma83991ebb362c27b).getAsDouble();
         }
      }

      return 0.0;
   }

   @Override
   public void add(int arg0_m489d2d40adb17456, Tag arg1_m489d2d40adb17456) {
      if (!this.addTag(arg0_m489d2d40adb17456, arg1_m489d2d40adb17456)) {
         throw new UnsupportedOperationException(
            String.format(Locale.ROOT, "Trying to add tag of type %d to list of %d", arg1_m489d2d40adb17456.getId(), this.type)
         );
      }
   }

   @Override
   public int size() {
      return this.list.size();
   }

   public ListTag getList(int arg0_m92171511aea20027) {
      if (arg0_m92171511aea20027 >= 0 && arg0_m92171511aea20027 < this.list.size()) {
         Tag local2_1_m92171511aea20027 = this.list.get(arg0_m92171511aea20027);
         if (local2_1_m92171511aea20027.getId() == 9) {
            return (ListTag)local2_1_m92171511aea20027;
         }
      }

      return new ListTag();
   }

   public int[] getIntArray(int arg0_m56919d580cb67dcd) {
      if (arg0_m56919d580cb67dcd >= 0 && arg0_m56919d580cb67dcd < this.list.size()) {
         Tag local2_1_m56919d580cb67dcd = this.list.get(arg0_m56919d580cb67dcd);
         if (local2_1_m56919d580cb67dcd.getId() == 11) {
            return ((IntArrayTag)local2_1_m56919d580cb67dcd).getAsIntArray();
         }
      }

      return new int[0];
   }

   @Override
   public byte getId() {
      return 9;
   }

   public ListTag copy() {
      Iterable<Tag> local1_3_mdb58aa9c766dcdd5 = TagTypes.getType(this.type).isValue() ? this.list : Iterables.transform(this.list, Tag::copy);
      List<Tag> local2_4_mdb58aa9c766dcdd5 = Lists.newArrayList(local1_3_mdb58aa9c766dcdd5);
      return new ListTag(local2_4_mdb58aa9c766dcdd5, this.type);
   }

   @Override
   public Tag set(int arg0_m7acf356dbc1d4ae9, Tag arg1_m7acf356dbc1d4ae9) {
      Tag local3_1_m7acf356dbc1d4ae9 = this.get(arg0_m7acf356dbc1d4ae9);
      if (!this.setTag(arg0_m7acf356dbc1d4ae9, arg1_m7acf356dbc1d4ae9)) {
         throw new UnsupportedOperationException(
            String.format(Locale.ROOT, "Trying to add tag of type %d to list of %d", arg1_m7acf356dbc1d4ae9.getId(), this.type)
         );
      } else {
         return local3_1_m7acf356dbc1d4ae9;
      }
   }

   private void updateTypeAfterRemove() {
      if (this.list.isEmpty()) {
         this.type = 0;
      }
   }

   @Override
   public void clear() {
      this.list.clear();
      this.type = 0;
   }

   ListTag(List<Tag> arg0_m310ec48a8e3ba0eb, byte arg1_m310ec48a8e3ba0eb) {
      this.list = arg0_m310ec48a8e3ba0eb;
      this.type = arg1_m310ec48a8e3ba0eb;
   }

   @Override
   public boolean addTag(int arg0_m33a309dd06ad9597, Tag arg1_m33a309dd06ad9597) {
      if (this.updateType(arg1_m33a309dd06ad9597)) {
         this.list.add(arg0_m33a309dd06ad9597, arg1_m33a309dd06ad9597);
         return true;
      } else {
         return false;
      }
   }
}
