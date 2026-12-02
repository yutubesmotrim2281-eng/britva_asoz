package net.minecraft.server.commands.data;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.CommandStorage;

public class StorageDataAccessor implements DataAccessor {
   static final SuggestionProvider<CommandSourceStack> SUGGEST_STORAGE = (arg0_m9148e0c4423b4204, arg1_m9148e0c4423b4204) -> SharedSuggestionProvider.suggestResource(
      getGlobalTags(arg0_m9148e0c4423b4204).keys(), arg1_m9148e0c4423b4204
   );
   public static final Function<String, DataCommands.DataProvider> PROVIDER = arg0_m967ef7ced534c27e -> new DataCommands.DataProvider() {
      @Override
      public DataAccessor access(CommandContext<CommandSourceStack> var1) {
         return new StorageDataAccessor(StorageDataAccessor.getGlobalTags(var1), ResourceLocationArgument.getId(var1, arg0_m967ef7ced534c27e));
      }

      @Override
      public ArgumentBuilder<CommandSourceStack, ?> wrap(
         ArgumentBuilder<CommandSourceStack, ?> var1, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> var2
      ) {
         return var1.then(
            Commands.literal("storage")
               .then(
                  (ArgumentBuilder<CommandSourceStack, ?>)var2.apply(
                     Commands.argument(arg0_m967ef7ced534c27e, ResourceLocationArgument.id()).suggests(StorageDataAccessor.SUGGEST_STORAGE)
                  )
               )
         );
      }
   };
   private final CommandStorage storage;
   private final ResourceLocation id;

   @Override
   public Component getPrintSuccess(Tag arg0_mddd4b4ab70e08a46) {
      return Component.translatable("commands.data.storage.query", Component.translationArg(this.id), NbtUtils.toPrettyComponent(arg0_mddd4b4ab70e08a46));
   }

   StorageDataAccessor(CommandStorage arg0_m6424f0c63cf917c8, ResourceLocation arg1_m6424f0c63cf917c8) {
      this.storage = arg0_m6424f0c63cf917c8;
      this.id = arg1_m6424f0c63cf917c8;
   }

   @Override
   public void setData(CompoundTag arg0_m820c6f8a377adf16) {
      this.storage.set(this.id, arg0_m820c6f8a377adf16);
   }

   @Override
   public CompoundTag getData() {
      return this.storage.get(this.id);
   }

   static CommandStorage getGlobalTags(CommandContext<CommandSourceStack> arg0_mbdc76fa8827c0742) {
      return arg0_mbdc76fa8827c0742.getSource().getServer().getCommandStorage();
   }

   @Override
   public Component getModifiedSuccess() {
      return Component.translatable("commands.data.storage.modified", Component.translationArg(this.id));
   }

   @Override
   public Component getPrintSuccess(NbtPathArgument.NbtPath arg0_m63e1174fb8a44d7f, double arg1_m63e1174fb8a44d7f, int arg2_m63e1174fb8a44d7f) {
      return Component.translatable(
         "commands.data.storage.get",
         arg0_m63e1174fb8a44d7f.asString(),
         Component.translationArg(this.id),
         String.format(Locale.ROOT, "%.2f", arg1_m63e1174fb8a44d7f),
         arg2_m63e1174fb8a44d7f
      );
   }
}
