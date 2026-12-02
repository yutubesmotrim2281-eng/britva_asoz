package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public class DamageCommand {
   private static final SimpleCommandExceptionType ERROR_INVULNERABLE = new SimpleCommandExceptionType(Component.translatable("commands.damage.invulnerable"));

   private static int damage(
      CommandSourceStack arg0_m7b1ea21a4ca3b3f4, Entity arg1_m7b1ea21a4ca3b3f4, float arg2_m7b1ea21a4ca3b3f4, DamageSource arg3_m7b1ea21a4ca3b3f4
   ) throws CommandSyntaxException {
      if (arg1_m7b1ea21a4ca3b3f4.hurtServer(arg0_m7b1ea21a4ca3b3f4.getLevel(), arg3_m7b1ea21a4ca3b3f4, arg2_m7b1ea21a4ca3b3f4)) {
         arg0_m7b1ea21a4ca3b3f4.sendSuccess(
            () -> Component.translatable("commands.damage.success", arg2_m7b1ea21a4ca3b3f4, arg1_m7b1ea21a4ca3b3f4.getDisplayName()), true
         );
         return 1;
      } else {
         throw ERROR_INVULNERABLE.create();
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m32127c9676cdf5f8, CommandBuildContext arg1_m32127c9676cdf5f8) {
      arg0_m32127c9676cdf5f8.register(
         Commands.literal("damage")
            .requires(arg0_m0e7f9e6a58cf0eaa -> arg0_m0e7f9e6a58cf0eaa.hasPermission(2))
            .then(
               Commands.argument("target", EntityArgument.entity())
                  .then(
                     Commands.argument("amount", FloatArgumentType.floatArg(0.0F))
                        .executes(
                           arg0_m0cb5a912e9d563d5 -> damage(
                              arg0_m0cb5a912e9d563d5.getSource(),
                              EntityArgument.getEntity(arg0_m0cb5a912e9d563d5, "target"),
                              FloatArgumentType.getFloat(arg0_m0cb5a912e9d563d5, "amount"),
                              arg0_m0cb5a912e9d563d5.getSource().getLevel().damageSources().generic()
                           )
                        )
                        .then(
                           Commands.argument("damageType", ResourceArgument.resource(arg1_m32127c9676cdf5f8, Registries.DAMAGE_TYPE))
                              .executes(
                                 arg0_mf52ba3368e459733 -> damage(
                                    arg0_mf52ba3368e459733.getSource(),
                                    EntityArgument.getEntity(arg0_mf52ba3368e459733, "target"),
                                    FloatArgumentType.getFloat(arg0_mf52ba3368e459733, "amount"),
                                    new DamageSource(ResourceArgument.getResource(arg0_mf52ba3368e459733, "damageType", Registries.DAMAGE_TYPE))
                                 )
                              )
                              .then(
                                 Commands.literal("at")
                                    .then(
                                       Commands.argument("location", Vec3Argument.vec3())
                                          .executes(
                                             arg0_m1bee0a78dcd21453 -> damage(
                                                arg0_m1bee0a78dcd21453.getSource(),
                                                EntityArgument.getEntity(arg0_m1bee0a78dcd21453, "target"),
                                                FloatArgumentType.getFloat(arg0_m1bee0a78dcd21453, "amount"),
                                                new DamageSource(
                                                   ResourceArgument.getResource(arg0_m1bee0a78dcd21453, "damageType", Registries.DAMAGE_TYPE),
                                                   Vec3Argument.getVec3(arg0_m1bee0a78dcd21453, "location")
                                                )
                                             )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("by")
                                    .then(
                                       Commands.argument("entity", EntityArgument.entity())
                                          .executes(
                                             arg0_m72e43cacf5890a16 -> damage(
                                                arg0_m72e43cacf5890a16.getSource(),
                                                EntityArgument.getEntity(arg0_m72e43cacf5890a16, "target"),
                                                FloatArgumentType.getFloat(arg0_m72e43cacf5890a16, "amount"),
                                                new DamageSource(
                                                   ResourceArgument.getResource(arg0_m72e43cacf5890a16, "damageType", Registries.DAMAGE_TYPE),
                                                   EntityArgument.getEntity(arg0_m72e43cacf5890a16, "entity")
                                                )
                                             )
                                          )
                                          .then(
                                             Commands.literal("from")
                                                .then(
                                                   Commands.argument("cause", EntityArgument.entity())
                                                      .executes(
                                                         arg0_m7a49aefe43d4e008 -> damage(
                                                            arg0_m7a49aefe43d4e008.getSource(),
                                                            EntityArgument.getEntity(arg0_m7a49aefe43d4e008, "target"),
                                                            FloatArgumentType.getFloat(arg0_m7a49aefe43d4e008, "amount"),
                                                            new DamageSource(
                                                               ResourceArgument.getResource(arg0_m7a49aefe43d4e008, "damageType", Registries.DAMAGE_TYPE),
                                                               EntityArgument.getEntity(arg0_m7a49aefe43d4e008, "entity"),
                                                               EntityArgument.getEntity(arg0_m7a49aefe43d4e008, "cause")
                                                            )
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
}
