package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class LecternBlockEntity extends BlockEntity implements MenuProvider, Clearable {
   public static final int DATA_PAGE = 0;
   public static final int NUM_DATA = 1;
   public static final int SLOT_BOOK = 0;
   public static final int NUM_SLOTS = 1;
   private final Container bookAccess = new Container() {
      @Override
      public void setItem(int arg0_mf66a7d12c9b59d08, ItemStack arg1_mf66a7d12c9b59d08) {
      }

      @Override
      public boolean isEmpty() {
         return LecternBlockEntity.this.book.isEmpty();
      }

      @Override
      public void clearContent() {
      }

      @Override
      public int getContainerSize() {
         return 1;
      }

      @Override
      public void setChanged() {
         LecternBlockEntity.this.setChanged();
      }

      @Override
      public ItemStack removeItemNoUpdate(int arg0_m9d170b564c4adf8b) {
         if (arg0_m9d170b564c4adf8b == 0) {
            ItemStack local2_1_m9d170b564c4adf8b = LecternBlockEntity.this.book;
            LecternBlockEntity.this.book = ItemStack.EMPTY;
            LecternBlockEntity.this.onBookItemRemove();
            return local2_1_m9d170b564c4adf8b;
         } else {
            return ItemStack.EMPTY;
         }
      }

      @Override
      public ItemStack getItem(int arg0_m2ca5cf2691fa6016) {
         return arg0_m2ca5cf2691fa6016 == 0 ? LecternBlockEntity.this.book : ItemStack.EMPTY;
      }

      @Override
      public ItemStack removeItem(int arg0_mab750c8c99d9192b, int arg1_mab750c8c99d9192b) {
         if (arg0_mab750c8c99d9192b == 0) {
            ItemStack local3_1_mab750c8c99d9192b = LecternBlockEntity.this.book.split(arg1_mab750c8c99d9192b);
            if (LecternBlockEntity.this.book.isEmpty()) {
               LecternBlockEntity.this.onBookItemRemove();
            }

            return local3_1_mab750c8c99d9192b;
         } else {
            return ItemStack.EMPTY;
         }
      }

      @Override
      public int getMaxStackSize() {
         return 1;
      }

      @Override
      public boolean canPlaceItem(int arg0_m67aaf4855bb402ae, ItemStack arg1_m67aaf4855bb402ae) {
         return false;
      }

      @Override
      public boolean stillValid(Player arg0_mfcd90a8336083cb7) {
         return Container.stillValidBlockEntity(LecternBlockEntity.this, arg0_mfcd90a8336083cb7) && LecternBlockEntity.this.hasBook();
      }
   };
   private final ContainerData dataAccess = new ContainerData() {
      @Override
      public int getCount() {
         return 1;
      }

      @Override
      public void set(int arg0_m5a1af08a8af59975, int arg1_m5a1af08a8af59975) {
         if (arg0_m5a1af08a8af59975 == 0) {
            LecternBlockEntity.this.setPage(arg1_m5a1af08a8af59975);
         }
      }

      @Override
      public int get(int arg0_m7e4e264603904c4c) {
         return arg0_m7e4e264603904c4c == 0 ? LecternBlockEntity.this.page : 0;
      }
   };
   ItemStack book = ItemStack.EMPTY;
   int page;
   private int pageCount;

   private static int getPageCount(ItemStack arg0_mfe9aa8c65cba425c) {
      WrittenBookContent local1_1_mfe9aa8c65cba425c = arg0_mfe9aa8c65cba425c.get(DataComponents.WRITTEN_BOOK_CONTENT);
      if (local1_1_mfe9aa8c65cba425c != null) {
         return local1_1_mfe9aa8c65cba425c.pages().size();
      }

      WritableBookContent local2_3_mfe9aa8c65cba425c = arg0_mfe9aa8c65cba425c.get(DataComponents.WRITABLE_BOOK_CONTENT);
      return local2_3_mfe9aa8c65cba425c != null ? local2_3_mfe9aa8c65cba425c.pages().size() : 0;
   }

   @Override
   public AbstractContainerMenu createMenu(int arg0_m0ebe993ee37aabfd, Inventory arg1_m0ebe993ee37aabfd, Player arg2_m0ebe993ee37aabfd) {
      return new LecternMenu(arg0_m0ebe993ee37aabfd, this.bookAccess, this.dataAccess);
   }

   void onBookItemRemove() {
      this.page = 0;
      this.pageCount = 0;
      LecternBlock.resetBookState(null, this.getLevel(), this.getBlockPos(), this.getBlockState(), false);
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m29c6a23229b3bc44, HolderLookup.Provider arg1_m29c6a23229b3bc44) {
      super.saveAdditional(arg0_m29c6a23229b3bc44, arg1_m29c6a23229b3bc44);
      if (!this.getBook().isEmpty()) {
         arg0_m29c6a23229b3bc44.put("Book", this.getBook().save(arg1_m29c6a23229b3bc44));
         arg0_m29c6a23229b3bc44.putInt("Page", this.page);
      }
   }

   @Override
   public void clearContent() {
      this.setBook(ItemStack.EMPTY);
   }

   public int getPage() {
      return this.page;
   }

   private ItemStack resolveBook(ItemStack arg0_mb3393526c4e61457, @Nullable Player arg1_mb3393526c4e61457) {
      if (this.level instanceof ServerLevel local3_1_mb3393526c4e61457) {
         WrittenBookItem.resolveBookComponents(
            arg0_mb3393526c4e61457, this.createCommandSourceStack(arg1_mb3393526c4e61457, local3_1_mb3393526c4e61457), arg1_mb3393526c4e61457
         );
      }

      return arg0_mb3393526c4e61457;
   }

   public LecternBlockEntity(BlockPos arg0_m5efdaddaf0c909d1, BlockState arg1_m5efdaddaf0c909d1) {
      super(BlockEntityType.LECTERN, arg0_m5efdaddaf0c909d1, arg1_m5efdaddaf0c909d1);
   }

   public int getRedstoneSignal() {
      float local1_3_me629f4d5ed7897ca = this.pageCount > 1 ? this.getPage() / (this.pageCount - 1.0F) : 1.0F;
      return Mth.floor(local1_3_me629f4d5ed7897ca * 14.0F) + (this.hasBook() ? 1 : 0);
   }

   private CommandSourceStack createCommandSourceStack(@Nullable Player arg0_mce4b36ad1470e02f, ServerLevel arg1_mce4b36ad1470e02f) {
      String local3_1_mce4b36ad1470e02f;
      Component local4_2_mce4b36ad1470e02f;
      if (arg0_mce4b36ad1470e02f == null) {
         local3_1_mce4b36ad1470e02f = "Lectern";
         local4_2_mce4b36ad1470e02f = Component.literal("Lectern");
      } else {
         local3_1_mce4b36ad1470e02f = arg0_mce4b36ad1470e02f.getName().getString();
         local4_2_mce4b36ad1470e02f = arg0_mce4b36ad1470e02f.getDisplayName();
      }

      Vec3 local5_6_mce4b36ad1470e02f = Vec3.atCenterOf(this.worldPosition);
      return new CommandSourceStack(
         CommandSource.NULL,
         local5_6_mce4b36ad1470e02f,
         Vec2.ZERO,
         arg1_mce4b36ad1470e02f,
         2,
         local3_1_mce4b36ad1470e02f,
         local4_2_mce4b36ad1470e02f,
         arg1_mce4b36ad1470e02f.getServer(),
         arg0_mce4b36ad1470e02f
      );
   }

   @Override
   public Component getDisplayName() {
      return Component.translatable("container.lectern");
   }

   public void setBook(ItemStack arg0_me0903a6e5a1b0968) {
      this.setBook(arg0_me0903a6e5a1b0968, null);
   }

   void setPage(int arg0_me313039638fe1d76) {
      int local2_1_me313039638fe1d76 = Mth.clamp(arg0_me313039638fe1d76, 0, this.pageCount - 1);
      if (local2_1_me313039638fe1d76 != this.page) {
         this.page = local2_1_me313039638fe1d76;
         this.setChanged();
         LecternBlock.signalPageChange(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public boolean hasBook() {
      return this.book.has(DataComponents.WRITABLE_BOOK_CONTENT) || this.book.has(DataComponents.WRITTEN_BOOK_CONTENT);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mb61dde52d8e92917, HolderLookup.Provider arg1_mb61dde52d8e92917) {
      super.loadAdditional(arg0_mb61dde52d8e92917, arg1_mb61dde52d8e92917);
      if (arg0_mb61dde52d8e92917.contains("Book", 10)) {
         this.book = this.resolveBook(ItemStack.parse(arg1_mb61dde52d8e92917, arg0_mb61dde52d8e92917.getCompound("Book")).orElse(ItemStack.EMPTY), null);
      } else {
         this.book = ItemStack.EMPTY;
      }

      this.pageCount = getPageCount(this.book);
      this.page = Mth.clamp(arg0_mb61dde52d8e92917.getInt("Page"), 0, this.pageCount - 1);
   }

   public ItemStack getBook() {
      return this.book;
   }

   public void setBook(ItemStack arg0_mf792d46411b1c7e1, @Nullable Player arg1_mf792d46411b1c7e1) {
      this.book = this.resolveBook(arg0_mf792d46411b1c7e1, arg1_mf792d46411b1c7e1);
      this.page = 0;
      this.pageCount = getPageCount(this.book);
      this.setChanged();
   }
}
