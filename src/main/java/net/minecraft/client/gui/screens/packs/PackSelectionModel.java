package net.minecraft.client.gui.screens.packs;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PackSelectionModel {
   private final PackRepository repository;
   final List<Pack> selected;
   final List<Pack> unselected;
   final Function<Pack, ResourceLocation> iconGetter;
   final Runnable onListChanged;
   private final Consumer<PackRepository> output;

   public void commit() {
      this.updateRepoSelectedList();
      this.output.accept(this.repository);
   }

   void updateRepoSelectedList() {
      this.repository.setSelected(Lists.reverse(this.selected).stream().map(Pack::getId).collect(ImmutableList.toImmutableList()));
   }

   public PackSelectionModel(Runnable var1, Function<Pack, ResourceLocation> var2, PackRepository var3, Consumer<PackRepository> var4) {
      this.onListChanged = var1;
      this.iconGetter = var2;
      this.repository = var3;
      this.selected = Lists.newArrayList(var3.getSelectedPacks());
      Collections.reverse(this.selected);
      this.unselected = Lists.newArrayList(var3.getAvailablePacks());
      this.unselected.removeAll(this.selected);
      this.output = var4;
   }

   public Stream<PackSelectionModel.Entry> getSelected() {
      return this.selected.stream().map(var1 -> new PackSelectionModel.SelectedPackEntry(var1));
   }

   public void findNewPacks() {
      this.repository.reload();
      this.selected.retainAll(this.repository.getAvailablePacks());
      this.unselected.clear();
      this.unselected.addAll(this.repository.getAvailablePacks());
      this.unselected.removeAll(this.selected);
   }

   public Stream<PackSelectionModel.Entry> getUnselected() {
      return this.unselected.stream().map(var1 -> new PackSelectionModel.UnselectedPackEntry(var1));
   }

   @OnlyIn(Dist.CLIENT)
   public interface Entry {
      default boolean canSelect() {
         return !this.isSelected();
      }

      boolean isRequired();

      Component getDescription();

      ResourceLocation getIconTexture();

      void moveUp();

      PackCompatibility getCompatibility();

      default Component getExtendedDescription() {
         return this.getPackSource().decorate(this.getDescription());
      }

      boolean isSelected();

      boolean canMoveUp();

      void unselect();

      boolean canMoveDown();

      PackSource getPackSource();

      Component getTitle();

      boolean isFixedPosition();

      default boolean canUnselect() {
         return this.isSelected() && !this.isRequired();
      }

      void moveDown();

      void select();

      String getId();
   }

   @OnlyIn(Dist.CLIENT)
   abstract class EntryBase implements PackSelectionModel.Entry {
      private final Pack pack;

      @Override
      public boolean isRequired() {
         return this.pack.isRequired();
      }

      protected void move(int arg0_mfc63a215e7d3a855) {
         List<Pack> local2_1_mfc63a215e7d3a855 = this.getSelfList();
         int local3_2_mfc63a215e7d3a855 = local2_1_mfc63a215e7d3a855.indexOf(this.pack);
         local2_1_mfc63a215e7d3a855.remove(local3_2_mfc63a215e7d3a855);
         local2_1_mfc63a215e7d3a855.add(local3_2_mfc63a215e7d3a855 + arg0_mfc63a215e7d3a855, this.pack);
         PackSelectionModel.this.onListChanged.run();
      }

      @Override
      public boolean canMoveUp() {
         List<Pack> local1_1_me7db9275ed78cbec = this.getSelfList();
         int local2_2_me7db9275ed78cbec = local1_1_me7db9275ed78cbec.indexOf(this.pack);
         return local2_2_me7db9275ed78cbec > 0 && !local1_1_me7db9275ed78cbec.get(local2_2_me7db9275ed78cbec - 1).isFixedPosition();
      }

      @Override
      public void moveUp() {
         this.move(-1);
      }

      public EntryBase(Pack arg1_me1cb8bdc2980bc65) {
         this.pack = arg1_me1cb8bdc2980bc65;
      }

      @Override
      public void moveDown() {
         this.move(1);
      }

      protected abstract List<Pack> getSelfList();

      protected void toggleSelection() {
         this.getSelfList().remove(this.pack);
         this.pack.getDefaultPosition().insert(this.getOtherList(), this.pack, Pack::selectionConfig, true);
         PackSelectionModel.this.onListChanged.run();
         PackSelectionModel.this.updateRepoSelectedList();
         this.updateHighContrastOptionInstance();
      }

      @Override
      public boolean canMoveDown() {
         List<Pack> local1_1_m85f0966343861327 = this.getSelfList();
         int local2_2_m85f0966343861327 = local1_1_m85f0966343861327.indexOf(this.pack);
         return local2_2_m85f0966343861327 >= 0
            && local2_2_m85f0966343861327 < local1_1_m85f0966343861327.size() - 1
            && !local1_1_m85f0966343861327.get(local2_2_m85f0966343861327 + 1).isFixedPosition();
      }

      @Override
      public PackCompatibility getCompatibility() {
         return this.pack.getCompatibility();
      }

      protected abstract List<Pack> getOtherList();

      private void updateHighContrastOptionInstance() {
         if (this.pack.getId().equals("high_contrast")) {
            OptionInstance<Boolean> local1_1_m21be2dde463b5d3d = Minecraft.getInstance().options.highContrast();
            local1_1_m21be2dde463b5d3d.set(!local1_1_m21be2dde463b5d3d.get());
         }
      }

      @Override
      public Component getTitle() {
         return this.pack.getTitle();
      }

      @Override
      public ResourceLocation getIconTexture() {
         return PackSelectionModel.this.iconGetter.apply(this.pack);
      }

      @Override
      public PackSource getPackSource() {
         return this.pack.getPackSource();
      }

      @Override
      public String getId() {
         return this.pack.getId();
      }

      @Override
      public boolean isFixedPosition() {
         return this.pack.isFixedPosition();
      }

      @Override
      public Component getDescription() {
         return this.pack.getDescription();
      }
   }

   @OnlyIn(Dist.CLIENT)
   class SelectedPackEntry extends PackSelectionModel.EntryBase {
      @Override
      public void select() {
      }

      @Override
      protected List<Pack> getSelfList() {
         return PackSelectionModel.this.selected;
      }

      @Override
      public boolean isSelected() {
         return true;
      }

      public SelectedPackEntry(Pack var2) {
         super(var2);
      }

      @Override
      public void unselect() {
         this.toggleSelection();
      }

      @Override
      protected List<Pack> getOtherList() {
         return PackSelectionModel.this.unselected;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class UnselectedPackEntry extends PackSelectionModel.EntryBase {
      @Override
      public boolean isSelected() {
         return false;
      }

      @Override
      protected List<Pack> getSelfList() {
         return PackSelectionModel.this.unselected;
      }

      @Override
      public void unselect() {
      }

      @Override
      protected List<Pack> getOtherList() {
         return PackSelectionModel.this.selected;
      }

      public UnselectedPackEntry(Pack var2) {
         super(var2);
      }

      @Override
      public void select() {
         this.toggleSelection();
      }
   }
}
