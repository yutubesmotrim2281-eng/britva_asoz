package net.minecraft.server.commands.data;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class DataCommands {
   private static final SimpleCommandExceptionType ERROR_MERGE_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.data.merge.failed"));
   private static final DynamicCommandExceptionType ERROR_GET_NOT_NUMBER = new DynamicCommandExceptionType(
      arg0_m14a135c3b0716f64 -> Component.translatableEscape("commands.data.get.invalid", arg0_m14a135c3b0716f64)
   );
   private static final DynamicCommandExceptionType ERROR_GET_NON_EXISTENT = new DynamicCommandExceptionType(
      arg0_mb632e3e1f75f11e6 -> Component.translatableEscape("commands.data.get.unknown", arg0_mb632e3e1f75f11e6)
   );
   private static final SimpleCommandExceptionType ERROR_MULTIPLE_TAGS = new SimpleCommandExceptionType(Component.translatable("commands.data.get.multiple"));
   private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT = new DynamicCommandExceptionType(
      arg0_m51e478bb64a8783b -> Component.translatableEscape("commands.data.modify.expected_object", arg0_m51e478bb64a8783b)
   );
   private static final DynamicCommandExceptionType ERROR_EXPECTED_VALUE = new DynamicCommandExceptionType(
      arg0_m039dcce10169c746 -> Component.translatableEscape("commands.data.modify.expected_value", arg0_m039dcce10169c746)
   );
   private static final Dynamic2CommandExceptionType ERROR_INVALID_SUBSTRING = new Dynamic2CommandExceptionType(
      (arg0_mc5869de20f2b7146, arg1_mc5869de20f2b7146) -> Component.translatableEscape(
         "commands.data.modify.invalid_substring", arg0_mc5869de20f2b7146, arg1_mc5869de20f2b7146
      )
   );
   public static final List<Function<String, DataCommands.DataProvider>> ALL_PROVIDERS = ImmutableList.of(
      EntityDataAccessor.PROVIDER, BlockDataAccessor.PROVIDER, StorageDataAccessor.PROVIDER
   );
   public static final List<DataCommands.DataProvider> TARGET_PROVIDERS = ALL_PROVIDERS.stream()
      .map(arg0_mce55f92971765cf9 -> arg0_mce55f92971765cf9.apply("target"))
      .collect(ImmutableList.toImmutableList());
   public static final List<DataCommands.DataProvider> SOURCE_PROVIDERS = ALL_PROVIDERS.stream()
      .map(arg0_m0f6ce6de4fa7ea39 -> arg0_m0f6ce6de4fa7ea39.apply("source"))
      .collect(ImmutableList.toImmutableList());

   private static List<Tag> stringifyTagList(List<Tag> arg0_mf1051930014cebe8, DataCommands.StringProcessor arg1_mf1051930014cebe8) throws CommandSyntaxException {
      List<Tag> local2_1_mf1051930014cebe8 = new ArrayList<>(arg0_mf1051930014cebe8.size());

      for (Tag local4_3_mf1051930014cebe8 : arg0_mf1051930014cebe8) {
         String local5_4_mf1051930014cebe8 = getAsText(local4_3_mf1051930014cebe8);
         local2_1_mf1051930014cebe8.add(StringTag.valueOf(arg1_mf1051930014cebe8.process(local5_4_mf1051930014cebe8)));
      }

      return local2_1_mf1051930014cebe8;
   }

   private static List<Tag> resolveSourcePath(CommandContext<CommandSourceStack> arg0_m70e7d45ae0cf6b84, DataCommands.DataProvider arg1_m70e7d45ae0cf6b84) throws CommandSyntaxException {
      DataAccessor local2_1_m70e7d45ae0cf6b84 = arg1_m70e7d45ae0cf6b84.access(arg0_m70e7d45ae0cf6b84);
      NbtPathArgument.NbtPath local3_2_m70e7d45ae0cf6b84 = NbtPathArgument.getPath(arg0_m70e7d45ae0cf6b84, "sourcePath");
      return local3_2_m70e7d45ae0cf6b84.get(local2_1_m70e7d45ae0cf6b84.getData());
   }

   private static ArgumentBuilder<CommandSourceStack, ?> decorateModification(
      BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataCommands.DataManipulatorDecorator> arg0_mdb2d67b02bd0051b
   ) {
      LiteralArgumentBuilder<CommandSourceStack> local1_1_mdb2d67b02bd0051b = Commands.literal("modify");

      for (DataCommands.DataProvider local3_3_mdb2d67b02bd0051b : TARGET_PROVIDERS) {
         local3_3_mdb2d67b02bd0051b.wrap(
            local1_1_mdb2d67b02bd0051b,
            arg2_m5c3682cec59e16bb -> {
               ArgumentBuilder<CommandSourceStack, ?> local3_1_m5c3682cec59e16bb = Commands.argument("targetPath", NbtPathArgument.nbtPath());

               for (DataCommands.DataProvider local5_3_m5c3682cec59e16bb : SOURCE_PROVIDERS) {
                  arg0_mdb2d67b02bd0051b.accept(
                     local3_1_m5c3682cec59e16bb,
                     arg2_m5d5517c9a2c93d43 -> local5_3_m5c3682cec59e16bb.wrap(
                        Commands.literal("from"),
                        arg3_m2df3ad3f4b257a79 -> arg3_m2df3ad3f4b257a79.executes(
                              arg3_m908996fb9dede8ff -> manipulateData(
                                 arg3_m908996fb9dede8ff,
                                 local3_3_mdb2d67b02bd0051b,
                                 arg2_m5d5517c9a2c93d43,
                                 getSingletonSource(arg3_m908996fb9dede8ff, local5_3_m5c3682cec59e16bb)
                              )
                           )
                           .then(
                              Commands.argument("sourcePath", NbtPathArgument.nbtPath())
                                 .executes(
                                    arg3_m3be986bfb606a906 -> manipulateData(
                                       arg3_m3be986bfb606a906,
                                       local3_3_mdb2d67b02bd0051b,
                                       arg2_m5d5517c9a2c93d43,
                                       resolveSourcePath(arg3_m3be986bfb606a906, local5_3_m5c3682cec59e16bb)
                                    )
                                 )
                           )
                     )
                  );
                  arg0_mdb2d67b02bd0051b.accept(
                     local3_1_m5c3682cec59e16bb,
                     arg2_me7195e43d46b54f9 -> local5_3_m5c3682cec59e16bb.wrap(
                        Commands.literal("string"),
                        arg3_maae2e870d04e1c0e -> arg3_maae2e870d04e1c0e.executes(
                              arg3_m25f3c60cbc1054db -> manipulateData(
                                 arg3_m25f3c60cbc1054db,
                                 local3_3_mdb2d67b02bd0051b,
                                 arg2_me7195e43d46b54f9,
                                 stringifyTagList(
                                    getSingletonSource(arg3_m25f3c60cbc1054db, local5_3_m5c3682cec59e16bb), arg0_m4d93229092aeb1c1 -> arg0_m4d93229092aeb1c1
                                 )
                              )
                           )
                           .then(
                              Commands.argument("sourcePath", NbtPathArgument.nbtPath())
                                 .executes(
                                    arg3_me3e55ff76e0e960b -> manipulateData(
                                       arg3_me3e55ff76e0e960b,
                                       local3_3_mdb2d67b02bd0051b,
                                       arg2_me7195e43d46b54f9,
                                       stringifyTagList(
                                          resolveSourcePath(arg3_me3e55ff76e0e960b, local5_3_m5c3682cec59e16bb),
                                          arg0_m4319632d34c33a80 -> arg0_m4319632d34c33a80
                                       )
                                    )
                                 )
                                 .then(
                                    Commands.argument("start", IntegerArgumentType.integer())
                                       .executes(
                                          arg3_mdffc785c54c59828 -> manipulateData(
                                             arg3_mdffc785c54c59828,
                                             local3_3_mdb2d67b02bd0051b,
                                             arg2_me7195e43d46b54f9,
                                             stringifyTagList(
                                                resolveSourcePath(arg3_mdffc785c54c59828, local5_3_m5c3682cec59e16bb),
                                                arg1_m0dd21963074f8b46 -> substring(
                                                   arg1_m0dd21963074f8b46, IntegerArgumentType.getInteger(arg3_mdffc785c54c59828, "start")
                                                )
                                             )
                                          )
                                       )
                                       .then(
                                          Commands.argument("end", IntegerArgumentType.integer())
                                             .executes(
                                                arg3_mb4705f386d7a0630 -> manipulateData(
                                                   arg3_mb4705f386d7a0630,
                                                   local3_3_mdb2d67b02bd0051b,
                                                   arg2_me7195e43d46b54f9,
                                                   stringifyTagList(
                                                      resolveSourcePath(arg3_mb4705f386d7a0630, local5_3_m5c3682cec59e16bb),
                                                      arg1_m6c795f8ddbae3af0 -> substring(
                                                         arg1_m6c795f8ddbae3af0,
                                                         IntegerArgumentType.getInteger(arg3_mb4705f386d7a0630, "start"),
                                                         IntegerArgumentType.getInteger(arg3_mb4705f386d7a0630, "end")
                                                      )
                                                   )
                                                )
                                             )
                                       )
                                 )
                           )
                     )
                  );
               }

               arg0_mdb2d67b02bd0051b.accept(
                  local3_1_m5c3682cec59e16bb,
                  arg1_m5b043e4fb93e478a -> Commands.literal("value")
                     .then(Commands.argument("value", NbtTagArgument.nbtTag()).executes(arg2_m2212696e8a12e70d -> {
                        List<Tag> local3_1_m2212696e8a12e70d = Collections.singletonList(NbtTagArgument.getNbtTag(arg2_m2212696e8a12e70d, "value"));
                        return manipulateData(arg2_m2212696e8a12e70d, local3_3_mdb2d67b02bd0051b, arg1_m5b043e4fb93e478a, local3_1_m2212696e8a12e70d);
                     }))
               );
               return arg2_m5c3682cec59e16bb.then(local3_1_m5c3682cec59e16bb);
            }
         );
      }

      return local1_1_mdb2d67b02bd0051b;
   }

   private static int getOffset(int arg0_m07291039c913ba6c, int arg1_m07291039c913ba6c) {
      return arg0_m07291039c913ba6c >= 0 ? arg0_m07291039c913ba6c : arg1_m07291039c913ba6c + arg0_m07291039c913ba6c;
   }

   private static int mergeData(CommandSourceStack arg0_m4b91257b5f104b48, DataAccessor arg1_m4b91257b5f104b48, CompoundTag arg2_m4b91257b5f104b48) throws CommandSyntaxException {
      CompoundTag local3_1_m4b91257b5f104b48 = arg1_m4b91257b5f104b48.getData();
      if (NbtPathArgument.NbtPath.isTooDeep(arg2_m4b91257b5f104b48, 0)) {
         throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
      }

      CompoundTag local4_3_m4b91257b5f104b48 = local3_1_m4b91257b5f104b48.copy().merge(arg2_m4b91257b5f104b48);
      if (local3_1_m4b91257b5f104b48.equals(local4_3_m4b91257b5f104b48)) {
         throw ERROR_MERGE_UNCHANGED.create();
      }

      arg1_m4b91257b5f104b48.setData(local4_3_m4b91257b5f104b48);
      arg0_m4b91257b5f104b48.sendSuccess(() -> arg1_m4b91257b5f104b48.getModifiedSuccess(), true);
      return 1;
   }

   private static List<Tag> getSingletonSource(CommandContext<CommandSourceStack> arg0_mdbdeba5ed659e349, DataCommands.DataProvider arg1_mdbdeba5ed659e349) throws CommandSyntaxException {
      DataAccessor local2_1_mdbdeba5ed659e349 = arg1_mdbdeba5ed659e349.access(arg0_mdbdeba5ed659e349);
      return Collections.singletonList(local2_1_mdbdeba5ed659e349.getData());
   }

   private static int manipulateData(
      CommandContext<CommandSourceStack> arg0_mf1b32b8cc22aa05e,
      DataCommands.DataProvider arg1_mf1b32b8cc22aa05e,
      DataCommands.DataManipulator arg2_mf1b32b8cc22aa05e,
      List<Tag> arg3_mf1b32b8cc22aa05e
   ) throws CommandSyntaxException {
      DataAccessor local4_1_mf1b32b8cc22aa05e = arg1_mf1b32b8cc22aa05e.access(arg0_mf1b32b8cc22aa05e);
      NbtPathArgument.NbtPath local5_2_mf1b32b8cc22aa05e = NbtPathArgument.getPath(arg0_mf1b32b8cc22aa05e, "targetPath");
      CompoundTag local6_3_mf1b32b8cc22aa05e = local4_1_mf1b32b8cc22aa05e.getData();
      int local7_4_mf1b32b8cc22aa05e = arg2_mf1b32b8cc22aa05e.modify(
         arg0_mf1b32b8cc22aa05e, local6_3_mf1b32b8cc22aa05e, local5_2_mf1b32b8cc22aa05e, arg3_mf1b32b8cc22aa05e
      );
      if (local7_4_mf1b32b8cc22aa05e == 0) {
         throw ERROR_MERGE_UNCHANGED.create();
      }

      local4_1_mf1b32b8cc22aa05e.setData(local6_3_mf1b32b8cc22aa05e);
      arg0_mf1b32b8cc22aa05e.getSource().sendSuccess(() -> local4_1_mf1b32b8cc22aa05e.getModifiedSuccess(), true);
      return local7_4_mf1b32b8cc22aa05e;
   }

   private static int getNumeric(
      CommandSourceStack arg0_m05f4766fef7379aa,
      DataAccessor arg1_m05f4766fef7379aa,
      NbtPathArgument.NbtPath arg2_m05f4766fef7379aa,
      double arg3_m05f4766fef7379aa
   ) throws CommandSyntaxException {
      Tag local5_1_m05f4766fef7379aa = getSingleTag(arg2_m05f4766fef7379aa, arg1_m05f4766fef7379aa);
      if (!(local5_1_m05f4766fef7379aa instanceof NumericTag)) {
         throw ERROR_GET_NOT_NUMBER.create(arg2_m05f4766fef7379aa.toString());
      }

      int local6_3_m05f4766fef7379aa = Mth.floor(((NumericTag)local5_1_m05f4766fef7379aa).getAsDouble() * arg3_m05f4766fef7379aa);
      arg0_m05f4766fef7379aa.sendSuccess(
         () -> arg1_m05f4766fef7379aa.getPrintSuccess(arg2_m05f4766fef7379aa, arg3_m05f4766fef7379aa, local6_3_m05f4766fef7379aa), false
      );
      return local6_3_m05f4766fef7379aa;
   }

   private static String substring(String arg0_m122a40b40131b4eb, int arg1_m122a40b40131b4eb, int arg2_m122a40b40131b4eb) throws CommandSyntaxException {
      int local3_1_m122a40b40131b4eb = arg0_m122a40b40131b4eb.length();
      int local4_2_m122a40b40131b4eb = getOffset(arg1_m122a40b40131b4eb, local3_1_m122a40b40131b4eb);
      int local5_3_m122a40b40131b4eb = getOffset(arg2_m122a40b40131b4eb, local3_1_m122a40b40131b4eb);
      return validatedSubstring(arg0_m122a40b40131b4eb, local4_2_m122a40b40131b4eb, local5_3_m122a40b40131b4eb);
   }

   public static Tag getSingleTag(NbtPathArgument.NbtPath arg0_m6cf1217953f2313b, DataAccessor arg1_m6cf1217953f2313b) throws CommandSyntaxException {
      Collection<Tag> local2_1_m6cf1217953f2313b = arg0_m6cf1217953f2313b.get(arg1_m6cf1217953f2313b.getData());
      Iterator<Tag> local3_2_m6cf1217953f2313b = local2_1_m6cf1217953f2313b.iterator();
      Tag local4_3_m6cf1217953f2313b = local3_2_m6cf1217953f2313b.next();
      if (local3_2_m6cf1217953f2313b.hasNext()) {
         throw ERROR_MULTIPLE_TAGS.create();
      } else {
         return local4_3_m6cf1217953f2313b;
      }
   }

   private static String getAsText(Tag arg0_m20aa794778a01470) throws CommandSyntaxException {
      if (arg0_m20aa794778a01470.getType().isValue()) {
         return arg0_m20aa794778a01470.getAsString();
      } else {
         throw ERROR_EXPECTED_VALUE.create(arg0_m20aa794778a01470);
      }
   }

   private static int removeData(CommandSourceStack arg0_md69967f4a5a52b7e, DataAccessor arg1_md69967f4a5a52b7e, NbtPathArgument.NbtPath arg2_md69967f4a5a52b7e) throws CommandSyntaxException {
      CompoundTag local3_1_md69967f4a5a52b7e = arg1_md69967f4a5a52b7e.getData();
      int local4_2_md69967f4a5a52b7e = arg2_md69967f4a5a52b7e.remove(local3_1_md69967f4a5a52b7e);
      if (local4_2_md69967f4a5a52b7e == 0) {
         throw ERROR_MERGE_UNCHANGED.create();
      }

      arg1_md69967f4a5a52b7e.setData(local3_1_md69967f4a5a52b7e);
      arg0_md69967f4a5a52b7e.sendSuccess(() -> arg1_md69967f4a5a52b7e.getModifiedSuccess(), true);
      return local4_2_md69967f4a5a52b7e;
   }

   private static String validatedSubstring(String arg0_m384be869a88d3a20, int arg1_m384be869a88d3a20, int arg2_m384be869a88d3a20) throws CommandSyntaxException {
      if (arg1_m384be869a88d3a20 >= 0 && arg2_m384be869a88d3a20 <= arg0_m384be869a88d3a20.length() && arg1_m384be869a88d3a20 <= arg2_m384be869a88d3a20) {
         return arg0_m384be869a88d3a20.substring(arg1_m384be869a88d3a20, arg2_m384be869a88d3a20);
      } else {
         throw ERROR_INVALID_SUBSTRING.create(arg1_m384be869a88d3a20, arg2_m384be869a88d3a20);
      }
   }

   private static int getData(CommandSourceStack arg0_m2a4367652fbccd2e, DataAccessor arg1_m2a4367652fbccd2e, NbtPathArgument.NbtPath arg2_m2a4367652fbccd2e) throws CommandSyntaxException {
      Tag local3_1_m2a4367652fbccd2e = getSingleTag(arg2_m2a4367652fbccd2e, arg1_m2a4367652fbccd2e);
      int local4_2_m2a4367652fbccd2e;
      if (local3_1_m2a4367652fbccd2e instanceof NumericTag) {
         local4_2_m2a4367652fbccd2e = Mth.floor(((NumericTag)local3_1_m2a4367652fbccd2e).getAsDouble());
      } else if (local3_1_m2a4367652fbccd2e instanceof CollectionTag) {
         local4_2_m2a4367652fbccd2e = ((CollectionTag)local3_1_m2a4367652fbccd2e).size();
      } else if (local3_1_m2a4367652fbccd2e instanceof CompoundTag) {
         local4_2_m2a4367652fbccd2e = ((CompoundTag)local3_1_m2a4367652fbccd2e).size();
      } else {
         if (!(local3_1_m2a4367652fbccd2e instanceof StringTag)) {
            throw ERROR_GET_NON_EXISTENT.create(arg2_m2a4367652fbccd2e.toString());
         }

         local4_2_m2a4367652fbccd2e = local3_1_m2a4367652fbccd2e.getAsString().length();
      }

      arg0_m2a4367652fbccd2e.sendSuccess(() -> arg1_m2a4367652fbccd2e.getPrintSuccess(local3_1_m2a4367652fbccd2e), false);
      return local4_2_m2a4367652fbccd2e;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m03c2ebfb0a2569b2) {
      LiteralArgumentBuilder<CommandSourceStack> local1_1_m03c2ebfb0a2569b2 = Commands.literal("data")
         .requires(arg0_md465b408ed5ff760 -> arg0_md465b408ed5ff760.hasPermission(2));

      for (DataCommands.DataProvider local3_3_m03c2ebfb0a2569b2 : TARGET_PROVIDERS) {
         local1_1_m03c2ebfb0a2569b2.then(
               local3_3_m03c2ebfb0a2569b2.wrap(
                  Commands.literal("merge"),
                  arg1_m8fd7cf81d772ddcb -> arg1_m8fd7cf81d772ddcb.then(
                     Commands.argument("nbt", CompoundTagArgument.compoundTag())
                        .executes(
                           arg1_m510c3cea7b02dd9b -> mergeData(
                              arg1_m510c3cea7b02dd9b.getSource(),
                              local3_3_m03c2ebfb0a2569b2.access(arg1_m510c3cea7b02dd9b),
                              CompoundTagArgument.getCompoundTag(arg1_m510c3cea7b02dd9b, "nbt")
                           )
                        )
                  )
               )
            )
            .then(
               local3_3_m03c2ebfb0a2569b2.wrap(
                  Commands.literal("get"),
                  arg1_mfa60f6cbd9ab80d0 -> arg1_mfa60f6cbd9ab80d0.executes(
                        arg1_m619f5b0d6d9e96fa -> getData(arg1_m619f5b0d6d9e96fa.getSource(), local3_3_m03c2ebfb0a2569b2.access(arg1_m619f5b0d6d9e96fa))
                     )
                     .then(
                        Commands.argument("path", NbtPathArgument.nbtPath())
                           .executes(
                              arg1_mc9b294d43d0b8210 -> getData(
                                 arg1_mc9b294d43d0b8210.getSource(),
                                 local3_3_m03c2ebfb0a2569b2.access(arg1_mc9b294d43d0b8210),
                                 NbtPathArgument.getPath(arg1_mc9b294d43d0b8210, "path")
                              )
                           )
                           .then(
                              Commands.argument("scale", DoubleArgumentType.doubleArg())
                                 .executes(
                                    arg1_m551d5eb2cf0bca37 -> getNumeric(
                                       arg1_m551d5eb2cf0bca37.getSource(),
                                       local3_3_m03c2ebfb0a2569b2.access(arg1_m551d5eb2cf0bca37),
                                       NbtPathArgument.getPath(arg1_m551d5eb2cf0bca37, "path"),
                                       DoubleArgumentType.getDouble(arg1_m551d5eb2cf0bca37, "scale")
                                    )
                                 )
                           )
                     )
               )
            )
            .then(
               local3_3_m03c2ebfb0a2569b2.wrap(
                  Commands.literal("remove"),
                  arg1_m9ae4febb83866c23 -> arg1_m9ae4febb83866c23.then(
                     Commands.argument("path", NbtPathArgument.nbtPath())
                        .executes(
                           arg1_m444abdd6159eb018 -> removeData(
                              arg1_m444abdd6159eb018.getSource(),
                              local3_3_m03c2ebfb0a2569b2.access(arg1_m444abdd6159eb018),
                              NbtPathArgument.getPath(arg1_m444abdd6159eb018, "path")
                           )
                        )
                  )
               )
            )
            .then(
               decorateModification(
                  (arg0_m9fb6c9e824d7622c, arg1_m9fb6c9e824d7622c) -> arg0_m9fb6c9e824d7622c.then(
                        Commands.literal("insert")
                           .then(
                              Commands.argument("index", IntegerArgumentType.integer())
                                 .then(
                                    arg1_m9fb6c9e824d7622c.create(
                                       (arg0_mcd48a34ed88cc195, arg1_mcd48a34ed88cc195, arg2_mcd48a34ed88cc195, arg3_mcd48a34ed88cc195) -> arg2_mcd48a34ed88cc195.insert(
                                          IntegerArgumentType.getInteger(arg0_mcd48a34ed88cc195, "index"), arg1_mcd48a34ed88cc195, arg3_mcd48a34ed88cc195
                                       )
                                    )
                                 )
                           )
                     )
                     .then(
                        Commands.literal("prepend")
                           .then(
                              arg1_m9fb6c9e824d7622c.create(
                                 (arg0_m8d5df8f3b920bbd5, arg1_m8d5df8f3b920bbd5, arg2_m8d5df8f3b920bbd5, arg3_m8d5df8f3b920bbd5) -> arg2_m8d5df8f3b920bbd5.insert(
                                    0, arg1_m8d5df8f3b920bbd5, arg3_m8d5df8f3b920bbd5
                                 )
                              )
                           )
                     )
                     .then(
                        Commands.literal("append")
                           .then(
                              arg1_m9fb6c9e824d7622c.create(
                                 (arg0_me779348b24ffc582, arg1_me779348b24ffc582, arg2_me779348b24ffc582, arg3_me779348b24ffc582) -> arg2_me779348b24ffc582.insert(
                                    -1, arg1_me779348b24ffc582, arg3_me779348b24ffc582
                                 )
                              )
                           )
                     )
                     .then(
                        Commands.literal("set")
                           .then(
                              arg1_m9fb6c9e824d7622c.create(
                                 (arg0_meb8f9a1321e36bd9, arg1_meb8f9a1321e36bd9, arg2_meb8f9a1321e36bd9, arg3_meb8f9a1321e36bd9) -> arg2_meb8f9a1321e36bd9.set(
                                    arg1_meb8f9a1321e36bd9, Iterables.getLast(arg3_meb8f9a1321e36bd9)
                                 )
                              )
                           )
                     )
                     .then(
                        Commands.literal("merge")
                           .then(
                              arg1_m9fb6c9e824d7622c.create(
                                 (arg0_m3f014c9339d8b89b, arg1_m3f014c9339d8b89b, arg2_m3f014c9339d8b89b, arg3_m3f014c9339d8b89b) -> {
                                    CompoundTag local4_1_m3f014c9339d8b89b = new CompoundTag();

                                    for (Tag local6_3_m3f014c9339d8b89b : arg3_m3f014c9339d8b89b) {
                                       if (NbtPathArgument.NbtPath.isTooDeep(local6_3_m3f014c9339d8b89b, 0)) {
                                          throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                                       }

                                       if (!(local6_3_m3f014c9339d8b89b instanceof CompoundTag local7_5_m3f014c9339d8b89b)) {
                                          throw ERROR_EXPECTED_OBJECT.create(local6_3_m3f014c9339d8b89b);
                                       }

                                       local4_1_m3f014c9339d8b89b.merge(local7_5_m3f014c9339d8b89b);
                                    }

                                    Collection<Tag> local5_10_m3f014c9339d8b89b = arg2_m3f014c9339d8b89b.getOrCreate(arg1_m3f014c9339d8b89b, CompoundTag::new);
                                    int local6_11_m3f014c9339d8b89b = 0;

                                    for (Tag local8_13_m3f014c9339d8b89b : local5_10_m3f014c9339d8b89b) {
                                       if (!(local8_13_m3f014c9339d8b89b instanceof CompoundTag local9_14_m3f014c9339d8b89b)) {
                                          throw ERROR_EXPECTED_OBJECT.create(local8_13_m3f014c9339d8b89b);
                                       }

                                       CompoundTag local10_17_m3f014c9339d8b89b = local9_14_m3f014c9339d8b89b.copy();
                                       local9_14_m3f014c9339d8b89b.merge(local4_1_m3f014c9339d8b89b);
                                       local6_11_m3f014c9339d8b89b += local10_17_m3f014c9339d8b89b.equals(local9_14_m3f014c9339d8b89b) ? 0 : 1;
                                    }

                                    return local6_11_m3f014c9339d8b89b;
                                 }
                              )
                           )
                     )
               )
            );
      }

      arg0_m03c2ebfb0a2569b2.register(local1_1_m03c2ebfb0a2569b2);
   }

   private static String substring(String arg0_m6014bcd6f2b04975, int arg1_m6014bcd6f2b04975) throws CommandSyntaxException {
      int local2_1_m6014bcd6f2b04975 = arg0_m6014bcd6f2b04975.length();
      return validatedSubstring(arg0_m6014bcd6f2b04975, getOffset(arg1_m6014bcd6f2b04975, local2_1_m6014bcd6f2b04975), local2_1_m6014bcd6f2b04975);
   }

   private static int getData(CommandSourceStack arg0_m2c004ec8010bd392, DataAccessor arg1_m2c004ec8010bd392) throws CommandSyntaxException {
      CompoundTag local2_1_m2c004ec8010bd392 = arg1_m2c004ec8010bd392.getData();
      arg0_m2c004ec8010bd392.sendSuccess(() -> arg1_m2c004ec8010bd392.getPrintSuccess(local2_1_m2c004ec8010bd392), false);
      return 1;
   }

   @FunctionalInterface
   interface DataManipulator {
      int modify(CommandContext<CommandSourceStack> var1, CompoundTag var2, NbtPathArgument.NbtPath var3, List<Tag> var4) throws CommandSyntaxException;
   }

   @FunctionalInterface
   interface DataManipulatorDecorator {
      ArgumentBuilder<CommandSourceStack, ?> create(DataCommands.DataManipulator var1);
   }

   public interface DataProvider {
      DataAccessor access(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;

      ArgumentBuilder<CommandSourceStack, ?> wrap(
         ArgumentBuilder<CommandSourceStack, ?> var1, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> var2
      );
   }

   @FunctionalInterface
   interface StringProcessor {
      String process(String var1) throws CommandSyntaxException;
   }
}
