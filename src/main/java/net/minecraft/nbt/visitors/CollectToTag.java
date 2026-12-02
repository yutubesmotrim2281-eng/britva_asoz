package net.minecraft.nbt.visitors;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagType;

public class CollectToTag implements StreamTagVisitor {
   private String lastId = "";
   @Nullable
   private Tag rootTag;
   private final Deque<Consumer<Tag>> consumerStack = new ArrayDeque<>();

   @Override
   public StreamTagVisitor.ValueResult visit(long[] arg0_m973fb18eec2d8b53) {
      this.appendEntry(new LongArrayTag(arg0_m973fb18eec2d8b53));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(String arg0_m2950d362e769f972) {
      this.appendEntry(StringTag.valueOf(arg0_m2950d362e769f972));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(float arg0_m3a93e715672310f7) {
      this.appendEntry(FloatTag.valueOf(arg0_m3a93e715672310f7));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.EntryResult visitEntry(TagType<?> arg0_m5521ce4c1207ee07, String arg1_m5521ce4c1207ee07) {
      this.lastId = arg1_m5521ce4c1207ee07;
      this.enterContainerIfNeeded(arg0_m5521ce4c1207ee07);
      return StreamTagVisitor.EntryResult.ENTER;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(double arg0_mf195652251e6d39a) {
      this.appendEntry(DoubleTag.valueOf(arg0_mf195652251e6d39a));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Nullable
   public Tag getResult() {
      return this.rootTag;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(int[] arg0_m2261045d03b008fa) {
      this.appendEntry(new IntArrayTag(arg0_m2261045d03b008fa));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visitList(TagType<?> arg0_m514bcd025455d1ff, int arg1_m514bcd025455d1ff) {
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.EntryResult visitElement(TagType<?> arg0_m9e40a6cf9daa02bf, int arg1_m9e40a6cf9daa02bf) {
      this.enterContainerIfNeeded(arg0_m9e40a6cf9daa02bf);
      return StreamTagVisitor.EntryResult.ENTER;
   }

   @Override
   public StreamTagVisitor.ValueResult visitRootEntry(TagType<?> arg0_m7758965fb9611204) {
      if (arg0_m7758965fb9611204 == ListTag.TYPE) {
         ListTag local2_1_m7758965fb9611204 = new ListTag();
         this.rootTag = local2_1_m7758965fb9611204;
         this.consumerStack.addLast(local2_1_m7758965fb9611204::add);
      } else if (arg0_m7758965fb9611204 == CompoundTag.TYPE) {
         CompoundTag local2_4_m7758965fb9611204 = new CompoundTag();
         this.rootTag = local2_4_m7758965fb9611204;
         this.consumerStack.addLast(arg1_m0cc7349288ec04fd -> local2_4_m7758965fb9611204.put(this.lastId, arg1_m0cc7349288ec04fd));
      } else {
         this.consumerStack.addLast(arg0_mce220b48328e3272 -> this.rootTag = arg0_mce220b48328e3272);
      }

      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   protected int depth() {
      return this.consumerStack.size();
   }

   @Override
   public StreamTagVisitor.ValueResult visitContainerEnd() {
      this.consumerStack.removeLast();
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   private void appendEntry(Tag arg0_m0fab062b3c98663a) {
      this.consumerStack.getLast().accept(arg0_m0fab062b3c98663a);
   }

   private void enterContainerIfNeeded(TagType<?> arg0_m09885bf90e1d1c6d) {
      if (arg0_m09885bf90e1d1c6d == ListTag.TYPE) {
         ListTag local2_1_m09885bf90e1d1c6d = new ListTag();
         this.appendEntry(local2_1_m09885bf90e1d1c6d);
         this.consumerStack.addLast(local2_1_m09885bf90e1d1c6d::add);
      } else if (arg0_m09885bf90e1d1c6d == CompoundTag.TYPE) {
         CompoundTag local2_4_m09885bf90e1d1c6d = new CompoundTag();
         this.appendEntry(local2_4_m09885bf90e1d1c6d);
         this.consumerStack.addLast(arg1_m1bb44bd731584828 -> local2_4_m09885bf90e1d1c6d.put(this.lastId, arg1_m1bb44bd731584828));
      }
   }

   @Override
   public StreamTagVisitor.EntryResult visitEntry(TagType<?> arg0_m1cca725a5dbe3491) {
      return StreamTagVisitor.EntryResult.ENTER;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(short arg0_m4b7caf8f8a92c520) {
      this.appendEntry(ShortTag.valueOf(arg0_m4b7caf8f8a92c520));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visitEnd() {
      this.appendEntry(EndTag.INSTANCE);
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(long arg0_m7d71297ba5e6c748) {
      this.appendEntry(LongTag.valueOf(arg0_m7d71297ba5e6c748));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(byte[] arg0_m0b1be6398cd924e6) {
      this.appendEntry(new ByteArrayTag(arg0_m0b1be6398cd924e6));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(int arg0_m6fc35dc8282a0de6) {
      this.appendEntry(IntTag.valueOf(arg0_m6fc35dc8282a0de6));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }

   @Override
   public StreamTagVisitor.ValueResult visit(byte arg0_mde64fb14c5968c84) {
      this.appendEntry(ByteTag.valueOf(arg0_mde64fb14c5968c84));
      return StreamTagVisitor.ValueResult.CONTINUE;
   }
}
