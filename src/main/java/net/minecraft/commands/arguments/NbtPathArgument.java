package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class NbtPathArgument implements ArgumentType<NbtPathArgument.NbtPath> {
   private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar", "foo[0]", "[0]", "[]", "{foo=bar}");
   public static final SimpleCommandExceptionType ERROR_INVALID_NODE = new SimpleCommandExceptionType(Component.translatable("arguments.nbtpath.node.invalid"));
   public static final SimpleCommandExceptionType ERROR_DATA_TOO_DEEP = new SimpleCommandExceptionType(Component.translatable("arguments.nbtpath.too_deep"));
   public static final DynamicCommandExceptionType ERROR_NOTHING_FOUND = new DynamicCommandExceptionType(
      arg0_m68e8e3465c9de9ff -> Component.translatableEscape("arguments.nbtpath.nothing_found", arg0_m68e8e3465c9de9ff)
   );
   static final DynamicCommandExceptionType ERROR_EXPECTED_LIST = new DynamicCommandExceptionType(
      arg0_m322a130bc800f360 -> Component.translatableEscape("commands.data.modify.expected_list", arg0_m322a130bc800f360)
   );
   static final DynamicCommandExceptionType ERROR_INVALID_INDEX = new DynamicCommandExceptionType(
      arg0_m434910a9c1b30a98 -> Component.translatableEscape("commands.data.modify.invalid_index", arg0_m434910a9c1b30a98)
   );
   private static final char INDEX_MATCH_START = '[';
   private static final char INDEX_MATCH_END = ']';
   private static final char KEY_MATCH_START = '{';
   private static final char KEY_MATCH_END = '}';
   private static final char QUOTED_KEY_START = '"';
   private static final char SINGLE_QUOTED_KEY_START = '\'';

   private static NbtPathArgument.Node readObjectNode(StringReader arg0_ma825932cc1cffa1c, String arg1_ma825932cc1cffa1c) throws CommandSyntaxException {
      if (arg0_ma825932cc1cffa1c.canRead() && arg0_ma825932cc1cffa1c.peek() == '{') {
         CompoundTag local2_1_ma825932cc1cffa1c = new TagParser(arg0_ma825932cc1cffa1c).readStruct();
         return new NbtPathArgument.MatchObjectNode(arg1_ma825932cc1cffa1c, local2_1_ma825932cc1cffa1c);
      } else {
         return new NbtPathArgument.CompoundChildNode(arg1_ma825932cc1cffa1c);
      }
   }

   public NbtPathArgument.NbtPath parse(StringReader arg0_m26f415b34a28df2c) throws CommandSyntaxException {
      List<NbtPathArgument.Node> local2_1_m26f415b34a28df2c = Lists.newArrayList();
      int local3_2_m26f415b34a28df2c = arg0_m26f415b34a28df2c.getCursor();
      Object2IntMap<NbtPathArgument.Node> local4_3_m26f415b34a28df2c = new Object2IntOpenHashMap<>();
      boolean local5_4_m26f415b34a28df2c = true;

      while (arg0_m26f415b34a28df2c.canRead() && arg0_m26f415b34a28df2c.peek() != ' ') {
         NbtPathArgument.Node local6_5_m26f415b34a28df2c = parseNode(arg0_m26f415b34a28df2c, local5_4_m26f415b34a28df2c);
         local2_1_m26f415b34a28df2c.add(local6_5_m26f415b34a28df2c);
         local4_3_m26f415b34a28df2c.put(local6_5_m26f415b34a28df2c, arg0_m26f415b34a28df2c.getCursor() - local3_2_m26f415b34a28df2c);
         local5_4_m26f415b34a28df2c = false;
         if (arg0_m26f415b34a28df2c.canRead()) {
            char local7_6_m26f415b34a28df2c = arg0_m26f415b34a28df2c.peek();
            if (local7_6_m26f415b34a28df2c != ' ' && local7_6_m26f415b34a28df2c != '[' && local7_6_m26f415b34a28df2c != '{') {
               arg0_m26f415b34a28df2c.expect('.');
            }
         }
      }

      return new NbtPathArgument.NbtPath(
         arg0_m26f415b34a28df2c.getString().substring(local3_2_m26f415b34a28df2c, arg0_m26f415b34a28df2c.getCursor()),
         local2_1_m26f415b34a28df2c.toArray(new NbtPathArgument.Node[0]),
         local4_3_m26f415b34a28df2c
      );
   }

   public static NbtPathArgument nbtPath() {
      return new NbtPathArgument();
   }

   private static NbtPathArgument.Node parseNode(StringReader arg0_m2155457663e21059, boolean arg1_m2155457663e21059) throws CommandSyntaxException {
      return switch (arg0_m2155457663e21059.peek()) {
         case '"', '\'' -> readObjectNode(arg0_m2155457663e21059, arg0_m2155457663e21059.readString());
         case '[' -> {
            arg0_m2155457663e21059.skip();
            int local2_3_m2155457663e21059 = arg0_m2155457663e21059.peek();
            if (local2_3_m2155457663e21059 == 123) {
               CompoundTag local3_4_m2155457663e21059 = new TagParser(arg0_m2155457663e21059).readStruct();
               arg0_m2155457663e21059.expect(']');
               yield new NbtPathArgument.MatchElementNode(local3_4_m2155457663e21059);
            } else if (local2_3_m2155457663e21059 == 93) {
               arg0_m2155457663e21059.skip();
               yield NbtPathArgument.AllElementsNode.INSTANCE;
            } else {
               int local3_7_m2155457663e21059 = arg0_m2155457663e21059.readInt();
               arg0_m2155457663e21059.expect(']');
               yield new NbtPathArgument.IndexedElementNode(local3_7_m2155457663e21059);
            }
         }
         case '{' -> {
            if (!arg1_m2155457663e21059) {
               throw ERROR_INVALID_NODE.createWithContext(arg0_m2155457663e21059);
            }

            CompoundTag local2_10_m2155457663e21059 = new TagParser(arg0_m2155457663e21059).readStruct();
            yield new NbtPathArgument.MatchRootObjectNode(local2_10_m2155457663e21059);
         }
         default -> readObjectNode(arg0_m2155457663e21059, readUnquotedName(arg0_m2155457663e21059));
      };
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   private static String readUnquotedName(StringReader arg0_m6a4e654d41cba0b9) throws CommandSyntaxException {
      int local1_1_m6a4e654d41cba0b9 = arg0_m6a4e654d41cba0b9.getCursor();

      while (arg0_m6a4e654d41cba0b9.canRead() && isAllowedInUnquotedName(arg0_m6a4e654d41cba0b9.peek())) {
         arg0_m6a4e654d41cba0b9.skip();
      }

      if (arg0_m6a4e654d41cba0b9.getCursor() == local1_1_m6a4e654d41cba0b9) {
         throw ERROR_INVALID_NODE.createWithContext(arg0_m6a4e654d41cba0b9);
      } else {
         return arg0_m6a4e654d41cba0b9.getString().substring(local1_1_m6a4e654d41cba0b9, arg0_m6a4e654d41cba0b9.getCursor());
      }
   }

   public static NbtPathArgument.NbtPath getPath(CommandContext<CommandSourceStack> arg0_m3085533b900a3649, String arg1_m3085533b900a3649) {
      return arg0_m3085533b900a3649.getArgument(arg1_m3085533b900a3649, NbtPathArgument.NbtPath.class);
   }

   static Predicate<Tag> createTagPredicate(CompoundTag arg0_mbf0b3b39abf02d20) {
      return arg1_m19c8242c81c6eb43 -> NbtUtils.compareNbt(arg0_mbf0b3b39abf02d20, arg1_m19c8242c81c6eb43, true);
   }

   private static boolean isAllowedInUnquotedName(char arg0_m73a4b028eece6935) {
      return arg0_m73a4b028eece6935 != ' '
         && arg0_m73a4b028eece6935 != '"'
         && arg0_m73a4b028eece6935 != '\''
         && arg0_m73a4b028eece6935 != '['
         && arg0_m73a4b028eece6935 != ']'
         && arg0_m73a4b028eece6935 != '.'
         && arg0_m73a4b028eece6935 != '{'
         && arg0_m73a4b028eece6935 != '}';
   }

   static class AllElementsNode implements NbtPathArgument.Node {
      public static final NbtPathArgument.AllElementsNode INSTANCE = new NbtPathArgument.AllElementsNode();

      private AllElementsNode() {
      }

      @Override
      public void getTag(Tag arg0_mc1eb57da4ebf31fd, List<Tag> arg1_mc1eb57da4ebf31fd) {
         if (arg0_mc1eb57da4ebf31fd instanceof CollectionTag) {
            arg1_mc1eb57da4ebf31fd.addAll((CollectionTag)arg0_mc1eb57da4ebf31fd);
         }
      }

      @Override
      public int removeTag(Tag arg0_mb33264f3b27d4a48) {
         if (arg0_mb33264f3b27d4a48 instanceof CollectionTag<?> local2_1_mb33264f3b27d4a48) {
            int local3_2_mb33264f3b27d4a48 = local2_1_mb33264f3b27d4a48.size();
            if (local3_2_mb33264f3b27d4a48 > 0) {
               local2_1_mb33264f3b27d4a48.clear();
               return local3_2_mb33264f3b27d4a48;
            }
         }

         return 0;
      }

      @Override
      public int setTag(Tag arg0_m45cfc623e31f696d, Supplier<Tag> arg1_m45cfc623e31f696d) {
         if (!(arg0_m45cfc623e31f696d instanceof CollectionTag<?> local3_1_m45cfc623e31f696d)) {
            return 0;
         } else {
            int local4_4_m45cfc623e31f696d = local3_1_m45cfc623e31f696d.size();
            if (local4_4_m45cfc623e31f696d == 0) {
               local3_1_m45cfc623e31f696d.addTag(0, arg1_m45cfc623e31f696d.get());
               return 1;
            }

            Tag local5_6_m45cfc623e31f696d = arg1_m45cfc623e31f696d.get();
            int local6_7_m45cfc623e31f696d = local4_4_m45cfc623e31f696d
               - (int)local3_1_m45cfc623e31f696d.stream().filter(local5_6_m45cfc623e31f696d::equals).count();
            if (local6_7_m45cfc623e31f696d == 0) {
               return 0;
            }

            local3_1_m45cfc623e31f696d.clear();
            if (!local3_1_m45cfc623e31f696d.addTag(0, local5_6_m45cfc623e31f696d)) {
               return 0;
            }

            for (int local7_10_m45cfc623e31f696d = 1; local7_10_m45cfc623e31f696d < local4_4_m45cfc623e31f696d; local7_10_m45cfc623e31f696d++) {
               local3_1_m45cfc623e31f696d.addTag(local7_10_m45cfc623e31f696d, arg1_m45cfc623e31f696d.get());
            }

            return local6_7_m45cfc623e31f696d;
         }
      }

      @Override
      public Tag createPreferredParentTag() {
         return new ListTag();
      }

      @Override
      public void getOrCreateTag(Tag arg0_m70faf3e610b8f1b8, Supplier<Tag> arg1_m70faf3e610b8f1b8, List<Tag> arg2_m70faf3e610b8f1b8) {
         if (arg0_m70faf3e610b8f1b8 instanceof CollectionTag<?> local4_1_m70faf3e610b8f1b8) {
            if (local4_1_m70faf3e610b8f1b8.isEmpty()) {
               Tag local5_2_m70faf3e610b8f1b8 = arg1_m70faf3e610b8f1b8.get();
               if (local4_1_m70faf3e610b8f1b8.addTag(0, local5_2_m70faf3e610b8f1b8)) {
                  arg2_m70faf3e610b8f1b8.add(local5_2_m70faf3e610b8f1b8);
               }
            } else {
               arg2_m70faf3e610b8f1b8.addAll((Collection<? extends Tag>)local4_1_m70faf3e610b8f1b8);
            }
         }
      }
   }

   static class CompoundChildNode implements NbtPathArgument.Node {
      private final String name;

      @Override
      public int setTag(Tag var1, Supplier<Tag> var2) {
         if (var1 instanceof CompoundTag var3) {
            Tag var4 = (Tag)var2.get();
            Tag var5 = var3.put(this.name, var4);
            if (!var4.equals(var5)) {
               return 1;
            }
         }

         return 0;
      }

      @Override
      public void getOrCreateTag(Tag var1, Supplier<Tag> var2, List<Tag> var3) {
         if (var1 instanceof CompoundTag var4) {
            Tag var5;
            if (var4.contains(this.name)) {
               var5 = var4.get(this.name);
            } else {
               var5 = (Tag)var2.get();
               var4.put(this.name, var5);
            }

            var3.add(var5);
         }
      }

      @Override
      public Tag createPreferredParentTag() {
         return new CompoundTag();
      }

      @Override
      public int removeTag(Tag var1) {
         if (var1 instanceof CompoundTag var2 && var2.contains(this.name)) {
            var2.remove(this.name);
            return 1;
         } else {
            return 0;
         }
      }

      public CompoundChildNode(String var1) {
         this.name = var1;
      }

      @Override
      public void getTag(Tag var1, List<Tag> var2) {
         if (var1 instanceof CompoundTag) {
            Tag var3 = ((CompoundTag)var1).get(this.name);
            if (var3 != null) {
               var2.add(var3);
            }
         }
      }
   }

   static class IndexedElementNode implements NbtPathArgument.Node {
      private final int index;

      @Override
      public void getTag(Tag arg0_m9b0067cde231e96c, List<Tag> arg1_m9b0067cde231e96c) {
         if (arg0_m9b0067cde231e96c instanceof CollectionTag<?> local3_1_m9b0067cde231e96c) {
            int local4_2_m9b0067cde231e96c = local3_1_m9b0067cde231e96c.size();
            int local5_5_m9b0067cde231e96c = this.index < 0 ? local4_2_m9b0067cde231e96c + this.index : this.index;
            if (0 <= local5_5_m9b0067cde231e96c && local5_5_m9b0067cde231e96c < local4_2_m9b0067cde231e96c) {
               arg1_m9b0067cde231e96c.add(local3_1_m9b0067cde231e96c.get(local5_5_m9b0067cde231e96c));
            }
         }
      }

      public IndexedElementNode(int arg0_m13b71248090488be) {
         this.index = arg0_m13b71248090488be;
      }

      @Override
      public int removeTag(Tag arg0_m8ac61796ed61ec3d) {
         if (arg0_m8ac61796ed61ec3d instanceof CollectionTag<?> local2_1_m8ac61796ed61ec3d) {
            int local3_2_m8ac61796ed61ec3d = local2_1_m8ac61796ed61ec3d.size();
            int local4_5_m8ac61796ed61ec3d = this.index < 0 ? local3_2_m8ac61796ed61ec3d + this.index : this.index;
            if (0 <= local4_5_m8ac61796ed61ec3d && local4_5_m8ac61796ed61ec3d < local3_2_m8ac61796ed61ec3d) {
               local2_1_m8ac61796ed61ec3d.remove(local4_5_m8ac61796ed61ec3d);
               return 1;
            }
         }

         return 0;
      }

      @Override
      public int setTag(Tag arg0_m20ed57fe1d761588, Supplier<Tag> arg1_m20ed57fe1d761588) {
         if (arg0_m20ed57fe1d761588 instanceof CollectionTag<?> local3_1_m20ed57fe1d761588) {
            int local4_2_m20ed57fe1d761588 = local3_1_m20ed57fe1d761588.size();
            int local5_5_m20ed57fe1d761588 = this.index < 0 ? local4_2_m20ed57fe1d761588 + this.index : this.index;
            if (0 <= local5_5_m20ed57fe1d761588 && local5_5_m20ed57fe1d761588 < local4_2_m20ed57fe1d761588) {
               Tag local6_6_m20ed57fe1d761588 = local3_1_m20ed57fe1d761588.get(local5_5_m20ed57fe1d761588);
               Tag local7_7_m20ed57fe1d761588 = arg1_m20ed57fe1d761588.get();
               if (!local7_7_m20ed57fe1d761588.equals(local6_6_m20ed57fe1d761588)
                  && local3_1_m20ed57fe1d761588.setTag(local5_5_m20ed57fe1d761588, local7_7_m20ed57fe1d761588)) {
                  return 1;
               }
            }
         }

         return 0;
      }

      @Override
      public Tag createPreferredParentTag() {
         return new ListTag();
      }

      @Override
      public void getOrCreateTag(Tag arg0_m71936f7ff7d230ff, Supplier<Tag> arg1_m71936f7ff7d230ff, List<Tag> arg2_m71936f7ff7d230ff) {
         this.getTag(arg0_m71936f7ff7d230ff, arg2_m71936f7ff7d230ff);
      }
   }

   static class MatchElementNode implements NbtPathArgument.Node {
      private final CompoundTag pattern;
      private final Predicate<Tag> predicate;

      public MatchElementNode(CompoundTag arg0_m2f3c62ce0d280698) {
         this.pattern = arg0_m2f3c62ce0d280698;
         this.predicate = NbtPathArgument.createTagPredicate(arg0_m2f3c62ce0d280698);
      }

      @Override
      public int removeTag(Tag arg0_mdfdbc0327d12c149) {
         int local2_1_mdfdbc0327d12c149 = 0;
         if (arg0_mdfdbc0327d12c149 instanceof ListTag local3_2_mdfdbc0327d12c149) {
            for (int local4_3_mdfdbc0327d12c149 = local3_2_mdfdbc0327d12c149.size() - 1; local4_3_mdfdbc0327d12c149 >= 0; local4_3_mdfdbc0327d12c149--) {
               if (this.predicate.test(local3_2_mdfdbc0327d12c149.get(local4_3_mdfdbc0327d12c149))) {
                  local3_2_mdfdbc0327d12c149.remove(local4_3_mdfdbc0327d12c149);
                  local2_1_mdfdbc0327d12c149++;
               }
            }
         }

         return local2_1_mdfdbc0327d12c149;
      }

      @Override
      public void getTag(Tag arg0_m2b6d638223488278, List<Tag> arg1_m2b6d638223488278) {
         if (arg0_m2b6d638223488278 instanceof ListTag local3_1_m2b6d638223488278) {
            local3_1_m2b6d638223488278.stream().filter(this.predicate).forEach(arg1_m2b6d638223488278::add);
         }
      }

      @Override
      public int setTag(Tag arg0_mf27f500c4f8f9da9, Supplier<Tag> arg1_mf27f500c4f8f9da9) {
         int local3_1_mf27f500c4f8f9da9 = 0;
         if (arg0_mf27f500c4f8f9da9 instanceof ListTag local4_2_mf27f500c4f8f9da9) {
            int local5_3_mf27f500c4f8f9da9 = local4_2_mf27f500c4f8f9da9.size();
            if (local5_3_mf27f500c4f8f9da9 == 0) {
               local4_2_mf27f500c4f8f9da9.add(arg1_mf27f500c4f8f9da9.get());
               local3_1_mf27f500c4f8f9da9++;
            } else {
               for (int local6_5_mf27f500c4f8f9da9 = 0; local6_5_mf27f500c4f8f9da9 < local5_3_mf27f500c4f8f9da9; local6_5_mf27f500c4f8f9da9++) {
                  Tag local7_6_mf27f500c4f8f9da9 = local4_2_mf27f500c4f8f9da9.get(local6_5_mf27f500c4f8f9da9);
                  if (this.predicate.test(local7_6_mf27f500c4f8f9da9)) {
                     Tag local8_7_mf27f500c4f8f9da9 = arg1_mf27f500c4f8f9da9.get();
                     if (!local8_7_mf27f500c4f8f9da9.equals(local7_6_mf27f500c4f8f9da9)
                        && local4_2_mf27f500c4f8f9da9.setTag(local6_5_mf27f500c4f8f9da9, local8_7_mf27f500c4f8f9da9)) {
                        local3_1_mf27f500c4f8f9da9++;
                     }
                  }
               }
            }
         }

         return local3_1_mf27f500c4f8f9da9;
      }

      @Override
      public Tag createPreferredParentTag() {
         return new ListTag();
      }

      @Override
      public void getOrCreateTag(Tag arg0_m6052e5c116f30e29, Supplier<Tag> arg1_m6052e5c116f30e29, List<Tag> arg2_m6052e5c116f30e29) {
         MutableBoolean local4_1_m6052e5c116f30e29 = new MutableBoolean();
         if (arg0_m6052e5c116f30e29 instanceof ListTag local5_2_m6052e5c116f30e29) {
            local5_2_m6052e5c116f30e29.stream().filter(this.predicate).forEach(arg2_m72600094dfcdafc4 -> {
               arg2_m6052e5c116f30e29.add(arg2_m72600094dfcdafc4);
               local4_1_m6052e5c116f30e29.setTrue();
            });
            if (local4_1_m6052e5c116f30e29.isFalse()) {
               CompoundTag local6_3_m6052e5c116f30e29 = this.pattern.copy();
               local5_2_m6052e5c116f30e29.add(local6_3_m6052e5c116f30e29);
               arg2_m6052e5c116f30e29.add(local6_3_m6052e5c116f30e29);
            }
         }
      }
   }

   static class MatchObjectNode implements NbtPathArgument.Node {
      private final String name;
      private final CompoundTag pattern;
      private final Predicate<Tag> predicate;

      @Override
      public Tag createPreferredParentTag() {
         return new CompoundTag();
      }

      public MatchObjectNode(String var1, CompoundTag var2) {
         this.name = var1;
         this.pattern = var2;
         this.predicate = NbtPathArgument.createTagPredicate(var2);
      }

      @Override
      public int removeTag(Tag var1) {
         if (var1 instanceof CompoundTag var2) {
            Tag var3 = var2.get(this.name);
            if (this.predicate.test(var3)) {
               var2.remove(this.name);
               return 1;
            }
         }

         return 0;
      }

      @Override
      public void getOrCreateTag(Tag var1, Supplier<Tag> var2, List<Tag> var3) {
         if (var1 instanceof CompoundTag var4) {
            Tag var5 = var4.get(this.name);
            if (var5 == null) {
               CompoundTag var6 = this.pattern.copy();
               var4.put(this.name, var6);
               var3.add(var6);
            } else if (this.predicate.test(var5)) {
               var3.add(var5);
            }
         }
      }

      @Override
      public void getTag(Tag var1, List<Tag> var2) {
         if (var1 instanceof CompoundTag) {
            Tag var3 = ((CompoundTag)var1).get(this.name);
            if (this.predicate.test(var3)) {
               var2.add(var3);
            }
         }
      }

      @Override
      public int setTag(Tag var1, Supplier<Tag> var2) {
         if (var1 instanceof CompoundTag var3) {
            Tag var4 = var3.get(this.name);
            if (this.predicate.test(var4)) {
               Tag var5 = (Tag)var2.get();
               if (!var5.equals(var4)) {
                  var3.put(this.name, var5);
                  return 1;
               }
            }
         }

         return 0;
      }
   }

   static class MatchRootObjectNode implements NbtPathArgument.Node {
      private final Predicate<Tag> predicate;

      @Override
      public void getOrCreateTag(Tag var1, Supplier<Tag> var2, List<Tag> var3) {
         this.getTag(var1, var3);
      }

      public MatchRootObjectNode(CompoundTag var1) {
         this.predicate = NbtPathArgument.createTagPredicate(var1);
      }

      @Override
      public int removeTag(Tag var1) {
         return 0;
      }

      @Override
      public Tag createPreferredParentTag() {
         return new CompoundTag();
      }

      @Override
      public int setTag(Tag var1, Supplier<Tag> var2) {
         return 0;
      }

      @Override
      public void getTag(Tag var1, List<Tag> var2) {
         if (var1 instanceof CompoundTag && this.predicate.test(var1)) {
            var2.add(var1);
         }
      }
   }

   public static class NbtPath {
      private final String original;
      private final Object2IntMap<NbtPathArgument.Node> nodeToOriginalPosition;
      private final NbtPathArgument.Node[] nodes;
      public static final Codec<NbtPathArgument.NbtPath> CODEC = Codec.STRING.comapFlatMap(arg0_ma65e778dd61b98ff -> {
         try {
            NbtPathArgument.NbtPath local1_1_ma65e778dd61b98ff = new NbtPathArgument().parse(new StringReader(arg0_ma65e778dd61b98ff));
            return DataResult.success(local1_1_ma65e778dd61b98ff);
         } catch (CommandSyntaxException local1_4_ma65e778dd61b98ff) {
            return DataResult.error(() -> "Failed to parse path " + arg0_ma65e778dd61b98ff + ": " + local1_4_ma65e778dd61b98ff.getMessage());
         }
      }, NbtPathArgument.NbtPath::asString);

      public NbtPath(String arg0_m0563c98840c807be, NbtPathArgument.Node[] arg1_m0563c98840c807be, Object2IntMap<NbtPathArgument.Node> arg2_m0563c98840c807be) {
         this.original = arg0_m0563c98840c807be;
         this.nodes = arg1_m0563c98840c807be;
         this.nodeToOriginalPosition = arg2_m0563c98840c807be;
      }

      public String asString() {
         return this.original;
      }

      public int insert(int arg0_m50f714557a839185, CompoundTag arg1_m50f714557a839185, List<Tag> arg2_m50f714557a839185) throws CommandSyntaxException {
         List<Tag> local4_1_m50f714557a839185 = new ArrayList<>(arg2_m50f714557a839185.size());

         for (Tag local6_3_m50f714557a839185 : arg2_m50f714557a839185) {
            Tag local7_4_m50f714557a839185 = local6_3_m50f714557a839185.copy();
            local4_1_m50f714557a839185.add(local7_4_m50f714557a839185);
            if (isTooDeep(local7_4_m50f714557a839185, this.estimatePathDepth())) {
               throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
            }
         }

         Collection<Tag> local5_7_m50f714557a839185 = this.getOrCreate(arg1_m50f714557a839185, ListTag::new);
         int local6_8_m50f714557a839185 = 0;
         boolean local7_9_m50f714557a839185 = false;

         for (Tag local9_11_m50f714557a839185 : local5_7_m50f714557a839185) {
            if (!(local9_11_m50f714557a839185 instanceof CollectionTag<?> local10_12_m50f714557a839185)) {
               throw NbtPathArgument.ERROR_EXPECTED_LIST.create(local9_11_m50f714557a839185);
            }

            boolean local11_15_m50f714557a839185 = false;
            int local12_18_m50f714557a839185 = arg0_m50f714557a839185 < 0
               ? local10_12_m50f714557a839185.size() + arg0_m50f714557a839185 + 1
               : arg0_m50f714557a839185;

            for (Tag local14_20_m50f714557a839185 : local4_1_m50f714557a839185) {
               try {
                  if (local10_12_m50f714557a839185.addTag(
                     local12_18_m50f714557a839185, local7_9_m50f714557a839185 ? local14_20_m50f714557a839185.copy() : local14_20_m50f714557a839185
                  )) {
                     local12_18_m50f714557a839185++;
                     local11_15_m50f714557a839185 = true;
                  }
               } catch (IndexOutOfBoundsException local15_25_m50f714557a839185) {
                  throw NbtPathArgument.ERROR_INVALID_INDEX.create(local12_18_m50f714557a839185);
               }
            }

            local7_9_m50f714557a839185 = true;
            local6_8_m50f714557a839185 += local11_15_m50f714557a839185 ? 1 : 0;
         }

         return local6_8_m50f714557a839185;
      }

      private int estimatePathDepth() {
         return this.nodes.length;
      }

      private static int apply(List<Tag> arg0_m2dd7c1a746cf2376, Function<Tag, Integer> arg1_m2dd7c1a746cf2376) {
         return arg0_m2dd7c1a746cf2376.stream()
            .map(arg1_m2dd7c1a746cf2376)
            .reduce(0, (arg0_m8b64214ce7f7df92, arg1_m8b64214ce7f7df92) -> arg0_m8b64214ce7f7df92 + arg1_m8b64214ce7f7df92);
      }

      @Override
      public String toString() {
         return this.original;
      }

      public List<Tag> getOrCreate(Tag arg0_m7c76b9cec69f37bd, Supplier<Tag> arg1_m7c76b9cec69f37bd) throws CommandSyntaxException {
         List<Tag> local3_1_m7c76b9cec69f37bd = this.getOrCreateParents(arg0_m7c76b9cec69f37bd);
         NbtPathArgument.Node local4_2_m7c76b9cec69f37bd = this.nodes[this.nodes.length - 1];
         return local4_2_m7c76b9cec69f37bd.getOrCreate(local3_1_m7c76b9cec69f37bd, arg1_m7c76b9cec69f37bd);
      }

      public static NbtPathArgument.NbtPath of(String arg0_me6e9ec0266d3305a) throws CommandSyntaxException {
         return new NbtPathArgument().parse(new StringReader(arg0_me6e9ec0266d3305a));
      }

      private CommandSyntaxException createNotFoundException(NbtPathArgument.Node arg0_m7d1cc832952f8b9c) {
         int local2_1_m7d1cc832952f8b9c = this.nodeToOriginalPosition.getInt(arg0_m7d1cc832952f8b9c);
         return NbtPathArgument.ERROR_NOTHING_FOUND.create(this.original.substring(0, local2_1_m7d1cc832952f8b9c));
      }

      public List<Tag> get(Tag arg0_m31103fe19f5000a5) throws CommandSyntaxException {
         List<Tag> local2_1_m31103fe19f5000a5 = Collections.singletonList(arg0_m31103fe19f5000a5);

         for (NbtPathArgument.Node local6_3_m31103fe19f5000a5 : this.nodes) {
            local2_1_m31103fe19f5000a5 = local6_3_m31103fe19f5000a5.get(local2_1_m31103fe19f5000a5);
            if (local2_1_m31103fe19f5000a5.isEmpty()) {
               throw this.createNotFoundException(local6_3_m31103fe19f5000a5);
            }
         }

         return local2_1_m31103fe19f5000a5;
      }

      private List<Tag> getOrCreateParents(Tag arg0_md6b44280a1243e22) throws CommandSyntaxException {
         List<Tag> local2_1_md6b44280a1243e22 = Collections.singletonList(arg0_md6b44280a1243e22);

         for (int local3_2_md6b44280a1243e22 = 0; local3_2_md6b44280a1243e22 < this.nodes.length - 1; local3_2_md6b44280a1243e22++) {
            NbtPathArgument.Node local4_3_md6b44280a1243e22 = this.nodes[local3_2_md6b44280a1243e22];
            int local5_4_md6b44280a1243e22 = local3_2_md6b44280a1243e22 + 1;
            local2_1_md6b44280a1243e22 = local4_3_md6b44280a1243e22.getOrCreate(
               local2_1_md6b44280a1243e22, this.nodes[local5_4_md6b44280a1243e22]::createPreferredParentTag
            );
            if (local2_1_md6b44280a1243e22.isEmpty()) {
               throw this.createNotFoundException(local4_3_md6b44280a1243e22);
            }
         }

         return local2_1_md6b44280a1243e22;
      }

      public int countMatching(Tag arg0_m81c2c85cf0e095b5) {
         List<Tag> local2_1_m81c2c85cf0e095b5 = Collections.singletonList(arg0_m81c2c85cf0e095b5);

         for (NbtPathArgument.Node local6_3_m81c2c85cf0e095b5 : this.nodes) {
            local2_1_m81c2c85cf0e095b5 = local6_3_m81c2c85cf0e095b5.get(local2_1_m81c2c85cf0e095b5);
            if (local2_1_m81c2c85cf0e095b5.isEmpty()) {
               return 0;
            }
         }

         return local2_1_m81c2c85cf0e095b5.size();
      }

      public static boolean isTooDeep(Tag arg0_md4cfbda9546da5dd, int arg1_md4cfbda9546da5dd) {
         if (arg1_md4cfbda9546da5dd >= 512) {
            return true;
         }

         if (arg0_md4cfbda9546da5dd instanceof CompoundTag local2_2_md4cfbda9546da5dd) {
            for (String local4_4_md4cfbda9546da5dd : local2_2_md4cfbda9546da5dd.getAllKeys()) {
               Tag local5_5_md4cfbda9546da5dd = local2_2_md4cfbda9546da5dd.get(local4_4_md4cfbda9546da5dd);
               if (local5_5_md4cfbda9546da5dd != null && isTooDeep(local5_5_md4cfbda9546da5dd, arg1_md4cfbda9546da5dd + 1)) {
                  return true;
               }
            }
         } else if (arg0_md4cfbda9546da5dd instanceof ListTag) {
            for (Tag local4_10_md4cfbda9546da5dd : (ListTag)arg0_md4cfbda9546da5dd) {
               if (isTooDeep(local4_10_md4cfbda9546da5dd, arg1_md4cfbda9546da5dd + 1)) {
                  return true;
               }
            }
         }

         return false;
      }

      public int remove(Tag arg0_m4a950c695df95b98) {
         List<Tag> local2_1_m4a950c695df95b98 = Collections.singletonList(arg0_m4a950c695df95b98);

         for (int local3_2_m4a950c695df95b98 = 0; local3_2_m4a950c695df95b98 < this.nodes.length - 1; local3_2_m4a950c695df95b98++) {
            local2_1_m4a950c695df95b98 = this.nodes[local3_2_m4a950c695df95b98].get(local2_1_m4a950c695df95b98);
         }

         NbtPathArgument.Node local3_4_m4a950c695df95b98 = this.nodes[this.nodes.length - 1];
         return apply(local2_1_m4a950c695df95b98, local3_4_m4a950c695df95b98::removeTag);
      }

      public int set(Tag arg0_mbbbf8c508b2bf318, Tag arg1_mbbbf8c508b2bf318) throws CommandSyntaxException {
         if (isTooDeep(arg1_mbbbf8c508b2bf318, this.estimatePathDepth())) {
            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
         }

         Tag local3_2_mbbbf8c508b2bf318 = arg1_mbbbf8c508b2bf318.copy();
         List<Tag> local4_3_mbbbf8c508b2bf318 = this.getOrCreateParents(arg0_mbbbf8c508b2bf318);
         if (local4_3_mbbbf8c508b2bf318.isEmpty()) {
            return 0;
         }

         NbtPathArgument.Node local5_5_mbbbf8c508b2bf318 = this.nodes[this.nodes.length - 1];
         MutableBoolean local6_6_mbbbf8c508b2bf318 = new MutableBoolean(false);
         return apply(local4_3_mbbbf8c508b2bf318, arg3_m55d306f4a155e7c2 -> local5_5_mbbbf8c508b2bf318.setTag(arg3_m55d306f4a155e7c2, () -> {
            if (local6_6_mbbbf8c508b2bf318.isFalse()) {
               local6_6_mbbbf8c508b2bf318.setTrue();
               return local3_2_mbbbf8c508b2bf318;
            } else {
               return local3_2_mbbbf8c508b2bf318.copy();
            }
         }));
      }
   }

   interface Node {
      default List<Tag> collect(List<Tag> var1, BiConsumer<Tag, List<Tag>> var2) {
         ArrayList var3 = Lists.newArrayList();

         for (Tag var5 : var1) {
            var2.accept(var5, var3);
         }

         return var3;
      }

      int setTag(Tag var1, Supplier<Tag> var2);

      Tag createPreferredParentTag();

      void getOrCreateTag(Tag var1, Supplier<Tag> var2, List<Tag> var3);

      int removeTag(Tag var1);

      default List<Tag> get(List<Tag> var1) {
         return this.collect(var1, this::getTag);
      }

      default List<Tag> getOrCreate(List<Tag> var1, Supplier<Tag> var2) {
         return this.collect(var1, (var2x, var3) -> this.getOrCreateTag(var2x, var2, var3));
      }

      void getTag(Tag var1, List<Tag> var2);
   }
}
