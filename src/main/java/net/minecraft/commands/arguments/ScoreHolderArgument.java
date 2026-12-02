package net.minecraft.commands.arguments;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.ScoreHolder;

public class ScoreHolderArgument implements ArgumentType<ScoreHolderArgument.Result> {
   public static final SuggestionProvider<CommandSourceStack> SUGGEST_SCORE_HOLDERS = (arg0_m0c702cae0a2bfd64, arg1_m0c702cae0a2bfd64) -> {
      StringReader local2_1_m0c702cae0a2bfd64 = new StringReader(arg1_m0c702cae0a2bfd64.getInput());
      local2_1_m0c702cae0a2bfd64.setCursor(arg1_m0c702cae0a2bfd64.getStart());
      EntitySelectorParser local3_2_m0c702cae0a2bfd64 = new EntitySelectorParser(
         local2_1_m0c702cae0a2bfd64, EntitySelectorParser.allowSelectors(arg0_m0c702cae0a2bfd64.getSource())
      );

      try {
         local3_2_m0c702cae0a2bfd64.parse();
      } catch (CommandSyntaxException var5) {
      }

      return local3_2_m0c702cae0a2bfd64.fillSuggestions(
         arg1_m0c702cae0a2bfd64,
         arg1_m2633fa7d944e8575 -> SharedSuggestionProvider.suggest(arg0_m0c702cae0a2bfd64.getSource().getOnlinePlayerNames(), arg1_m2633fa7d944e8575)
      );
   };
   private static final Collection<String> EXAMPLES = Arrays.asList("Player", "0123", "*", "@e");
   private static final SimpleCommandExceptionType ERROR_NO_RESULTS = new SimpleCommandExceptionType(Component.translatable("argument.scoreHolder.empty"));
   final boolean multiple;

   public static Collection<ScoreHolder> getNames(
      CommandContext<CommandSourceStack> arg0_m4594883e34371e86, String arg1_m4594883e34371e86, Supplier<Collection<ScoreHolder>> arg2_m4594883e34371e86
   ) throws CommandSyntaxException {
      Collection<ScoreHolder> local3_1_m4594883e34371e86 = arg0_m4594883e34371e86.getArgument(arg1_m4594883e34371e86, ScoreHolderArgument.Result.class)
         .getNames(arg0_m4594883e34371e86.getSource(), arg2_m4594883e34371e86);
      if (local3_1_m4594883e34371e86.isEmpty()) {
         throw EntityArgument.NO_ENTITIES_FOUND.create();
      } else {
         return local3_1_m4594883e34371e86;
      }
   }

   public <S> ScoreHolderArgument.Result parse(StringReader arg0_m87273a0bf33bb77e, S arg1_m87273a0bf33bb77e) throws CommandSyntaxException {
      return this.parse(arg0_m87273a0bf33bb77e, EntitySelectorParser.allowSelectors(arg1_m87273a0bf33bb77e));
   }

   public static Collection<ScoreHolder> getNames(CommandContext<CommandSourceStack> arg0_m15e7f973235e9310, String arg1_m15e7f973235e9310) throws CommandSyntaxException {
      return getNames(arg0_m15e7f973235e9310, arg1_m15e7f973235e9310, Collections::emptyList);
   }

   public static ScoreHolderArgument scoreHolder() {
      return new ScoreHolderArgument(false);
   }

