package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class TagEntry extends LootPoolSingletonContainer {
   public static final MapCodec<TagEntry> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb94e6cef33ae9db4 -> arg0_mb94e6cef33ae9db4.group(
            TagKey.codec(Registries.ITEM).fieldOf("name").forGetter(arg0_m2a640bab1ef81666 -> arg0_m2a640bab1ef81666.tag),
            Codec.BOOL.fieldOf("expand").forGetter(arg0_me5099e152b831df2 -> arg0_me5099e152b831df2.expand)
         )
         .and(singletonFields(arg0_mb94e6cef33ae9db4))
         .apply(arg0_mb94e6cef33ae9db4, TagEntry::new)
   );
   private final TagKey<Item> tag;
   private final boolean expand;

   @Override
   public void createItemStack(Consumer<ItemStack> arg0_m19d4f080b72a43b0, LootContext arg1_m19d4f080b72a43b0) {
      BuiltInRegistries.ITEM
         .getTagOrEmpty(this.tag)
         .forEach(arg1_m957739ff1485534f -> arg0_m19d4f080b72a43b0.accept(new ItemStack((Holder<Item>)arg1_m957739ff1485534f)));
   }

   private TagEntry(
      TagKey<Item> arg0_m5834bd5e7f707f2d,
      boolean arg1_m5834bd5e7f707f2d,
      int arg2_m5834bd5e7f707f2d,
      int arg3_m5834bd5e7f707f2d,
      List<LootItemCondition> arg4_m5834bd5e7f707f2d,
      List<LootItemFunction> arg5_m5834bd5e7f707f2d
   ) {
      super(arg2_m5834bd5e7f707f2d, arg3_m5834bd5e7f707f2d, arg4_m5834bd5e7f707f2d, arg5_m5834bd5e7f707f2d);
      this.tag = arg0_m5834bd5e7f707f2d;
      this.expand = arg1_m5834bd5e7f707f2d;
   }

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.TAG;
   }

   public static LootPoolSingletonContainer.Builder<?> tagContents(TagKey<Item> arg0_mb09fe49e2eb36f6e) {
      return simpleBuilder(
         (arg1_mb9b5dc028f4886e9, arg2_mb9b5dc028f4886e9, arg3_mb9b5dc028f4886e9, arg4_mb9b5dc028f4886e9) -> new TagEntry(
            arg0_mb09fe49e2eb36f6e, false, arg1_mb9b5dc028f4886e9, arg2_mb9b5dc028f4886e9, arg3_mb9b5dc028f4886e9, arg4_mb9b5dc028f4886e9
         )
      );
   }

   @Override
   public boolean expand(LootContext arg0_m621fd6ea28e83268, Consumer<LootPoolEntry> arg1_m621fd6ea28e83268) {
      return this.expand ? this.expandTag(arg0_m621fd6ea28e83268, arg1_m621fd6ea28e83268) : super.expand(arg0_m621fd6ea28e83268, arg1_m621fd6ea28e83268);
   }

   public static LootPoolSingletonContainer.Builder<?> expandTag(TagKey<Item> arg0_mfc3dbb620b8a847a) {
      return simpleBuilder(
         (arg1_m36a37d00ed7e742e, arg2_m36a37d00ed7e742e, arg3_m36a37d00ed7e742e, arg4_m36a37d00ed7e742e) -> new TagEntry(
            arg0_mfc3dbb620b8a847a, true, arg1_m36a37d00ed7e742e, arg2_m36a37d00ed7e742e, arg3_m36a37d00ed7e742e, arg4_m36a37d00ed7e742e
         )
      );
   }

   private boolean expandTag(LootContext arg0_m7c522c9128a2485e, Consumer<LootPoolEntry> arg1_m7c522c9128a2485e) {
      if (!this.canRun(arg0_m7c522c9128a2485e)) {
         return false;
      }

      for (final Holder<Item> local4_3_m7c522c9128a2485e : BuiltInRegistries.ITEM.getTagOrEmpty(this.tag)) {
         arg1_m7c522c9128a2485e.accept(new LootPoolSingletonContainer.EntryBase() {
            @Override
            public void createItemStack(Consumer<ItemStack> var1, LootContext var2) {
               var1.accept(new ItemStack(local4_3_m7c522c9128a2485e));
            }
         });
      }

      return true;
   }
}
