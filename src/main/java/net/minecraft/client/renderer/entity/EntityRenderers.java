package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.client.model.SquidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class EntityRenderers {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<EntityType<?>, EntityRendererProvider<?>> PROVIDERS = new Object2ObjectOpenHashMap<>();
   private static final Map<PlayerSkin.Model, EntityRendererProvider<AbstractClientPlayer>> PLAYER_PROVIDERS = Map.of(
      PlayerSkin.Model.WIDE,
      arg0_m9669987d2c6c3d24 -> new PlayerRenderer(arg0_m9669987d2c6c3d24, false),
      PlayerSkin.Model.SLIM,
      arg0_m976e864597f8d0ae -> new PlayerRenderer(arg0_m976e864597f8d0ae, true)
   );

   private static <T extends Entity> void register(EntityType<? extends T> arg0_mdb3f6ffd60c2087c, EntityRendererProvider<T> arg1_mdb3f6ffd60c2087c) {
      PROVIDERS.put(arg0_mdb3f6ffd60c2087c, arg1_mdb3f6ffd60c2087c);
   }

   public static Map<EntityType<?>, EntityRenderer<?, ?>> createEntityRenderers(EntityRendererProvider.Context arg0_md6cff79f530e420b) {
      Builder<EntityType<?>, EntityRenderer<?, ?>> local1_1_md6cff79f530e420b = ImmutableMap.builder();
      PROVIDERS.forEach(
         (arg2_m91334a22430ed60d, arg3_m91334a22430ed60d) -> {
            try {
               local1_1_md6cff79f530e420b.put((EntityType<?>)arg2_m91334a22430ed60d, arg3_m91334a22430ed60d.create(arg0_md6cff79f530e420b));
            } catch (Exception local4_3_m91334a22430ed60d) {
               throw new IllegalArgumentException(
                  "Failed to create model for " + BuiltInRegistries.ENTITY_TYPE.getKey((EntityType<?>)arg2_m91334a22430ed60d), local4_3_m91334a22430ed60d
               );
            }
         }
      );
      return local1_1_md6cff79f530e420b.build();
   }

   public static Map<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> createPlayerRenderers(EntityRendererProvider.Context arg0_me2362a01a9e001c3) {
      Builder<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> local1_1_me2362a01a9e001c3 = ImmutableMap.builder();
      PLAYER_PROVIDERS.forEach((arg2_medc5b9c35039591c, arg3_medc5b9c35039591c) -> {
         try {
            local1_1_me2362a01a9e001c3.put(arg2_medc5b9c35039591c, arg3_medc5b9c35039591c.create(arg0_me2362a01a9e001c3));
         } catch (Exception local4_3_medc5b9c35039591c) {
            throw new IllegalArgumentException("Failed to create player model for " + arg2_medc5b9c35039591c, local4_3_medc5b9c35039591c);
         }
      });
      return local1_1_me2362a01a9e001c3.build();
   }

   public static boolean validateRegistrations() {
      boolean local0_0_me8f946bde82b6692 = true;

      for (EntityType<?> local2_2_me8f946bde82b6692 : BuiltInRegistries.ENTITY_TYPE) {
         if (local2_2_me8f946bde82b6692 != EntityType.PLAYER && !PROVIDERS.containsKey(local2_2_me8f946bde82b6692)) {
            LOGGER.warn("No renderer registered for {}", BuiltInRegistries.ENTITY_TYPE.getKey(local2_2_me8f946bde82b6692));
            local0_0_me8f946bde82b6692 = false;
         }
      }

      return !local0_0_me8f946bde82b6692;
   }

   static {
      register(EntityType.ALLAY, AllayRenderer::new);
      register(EntityType.AREA_EFFECT_CLOUD, NoopRenderer::new);
      register(EntityType.ARMADILLO, ArmadilloRenderer::new);
      register(EntityType.ARMOR_STAND, ArmorStandRenderer::new);
      register(EntityType.ARROW, TippableArrowRenderer::new);
      register(EntityType.AXOLOTL, AxolotlRenderer::new);
      register(EntityType.BAT, BatRenderer::new);
      register(EntityType.BEE, BeeRenderer::new);
      register(EntityType.BLAZE, BlazeRenderer::new);
      register(EntityType.BLOCK_DISPLAY, DisplayRenderer.BlockDisplayRenderer::new);
      register(EntityType.OAK_BOAT, arg0_mb9d3244bfb2267d6 -> new BoatRenderer(arg0_mb9d3244bfb2267d6, ModelLayers.OAK_BOAT));
      register(EntityType.SPRUCE_BOAT, arg0_mba7aca6d6e11af13 -> new BoatRenderer(arg0_mba7aca6d6e11af13, ModelLayers.SPRUCE_BOAT));
      register(EntityType.BIRCH_BOAT, arg0_m0f15d260ae762bf4 -> new BoatRenderer(arg0_m0f15d260ae762bf4, ModelLayers.BIRCH_BOAT));
      register(EntityType.JUNGLE_BOAT, arg0_md4376bd931492fd4 -> new BoatRenderer(arg0_md4376bd931492fd4, ModelLayers.JUNGLE_BOAT));
      register(EntityType.ACACIA_BOAT, arg0_m5916ebf218b5650f -> new BoatRenderer(arg0_m5916ebf218b5650f, ModelLayers.ACACIA_BOAT));
      register(EntityType.CHERRY_BOAT, arg0_md7a040e68ac28f1e -> new BoatRenderer(arg0_md7a040e68ac28f1e, ModelLayers.CHERRY_BOAT));
      register(EntityType.DARK_OAK_BOAT, arg0_m7b4fbe2c2be72a53 -> new BoatRenderer(arg0_m7b4fbe2c2be72a53, ModelLayers.DARK_OAK_BOAT));
      register(EntityType.PALE_OAK_BOAT, arg0_m2e534436ee04817b -> new BoatRenderer(arg0_m2e534436ee04817b, ModelLayers.PALE_OAK_BOAT));
      register(EntityType.MANGROVE_BOAT, arg0_mfb3440269e753fb9 -> new BoatRenderer(arg0_mfb3440269e753fb9, ModelLayers.MANGROVE_BOAT));
      register(EntityType.BAMBOO_RAFT, arg0_m5f6920029329bd2c -> new RaftRenderer(arg0_m5f6920029329bd2c, ModelLayers.BAMBOO_RAFT));
      register(EntityType.BOGGED, BoggedRenderer::new);
      register(EntityType.BREEZE, BreezeRenderer::new);
      register(EntityType.BREEZE_WIND_CHARGE, WindChargeRenderer::new);
      register(EntityType.CAT, CatRenderer::new);
      register(EntityType.CAMEL, CamelRenderer::new);
      register(EntityType.CAVE_SPIDER, CaveSpiderRenderer::new);
      register(EntityType.OAK_CHEST_BOAT, arg0_m7f8817a642dc6e78 -> new BoatRenderer(arg0_m7f8817a642dc6e78, ModelLayers.OAK_CHEST_BOAT));
      register(EntityType.SPRUCE_CHEST_BOAT, arg0_m77978d9a05b8ea1e -> new BoatRenderer(arg0_m77978d9a05b8ea1e, ModelLayers.SPRUCE_CHEST_BOAT));
      register(EntityType.BIRCH_CHEST_BOAT, arg0_m04b97cd975f46d38 -> new BoatRenderer(arg0_m04b97cd975f46d38, ModelLayers.BIRCH_CHEST_BOAT));
      register(EntityType.JUNGLE_CHEST_BOAT, arg0_m313515c276ebb9a9 -> new BoatRenderer(arg0_m313515c276ebb9a9, ModelLayers.JUNGLE_CHEST_BOAT));
      register(EntityType.ACACIA_CHEST_BOAT, arg0_maa6bbff09eeae729 -> new BoatRenderer(arg0_maa6bbff09eeae729, ModelLayers.ACACIA_CHEST_BOAT));
      register(EntityType.CHERRY_CHEST_BOAT, arg0_m9cbc3e491aef8743 -> new BoatRenderer(arg0_m9cbc3e491aef8743, ModelLayers.CHERRY_CHEST_BOAT));
      register(EntityType.DARK_OAK_CHEST_BOAT, arg0_m918e27a7ac22493f -> new BoatRenderer(arg0_m918e27a7ac22493f, ModelLayers.DARK_OAK_CHEST_BOAT));
      register(EntityType.PALE_OAK_CHEST_BOAT, arg0_m3d83367aa8950868 -> new BoatRenderer(arg0_m3d83367aa8950868, ModelLayers.PALE_OAK_CHEST_BOAT));
      register(EntityType.MANGROVE_CHEST_BOAT, arg0_m229a00e77933d030 -> new BoatRenderer(arg0_m229a00e77933d030, ModelLayers.MANGROVE_CHEST_BOAT));
      register(EntityType.BAMBOO_CHEST_RAFT, arg0_mb4948a93de295771 -> new RaftRenderer(arg0_mb4948a93de295771, ModelLayers.BAMBOO_CHEST_RAFT));
      register(EntityType.CHEST_MINECART, arg0_mf2a022e38b1fdc32 -> new MinecartRenderer(arg0_mf2a022e38b1fdc32, ModelLayers.CHEST_MINECART));
      register(EntityType.CHICKEN, ChickenRenderer::new);
      register(EntityType.COD, CodRenderer::new);
      register(EntityType.COMMAND_BLOCK_MINECART, arg0_m5dcd8ce6274e1af4 -> new MinecartRenderer(arg0_m5dcd8ce6274e1af4, ModelLayers.COMMAND_BLOCK_MINECART));
      register(EntityType.COW, CowRenderer::new);
      register(EntityType.CREAKING, CreakingRenderer::new);
      register(EntityType.CREEPER, CreeperRenderer::new);
      register(EntityType.DOLPHIN, DolphinRenderer::new);
      register(EntityType.DONKEY, arg0_mc92ec9bb036e1f0c -> new DonkeyRenderer<>(arg0_mc92ec9bb036e1f0c, ModelLayers.DONKEY, ModelLayers.DONKEY_BABY, false));
      register(EntityType.DRAGON_FIREBALL, DragonFireballRenderer::new);
      register(EntityType.DROWNED, DrownedRenderer::new);
      register(EntityType.EGG, ThrownItemRenderer::new);
      register(EntityType.ELDER_GUARDIAN, ElderGuardianRenderer::new);
      register(EntityType.ENDERMAN, EndermanRenderer::new);
      register(EntityType.ENDERMITE, EndermiteRenderer::new);
      register(EntityType.ENDER_DRAGON, EnderDragonRenderer::new);
      register(EntityType.ENDER_PEARL, ThrownItemRenderer::new);
      register(EntityType.END_CRYSTAL, EndCrystalRenderer::new);
      register(EntityType.EVOKER, EvokerRenderer::new);
      register(EntityType.EVOKER_FANGS, EvokerFangsRenderer::new);
      register(EntityType.EXPERIENCE_BOTTLE, ThrownItemRenderer::new);
      register(EntityType.EXPERIENCE_ORB, ExperienceOrbRenderer::new);
      register(EntityType.EYE_OF_ENDER, arg0_me7afcc4f0b04e22f -> new ThrownItemRenderer<>(arg0_me7afcc4f0b04e22f, 1.0F, true));
      register(EntityType.FALLING_BLOCK, FallingBlockRenderer::new);
      register(EntityType.FIREBALL, arg0_m74b138a66e1d5555 -> new ThrownItemRenderer<>(arg0_m74b138a66e1d5555, 3.0F, true));
      register(EntityType.FIREWORK_ROCKET, FireworkEntityRenderer::new);
      register(EntityType.FISHING_BOBBER, FishingHookRenderer::new);
      register(EntityType.FOX, FoxRenderer::new);
      register(EntityType.FROG, FrogRenderer::new);
      register(EntityType.FURNACE_MINECART, arg0_m841a841a67cbbb4f -> new MinecartRenderer(arg0_m841a841a67cbbb4f, ModelLayers.FURNACE_MINECART));
      register(EntityType.GHAST, GhastRenderer::new);
      register(EntityType.GIANT, arg0_mf57f86f3be1e14fd -> new GiantMobRenderer(arg0_mf57f86f3be1e14fd, 6.0F));
      register(EntityType.GLOW_ITEM_FRAME, ItemFrameRenderer::new);
      register(
         EntityType.GLOW_SQUID,
         arg0_mc01e164d66d72387 -> new GlowSquidRenderer(
            arg0_mc01e164d66d72387,
            new SquidModel(arg0_mc01e164d66d72387.bakeLayer(ModelLayers.GLOW_SQUID)),
            new SquidModel(arg0_mc01e164d66d72387.bakeLayer(ModelLayers.GLOW_SQUID_BABY))
         )
      );
      register(EntityType.GOAT, GoatRenderer::new);
      register(EntityType.GUARDIAN, GuardianRenderer::new);
      register(EntityType.HOGLIN, HoglinRenderer::new);
      register(EntityType.HOPPER_MINECART, arg0_m248f8ce5c923eef1 -> new MinecartRenderer(arg0_m248f8ce5c923eef1, ModelLayers.HOPPER_MINECART));
      register(EntityType.HORSE, HorseRenderer::new);
      register(EntityType.HUSK, HuskRenderer::new);
      register(EntityType.ILLUSIONER, IllusionerRenderer::new);
      register(EntityType.INTERACTION, NoopRenderer::new);
      register(EntityType.IRON_GOLEM, IronGolemRenderer::new);
      register(EntityType.ITEM, ItemEntityRenderer::new);
      register(EntityType.ITEM_DISPLAY, DisplayRenderer.ItemDisplayRenderer::new);
      register(EntityType.ITEM_FRAME, ItemFrameRenderer::new);
      register(EntityType.OMINOUS_ITEM_SPAWNER, OminousItemSpawnerRenderer::new);
      register(EntityType.LEASH_KNOT, LeashKnotRenderer::new);
      register(EntityType.LIGHTNING_BOLT, LightningBoltRenderer::new);
      register(EntityType.LLAMA, arg0_m359613ec64786293 -> new LlamaRenderer(arg0_m359613ec64786293, ModelLayers.LLAMA, ModelLayers.LLAMA_BABY));
      register(EntityType.LLAMA_SPIT, LlamaSpitRenderer::new);
      register(EntityType.MAGMA_CUBE, MagmaCubeRenderer::new);
      register(EntityType.MARKER, NoopRenderer::new);
      register(EntityType.MINECART, arg0_m4a9f75f13e16aba5 -> new MinecartRenderer(arg0_m4a9f75f13e16aba5, ModelLayers.MINECART));
      register(EntityType.MOOSHROOM, MushroomCowRenderer::new);
      register(EntityType.MULE, arg0_m55b8dd3255897f22 -> new DonkeyRenderer<>(arg0_m55b8dd3255897f22, ModelLayers.MULE, ModelLayers.MULE_BABY, true));
      register(EntityType.OCELOT, OcelotRenderer::new);
      register(EntityType.PAINTING, PaintingRenderer::new);
      register(EntityType.PANDA, PandaRenderer::new);
      register(EntityType.PARROT, ParrotRenderer::new);
      register(EntityType.PHANTOM, PhantomRenderer::new);
      register(EntityType.PIG, PigRenderer::new);
      register(
         EntityType.PIGLIN,
         arg0_mb681d37838d48c34 -> new PiglinRenderer(
            arg0_mb681d37838d48c34,
            ModelLayers.PIGLIN,
            ModelLayers.PIGLIN_BABY,
            ModelLayers.PIGLIN_INNER_ARMOR,
            ModelLayers.PIGLIN_OUTER_ARMOR,
            ModelLayers.PIGLIN_BABY_INNER_ARMOR,
            ModelLayers.PIGLIN_BABY_OUTER_ARMOR
         )
      );
      register(
         EntityType.PIGLIN_BRUTE,
         arg0_md280264c6234b070 -> new PiglinRenderer(
            arg0_md280264c6234b070,
            ModelLayers.PIGLIN_BRUTE,
            ModelLayers.PIGLIN_BRUTE,
            ModelLayers.PIGLIN_BRUTE_INNER_ARMOR,
            ModelLayers.PIGLIN_BRUTE_OUTER_ARMOR,
            ModelLayers.PIGLIN_BRUTE_INNER_ARMOR,
            ModelLayers.PIGLIN_BRUTE_OUTER_ARMOR
         )
      );
      register(EntityType.PILLAGER, PillagerRenderer::new);
      register(EntityType.POLAR_BEAR, PolarBearRenderer::new);
      register(EntityType.POTION, ThrownItemRenderer::new);
      register(EntityType.PUFFERFISH, PufferfishRenderer::new);
      register(EntityType.RABBIT, RabbitRenderer::new);
      register(EntityType.RAVAGER, RavagerRenderer::new);
      register(EntityType.SALMON, SalmonRenderer::new);
      register(EntityType.SHEEP, SheepRenderer::new);
      register(EntityType.SHULKER, ShulkerRenderer::new);
      register(EntityType.SHULKER_BULLET, ShulkerBulletRenderer::new);
      register(EntityType.SILVERFISH, SilverfishRenderer::new);
      register(EntityType.SKELETON, SkeletonRenderer::new);
      register(
         EntityType.SKELETON_HORSE,
         arg0_mbcec054c553e0156 -> new UndeadHorseRenderer(arg0_mbcec054c553e0156, ModelLayers.SKELETON_HORSE, ModelLayers.SKELETON_HORSE_BABY, true)
      );
      register(EntityType.SLIME, SlimeRenderer::new);
      register(EntityType.SMALL_FIREBALL, arg0_me5a0f58cdd388dfb -> new ThrownItemRenderer<>(arg0_me5a0f58cdd388dfb, 0.75F, true));
      register(EntityType.SNIFFER, SnifferRenderer::new);
      register(EntityType.SNOWBALL, ThrownItemRenderer::new);
      register(EntityType.SNOW_GOLEM, SnowGolemRenderer::new);
      register(EntityType.SPAWNER_MINECART, arg0_mbcd2a53db8b1138c -> new MinecartRenderer(arg0_mbcd2a53db8b1138c, ModelLayers.SPAWNER_MINECART));
      register(EntityType.SPECTRAL_ARROW, SpectralArrowRenderer::new);
      register(EntityType.SPIDER, SpiderRenderer::new);
      register(
         EntityType.SQUID,
         arg0_m4b4f7809db8947de -> new SquidRenderer<>(
            arg0_m4b4f7809db8947de,
            new SquidModel(arg0_m4b4f7809db8947de.bakeLayer(ModelLayers.SQUID)),
            new SquidModel(arg0_m4b4f7809db8947de.bakeLayer(ModelLayers.SQUID_BABY))
         )
      );
      register(EntityType.STRAY, StrayRenderer::new);
      register(EntityType.STRIDER, StriderRenderer::new);
      register(EntityType.TADPOLE, TadpoleRenderer::new);
      register(EntityType.TEXT_DISPLAY, DisplayRenderer.TextDisplayRenderer::new);
      register(EntityType.TNT, TntRenderer::new);
      register(EntityType.TNT_MINECART, TntMinecartRenderer::new);
      register(
         EntityType.TRADER_LLAMA, arg0_me1715c78a85b2c56 -> new LlamaRenderer(arg0_me1715c78a85b2c56, ModelLayers.TRADER_LLAMA, ModelLayers.TRADER_LLAMA_BABY)
      );
      register(EntityType.TRIDENT, ThrownTridentRenderer::new);
      register(EntityType.TROPICAL_FISH, TropicalFishRenderer::new);
      register(EntityType.TURTLE, TurtleRenderer::new);
      register(EntityType.VEX, VexRenderer::new);
      register(EntityType.VILLAGER, VillagerRenderer::new);
      register(EntityType.VINDICATOR, VindicatorRenderer::new);
      register(EntityType.WARDEN, WardenRenderer::new);
      register(EntityType.WANDERING_TRADER, WanderingTraderRenderer::new);
      register(EntityType.WIND_CHARGE, WindChargeRenderer::new);
      register(EntityType.WITCH, WitchRenderer::new);
      register(EntityType.WITHER, WitherBossRenderer::new);
      register(EntityType.WITHER_SKELETON, WitherSkeletonRenderer::new);
      register(EntityType.WITHER_SKULL, WitherSkullRenderer::new);
      register(EntityType.WOLF, WolfRenderer::new);
      register(EntityType.ZOGLIN, ZoglinRenderer::new);
      register(EntityType.ZOMBIE, ZombieRenderer::new);
      register(
         EntityType.ZOMBIE_HORSE,
         arg0_mf32d2dc8b7e3ada5 -> new UndeadHorseRenderer(arg0_mf32d2dc8b7e3ada5, ModelLayers.ZOMBIE_HORSE, ModelLayers.ZOMBIE_HORSE_BABY, false)
      );
      register(EntityType.ZOMBIE_VILLAGER, ZombieVillagerRenderer::new);
      register(
         EntityType.ZOMBIFIED_PIGLIN,
         arg0_m8aa04f80a9bdcf9f -> new ZombifiedPiglinRenderer(
            arg0_m8aa04f80a9bdcf9f,
            ModelLayers.ZOMBIFIED_PIGLIN,
            ModelLayers.ZOMBIFIED_PIGLIN_BABY,
            ModelLayers.ZOMBIFIED_PIGLIN_INNER_ARMOR,
            ModelLayers.ZOMBIFIED_PIGLIN_OUTER_ARMOR,
            ModelLayers.ZOMBIFIED_PIGLIN_BABY_INNER_ARMOR,
            ModelLayers.ZOMBIFIED_PIGLIN_BABY_OUTER_ARMOR
         )
      );
   }
}
