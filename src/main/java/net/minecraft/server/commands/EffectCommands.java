package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class EffectCommands {
   private static final SimpleCommandExceptionType ERROR_GIVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.effect.give.failed"));
   private static final SimpleCommandExceptionType ERROR_CLEAR_EVERYTHING_FAILED = new SimpleCommandExceptionType(
      Component.translatable("commands.effect.clear.everything.failed")
   );
   private static final SimpleCommandExceptionType ERROR_CLEAR_SPECIFIC_FAILED = new SimpleCommandExceptionType(
      Component.translatable("commands.effect.clear.specific.failed")
   );

   private static int clearEffect(
      CommandSourceStack arg0_m02d4d7ddbb41de87, Collection<? extends Entity> arg1_m02d4d7ddbb41de87, Holder<MobEffect> arg2_m02d4d7ddbb41de87
   ) throws CommandSyntaxException {
      MobEffect local3_1_m02d4d7ddbb41de87 = arg2_m02d4d7ddbb41de87.value();
      int local4_2_m02d4d7ddbb41de87 = 0;

      for (Entity local6_4_m02d4d7ddbb41de87 : arg1_m02d4d7ddbb41de87) {
         if (local6_4_m02d4d7ddbb41de87 instanceof LivingEntity && ((LivingEntity)local6_4_m02d4d7ddbb41de87).removeEffect(arg2_m02d4d7ddbb41de87)) {
            local4_2_m02d4d7ddbb41de87++;
         }
      }

      if (local4_2_m02d4d7ddbb41de87 == 0) {
         throw ERROR_CLEAR_SPECIFIC_FAILED.create();
      }

      if (arg1_m02d4d7ddbb41de87.size() == 1) {
         arg0_m02d4d7ddbb41de87.sendSuccess(
            () -> Component.translatable(
               "commands.effect.clear.specific.success.single",
               local3_1_m02d4d7ddbb41de87.getDisplayName(),
               arg1_m02d4d7ddbb41de87.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_m02d4d7ddbb41de87.sendSuccess(
            () -> Component.translatable(
               "commands.effect.clear.specific.success.multiple", local3_1_m02d4d7ddbb41de87.getDisplayName(), arg1_m02d4d7ddbb41de87.size()
            ),
            true
         );
      }

      return local4_2_m02d4d7ddbb41de87;
   }

   private static int clearEffects(CommandSourceStack arg0_m61d1ceb4e49b1cb0, Collection<? extends Entity> arg1_m61d1ceb4e49b1cb0) throws CommandSyntaxException {
      int local2_1_m61d1ceb4e49b1cb0 = 0;

      for (Entity local4_3_m61d1ceb4e49b1cb0 : arg1_m61d1ceb4e49b1cb0) {
         if (local4_3_m61d1ceb4e49b1cb0 instanceof LivingEntity && ((LivingEntity)local4_3_m61d1ceb4e49b1cb0).removeAllEffects()) {
            local2_1_m61d1ceb4e49b1cb0++;
         }
      }

      if (local2_1_m61d1ceb4e49b1cb0 == 0) {
         throw ERROR_CLEAR_EVERYTHING_FAILED.create();
      }

      if (arg1_m61d1ceb4e49b1cb0.size() == 1) {
         arg0_m61d1ceb4e49b1cb0.sendSuccess(
            () -> Component.translatable("commands.effect.clear.everything.success.single", arg1_m61d1ceb4e49b1cb0.iterator().next().getDisplayName()), true
         );
      } else {
         arg0_m61d1ceb4e49b1cb0.sendSuccess(
            () -> Component.translatable("commands.effect.clear.everything.success.multiple", arg1_m61d1ceb4e49b1cb0.size()), true
         );
      }

      return local2_1_m61d1ceb4e49b1cb0;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mc67e7b2f6f36ccc0, CommandBuildContext arg1_mc67e7b2f6f36ccc0) {
      arg0_mc67e7b2f6f36ccc0.register(
         Commands.literal("effect")
            .requires(arg0_m65711399b413fb67 -> arg0_m65711399b413fb67.hasPermission(2))
            .then(
               Commands.literal("clear")
                  .executes(
                     arg0_ma7b545e6d30340de -> clearEffects(
                        arg0_ma7b545e6d30340de.getSource(), ImmutableList.of(arg0_ma7b545e6d30340de.getSource().getEntityOrException())
                     )
                  )
                  .then(
                     Commands.argument("targets", EntityArgument.entities())
                        .executes(
                           arg0_m69c0d9703f8ba992 -> clearEffects(
                              arg0_m69c0d9703f8ba992.getSource(), EntityArgument.getEntities(arg0_m69c0d9703f8ba992, "targets")
                           )
                        )
                        .then(
                           Commands.argument("effect", ResourceArgument.resource(arg1_mc67e7b2f6f36ccc0, Registries.MOB_EFFECT))
                              .executes(
                                 arg0_m780270a6e6b1fb11 -> clearEffect(
                                    arg0_m780270a6e6b1fb11.getSource(),
                                    EntityArgument.getEntities(arg0_m780270a6e6b1fb11, "targets"),
                                    ResourceArgument.getMobEffect(arg0_m780270a6e6b1fb11, "effect")
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("give")
                  .then(
                     Commands.argument("targets", EntityArgument.entities())
                        .then(
                           Commands.argument("effect", ResourceArgument.resource(arg1_mc67e7b2f6f36ccc0, Registries.MOB_EFFECT))
                              .executes(
                                 arg0_mada8bd98cb1d07dd -> giveEffect(
                                    arg0_mada8bd98cb1d07dd.getSource(),
                                    EntityArgument.getEntities(arg0_mada8bd98cb1d07dd, "targets"),
                                    ResourceArgument.getMobEffect(arg0_mada8bd98cb1d07dd, "effect"),
                                    null,
                                    0,
                                    true
                                 )
                              )
                              .then(
                                 Commands.argument("seconds", IntegerArgumentType.integer(1, 1000000))
                                    .executes(
                                       arg0_m19941484a8609048 -> giveEffect(
                                          arg0_m19941484a8609048.getSource(),
                                          EntityArgument.getEntities(arg0_m19941484a8609048, "targets"),
                                          ResourceArgument.getMobEffect(arg0_m19941484a8609048, "effect"),
                                          IntegerArgumentType.getInteger(arg0_m19941484a8609048, "seconds"),
                                          0,
                                          true
                                       )
                                    )
                                    .then(
                                       Commands.argument("amplifier", IntegerArgumentType.integer(0, 255))
                                          .executes(
                                             arg0_mf60cd6a15858a28d -> giveEffect(
                                                arg0_mf60cd6a15858a28d.getSource(),
                                                EntityArgument.getEntities(arg0_mf60cd6a15858a28d, "targets"),
                                                ResourceArgument.getMobEffect(arg0_mf60cd6a15858a28d, "effect"),
                                                IntegerArgumentType.getInteger(arg0_mf60cd6a15858a28d, "seconds"),
                                                IntegerArgumentType.getInteger(arg0_mf60cd6a15858a28d, "amplifier"),
                                                true
                                             )
                                          )
                                          .then(
                                             Commands.argument("hideParticles", BoolArgumentType.bool())
                                                .executes(
                                                   arg0_md9cffa6ac1fee9de -> giveEffect(
                                                      arg0_md9cffa6ac1fee9de.getSource(),
                                                      EntityArgument.getEntities(arg0_md9cffa6ac1fee9de, "targets"),
                                                      ResourceArgument.getMobEffect(arg0_md9cffa6ac1fee9de, "effect"),
                                                      IntegerArgumentType.getInteger(arg0_md9cffa6ac1fee9de, "seconds"),
                                                      IntegerArgumentType.getInteger(arg0_md9cffa6ac1fee9de, "amplifier"),
                                                      !BoolArgumentType.getBool(arg0_md9cffa6ac1fee9de, "hideParticles")
                                                   )
                                                )
                                          )
                                    )
                              )
                              .then(
                                 Commands.literal("infinite")
                                    .executes(
                                       arg0_m5bf9e48df667d530 -> giveEffect(
                                          arg0_m5bf9e48df667d530.getSource(),
                                          EntityArgument.getEntities(arg0_m5bf9e48df667d530, "targets"),
                                          ResourceArgument.getMobEffect(arg0_m5bf9e48df667d530, "effect"),
                                          -1,
                                          0,
                                          true
                                       )
                                    )
                                    .then(
                                       Commands.argument("amplifier", IntegerArgumentType.integer(0, 255))
                                          .executes(
                                             arg0_m02332dc0495291f1 -> giveEffect(
                                                arg0_m02332dc0495291f1.getSource(),
                                                EntityArgument.getEntities(arg0_m02332dc0495291f1, "targets"),
                                                ResourceArgument.getMobEffect(arg0_m02332dc0495291f1, "effect"),
                                                -1,
                                                IntegerArgumentType.getInteger(arg0_m02332dc0495291f1, "amplifier"),
                                                true
                                             )
                                          )
                                          .then(
                                             Commands.argument("hideParticles", BoolArgumentType.bool())
                                                .executes(
                                                   arg0_m5138335682d325d4 -> giveEffect(
                                                      arg0_m5138335682d325d4.getSource(),
                                                      EntityArgument.getEntities(arg0_m5138335682d325d4, "targets"),
                                                      ResourceArgument.getMobEffect(arg0_m5138335682d325d4, "effect"),
                                                      -1,
                                                      IntegerArgumentType.getInteger(arg0_m5138335682d325d4, "amplifier"),
                                                      !BoolArgumentType.getBool(arg0_m5138335682d325d4, "hideParticles")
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

   private static int giveEffect(
      CommandSourceStack arg0_mf3128176146cbe58,
      Collection<? extends Entity> arg1_mf3128176146cbe58,
      Holder<MobEffect> arg2_mf3128176146cbe58,
      @Nullable Integer arg3_mf3128176146cbe58,
      int arg4_mf3128176146cbe58,
      boolean arg5_mf3128176146cbe58
   ) throws CommandSyntaxException {
      MobEffect local6_1_mf3128176146cbe58 = arg2_mf3128176146cbe58.value();
      int local7_2_mf3128176146cbe58 = 0;
      int local8_3_mf3128176146cbe58;
      if (arg3_mf3128176146cbe58 != null) {
         if (local6_1_mf3128176146cbe58.isInstantenous()) {
            local8_3_mf3128176146cbe58 = arg3_mf3128176146cbe58;
         } else if (arg3_mf3128176146cbe58 == -1) {
            local8_3_mf3128176146cbe58 = -1;
         } else {
            local8_3_mf3128176146cbe58 = arg3_mf3128176146cbe58 * 20;
         }
      } else if (local6_1_mf3128176146cbe58.isInstantenous()) {
         local8_3_mf3128176146cbe58 = 1;
      } else {
         local8_3_mf3128176146cbe58 = 600;
      }

      for (Entity local10_13_mf3128176146cbe58 : arg1_mf3128176146cbe58) {
         if (local10_13_mf3128176146cbe58 instanceof LivingEntity) {
            MobEffectInstance local11_14_mf3128176146cbe58 = new MobEffectInstance(
               arg2_mf3128176146cbe58, local8_3_mf3128176146cbe58, arg4_mf3128176146cbe58, false, arg5_mf3128176146cbe58
            );
            if (((LivingEntity)local10_13_mf3128176146cbe58).addEffect(local11_14_mf3128176146cbe58, arg0_mf3128176146cbe58.getEntity())) {
               local7_2_mf3128176146cbe58++;
            }
         }
      }

      if (local7_2_mf3128176146cbe58 == 0) {
         throw ERROR_GIVE_FAILED.create();
      }

      if (arg1_mf3128176146cbe58.size() == 1) {
         arg0_mf3128176146cbe58.sendSuccess(
            () -> Component.translatable(
               "commands.effect.give.success.single",
               local6_1_mf3128176146cbe58.getDisplayName(),
               arg1_mf3128176146cbe58.iterator().next().getDisplayName(),
               local8_3_mf3128176146cbe58 / 20
            ),
            true
         );
      } else {
         arg0_mf3128176146cbe58.sendSuccess(
            () -> Component.translatable(
               "commands.effect.give.success.multiple",
               local6_1_mf3128176146cbe58.getDisplayName(),
               arg1_mf3128176146cbe58.size(),
               local8_3_mf3128176146cbe58 / 20
            ),
            true
         );
      }

      return local7_2_mf3128176146cbe58;
   }
}
