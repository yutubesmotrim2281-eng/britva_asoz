package baritone.api.command.helpers;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.utils.Helper;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

public class Paginator<E> implements Helper {
   public final List<E> entries;
   public int pageSize = 8;
   public int page = 1;

   public Paginator<E> skipPages(int arg0_m9431bb66b834f487) {
      this.page += arg0_m9431bb66b834f487;
      return this;
   }

   public void display(Function<E, Component> arg0_m70d421e8bd16f39c) {
      this.display(arg0_m70d421e8bd16f39c, null);
   }

   public Paginator<E> setPageSize(int arg0_m7fd7416ca543638f) {
      this.pageSize = arg0_m7fd7416ca543638f;
      return this;
   }

   public void display(Function<E, Component> arg0_m5dbc92c29ba8a988, String arg1_m5dbc92c29ba8a988) {
      int local3_1_m5dbc92c29ba8a988 = (this.page - 1) * this.pageSize;

      for (int local4_2_m5dbc92c29ba8a988 = local3_1_m5dbc92c29ba8a988;
         local4_2_m5dbc92c29ba8a988 < local3_1_m5dbc92c29ba8a988 + this.pageSize;
         local4_2_m5dbc92c29ba8a988++
      ) {
         if (local4_2_m5dbc92c29ba8a988 < this.entries.size()) {
            this.logDirect(arg0_m5dbc92c29ba8a988.apply(this.entries.get(local4_2_m5dbc92c29ba8a988)));
         } else {
            this.logDirect("--", ChatFormatting.DARK_GRAY);
         }
      }

      boolean local4_8_m5dbc92c29ba8a988 = arg1_m5dbc92c29ba8a988 != null && this.validPage(this.page - 1);
      boolean local5_11_m5dbc92c29ba8a988 = arg1_m5dbc92c29ba8a988 != null && this.validPage(this.page + 1);
      MutableComponent local6_12_m5dbc92c29ba8a988 = Component.literal("<<");
      if (local4_8_m5dbc92c29ba8a988) {
         local6_12_m5dbc92c29ba8a988.setStyle(
            local6_12_m5dbc92c29ba8a988.getStyle()
               .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("%s %d", arg1_m5dbc92c29ba8a988, this.page - 1)))
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to view previous page")))
         );
      } else {
         local6_12_m5dbc92c29ba8a988.setStyle(local6_12_m5dbc92c29ba8a988.getStyle().withColor(ChatFormatting.DARK_GRAY));
      }

      MutableComponent local7_15_m5dbc92c29ba8a988 = Component.literal(">>");
      if (local5_11_m5dbc92c29ba8a988) {
         local7_15_m5dbc92c29ba8a988.setStyle(
            local7_15_m5dbc92c29ba8a988.getStyle()
               .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("%s %d", arg1_m5dbc92c29ba8a988, this.page + 1)))
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to view next page")))
         );
      } else {
         local7_15_m5dbc92c29ba8a988.setStyle(local7_15_m5dbc92c29ba8a988.getStyle().withColor(ChatFormatting.DARK_GRAY));
      }

      MutableComponent local8_18_m5dbc92c29ba8a988 = Component.literal("");
      local8_18_m5dbc92c29ba8a988.setStyle(local8_18_m5dbc92c29ba8a988.getStyle().withColor(ChatFormatting.GRAY));
      local8_18_m5dbc92c29ba8a988.append(local6_12_m5dbc92c29ba8a988);
      local8_18_m5dbc92c29ba8a988.append(" | ");
      local8_18_m5dbc92c29ba8a988.append(local7_15_m5dbc92c29ba8a988);
      local8_18_m5dbc92c29ba8a988.append(String.format(" %d/%d", this.page, this.getMaxPage()));
      this.logDirect(local8_18_m5dbc92c29ba8a988);
   }

   public Paginator(E... arg0_m8d4b52cc2f3ffa53) {
      this.entries = Arrays.asList(arg0_m8d4b52cc2f3ffa53);
   }

   public static <T> void paginate(
      IArgConsumer arg0_m216744cd03f50413,
      Paginator<T> arg1_m216744cd03f50413,
      Runnable arg2_m216744cd03f50413,
      Function<T, Component> arg3_m216744cd03f50413,
      String arg4_m216744cd03f50413
   ) throws CommandException {
      int local5_1_m216744cd03f50413 = 1;
      arg0_m216744cd03f50413.requireMax(1);
      if (arg0_m216744cd03f50413.hasAny()) {
         local5_1_m216744cd03f50413 = arg0_m216744cd03f50413.getAs(Integer.class);
         if (!arg1_m216744cd03f50413.validPage(local5_1_m216744cd03f50413)) {
            throw new CommandInvalidTypeException(
               arg0_m216744cd03f50413.consumed(),
               String.format("a valid page (1-%d)", arg1_m216744cd03f50413.getMaxPage()),
               arg0_m216744cd03f50413.consumed().getValue()
            );
         }
      }

      arg1_m216744cd03f50413.skipPages(local5_1_m216744cd03f50413 - arg1_m216744cd03f50413.page);
      if (arg2_m216744cd03f50413 != null) {
         arg2_m216744cd03f50413.run();
      }

      arg1_m216744cd03f50413.display(arg3_m216744cd03f50413, arg4_m216744cd03f50413);
   }

   public static <T> void paginate(
      IArgConsumer arg0_m47dfd3dd51c200b8, T[] arg1_m47dfd3dd51c200b8, Function<T, Component> arg2_m47dfd3dd51c200b8, String arg3_m47dfd3dd51c200b8
   ) throws CommandException {
      paginate(arg0_m47dfd3dd51c200b8, Arrays.asList(arg1_m47dfd3dd51c200b8), null, arg2_m47dfd3dd51c200b8, arg3_m47dfd3dd51c200b8);
   }

   public static <T> void paginate(
      IArgConsumer arg0_m4551ef070902dfc1, Paginator<T> arg1_m4551ef070902dfc1, Function<T, Component> arg2_m4551ef070902dfc1, String arg3_m4551ef070902dfc1
   ) throws CommandException {
      paginate(arg0_m4551ef070902dfc1, arg1_m4551ef070902dfc1, null, arg2_m4551ef070902dfc1, arg3_m4551ef070902dfc1);
   }

   public static <T> void paginate(
      IArgConsumer arg0_mb8dc527fd6d7b77c, Paginator<T> arg1_mb8dc527fd6d7b77c, Runnable arg2_mb8dc527fd6d7b77c, Function<T, Component> arg3_mb8dc527fd6d7b77c
   ) throws CommandException {
      paginate(arg0_mb8dc527fd6d7b77c, arg1_mb8dc527fd6d7b77c, arg2_mb8dc527fd6d7b77c, arg3_mb8dc527fd6d7b77c, null);
   }

   public static <T> void paginate(
      IArgConsumer arg0_mab8706c7102d4d32, List<T> arg1_mab8706c7102d4d32, Function<T, Component> arg2_mab8706c7102d4d32, String arg3_mab8706c7102d4d32
   ) throws CommandException {
      paginate(arg0_mab8706c7102d4d32, new Paginator<>(arg1_mab8706c7102d4d32), null, arg2_mab8706c7102d4d32, arg3_mab8706c7102d4d32);
   }

   public int getMaxPage() {
      return (this.entries.size() - 1) / this.pageSize + 1;
   }

   public static <T> void paginate(
      IArgConsumer arg0_m409e13c954aa1748, T[] arg1_m409e13c954aa1748, Runnable arg2_m409e13c954aa1748, Function<T, Component> arg3_m409e13c954aa1748
   ) throws CommandException {
      paginate(arg0_m409e13c954aa1748, Arrays.asList(arg1_m409e13c954aa1748), arg2_m409e13c954aa1748, arg3_m409e13c954aa1748, null);
   }

   public static <T> void paginate(
      IArgConsumer arg0_m227f0ab0948d9fe2, List<T> arg1_m227f0ab0948d9fe2, Runnable arg2_m227f0ab0948d9fe2, Function<T, Component> arg3_m227f0ab0948d9fe2
   ) throws CommandException {
      paginate(arg0_m227f0ab0948d9fe2, new Paginator<>(arg1_m227f0ab0948d9fe2), arg2_m227f0ab0948d9fe2, arg3_m227f0ab0948d9fe2, null);
   }

   public boolean validPage(int arg0_mdf31c86564f3802a) {
      return arg0_mdf31c86564f3802a > 0 && arg0_mdf31c86564f3802a <= this.getMaxPage();
   }

   public static <T> void paginate(IArgConsumer arg0_m834d7ec6557cf6e6, Paginator<T> arg1_m834d7ec6557cf6e6, Function<T, Component> arg2_m834d7ec6557cf6e6) throws CommandException {
      paginate(arg0_m834d7ec6557cf6e6, arg1_m834d7ec6557cf6e6, null, arg2_m834d7ec6557cf6e6, null);
   }

   public Paginator(List<E> arg0_mf28261f36603ea64) {
      this.entries = arg0_mf28261f36603ea64;
   }

   public static <T> void paginate(
      IArgConsumer arg0_m0ced7439c8c9134d,
      T[] arg1_m0ced7439c8c9134d,
      Runnable arg2_m0ced7439c8c9134d,
      Function<T, Component> arg3_m0ced7439c8c9134d,
      String arg4_m0ced7439c8c9134d
   ) throws CommandException {
      paginate(arg0_m0ced7439c8c9134d, Arrays.asList(arg1_m0ced7439c8c9134d), arg2_m0ced7439c8c9134d, arg3_m0ced7439c8c9134d, arg4_m0ced7439c8c9134d);
   }

   public static <T> void paginate(IArgConsumer arg0_m9ac87f61970a9505, List<T> arg1_m9ac87f61970a9505, Function<T, Component> arg2_m9ac87f61970a9505) throws CommandException {
      paginate(arg0_m9ac87f61970a9505, new Paginator<>(arg1_m9ac87f61970a9505), null, arg2_m9ac87f61970a9505, null);
   }

   public static <T> void paginate(
      IArgConsumer arg0_mb07a3b762245a29f,
      List<T> arg1_mb07a3b762245a29f,
      Runnable arg2_mb07a3b762245a29f,
      Function<T, Component> arg3_mb07a3b762245a29f,
      String arg4_mb07a3b762245a29f
   ) throws CommandException {
      paginate(arg0_mb07a3b762245a29f, new Paginator<>(arg1_mb07a3b762245a29f), arg2_mb07a3b762245a29f, arg3_mb07a3b762245a29f, arg4_mb07a3b762245a29f);
   }

   public static <T> void paginate(IArgConsumer arg0_m9811c156d020be5c, T[] arg1_m9811c156d020be5c, Function<T, Component> arg2_m9811c156d020be5c) throws CommandException {
      paginate(arg0_m9811c156d020be5c, Arrays.asList(arg1_m9811c156d020be5c), null, arg2_m9811c156d020be5c, null);
   }
}
