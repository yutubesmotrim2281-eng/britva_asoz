package britva.client.module.api;

import britva.client.module.impl.combat.AntiBot;
import britva.client.module.impl.combat.AutoSwap;
import britva.client.module.impl.combat.NoEntityTrace;
import britva.client.module.impl.combat.NoFriendDamage;
import britva.client.module.impl.movement.AntiAFK;
import britva.client.module.impl.movement.AutoLeave;
import britva.client.module.impl.movement.FreeCamera;
import britva.client.module.impl.movement.InvWalk;
import britva.client.module.impl.movement.NoPush;
import britva.client.module.impl.movement.Sprint;
import britva.client.module.impl.player.AucHelper;
import britva.client.module.impl.player.AutoBrewing;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.player.AutoEventLoot;
import britva.client.module.impl.player.AutoLooter;
import britva.client.module.impl.player.AutoSell;
import britva.client.module.impl.player.AutoSetup;
import britva.client.module.impl.player.AutoTpaccept;
import britva.client.module.impl.player.BaseFinder;
import britva.client.module.impl.player.ClanUpgrade;
import britva.client.module.impl.player.ElytraHelper;
import britva.client.module.impl.player.EndHelper;
import britva.client.module.impl.player.EventHelper;
import britva.client.module.impl.player.EventSearch;
import britva.client.module.impl.player.FastEXP;
import britva.client.module.impl.player.ItemCrafter;
import britva.client.module.impl.player.MineBaritone;
import britva.client.module.impl.player.NoJumpDelay;
import britva.client.module.impl.player.PotionCombiner;
import britva.client.module.impl.player.VBSucker;
import britva.client.module.impl.player.XrayBaritone;
import britva.client.module.impl.render.AbilityPreview;
import britva.client.module.impl.render.AirParticles;
import britva.client.module.impl.render.Animations;
import britva.client.module.impl.render.Arrows;
import britva.client.module.impl.render.BlockESP;
import britva.client.module.impl.render.BlockOverlay;
import britva.client.module.impl.render.Chams;
import britva.client.module.impl.render.ChinaHat;
import britva.client.module.impl.render.ClientStyle;
import britva.client.module.impl.render.CloneTrails;
import britva.client.module.impl.render.CriticalEffect;
import britva.client.module.impl.render.CustomWorld;
import britva.client.module.impl.render.EntityESP;
import britva.client.module.impl.render.FullBright;
import britva.client.module.impl.render.HUD;
import britva.client.module.impl.render.HitParticles;
import britva.client.module.impl.render.JumpCircle;
import britva.client.module.impl.render.JumpRings;
import britva.client.module.impl.render.NameTags;
import britva.client.module.impl.render.NoRender;
import britva.client.module.impl.render.PotionHighlight;
import britva.client.module.impl.render.Prediction;
import britva.client.module.impl.render.SeeInvisible;
import britva.client.module.impl.render.Shapes;
import britva.client.module.impl.render.ShulkerPreview;
import britva.client.module.impl.render.SkyShader;
import britva.client.module.impl.render.SparkTrails;
import britva.client.module.impl.render.Trails;
import britva.client.module.impl.render.WorldParticles;
import britva.client.module.impl.render.XrayBypass;
import britva.client.module.impl.utils.AutoAuth;
import britva.client.module.impl.utils.AutoCaptcha;
import britva.client.module.impl.utils.AutoClanInvest;
import britva.client.module.impl.utils.AutoReconnect;
import britva.client.module.impl.utils.BetterMinecraft;
import britva.client.module.impl.utils.Bots;
import britva.client.module.impl.utils.ClickHelper;
import britva.client.module.impl.utils.Equalizer;
import britva.client.module.impl.utils.FTHelper;
import britva.client.module.impl.utils.FreeLook;
import britva.client.module.impl.utils.InfoSpoof;
import britva.client.module.impl.utils.ItemScroller;
import britva.client.module.impl.utils.Optimization;
import britva.client.module.impl.utils.SplashHelper;
import britva.client.profile.ProfileRoleChecks;
import britva.client.util.input.KeyNames;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;

public class Modules {
   private static final Modules INSTANCE = new Modules();
   private final List<Module> modules = new ArrayList<>();
   private final FullBright fullBright = new FullBright();
   private final AutoBrewing autoBrewing = new AutoBrewing();
   private final XrayBaritone xrayBaritone = new XrayBaritone();
   private final Map<Class<?>, Object> byClass = new ConcurrentHashMap<>();
   private static final Object ABSENT = new Object();

   @Generated
   public AutoBrewing getAutoBrewing() {
      return this.autoBrewing;
   }

