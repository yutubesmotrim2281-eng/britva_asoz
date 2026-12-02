package net.minecraft.server.commands;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic4CommandExceptionType;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.scores.Team;

public class SpreadPlayersCommand {
   private static final int MAX_ITERATION_COUNT = 10000;
   private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_TEAMS = new Dynamic4CommandExceptionType(
      (arg0_m85ee734bd45ce996, arg1_m85ee734bd45ce996, arg2_m85ee734bd45ce996, arg3_m85ee734bd45ce996) -> Component.translatableEscape(
         "commands.spreadplayers.failed.teams", arg0_m85ee734bd45ce996, arg1_m85ee734bd45ce996, arg2_m85ee734bd45ce996, arg3_m85ee734bd45ce996
      )
   );
   private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_ENTITIES = new Dynamic4CommandExceptionType(
      (arg0_md55fa3a04b197028, arg1_md55fa3a04b197028, arg2_md55fa3a04b197028, arg3_md55fa3a04b197028) -> Component.translatableEscape(
         "commands.spreadplayers.failed.entities", arg0_md55fa3a04b197028, arg1_md55fa3a04b197028, arg2_md55fa3a04b197028, arg3_md55fa3a04b197028
      )
   );
   private static final Dynamic2CommandExceptionType ERROR_INVALID_MAX_HEIGHT = new Dynamic2CommandExceptionType(
      (arg0_mc3d8814b8e6e90aa, arg1_mc3d8814b8e6e90aa) -> Component.translatableEscape(
         "commands.spreadplayers.failed.invalid.height", arg0_mc3d8814b8e6e90aa, arg1_mc3d8814b8e6e90aa
      )
   );

   private static int getNumberOfTeams(Collection<? extends Entity> arg0_m0422f4b465582857) {
      Set<Team> local1_1_m0422f4b465582857 = Sets.newHashSet();

      for (Entity local3_3_m0422f4b465582857 : arg0_m0422f4b465582857) {
         if (local3_3_m0422f4b465582857 instanceof Player) {
            local1_1_m0422f4b465582857.add(local3_3_m0422f4b465582857.getTeam());
         } else {
            local1_1_m0422f4b465582857.add(null);
         }
      }

      return local1_1_m0422f4b465582857.size();
   }

   private static SpreadPlayersCommand.Position[] createInitialPositions(
      RandomSource arg0_m75c573566b6a914a,
      int arg1_m75c573566b6a914a,
      double arg2_m75c573566b6a914a,
      double arg3_m75c573566b6a914a,
      double arg4_m75c573566b6a914a,
      double arg5_m75c573566b6a914a
   ) {
      SpreadPlayersCommand.Position[] local10_1_m75c573566b6a914a = new SpreadPlayersCommand.Position[arg1_m75c573566b6a914a];

      for (int local11_2_m75c573566b6a914a = 0; local11_2_m75c573566b6a914a < local10_1_m75c573566b6a914a.length; local11_2_m75c573566b6a914a++) {
         SpreadPlayersCommand.Position local12_3_m75c573566b6a914a = new SpreadPlayersCommand.Position();
         local12_3_m75c573566b6a914a.randomize(
            arg0_m75c573566b6a914a, arg2_m75c573566b6a914a, arg3_m75c573566b6a914a, arg4_m75c573566b6a914a, arg5_m75c573566b6a914a
         );
         local10_1_m75c573566b6a914a[local11_2_m75c573566b6a914a] = local12_3_m75c573566b6a914a;
      }

      return local10_1_m75c573566b6a914a;
   }

