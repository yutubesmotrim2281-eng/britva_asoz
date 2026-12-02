package net.minecraft.network.chat;

import java.util.Arrays;
import java.util.Collection;

public class CommonComponents {
   public static final Component EMPTY = Component.empty();
   public static final Component OPTION_ON = Component.translatable("options.on");
   public static final Component OPTION_OFF = Component.translatable("options.off");
   public static final Component GUI_DONE = Component.translatable("gui.done");
   public static final Component GUI_CANCEL = Component.translatable("gui.cancel");
   public static final Component GUI_YES = Component.translatable("gui.yes");
   public static final Component GUI_NO = Component.translatable("gui.no");
   public static final Component GUI_OK = Component.translatable("gui.ok");
   public static final Component GUI_PROCEED = Component.translatable("gui.proceed");
   public static final Component GUI_CONTINUE = Component.translatable("gui.continue");
   public static final Component GUI_BACK = Component.translatable("gui.back");
   public static final Component GUI_TO_TITLE = Component.translatable("gui.toTitle");
   public static final Component GUI_ACKNOWLEDGE = Component.translatable("gui.acknowledge");
   public static final Component GUI_OPEN_IN_BROWSER = Component.translatable("chat.link.open");
   public static final Component GUI_COPY_LINK_TO_CLIPBOARD = Component.translatable("gui.copy_link_to_clipboard");
   public static final Component GUI_DISCONNECT = Component.translatable("menu.disconnect");
   public static final Component TRANSFER_CONNECT_FAILED = Component.translatable("connect.failed.transfer");
   public static final Component CONNECT_FAILED = Component.translatable("connect.failed");
   public static final Component NEW_LINE = Component.literal("\n");
   public static final Component NARRATION_SEPARATOR = Component.literal(". ");
   public static final Component ELLIPSIS = Component.literal("...");
   public static final Component SPACE = space();

   public static Component optionStatus(boolean arg0_m7f8ac217bf8db984) {
      return arg0_m7f8ac217bf8db984 ? OPTION_ON : OPTION_OFF;
   }

   public static MutableComponent optionStatus(Component arg0_mb906cfd2dc36a495, boolean arg1_mb906cfd2dc36a495) {
      return Component.translatable(arg1_mb906cfd2dc36a495 ? "options.on.composed" : "options.off.composed", arg0_mb906cfd2dc36a495);
   }

   public static MutableComponent joinForNarration(Component... arg0_m07ebb4dcd1a29f1b) {
      MutableComponent local1_1_m07ebb4dcd1a29f1b = Component.empty();

      for (int local2_2_m07ebb4dcd1a29f1b = 0; local2_2_m07ebb4dcd1a29f1b < arg0_m07ebb4dcd1a29f1b.length; local2_2_m07ebb4dcd1a29f1b++) {
         local1_1_m07ebb4dcd1a29f1b.append(arg0_m07ebb4dcd1a29f1b[local2_2_m07ebb4dcd1a29f1b]);
         if (local2_2_m07ebb4dcd1a29f1b != arg0_m07ebb4dcd1a29f1b.length - 1) {
            local1_1_m07ebb4dcd1a29f1b.append(NARRATION_SEPARATOR);
         }
      }

      return local1_1_m07ebb4dcd1a29f1b;
   }

   public static Component joinLines(Component... arg0_m392710d6601aa9cd) {
      return joinLines(Arrays.asList(arg0_m392710d6601aa9cd));
   }

   public static MutableComponent optionNameValue(Component arg0_mb4737fdc4bd2cffb, Component arg1_mb4737fdc4bd2cffb) {
      return Component.translatable("options.generic_value", arg0_mb4737fdc4bd2cffb, arg1_mb4737fdc4bd2cffb);
   }

   public static MutableComponent space() {
      return Component.literal(" ");
   }

   public static MutableComponent hours(long arg0_mc727e0c2b957f07e) {
      return Component.translatable("gui.hours", arg0_mc727e0c2b957f07e);
   }

   public static Component joinLines(Collection<? extends Component> arg0_m64d1aef7843ec4d5) {
      return ComponentUtils.formatList(arg0_m64d1aef7843ec4d5, NEW_LINE);
   }

   public static MutableComponent minutes(long arg0_mf83749cb2db50199) {
      return Component.translatable("gui.minutes", arg0_mf83749cb2db50199);
   }

   public static MutableComponent days(long arg0_m2d5ef84ae0585e0f) {
      return Component.translatable("gui.days", arg0_m2d5ef84ae0585e0f);
   }
}