   @Generated
   public Map<Class<?>, Object> getByClass() {
      return this.byClass;
   }

   @Generated
   public FullBright getFullBright() {
      return this.fullBright;
   }

   public Modules() {
      this.register(new Sprint());
      this.register(new NoPush());
      this.register(new InvWalk());
      this.register(new AutoLeave());
      this.register(new FreeCamera());
      this.register(new AntiAFK());
      this.register(new AntiBot());
      this.register(new AutoCaptcha());
      this.register(new VBSucker());
      this.register(new AutoSwap());
      this.register(new NoFriendDamage());
      this.register(new NoEntityTrace());
      this.register(new CustomWorld());
      this.register(new Animations());
      this.register(new HUD());
      this.register(new BlockOverlay());
      this.register(new Trails());
      this.register(new JumpCircle());
      this.register(new Arrows());
      this.register(new BlockESP());
      this.register(new WorldParticles());
      this.register(new SparkTrails());
      this.register(new AirParticles());
      this.register(new JumpRings());
      this.register(new Chams());
      this.register(new ChinaHat());
      this.register(new PotionHighlight());
      this.register(new CriticalEffect());
      this.register(new HitParticles());
      this.register(new AbilityPreview());
      this.register(new ShulkerPreview());
      this.register(new XrayBypass());
      this.register(new SeeInvisible());
      this.register(new NameTags());
      this.register(new EntityESP());
      this.register(new Prediction());
      this.register(new Shapes());
      this.register(new NoRender());
      this.register(new SkyShader());
      this.register(this.autoBrewing);
      this.register(new AutoTpaccept());
      this.register(new FastEXP());
      this.register(new ItemCrafter());
      this.register(new PotionCombiner());
      this.register(new MineBaritone());
      this.register(new AutoEventLoot());
      this.register(new AutoLooter());
      this.register(this.xrayBaritone);
      this.register(new BaseFinder());
      this.register(new EventHelper());
      this.register(new NoJumpDelay());
      this.register(new AucHelper());
      this.register(new AutoBuy());
      this.register(new AutoSetup());
      this.register(new AutoSell());
      this.register(new EndHelper());
      this.register(new Optimization());
      this.register(new FTHelper());
      this.register(new SplashHelper());
      this.register(new Bots());
      this.register(new ClickHelper());
      this.register(new ClanUpgrade());
      this.register(new EventSearch());
      this.register(new BetterMinecraft());
      this.register(new ItemScroller());
      this.register(new AutoAuth());
      this.register(new InfoSpoof());
      this.register(new AutoClanInvest());
      this.register(new FreeLook());
      this.register(new ElytraHelper());
      this.register(new AutoReconnect());
      this.register(new Equalizer());
      this.register(new ClientStyle());
      this.register(this.fullBright);
   }

   @Generated
   public static Modules getInstance() {
      return INSTANCE;
   }

   private void register(Module module) {
      this.modules.add(module);
   }

   public void registerAdminModules() {
      if (ProfileRoleChecks.hasAdminRole()) {
         this.register(new CloneTrails());
         this.byClass.clear();
      }
   }

   @Generated
   public List<Module> getModules() {
      return this.modules;
   }

   @Generated
   public XrayBaritone getXrayBaritone() {
      return this.xrayBaritone;
   }

   public List<Module> getByCategory(Category category) {
      List<Module> categoryModules = new ArrayList<>();

      for (Module module : this.modules) {
         if (module.getCategory() == category) {
            categoryModules.add(module);
         }
      }

      return categoryModules;
   }

   public <T extends Module> T get(Class<T> moduleClass) {
      Object cachedModule = this.byClass.get(moduleClass);
      if (cachedModule == null) {
         cachedModule = ABSENT;

         for (Module module : this.modules) {
            if (moduleClass.isInstance(module)) {
               cachedModule = module;
               break;
            }
         }

         this.byClass.put(moduleClass, cachedModule);
      }

      return cachedModule == ABSENT ? null : moduleClass.cast(cachedModule);
   }

   public Map<String, Modules.ModuleInfo> getModuleStates(Category category) {
      Map<String, Modules.ModuleInfo> states = new LinkedHashMap<>();

      for (Module module : this.modules) {
         if (category == null || module.getCategory() == category) {
            states.put(
               module.getName(),
               new Modules.ModuleInfo(module.isEnabled(), KeyNames.getInstance().getDisplayName(module.getKeybind()))
            );
         }
      }

      return states;
   }

   public record ModuleInfo(boolean enabled, String bind) {
   }
}