   public ScoreHolderArgument(boolean arg0_m5f6b7718ca56096e) {
      this.multiple = arg0_m5f6b7718ca56096e;
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public ScoreHolderArgument.Result parse(StringReader arg0_m21f859ce3957e635) throws CommandSyntaxException {
      return this.parse(arg0_m21f859ce3957e635, true);
   }

   private ScoreHolderArgument.Result parse(StringReader arg0_m1058ec0de533f286, boolean arg1_m1058ec0de533f286) throws CommandSyntaxException {
      if (arg0_m1058ec0de533f286.canRead() && arg0_m1058ec0de533f286.peek() == '@') {
         EntitySelectorParser local3_1_m1058ec0de533f286 = new EntitySelectorParser(arg0_m1058ec0de533f286, arg1_m1058ec0de533f286);
         EntitySelector local4_2_m1058ec0de533f286 = local3_1_m1058ec0de533f286.parse();
         if (!this.multiple && local4_2_m1058ec0de533f286.getMaxResults() > 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.createWithContext(arg0_m1058ec0de533f286);
         } else {
            return new ScoreHolderArgument.SelectorResult(local4_2_m1058ec0de533f286);
         }
      } else {
         int local3_5_m1058ec0de533f286 = arg0_m1058ec0de533f286.getCursor();

         while (arg0_m1058ec0de533f286.canRead() && arg0_m1058ec0de533f286.peek() != ' ') {
            arg0_m1058ec0de533f286.skip();
         }

         String local4_7_m1058ec0de533f286 = arg0_m1058ec0de533f286.getString().substring(local3_5_m1058ec0de533f286, arg0_m1058ec0de533f286.getCursor());
         if (local4_7_m1058ec0de533f286.equals("*")) {
            return (arg0_mf66b805e76fb0a57, arg1_mf66b805e76fb0a57) -> {
               Collection<ScoreHolder> local2_1_mf66b805e76fb0a57 = arg1_mf66b805e76fb0a57.get();
               if (local2_1_mf66b805e76fb0a57.isEmpty()) {
                  throw ERROR_NO_RESULTS.create();
               } else {
                  return local2_1_mf66b805e76fb0a57;
               }
            };
         }

         List<ScoreHolder> local5_9_m1058ec0de533f286 = List.of(ScoreHolder.forNameOnly(local4_7_m1058ec0de533f286));
         if (local4_7_m1058ec0de533f286.startsWith("#")) {
            return (arg1_mbffd33b0bb9607b5, arg2_mbffd33b0bb9607b5) -> local5_9_m1058ec0de533f286;
         }

         try {
            UUID local6_11_m1058ec0de533f286 = UUID.fromString(local4_7_m1058ec0de533f286);
            return (arg2_m1964651673c6345b, arg3_m1964651673c6345b) -> {
               MinecraftServer local4_1_m1964651673c6345b = arg2_m1964651673c6345b.getServer();
               ScoreHolder local5_2_m1964651673c6345b = null;
               List<ScoreHolder> local6_3_m1964651673c6345b = null;

               for (ServerLevel local8_5_m1964651673c6345b : local4_1_m1964651673c6345b.getAllLevels()) {
                  Entity local9_6_m1964651673c6345b = local8_5_m1964651673c6345b.getEntity(local6_11_m1058ec0de533f286);
                  if (local9_6_m1964651673c6345b != null) {
                     if (local5_2_m1964651673c6345b == null) {
                        local5_2_m1964651673c6345b = local9_6_m1964651673c6345b;
                     } else {
                        if (local6_3_m1964651673c6345b == null) {
                           local6_3_m1964651673c6345b = new ArrayList<>();
                           local6_3_m1964651673c6345b.add(local5_2_m1964651673c6345b);
                        }

                        local6_3_m1964651673c6345b.add(local9_6_m1964651673c6345b);
                     }
                  }
               }

               if (local6_3_m1964651673c6345b != null) {
                  return local6_3_m1964651673c6345b;
               } else {
                  return local5_2_m1964651673c6345b != null ? List.of(local5_2_m1964651673c6345b) : local5_9_m1058ec0de533f286;
               }
            };
         } catch (IllegalArgumentException local6_14_m1058ec0de533f286) {
            return (arg2_mf577eaf6e8da5ade, arg3_mf577eaf6e8da5ade) -> {
               MinecraftServer local4_1_mf577eaf6e8da5ade = arg2_mf577eaf6e8da5ade.getServer();
               ServerPlayer local5_2_mf577eaf6e8da5ade = local4_1_mf577eaf6e8da5ade.getPlayerList().getPlayerByName(local4_7_m1058ec0de533f286);
               return local5_2_mf577eaf6e8da5ade != null ? List.of(local5_2_mf577eaf6e8da5ade) : local5_9_m1058ec0de533f286;
            };
         }
      }
   }

   public static Collection<ScoreHolder> getNamesWithDefaultWildcard(CommandContext<CommandSourceStack> arg0_mad91102dfa38bcf0, String arg1_mad91102dfa38bcf0) throws CommandSyntaxException {
      return getNames(arg0_mad91102dfa38bcf0, arg1_mad91102dfa38bcf0, arg0_mad91102dfa38bcf0.getSource().getServer().getScoreboard()::getTrackedPlayers);
   }

   public static ScoreHolder getName(CommandContext<CommandSourceStack> arg0_m67ef4e338b5bea9f, String arg1_m67ef4e338b5bea9f) throws CommandSyntaxException {
      return getNames(arg0_m67ef4e338b5bea9f, arg1_m67ef4e338b5bea9f).iterator().next();
   }

   public static ScoreHolderArgument scoreHolders() {
      return new ScoreHolderArgument(true);
   }

   public static class Info implements ArgumentTypeInfo<ScoreHolderArgument, ScoreHolderArgument.Info.Template> {
      private static final byte FLAG_MULTIPLE = 1;

      public ScoreHolderArgument.Info.Template unpack(ScoreHolderArgument arg0_m0f28c6a85ae7d4fd) {
         return new ScoreHolderArgument.Info.Template(arg0_m0f28c6a85ae7d4fd.multiple);
      }

      public void serializeToNetwork(ScoreHolderArgument.Info.Template arg0_m515fb45e8858b061, FriendlyByteBuf arg1_m515fb45e8858b061) {
         int local3_1_m515fb45e8858b061 = 0;
         if (arg0_m515fb45e8858b061.multiple) {
            local3_1_m515fb45e8858b061 |= 1;
         }

         arg1_m515fb45e8858b061.writeByte(local3_1_m515fb45e8858b061);
      }

      public ScoreHolderArgument.Info.Template deserializeFromNetwork(FriendlyByteBuf arg0_m8addbcabc0accc25) {
         byte local2_1_m8addbcabc0accc25 = arg0_m8addbcabc0accc25.readByte();
         boolean local3_4_m8addbcabc0accc25 = (local2_1_m8addbcabc0accc25 & 1) != 0;
         return new ScoreHolderArgument.Info.Template(local3_4_m8addbcabc0accc25);
      }

      public void serializeToJson(ScoreHolderArgument.Info.Template arg0_m176f776f95f8a17b, JsonObject arg1_m176f776f95f8a17b) {
         arg1_m176f776f95f8a17b.addProperty("amount", arg0_m176f776f95f8a17b.multiple ? "multiple" : "single");
      }

      public final class Template implements ArgumentTypeInfo.Template<ScoreHolderArgument> {
         final boolean multiple;

         Template(boolean arg1_m788d8ab349d0c06c) {
            this.multiple = arg1_m788d8ab349d0c06c;
         }

         public ScoreHolderArgument instantiate(CommandBuildContext arg0_mfdbf8dedf4ef86cb) {
            return new ScoreHolderArgument(this.multiple);
         }

         @Override
         public ArgumentTypeInfo<ScoreHolderArgument, ?> type() {
            return Info.this;
         }
      }
   }

   @FunctionalInterface
   public interface Result {
      Collection<ScoreHolder> getNames(CommandSourceStack var1, Supplier<Collection<ScoreHolder>> var2) throws CommandSyntaxException;
   }

   public static class SelectorResult implements ScoreHolderArgument.Result {
      private final EntitySelector selector;

      @Override
      public Collection<ScoreHolder> getNames(CommandSourceStack var1, Supplier<Collection<ScoreHolder>> var2) throws CommandSyntaxException {
         List var3 = this.selector.findEntities(var1);
         if (var3.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
         } else {
            return List.copyOf(var3);
         }
      }

      public SelectorResult(EntitySelector var1) {
         this.selector = var1;
      }
   }
}
