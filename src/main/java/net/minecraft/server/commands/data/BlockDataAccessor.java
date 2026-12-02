package net.minecraft.server.commands.data;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockDataAccessor implements DataAccessor {
   static final SimpleCommandExceptionType ERROR_NOT_A_BLOCK_ENTITY = new SimpleCommandExceptionType(Component.translatable("commands.data.block.invalid"));
   public static final Function<String, DataCommands.DataProvider> PROVIDER = arg0_m3b5730d6ba4d0b28 -> new DataCommands.DataProvider() {
      @Override
      public DataAccessor access(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException {
         BlockPos var2 = BlockPosArgument.getLoadedBlockPos(var1, arg0_m3b5730d6ba4d0b28 + "Pos");
         BlockEntity var3 = ((CommandSourceStack)var1.getSource()).getLevel().getBlockEntity(var2);
         if (var3 == null) {
            throw BlockDataAccessor.ERROR_NOT_A_BLOCK_ENTITY.create();
         } else {
            return new BlockDataAccessor(var3, var2);
         }
      }

      @Override
      public ArgumentBuilder<CommandSourceStack, ?> wrap(
         ArgumentBuilder<CommandSourceStack, ?> var1, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> var2
      ) {
         return var1.then(
            Commands.literal("block")
               .then((ArgumentBuilder<CommandSourceStack, ?>)var2.apply(Commands.argument(arg0_m3b5730d6ba4d0b28 + "Pos", BlockPosArgument.blockPos())))
         );
      }
   };
   private final BlockEntity entity;
   private final BlockPos pos;

   @Override
   public void setData(CompoundTag arg0_maff4a0fab89d2737) {
      BlockState local2_1_maff4a0fab89d2737 = this.entity.getLevel().getBlockState(this.pos);
      this.entity.loadWithComponents(arg0_maff4a0fab89d2737, this.entity.getLevel().registryAccess());
      this.entity.setChanged();
      this.entity.getLevel().sendBlockUpdated(this.pos, local2_1_maff4a0fab89d2737, local2_1_maff4a0fab89d2737, 3);
   }

   @Override
   public Component getPrintSuccess(NbtPathArgument.NbtPath arg0_m9455e6d82b1f316a, double arg1_m9455e6d82b1f316a, int arg2_m9455e6d82b1f316a) {
      return Component.translatable(
         "commands.data.block.get",
         arg0_m9455e6d82b1f316a.asString(),
         this.pos.getX(),
         this.pos.getY(),
         this.pos.getZ(),
         String.format(Locale.ROOT, "%.2f", arg1_m9455e6d82b1f316a),
         arg2_m9455e6d82b1f316a
      );
   }

   @Override
   public CompoundTag getData() {
      return this.entity.saveWithFullMetadata(this.entity.getLevel().registryAccess());
   }

   @Override
   public Component getPrintSuccess(Tag arg0_mccb73dc08ca46977) {
      return Component.translatable(
         "commands.data.block.query", this.pos.getX(), this.pos.getY(), this.pos.getZ(), NbtUtils.toPrettyComponent(arg0_mccb73dc08ca46977)
      );
   }

   @Override
   public Component getModifiedSuccess() {
      return Component.translatable("commands.data.block.modified", this.pos.getX(), this.pos.getY(), this.pos.getZ());
   }

   public BlockDataAccessor(BlockEntity arg0_mf09ac9eb83643fc3, BlockPos arg1_mf09ac9eb83643fc3) {
      this.entity = arg0_mf09ac9eb83643fc3;
      this.pos = arg1_mf09ac9eb83643fc3;
   }
}
