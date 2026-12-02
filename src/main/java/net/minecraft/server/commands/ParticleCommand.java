package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class ParticleCommand {
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.particle.failed"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mf194082e14b7c261, CommandBuildContext arg1_mf194082e14b7c261) {
      arg0_mf194082e14b7c261.register(
         Commands.literal("particle")
            .requires(arg0_m2dfffb74a42f401a -> arg0_m2dfffb74a42f401a.hasPermission(2))
            .then(
               Commands.argument("name", ParticleArgument.particle(arg1_mf194082e14b7c261))
                  .executes(
                     arg0_m9ae55d3a5ea3ec86 -> sendParticles(
                        arg0_m9ae55d3a5ea3ec86.getSource(),
                        ParticleArgument.getParticle(arg0_m9ae55d3a5ea3ec86, "name"),
                        arg0_m9ae55d3a5ea3ec86.getSource().getPosition(),
                        Vec3.ZERO,
                        0.0F,
                        0,
                        false,
                        arg0_m9ae55d3a5ea3ec86.getSource().getServer().getPlayerList().getPlayers()
                     )
                  )
                  .then(
                     Commands.argument("pos", Vec3Argument.vec3())
                        .executes(
                           arg0_m78c3fe410eee8cb3 -> sendParticles(
                              arg0_m78c3fe410eee8cb3.getSource(),
                              ParticleArgument.getParticle(arg0_m78c3fe410eee8cb3, "name"),
                              Vec3Argument.getVec3(arg0_m78c3fe410eee8cb3, "pos"),
                              Vec3.ZERO,
                              0.0F,
                              0,
                              false,
                              arg0_m78c3fe410eee8cb3.getSource().getServer().getPlayerList().getPlayers()
                           )
                        )
                        .then(
                           Commands.argument("delta", Vec3Argument.vec3(false))
                              .then(
                                 Commands.argument("speed", FloatArgumentType.floatArg(0.0F))
                                    .then(
                                       Commands.argument("count", IntegerArgumentType.integer(0))
                                          .executes(
                                             arg0_m084d4f386fb27b91 -> sendParticles(
                                                arg0_m084d4f386fb27b91.getSource(),
                                                ParticleArgument.getParticle(arg0_m084d4f386fb27b91, "name"),
                                                Vec3Argument.getVec3(arg0_m084d4f386fb27b91, "pos"),
                                                Vec3Argument.getVec3(arg0_m084d4f386fb27b91, "delta"),
                                                FloatArgumentType.getFloat(arg0_m084d4f386fb27b91, "speed"),
                                                IntegerArgumentType.getInteger(arg0_m084d4f386fb27b91, "count"),
                                                false,
                                                arg0_m084d4f386fb27b91.getSource().getServer().getPlayerList().getPlayers()
                                             )
                                          )
                                          .then(
                                             Commands.literal("force")
                                                .executes(
                                                   arg0_mb4713f8383555e98 -> sendParticles(
                                                      arg0_mb4713f8383555e98.getSource(),
                                                      ParticleArgument.getParticle(arg0_mb4713f8383555e98, "name"),
                                                      Vec3Argument.getVec3(arg0_mb4713f8383555e98, "pos"),
                                                      Vec3Argument.getVec3(arg0_mb4713f8383555e98, "delta"),
                                                      FloatArgumentType.getFloat(arg0_mb4713f8383555e98, "speed"),
                                                      IntegerArgumentType.getInteger(arg0_mb4713f8383555e98, "count"),
                                                      true,
                                                      arg0_mb4713f8383555e98.getSource().getServer().getPlayerList().getPlayers()
                                                   )
                                                )
                                                .then(
                                                   Commands.argument("viewers", EntityArgument.players())
                                                      .executes(
                                                         arg0_m57530f793e564455 -> sendParticles(
                                                            arg0_m57530f793e564455.getSource(),
                                                            ParticleArgument.getParticle(arg0_m57530f793e564455, "name"),
                                                            Vec3Argument.getVec3(arg0_m57530f793e564455, "pos"),
                                                            Vec3Argument.getVec3(arg0_m57530f793e564455, "delta"),
                                                            FloatArgumentType.getFloat(arg0_m57530f793e564455, "speed"),
                                                            IntegerArgumentType.getInteger(arg0_m57530f793e564455, "count"),
                                                            true,
                                                            EntityArgument.getPlayers(arg0_m57530f793e564455, "viewers")
                                                         )
                                                      )
                                                )
                                          )
                                          .then(
                                             Commands.literal("normal")
                                                .executes(
                                                   arg0_m4b8b0e6ad318d3d4 -> sendParticles(
                                                      arg0_m4b8b0e6ad318d3d4.getSource(),
                                                      ParticleArgument.getParticle(arg0_m4b8b0e6ad318d3d4, "name"),
                                                      Vec3Argument.getVec3(arg0_m4b8b0e6ad318d3d4, "pos"),
                                                      Vec3Argument.getVec3(arg0_m4b8b0e6ad318d3d4, "delta"),
                                                      FloatArgumentType.getFloat(arg0_m4b8b0e6ad318d3d4, "speed"),
                                                      IntegerArgumentType.getInteger(arg0_m4b8b0e6ad318d3d4, "count"),
                                                      false,
                                                      arg0_m4b8b0e6ad318d3d4.getSource().getServer().getPlayerList().getPlayers()
                                                   )
                                                )
                                                .then(
                                                   Commands.argument("viewers", EntityArgument.players())
                                                      .executes(
                                                         arg0_me6cd53819547f558 -> sendParticles(
                                                            arg0_me6cd53819547f558.getSource(),
                                                            ParticleArgument.getParticle(arg0_me6cd53819547f558, "name"),
                                                            Vec3Argument.getVec3(arg0_me6cd53819547f558, "pos"),
                                                            Vec3Argument.getVec3(arg0_me6cd53819547f558, "delta"),
                                                            FloatArgumentType.getFloat(arg0_me6cd53819547f558, "speed"),
                                                            IntegerArgumentType.getInteger(arg0_me6cd53819547f558, "count"),
                                                            false,
                                                            EntityArgument.getPlayers(arg0_me6cd53819547f558, "viewers")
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

   private static int sendParticles(
      CommandSourceStack arg0_m2e5ea77412061a9b,
      ParticleOptions arg1_m2e5ea77412061a9b,
      Vec3 arg2_m2e5ea77412061a9b,
      Vec3 arg3_m2e5ea77412061a9b,
      float arg4_m2e5ea77412061a9b,
      int arg5_m2e5ea77412061a9b,
      boolean arg6_m2e5ea77412061a9b,
      Collection<ServerPlayer> arg7_m2e5ea77412061a9b
   ) throws CommandSyntaxException {
      int local8_1_m2e5ea77412061a9b = 0;

      for (ServerPlayer local10_3_m2e5ea77412061a9b : arg7_m2e5ea77412061a9b) {
         if (arg0_m2e5ea77412061a9b.getLevel()
            .sendParticles(
               local10_3_m2e5ea77412061a9b,
               arg1_m2e5ea77412061a9b,
               arg6_m2e5ea77412061a9b,
               false,
               arg2_m2e5ea77412061a9b.x,
               arg2_m2e5ea77412061a9b.y,
               arg2_m2e5ea77412061a9b.z,
               arg5_m2e5ea77412061a9b,
               arg3_m2e5ea77412061a9b.x,
               arg3_m2e5ea77412061a9b.y,
               arg3_m2e5ea77412061a9b.z,
               arg4_m2e5ea77412061a9b
            )) {
            local8_1_m2e5ea77412061a9b++;
         }
      }

      if (local8_1_m2e5ea77412061a9b == 0) {
         throw ERROR_FAILED.create();
      }

      arg0_m2e5ea77412061a9b.sendSuccess(
         () -> Component.translatable("commands.particle.success", BuiltInRegistries.PARTICLE_TYPE.getKey(arg1_m2e5ea77412061a9b.getType()).toString()), true
      );
      return local8_1_m2e5ea77412061a9b;
   }
}
