package net.minecraft.server.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.Timer;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.TimeUtil;

public class StatsComponent extends JComponent {
   private static final DecimalFormat DECIMAL_FORMAT = Util.make(
      new DecimalFormat("########0.000"),
      arg0_mc9b77d70db4d9e7f -> arg0_mc9b77d70db4d9e7f.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT))
   );
   private final int[] values = new int[256];
   private int vp;
   private final String[] msgs = new String[11];
   private final MinecraftServer server;
   private final Timer timer;

   public void close() {
      this.timer.stop();
   }

   @Override
   public void paint(Graphics arg0_m13e5b9a126c2269b) {
      arg0_m13e5b9a126c2269b.setColor(new Color(16777215));
      arg0_m13e5b9a126c2269b.fillRect(0, 0, 456, 246);

      for (int local2_1_m13e5b9a126c2269b = 0; local2_1_m13e5b9a126c2269b < 256; local2_1_m13e5b9a126c2269b++) {
         int local3_2_m13e5b9a126c2269b = this.values[local2_1_m13e5b9a126c2269b + this.vp & 0xFF];
         arg0_m13e5b9a126c2269b.setColor(new Color(local3_2_m13e5b9a126c2269b + 28 << 16));
         arg0_m13e5b9a126c2269b.fillRect(local2_1_m13e5b9a126c2269b, 100 - local3_2_m13e5b9a126c2269b, 1, local3_2_m13e5b9a126c2269b);
      }

      arg0_m13e5b9a126c2269b.setColor(Color.BLACK);

      for (int local2_5_m13e5b9a126c2269b = 0; local2_5_m13e5b9a126c2269b < this.msgs.length; local2_5_m13e5b9a126c2269b++) {
         String local3_6_m13e5b9a126c2269b = this.msgs[local2_5_m13e5b9a126c2269b];
         if (local3_6_m13e5b9a126c2269b != null) {
            arg0_m13e5b9a126c2269b.drawString(local3_6_m13e5b9a126c2269b, 32, 116 + local2_5_m13e5b9a126c2269b * 16);
         }
      }
   }

   private void tick() {
      long local1_1_m08600ffe8d91fe2a = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
      this.msgs[0] = "Memory use: "
         + local1_1_m08600ffe8d91fe2a / 1024L / 1024L
         + " mb ("
         + Runtime.getRuntime().freeMemory() * 100L / Runtime.getRuntime().maxMemory()
         + "% free)";
      this.msgs[1] = "Avg tick: " + DECIMAL_FORMAT.format((double)this.server.getAverageTickTimeNanos() / TimeUtil.NANOSECONDS_PER_MILLISECOND) + " ms";
      this.values[this.vp++ & 0xFF] = (int)(local1_1_m08600ffe8d91fe2a * 100L / Runtime.getRuntime().maxMemory());
      this.repaint();
   }

   public StatsComponent(MinecraftServer arg0_mb96f172a6e91e31b) {
      this.server = arg0_mb96f172a6e91e31b;
      this.setPreferredSize(new Dimension(456, 246));
      this.setMinimumSize(new Dimension(456, 246));
      this.setMaximumSize(new Dimension(456, 246));
      this.timer = new Timer(500, arg0_m44810ab138950b84 -> this.tick());
      this.timer.start();
      this.setBackground(Color.BLACK);
   }
}
