package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.commands.arguments.SignedArgument;

public class MessageArgument implements net.minecraft.commands.arguments.SignedArgument<MessageArgument.Message> {
   private static final Collection<String> EXAMPLES = Arrays.asList("Hello world!", "foo", "@e", "Hello @p :)");
   static final Dynamic2CommandExceptionType TOO_LONG = new Dynamic2CommandExceptionType(
      (var0, var1) -> Component.translatableEscape("argument.message.too_long", var0, var1)
   );

   public MessageArgument.Message parse(StringReader var1) throws CommandSyntaxException {
      return MessageArgument.Message.parseText(var1, true);
   }

   public static Component getMessage(CommandContext<CommandSourceStack> var0, String var1) throws CommandSyntaxException {
      MessageArgument.Message var2 = var0.getArgument(var1, MessageArgument.Message.class);
      return var2.resolveComponent((CommandSourceStack)var0.getSource());
   }

   public static void resolveChatMessage(CommandContext<CommandSourceStack> var0, String var1, Consumer<PlayerChatMessage> var2) throws CommandSyntaxException {
      MessageArgument.Message var3 = var0.getArgument(var1, MessageArgument.Message.class);
      CommandSourceStack var4 = (CommandSourceStack)var0.getSource();
      Component var5 = var3.resolveComponent(var4);
      CommandSigningContext var6 = var4.getSigningContext();
      PlayerChatMessage var7 = var6.getArgument(var1);
      if (var7 != null) {
         resolveSignedMessage(var2, var4, var7.withUnsignedContent(var5));
      } else {
         resolveDisguisedMessage(var2, var4, PlayerChatMessage.system(var3.text).withUnsignedContent(var5));
      }
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static MessageArgument message() {
      return new MessageArgument();
   }

   private static void resolveDisguisedMessage(Consumer<PlayerChatMessage> var0, CommandSourceStack var1, PlayerChatMessage var2) {
      ChatDecorator var3 = var1.getServer().getChatDecorator();
      Component var4 = var3.decorate(var1.getPlayer(), var2.decoratedContent());
      var0.accept(var2.withUnsignedContent(var4));
   }

   public <S> MessageArgument.Message parse(StringReader var1, @Nullable S var2) throws CommandSyntaxException {
      return MessageArgument.Message.parseText(var1, EntitySelectorParser.allowSelectors(var2));
   }

   private static CompletableFuture<FilteredText> filterPlainText(CommandSourceStack var0, PlayerChatMessage var1) {
      ServerPlayer var2 = var0.getPlayer();
      return var2 != null && var1.hasSignatureFrom(var2.getUUID())
         ? var2.getTextFilter().processStreamMessage(var1.signedContent())
         : CompletableFuture.completedFuture(FilteredText.passThrough(var1.signedContent()));
   }

   private static void resolveSignedMessage(Consumer<PlayerChatMessage> var0, CommandSourceStack var1, PlayerChatMessage var2) {
      MinecraftServer var3 = var1.getServer();
      java.util.concurrent.CompletableFuture<net.minecraft.server.network.FilteredText> var4 = filterPlainText(var1, var2);
      Component var5 = var3.getChatDecorator().decorate(var1.getPlayer(), var2.decoratedContent());
      var1.getChatMessageChainer().append(var4, var3x -> {
         PlayerChatMessage var4x = var2.withUnsignedContent(var5).filter(var3x.mask());
         var0.accept(var4x);
      });
   }

   public record Message(String text, MessageArgument.Part[] parts) {
      public Component toComponent(CommandSourceStack arg0_mb5e01f1b6f216d3a, boolean arg1_mb5e01f1b6f216d3a) throws CommandSyntaxException {
         if (this.parts.length != 0 && arg1_mb5e01f1b6f216d3a) {
            MutableComponent local3_1_mb5e01f1b6f216d3a = Component.literal(this.text.substring(0, this.parts[0].start()));
            int local4_2_mb5e01f1b6f216d3a = this.parts[0].start();

            for (MessageArgument.Part local8_4_mb5e01f1b6f216d3a : this.parts) {
               Component local9_5_mb5e01f1b6f216d3a = local8_4_mb5e01f1b6f216d3a.toComponent(arg0_mb5e01f1b6f216d3a);
               if (local4_2_mb5e01f1b6f216d3a < local8_4_mb5e01f1b6f216d3a.start()) {
                  local3_1_mb5e01f1b6f216d3a.append(this.text.substring(local4_2_mb5e01f1b6f216d3a, local8_4_mb5e01f1b6f216d3a.start()));
               }

               local3_1_mb5e01f1b6f216d3a.append(local9_5_mb5e01f1b6f216d3a);
               local4_2_mb5e01f1b6f216d3a = local8_4_mb5e01f1b6f216d3a.end();
            }

            if (local4_2_mb5e01f1b6f216d3a < this.text.length()) {
               local3_1_mb5e01f1b6f216d3a.append(this.text.substring(local4_2_mb5e01f1b6f216d3a));
            }

            return local3_1_mb5e01f1b6f216d3a;
         } else {
            return Component.literal(this.text);
         }
      }

      Component resolveComponent(CommandSourceStack arg0_mebcbe16925575fb4) throws CommandSyntaxException {
         return this.toComponent(arg0_mebcbe16925575fb4, EntitySelectorParser.allowSelectors(arg0_mebcbe16925575fb4));
      }

      public static MessageArgument.Message parseText(StringReader arg0_m61ae4fadd1262fdf, boolean arg1_m61ae4fadd1262fdf) throws CommandSyntaxException {
         if (arg0_m61ae4fadd1262fdf.getRemainingLength() > 256) {
            throw MessageArgument.TOO_LONG.create(arg0_m61ae4fadd1262fdf.getRemainingLength(), 256);
         }

         String local2_2_m61ae4fadd1262fdf = arg0_m61ae4fadd1262fdf.getRemaining();
         if (!arg1_m61ae4fadd1262fdf) {
            arg0_m61ae4fadd1262fdf.setCursor(arg0_m61ae4fadd1262fdf.getTotalLength());
            return new MessageArgument.Message(local2_2_m61ae4fadd1262fdf, new MessageArgument.Part[0]);
         }

         List<MessageArgument.Part> local3_4_m61ae4fadd1262fdf = Lists.newArrayList();
         int local4_5_m61ae4fadd1262fdf = arg0_m61ae4fadd1262fdf.getCursor();

         while (true) {
            int local5_7_m61ae4fadd1262fdf;
            EntitySelector local6_9_m61ae4fadd1262fdf;
            while (true) {
               if (!arg0_m61ae4fadd1262fdf.canRead()) {
                  return new MessageArgument.Message(local2_2_m61ae4fadd1262fdf, local3_4_m61ae4fadd1262fdf.toArray(new MessageArgument.Part[0]));
               }

               if (arg0_m61ae4fadd1262fdf.peek() == '@') {
                  local5_7_m61ae4fadd1262fdf = arg0_m61ae4fadd1262fdf.getCursor();

                  try {
                     EntitySelectorParser local7_8_m61ae4fadd1262fdf = new EntitySelectorParser(arg0_m61ae4fadd1262fdf, true);
                     local6_9_m61ae4fadd1262fdf = local7_8_m61ae4fadd1262fdf.parse();
                     break;
                  } catch (CommandSyntaxException local7_11_m61ae4fadd1262fdf) {
                     if (local7_11_m61ae4fadd1262fdf.getType() != EntitySelectorParser.ERROR_MISSING_SELECTOR_TYPE
                        && local7_11_m61ae4fadd1262fdf.getType() != EntitySelectorParser.ERROR_UNKNOWN_SELECTOR_TYPE) {
                        throw local7_11_m61ae4fadd1262fdf;
                     }

                     arg0_m61ae4fadd1262fdf.setCursor(local5_7_m61ae4fadd1262fdf + 1);
                  }
               } else {
                  arg0_m61ae4fadd1262fdf.skip();
               }
            }

            local3_4_m61ae4fadd1262fdf.add(
               new MessageArgument.Part(
                  local5_7_m61ae4fadd1262fdf - local4_5_m61ae4fadd1262fdf,
                  arg0_m61ae4fadd1262fdf.getCursor() - local4_5_m61ae4fadd1262fdf,
                  local6_9_m61ae4fadd1262fdf
               )
            );
         }
      }
   }

   public record Part(int start, int end, EntitySelector selector) {
      public Component toComponent(CommandSourceStack arg0_m71e68961ca738982) throws CommandSyntaxException {
         return EntitySelector.joinNames(this.selector.findEntities(arg0_m71e68961ca738982));
      }
   }
}