   private static int spreadPlayers(
      CommandSourceStack arg0_m165e4f156648fae7,
      Vec2 arg1_m165e4f156648fae7,
      float arg2_m165e4f156648fae7,
      float arg3_m165e4f156648fae7,
      int arg4_m165e4f156648fae7,
      boolean arg5_m165e4f156648fae7,
      Collection<? extends Entity> arg6_m165e4f156648fae7
   ) throws CommandSyntaxException {
      ServerLevel local7_1_m165e4f156648fae7 = arg0_m165e4f156648fae7.getLevel();
      int local8_2_m165e4f156648fae7 = local7_1_m165e4f156648fae7.getMinY();
      if (arg4_m165e4f156648fae7 < local8_2_m165e4f156648fae7) {
         throw ERROR_INVALID_MAX_HEIGHT.create(arg4_m165e4f156648fae7, local8_2_m165e4f156648fae7);
      }

      RandomSource local9_4_m165e4f156648fae7 = RandomSource.create();
      double local10_5_m165e4f156648fae7 = arg1_m165e4f156648fae7.x - arg3_m165e4f156648fae7;
      double local12_6_m165e4f156648fae7 = arg1_m165e4f156648fae7.y - arg3_m165e4f156648fae7;
      double local14_7_m165e4f156648fae7 = arg1_m165e4f156648fae7.x + arg3_m165e4f156648fae7;
      double local16_8_m165e4f156648fae7 = arg1_m165e4f156648fae7.y + arg3_m165e4f156648fae7;
      SpreadPlayersCommand.Position[] local18_11_m165e4f156648fae7 = createInitialPositions(
         local9_4_m165e4f156648fae7,
         arg5_m165e4f156648fae7 ? getNumberOfTeams(arg6_m165e4f156648fae7) : arg6_m165e4f156648fae7.size(),
         local10_5_m165e4f156648fae7,
         local12_6_m165e4f156648fae7,
         local14_7_m165e4f156648fae7,
         local16_8_m165e4f156648fae7
      );
      spreadPositions(
         arg1_m165e4f156648fae7,
         arg2_m165e4f156648fae7,
         local7_1_m165e4f156648fae7,
         local9_4_m165e4f156648fae7,
         local10_5_m165e4f156648fae7,
         local12_6_m165e4f156648fae7,
         local14_7_m165e4f156648fae7,
         local16_8_m165e4f156648fae7,
         arg4_m165e4f156648fae7,
         local18_11_m165e4f156648fae7,
         arg5_m165e4f156648fae7
      );
      double local19_12_m165e4f156648fae7 = setPlayerPositions(
         arg6_m165e4f156648fae7, local7_1_m165e4f156648fae7, local18_11_m165e4f156648fae7, arg4_m165e4f156648fae7, arg5_m165e4f156648fae7
      );
      arg0_m165e4f156648fae7.sendSuccess(
         () -> Component.translatable(
            "commands.spreadplayers.success." + (arg5_m165e4f156648fae7 ? "teams" : "entities"),
            local18_11_m165e4f156648fae7.length,
            arg1_m165e4f156648fae7.x,
            arg1_m165e4f156648fae7.y,
            String.format(Locale.ROOT, "%.2f", local19_12_m165e4f156648fae7)
         ),
         true
      );
      return local18_11_m165e4f156648fae7.length;
   }

