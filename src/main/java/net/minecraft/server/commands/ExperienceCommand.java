package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class ExperienceCommand {
   private static final SimpleCommandExceptionType ERROR_SET_POINTS_INVALID = new SimpleCommandExceptionType(
      Component.translatable("commands.experience.set.points.invalid")
   );

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mff29edde50bda820) {
      LiteralCommandNode<CommandSourceStack> local1_1_mff29edde50bda820 = arg0_mff29edde50bda820.register(
         Commands.literal("experience")
            .requires(arg0_m2c513510cdb1f7c1 -> arg0_m2c513510cdb1f7c1.hasPermission(2))
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("target", EntityArgument.players())
                        .then(
                           Commands.argument("amount", IntegerArgumentType.integer())
                              .executes(
                                 arg0_m3036dbd218982885 -> addExperience(
                                    arg0_m3036dbd218982885.getSource(),
                                    EntityArgument.getPlayers(arg0_m3036dbd218982885, "target"),
                                    IntegerArgumentType.getInteger(arg0_m3036dbd218982885, "amount"),
                                    ExperienceCommand.Type.POINTS
                                 )
                              )
                              .then(
                                 Commands.literal("points")
                                    .executes(
                                       arg0_m9719bdb0186f2823 -> addExperience(
                                          arg0_m9719bdb0186f2823.getSource(),
                                          EntityArgument.getPlayers(arg0_m9719bdb0186f2823, "target"),
                                          IntegerArgumentType.getInteger(arg0_m9719bdb0186f2823, "amount"),
                                          ExperienceCommand.Type.POINTS
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("levels")
                                    .executes(
                                       arg0_m552bee4c6b24c103 -> addExperience(
                                          arg0_m552bee4c6b24c103.getSource(),
                                          EntityArgument.getPlayers(arg0_m552bee4c6b24c103, "target"),
                                          IntegerArgumentType.getInteger(arg0_m552bee4c6b24c103, "amount"),
                                          ExperienceCommand.Type.LEVELS
                                       )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("set")
                  .then(
                     Commands.argument("target", EntityArgument.players())
                        .then(
                           Commands.argument("amount", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_m2ae93616b9bad0d3 -> setExperience(
                                    arg0_m2ae93616b9bad0d3.getSource(),
                                    EntityArgument.getPlayers(arg0_m2ae93616b9bad0d3, "target"),
                                    IntegerArgumentType.getInteger(arg0_m2ae93616b9bad0d3, "amount"),
                                    ExperienceCommand.Type.POINTS
                                 )
                              )
                              .then(
                                 Commands.literal("points")
                                    .executes(
                                       arg0_mf42d19657f63146e -> setExperience(
                                          arg0_mf42d19657f63146e.getSource(),
                                          EntityArgument.getPlayers(arg0_mf42d19657f63146e, "target"),
                                          IntegerArgumentType.getInteger(arg0_mf42d19657f63146e, "amount"),
                                          ExperienceCommand.Type.POINTS
                                       )
                                    )
                              )
                              .then(
                                 Commands.literal("levels")
                                    .executes(
                                       arg0_m1707e64b4665abba -> setExperience(
                                          arg0_m1707e64b4665abba.getSource(),
                                          EntityArgument.getPlayers(arg0_m1707e64b4665abba, "target"),
                                          IntegerArgumentType.getInteger(arg0_m1707e64b4665abba, "amount"),
                                          ExperienceCommand.Type.LEVELS
                                       )
                                    )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("query")
                  .then(
                     Commands.argument("target", EntityArgument.player())
                        .then(
                           Commands.literal("points")
                              .executes(
                                 arg0_m0261cee4aa84bfe6 -> queryExperience(
                                    arg0_m0261cee4aa84bfe6.getSource(),
                                    EntityArgument.getPlayer(arg0_m0261cee4aa84bfe6, "target"),
                                    ExperienceCommand.Type.POINTS
                                 )
                              )
                        )
                        .then(
                           Commands.literal("levels")
                              .executes(
                                 arg0_m8ddc0f9d3892319d -> queryExperience(
                                    arg0_m8ddc0f9d3892319d.getSource(),
                                    EntityArgument.getPlayer(arg0_m8ddc0f9d3892319d, "target"),
                                    ExperienceCommand.Type.LEVELS
                                 )
                              )
                        )
                  )
            )
      );
      arg0_mff29edde50bda820.register(
         Commands.literal("xp").requires(arg0_mf6d332caca8ecd0a -> arg0_mf6d332caca8ecd0a.hasPermission(2)).redirect(local1_1_mff29edde50bda820)
      );
   }

   private static int addExperience(
      CommandSourceStack arg0_md2aae9e8a75e119f,
      Collection<? extends ServerPlayer> arg1_md2aae9e8a75e119f,
      int arg2_md2aae9e8a75e119f,
      ExperienceCommand.Type arg3_md2aae9e8a75e119f
   ) {
      for (ServerPlayer local5_2_md2aae9e8a75e119f : arg1_md2aae9e8a75e119f) {
         arg3_md2aae9e8a75e119f.add.accept(local5_2_md2aae9e8a75e119f, arg2_md2aae9e8a75e119f);
      }

      if (arg1_md2aae9e8a75e119f.size() == 1) {
         arg0_md2aae9e8a75e119f.sendSuccess(
            () -> Component.translatable(
               "commands.experience.add." + arg3_md2aae9e8a75e119f.name + ".success.single",
               arg2_md2aae9e8a75e119f,
               arg1_md2aae9e8a75e119f.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_md2aae9e8a75e119f.sendSuccess(
            () -> Component.translatable(
               "commands.experience.add." + arg3_md2aae9e8a75e119f.name + ".success.multiple", arg2_md2aae9e8a75e119f, arg1_md2aae9e8a75e119f.size()
            ),
            true
         );
      }

      return arg1_md2aae9e8a75e119f.size();
   }

   private static int setExperience(
      CommandSourceStack arg0_m365caf89dcb1ae45,
      Collection<? extends ServerPlayer> arg1_m365caf89dcb1ae45,
      int arg2_m365caf89dcb1ae45,
      ExperienceCommand.Type arg3_m365caf89dcb1ae45
   ) throws CommandSyntaxException {
      int local4_1_m365caf89dcb1ae45 = 0;

      for (ServerPlayer local6_3_m365caf89dcb1ae45 : arg1_m365caf89dcb1ae45) {
         if (arg3_m365caf89dcb1ae45.set.test(local6_3_m365caf89dcb1ae45, arg2_m365caf89dcb1ae45)) {
            local4_1_m365caf89dcb1ae45++;
         }
      }

      if (local4_1_m365caf89dcb1ae45 == 0) {
         throw ERROR_SET_POINTS_INVALID.create();
      }

      if (arg1_m365caf89dcb1ae45.size() == 1) {
         arg0_m365caf89dcb1ae45.sendSuccess(
            () -> Component.translatable(
               "commands.experience.set." + arg3_m365caf89dcb1ae45.name + ".success.single",
               arg2_m365caf89dcb1ae45,
               arg1_m365caf89dcb1ae45.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_m365caf89dcb1ae45.sendSuccess(
            () -> Component.translatable(
               "commands.experience.set." + arg3_m365caf89dcb1ae45.name + ".success.multiple", arg2_m365caf89dcb1ae45, arg1_m365caf89dcb1ae45.size()
            ),
            true
         );
      }

      return arg1_m365caf89dcb1ae45.size();
   }

   private static int queryExperience(
      CommandSourceStack arg0_mfe134fa3e6a7e954, ServerPlayer arg1_mfe134fa3e6a7e954, ExperienceCommand.Type arg2_mfe134fa3e6a7e954
   ) {
      int local3_1_mfe134fa3e6a7e954 = arg2_mfe134fa3e6a7e954.query.applyAsInt(arg1_mfe134fa3e6a7e954);
      arg0_mfe134fa3e6a7e954.sendSuccess(
         () -> Component.translatable(
            "commands.experience.query." + arg2_mfe134fa3e6a7e954.name, arg1_mfe134fa3e6a7e954.getDisplayName(), local3_1_mfe134fa3e6a7e954
         ),
         false
      );
      return local3_1_mfe134fa3e6a7e954;
   }

   enum Type {
      POINTS("points", Player::giveExperiencePoints, (var0, var1) -> {
         if (var1 >= var0.getXpNeededForNextLevel()) {
            return false;
         }

         var0.setExperiencePoints(var1);
         return true;
      }, var0 -> Mth.floor(var0.experienceProgress * var0.getXpNeededForNextLevel())),
      LEVELS("levels", ServerPlayer::giveExperienceLevels, (var0, var1) -> {
         var0.setExperienceLevels(var1);
         return true;
      }, var0 -> var0.experienceLevel);

      public final BiConsumer<ServerPlayer, Integer> add;
      public final BiPredicate<ServerPlayer, Integer> set;
      public final String name;
      final ToIntFunction<ServerPlayer> query;

      Type(String var3, BiConsumer<ServerPlayer, Integer> var4, BiPredicate<ServerPlayer, Integer> var5, ToIntFunction<ServerPlayer> var6) {
         this.add = var4;
         this.name = var3;
         this.set = var5;
         this.query = var6;
      }
   }
}
