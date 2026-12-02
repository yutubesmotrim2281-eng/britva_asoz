package net.minecraft.client.gui.screens.packs;

import com.google.common.collect.Maps;
import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackDetector;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class PackSelectionScreen extends Screen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component AVAILABLE_TITLE = Component.translatable("pack.available.title");
   private static final Component SELECTED_TITLE = Component.translatable("pack.selected.title");
   private static final Component OPEN_PACK_FOLDER_TITLE = Component.translatable("pack.openFolder");
   private static final int LIST_WIDTH = 200;
   private static final Component DRAG_AND_DROP = Component.translatable("pack.dropInfo").withStyle(ChatFormatting.GRAY);
   private static final Component DIRECTORY_BUTTON_TOOLTIP = Component.translatable("pack.folderInfo");
   private static final int RELOAD_COOLDOWN = 20;
   private static final ResourceLocation DEFAULT_ICON = ResourceLocation.withDefaultNamespace("textures/misc/unknown_pack.png");
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final PackSelectionModel model;
   @Nullable
   private PackSelectionScreen.Watcher watcher;
   private long ticksToReload;
   private TransferableSelectionList availablePackList;
   private TransferableSelectionList selectedPackList;
   private final Path packDir;
   private Button doneButton;
   private final Map<String, ResourceLocation> packIcons = Maps.newHashMap();

   public PackSelectionScreen(
      PackRepository arg0_m5ff37c631eb3c164, Consumer<PackRepository> arg1_m5ff37c631eb3c164, Path arg2_m5ff37c631eb3c164, Component arg3_m5ff37c631eb3c164
   ) {
      super(arg3_m5ff37c631eb3c164);
      this.model = new PackSelectionModel(this::populateLists, this::getPackIcon, arg0_m5ff37c631eb3c164, arg1_m5ff37c631eb3c164);
      this.packDir = arg2_m5ff37c631eb3c164;
      this.watcher = PackSelectionScreen.Watcher.create(arg2_m5ff37c631eb3c164);
   }

   @Override
   public void tick() {
      if (this.watcher != null) {
         try {
            if (this.watcher.pollForChanges()) {
               this.ticksToReload = 20L;
            }
         } catch (IOException local1_4_mfafc7d100d67320f) {
            LOGGER.warn("Failed to poll for directory {} changes, stopping", this.packDir);
            this.closeWatcher();
         }
      }

      if (this.ticksToReload > 0L && --this.ticksToReload == 0L) {
         this.reload();
      }
   }

   public void updateFocus(TransferableSelectionList arg0_m15ff84fd420c6b10) {
      TransferableSelectionList local2_3_m15ff84fd420c6b10 = this.selectedPackList == arg0_m15ff84fd420c6b10 ? this.availablePackList : this.selectedPackList;
      this.changeFocus(ComponentPath.path(local2_3_m15ff84fd420c6b10.getFirstElement(), local2_3_m15ff84fd420c6b10, this));
   }

   protected static void copyPacks(Minecraft arg0_m7626efae962ddb20, List<Path> arg1_m7626efae962ddb20, Path arg2_m7626efae962ddb20) {
      MutableBoolean local3_1_m7626efae962ddb20 = new MutableBoolean();
      arg1_m7626efae962ddb20.forEach(arg2_m68d229516a247e44 -> {
         try (Stream<Path> local3_1_m68d229516a247e44 = Files.walk(arg2_m68d229516a247e44)) {
            local3_1_m68d229516a247e44.forEach(arg3_mcc000d2ab0961f8e -> {
               try {
                  Util.copyBetweenDirs(arg2_m68d229516a247e44.getParent(), arg2_m7626efae962ddb20, arg3_mcc000d2ab0961f8e);
               } catch (IOException local4_3_mcc000d2ab0961f8e) {
                  LOGGER.warn("Failed to copy datapack file  from {} to {}", arg3_mcc000d2ab0961f8e, arg2_m7626efae962ddb20, local4_3_mcc000d2ab0961f8e);
                  local3_1_m7626efae962ddb20.setTrue();
               }
            });
         } catch (IOException local3_10_m68d229516a247e44) {
            LOGGER.warn("Failed to copy datapack file from {} to {}", arg2_m68d229516a247e44, arg2_m7626efae962ddb20);
            local3_1_m7626efae962ddb20.setTrue();
         }
      });
      if (local3_1_m7626efae962ddb20.isTrue()) {
         SystemToast.onPackCopyFailure(arg0_m7626efae962ddb20, arg2_m7626efae962ddb20.toString());
      }
   }

   private ResourceLocation loadPackIcon(TextureManager arg0_m1bdace8eb278d5c6, Pack arg1_m1bdace8eb278d5c6) {
      try (PackResources local4_1_m1bdace8eb278d5c6 = arg1_m1bdace8eb278d5c6.open()) {
         IoSupplier<InputStream> local5_2_m1bdace8eb278d5c6 = local4_1_m1bdace8eb278d5c6.getRootResource("pack.png");
         if (local5_2_m1bdace8eb278d5c6 == null) {
            return DEFAULT_ICON;
         }

         String local6_6_m1bdace8eb278d5c6 = arg1_m1bdace8eb278d5c6.getId();
         ResourceLocation local7_7_m1bdace8eb278d5c6 = ResourceLocation.withDefaultNamespace(
            "pack/"
               + Util.sanitizeName(local6_6_m1bdace8eb278d5c6, ResourceLocation::validPathChar)
               + "/"
               + Hashing.sha1().hashUnencodedChars(local6_6_m1bdace8eb278d5c6)
               + "/icon"
         );

         try (InputStream local8_8_m1bdace8eb278d5c6 = local5_2_m1bdace8eb278d5c6.get()) {
            NativeImage local9_9_m1bdace8eb278d5c6 = NativeImage.read(local8_8_m1bdace8eb278d5c6);
            arg0_m1bdace8eb278d5c6.register(local7_7_m1bdace8eb278d5c6, new DynamicTexture(local9_9_m1bdace8eb278d5c6));
            return local7_7_m1bdace8eb278d5c6;
         }
      } catch (Exception local3_25_m1bdace8eb278d5c6) {
         LOGGER.warn("Failed to load icon from pack {}", arg1_m1bdace8eb278d5c6.getId(), local3_25_m1bdace8eb278d5c6);
         return DEFAULT_ICON;
      }
   }

   private void updateList(TransferableSelectionList arg0_md2a88189e1afe137, Stream<PackSelectionModel.Entry> arg1_md2a88189e1afe137) {
      arg0_md2a88189e1afe137.children().clear();
      TransferableSelectionList.PackEntry local3_1_md2a88189e1afe137 = arg0_md2a88189e1afe137.getSelected();
      String local4_4_md2a88189e1afe137 = local3_1_md2a88189e1afe137 == null ? "" : local3_1_md2a88189e1afe137.getPackId();
      arg0_md2a88189e1afe137.setSelected(null);
      arg1_md2a88189e1afe137.forEach(
         arg2_ma056507abb249922 -> {
            TransferableSelectionList.PackEntry local4_1_ma056507abb249922 = new TransferableSelectionList.PackEntry(
               this.minecraft, arg0_md2a88189e1afe137, arg2_ma056507abb249922
            );
            arg0_md2a88189e1afe137.children().add(local4_1_ma056507abb249922);
            if (arg2_ma056507abb249922.getId().equals(local4_4_md2a88189e1afe137)) {
               arg0_md2a88189e1afe137.setSelected(local4_1_ma056507abb249922);
            }
         }
      );
   }

   private void closeWatcher() {
      if (this.watcher != null) {
         try {
            this.watcher.close();
            this.watcher = null;
         } catch (Exception var2) {
         }
      }
   }

   @Override
   public void onFilesDrop(List<Path> arg0_m5e5b873c27900589) {
      String local2_1_m5e5b873c27900589 = extractPackNames(arg0_m5e5b873c27900589).collect(Collectors.joining(", "));
      this.minecraft
         .setScreen(
            new ConfirmScreen(
               arg1_m2a5e3063c063523f -> {
                  if (arg1_m2a5e3063c063523f) {
                     List<Path> local3_1_m2a5e3063c063523f = new ArrayList<>(arg0_m5e5b873c27900589.size());
                     Set<Path> local4_2_m2a5e3063c063523f = new HashSet<>(arg0_m5e5b873c27900589);
                     PackDetector<Path> local5_3_m2a5e3063c063523f = new PackDetector<Path>(this.minecraft.directoryValidator()) {
                        protected Path createDirectoryPack(Path var1) {
                           return var1;
                        }

                        protected Path createZipPack(Path var1) {
                           return var1;
                        }
                     };
                     List<ForbiddenSymlinkInfo> local6_4_m2a5e3063c063523f = new ArrayList<>();

                     for (Path local8_6_m2a5e3063c063523f : arg0_m5e5b873c27900589) {
                        try {
                           Path local9_7_m2a5e3063c063523f = local5_3_m2a5e3063c063523f.detectPackResources(
                              local8_6_m2a5e3063c063523f, local6_4_m2a5e3063c063523f
                           );
                           if (local9_7_m2a5e3063c063523f == null) {
                              LOGGER.warn("Path {} does not seem like pack", local8_6_m2a5e3063c063523f);
                           } else {
                              local3_1_m2a5e3063c063523f.add(local9_7_m2a5e3063c063523f);
                              local4_2_m2a5e3063c063523f.remove(local9_7_m2a5e3063c063523f);
                           }
                        } catch (IOException local9_11_m2a5e3063c063523f) {
                           LOGGER.warn("Failed to check {} for packs", local8_6_m2a5e3063c063523f, local9_11_m2a5e3063c063523f);
                        }
                     }

                     if (!local6_4_m2a5e3063c063523f.isEmpty()) {
                        this.minecraft.setScreen(NoticeWithLinkScreen.createPackSymlinkWarningScreen(() -> this.minecraft.setScreen(this)));
                        return;
                     }

                     if (!local3_1_m2a5e3063c063523f.isEmpty()) {
                        copyPacks(this.minecraft, local3_1_m2a5e3063c063523f, this.packDir);
                        this.reload();
                     }

                     if (!local4_2_m2a5e3063c063523f.isEmpty()) {
                        String local7_16_m2a5e3063c063523f = extractPackNames(local4_2_m2a5e3063c063523f).collect(Collectors.joining(", "));
                        this.minecraft
                           .setScreen(
                              new AlertScreen(
                                 () -> this.minecraft.setScreen(this),
                                 Component.translatable("pack.dropRejected.title"),
                                 Component.translatable("pack.dropRejected.message", local7_16_m2a5e3063c063523f)
                              )
                           );
                        return;
                     }
                  }

                  this.minecraft.setScreen(this);
               },
               Component.translatable("pack.dropConfirm"),
               Component.literal(local2_1_m5e5b873c27900589)
            )
         );
   }

   private static Stream<String> extractPackNames(Collection<Path> arg0_mda5b32d91a485075) {
      return arg0_mda5b32d91a485075.stream().map(Path::getFileName).map(Path::toString);
   }

   private void reload() {
      this.model.findNewPacks();
      this.populateLists();
      this.ticksToReload = 0L;
      this.packIcons.clear();
   }

   private void populateLists() {
      this.updateList(this.selectedPackList, this.model.getSelected());
      this.updateList(this.availablePackList, this.model.getUnselected());
      this.doneButton.active = !this.selectedPackList.children().isEmpty();
   }

   private ResourceLocation getPackIcon(Pack arg0_m159d3e1bdc675d8d) {
      return this.packIcons
         .computeIfAbsent(
            arg0_m159d3e1bdc675d8d.getId(), arg1_m0974a02f241c6ca0 -> this.loadPackIcon(this.minecraft.getTextureManager(), arg0_m159d3e1bdc675d8d)
         );
   }

   public void clearSelected() {
      this.selectedPackList.setSelected(null);
      this.availablePackList.setSelected(null);
   }

   @Override
   protected void init() {
      LinearLayout local1_1_m0d100d0ddc5303d2 = this.layout.addToHeader(LinearLayout.vertical().spacing(5));
      local1_1_m0d100d0ddc5303d2.defaultCellSetting().alignHorizontallyCenter();
      local1_1_m0d100d0ddc5303d2.addChild(new StringWidget(this.getTitle(), this.font));
      local1_1_m0d100d0ddc5303d2.addChild(new StringWidget(DRAG_AND_DROP, this.font));
      this.availablePackList = this.addRenderableWidget(new TransferableSelectionList(this.minecraft, this, 200, this.height - 66, AVAILABLE_TITLE));
      this.selectedPackList = this.addRenderableWidget(new TransferableSelectionList(this.minecraft, this, 200, this.height - 66, SELECTED_TITLE));
      LinearLayout local2_2_m0d100d0ddc5303d2 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      local2_2_m0d100d0ddc5303d2.addChild(
         Button.builder(OPEN_PACK_FOLDER_TITLE, arg0_md235ddf82bdf730e -> Util.getPlatform().openPath(this.packDir))
            .tooltip(Tooltip.create(DIRECTORY_BUTTON_TOOLTIP))
            .build()
      );
      this.doneButton = local2_2_m0d100d0ddc5303d2.addChild(Button.builder(CommonComponents.GUI_DONE, arg0_m3565d81908c7a0ea -> this.onClose()).build());
      this.reload();
      this.layout.visitWidgets(arg0_m81bc481f602ed3f9 -> {
         AbstractWidget local2_1_m81bc481f602ed3f9 = this.addRenderableWidget(arg0_m81bc481f602ed3f9);
      });
      this.repositionElements();
   }

   @Override
   public void onClose() {
      this.model.commit();
      this.closeWatcher();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      this.availablePackList.updateSize(200, this.layout);
      this.availablePackList.setX(this.width / 2 - 15 - 200);
      this.selectedPackList.updateSize(200, this.layout);
      this.selectedPackList.setX(this.width / 2 + 15);
   }

   @OnlyIn(Dist.CLIENT)
   static class Watcher implements AutoCloseable {
      private final WatchService watcher;
      private final Path packPath;

      public Watcher(Path arg0_mdd57c3b33857944f) throws IOException {
         this.packPath = arg0_mdd57c3b33857944f;
         this.watcher = arg0_mdd57c3b33857944f.getFileSystem().newWatchService();

         try {
            this.watchDir(arg0_mdd57c3b33857944f);

            try (DirectoryStream<Path> local2_2_mdd57c3b33857944f = Files.newDirectoryStream(arg0_mdd57c3b33857944f)) {
               for (Path local4_4_mdd57c3b33857944f : local2_2_mdd57c3b33857944f) {
                  if (Files.isDirectory(local4_4_mdd57c3b33857944f, LinkOption.NOFOLLOW_LINKS)) {
                     this.watchDir(local4_4_mdd57c3b33857944f);
                  }
               }
            }
         } catch (Exception local2_14_mdd57c3b33857944f) {
            this.watcher.close();
            throw local2_14_mdd57c3b33857944f;
         }
      }

      @Override
      public void close() throws IOException {
         this.watcher.close();
      }

      @Nullable
      public static PackSelectionScreen.Watcher create(Path arg0_mb02ad207b4488d5d) {
         try {
            return new PackSelectionScreen.Watcher(arg0_mb02ad207b4488d5d);
         } catch (IOException local1_3_mb02ad207b4488d5d) {
            PackSelectionScreen.LOGGER.warn("Failed to initialize pack directory {} monitoring", arg0_mb02ad207b4488d5d, local1_3_mb02ad207b4488d5d);
            return null;
         }
      }

      private void watchDir(Path arg0_m1f382e07b7e326d8) throws IOException {
         arg0_m1f382e07b7e326d8.register(
            this.watcher, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY
         );
      }

      public boolean pollForChanges() throws IOException {
         boolean local1_1_m52e3d2fbc20a3370 = false;

         WatchKey local2_2_m52e3d2fbc20a3370;
         while ((local2_2_m52e3d2fbc20a3370 = this.watcher.poll()) != null) {
            for (WatchEvent<?> local4_4_m52e3d2fbc20a3370 : local2_2_m52e3d2fbc20a3370.pollEvents()) {
               local1_1_m52e3d2fbc20a3370 = true;
               if (local2_2_m52e3d2fbc20a3370.watchable() == this.packPath && local4_4_m52e3d2fbc20a3370.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                  Path local5_5_m52e3d2fbc20a3370 = this.packPath.resolve((Path)local4_4_m52e3d2fbc20a3370.context());
                  if (Files.isDirectory(local5_5_m52e3d2fbc20a3370, LinkOption.NOFOLLOW_LINKS)) {
                     this.watchDir(local5_5_m52e3d2fbc20a3370);
                  }
               }
            }

            local2_2_m52e3d2fbc20a3370.reset();
         }

         return local1_1_m52e3d2fbc20a3370;
      }
   }
}
