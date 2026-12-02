package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec2;

public class WorldBorderCommand {
   private static final SimpleCommandExceptionType ERROR_SAME_CENTER = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.center.failed")
   );
   private static final SimpleCommandExceptionType ERROR_SAME_SIZE = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.set.failed.nochange")
   );
   private static final SimpleCommandExceptionType ERROR_TOO_SMALL = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.set.failed.small")
   );
   private static final SimpleCommandExceptionType ERROR_TOO_BIG = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.set.failed.big", 5.999997E7F)
   );
   private static final SimpleCommandExceptionType ERROR_TOO_FAR_OUT = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.set.failed.far", 2.9999984E7)
   );
   private static final SimpleCommandExceptionType ERROR_SAME_WARNING_TIME = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.warning.time.failed")
   );
   private static final SimpleCommandExceptionType ERROR_SAME_WARNING_DISTANCE = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.warning.distance.failed")
   );
   private static final SimpleCommandExceptionType ERROR_SAME_DAMAGE_BUFFER = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.damage.buffer.failed")
   );
   private static final SimpleCommandExceptionType ERROR_SAME_DAMAGE_AMOUNT = new SimpleCommandExceptionType(
      Component.translatable("commands.worldborder.damage.amount.failed")
   );

   private static int setSize(CommandSourceStack arg0_md2bc675f95ceae51, double arg1_md2bc675f95ceae51, long arg2_md2bc675f95ceae51) throws CommandSyntaxException {
      WorldBorder local5_1_md2bc675f95ceae51 = arg0_md2bc675f95ceae51.getServer().overworld().getWorldBorder();
      double local6_2_md2bc675f95ceae51 = local5_1_md2bc675f95ceae51.getSize();
      if (local6_2_md2bc675f95ceae51 == arg1_md2bc675f95ceae51) {
         throw ERROR_SAME_SIZE.create();
      }

      if (arg1_md2bc675f95ceae51 < 1.0) {
         throw ERROR_TOO_SMALL.create();
      }

      if (arg1_md2bc675f95ceae51 > 5.999997E7F) {
         throw ERROR_TOO_BIG.create();
      }

      if (arg2_md2bc675f95ceae51 > 0L) {
         local5_1_md2bc675f95ceae51.lerpSizeBetween(local6_2_md2bc675f95ceae51, arg1_md2bc675f95ceae51, arg2_md2bc675f95ceae51);
         if (arg1_md2bc675f95ceae51 > local6_2_md2bc675f95ceae51) {
            arg0_md2bc675f95ceae51.sendSuccess(
               () -> Component.translatable(
                  "commands.worldborder.set.grow", String.format(Locale.ROOT, "%.1f", arg1_md2bc675f95ceae51), Long.toString(arg2_md2bc675f95ceae51 / 1000L)
               ),
               true
            );
         } else {
            arg0_md2bc675f95ceae51.sendSuccess(
               () -> Component.translatable(
                  "commands.worldborder.set.shrink", String.format(Locale.ROOT, "%.1f", arg1_md2bc675f95ceae51), Long.toString(arg2_md2bc675f95ceae51 / 1000L)
               ),
               true
            );
         }
      } else {
         local5_1_md2bc675f95ceae51.setSize(arg1_md2bc675f95ceae51);
         arg0_md2bc675f95ceae51.sendSuccess(
            () -> Component.translatable("commands.worldborder.set.immediate", String.format(Locale.ROOT, "%.1f", arg1_md2bc675f95ceae51)), true
         );
      }

      return (int)(arg1_md2bc675f95ceae51 - local6_2_md2bc675f95ceae51);
   }

   private static int setCenter(CommandSourceStack arg0_m880adb30911a7c91, Vec2 arg1_m880adb30911a7c91) throws CommandSyntaxException {
      WorldBorder local2_1_m880adb30911a7c91 = arg0_m880adb30911a7c91.getServer().overworld().getWorldBorder();
      if (local2_1_m880adb30911a7c91.getCenterX() == arg1_m880adb30911a7c91.x && local2_1_m880adb30911a7c91.getCenterZ() == arg1_m880adb30911a7c91.y) {
         throw ERROR_SAME_CENTER.create();
      } else if (!(Math.abs(arg1_m880adb30911a7c91.x) > 2.9999984E7) && !(Math.abs(arg1_m880adb30911a7c91.y) > 2.9999984E7)) {
         local2_1_m880adb30911a7c91.setCenter(arg1_m880adb30911a7c91.x, arg1_m880adb30911a7c91.y);
         arg0_m880adb30911a7c91.sendSuccess(
            () -> Component.translatable(
               "commands.worldborder.center.success",
               String.format(Locale.ROOT, "%.2f", arg1_m880adb30911a7c91.x),
               String.format(Locale.ROOT, "%.2f", arg1_m880adb30911a7c91.y)
            ),
            true
         );
         return 0;
      } else {
         throw ERROR_TOO_FAR_OUT.create();
      }
   }

   private static int setWarningDistance(CommandSourceStack arg0_mf3a39cb05ce4b752, int arg1_mf3a39cb05ce4b752) throws CommandSyntaxException {
      WorldBorder local2_1_mf3a39cb05ce4b752 = arg0_mf3a39cb05ce4b752.getServer().overworld().getWorldBorder();
      if (local2_1_mf3a39cb05ce4b752.getWarningBlocks() == arg1_mf3a39cb05ce4b752) {
         throw ERROR_SAME_WARNING_DISTANCE.create();
      }

      local2_1_mf3a39cb05ce4b752.setWarningBlocks(arg1_mf3a39cb05ce4b752);
      arg0_mf3a39cb05ce4b752.sendSuccess(() -> Component.translatable("commands.worldborder.warning.distance.success", arg1_mf3a39cb05ce4b752), true);
      return arg1_mf3a39cb05ce4b752;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m188a9b0775cb6c9c) {
      arg0_m188a9b0775cb6c9c.register(
         Commands.literal("worldborder")
            .requires(arg0_m4ca4c368af818083 -> arg0_m4ca4c368af818083.hasPermission(2))
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("distance", DoubleArgumentType.doubleArg(-5.999997E7F, 5.999997E7F))
                        .executes(
                           arg0_m5ac4979eceb6d36b -> setSize(
                              arg0_m5ac4979eceb6d36b.getSource(),
                              arg0_m5ac4979eceb6d36b.getSource().getLevel().getWorldBorder().getSize()
                                 + DoubleArgumentType.getDouble(arg0_m5ac4979eceb6d36b, "distance"),
                              0L
                           )
                        )
                        .then(
                           Commands.argument("time", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_m5a0ada464cefac6f -> setSize(
                                    arg0_m5a0ada464cefac6f.getSource(),
                                    arg0_m5a0ada464cefac6f.getSource().getLevel().getWorldBorder().getSize()
                                       + DoubleArgumentType.getDouble(arg0_m5a0ada464cefac6f, "distance"),
                                    arg0_m5a0ada464cefac6f.getSource().getLevel().getWorldBorder().getLerpRemainingTime()
                                       + IntegerArgumentType.getInteger(arg0_m5a0ada464cefac6f, "time") * 1000L
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("set")
                  .then(
                     Commands.argument("distance", DoubleArgumentType.doubleArg(-5.999997E7F, 5.999997E7F))
                        .executes(
                           arg0_mead6d1c0a97f997e -> setSize(
                              arg0_mead6d1c0a97f997e.getSource(), DoubleArgumentType.getDouble(arg0_mead6d1c0a97f997e, "distance"), 0L
                           )
                        )
                        .then(
                           Commands.argument("time", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_m05f370c81734e392 -> setSize(
                                    arg0_m05f370c81734e392.getSource(),
                                    DoubleArgumentType.getDouble(arg0_m05f370c81734e392, "distance"),
                                    IntegerArgumentType.getInteger(arg0_m05f370c81734e392, "time") * 1000L
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("center")
                  .then(
                     Commands.argument("pos", Vec2Argument.vec2())
                        .executes(arg0_m3434328c54555894 -> setCenter(arg0_m3434328c54555894.getSource(), Vec2Argument.getVec2(arg0_m3434328c54555894, "pos")))
                  )
            )
            .then(
               Commands.literal("damage")
                  .then(
                     Commands.literal("amount")
                        .then(
                           Commands.argument("damagePerBlock", FloatArgumentType.floatArg(0.0F))
                              .executes(
                                 arg0_m97f21b72dc48644d -> setDamageAmount(
                                    arg0_m97f21b72dc48644d.getSource(), FloatArgumentType.getFloat(arg0_m97f21b72dc48644d, "damagePerBlock")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("buffer")
                        .then(
                           Commands.argument("distance", FloatArgumentType.floatArg(0.0F))
                              .executes(
                                 arg0_mcf1ad1585005805d -> setDamageBuffer(
                                    arg0_mcf1ad1585005805d.getSource(), FloatArgumentType.getFloat(arg0_mcf1ad1585005805d, "distance")
                                 )
                              )
                        )
                  )
            )
            .then(Commands.literal("get").executes(arg0_m0ab90ba51b040fbe -> getSize(arg0_m0ab90ba51b040fbe.getSource())))
            .then(
               Commands.literal("warning")
                  .then(
                     Commands.literal("distance")
                        .then(
                           Commands.argument("distance", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_m0ba87df65d736227 -> setWarningDistance(
                                    arg0_m0ba87df65d736227.getSource(), IntegerArgumentType.getInteger(arg0_m0ba87df65d736227, "distance")
                                 )
                              )
                        )
                  )
                  .then(
                     Commands.literal("time")
                        .then(
                           Commands.argument("time", IntegerArgumentType.integer(0))
                              .executes(
                                 arg0_m4d2449cdd58a6848 -> setWarningTime(
                                    arg0_m4d2449cdd58a6848.getSource(), IntegerArgumentType.getInteger(arg0_m4d2449cdd58a6848, "time")
                                 )
                              )
                        )
                  )
            )
      );
   }

   private static int setDamageAmount(CommandSourceStack arg0_m1b8a18897e784f02, float arg1_m1b8a18897e784f02) throws CommandSyntaxException {
      WorldBorder local2_1_m1b8a18897e784f02 = arg0_m1b8a18897e784f02.getServer().overworld().getWorldBorder();
      if (local2_1_m1b8a18897e784f02.getDamagePerBlock() == arg1_m1b8a18897e784f02) {
         throw ERROR_SAME_DAMAGE_AMOUNT.create();
      }

      local2_1_m1b8a18897e784f02.setDamagePerBlock(arg1_m1b8a18897e784f02);
      arg0_m1b8a18897e784f02.sendSuccess(
         () -> Component.translatable("commands.worldborder.damage.amount.success", String.format(Locale.ROOT, "%.2f", arg1_m1b8a18897e784f02)), true
      );
      return (int)arg1_m1b8a18897e784f02;
   }

   private static int setWarningTime(CommandSourceStack arg0_mba26935a3f044df8, int arg1_mba26935a3f044df8) throws CommandSyntaxException {
      WorldBorder local2_1_mba26935a3f044df8 = arg0_mba26935a3f044df8.getServer().overworld().getWorldBorder();
      if (local2_1_mba26935a3f044df8.getWarningTime() == arg1_mba26935a3f044df8) {
         throw ERROR_SAME_WARNING_TIME.create();
      }

      local2_1_mba26935a3f044df8.setWarningTime(arg1_mba26935a3f044df8);
      arg0_mba26935a3f044df8.sendSuccess(() -> Component.translatable("commands.worldborder.warning.time.success", arg1_mba26935a3f044df8), true);
      return arg1_mba26935a3f044df8;
   }

   private static int getSize(CommandSourceStack arg0_m93aa1c150b1a7ebe) {
      double local1_1_m93aa1c150b1a7ebe = arg0_m93aa1c150b1a7ebe.getServer().overworld().getWorldBorder().getSize();
      arg0_m93aa1c150b1a7ebe.sendSuccess(
         () -> Component.translatable("commands.worldborder.get", String.format(Locale.ROOT, "%.0f", local1_1_m93aa1c150b1a7ebe)), false
      );
      return Mth.floor(local1_1_m93aa1c150b1a7ebe + 0.5);
   }

   private static int setDamageBuffer(CommandSourceStack arg0_m7a798971e05e9744, float arg1_m7a798971e05e9744) throws CommandSyntaxException {
      WorldBorder local2_1_m7a798971e05e9744 = arg0_m7a798971e05e9744.getServer().overworld().getWorldBorder();
      if (local2_1_m7a798971e05e9744.getDamageSafeZone() == arg1_m7a798971e05e9744) {
         throw ERROR_SAME_DAMAGE_BUFFER.create();
      }

      local2_1_m7a798971e05e9744.setDamageSafeZone(arg1_m7a798971e05e9744);
      arg0_m7a798971e05e9744.sendSuccess(
         () -> Component.translatable("commands.worldborder.damage.buffer.success", String.format(Locale.ROOT, "%.2f", arg1_m7a798971e05e9744)), true
      );
      return (int)arg1_m7a798971e05e9744;
   }
}
