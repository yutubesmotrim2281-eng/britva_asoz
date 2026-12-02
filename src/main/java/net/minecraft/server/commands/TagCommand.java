package net.minecraft.server.commands;

import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.Entity;

public class TagCommand {
   private static final SimpleCommandExceptionType ERROR_ADD_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.tag.add.failed"));
   private static final SimpleCommandExceptionType ERROR_REMOVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.tag.remove.failed"));

   private static int removeTag(CommandSourceStack arg0_md750e0d9ac47ebee, Collection<? extends Entity> arg1_md750e0d9ac47ebee, String arg2_md750e0d9ac47ebee) throws CommandSyntaxException {
      int local3_1_md750e0d9ac47ebee = 0;

      for (Entity local5_3_md750e0d9ac47ebee : arg1_md750e0d9ac47ebee) {
         if (local5_3_md750e0d9ac47ebee.removeTag(arg2_md750e0d9ac47ebee)) {
            local3_1_md750e0d9ac47ebee++;
         }
      }

      if (local3_1_md750e0d9ac47ebee == 0) {
         throw ERROR_REMOVE_FAILED.create();
      }

      if (arg1_md750e0d9ac47ebee.size() == 1) {
         arg0_md750e0d9ac47ebee.sendSuccess(
            () -> Component.translatable(
               "commands.tag.remove.success.single", arg2_md750e0d9ac47ebee, arg1_md750e0d9ac47ebee.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_md750e0d9ac47ebee.sendSuccess(
            () -> Component.translatable("commands.tag.remove.success.multiple", arg2_md750e0d9ac47ebee, arg1_md750e0d9ac47ebee.size()), true
         );
      }

      return local3_1_md750e0d9ac47ebee;
   }

   private static int listTags(CommandSourceStack arg0_mbf258b1606362bff, Collection<? extends Entity> arg1_mbf258b1606362bff) {
      Set<String> local2_1_mbf258b1606362bff = Sets.newHashSet();

      for (Entity local4_3_mbf258b1606362bff : arg1_mbf258b1606362bff) {
         local2_1_mbf258b1606362bff.addAll(local4_3_mbf258b1606362bff.getTags());
      }

      if (arg1_mbf258b1606362bff.size() == 1) {
         Entity local3_6_mbf258b1606362bff = arg1_mbf258b1606362bff.iterator().next();
         if (local2_1_mbf258b1606362bff.isEmpty()) {
            arg0_mbf258b1606362bff.sendSuccess(
               () -> Component.translatable("commands.tag.list.single.empty", local3_6_mbf258b1606362bff.getDisplayName()), false
            );
         } else {
            arg0_mbf258b1606362bff.sendSuccess(
               () -> Component.translatable(
                  "commands.tag.list.single.success",
                  local3_6_mbf258b1606362bff.getDisplayName(),
                  local2_1_mbf258b1606362bff.size(),
                  ComponentUtils.formatList(local2_1_mbf258b1606362bff)
               ),
               false
            );
         }
      } else if (local2_1_mbf258b1606362bff.isEmpty()) {
         arg0_mbf258b1606362bff.sendSuccess(() -> Component.translatable("commands.tag.list.multiple.empty", arg1_mbf258b1606362bff.size()), false);
      } else {
         arg0_mbf258b1606362bff.sendSuccess(
            () -> Component.translatable(
               "commands.tag.list.multiple.success",
               arg1_mbf258b1606362bff.size(),
               local2_1_mbf258b1606362bff.size(),
               ComponentUtils.formatList(local2_1_mbf258b1606362bff)
            ),
            false
         );
      }

      return local2_1_mbf258b1606362bff.size();
   }

   private static Collection<String> getTags(Collection<? extends Entity> arg0_m0fade634a3bf8592) {
      Set<String> local1_1_m0fade634a3bf8592 = Sets.newHashSet();

      for (Entity local3_3_m0fade634a3bf8592 : arg0_m0fade634a3bf8592) {
         local1_1_m0fade634a3bf8592.addAll(local3_3_m0fade634a3bf8592.getTags());
      }

      return local1_1_m0fade634a3bf8592;
   }

   private static int addTag(CommandSourceStack arg0_m6137c4bc5eeb3169, Collection<? extends Entity> arg1_m6137c4bc5eeb3169, String arg2_m6137c4bc5eeb3169) throws CommandSyntaxException {
      int local3_1_m6137c4bc5eeb3169 = 0;

      for (Entity local5_3_m6137c4bc5eeb3169 : arg1_m6137c4bc5eeb3169) {
         if (local5_3_m6137c4bc5eeb3169.addTag(arg2_m6137c4bc5eeb3169)) {
            local3_1_m6137c4bc5eeb3169++;
         }
      }

      if (local3_1_m6137c4bc5eeb3169 == 0) {
         throw ERROR_ADD_FAILED.create();
      }

      if (arg1_m6137c4bc5eeb3169.size() == 1) {
         arg0_m6137c4bc5eeb3169.sendSuccess(
            () -> Component.translatable("commands.tag.add.success.single", arg2_m6137c4bc5eeb3169, arg1_m6137c4bc5eeb3169.iterator().next().getDisplayName()),
            true
         );
      } else {
         arg0_m6137c4bc5eeb3169.sendSuccess(
            () -> Component.translatable("commands.tag.add.success.multiple", arg2_m6137c4bc5eeb3169, arg1_m6137c4bc5eeb3169.size()), true
         );
      }

      return local3_1_m6137c4bc5eeb3169;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mbfce3bf66950d7bc) {
      arg0_mbfce3bf66950d7bc.register(
         Commands.literal("tag")
            .requires(arg0_m20829f6ceee7e9ed -> arg0_m20829f6ceee7e9ed.hasPermission(2))
            .then(
               Commands.argument("targets", EntityArgument.entities())
                  .then(
                     Commands.literal("add")
                        .then(
                           Commands.argument("name", StringArgumentType.word())
                              .executes(
                                 arg0_m94510698da225986 -> addTag(
                                    arg0_m94510698da225986.getSource(),
                                    EntityArgument.getEntities(arg0_m94510698da225986, "targets"),
                                    StringArgumentType.getString(arg0_m94510698da225986, "name")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("remove")
                        .then(
                           Commands.argument("name", StringArgumentType.word())
                              .suggests(
                                 (arg0_mf10a7a7726c8628d, arg1_mf10a7a7726c8628d) -> SharedSuggestionProvider.suggest(
                                    getTags(EntityArgument.getEntities(arg0_mf10a7a7726c8628d, "targets")), arg1_mf10a7a7726c8628d
                                 )
                              )
                              .executes(
                                 arg0_m1c0e774349623148 -> removeTag(
                                    arg0_m1c0e774349623148.getSource(),
                                    EntityArgument.getEntities(arg0_m1c0e774349623148, "targets"),
                                    StringArgumentType.getString(arg0_m1c0e774349623148, "name")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("list")
                        .executes(
                           arg0_m20d95dd0e05020b6 -> listTags(arg0_m20d95dd0e05020b6.getSource(), EntityArgument.getEntities(arg0_m20d95dd0e05020b6, "targets"))
                        )
                  )
            )
      );
   }
}