   private static void spreadPositions(
      Vec2 arg0_m7b35b02275400ae3,
      double arg1_m7b35b02275400ae3,
      ServerLevel arg2_m7b35b02275400ae3,
      RandomSource arg3_m7b35b02275400ae3,
      double arg4_m7b35b02275400ae3,
      double arg5_m7b35b02275400ae3,
      double arg6_m7b35b02275400ae3,
      double arg7_m7b35b02275400ae3,
      int arg8_m7b35b02275400ae3,
      SpreadPlayersCommand.Position[] arg9_m7b35b02275400ae3,
      boolean arg10_m7b35b02275400ae3
   ) throws CommandSyntaxException {
      boolean local16_1_m7b35b02275400ae3 = true;
      double local17_2_m7b35b02275400ae3 = Float.MAX_VALUE;

      int local19_3_m7b35b02275400ae3;
      for (local19_3_m7b35b02275400ae3 = 0; local19_3_m7b35b02275400ae3 < 10000 && local16_1_m7b35b02275400ae3; local19_3_m7b35b02275400ae3++) {
         local16_1_m7b35b02275400ae3 = false;
         local17_2_m7b35b02275400ae3 = Float.MAX_VALUE;

         for (int local20_4_m7b35b02275400ae3 = 0; local20_4_m7b35b02275400ae3 < arg9_m7b35b02275400ae3.length; local20_4_m7b35b02275400ae3++) {
            SpreadPlayersCommand.Position local21_5_m7b35b02275400ae3 = arg9_m7b35b02275400ae3[local20_4_m7b35b02275400ae3];
            int local22_6_m7b35b02275400ae3 = 0;
            SpreadPlayersCommand.Position local23_7_m7b35b02275400ae3 = new SpreadPlayersCommand.Position();

            for (int local24_8_m7b35b02275400ae3 = 0; local24_8_m7b35b02275400ae3 < arg9_m7b35b02275400ae3.length; local24_8_m7b35b02275400ae3++) {
               if (local20_4_m7b35b02275400ae3 != local24_8_m7b35b02275400ae3) {
                  SpreadPlayersCommand.Position local25_9_m7b35b02275400ae3 = arg9_m7b35b02275400ae3[local24_8_m7b35b02275400ae3];
                  double local26_10_m7b35b02275400ae3 = local21_5_m7b35b02275400ae3.dist(local25_9_m7b35b02275400ae3);
                  local17_2_m7b35b02275400ae3 = Math.min(local26_10_m7b35b02275400ae3, local17_2_m7b35b02275400ae3);
                  if (local26_10_m7b35b02275400ae3 < arg1_m7b35b02275400ae3) {
                     local22_6_m7b35b02275400ae3++;
                     local23_7_m7b35b02275400ae3.x = local23_7_m7b35b02275400ae3.x + (local25_9_m7b35b02275400ae3.x - local21_5_m7b35b02275400ae3.x);
                     local23_7_m7b35b02275400ae3.z = local23_7_m7b35b02275400ae3.z + (local25_9_m7b35b02275400ae3.z - local21_5_m7b35b02275400ae3.z);
                  }
               }
            }

            if (local22_6_m7b35b02275400ae3 > 0) {
               local23_7_m7b35b02275400ae3.x /= local22_6_m7b35b02275400ae3;
               local23_7_m7b35b02275400ae3.z /= local22_6_m7b35b02275400ae3;
               double local24_13_m7b35b02275400ae3 = local23_7_m7b35b02275400ae3.getLength();
               if (local24_13_m7b35b02275400ae3 > 0.0) {
                  local23_7_m7b35b02275400ae3.normalize();
                  local21_5_m7b35b02275400ae3.moveAway(local23_7_m7b35b02275400ae3);
               } else {
                  local21_5_m7b35b02275400ae3.randomize(
                     arg3_m7b35b02275400ae3, arg4_m7b35b02275400ae3, arg5_m7b35b02275400ae3, arg6_m7b35b02275400ae3, arg7_m7b35b02275400ae3
                  );
               }

               local16_1_m7b35b02275400ae3 = true;
            }

            if (local21_5_m7b35b02275400ae3.clamp(arg4_m7b35b02275400ae3, arg5_m7b35b02275400ae3, arg6_m7b35b02275400ae3, arg7_m7b35b02275400ae3)) {
               local16_1_m7b35b02275400ae3 = true;
            }
         }

         if (!local16_1_m7b35b02275400ae3) {
            for (SpreadPlayersCommand.Position local23_20_m7b35b02275400ae3 : arg9_m7b35b02275400ae3) {
               if (!local23_20_m7b35b02275400ae3.isSafe(arg2_m7b35b02275400ae3, arg8_m7b35b02275400ae3)) {
                  local23_20_m7b35b02275400ae3.randomize(
                     arg3_m7b35b02275400ae3, arg4_m7b35b02275400ae3, arg5_m7b35b02275400ae3, arg6_m7b35b02275400ae3, arg7_m7b35b02275400ae3
                  );
                  local16_1_m7b35b02275400ae3 = true;
               }
            }
         }
      }

      if (local17_2_m7b35b02275400ae3 == Float.MAX_VALUE) {
         local17_2_m7b35b02275400ae3 = 0.0;
      }

      if (local19_3_m7b35b02275400ae3 >= 10000) {
         if (arg10_m7b35b02275400ae3) {
            throw ERROR_FAILED_TO_SPREAD_TEAMS.create(
               arg9_m7b35b02275400ae3.length,
               arg0_m7b35b02275400ae3.x,
               arg0_m7b35b02275400ae3.y,
               String.format(Locale.ROOT, "%.2f", local17_2_m7b35b02275400ae3)
            );
         } else {
            throw ERROR_FAILED_TO_SPREAD_ENTITIES.create(
               arg9_m7b35b02275400ae3.length,
               arg0_m7b35b02275400ae3.x,
               arg0_m7b35b02275400ae3.y,
               String.format(Locale.ROOT, "%.2f", local17_2_m7b35b02275400ae3)
            );
         }
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_ma5db6bf7935b8788) {
      arg0_ma5db6bf7935b8788.register(
         Commands.literal("spreadplayers")
            .requires(arg0_mdfd802a8252b2e4c -> arg0_mdfd802a8252b2e4c.hasPermission(2))
            .then(
               Commands.argument("center", Vec2Argument.vec2())
                  .then(
                     Commands.argument("spreadDistance", FloatArgumentType.floatArg(0.0F))
                        .then(
                           Commands.argument("maxRange", FloatArgumentType.floatArg(1.0F))
                              .then(
                                 Commands.argument("respectTeams", BoolArgumentType.bool())
                                    .then(
                                       Commands.argument("targets", EntityArgument.entities())
                                          .executes(
                                             arg0_mfa4429251c4231e3 -> spreadPlayers(
                                                arg0_mfa4429251c4231e3.getSource(),
                                                Vec2Argument.getVec2(arg0_mfa4429251c4231e3, "center"),
                                                FloatArgumentType.getFloat(arg0_mfa4429251c4231e3, "spreadDistance"),
                                                FloatArgumentType.getFloat(arg0_mfa4429251c4231e3, "maxRange"),
                                                arg0_mfa4429251c4231e3.getSource().getLevel().getMaxY() + 1,
                                                BoolArgumentType.getBool(arg0_mfa4429251c4231e3, "respectTeams"),
                                                EntityArgument.getEntities(arg0_mfa4429251c4231e3, "targets")
                                             )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("under")
                                    .then(
                                       Commands.argument("maxHeight", IntegerArgumentType.integer())
                                          .then(
                                             Commands.argument("respectTeams", BoolArgumentType.bool())
                                                .then(
                                                   Commands.argument("targets", EntityArgument.entities())
                                                      .executes(
                                                         arg0_m010a03bdc2eef7e7 -> spreadPlayers(
                                                            arg0_m010a03bdc2eef7e7.getSource(),
                                                            Vec2Argument.getVec2(arg0_m010a03bdc2eef7e7, "center"),
                                                            FloatArgumentType.getFloat(arg0_m010a03bdc2eef7e7, "spreadDistance"),
                                                            FloatArgumentType.getFloat(arg0_m010a03bdc2eef7e7, "maxRange"),
                                                            IntegerArgumentType.getInteger(arg0_m010a03bdc2eef7e7, "maxHeight"),
                                                            BoolArgumentType.getBool(arg0_m010a03bdc2eef7e7, "respectTeams"),
                                                            EntityArgument.getEntities(arg0_m010a03bdc2eef7e7, "targets")
                                                         )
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

   private static double setPlayerPositions(
      Collection<? extends Entity> arg0_m804e11d6cb99841c,
      ServerLevel arg1_m804e11d6cb99841c,
      SpreadPlayersCommand.Position[] arg2_m804e11d6cb99841c,
      int arg3_m804e11d6cb99841c,
      boolean arg4_m804e11d6cb99841c
   ) {
      double local5_1_m804e11d6cb99841c = 0.0;
      int local7_2_m804e11d6cb99841c = 0;
      Map<Team, SpreadPlayersCommand.Position> local8_3_m804e11d6cb99841c = Maps.newHashMap();

      for (Entity local10_5_m804e11d6cb99841c : arg0_m804e11d6cb99841c) {
         SpreadPlayersCommand.Position local11_10_m804e11d6cb99841c;
         if (arg4_m804e11d6cb99841c) {
            Team local12_8_m804e11d6cb99841c = local10_5_m804e11d6cb99841c instanceof Player ? local10_5_m804e11d6cb99841c.getTeam() : null;
            if (!local8_3_m804e11d6cb99841c.containsKey(local12_8_m804e11d6cb99841c)) {
               local8_3_m804e11d6cb99841c.put(local12_8_m804e11d6cb99841c, arg2_m804e11d6cb99841c[local7_2_m804e11d6cb99841c++]);
            }

            local11_10_m804e11d6cb99841c = local8_3_m804e11d6cb99841c.get(local12_8_m804e11d6cb99841c);
         } else {
            local11_10_m804e11d6cb99841c = arg2_m804e11d6cb99841c[local7_2_m804e11d6cb99841c++];
         }

         local10_5_m804e11d6cb99841c.teleportTo(
            arg1_m804e11d6cb99841c,
            Mth.floor(local11_10_m804e11d6cb99841c.x) + 0.5,
            local11_10_m804e11d6cb99841c.getSpawnY(arg1_m804e11d6cb99841c, arg3_m804e11d6cb99841c),
            Mth.floor(local11_10_m804e11d6cb99841c.z) + 0.5,
            Set.of(),
            local10_5_m804e11d6cb99841c.getYRot(),
            local10_5_m804e11d6cb99841c.getXRot(),
            true
         );
         double local12_13_m804e11d6cb99841c = Double.MAX_VALUE;

         for (SpreadPlayersCommand.Position local17_15_m804e11d6cb99841c : arg2_m804e11d6cb99841c) {
            if (local11_10_m804e11d6cb99841c != local17_15_m804e11d6cb99841c) {
               double local18_16_m804e11d6cb99841c = local11_10_m804e11d6cb99841c.dist(local17_15_m804e11d6cb99841c);
               local12_13_m804e11d6cb99841c = Math.min(local18_16_m804e11d6cb99841c, local12_13_m804e11d6cb99841c);
            }
         }

         local5_1_m804e11d6cb99841c += local12_13_m804e11d6cb99841c;
      }

      return arg0_m804e11d6cb99841c.size() < 2 ? 0.0 : local5_1_m804e11d6cb99841c / arg0_m804e11d6cb99841c.size();
   }

   static class Position {
      double x;
      double z;

      double getLength() {
         return Math.sqrt(this.x * this.x + this.z * this.z);
      }

      public boolean isSafe(BlockGetter arg0_m69184ef6df7f5451, int arg1_m69184ef6df7f5451) {
         BlockPos local3_1_m69184ef6df7f5451 = BlockPos.containing(this.x, this.getSpawnY(arg0_m69184ef6df7f5451, arg1_m69184ef6df7f5451) - 1, this.z);
         BlockState local4_2_m69184ef6df7f5451 = arg0_m69184ef6df7f5451.getBlockState(local3_1_m69184ef6df7f5451);
         return local3_1_m69184ef6df7f5451.getY() < arg1_m69184ef6df7f5451
            && !local4_2_m69184ef6df7f5451.liquid()
            && !local4_2_m69184ef6df7f5451.is(BlockTags.FIRE);
      }

      public int getSpawnY(BlockGetter arg0_mb0b64ad88c0c1aa6, int arg1_mb0b64ad88c0c1aa6) {
         BlockPos.MutableBlockPos local3_1_mb0b64ad88c0c1aa6 = new BlockPos.MutableBlockPos(this.x, arg1_mb0b64ad88c0c1aa6 + 1, this.z);
         boolean local4_2_mb0b64ad88c0c1aa6 = arg0_mb0b64ad88c0c1aa6.getBlockState(local3_1_mb0b64ad88c0c1aa6).isAir();
         local3_1_mb0b64ad88c0c1aa6.move(Direction.DOWN);
         boolean local5_3_mb0b64ad88c0c1aa6 = arg0_mb0b64ad88c0c1aa6.getBlockState(local3_1_mb0b64ad88c0c1aa6).isAir();

         while (local3_1_mb0b64ad88c0c1aa6.getY() > arg0_mb0b64ad88c0c1aa6.getMinY()) {
            local3_1_mb0b64ad88c0c1aa6.move(Direction.DOWN);
            boolean local6_4_mb0b64ad88c0c1aa6 = arg0_mb0b64ad88c0c1aa6.getBlockState(local3_1_mb0b64ad88c0c1aa6).isAir();
            if (!local6_4_mb0b64ad88c0c1aa6 && local5_3_mb0b64ad88c0c1aa6 && local4_2_mb0b64ad88c0c1aa6) {
               return local3_1_mb0b64ad88c0c1aa6.getY() + 1;
            }

            local4_2_mb0b64ad88c0c1aa6 = local5_3_mb0b64ad88c0c1aa6;
            local5_3_mb0b64ad88c0c1aa6 = local6_4_mb0b64ad88c0c1aa6;
         }

         return arg1_mb0b64ad88c0c1aa6 + 1;
      }

      public void moveAway(SpreadPlayersCommand.Position arg0_mbeb5e59a34df9441) {
         this.x = this.x - arg0_mbeb5e59a34df9441.x;
         this.z = this.z - arg0_mbeb5e59a34df9441.z;
      }

      public void randomize(
         RandomSource arg0_m4416fcb4247ecb18,
         double arg1_m4416fcb4247ecb18,
         double arg2_m4416fcb4247ecb18,
         double arg3_m4416fcb4247ecb18,
         double arg4_m4416fcb4247ecb18
      ) {
         this.x = Mth.nextDouble(arg0_m4416fcb4247ecb18, arg1_m4416fcb4247ecb18, arg3_m4416fcb4247ecb18);
         this.z = Mth.nextDouble(arg0_m4416fcb4247ecb18, arg2_m4416fcb4247ecb18, arg4_m4416fcb4247ecb18);
      }

      void normalize() {
         double local1_1_ma3e22e49192fdf74 = this.getLength();
         this.x /= local1_1_ma3e22e49192fdf74;
         this.z /= local1_1_ma3e22e49192fdf74;
      }

      double dist(SpreadPlayersCommand.Position arg0_m7106c1ea06013a5c) {
         double local2_1_m7106c1ea06013a5c = this.x - arg0_m7106c1ea06013a5c.x;
         double local4_2_m7106c1ea06013a5c = this.z - arg0_m7106c1ea06013a5c.z;
         return Math.sqrt(local2_1_m7106c1ea06013a5c * local2_1_m7106c1ea06013a5c + local4_2_m7106c1ea06013a5c * local4_2_m7106c1ea06013a5c);
      }

      public boolean clamp(double arg0_mae6ba0ac88fea191, double arg1_mae6ba0ac88fea191, double arg2_mae6ba0ac88fea191, double arg3_mae6ba0ac88fea191) {
         boolean local9_1_mae6ba0ac88fea191 = false;
         if (this.x < arg0_mae6ba0ac88fea191) {
            this.x = arg0_mae6ba0ac88fea191;
            local9_1_mae6ba0ac88fea191 = true;
         } else if (this.x > arg2_mae6ba0ac88fea191) {
            this.x = arg2_mae6ba0ac88fea191;
            local9_1_mae6ba0ac88fea191 = true;
         }

         if (this.z < arg1_mae6ba0ac88fea191) {
            this.z = arg1_mae6ba0ac88fea191;
            local9_1_mae6ba0ac88fea191 = true;
         } else if (this.z > arg3_mae6ba0ac88fea191) {
            this.z = arg3_mae6ba0ac88fea191;
            local9_1_mae6ba0ac88fea191 = true;
         }

         return local9_1_mae6ba0ac88fea191;
      }
   }
}
