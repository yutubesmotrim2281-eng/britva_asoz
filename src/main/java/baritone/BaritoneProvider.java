package baritone;

import baritone.api.IBaritone;
import baritone.api.IBaritoneProvider;
import baritone.api.cache.IWorldScanner;
import baritone.api.command.ICommandSystem;
import baritone.api.schematic.ISchematicSystem;
import baritone.cache.FasterWorldScanner;
import baritone.command.CommandSystem;
import baritone.command.ExampleBaritoneControl;
import baritone.utils.player.BaritonePlayerContext;
import baritone.utils.schematic.SchematicSystem;
import britva.client.bot.BotSession;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;

public final class BaritoneProvider implements IBaritoneProvider {
   private final List<IBaritone> all = new CopyOnWriteArrayList<>();
   private final List<IBaritone> allView = Collections.unmodifiableList(this.all);

   @Override
   public IBaritone getPrimaryBaritone() {
      return this.all.get(0);
   }

   public void bindPrimary(BotSession arg0_m0246fbfafbb1cd8c) {
      IBaritone local2_1_m0246fbfafbb1cd8c = this.getPrimaryBaritone();
      ((BaritonePlayerContext)local2_1_m0246fbfafbb1cd8c.getPlayerContext()).britvaBindSession(arg0_m0246fbfafbb1cd8c);
   }

   @Override
   public ICommandSystem getCommandSystem() {
      return CommandSystem.INSTANCE;
   }

   @Override
   public List<IBaritone> getAllBaritones() {
      return this.allView;
   }

   public BaritoneProvider() {
      Baritone local1_1_m3b31674128eae850 = (Baritone)this.createBaritone(Minecraft.getInstance());
      local1_1_m3b31674128eae850.registerBehavior(ExampleBaritoneControl::new);
   }

   @Override
   public IWorldScanner getWorldScanner() {
      return FasterWorldScanner.INSTANCE;
   }

   @Override
   public ISchematicSystem getSchematicSystem() {
      return SchematicSystem.INSTANCE;
   }

   public synchronized IBaritone createForSession(BotSession arg0_m557f9c81e170ae8d) {
      Baritone local2_1_m557f9c81e170ae8d = new Baritone(Minecraft.getInstance());
      ((BaritonePlayerContext)local2_1_m557f9c81e170ae8d.getPlayerContext()).britvaBindSession(arg0_m557f9c81e170ae8d);
      local2_1_m557f9c81e170ae8d.registerBehavior(ExampleBaritoneControl::new);
      this.all.add(local2_1_m557f9c81e170ae8d);
      return local2_1_m557f9c81e170ae8d;
   }

   @Override
   public synchronized IBaritone createBaritone(Minecraft arg0_m05cdedd59bc4c6db) {
      IBaritone local2_1_m05cdedd59bc4c6db = this.getBaritoneForMinecraft(arg0_m05cdedd59bc4c6db);
      if (local2_1_m05cdedd59bc4c6db == null) {
         this.all.add(local2_1_m05cdedd59bc4c6db = new Baritone(arg0_m05cdedd59bc4c6db));
      }

      return local2_1_m05cdedd59bc4c6db;
   }

   @Override
   public synchronized boolean destroyBaritone(IBaritone arg0_mf9f5b155008aba5e) {
      return arg0_mf9f5b155008aba5e != this.getPrimaryBaritone() && this.all.remove(arg0_mf9f5b155008aba5e);
   }
}
