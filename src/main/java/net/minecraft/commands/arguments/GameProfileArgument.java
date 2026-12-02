package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class GameProfileArgument implements ArgumentType<GameProfileArgument.Result> {
   private static final Collection<String> EXAMPLES = Arrays.asList("Player", "0123", "dd12be42-52a9-4a91-a8a1-11c01849e498", "@e");
   public static final SimpleCommandExceptionType ERROR_UNKNOWN_PLAYER = new SimpleCommandExceptionType(Component.translatable("argument.player.unknown"));

   public <S> GameProfileArgument.Result parse(StringReader arg0_m78d7920e77df1a74, S arg1_m78d7920e77df1a74) throws CommandSyntaxException {
      return parse(arg0_m78d7920e77df1a74, EntitySelectorParser.allowSelectors(arg1_m78d7920e77df1a74));
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_mc926a27408353ee0, SuggestionsBuilder arg1_mc926a27408353ee0) {
      if (arg0_mc926a27408353ee0.getSource() instanceof SharedSuggestionProvider local3_1_mc926a27408353ee0) {
         StringReader local4_2_mc926a27408353ee0 = new StringReader(arg1_mc926a27408353ee0.getInput());
         local4_2_mc926a27408353ee0.setCursor(arg1_mc926a27408353ee0.getStart());
         EntitySelectorParser local5_3_mc926a27408353ee0 = new EntitySelectorParser(
            local4_2_mc926a27408353ee0, EntitySelectorParser.allowSelectors(local3_1_mc926a27408353ee0)
         );

         try {
            local5_3_mc926a27408353ee0.parse();
         } catch (CommandSyntaxException var7) {
         }

         return local5_3_mc926a27408353ee0.fillSuggestions(
            arg1_mc926a27408353ee0,
            arg1_m57a68f3b105b32c4 -> SharedSuggestionProvider.suggest(local3_1_mc926a27408353ee0.getOnlinePlayerNames(), arg1_m57a68f3b105b32c4)
         );
      } else {
         return Suggestions.empty();
      }
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public GameProfileArgument.Result parse(StringReader arg0_ma3f2c970116c3069) throws CommandSyntaxException {
      return parse(arg0_ma3f2c970116c3069, true);
   }

   public static Collection<GameProfile> getGameProfiles(CommandContext<CommandSourceStack> arg0_m5d53ab90968d9c87, String arg1_m5d53ab90968d9c87) throws CommandSyntaxException {
      return arg0_m5d53ab90968d9c87.getArgument(arg1_m5d53ab90968d9c87, GameProfileArgument.Result.class).getNames(arg0_m5d53ab90968d9c87.getSource());
   }

   private static GameProfileArgument.Result parse(StringReader arg0_m982441e242006e54, boolean arg1_m982441e242006e54) throws CommandSyntaxException {
      if (arg0_m982441e242006e54.canRead() && arg0_m982441e242006e54.peek() == '@') {
         EntitySelectorParser local2_1_m982441e242006e54 = new EntitySelectorParser(arg0_m982441e242006e54, arg1_m982441e242006e54);
         EntitySelector local3_2_m982441e242006e54 = local2_1_m982441e242006e54.parse();
         if (local3_2_m982441e242006e54.includesEntities()) {
            throw EntityArgument.ERROR_ONLY_PLAYERS_ALLOWED.createWithContext(arg0_m982441e242006e54);
         } else {
            return new GameProfileArgument.SelectorResult(local3_2_m982441e242006e54);
         }
      } else {
         int local2_5_m982441e242006e54 = arg0_m982441e242006e54.getCursor();

         while (arg0_m982441e242006e54.canRead() && arg0_m982441e242006e54.peek() != ' ') {
            arg0_m982441e242006e54.skip();
         }

         String local3_7_m982441e242006e54 = arg0_m982441e242006e54.getString().substring(local2_5_m982441e242006e54, arg0_m982441e242006e54.getCursor());
         return arg1_mf75623a2f24e4701 -> {
            Optional<GameProfile> local2_1_mf75623a2f24e4701 = arg1_mf75623a2f24e4701.getServer().getProfileCache().get(local3_7_m982441e242006e54);
            return Collections.singleton(local2_1_mf75623a2f24e4701.orElseThrow(ERROR_UNKNOWN_PLAYER::create));
         };
      }
   }

   public static GameProfileArgument gameProfile() {
      return new GameProfileArgument();
   }

   @FunctionalInterface
   public interface Result {
      Collection<GameProfile> getNames(CommandSourceStack var1) throws CommandSyntaxException;
   }

   public static class SelectorResult implements GameProfileArgument.Result {
      private final EntitySelector selector;

      @Override
      public Collection<GameProfile> getNames(CommandSourceStack var1) throws CommandSyntaxException {
         java.util.List<net.minecraft.server.level.ServerPlayer> var2 = this.selector.findPlayers(var1);
         if (var2.isEmpty()) {
            throw EntityArgument.NO_PLAYERS_FOUND.create();
         }

         ArrayList var3 = Lists.newArrayList();

         for (ServerPlayer var5 : var2) {
            var3.add(var5.getGameProfile());
         }

         return var3;
      }

      public SelectorResult(EntitySelector var1) {
         this.selector = var1;
      }
   }
}
