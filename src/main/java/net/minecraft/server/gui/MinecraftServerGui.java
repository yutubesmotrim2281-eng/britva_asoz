package net.minecraft.server.gui;

import com.google.common.collect.Lists;
import com.mojang.logging.LogQueues;
import com.mojang.logging.LogUtils;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import net.minecraft.server.dedicated.DedicatedServer;
import org.slf4j.Logger;
import net.minecraft.DefaultUncaughtExceptionHandler;

public class MinecraftServerGui extends JComponent {
   private static final Font MONOSPACED = new Font("Monospaced", 0, 12);
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TITLE = "Minecraft server";
   private static final String SHUTDOWN_TITLE = "Minecraft server - shutting down!";
   private final DedicatedServer server;
   private Thread logAppenderThread;
   private final Collection<Runnable> finalizers = Lists.newArrayList();
   final AtomicBoolean isClosing = new AtomicBoolean();

   public static MinecraftServerGui showFrameFor(final DedicatedServer arg0_mdc2e80d2ab01af08) {
      try {
         UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      } catch (Exception var3) {
      }

      final JFrame local1_4_mdc2e80d2ab01af08 = new JFrame("Minecraft server");
      final MinecraftServerGui local2_5_mdc2e80d2ab01af08 = new MinecraftServerGui(arg0_mdc2e80d2ab01af08);
      local1_4_mdc2e80d2ab01af08.setDefaultCloseOperation(2);
      local1_4_mdc2e80d2ab01af08.add(local2_5_mdc2e80d2ab01af08);
      local1_4_mdc2e80d2ab01af08.pack();
      local1_4_mdc2e80d2ab01af08.setLocationRelativeTo(null);
      local1_4_mdc2e80d2ab01af08.setVisible(true);
      local1_4_mdc2e80d2ab01af08.addWindowListener(new WindowAdapter() {
         @Override
         public void windowClosing(WindowEvent var1) {
            if (!local2_5_mdc2e80d2ab01af08.isClosing.getAndSet(true)) {
               local1_4_mdc2e80d2ab01af08.setTitle("Minecraft server - shutting down!");
               arg0_mdc2e80d2ab01af08.halt(true);
               local2_5_mdc2e80d2ab01af08.runFinalizers();
            }
         }
      });
      local2_5_mdc2e80d2ab01af08.addFinalizer(local1_4_mdc2e80d2ab01af08::dispose);
      local2_5_mdc2e80d2ab01af08.start();
      return local2_5_mdc2e80d2ab01af08;
   }

   public void start() {
      this.logAppenderThread.start();
   }

   public void close() {
      if (!this.isClosing.getAndSet(true)) {
         this.runFinalizers();
      }
   }

   void runFinalizers() {
      this.finalizers.forEach(Runnable::run);
   }

   public void print(JTextArea arg0_m5cf6818a30adb6d1, JScrollPane arg1_m5cf6818a30adb6d1, String arg2_m5cf6818a30adb6d1) {
      if (!SwingUtilities.isEventDispatchThread()) {
         SwingUtilities.invokeLater(() -> this.print(arg0_m5cf6818a30adb6d1, arg1_m5cf6818a30adb6d1, arg2_m5cf6818a30adb6d1));
      } else {
         Document local4_2_m5cf6818a30adb6d1 = arg0_m5cf6818a30adb6d1.getDocument();
         JScrollBar local5_3_m5cf6818a30adb6d1 = arg1_m5cf6818a30adb6d1.getVerticalScrollBar();
         boolean local6_4_m5cf6818a30adb6d1 = false;
         if (arg1_m5cf6818a30adb6d1.getViewport().getView() == arg0_m5cf6818a30adb6d1) {
            local6_4_m5cf6818a30adb6d1 = local5_3_m5cf6818a30adb6d1.getValue() + local5_3_m5cf6818a30adb6d1.getSize().getHeight() + MONOSPACED.getSize() * 4
               > local5_3_m5cf6818a30adb6d1.getMaximum();
         }

         try {
            local4_2_m5cf6818a30adb6d1.insertString(local4_2_m5cf6818a30adb6d1.getLength(), arg2_m5cf6818a30adb6d1, null);
         } catch (BadLocationException var8) {
         }

         if (local6_4_m5cf6818a30adb6d1) {
            local5_3_m5cf6818a30adb6d1.setValue(Integer.MAX_VALUE);
         }
      }
   }

