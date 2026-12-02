package britva.client.command;

import britva.client.chat.ClientChat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public record CommandContext(String raw, String name, String[] args) {
   public void ok(String message) {
      this.send(Component.literal("  ok ").withStyle(ChatFormatting.GREEN).append(Component.literal(message).withStyle(ChatFormatting.GRAY)));
   }

   public void title(String title) {
      this.send(
         Component.literal("ʙʀɪᴛᴠᴀ")
            .withStyle(ChatFormatting.GOLD)
            .append(Component.literal(" » ").withStyle(ChatFormatting.DARK_GRAY))
            .append(Component.literal(title).withStyle(ChatFormatting.WHITE))
      );
   }

   public void send(Component message) {
      ClientChat.send(message);
   }

   public boolean has(int index) {
      return index >= 0 && index < this.args.length;
   }

   public void send(String message) {
      ClientChat.send(message);
   }

   public void item(String name, String description) {
      this.send(
         Component.literal("  " + name)
            .withStyle(ChatFormatting.WHITE)
            .append(Component.literal(" - " + description).withStyle(ChatFormatting.GRAY))
      );
   }

   public void usage(String usage, String description) {
      this.send(
         Component.literal("  " + usage)
            .withStyle(ChatFormatting.AQUA)
            .append(Component.literal(" - " + description).withStyle(ChatFormatting.GRAY))
      );
   }

   public boolean endsSpace() {
      return this.raw.endsWith(" ");
   }

   public String arg(int index) {
      return this.has(index) ? this.args[index] : "";
   }

   public void fail(String message) {
      this.send(Component.literal("  error ").withStyle(ChatFormatting.RED).append(Component.literal(message).withStyle(ChatFormatting.GRAY)));
   }
}
