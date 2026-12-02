package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;

public interface TagType<T extends Tag> {
   String getPrettyName();

   default void parseRoot(DataInput arg0_mc163fcad75cf38af, StreamTagVisitor arg1_mc163fcad75cf38af, NbtAccounter arg2_mc163fcad75cf38af) throws IOException {
      switch (arg1_mc163fcad75cf38af.visitRootEntry(this)) {
         case CONTINUE:
            this.parse(arg0_mc163fcad75cf38af, arg1_mc163fcad75cf38af, arg2_mc163fcad75cf38af);
         case HALT:
         default:
            break;
         case BREAK:
            this.skip(arg0_mc163fcad75cf38af, arg2_mc163fcad75cf38af);
      }
   }

   default boolean isValue() {
      return false;
   }

   void skip(DataInput var1, int var2, NbtAccounter var3) throws IOException;

   StreamTagVisitor.ValueResult parse(DataInput var1, StreamTagVisitor var2, NbtAccounter var3) throws IOException;

   T load(DataInput var1, NbtAccounter var2) throws IOException;

   static TagType<EndTag> createInvalid(final int arg0_m3cf72ef6d9931612) {
      return new TagType<EndTag>() {
         @Override
         public StreamTagVisitor.ValueResult parse(
            DataInput arg0_m57d1a99df52e828b, StreamTagVisitor arg1_m57d1a99df52e828b, NbtAccounter arg2_m57d1a99df52e828b
         ) throws IOException {
            throw this.createException();
         }

         @Override
         public void skip(DataInput arg0_mda6268c80cdd2fb6, NbtAccounter arg1_mda6268c80cdd2fb6) throws IOException {
            throw this.createException();
         }

         public EndTag load(DataInput arg0_m649bd881d981c2e3, NbtAccounter arg1_m649bd881d981c2e3) throws IOException {
            throw this.createException();
         }

         @Override
         public String getPrettyName() {
            return "UNKNOWN_" + arg0_m3cf72ef6d9931612;
         }

         private IOException createException() {
            return new IOException("Invalid tag id: " + arg0_m3cf72ef6d9931612);
         }

         @Override
         public void skip(DataInput arg0_m410b113bf93a14b8, int arg1_m410b113bf93a14b8, NbtAccounter arg2_m410b113bf93a14b8) throws IOException {
            throw this.createException();
         }

         @Override
         public String getName() {
            return "INVALID[" + arg0_m3cf72ef6d9931612 + "]";
         }
      };
   }

   void skip(DataInput var1, NbtAccounter var2) throws IOException;

   String getName();

   interface StaticSize<T extends Tag> extends TagType<T> {
      @Override
      default void skip(DataInput arg0_mc014700f0ffe0d7d, int arg1_mc014700f0ffe0d7d, NbtAccounter arg2_mc014700f0ffe0d7d) throws IOException {
         arg0_mc014700f0ffe0d7d.skipBytes(this.size() * arg1_mc014700f0ffe0d7d);
      }

      int size();

      @Override
      default void skip(DataInput arg0_mea08d93d73d7cca4, NbtAccounter arg1_mea08d93d73d7cca4) throws IOException {
         arg0_mea08d93d73d7cca4.skipBytes(this.size());
      }
   }

   interface VariableSize<T extends Tag> extends TagType<T> {
      @Override
      default void skip(DataInput arg0_mc9493bfa1f56ba3b, int arg1_mc9493bfa1f56ba3b, NbtAccounter arg2_mc9493bfa1f56ba3b) throws IOException {
         for (int local4_1_mc9493bfa1f56ba3b = 0; local4_1_mc9493bfa1f56ba3b < arg1_mc9493bfa1f56ba3b; local4_1_mc9493bfa1f56ba3b++) {
            this.skip(arg0_mc9493bfa1f56ba3b, arg2_mc9493bfa1f56ba3b);
         }
      }
   }
}
