package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RealmsScreen extends Screen {
   protected static final int TITLE_HEIGHT = 17;
   protected static final int EXPIRATION_NOTIFICATION_DAYS = 7;
   protected static final long SIZE_LIMIT = 5368709120L;
   protected static final int COLOR_DARK_GRAY = 5000268;
   protected static final int COLOR_MEDIUM_GRAY = 7105644;
   protected static final int COLOR_GREEN = 8388479;
   protected static final int COLOR_LINK = 3368635;
   protected static final int COLOR_LINK_HOVER = 7107012;
   protected static final int SKIN_FACE_SIZE = 32;
   protected static final int HARDCORE_HEART_SIZE = 8;
   private final List<RealmsLabel> labels = Lists.newArrayList();

   protected RealmsLabel addLabel(RealmsLabel arg0_mcd3f9a9eeb1921c3) {
      this.labels.add(arg0_mcd3f9a9eeb1921c3);
      return this.addRenderableOnly(arg0_mcd3f9a9eeb1921c3);
   }

   public Component createLabelNarration() {
      return CommonComponents.joinLines(this.labels.stream().map(RealmsLabel::getText).collect(Collectors.toList()));
   }

   protected static int row(int arg0_md0d110f1cb9b82f5) {
      return 40 + arg0_md0d110f1cb9b82f5 * 13;
   }

   public RealmsScreen(Component arg0_m353017639a259505) {
      super(arg0_m353017639a259505);
   }
}