   private MinecraftServerGui(DedicatedServer arg0_m92da395c69fd4da0) {
      this.server = arg0_m92da395c69fd4da0;
      this.setPreferredSize(new Dimension(854, 480));
      this.setLayout(new BorderLayout());

      try {
         this.add(this.buildChatPanel(), "Center");
         this.add(this.buildInfoPanel(), "West");
      } catch (Exception local2_4_m92da395c69fd4da0) {
         LOGGER.error("Couldn't build server GUI", local2_4_m92da395c69fd4da0);
      }
   }

   private JComponent buildInfoPanel() {
      JPanel local1_1_m0049f1eab17d7e91 = new JPanel(new BorderLayout());
      StatsComponent local2_2_m0049f1eab17d7e91 = new StatsComponent(this.server);
      this.finalizers.add(local2_2_m0049f1eab17d7e91::close);
      local1_1_m0049f1eab17d7e91.add(local2_2_m0049f1eab17d7e91, "North");
      local1_1_m0049f1eab17d7e91.add(this.buildPlayerPanel(), "Center");
      local1_1_m0049f1eab17d7e91.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
      return local1_1_m0049f1eab17d7e91;
   }

   private JComponent buildPlayerPanel() {
      JList<?> local1_1_m1ba67139ed7cd0c0 = new PlayerListComponent(this.server);
      JScrollPane local2_2_m1ba67139ed7cd0c0 = new JScrollPane(local1_1_m1ba67139ed7cd0c0, 22, 30);
      local2_2_m1ba67139ed7cd0c0.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
      return local2_2_m1ba67139ed7cd0c0;
   }

   private JComponent buildChatPanel() {
      JPanel local1_1_mc831c5682abfa909 = new JPanel(new BorderLayout());
      JTextArea local2_2_mc831c5682abfa909 = new JTextArea();
      JScrollPane local3_3_mc831c5682abfa909 = new JScrollPane(local2_2_mc831c5682abfa909, 22, 30);
      local2_2_mc831c5682abfa909.setEditable(false);
      local2_2_mc831c5682abfa909.setFont(MONOSPACED);
      JTextField local4_4_mc831c5682abfa909 = new JTextField();
      local4_4_mc831c5682abfa909.addActionListener(arg1_m0206b1c632091937 -> {
         String local3_1_m0206b1c632091937 = local4_4_mc831c5682abfa909.getText().trim();
         if (!local3_1_m0206b1c632091937.isEmpty()) {
            this.server.handleConsoleInput(local3_1_m0206b1c632091937, this.server.createCommandSourceStack());
         }

         local4_4_mc831c5682abfa909.setText("");
      });
      local2_2_mc831c5682abfa909.addFocusListener(new FocusAdapter() {
         @Override
         public void focusGained(FocusEvent var1) {
         }
      });
      local1_1_mc831c5682abfa909.add(local3_3_mc831c5682abfa909, "Center");
      local1_1_mc831c5682abfa909.add(local4_4_mc831c5682abfa909, "South");
      local1_1_mc831c5682abfa909.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
      this.logAppenderThread = new Thread(() -> {
         String local3_1_mbdc41ab951ac2dc7;
         while ((local3_1_mbdc41ab951ac2dc7 = LogQueues.getNextLogEvent("ServerGuiConsole")) != null) {
            this.print(local2_2_mc831c5682abfa909, local3_3_mc831c5682abfa909, local3_1_mbdc41ab951ac2dc7);
         }
      });
      this.logAppenderThread.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER));
      this.logAppenderThread.setDaemon(true);
      return local1_1_mc831c5682abfa909;
   }

   public void addFinalizer(Runnable arg0_mbb6aef8a225aa831) {
      this.finalizers.add(arg0_mbb6aef8a225aa831);
   }
}
