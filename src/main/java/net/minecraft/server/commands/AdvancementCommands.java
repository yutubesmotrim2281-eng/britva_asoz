package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class AdvancementCommands {
   private static final DynamicCommandExceptionType ERROR_NO_ACTION_PERFORMED = new DynamicCommandExceptionType(
      arg0_m72e3e3bd5e524675 -> (Component)arg0_m72e3e3bd5e524675
   );
   private static final Dynamic2CommandExceptionType ERROR_CRITERION_NOT_FOUND = new Dynamic2CommandExceptionType(
      (arg0_m8387cd50516fa519, arg1_m8387cd50516fa519) -> Component.translatableEscape(
         "commands.advancement.criterionNotFound", arg0_m8387cd50516fa519, arg1_m8387cd50516fa519
      )
   );

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m84a674c1fd758a0b) {
      arg0_m84a674c1fd758a0b.register(
         Commands.literal("advancement")
            .requires(arg0_m8108efbf735dbd7f -> arg0_m8108efbf735dbd7f.hasPermission(2))
            .then(
               Commands.literal("grant")
                  .then(
                     Commands.argument("targets", EntityArgument.players())
                        .then(
                           Commands.literal("only")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m3ede561d60d06158 -> perform(
                                          arg0_m3ede561d60d06158.getSource(),
                                          EntityArgument.getPlayers(arg0_m3ede561d60d06158, "targets"),
                                          AdvancementCommands.Action.GRANT,
                                          getAdvancements(
                                             arg0_m3ede561d60d06158,
                                             ResourceKeyArgument.getAdvancement(arg0_m3ede561d60d06158, "advancement"),
                                             AdvancementCommands.Mode.ONLY
                                          )
                                       )
                                    )
                                    .then(
                                       Commands.argument("criterion", StringArgumentType.greedyString())
                                          .suggests(
                                             (arg0_m92a5c69857667d7b, arg1_m92a5c69857667d7b) -> SharedSuggestionProvider.suggest(
                                                ResourceKeyArgument.getAdvancement(arg0_m92a5c69857667d7b, "advancement").value().criteria().keySet(),
                                                arg1_m92a5c69857667d7b
                                             )
                                          )
                                          .executes(
                                             arg0_m1bf9014c99aff4ed -> performCriterion(
                                                arg0_m1bf9014c99aff4ed.getSource(),
                                                EntityArgument.getPlayers(arg0_m1bf9014c99aff4ed, "targets"),
                                                AdvancementCommands.Action.GRANT,
                                                ResourceKeyArgument.getAdvancement(arg0_m1bf9014c99aff4ed, "advancement"),
                                                StringArgumentType.getString(arg0_m1bf9014c99aff4ed, "criterion")
                                             )
                                          )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("from")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m308c0d48df5c47dc -> perform(
                                          arg0_m308c0d48df5c47dc.getSource(),
                                          EntityArgument.getPlayers(arg0_m308c0d48df5c47dc, "targets"),
                                          AdvancementCommands.Action.GRANT,
                                          getAdvancements(
                                             arg0_m308c0d48df5c47dc,
                                             ResourceKeyArgument.getAdvancement(arg0_m308c0d48df5c47dc, "advancement"),
                                             AdvancementCommands.Mode.FROM
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("until")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m58340e0a13572eb6 -> perform(
                                          arg0_m58340e0a13572eb6.getSource(),
                                          EntityArgument.getPlayers(arg0_m58340e0a13572eb6, "targets"),
                                          AdvancementCommands.Action.GRANT,
                                          getAdvancements(
                                             arg0_m58340e0a13572eb6,
                                             ResourceKeyArgument.getAdvancement(arg0_m58340e0a13572eb6, "advancement"),
                                             AdvancementCommands.Mode.UNTIL
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("through")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m2cbe6c3dc47fd718 -> perform(
                                          arg0_m2cbe6c3dc47fd718.getSource(),
                                          EntityArgument.getPlayers(arg0_m2cbe6c3dc47fd718, "targets"),
                                          AdvancementCommands.Action.GRANT,
                                          getAdvancements(
                                             arg0_m2cbe6c3dc47fd718,
                                             ResourceKeyArgument.getAdvancement(arg0_m2cbe6c3dc47fd718, "advancement"),
                                             AdvancementCommands.Mode.THROUGH
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("everything")
                              .executes(
                                 arg0_m5dd9d51271903c26 -> perform(
                                    arg0_m5dd9d51271903c26.getSource(),
                                    EntityArgument.getPlayers(arg0_m5dd9d51271903c26, "targets"),
                                    AdvancementCommands.Action.GRANT,
                                    arg0_m5dd9d51271903c26.getSource().getServer().getAdvancements().getAllAdvancements()
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("revoke")
                  .then(
                     Commands.argument("targets", EntityArgument.players())
                        .then(
                           Commands.literal("only")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m758bd79c5fb23f3b -> perform(
                                          arg0_m758bd79c5fb23f3b.getSource(),
                                          EntityArgument.getPlayers(arg0_m758bd79c5fb23f3b, "targets"),
                                          AdvancementCommands.Action.REVOKE,
                                          getAdvancements(
                                             arg0_m758bd79c5fb23f3b,
                                             ResourceKeyArgument.getAdvancement(arg0_m758bd79c5fb23f3b, "advancement"),
                                             AdvancementCommands.Mode.ONLY
                                          )
                                       )
                                    )
                                    .then(
                                       Commands.argument("criterion", StringArgumentType.greedyString())
                                          .suggests(
                                             (arg0_m931f0c3e00eccdc9, arg1_m931f0c3e00eccdc9) -> SharedSuggestionProvider.suggest(
                                                ResourceKeyArgument.getAdvancement(arg0_m931f0c3e00eccdc9, "advancement").value().criteria().keySet(),
                                                arg1_m931f0c3e00eccdc9
                                             )
                                          )
                                          .executes(
                                             arg0_m2a83621ac1d8591d -> performCriterion(
                                                arg0_m2a83621ac1d8591d.getSource(),
                                                EntityArgument.getPlayers(arg0_m2a83621ac1d8591d, "targets"),
                                                AdvancementCommands.Action.REVOKE,
                                                ResourceKeyArgument.getAdvancement(arg0_m2a83621ac1d8591d, "advancement"),
                                                StringArgumentType.getString(arg0_m2a83621ac1d8591d, "criterion")
                                             )
                                          )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("from")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_ma16dcf6718599af3 -> perform(
                                          arg0_ma16dcf6718599af3.getSource(),
                                          EntityArgument.getPlayers(arg0_ma16dcf6718599af3, "targets"),
                                          AdvancementCommands.Action.REVOKE,
                                          getAdvancements(
                                             arg0_ma16dcf6718599af3,
                                             ResourceKeyArgument.getAdvancement(arg0_ma16dcf6718599af3, "advancement"),
                                             AdvancementCommands.Mode.FROM
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("until")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m7060764db996b319 -> perform(
                                          arg0_m7060764db996b319.getSource(),
                                          EntityArgument.getPlayers(arg0_m7060764db996b319, "targets"),
                                          AdvancementCommands.Action.REVOKE,
                                          getAdvancements(
                                             arg0_m7060764db996b319,
                                             ResourceKeyArgument.getAdvancement(arg0_m7060764db996b319, "advancement"),
                                             AdvancementCommands.Mode.UNTIL
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("through")
                              .then(
                                 Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT))
                                    .executes(
                                       arg0_m0936c037d3b00e85 -> perform(
                                          arg0_m0936c037d3b00e85.getSource(),
                                          EntityArgument.getPlayers(arg0_m0936c037d3b00e85, "targets"),
                                          AdvancementCommands.Action.REVOKE,
                                          getAdvancements(
                                             arg0_m0936c037d3b00e85,
                                             ResourceKeyArgument.getAdvancement(arg0_m0936c037d3b00e85, "advancement"),
                                             AdvancementCommands.Mode.THROUGH
                                          )
                                       )
                                    )
                              )
                        )
                        .then(
                           Commands.literal("everything")
                              .executes(
                                 arg0_m37d1ec5d30a6f5e3 -> perform(
                                    arg0_m37d1ec5d30a6f5e3.getSource(),
                                    EntityArgument.getPlayers(arg0_m37d1ec5d30a6f5e3, "targets"),
                                    AdvancementCommands.Action.REVOKE,
                                    arg0_m37d1ec5d30a6f5e3.getSource().getServer().getAdvancements().getAllAdvancements()
                                 )
                              )
                        )
                  )
            )
      );
   }

   private static void addChildren(AdvancementNode arg0_m6ab53b3e65622030, List<AdvancementHolder> arg1_m6ab53b3e65622030) {
      for (AdvancementNode local3_2_m6ab53b3e65622030 : arg0_m6ab53b3e65622030.children()) {
         arg1_m6ab53b3e65622030.add(local3_2_m6ab53b3e65622030.holder());
         addChildren(local3_2_m6ab53b3e65622030, arg1_m6ab53b3e65622030);
      }
   }

   private static List<AdvancementHolder> getAdvancements(
      CommandContext<CommandSourceStack> arg0_mb0d5f42e64b075f6, AdvancementHolder arg1_mb0d5f42e64b075f6, AdvancementCommands.Mode arg2_mb0d5f42e64b075f6
   ) {
      AdvancementTree local3_1_mb0d5f42e64b075f6 = arg0_mb0d5f42e64b075f6.getSource().getServer().getAdvancements().tree();
      AdvancementNode local4_2_mb0d5f42e64b075f6 = local3_1_mb0d5f42e64b075f6.get(arg1_mb0d5f42e64b075f6);
      if (local4_2_mb0d5f42e64b075f6 == null) {
         return List.of(arg1_mb0d5f42e64b075f6);
      }

      List<AdvancementHolder> local5_4_mb0d5f42e64b075f6 = new ArrayList<>();
      if (arg2_mb0d5f42e64b075f6.parents) {
         for (AdvancementNode local6_5_mb0d5f42e64b075f6 = local4_2_mb0d5f42e64b075f6.parent();
            local6_5_mb0d5f42e64b075f6 != null;
            local6_5_mb0d5f42e64b075f6 = local6_5_mb0d5f42e64b075f6.parent()
         ) {
            local5_4_mb0d5f42e64b075f6.add(local6_5_mb0d5f42e64b075f6.holder());
         }
      }

      local5_4_mb0d5f42e64b075f6.add(arg1_mb0d5f42e64b075f6);
      if (arg2_mb0d5f42e64b075f6.children) {
         addChildren(local4_2_mb0d5f42e64b075f6, local5_4_mb0d5f42e64b075f6);
      }

      return local5_4_mb0d5f42e64b075f6;
   }

   private static int performCriterion(
      CommandSourceStack arg0_m08af295731ab4fca,
      Collection<ServerPlayer> arg1_m08af295731ab4fca,
      AdvancementCommands.Action arg2_m08af295731ab4fca,
      AdvancementHolder arg3_m08af295731ab4fca,
      String arg4_m08af295731ab4fca
   ) throws CommandSyntaxException {
      int local5_1_m08af295731ab4fca = 0;
      Advancement local6_2_m08af295731ab4fca = arg3_m08af295731ab4fca.value();
      if (!local6_2_m08af295731ab4fca.criteria().containsKey(arg4_m08af295731ab4fca)) {
         throw ERROR_CRITERION_NOT_FOUND.create(Advancement.name(arg3_m08af295731ab4fca), arg4_m08af295731ab4fca);
      }

      for (ServerPlayer local8_5_m08af295731ab4fca : arg1_m08af295731ab4fca) {
         if (arg2_m08af295731ab4fca.performCriterion(local8_5_m08af295731ab4fca, arg3_m08af295731ab4fca, arg4_m08af295731ab4fca)) {
            local5_1_m08af295731ab4fca++;
         }
      }

      if (local5_1_m08af295731ab4fca == 0) {
         if (arg1_m08af295731ab4fca.size() == 1) {
            throw ERROR_NO_ACTION_PERFORMED.create(
               Component.translatable(
                  arg2_m08af295731ab4fca.getKey() + ".criterion.to.one.failure",
                  arg4_m08af295731ab4fca,
                  Advancement.name(arg3_m08af295731ab4fca),
                  arg1_m08af295731ab4fca.iterator().next().getDisplayName()
               )
            );
         } else {
            throw ERROR_NO_ACTION_PERFORMED.create(
               Component.translatable(
                  arg2_m08af295731ab4fca.getKey() + ".criterion.to.many.failure",
                  arg4_m08af295731ab4fca,
                  Advancement.name(arg3_m08af295731ab4fca),
                  arg1_m08af295731ab4fca.size()
               )
            );
         }
      } else {
         if (arg1_m08af295731ab4fca.size() == 1) {
            arg0_m08af295731ab4fca.sendSuccess(
               () -> Component.translatable(
                  arg2_m08af295731ab4fca.getKey() + ".criterion.to.one.success",
                  arg4_m08af295731ab4fca,
                  Advancement.name(arg3_m08af295731ab4fca),
                  arg1_m08af295731ab4fca.iterator().next().getDisplayName()
               ),
               true
            );
         } else {
            arg0_m08af295731ab4fca.sendSuccess(
               () -> Component.translatable(
                  arg2_m08af295731ab4fca.getKey() + ".criterion.to.many.success",
                  arg4_m08af295731ab4fca,
                  Advancement.name(arg3_m08af295731ab4fca),
                  arg1_m08af295731ab4fca.size()
               ),
               true
            );
         }

         return local5_1_m08af295731ab4fca;
      }
   }

   private static int perform(
      CommandSourceStack arg0_m85138626c6a50cb3,
      Collection<ServerPlayer> arg1_m85138626c6a50cb3,
      AdvancementCommands.Action arg2_m85138626c6a50cb3,
      Collection<AdvancementHolder> arg3_m85138626c6a50cb3
   ) throws CommandSyntaxException {
      int local4_1_m85138626c6a50cb3 = 0;

      for (ServerPlayer local6_3_m85138626c6a50cb3 : arg1_m85138626c6a50cb3) {
         local4_1_m85138626c6a50cb3 += arg2_m85138626c6a50cb3.perform(local6_3_m85138626c6a50cb3, arg3_m85138626c6a50cb3);
      }

      if (local4_1_m85138626c6a50cb3 == 0) {
         if (arg3_m85138626c6a50cb3.size() == 1) {
            if (arg1_m85138626c6a50cb3.size() == 1) {
               throw ERROR_NO_ACTION_PERFORMED.create(
                  Component.translatable(
                     arg2_m85138626c6a50cb3.getKey() + ".one.to.one.failure",
                     Advancement.name(arg3_m85138626c6a50cb3.iterator().next()),
                     arg1_m85138626c6a50cb3.iterator().next().getDisplayName()
                  )
               );
            } else {
               throw ERROR_NO_ACTION_PERFORMED.create(
                  Component.translatable(
                     arg2_m85138626c6a50cb3.getKey() + ".one.to.many.failure",
                     Advancement.name(arg3_m85138626c6a50cb3.iterator().next()),
                     arg1_m85138626c6a50cb3.size()
                  )
               );
            }
         } else if (arg1_m85138626c6a50cb3.size() == 1) {
            throw ERROR_NO_ACTION_PERFORMED.create(
               Component.translatable(
                  arg2_m85138626c6a50cb3.getKey() + ".many.to.one.failure",
                  arg3_m85138626c6a50cb3.size(),
                  arg1_m85138626c6a50cb3.iterator().next().getDisplayName()
               )
            );
         } else {
            throw ERROR_NO_ACTION_PERFORMED.create(
               Component.translatable(arg2_m85138626c6a50cb3.getKey() + ".many.to.many.failure", arg3_m85138626c6a50cb3.size(), arg1_m85138626c6a50cb3.size())
            );
         }
      } else {
         if (arg3_m85138626c6a50cb3.size() == 1) {
            if (arg1_m85138626c6a50cb3.size() == 1) {
               arg0_m85138626c6a50cb3.sendSuccess(
                  () -> Component.translatable(
                     arg2_m85138626c6a50cb3.getKey() + ".one.to.one.success",
                     Advancement.name(arg3_m85138626c6a50cb3.iterator().next()),
                     arg1_m85138626c6a50cb3.iterator().next().getDisplayName()
                  ),
                  true
               );
            } else {
               arg0_m85138626c6a50cb3.sendSuccess(
                  () -> Component.translatable(
                     arg2_m85138626c6a50cb3.getKey() + ".one.to.many.success",
                     Advancement.name(arg3_m85138626c6a50cb3.iterator().next()),
                     arg1_m85138626c6a50cb3.size()
                  ),
                  true
               );
            }
         } else if (arg1_m85138626c6a50cb3.size() == 1) {
            arg0_m85138626c6a50cb3.sendSuccess(
               () -> Component.translatable(
                  arg2_m85138626c6a50cb3.getKey() + ".many.to.one.success",
                  arg3_m85138626c6a50cb3.size(),
                  arg1_m85138626c6a50cb3.iterator().next().getDisplayName()
               ),
               true
            );
         } else {
            arg0_m85138626c6a50cb3.sendSuccess(
               () -> Component.translatable(
                  arg2_m85138626c6a50cb3.getKey() + ".many.to.many.success", arg3_m85138626c6a50cb3.size(), arg1_m85138626c6a50cb3.size()
               ),
               true
            );
         }

         return local4_1_m85138626c6a50cb3;
      }
   }

   enum Action {
      GRANT("grant") {
         @Override
         protected boolean perform(ServerPlayer var1, AdvancementHolder var2) {
            AdvancementProgress var3 = var1.getAdvancements().getOrStartProgress(var2);
            if (var3.isDone()) {
               return false;
            }

            for (String var5 : var3.getRemainingCriteria()) {
               var1.getAdvancements().award(var2, var5);
            }

            return true;
         }

         @Override
         protected boolean performCriterion(ServerPlayer var1, AdvancementHolder var2, String var3) {
            return var1.getAdvancements().award(var2, var3);
         }
      },
      REVOKE("revoke") {
         @Override
         protected boolean perform(ServerPlayer var1, AdvancementHolder var2) {
            AdvancementProgress var3 = var1.getAdvancements().getOrStartProgress(var2);
            if (!var3.hasProgress()) {
               return false;
            }

            for (String var5 : var3.getCompletedCriteria()) {
               var1.getAdvancements().revoke(var2, var5);
            }

            return true;
         }

         @Override
         protected boolean performCriterion(ServerPlayer var1, AdvancementHolder var2, String var3) {
            return var1.getAdvancements().revoke(var2, var3);
         }
      };

      private final String key;

      Action(String arg2_m5f37c6497540c882) {
         this.key = "commands.advancement." + arg2_m5f37c6497540c882;
      }

      public int perform(ServerPlayer arg0_mbe75abb5e0d26b87, Iterable<AdvancementHolder> arg1_mbe75abb5e0d26b87) {
         int local3_1_mbe75abb5e0d26b87 = 0;

         for (AdvancementHolder local5_3_mbe75abb5e0d26b87 : arg1_mbe75abb5e0d26b87) {
            if (this.perform(arg0_mbe75abb5e0d26b87, local5_3_mbe75abb5e0d26b87)) {
               local3_1_mbe75abb5e0d26b87++;
            }
         }

         return local3_1_mbe75abb5e0d26b87;
      }

      protected abstract boolean perform(ServerPlayer var1, AdvancementHolder var2);

      protected abstract boolean performCriterion(ServerPlayer var1, AdvancementHolder var2, String var3);

      protected String getKey() {
         return this.key;
      }
   }

   enum Mode {
      ONLY(false, false),
      THROUGH(true, true),
      FROM(false, true),
      UNTIL(true, false),
      EVERYTHING(true, true);

      final boolean parents;
      final boolean children;

      Mode(boolean arg2_mce093a912e87ef11, boolean arg3_mce093a912e87ef11) {
         this.parents = arg2_mce093a912e87ef11;
         this.children = arg3_mce093a912e87ef11;
      }
   }
}
