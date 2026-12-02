package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class PlaySoundCommand {
   private static final SimpleCommandExceptionType ERROR_TOO_FAR = new SimpleCommandExceptionType(Component.translatable("commands.playsound.failed"));

   private static Collection<ServerPlayer> getCallingPlayerAsCollection(@Nullable ServerPlayer arg0_maccfeda39cf677d5) {
      return arg0_maccfeda39cf677d5 != null ? List.of(arg0_maccfeda39cf677d5) : List.of();
   }

   private static LiteralArgumentBuilder<CommandSourceStack> source(SoundSource arg0_md857b312cacf711b) {
      return Commands.literal(arg0_md857b312cacf711b.getName())
         .executes(
            arg1_mbf60b3a5786bce87 -> playSound(
               arg1_mbf60b3a5786bce87.getSource(),
               getCallingPlayerAsCollection(arg1_mbf60b3a5786bce87.getSource().getPlayer()),
               ResourceLocationArgument.getId(arg1_mbf60b3a5786bce87, "sound"),
               arg0_md857b312cacf711b,
               arg1_mbf60b3a5786bce87.getSource().getPosition(),
               1.0F,
               1.0F,
               0.0F
            )
         )
         .then(
            Commands.argument("targets", EntityArgument.players())
               .executes(
                  arg1_m70cf96563bda5d37 -> playSound(
                     arg1_m70cf96563bda5d37.getSource(),
                     EntityArgument.getPlayers(arg1_m70cf96563bda5d37, "targets"),
                     ResourceLocationArgument.getId(arg1_m70cf96563bda5d37, "sound"),
                     arg0_md857b312cacf711b,
                     arg1_m70cf96563bda5d37.getSource().getPosition(),
                     1.0F,
                     1.0F,
                     0.0F
                  )
               )
               .then(
                  Commands.argument("pos", Vec3Argument.vec3())
                     .executes(
                        arg1_m680eb38ed21f5df5 -> playSound(
                           arg1_m680eb38ed21f5df5.getSource(),
                           EntityArgument.getPlayers(arg1_m680eb38ed21f5df5, "targets"),
                           ResourceLocationArgument.getId(arg1_m680eb38ed21f5df5, "sound"),
                           arg0_md857b312cacf711b,
                           Vec3Argument.getVec3(arg1_m680eb38ed21f5df5, "pos"),
                           1.0F,
                           1.0F,
                           0.0F
                        )
                     )
                     .then(
                        Commands.argument("volume", FloatArgumentType.floatArg(0.0F))
                           .executes(
                              arg1_ma37911e1a1665322 -> playSound(
                                 arg1_ma37911e1a1665322.getSource(),
                                 EntityArgument.getPlayers(arg1_ma37911e1a1665322, "targets"),
                                 ResourceLocationArgument.getId(arg1_ma37911e1a1665322, "sound"),
                                 arg0_md857b312cacf711b,
                                 Vec3Argument.getVec3(arg1_ma37911e1a1665322, "pos"),
                                 arg1_ma37911e1a1665322.getArgument("volume", Float.class),
                                 1.0F,
                                 0.0F
                              )
                           )
                           .then(
                              Commands.argument("pitch", FloatArgumentType.floatArg(0.0F, 2.0F))
                                 .executes(
                                    arg1_ma59934676f909815 -> playSound(
                                       arg1_ma59934676f909815.getSource(),
                                       EntityArgument.getPlayers(arg1_ma59934676f909815, "targets"),
                                       ResourceLocationArgument.getId(arg1_ma59934676f909815, "sound"),
                                       arg0_md857b312cacf711b,
                                       Vec3Argument.getVec3(arg1_ma59934676f909815, "pos"),
                                       arg1_ma59934676f909815.getArgument("volume", Float.class),
                                       arg1_ma59934676f909815.getArgument("pitch", Float.class),
                                       0.0F
                                    )
                                 )
                                 .then(
                                    Commands.argument("minVolume", FloatArgumentType.floatArg(0.0F, 1.0F))
                                       .executes(
                                          arg1_m697d65eb2693b661 -> playSound(
                                             arg1_m697d65eb2693b661.getSource(),
                                             EntityArgument.getPlayers(arg1_m697d65eb2693b661, "targets"),
                                             ResourceLocationArgument.getId(arg1_m697d65eb2693b661, "sound"),
                                             arg0_md857b312cacf711b,
                                             Vec3Argument.getVec3(arg1_m697d65eb2693b661, "pos"),
                                             arg1_m697d65eb2693b661.getArgument("volume", Float.class),
                                             arg1_m697d65eb2693b661.getArgument("pitch", Float.class),
                                             arg1_m697d65eb2693b661.getArgument("minVolume", Float.class)
                                          )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m5355ed356d7e0c84) {
      RequiredArgumentBuilder<CommandSourceStack, ResourceLocation> local1_1_m5355ed356d7e0c84 = Commands.argument("sound", ResourceLocationArgument.id())
         .suggests(SuggestionProviders.AVAILABLE_SOUNDS)
         .executes(
            arg0_m98017fcdc11e800c -> playSound(
               arg0_m98017fcdc11e800c.getSource(),
               getCallingPlayerAsCollection(arg0_m98017fcdc11e800c.getSource().getPlayer()),
               ResourceLocationArgument.getId(arg0_m98017fcdc11e800c, "sound"),
               SoundSource.MASTER,
               arg0_m98017fcdc11e800c.getSource().getPosition(),
               1.0F,
               1.0F,
               0.0F
            )
         );

      for (SoundSource local5_3_m5355ed356d7e0c84 : SoundSource.values()) {
         local1_1_m5355ed356d7e0c84.then(source(local5_3_m5355ed356d7e0c84));
      }

      arg0_m5355ed356d7e0c84.register(
         Commands.literal("playsound").requires(arg0_ma0c3ec863578db84 -> arg0_ma0c3ec863578db84.hasPermission(2)).then(local1_1_m5355ed356d7e0c84)
      );
   }

   private static int playSound(
      CommandSourceStack arg0_mafbfb932bf89359b,
      Collection<ServerPlayer> arg1_mafbfb932bf89359b,
      ResourceLocation arg2_mafbfb932bf89359b,
      SoundSource arg3_mafbfb932bf89359b,
      Vec3 arg4_mafbfb932bf89359b,
      float arg5_mafbfb932bf89359b,
      float arg6_mafbfb932bf89359b,
      float arg7_mafbfb932bf89359b
   ) throws CommandSyntaxException {
      Holder<SoundEvent> local8_1_mafbfb932bf89359b = Holder.direct(SoundEvent.createVariableRangeEvent(arg2_mafbfb932bf89359b));
      double local9_2_mafbfb932bf89359b = Mth.square(local8_1_mafbfb932bf89359b.value().getRange(arg5_mafbfb932bf89359b));
      int local11_3_mafbfb932bf89359b = 0;
      long local12_4_mafbfb932bf89359b = arg0_mafbfb932bf89359b.getLevel().getRandom().nextLong();

      for (ServerPlayer local15_6_mafbfb932bf89359b : arg1_mafbfb932bf89359b) {
         double local16_7_mafbfb932bf89359b = arg4_mafbfb932bf89359b.x - local15_6_mafbfb932bf89359b.getX();
         double local18_8_mafbfb932bf89359b = arg4_mafbfb932bf89359b.y - local15_6_mafbfb932bf89359b.getY();
         double local20_9_mafbfb932bf89359b = arg4_mafbfb932bf89359b.z - local15_6_mafbfb932bf89359b.getZ();
         double local22_10_mafbfb932bf89359b = local16_7_mafbfb932bf89359b * local16_7_mafbfb932bf89359b
            + local18_8_mafbfb932bf89359b * local18_8_mafbfb932bf89359b
            + local20_9_mafbfb932bf89359b * local20_9_mafbfb932bf89359b;
         Vec3 local24_11_mafbfb932bf89359b = arg4_mafbfb932bf89359b;
         float local25_12_mafbfb932bf89359b = arg5_mafbfb932bf89359b;
         if (local22_10_mafbfb932bf89359b > local9_2_mafbfb932bf89359b) {
            if (arg7_mafbfb932bf89359b <= 0.0F) {
               continue;
            }

            double local26_14_mafbfb932bf89359b = Math.sqrt(local22_10_mafbfb932bf89359b);
            local24_11_mafbfb932bf89359b = new Vec3(
               local15_6_mafbfb932bf89359b.getX() + local16_7_mafbfb932bf89359b / local26_14_mafbfb932bf89359b * 2.0,
               local15_6_mafbfb932bf89359b.getY() + local18_8_mafbfb932bf89359b / local26_14_mafbfb932bf89359b * 2.0,
               local15_6_mafbfb932bf89359b.getZ() + local20_9_mafbfb932bf89359b / local26_14_mafbfb932bf89359b * 2.0
            );
            local25_12_mafbfb932bf89359b = arg7_mafbfb932bf89359b;
         }

         local15_6_mafbfb932bf89359b.connection
            .send(
               new ClientboundSoundPacket(
                  local8_1_mafbfb932bf89359b,
                  arg3_mafbfb932bf89359b,
                  local24_11_mafbfb932bf89359b.x(),
                  local24_11_mafbfb932bf89359b.y(),
                  local24_11_mafbfb932bf89359b.z(),
                  local25_12_mafbfb932bf89359b,
                  arg6_mafbfb932bf89359b,
                  local12_4_mafbfb932bf89359b
               )
            );
         local11_3_mafbfb932bf89359b++;
      }

      if (local11_3_mafbfb932bf89359b == 0) {
         throw ERROR_TOO_FAR.create();
      }

      if (arg1_mafbfb932bf89359b.size() == 1) {
         arg0_mafbfb932bf89359b.sendSuccess(
            () -> Component.translatable(
               "commands.playsound.success.single", Component.translationArg(arg2_mafbfb932bf89359b), arg1_mafbfb932bf89359b.iterator().next().getDisplayName()
            ),
            true
         );
      } else {
         arg0_mafbfb932bf89359b.sendSuccess(
            () -> Component.translatable("commands.playsound.success.multiple", Component.translationArg(arg2_mafbfb932bf89359b), arg1_mafbfb932bf89359b.size()),
            true
         );
      }

      return local11_3_mafbfb932bf89359b;
   }
}
