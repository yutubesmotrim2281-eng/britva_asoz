package net.minecraft.server.commands.data;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class EntityDataAccessor implements DataAccessor {
   private static final SimpleCommandExceptionType ERROR_NO_PLAYERS = new SimpleCommandExceptionType(Component.translatable("commands.data.entity.invalid"));
   public static final Function<String, DataCommands.DataProvider> PROVIDER = arg0_m035eaeccd5287d56 -> new DataCommands.DataProvider() {
      @Override
      public DataAccessor access(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException {
         return new EntityDataAccessor(EntityArgument.getEntity(var1, arg0_m035eaeccd5287d56));
      }

      @Override
      public ArgumentBuilder<CommandSourceStack, ?> wrap(
         ArgumentBuilder<CommandSourceStack, ?> var1, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> var2
      ) {
         return var1.then(
            Commands.literal("entity")
               .then((ArgumentBuilder<CommandSourceStack, ?>)var2.apply(Commands.argument(arg0_m035eaeccd5287d56, EntityArgument.entity())))
         );
      }
   };
   private final Entity entity;

   @Override
   public Component getPrintSuccess(Tag arg0_m7a35d4f0f41bd108) {
      return Component.translatable("commands.data.entity.query", this.entity.getDisplayName(), NbtUtils.toPrettyComponent(arg0_m7a35d4f0f41bd108));
   }

   @Override
   public Component getModifiedSuccess() {
      return Component.translatable("commands.data.entity.modified", this.entity.getDisplayName());
   }

   @Override
   public CompoundTag getData() {
      return NbtPredicate.getEntityTagToCompare(this.entity);
   }

   @Override
   public void setData(CompoundTag arg0_ma0f98cef8ffa6726) throws CommandSyntaxException {
      if (this.entity instanceof Player) {
         throw ERROR_NO_PLAYERS.create();
      }

      UUID local2_2_ma0f98cef8ffa6726 = this.entity.getUUID();
      this.entity.load(arg0_ma0f98cef8ffa6726);
      this.entity.setUUID(local2_2_ma0f98cef8ffa6726);
   }

   public EntityDataAccessor(Entity arg0_m9a659aedb88e0f73) {
      this.entity = arg0_m9a659aedb88e0f73;
   }

   @Override
   public Component getPrintSuccess(NbtPathArgument.NbtPath arg0_ma9de79a1b7100ebd, double arg1_ma9de79a1b7100ebd, int arg2_ma9de79a1b7100ebd) {
      return Component.translatable(
         "commands.data.entity.get",
         arg0_ma9de79a1b7100ebd.asString(),
         this.entity.getDisplayName(),
         String.format(Locale.ROOT, "%.2f", arg1_ma9de79a1b7100ebd),
         arg2_ma9de79a1b7100ebd
      );
   }
}
