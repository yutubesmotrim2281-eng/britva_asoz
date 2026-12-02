package britva.client.chat;

import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.ui.theme.ThemeManager;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ClientChat implements MinecraftAccess {
   private static final ConcurrentLinkedQueue<Component> pendingMessages = new ConcurrentLinkedQueue<>();
   private static final String ч8 = "ʙʀɪᴛᴠᴀ";
   private static final int BOT_LABEL_COLOR = 5636095;
   private static final String BRAND_PREFIX_OPEN = "[";
   private static final int BRAND_PREFIX_OPEN_COLOR = 11184810;
   private static final String BRAND_LABEL = "ʙʀɪᴛᴠᴀ";
   private static final String BRAND_PREFIX_CLOSE = "] ";
   private static final int BRAND_PREFIX_CLOSE_COLOR = 11184810;
   private static final int EMPTY_GRADIENT_COLOR = 16777215;
   private static final int SINGLE_GRADIENT_RGB_MASK = 16777215;
   private static final int LAST_GRADIENT_RGB_MASK = 16777215;

   public static void send(String message) {
      queueOrSend(prependBrand(prependBotLabel(Component.literal(message))));
   }

   private static MutableComponent gradientText(String text) {
      MutableComponent result = Component.empty();
      int[] colors = ThemeManager.getInstance().getSelected().colors();
      int length = text.length();

      for (int index = 0; index < length; index++) {
         float progress = length <= 1 ? 0.0F : (float)index / (length - 1);
         int color = sampleGradient(colors, progress);
         result.append(
            Component.literal(String.valueOf(text.charAt(index))).withColor(color)
         );
      }

      return result;
   }

   private static int sampleGradient(int[] colors, float progress) {
      if (colors != null && colors.length != 0) {
         if (colors.length == 1) {
            return colors[0] & SINGLE_GRADIENT_RGB_MASK;
         }

         progress = Math.max(0.0F, Math.min(1.0F, progress));
         float scaledProgress = progress * (colors.length - 1);
         int segment = (int)scaledProgress;
         if (segment >= colors.length - 1) {
            return colors[colors.length - 1] & LAST_GRADIENT_RGB_MASK;
         }

         float segmentProgress = scaledProgress - segment;
         return interpolateRgb(
            colors[segment], colors[segment + 1], segmentProgress
         );
      } else {
         return EMPTY_GRADIENT_COLOR;
      }
   }

   public static void flushPendingMessages() {
      Component message;
      while ((message = pendingMessages.poll()) != null) {
         try {
            mc.gui.getChat().addMessage(message);
         } catch (Throwable operationFailure) {
         }
      }
   }

   private static Component prependBrand(Component message) {
      MutableComponent brandedMessage = Component.empty();
      brandedMessage.append(Component.literal(BRAND_PREFIX_OPEN).withColor(BRAND_PREFIX_OPEN_COLOR));
      brandedMessage.append(gradientText(BRAND_LABEL));
      brandedMessage.append(Component.literal(BRAND_PREFIX_CLOSE).withColor(BRAND_PREFIX_CLOSE_COLOR));
      brandedMessage.append(message);
      return brandedMessage;
   }

   public static void sendRaw(Object message) {
      queueOrSend(prependBotLabel(Component.literal(message + "")));
   }

   public static void send(String message, ChatFormatting... formatting) {
      send(Component.literal(message).withStyle(formatting));
   }

   private static Component prependBotLabel(Component message) {
      try {
         BotSessionManager sessionManager = BotSessionManager.getInstance();
         if (sessionManager.isContextSwapped()) {
            return Component.empty()
               .append(Component.literal("[" + sessionManager.getCurrentAccountName() + "] ").withColor(BOT_LABEL_COLOR))
               .append(message);
         }
      } catch (Throwable operationFailure) {
      }

      return message;
   }

   public static void send(String message, int color) {
      send(Component.literal(message).withColor(color));
   }

   private static void queueOrSend(Component message) {
      try {
         if (BotSessionManager.getInstance().isContextSwapped()) {
            pendingMessages.add(message);
            return;
         }
      } catch (Throwable operationFailure) {
      }

      getCurrentChat().addMessage(message);
   }

   public static void send(Component message) {
      queueOrSend(prependBrand(prependBotLabel(message)));
   }

   private static int interpolateRgb(int firstColor, int secondColor, float progress) {
      int firstRed = firstColor >> 16 & 0xFF;
      int firstGreen = firstColor >> 8 & 0xFF;
      int firstBlue = firstColor & 0xFF;
      int secondRed = secondColor >> 16 & 0xFF;
      int secondGreen = secondColor >> 8 & 0xFF;
      int secondBlue = secondColor & 0xFF;
      int red = Math.round(
         firstRed + (secondRed - firstRed) * progress
      );
      int green = Math.round(
         firstGreen + (secondGreen - firstGreen) * progress
      );
      int blue = Math.round(
         firstBlue + (secondBlue - firstBlue) * progress
      );
      return red << 16 | green << 8 | blue;
   }

   private static ChatComponent getCurrentChat() {
      try {
         return BotSessionManager.getInstance().getForegroundGui().getChat();
      } catch (Throwable unavailableBotChat) {
         return mc.gui.getChat();
      }
   }
}
