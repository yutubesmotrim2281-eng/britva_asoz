package net.minecraft.client.gui.components;

import baritone.api.BaritoneAPI;
import baritone.api.event.events.TabCompleteEvent;
import britva.client.command.ClientCommandDispatcher;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CommandSuggestions {
   private static final Pattern WHITESPACE_PATTERN = Pattern.compile("(\\s+)");
   private static final Style UNPARSED_STYLE = Style.EMPTY.withColor(ChatFormatting.RED);
   private static final Style LITERAL_STYLE = Style.EMPTY.withColor(ChatFormatting.GRAY);
   private static final List<Style> ARGUMENT_STYLES = Stream.of(
         ChatFormatting.AQUA, ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD
      )
      .map(Style.EMPTY::withColor)
      .collect(ImmutableList.toImmutableList());
   final Minecraft minecraft;
   private final Screen screen;
   final EditBox input;
   final Font font;
   private final boolean commandsOnly;
   private final boolean onlyShowIfCursorPastError;
   final int lineStartOffset;
   final int suggestionLineLimit;
   final boolean anchorToBottom;
   final int fillColor;
   private final List<FormattedCharSequence> commandUsage = Lists.newArrayList();
   private int commandUsagePosition;
   private int commandUsageWidth;
   @Nullable
   private ParseResults<SharedSuggestionProvider> currentParse;
   @Nullable
   private CompletableFuture<Suggestions> pendingSuggestions;
   @Nullable
   private CommandSuggestions.SuggestionsList suggestions;
   private boolean allowSuggestions;
   boolean keepSuggestions;
   private boolean allowHiding = true;

   public CommandSuggestions(
      Minecraft arg0_mc5dfb81805c7029d,
      Screen arg1_mc5dfb81805c7029d,
      EditBox arg2_mc5dfb81805c7029d,
      Font arg3_mc5dfb81805c7029d,
      boolean arg4_mc5dfb81805c7029d,
      boolean arg5_mc5dfb81805c7029d,
      int arg6_mc5dfb81805c7029d,
      int arg7_mc5dfb81805c7029d,
      boolean arg8_mc5dfb81805c7029d,
      int arg9_mc5dfb81805c7029d
   ) {
      this.minecraft = arg0_mc5dfb81805c7029d;
      this.screen = arg1_mc5dfb81805c7029d;
      this.input = arg2_mc5dfb81805c7029d;
      this.font = arg3_mc5dfb81805c7029d;
      this.commandsOnly = arg4_mc5dfb81805c7029d;
      this.onlyShowIfCursorPastError = arg5_mc5dfb81805c7029d;
      this.lineStartOffset = arg6_mc5dfb81805c7029d;
      this.suggestionLineLimit = arg7_mc5dfb81805c7029d;
      this.anchorToBottom = arg8_mc5dfb81805c7029d;
      this.fillColor = arg9_mc5dfb81805c7029d;
      arg2_mc5dfb81805c7029d.setFormatter(this::formatChat);
   }

   private List<Suggestion> sortSuggestions(Suggestions arg0_m5bd65460807b5937) {
      String local2_1_m5bd65460807b5937 = this.input.getValue().substring(0, this.input.getCursorPosition());
      int local3_2_m5bd65460807b5937 = getLastWordIndex(local2_1_m5bd65460807b5937);
      String local4_3_m5bd65460807b5937 = local2_1_m5bd65460807b5937.substring(local3_2_m5bd65460807b5937).toLowerCase(Locale.ROOT);
      List<Suggestion> local5_4_m5bd65460807b5937 = Lists.newArrayList();
      List<Suggestion> local6_5_m5bd65460807b5937 = Lists.newArrayList();

      for (Suggestion local8_7_m5bd65460807b5937 : arg0_m5bd65460807b5937.getList()) {
         if (!local8_7_m5bd65460807b5937.getText().startsWith(local4_3_m5bd65460807b5937)
            && !local8_7_m5bd65460807b5937.getText().startsWith("minecraft:" + local4_3_m5bd65460807b5937)) {
            local6_5_m5bd65460807b5937.add(local8_7_m5bd65460807b5937);
         } else {
            local5_4_m5bd65460807b5937.add(local8_7_m5bd65460807b5937);
         }
      }

      local5_4_m5bd65460807b5937.addAll(local6_5_m5bd65460807b5937);
      return local5_4_m5bd65460807b5937;
   }

   public boolean renderSuggestions(GuiGraphics arg0_m14e37f9297328995, int arg1_m14e37f9297328995, int arg2_m14e37f9297328995) {
      if (this.suggestions != null) {
         this.suggestions.render(arg0_m14e37f9297328995, arg1_m14e37f9297328995, arg2_m14e37f9297328995);
         return true;
      } else {
         return false;
      }
   }

   public void render(GuiGraphics arg0_m42a0bc57b3dec6be, int arg1_m42a0bc57b3dec6be, int arg2_m42a0bc57b3dec6be) {
      if (!this.renderSuggestions(arg0_m42a0bc57b3dec6be, arg1_m42a0bc57b3dec6be, arg2_m42a0bc57b3dec6be)) {
         this.renderUsage(arg0_m42a0bc57b3dec6be);
      }
   }

   public boolean isVisible() {
      return this.suggestions != null;
   }

   private boolean fillNodeUsage(ChatFormatting arg0_md3df650dbcbee652) {
      CommandContextBuilder<SharedSuggestionProvider> local2_1_md3df650dbcbee652 = this.currentParse.getContext();
      SuggestionContext<SharedSuggestionProvider> local3_2_md3df650dbcbee652 = local2_1_md3df650dbcbee652.findSuggestionContext(this.input.getCursorPosition());
      Map<CommandNode<SharedSuggestionProvider>, String> local4_3_md3df650dbcbee652 = this.minecraft
         .player
         .connection
         .getCommands()
         .getSmartUsage(local3_2_md3df650dbcbee652.parent, this.minecraft.player.connection.getSuggestionsProvider());
      List<FormattedCharSequence> local5_4_md3df650dbcbee652 = Lists.newArrayList();
      int local6_5_md3df650dbcbee652 = 0;
      Style local7_6_md3df650dbcbee652 = Style.EMPTY.withColor(arg0_md3df650dbcbee652);

      for (Entry<CommandNode<SharedSuggestionProvider>, String> local9_8_md3df650dbcbee652 : local4_3_md3df650dbcbee652.entrySet()) {
         if (!(local9_8_md3df650dbcbee652.getKey() instanceof LiteralCommandNode)) {
            local5_4_md3df650dbcbee652.add(FormattedCharSequence.forward(local9_8_md3df650dbcbee652.getValue(), local7_6_md3df650dbcbee652));
            local6_5_md3df650dbcbee652 = Math.max(local6_5_md3df650dbcbee652, this.font.width(local9_8_md3df650dbcbee652.getValue()));
         }
      }

      if (!local5_4_md3df650dbcbee652.isEmpty()) {
         this.commandUsage.addAll(local5_4_md3df650dbcbee652);
         this.commandUsagePosition = Mth.clamp(
            this.input.getScreenX(local3_2_md3df650dbcbee652.startPos), 0, this.input.getScreenX(0) + this.input.getInnerWidth() - local6_5_md3df650dbcbee652
         );
         this.commandUsageWidth = local6_5_md3df650dbcbee652;
         return true;
      } else {
         return false;
      }
   }

   private static FormattedCharSequence formatText(
      ParseResults<SharedSuggestionProvider> arg0_me8a03e30807dee22, String arg1_me8a03e30807dee22, int arg2_me8a03e30807dee22
   ) {
      List<FormattedCharSequence> local3_1_me8a03e30807dee22 = Lists.newArrayList();
      int local4_2_me8a03e30807dee22 = 0;
      int local5_3_me8a03e30807dee22 = -1;
      CommandContextBuilder<SharedSuggestionProvider> local6_4_me8a03e30807dee22 = arg0_me8a03e30807dee22.getContext().getLastChild();

      for (ParsedArgument<SharedSuggestionProvider, ?> local8_6_me8a03e30807dee22 : local6_4_me8a03e30807dee22.getArguments().values()) {
         if (++local5_3_me8a03e30807dee22 >= ARGUMENT_STYLES.size()) {
            local5_3_me8a03e30807dee22 = 0;
         }

         int local9_8_me8a03e30807dee22 = Math.max(local8_6_me8a03e30807dee22.getRange().getStart() - arg2_me8a03e30807dee22, 0);
         if (local9_8_me8a03e30807dee22 >= arg1_me8a03e30807dee22.length()) {
            break;
         }

         int local10_10_me8a03e30807dee22 = Math.min(local8_6_me8a03e30807dee22.getRange().getEnd() - arg2_me8a03e30807dee22, arg1_me8a03e30807dee22.length());
         if (local10_10_me8a03e30807dee22 > 0) {
            local3_1_me8a03e30807dee22.add(
               FormattedCharSequence.forward(arg1_me8a03e30807dee22.substring(local4_2_me8a03e30807dee22, local9_8_me8a03e30807dee22), LITERAL_STYLE)
            );
            local3_1_me8a03e30807dee22.add(
               FormattedCharSequence.forward(
                  arg1_me8a03e30807dee22.substring(local9_8_me8a03e30807dee22, local10_10_me8a03e30807dee22), ARGUMENT_STYLES.get(local5_3_me8a03e30807dee22)
               )
            );
            local4_2_me8a03e30807dee22 = local10_10_me8a03e30807dee22;
         }
      }

      if (arg0_me8a03e30807dee22.getReader().canRead()) {
         int local7_13_me8a03e30807dee22 = Math.max(arg0_me8a03e30807dee22.getReader().getCursor() - arg2_me8a03e30807dee22, 0);
         if (local7_13_me8a03e30807dee22 < arg1_me8a03e30807dee22.length()) {
            int local8_14_me8a03e30807dee22 = Math.min(
               local7_13_me8a03e30807dee22 + arg0_me8a03e30807dee22.getReader().getRemainingLength(), arg1_me8a03e30807dee22.length()
            );
            local3_1_me8a03e30807dee22.add(
               FormattedCharSequence.forward(arg1_me8a03e30807dee22.substring(local4_2_me8a03e30807dee22, local7_13_me8a03e30807dee22), LITERAL_STYLE)
            );
            local3_1_me8a03e30807dee22.add(
               FormattedCharSequence.forward(arg1_me8a03e30807dee22.substring(local7_13_me8a03e30807dee22, local8_14_me8a03e30807dee22), UNPARSED_STYLE)
            );
            local4_2_me8a03e30807dee22 = local8_14_me8a03e30807dee22;
         }
      }

      local3_1_me8a03e30807dee22.add(FormattedCharSequence.forward(arg1_me8a03e30807dee22.substring(local4_2_me8a03e30807dee22), LITERAL_STYLE));
      return FormattedCharSequence.composite(local3_1_me8a03e30807dee22);
   }

   public boolean keyPressed(int arg0_mdc7cfb6ae502c585, int arg1_mdc7cfb6ae502c585, int arg2_mdc7cfb6ae502c585) {
      boolean local4_3_mdc7cfb6ae502c585 = this.suggestions != null;
      if (local4_3_mdc7cfb6ae502c585 && this.suggestions.keyPressed(arg0_mdc7cfb6ae502c585, arg1_mdc7cfb6ae502c585, arg2_mdc7cfb6ae502c585)) {
         return true;
      } else if (this.screen.getFocused() == this.input && arg0_mdc7cfb6ae502c585 == 258 && (!this.allowHiding || local4_3_mdc7cfb6ae502c585)) {
         this.showSuggestions(true);
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   static String calculateSuggestionSuffix(String arg0_md265982927aaf1ac, String arg1_md265982927aaf1ac) {
      return arg1_md265982927aaf1ac.startsWith(arg0_md265982927aaf1ac) ? arg1_md265982927aaf1ac.substring(arg0_md265982927aaf1ac.length()) : null;
   }

   public void showSuggestions(boolean arg0_m5b91d42743201890) {
      if (this.pendingSuggestions != null && this.pendingSuggestions.isDone()) {
         Suggestions local2_1_m5b91d42743201890 = this.pendingSuggestions.join();
         if (!local2_1_m5b91d42743201890.isEmpty()) {
            int local3_2_m5b91d42743201890 = 0;

            for (Suggestion local5_4_m5b91d42743201890 : local2_1_m5b91d42743201890.getList()) {
               local3_2_m5b91d42743201890 = Math.max(local3_2_m5b91d42743201890, this.font.width(local5_4_m5b91d42743201890.getText()));
            }

            int local4_7_m5b91d42743201890 = Mth.clamp(
               this.input.getScreenX(local2_1_m5b91d42743201890.getRange().getStart()),
               0,
               this.input.getScreenX(0) + this.input.getInnerWidth() - local3_2_m5b91d42743201890
            );
            int local5_10_m5b91d42743201890 = this.anchorToBottom ? this.screen.height - 12 : 72;
            this.suggestions = new CommandSuggestions.SuggestionsList(
               local4_7_m5b91d42743201890,
               local5_10_m5b91d42743201890,
               local3_2_m5b91d42743201890,
               this.sortSuggestions(local2_1_m5b91d42743201890),
               arg0_m5b91d42743201890
            );
         }
      }
   }

   public boolean mouseClicked(double arg0_m10741aa2ff4a846d, double arg1_m10741aa2ff4a846d, int arg2_m10741aa2ff4a846d) {
      return this.suggestions != null && this.suggestions.mouseClicked((int)arg0_m10741aa2ff4a846d, (int)arg1_m10741aa2ff4a846d, arg2_m10741aa2ff4a846d);
   }

   public void updateCommandInfo() {
      if (!this.baritonePreTabComplete()) {
         String local1_2_m29d6c57d1b22d666 = this.input.getValue();
         if (this.currentParse != null && !this.currentParse.getReader().getString().equals(local1_2_m29d6c57d1b22d666)) {
            this.currentParse = null;
         }

         if (!this.keepSuggestions) {
            this.input.setSuggestion(null);
            this.suggestions = null;
         }

         this.commandUsage.clear();
         if (local1_2_m29d6c57d1b22d666.startsWith(".")) {
            this.currentParse = null;
            if (this.suggestions == null || !this.keepSuggestions) {
               this.pendingSuggestions = ClientCommandDispatcher.getInstance().getSuggestions(local1_2_m29d6c57d1b22d666);
               this.pendingSuggestions.thenRun(new Runnable() {
                  @Override
                  public void run() {
                     if (CommandSuggestions.this.pendingSuggestions.isDone()) {
                        CommandSuggestions.this.suggestions = null;
                        if (CommandSuggestions.this.allowSuggestions && CommandSuggestions.this.minecraft.options.autoSuggestions().get()) {
                           CommandSuggestions.this.showSuggestions(false);
                        }
                     }
                  }
               });
            }
         } else {
            StringReader local2_8_m29d6c57d1b22d666 = new StringReader(local1_2_m29d6c57d1b22d666);
            boolean local3_11_m29d6c57d1b22d666 = local2_8_m29d6c57d1b22d666.canRead() && local2_8_m29d6c57d1b22d666.peek() == '/';
            if (local3_11_m29d6c57d1b22d666) {
               local2_8_m29d6c57d1b22d666.skip();
            }

            boolean local4_16_m29d6c57d1b22d666 = this.commandsOnly || local3_11_m29d6c57d1b22d666;
            int local5_17_m29d6c57d1b22d666 = this.input.getCursorPosition();
            if (local4_16_m29d6c57d1b22d666) {
               CommandDispatcher<SharedSuggestionProvider> local6_18_m29d6c57d1b22d666 = this.minecraft.player.connection.getCommands();
               if (this.currentParse == null) {
                  this.currentParse = local6_18_m29d6c57d1b22d666.parse(local2_8_m29d6c57d1b22d666, this.minecraft.player.connection.getSuggestionsProvider());
               }

               int local7_22_m29d6c57d1b22d666 = this.onlyShowIfCursorPastError ? local2_8_m29d6c57d1b22d666.getCursor() : 1;
               if (local5_17_m29d6c57d1b22d666 >= local7_22_m29d6c57d1b22d666 && (this.suggestions == null || !this.keepSuggestions)) {
                  this.pendingSuggestions = local6_18_m29d6c57d1b22d666.getCompletionSuggestions(this.currentParse, local5_17_m29d6c57d1b22d666);
                  this.pendingSuggestions.thenRun(() -> {
                     if (this.pendingSuggestions.isDone()) {
                        this.updateUsageInfo();
                     }
                  });
               }
            } else {
               String local6_26_m29d6c57d1b22d666 = local1_2_m29d6c57d1b22d666.substring(0, local5_17_m29d6c57d1b22d666);
               int local7_27_m29d6c57d1b22d666 = getLastWordIndex(local6_26_m29d6c57d1b22d666);
               Collection<String> local8_28_m29d6c57d1b22d666 = this.minecraft.player.connection.getSuggestionsProvider().getCustomTabSugggestions();
               this.pendingSuggestions = SharedSuggestionProvider.suggest(
                  local8_28_m29d6c57d1b22d666, new SuggestionsBuilder(local6_26_m29d6c57d1b22d666, local7_27_m29d6c57d1b22d666)
               );
            }
         }
      }
   }

   private void updateUsageInfo() {
      boolean local1_1_mcd37a384ac1bc907 = false;
      if (this.input.getCursorPosition() == this.input.getValue().length()) {
         if (this.pendingSuggestions.join().isEmpty() && !this.currentParse.getExceptions().isEmpty()) {
            int local2_2_mcd37a384ac1bc907 = 0;

            for (Entry<CommandNode<SharedSuggestionProvider>, CommandSyntaxException> local4_4_mcd37a384ac1bc907 : this.currentParse.getExceptions().entrySet()) {
               CommandSyntaxException local5_5_mcd37a384ac1bc907 = local4_4_mcd37a384ac1bc907.getValue();
               if (local5_5_mcd37a384ac1bc907.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect()) {
                  local2_2_mcd37a384ac1bc907++;
               } else {
                  this.commandUsage.add(getExceptionMessage(local5_5_mcd37a384ac1bc907));
               }
            }

            if (local2_2_mcd37a384ac1bc907 > 0) {
               this.commandUsage.add(getExceptionMessage(CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create()));
            }
         } else if (this.currentParse.getReader().canRead()) {
            local1_1_mcd37a384ac1bc907 = true;
         }
      }

      this.commandUsagePosition = 0;
      this.commandUsageWidth = this.screen.width;
      if (this.commandUsage.isEmpty() && !this.fillNodeUsage(ChatFormatting.GRAY) && local1_1_mcd37a384ac1bc907) {
         this.commandUsage.add(getExceptionMessage(Commands.getParseException(this.currentParse)));
      }

      this.suggestions = null;
      if (this.allowSuggestions && this.minecraft.options.autoSuggestions().get()) {
         this.showSuggestions(false);
      }
   }

   public void hide() {
      this.suggestions = null;
   }

   public Component getNarrationMessage() {
      return this.suggestions != null ? CommonComponents.NEW_LINE.copy().append(this.suggestions.getNarrationMessage()) : CommonComponents.EMPTY;
   }

   private static int getLastWordIndex(String arg0_m08c76684d9805c62) {
      if (Strings.isNullOrEmpty(arg0_m08c76684d9805c62)) {
         return 0;
      }

      int local1_2_m08c76684d9805c62 = 0;
      Matcher local2_3_m08c76684d9805c62 = WHITESPACE_PATTERN.matcher(arg0_m08c76684d9805c62);

      while (local2_3_m08c76684d9805c62.find()) {
         local1_2_m08c76684d9805c62 = local2_3_m08c76684d9805c62.end();
      }

      return local1_2_m08c76684d9805c62;
   }

   private boolean baritonePreTabComplete() {
      String local1_1_mba17d157f980584d = this.input.getValue().substring(0, Math.min(this.input.getValue().length(), this.input.getCursorPosition()));
      TabCompleteEvent local2_2_mba17d157f980584d = new TabCompleteEvent(local1_1_mba17d157f980584d);
      BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onPreTabComplete(local2_2_mba17d157f980584d);
      if (local2_2_mba17d157f980584d.isCancelled()) {
         return true;
      }

      if (local2_2_mba17d157f980584d.completions != null) {
         this.currentParse = null;
         if (this.keepSuggestions) {
            return true;
         }

         this.input.setSuggestion(null);
         this.suggestions = null;
         this.commandUsage.clear();
         if (local2_2_mba17d157f980584d.completions.length == 0) {
            this.pendingSuggestions = Suggestions.empty();
         } else {
            StringRange local3_6_mba17d157f980584d = StringRange.between(local1_1_mba17d157f980584d.lastIndexOf(" ") + 1, local1_1_mba17d157f980584d.length());
            List<Suggestion> local4_7_mba17d157f980584d = Stream.of(local2_2_mba17d157f980584d.completions)
               .map(arg1_m6e47c7860b7f22cc -> new Suggestion(local3_6_mba17d157f980584d, arg1_m6e47c7860b7f22cc))
               .collect(Collectors.toList());
            Suggestions local5_8_mba17d157f980584d = new Suggestions(local3_6_mba17d157f980584d, local4_7_mba17d157f980584d);
            this.pendingSuggestions = new CompletableFuture<>();
            this.pendingSuggestions.complete(local5_8_mba17d157f980584d);
         }

         this.showSuggestions(true);
         return true;
      } else {
         return false;
      }
   }

   public void renderUsage(GuiGraphics arg0_m10a641b3bf1530a0) {
      int local2_1_m10a641b3bf1530a0 = 0;

      for (FormattedCharSequence local4_3_m10a641b3bf1530a0 : this.commandUsage) {
         int local5_6_m10a641b3bf1530a0 = this.anchorToBottom
            ? this.screen.height - 14 - 13 - 12 * local2_1_m10a641b3bf1530a0
            : 72 + 12 * local2_1_m10a641b3bf1530a0;
         arg0_m10a641b3bf1530a0.fill(
            this.commandUsagePosition - 1,
            local5_6_m10a641b3bf1530a0,
            this.commandUsagePosition + this.commandUsageWidth + 1,
            local5_6_m10a641b3bf1530a0 + 12,
            this.fillColor
         );
         arg0_m10a641b3bf1530a0.drawString(this.font, local4_3_m10a641b3bf1530a0, this.commandUsagePosition, local5_6_m10a641b3bf1530a0 + 2, -1);
         local2_1_m10a641b3bf1530a0++;
      }
   }

   public Component getUsageNarration() {
      if (this.suggestions != null && this.suggestions.tabCycles) {
         return this.allowHiding
            ? Component.translatable("narration.suggestion.usage.cycle.hidable")
            : Component.translatable("narration.suggestion.usage.cycle.fixed");
      } else {
         return this.allowHiding
            ? Component.translatable("narration.suggestion.usage.fill.hidable")
            : Component.translatable("narration.suggestion.usage.fill.fixed");
      }
   }

   private FormattedCharSequence formatChat(String arg0_mc640ea52f618f50b, int arg1_mc640ea52f618f50b) {
      return this.currentParse != null
         ? formatText(this.currentParse, arg0_mc640ea52f618f50b, arg1_mc640ea52f618f50b)
         : FormattedCharSequence.forward(arg0_mc640ea52f618f50b, Style.EMPTY);
   }

   public void setAllowHiding(boolean arg0_mfe832b2808f218c4) {
      this.allowHiding = arg0_mfe832b2808f218c4;
   }

   public void setAllowSuggestions(boolean arg0_mf9e3528750d1655f) {
      this.allowSuggestions = arg0_mf9e3528750d1655f;
      if (!arg0_mf9e3528750d1655f) {
         this.suggestions = null;
      }
   }

   public boolean mouseScrolled(double arg0_m88d9f221011e2726) {
      return this.suggestions != null && this.suggestions.mouseScrolled(Mth.clamp(arg0_m88d9f221011e2726, -1.0, 1.0));
   }

   private static FormattedCharSequence getExceptionMessage(CommandSyntaxException arg0_m86448a3cedae8b0c) {
      Component local1_1_m86448a3cedae8b0c = ComponentUtils.fromMessage(arg0_m86448a3cedae8b0c.getRawMessage());
      String local2_2_m86448a3cedae8b0c = arg0_m86448a3cedae8b0c.getContext();
      return local2_2_m86448a3cedae8b0c == null
         ? local1_1_m86448a3cedae8b0c.getVisualOrderText()
         : Component.translatable("command.context.parse_error", local1_1_m86448a3cedae8b0c, arg0_m86448a3cedae8b0c.getCursor(), local2_2_m86448a3cedae8b0c)
            .getVisualOrderText();
   }

   @OnlyIn(Dist.CLIENT)
   public class SuggestionsList {
      private final Rect2i rect;
      private final String originalContents;
      private final List<Suggestion> suggestionList;
      private int offset;
      private int current;
      private Vec2 lastMouse = Vec2.ZERO;
      boolean tabCycles;
      private int lastNarratedEntry;

      public boolean keyPressed(int arg0_mc4aa6e8ebbed0c58, int arg1_mc4aa6e8ebbed0c58, int arg2_mc4aa6e8ebbed0c58) {
         if (arg0_mc4aa6e8ebbed0c58 == 265) {
            this.cycle(-1);
            this.tabCycles = false;
            return true;
         }

         if (arg0_mc4aa6e8ebbed0c58 == 264) {
            this.cycle(1);
            this.tabCycles = false;
            return true;
         }

         if (arg0_mc4aa6e8ebbed0c58 == 258) {
            if (this.tabCycles) {
               this.cycle(Screen.hasShiftDown() ? -1 : 1);
            }

            this.useSuggestion();
            return true;
         } else if (arg0_mc4aa6e8ebbed0c58 == 256) {
            CommandSuggestions.this.hide();
            CommandSuggestions.this.input.setSuggestion(null);
            return true;
         } else {
            return false;
         }
      }

      public void useSuggestion() {
         Suggestion local1_1_mc8b2d4c6e050a240 = this.suggestionList.get(this.current);
         CommandSuggestions.this.keepSuggestions = true;
         CommandSuggestions.this.input.setValue(local1_1_mc8b2d4c6e050a240.apply(this.originalContents));
         int local2_2_mc8b2d4c6e050a240 = local1_1_mc8b2d4c6e050a240.getRange().getStart() + local1_1_mc8b2d4c6e050a240.getText().length();
         CommandSuggestions.this.input.setCursorPosition(local2_2_mc8b2d4c6e050a240);
         CommandSuggestions.this.input.setHighlightPos(local2_2_mc8b2d4c6e050a240);
         this.select(this.current);
         CommandSuggestions.this.keepSuggestions = false;
         this.tabCycles = true;
      }

      public void select(int arg0_m9bbf8e3161e74080) {
         this.current = arg0_m9bbf8e3161e74080;
         if (this.current < 0) {
            this.current = this.current + this.suggestionList.size();
         }

         if (this.current >= this.suggestionList.size()) {
            this.current = this.current - this.suggestionList.size();
         }

         Suggestion local2_3_m9bbf8e3161e74080 = this.suggestionList.get(this.current);
         CommandSuggestions.this.input
            .setSuggestion(
               CommandSuggestions.calculateSuggestionSuffix(CommandSuggestions.this.input.getValue(), local2_3_m9bbf8e3161e74080.apply(this.originalContents))
            );
         if (this.lastNarratedEntry != this.current) {
            CommandSuggestions.this.minecraft.getNarrator().sayNow(this.getNarrationMessage());
         }
      }

      public void render(GuiGraphics arg0_mfa533fd595dfed6d, int arg1_mfa533fd595dfed6d, int arg2_mfa533fd595dfed6d) {
         int local4_1_mfa533fd595dfed6d = Math.min(this.suggestionList.size(), CommandSuggestions.this.suggestionLineLimit);
         int local5_2_mfa533fd595dfed6d = -5592406;
         boolean local6_5_mfa533fd595dfed6d = this.offset > 0;
         boolean local7_8_mfa533fd595dfed6d = this.suggestionList.size() > this.offset + local4_1_mfa533fd595dfed6d;
         boolean local8_12_mfa533fd595dfed6d = local6_5_mfa533fd595dfed6d || local7_8_mfa533fd595dfed6d;
         boolean local9_16_mfa533fd595dfed6d = this.lastMouse.x != arg1_mfa533fd595dfed6d || this.lastMouse.y != arg2_mfa533fd595dfed6d;
         if (local9_16_mfa533fd595dfed6d) {
            this.lastMouse = new Vec2(arg1_mfa533fd595dfed6d, arg2_mfa533fd595dfed6d);
         }

         if (local8_12_mfa533fd595dfed6d) {
            arg0_mfa533fd595dfed6d.fill(
               this.rect.getX(), this.rect.getY() - 1, this.rect.getX() + this.rect.getWidth(), this.rect.getY(), CommandSuggestions.this.fillColor
            );
            arg0_mfa533fd595dfed6d.fill(
               this.rect.getX(),
               this.rect.getY() + this.rect.getHeight(),
               this.rect.getX() + this.rect.getWidth(),
               this.rect.getY() + this.rect.getHeight() + 1,
               CommandSuggestions.this.fillColor
            );
            if (local6_5_mfa533fd595dfed6d) {
               for (int local10_18_mfa533fd595dfed6d = 0; local10_18_mfa533fd595dfed6d < this.rect.getWidth(); local10_18_mfa533fd595dfed6d++) {
                  if (local10_18_mfa533fd595dfed6d % 2 == 0) {
                     arg0_mfa533fd595dfed6d.fill(
                        this.rect.getX() + local10_18_mfa533fd595dfed6d,
                        this.rect.getY() - 1,
                        this.rect.getX() + local10_18_mfa533fd595dfed6d + 1,
                        this.rect.getY(),
                        -1
                     );
                  }
               }
            }

            if (local7_8_mfa533fd595dfed6d) {
               for (int local10_21_mfa533fd595dfed6d = 0; local10_21_mfa533fd595dfed6d < this.rect.getWidth(); local10_21_mfa533fd595dfed6d++) {
                  if (local10_21_mfa533fd595dfed6d % 2 == 0) {
                     arg0_mfa533fd595dfed6d.fill(
                        this.rect.getX() + local10_21_mfa533fd595dfed6d,
                        this.rect.getY() + this.rect.getHeight(),
                        this.rect.getX() + local10_21_mfa533fd595dfed6d + 1,
                        this.rect.getY() + this.rect.getHeight() + 1,
                        -1
                     );
                  }
               }
            }
         }

         boolean local10_24_mfa533fd595dfed6d = false;

         for (int local11_25_mfa533fd595dfed6d = 0; local11_25_mfa533fd595dfed6d < local4_1_mfa533fd595dfed6d; local11_25_mfa533fd595dfed6d++) {
            Suggestion local12_26_mfa533fd595dfed6d = this.suggestionList.get(local11_25_mfa533fd595dfed6d + this.offset);
            arg0_mfa533fd595dfed6d.fill(
               this.rect.getX(),
               this.rect.getY() + 12 * local11_25_mfa533fd595dfed6d,
               this.rect.getX() + this.rect.getWidth(),
               this.rect.getY() + 12 * local11_25_mfa533fd595dfed6d + 12,
               CommandSuggestions.this.fillColor
            );
            if (arg1_mfa533fd595dfed6d > this.rect.getX()
               && arg1_mfa533fd595dfed6d < this.rect.getX() + this.rect.getWidth()
               && arg2_mfa533fd595dfed6d > this.rect.getY() + 12 * local11_25_mfa533fd595dfed6d
               && arg2_mfa533fd595dfed6d < this.rect.getY() + 12 * local11_25_mfa533fd595dfed6d + 12) {
               if (local9_16_mfa533fd595dfed6d) {
                  this.select(local11_25_mfa533fd595dfed6d + this.offset);
               }

               local10_24_mfa533fd595dfed6d = true;
            }

            arg0_mfa533fd595dfed6d.drawString(
               CommandSuggestions.this.font,
               local12_26_mfa533fd595dfed6d.getText(),
               this.rect.getX() + 1,
               this.rect.getY() + 2 + 12 * local11_25_mfa533fd595dfed6d,
               local11_25_mfa533fd595dfed6d + this.offset == this.current ? -256 : -5592406
            );
         }

         if (local10_24_mfa533fd595dfed6d) {
            Message local11_33_mfa533fd595dfed6d = this.suggestionList.get(this.current).getTooltip();
            if (local11_33_mfa533fd595dfed6d != null) {
               arg0_mfa533fd595dfed6d.renderTooltip(
                  CommandSuggestions.this.font, ComponentUtils.fromMessage(local11_33_mfa533fd595dfed6d), arg1_mfa533fd595dfed6d, arg2_mfa533fd595dfed6d
               );
            }
         }
      }

      public boolean mouseClicked(int arg0_me6c9dff8ce30631e, int arg1_me6c9dff8ce30631e, int arg2_me6c9dff8ce30631e) {
         if (!this.rect.contains(arg0_me6c9dff8ce30631e, arg1_me6c9dff8ce30631e)) {
            return false;
         }

         int local4_2_me6c9dff8ce30631e = (arg1_me6c9dff8ce30631e - this.rect.getY()) / 12 + this.offset;
         if (local4_2_me6c9dff8ce30631e >= 0 && local4_2_me6c9dff8ce30631e < this.suggestionList.size()) {
            this.select(local4_2_me6c9dff8ce30631e);
            this.useSuggestion();
         }

         return true;
      }

      Component getNarrationMessage() {
         this.lastNarratedEntry = this.current;
         Suggestion local1_1_m4309a7cc219b940f = this.suggestionList.get(this.current);
         Message local2_2_m4309a7cc219b940f = local1_1_m4309a7cc219b940f.getTooltip();
         return local2_2_m4309a7cc219b940f != null
            ? Component.translatable(
               "narration.suggestion.tooltip",
               this.current + 1,
               this.suggestionList.size(),
               local1_1_m4309a7cc219b940f.getText(),
               Component.translationArg(local2_2_m4309a7cc219b940f)
            )
            : Component.translatable("narration.suggestion", this.current + 1, this.suggestionList.size(), local1_1_m4309a7cc219b940f.getText());
      }

      public void cycle(int arg0_m222774fd0abcf479) {
         this.select(this.current + arg0_m222774fd0abcf479);
         int local2_1_m222774fd0abcf479 = this.offset;
         int local3_2_m222774fd0abcf479 = this.offset + CommandSuggestions.this.suggestionLineLimit - 1;
         if (this.current < local2_1_m222774fd0abcf479) {
            this.offset = Mth.clamp(this.current, 0, Math.max(this.suggestionList.size() - CommandSuggestions.this.suggestionLineLimit, 0));
         } else if (this.current > local3_2_m222774fd0abcf479) {
            this.offset = Mth.clamp(
               this.current + CommandSuggestions.this.lineStartOffset - CommandSuggestions.this.suggestionLineLimit,
               0,
               Math.max(this.suggestionList.size() - CommandSuggestions.this.suggestionLineLimit, 0)
            );
         }
      }

      SuggestionsList(
         int arg1_mb8cebb11c6541220,
         int arg2_mb8cebb11c6541220,
         int arg3_mb8cebb11c6541220,
         List<Suggestion> arg4_mb8cebb11c6541220,
         boolean arg5_mb8cebb11c6541220
      ) {
         int local7_3_mb8cebb11c6541220 = arg1_mb8cebb11c6541220 - (CommandSuggestions.this.input.isBordered() ? 0 : 1);
         int local8_8_mb8cebb11c6541220 = CommandSuggestions.this.anchorToBottom
            ? arg2_mb8cebb11c6541220 - 3 - Math.min(arg4_mb8cebb11c6541220.size(), CommandSuggestions.this.suggestionLineLimit) * 12
            : arg2_mb8cebb11c6541220 - (CommandSuggestions.this.input.isBordered() ? 1 : 0);
         this.rect = new Rect2i(
            local7_3_mb8cebb11c6541220,
            local8_8_mb8cebb11c6541220,
            arg3_mb8cebb11c6541220 + 1,
            Math.min(arg4_mb8cebb11c6541220.size(), CommandSuggestions.this.suggestionLineLimit) * 12
         );
         this.originalContents = CommandSuggestions.this.input.getValue();
         this.lastNarratedEntry = arg5_mb8cebb11c6541220 ? -1 : 0;
         this.suggestionList = arg4_mb8cebb11c6541220;
         this.select(0);
      }

      public boolean mouseScrolled(double arg0_m79ee05f2a58b465e) {
         int local3_1_m79ee05f2a58b465e = (int)(
            CommandSuggestions.this.minecraft.mouseHandler.xpos()
               * CommandSuggestions.this.minecraft.getWindow().getGuiScaledWidth()
               / CommandSuggestions.this.minecraft.getWindow().getScreenWidth()
         );
         int local4_2_m79ee05f2a58b465e = (int)(
            CommandSuggestions.this.minecraft.mouseHandler.ypos()
               * CommandSuggestions.this.minecraft.getWindow().getGuiScaledHeight()
               / CommandSuggestions.this.minecraft.getWindow().getScreenHeight()
         );
         if (this.rect.contains(local3_1_m79ee05f2a58b465e, local4_2_m79ee05f2a58b465e)) {
            this.offset = Mth.clamp(
               (int)(this.offset - arg0_m79ee05f2a58b465e), 0, Math.max(this.suggestionList.size() - CommandSuggestions.this.suggestionLineLimit, 0)
            );
            return true;
         } else {
            return false;
         }
      }
   }
}
