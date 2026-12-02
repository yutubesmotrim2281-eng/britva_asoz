package net.minecraft.commands.arguments;

import com.google.common.collect.Iterables;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class EntityArgument implements ArgumentType<EntitySelector> {
   private static final Collection<String> EXAMPLES = Arrays.asList("Player", "0123", "@e", "@e[type=foo]", "dd12be42-52a9-4a91-a8a1-11c01849e498");
   public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_ENTITY = new SimpleCommandExceptionType(Component.translatable("argument.entity.toomany"));
   public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_PLAYER = new SimpleCommandExceptionType(Component.translatable("argument.player.toomany"));
   public static final SimpleCommandExceptionType ERROR_ONLY_PLAYERS_ALLOWED = new SimpleCommandExceptionType(
      Component.translatable("argument.player.entities")
   );
   public static final SimpleCommandExceptionType NO_ENTITIES_FOUND = new SimpleCommandExceptionType(Component.translatable("argument.entity.notfound.entity"));
   public static final SimpleCommandExceptionType NO_PLAYERS_FOUND = new SimpleCommandExceptionType(Component.translatable("argument.entity.notfound.player"));
   public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.selector.not_allowed")
   );
   final boolean single;
   final boolean playersOnly;

   public static ServerPlayer getPlayer(CommandContext<CommandSourceStack> arg0_m743408ae6bd86a0e, String arg1_m743408ae6bd86a0e) throws CommandSyntaxException {
      return arg0_m743408ae6bd86a0e.getArgument(arg1_m743408ae6bd86a0e, EntitySelector.class).findSinglePlayer(arg0_m743408ae6bd86a0e.getSource());
   }

   private EntitySelector parse(StringReader arg0_mcef34c9cc50d8cb0, boolean arg1_mcef34c9cc50d8cb0) throws CommandSyntaxException {
      int local3_1_mcef34c9cc50d8cb0 = 0;
      EntitySelectorParser local4_2_mcef34c9cc50d8cb0 = new EntitySelectorParser(arg0_mcef34c9cc50d8cb0, arg1_mcef34c9cc50d8cb0);
      EntitySelector local5_3_mcef34c9cc50d8cb0 = local4_2_mcef34c9cc50d8cb0.parse();
      if (local5_3_mcef34c9cc50d8cb0.getMaxResults() > 1 && this.single) {
         if (this.playersOnly) {
            arg0_mcef34c9cc50d8cb0.setCursor(0);
            throw ERROR_NOT_SINGLE_PLAYER.createWithContext(arg0_mcef34c9cc50d8cb0);
         } else {
            arg0_mcef34c9cc50d8cb0.setCursor(0);
            throw ERROR_NOT_SINGLE_ENTITY.createWithContext(arg0_mcef34c9cc50d8cb0);
         }
      } else if (local5_3_mcef34c9cc50d8cb0.includesEntities() && this.playersOnly && !local5_3_mcef34c9cc50d8cb0.isSelfSelector()) {
         arg0_mcef34c9cc50d8cb0.setCursor(0);
         throw ERROR_ONLY_PLAYERS_ALLOWED.createWithContext(arg0_mcef34c9cc50d8cb0);
      } else {
         return local5_3_mcef34c9cc50d8cb0;
      }
   }

   public static Collection<ServerPlayer> getOptionalPlayers(CommandContext<CommandSourceStack> arg0_md5a8353139e48279, String arg1_md5a8353139e48279) throws CommandSyntaxException {
      return arg0_md5a8353139e48279.getArgument(arg1_md5a8353139e48279, EntitySelector.class).findPlayers(arg0_md5a8353139e48279.getSource());
   }

   protected EntityArgument(boolean arg0_m3b4f0021ea0f5536, boolean arg1_m3b4f0021ea0f5536) {
      this.single = arg0_m3b4f0021ea0f5536;
      this.playersOnly = arg1_m3b4f0021ea0f5536;
   }

   public static Collection<? extends Entity> getOptionalEntities(CommandContext<CommandSourceStack> arg0_m7093b3a366bb78bb, String arg1_m7093b3a366bb78bb) throws CommandSyntaxException {
      return arg0_m7093b3a366bb78bb.getArgument(arg1_m7093b3a366bb78bb, EntitySelector.class).findEntities(arg0_m7093b3a366bb78bb.getSource());
   }

   public EntitySelector parse(StringReader arg0_m3846a787f54f125b) throws CommandSyntaxException {
      return this.parse(arg0_m3846a787f54f125b, true);
   }

   public static Collection<? extends Entity> getEntities(CommandContext<CommandSourceStack> arg0_m5e90df639ea73f78, String arg1_m5e90df639ea73f78) throws CommandSyntaxException {
      Collection<? extends Entity> local2_1_m5e90df639ea73f78 = getOptionalEntities(arg0_m5e90df639ea73f78, arg1_m5e90df639ea73f78);
      if (local2_1_m5e90df639ea73f78.isEmpty()) {
         throw NO_ENTITIES_FOUND.create();
      } else {
         return local2_1_m5e90df639ea73f78;
      }
   }

   public static EntityArgument entities() {
      return new EntityArgument(false, false);
   }

   public static EntityArgument player() {
      return new EntityArgument(true, true);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m26e1c46545ef795b, SuggestionsBuilder arg1_m26e1c46545ef795b) {
      if (arg0_m26e1c46545ef795b.getSource() instanceof SharedSuggestionProvider local3_1_m26e1c46545ef795b) {
         StringReader local4_2_m26e1c46545ef795b = new StringReader(arg1_m26e1c46545ef795b.getInput());
         local4_2_m26e1c46545ef795b.setCursor(arg1_m26e1c46545ef795b.getStart());
         EntitySelectorParser local5_3_m26e1c46545ef795b = new EntitySelectorParser(
            local4_2_m26e1c46545ef795b, EntitySelectorParser.allowSelectors(local3_1_m26e1c46545ef795b)
         );

         try {
            local5_3_m26e1c46545ef795b.parse();
         } catch (CommandSyntaxException var7) {
         }

         return local5_3_m26e1c46545ef795b.fillSuggestions(
            arg1_m26e1c46545ef795b,
            arg1_m3c45b10a2d0df1c4 -> {
               Collection<String> local3_1_m3c45b10a2d0df1c4 = local3_1_m26e1c46545ef795b.getOnlinePlayerNames();
               Iterable<String> local4_4_m3c45b10a2d0df1c4 = this.playersOnly
                  ? local3_1_m3c45b10a2d0df1c4
                  : Iterables.concat(local3_1_m3c45b10a2d0df1c4, local3_1_m26e1c46545ef795b.getSelectedEntities());
               SharedSuggestionProvider.suggest(local4_4_m3c45b10a2d0df1c4, arg1_m3c45b10a2d0df1c4);
            }
         );
      } else {
         return Suggestions.empty();
      }
   }

   public static EntityArgument entity() {
      return new EntityArgument(true, false);
   }

   public static Collection<ServerPlayer> getPlayers(CommandContext<CommandSourceStack> arg0_md525aea4ecba66d3, String arg1_md525aea4ecba66d3) throws CommandSyntaxException {
      List<ServerPlayer> local2_1_md525aea4ecba66d3 = arg0_md525aea4ecba66d3.getArgument(arg1_md525aea4ecba66d3, EntitySelector.class)
         .findPlayers(arg0_md525aea4ecba66d3.getSource());
      if (local2_1_md525aea4ecba66d3.isEmpty()) {
         throw NO_PLAYERS_FOUND.create();
      } else {
         return local2_1_md525aea4ecba66d3;
      }
   }

   public <S> EntitySelector parse(StringReader arg0_m699f140ccf3a4cd6, S arg1_m699f140ccf3a4cd6) throws CommandSyntaxException {
      return this.parse(arg0_m699f140ccf3a4cd6, EntitySelectorParser.allowSelectors(arg1_m699f140ccf3a4cd6));
   }

   public static Entity getEntity(CommandContext<CommandSourceStack> arg0_m8f7923f8beb8f106, String arg1_m8f7923f8beb8f106) throws CommandSyntaxException {
      return arg0_m8f7923f8beb8f106.getArgument(arg1_m8f7923f8beb8f106, EntitySelector.class).findSingleEntity(arg0_m8f7923f8beb8f106.getSource());
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static EntityArgument players() {
      return new EntityArgument(false, true);
   }

   public static class Info implements ArgumentTypeInfo<EntityArgument, EntityArgument.Info.Template> {
      private static final byte FLAG_SINGLE = 1;
      private static final byte FLAG_PLAYERS_ONLY = 2;

      public void serializeToNetwork(EntityArgument.Info.Template arg0_m42bff9032d8f30d7, FriendlyByteBuf arg1_m42bff9032d8f30d7) {
         int local3_1_m42bff9032d8f30d7 = 0;
         if (arg0_m42bff9032d8f30d7.single) {
            local3_1_m42bff9032d8f30d7 |= 1;
         }

         if (arg0_m42bff9032d8f30d7.playersOnly) {
            local3_1_m42bff9032d8f30d7 |= 2;
         }

         arg1_m42bff9032d8f30d7.writeByte(local3_1_m42bff9032d8f30d7);
      }

      public EntityArgument.Info.Template unpack(EntityArgument arg0_mde408ad962087501) {
         return new EntityArgument.Info.Template(arg0_mde408ad962087501.single, arg0_mde408ad962087501.playersOnly);
      }

      public void serializeToJson(EntityArgument.Info.Template arg0_m5b3b6cefacd71448, JsonObject arg1_m5b3b6cefacd71448) {
         arg1_m5b3b6cefacd71448.addProperty("amount", arg0_m5b3b6cefacd71448.single ? "single" : "multiple");
         arg1_m5b3b6cefacd71448.addProperty("type", arg0_m5b3b6cefacd71448.playersOnly ? "players" : "entities");
      }

      public EntityArgument.Info.Template deserializeFromNetwork(FriendlyByteBuf arg0_m20fd6fea3655ffe1) {
         byte local2_1_m20fd6fea3655ffe1 = arg0_m20fd6fea3655ffe1.readByte();
         return new EntityArgument.Info.Template((local2_1_m20fd6fea3655ffe1 & 1) != 0, (local2_1_m20fd6fea3655ffe1 & 2) != 0);
      }

      public final class Template implements ArgumentTypeInfo.Template<EntityArgument> {
         final boolean single;
         final boolean playersOnly;

         Template(boolean arg1_m3dc1aa1c7c8a5d72, boolean arg2_m3dc1aa1c7c8a5d72) {
            this.single = arg1_m3dc1aa1c7c8a5d72;
            this.playersOnly = arg2_m3dc1aa1c7c8a5d72;
         }

         @Override
         public ArgumentTypeInfo<EntityArgument, ?> type() {
            return Info.this;
         }

         public EntityArgument instantiate(CommandBuildContext arg0_m5b673e6d7bc26de8) {
            return new EntityArgument(this.single, this.playersOnly);
         }
      }
   }
}
