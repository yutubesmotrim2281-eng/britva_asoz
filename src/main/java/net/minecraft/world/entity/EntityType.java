package net.minecraft.world.entity;

import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.DependantName;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import net.minecraft.world.entity.vehicle.MinecartSpawner;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;
import net.minecraft.world.entity.vehicle.Raft;
import net.minecraft.world.entity.vehicle.ChestRaft;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.Boat;

public class EntityType<T extends Entity> implements FeatureElement, EntityTypeTest<Entity, T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Holder.Reference<EntityType<?>> builtInRegistryHolder = BuiltInRegistries.ENTITY_TYPE.createIntrusiveHolder(this);
   private static final float MAGIC_HORSE_WIDTH = 1.3964844F;
   private static final int DISPLAY_TRACKING_RANGE = 10;
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> ACACIA_BOAT = register(
      "acacia_boat",
      EntityType.Builder.of(boatFactory(() -> Items.ACACIA_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> ACACIA_CHEST_BOAT = register(
      "acacia_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.ACACIA_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Allay> ALLAY = register(
      "allay",
      EntityType.Builder.of(Allay::new, MobCategory.CREATURE).sized(0.35F, 0.6F).eyeHeight(0.36F).ridingOffset(0.04F).clientTrackingRange(8).updateInterval(2)
   );
   public static final EntityType<AreaEffectCloud> AREA_EFFECT_CLOUD = register(
      "area_effect_cloud",
      EntityType.Builder.<AreaEffectCloud>of(AreaEffectCloud::new, MobCategory.MISC)
         .noLootTable()
         .fireImmune()
         .sized(6.0F, 0.5F)
         .clientTrackingRange(10)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<Armadillo> ARMADILLO = register(
      "armadillo", EntityType.Builder.of(Armadillo::new, MobCategory.CREATURE).sized(0.7F, 0.65F).eyeHeight(0.26F).clientTrackingRange(10)
   );
   public static final EntityType<ArmorStand> ARMOR_STAND = register(
      "armor_stand", EntityType.Builder.<ArmorStand>of(ArmorStand::new, MobCategory.MISC).sized(0.5F, 1.975F).eyeHeight(1.7775F).clientTrackingRange(10)
   );
   public static final EntityType<Arrow> ARROW = register(
      "arrow",
      EntityType.Builder.<Arrow>of(Arrow::new, MobCategory.MISC).noLootTable().sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20)
   );
   public static final EntityType<Axolotl> AXOLOTL = register(
      "axolotl", EntityType.Builder.of(Axolotl::new, MobCategory.AXOLOTLS).sized(0.75F, 0.42F).eyeHeight(0.2751F).clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestRaft> BAMBOO_CHEST_RAFT = register(
      "bamboo_chest_raft",
      EntityType.Builder.of(chestRaftFactory(() -> Items.BAMBOO_CHEST_RAFT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Raft> BAMBOO_RAFT = register(
      "bamboo_raft",
      EntityType.Builder.of(raftFactory(() -> Items.BAMBOO_RAFT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Bat> BAT = register(
      "bat", EntityType.Builder.of(Bat::new, MobCategory.AMBIENT).sized(0.5F, 0.9F).eyeHeight(0.45F).clientTrackingRange(5)
   );
   public static final EntityType<Bee> BEE = register(
      "bee", EntityType.Builder.of(Bee::new, MobCategory.CREATURE).sized(0.7F, 0.6F).eyeHeight(0.3F).clientTrackingRange(8)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> BIRCH_BOAT = register(
      "birch_boat",
      EntityType.Builder.of(boatFactory(() -> Items.BIRCH_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> BIRCH_CHEST_BOAT = register(
      "birch_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.BIRCH_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Blaze> BLAZE = register(
      "blaze", EntityType.Builder.of(Blaze::new, MobCategory.MONSTER).fireImmune().sized(0.6F, 1.8F).clientTrackingRange(8)
   );
   public static final EntityType<Display.BlockDisplay> BLOCK_DISPLAY = register(
      "block_display",
      EntityType.Builder.of(Display.BlockDisplay::new, MobCategory.MISC).noLootTable().sized(0.0F, 0.0F).clientTrackingRange(10).updateInterval(1)
   );
   public static final EntityType<Bogged> BOGGED = register(
      "bogged", EntityType.Builder.of(Bogged::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).ridingOffset(-0.7F).clientTrackingRange(8)
   );
   public static final EntityType<Breeze> BREEZE = register(
      "breeze", EntityType.Builder.of(Breeze::new, MobCategory.MONSTER).sized(0.6F, 1.77F).eyeHeight(1.3452F).clientTrackingRange(10)
   );
   public static final EntityType<BreezeWindCharge> BREEZE_WIND_CHARGE = register(
      "breeze_wind_charge",
      EntityType.Builder.<BreezeWindCharge>of(BreezeWindCharge::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.3125F, 0.3125F)
         .eyeHeight(0.0F)
         .clientTrackingRange(4)
         .updateInterval(10)
   );
   public static final EntityType<Camel> CAMEL = register(
      "camel", EntityType.Builder.of(Camel::new, MobCategory.CREATURE).sized(1.7F, 2.375F).eyeHeight(2.275F).clientTrackingRange(10)
   );
   public static final EntityType<Cat> CAT = register(
      "cat", EntityType.Builder.of(Cat::new, MobCategory.CREATURE).sized(0.6F, 0.7F).eyeHeight(0.35F).passengerAttachments(0.5125F).clientTrackingRange(8)
   );
   public static final EntityType<CaveSpider> CAVE_SPIDER = register(
      "cave_spider", EntityType.Builder.of(CaveSpider::new, MobCategory.MONSTER).sized(0.7F, 0.5F).eyeHeight(0.45F).clientTrackingRange(8)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> CHERRY_BOAT = register(
      "cherry_boat",
      EntityType.Builder.of(boatFactory(() -> Items.CHERRY_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> CHERRY_CHEST_BOAT = register(
      "cherry_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.CHERRY_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<MinecartChest> CHEST_MINECART = register(
      "chest_minecart",
      EntityType.Builder.of(MinecartChest::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<Chicken> CHICKEN = register(
      "chicken",
      EntityType.Builder.of(Chicken::new, MobCategory.CREATURE)
         .sized(0.4F, 0.7F)
         .eyeHeight(0.644F)
         .passengerAttachments(new Vec3(0.0, 0.7, -0.1))
         .clientTrackingRange(10)
   );
   public static final EntityType<Cod> COD = register(
      "cod", EntityType.Builder.of(Cod::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).eyeHeight(0.195F).clientTrackingRange(4)
   );
   public static final EntityType<MinecartCommandBlock> COMMAND_BLOCK_MINECART = register(
      "command_block_minecart",
      EntityType.Builder.of(MinecartCommandBlock::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<Cow> COW = register(
      "cow", EntityType.Builder.of(Cow::new, MobCategory.CREATURE).sized(0.9F, 1.4F).eyeHeight(1.3F).passengerAttachments(1.36875F).clientTrackingRange(10)
   );
   public static final EntityType<Creaking> CREAKING = register(
      "creaking", EntityType.Builder.of(Creaking::new, MobCategory.MONSTER).sized(0.9F, 2.7F).eyeHeight(2.3F).clientTrackingRange(8)
   );
   public static final EntityType<Creeper> CREEPER = register(
      "creeper", EntityType.Builder.of(Creeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> DARK_OAK_BOAT = register(
      "dark_oak_boat",
      EntityType.Builder.of(boatFactory(() -> Items.DARK_OAK_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> DARK_OAK_CHEST_BOAT = register(
      "dark_oak_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.DARK_OAK_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Dolphin> DOLPHIN = register(
      "dolphin", EntityType.Builder.of(Dolphin::new, MobCategory.WATER_CREATURE).sized(0.9F, 0.6F).eyeHeight(0.3F)
   );
   public static final EntityType<Donkey> DONKEY = register(
      "donkey",
      EntityType.Builder.of(Donkey::new, MobCategory.CREATURE).sized(1.3964844F, 1.5F).eyeHeight(1.425F).passengerAttachments(1.1125F).clientTrackingRange(10)
   );
   public static final EntityType<DragonFireball> DRAGON_FIREBALL = register(
      "dragon_fireball",
      EntityType.Builder.<DragonFireball>of(DragonFireball::new, MobCategory.MISC).noLootTable().sized(1.0F, 1.0F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<Drowned> DROWNED = register(
      "drowned",
      EntityType.Builder.of(Drowned::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .eyeHeight(1.74F)
         .passengerAttachments(2.0125F)
         .ridingOffset(-0.7F)
         .clientTrackingRange(8)
   );
   public static final EntityType<ThrownEgg> EGG = register(
      "egg", EntityType.Builder.<ThrownEgg>of(ThrownEgg::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<ElderGuardian> ELDER_GUARDIAN = register(
      "elder_guardian",
      EntityType.Builder.of(ElderGuardian::new, MobCategory.MONSTER)
         .sized(1.9975F, 1.9975F)
         .eyeHeight(0.99875F)
         .passengerAttachments(2.350625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<EnderMan> ENDERMAN = register(
      "enderman",
      EntityType.Builder.of(EnderMan::new, MobCategory.MONSTER).sized(0.6F, 2.9F).eyeHeight(2.55F).passengerAttachments(2.80625F).clientTrackingRange(8)
   );
   public static final EntityType<Endermite> ENDERMITE = register(
      "endermite",
      EntityType.Builder.of(Endermite::new, MobCategory.MONSTER).sized(0.4F, 0.3F).eyeHeight(0.13F).passengerAttachments(0.2375F).clientTrackingRange(8)
   );
   public static final EntityType<EnderDragon> ENDER_DRAGON = register(
      "ender_dragon",
      EntityType.Builder.of(EnderDragon::new, MobCategory.MONSTER).fireImmune().sized(16.0F, 8.0F).passengerAttachments(3.0F).clientTrackingRange(10)
   );
   public static final EntityType<ThrownEnderpearl> ENDER_PEARL = register(
      "ender_pearl",
      EntityType.Builder.<ThrownEnderpearl>of(ThrownEnderpearl::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.25F, 0.25F)
         .clientTrackingRange(4)
         .updateInterval(10)
   );
   public static final EntityType<EndCrystal> END_CRYSTAL = register(
      "end_crystal",
      EntityType.Builder.<EndCrystal>of(EndCrystal::new, MobCategory.MISC)
         .noLootTable()
         .fireImmune()
         .sized(2.0F, 2.0F)
         .clientTrackingRange(16)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<Evoker> EVOKER = register(
      "evoker",
      EntityType.Builder.of(Evoker::new, MobCategory.MONSTER).sized(0.6F, 1.95F).passengerAttachments(2.0F).ridingOffset(-0.6F).clientTrackingRange(8)
   );
   public static final EntityType<EvokerFangs> EVOKER_FANGS = register(
      "evoker_fangs",
      EntityType.Builder.<EvokerFangs>of(EvokerFangs::new, MobCategory.MISC).noLootTable().sized(0.5F, 0.8F).clientTrackingRange(6).updateInterval(2)
   );
   public static final EntityType<ThrownExperienceBottle> EXPERIENCE_BOTTLE = register(
      "experience_bottle",
      EntityType.Builder.<ThrownExperienceBottle>of(ThrownExperienceBottle::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.25F, 0.25F)
         .clientTrackingRange(4)
         .updateInterval(10)
   );
   public static final EntityType<ExperienceOrb> EXPERIENCE_ORB = register(
      "experience_orb",
      EntityType.Builder.<ExperienceOrb>of(ExperienceOrb::new, MobCategory.MISC).noLootTable().sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(20)
   );
   public static final EntityType<EyeOfEnder> EYE_OF_ENDER = register(
      "eye_of_ender",
      EntityType.Builder.<EyeOfEnder>of(EyeOfEnder::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4)
   );
   public static final EntityType<FallingBlockEntity> FALLING_BLOCK = register(
      "falling_block",
      EntityType.Builder.<FallingBlockEntity>of(FallingBlockEntity::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.98F, 0.98F)
         .clientTrackingRange(10)
         .updateInterval(20)
   );
   public static final EntityType<LargeFireball> FIREBALL = register(
      "fireball",
      EntityType.Builder.<LargeFireball>of(LargeFireball::new, MobCategory.MISC).noLootTable().sized(1.0F, 1.0F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<FireworkRocketEntity> FIREWORK_ROCKET = register(
      "firework_rocket",
      EntityType.Builder.<FireworkRocketEntity>of(FireworkRocketEntity::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.25F, 0.25F)
         .clientTrackingRange(4)
         .updateInterval(10)
   );
   public static final EntityType<Fox> FOX = register(
      "fox",
      EntityType.Builder.of(Fox::new, MobCategory.CREATURE)
         .sized(0.6F, 0.7F)
         .eyeHeight(0.4F)
         .passengerAttachments(new Vec3(0.0, 0.6375, -0.25))
         .clientTrackingRange(8)
         .immuneTo(Blocks.SWEET_BERRY_BUSH)
   );
   public static final EntityType<Frog> FROG = register(
      "frog",
      EntityType.Builder.of(Frog::new, MobCategory.CREATURE).sized(0.5F, 0.5F).passengerAttachments(new Vec3(0.0, 0.375, -0.25)).clientTrackingRange(10)
   );
   public static final EntityType<MinecartFurnace> FURNACE_MINECART = register(
      "furnace_minecart",
      EntityType.Builder.of(MinecartFurnace::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<Ghast> GHAST = register(
      "ghast",
      EntityType.Builder.of(Ghast::new, MobCategory.MONSTER)
         .fireImmune()
         .sized(4.0F, 4.0F)
         .eyeHeight(2.6F)
         .passengerAttachments(4.0625F)
         .ridingOffset(0.5F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Giant> GIANT = register(
      "giant", EntityType.Builder.of(Giant::new, MobCategory.MONSTER).sized(3.6F, 12.0F).eyeHeight(10.44F).ridingOffset(-3.75F).clientTrackingRange(10)
   );
   public static final EntityType<GlowItemFrame> GLOW_ITEM_FRAME = register(
      "glow_item_frame",
      EntityType.Builder.<GlowItemFrame>of(GlowItemFrame::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.5F, 0.5F)
         .eyeHeight(0.0F)
         .clientTrackingRange(10)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<GlowSquid> GLOW_SQUID = register(
      "glow_squid", EntityType.Builder.of(GlowSquid::new, MobCategory.UNDERGROUND_WATER_CREATURE).sized(0.8F, 0.8F).eyeHeight(0.4F).clientTrackingRange(10)
   );
   public static final EntityType<Goat> GOAT = register(
      "goat", EntityType.Builder.of(Goat::new, MobCategory.CREATURE).sized(0.9F, 1.3F).passengerAttachments(1.1125F).clientTrackingRange(10)
   );
   public static final EntityType<Guardian> GUARDIAN = register(
      "guardian",
      EntityType.Builder.of(Guardian::new, MobCategory.MONSTER).sized(0.85F, 0.85F).eyeHeight(0.425F).passengerAttachments(0.975F).clientTrackingRange(8)
   );
   public static final EntityType<Hoglin> HOGLIN = register(
      "hoglin", EntityType.Builder.of(Hoglin::new, MobCategory.MONSTER).sized(1.3964844F, 1.4F).passengerAttachments(1.49375F).clientTrackingRange(8)
   );
   public static final EntityType<MinecartHopper> HOPPER_MINECART = register(
      "hopper_minecart",
      EntityType.Builder.of(MinecartHopper::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<Horse> HORSE = register(
      "horse",
      EntityType.Builder.of(Horse::new, MobCategory.CREATURE).sized(1.3964844F, 1.6F).eyeHeight(1.52F).passengerAttachments(1.44375F).clientTrackingRange(10)
   );
   public static final EntityType<Husk> HUSK = register(
      "husk",
      EntityType.Builder.of(Husk::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .eyeHeight(1.74F)
         .passengerAttachments(2.075F)
         .ridingOffset(-0.7F)
         .clientTrackingRange(8)
   );
   public static final EntityType<Illusioner> ILLUSIONER = register(
      "illusioner",
      EntityType.Builder.of(Illusioner::new, MobCategory.MONSTER).sized(0.6F, 1.95F).passengerAttachments(2.0F).ridingOffset(-0.6F).clientTrackingRange(8)
   );
   public static final EntityType<Interaction> INTERACTION = register(
      "interaction", EntityType.Builder.of(Interaction::new, MobCategory.MISC).noLootTable().sized(0.0F, 0.0F).clientTrackingRange(10)
   );
   public static final EntityType<IronGolem> IRON_GOLEM = register(
      "iron_golem", EntityType.Builder.of(IronGolem::new, MobCategory.MISC).sized(1.4F, 2.7F).clientTrackingRange(10)
   );
   public static final EntityType<ItemEntity> ITEM = register(
      "item",
      EntityType.Builder.<ItemEntity>of(ItemEntity::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.25F, 0.25F)
         .eyeHeight(0.2125F)
         .clientTrackingRange(6)
         .updateInterval(20)
   );
   public static final EntityType<Display.ItemDisplay> ITEM_DISPLAY = register(
      "item_display",
      EntityType.Builder.of(Display.ItemDisplay::new, MobCategory.MISC).noLootTable().sized(0.0F, 0.0F).clientTrackingRange(10).updateInterval(1)
   );
   public static final EntityType<ItemFrame> ITEM_FRAME = register(
      "item_frame",
      EntityType.Builder.<ItemFrame>of(ItemFrame::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.5F, 0.5F)
         .eyeHeight(0.0F)
         .clientTrackingRange(10)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> JUNGLE_BOAT = register(
      "jungle_boat",
      EntityType.Builder.of(boatFactory(() -> Items.JUNGLE_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> JUNGLE_CHEST_BOAT = register(
      "jungle_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.JUNGLE_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<LeashFenceKnotEntity> LEASH_KNOT = register(
      "leash_knot",
      EntityType.Builder.<LeashFenceKnotEntity>of(LeashFenceKnotEntity::new, MobCategory.MISC)
         .noLootTable()
         .noSave()
         .sized(0.375F, 0.5F)
         .eyeHeight(0.0625F)
         .clientTrackingRange(10)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<LightningBolt> LIGHTNING_BOLT = register(
      "lightning_bolt",
      EntityType.Builder.of(LightningBolt::new, MobCategory.MISC)
         .noLootTable()
         .noSave()
         .sized(0.0F, 0.0F)
         .clientTrackingRange(16)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<Llama> LLAMA = register(
      "llama",
      EntityType.Builder.of(Llama::new, MobCategory.CREATURE)
         .sized(0.9F, 1.87F)
         .eyeHeight(1.7765F)
         .passengerAttachments(new Vec3(0.0, 1.37, -0.3))
         .clientTrackingRange(10)
   );
   public static final EntityType<LlamaSpit> LLAMA_SPIT = register(
      "llama_spit",
      EntityType.Builder.<LlamaSpit>of(LlamaSpit::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<MagmaCube> MAGMA_CUBE = register(
      "magma_cube",
      EntityType.Builder.of(MagmaCube::new, MobCategory.MONSTER)
         .fireImmune()
         .sized(0.52F, 0.52F)
         .eyeHeight(0.325F)
         .spawnDimensionsScale(4.0F)
         .clientTrackingRange(8)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> MANGROVE_BOAT = register(
      "mangrove_boat",
      EntityType.Builder.of(boatFactory(() -> Items.MANGROVE_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> MANGROVE_CHEST_BOAT = register(
      "mangrove_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.MANGROVE_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Marker> MARKER = register(
      "marker", EntityType.Builder.of(Marker::new, MobCategory.MISC).noLootTable().sized(0.0F, 0.0F).clientTrackingRange(0)
   );
   public static final EntityType<Minecart> MINECART = register(
      "minecart", EntityType.Builder.of(Minecart::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<MushroomCow> MOOSHROOM = register(
      "mooshroom",
      EntityType.Builder.of(MushroomCow::new, MobCategory.CREATURE).sized(0.9F, 1.4F).eyeHeight(1.3F).passengerAttachments(1.36875F).clientTrackingRange(10)
   );
   public static final EntityType<Mule> MULE = register(
      "mule",
      EntityType.Builder.of(Mule::new, MobCategory.CREATURE).sized(1.3964844F, 1.6F).eyeHeight(1.52F).passengerAttachments(1.2125F).clientTrackingRange(8)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> OAK_BOAT = register(
      "oak_boat",
      EntityType.Builder.of(boatFactory(() -> Items.OAK_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> OAK_CHEST_BOAT = register(
      "oak_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.OAK_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Ocelot> OCELOT = register(
      "ocelot", EntityType.Builder.of(Ocelot::new, MobCategory.CREATURE).sized(0.6F, 0.7F).passengerAttachments(0.6375F).clientTrackingRange(10)
   );
   public static final EntityType<OminousItemSpawner> OMINOUS_ITEM_SPAWNER = register(
      "ominous_item_spawner", EntityType.Builder.of(OminousItemSpawner::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(8)
   );
   public static final EntityType<Painting> PAINTING = register(
      "painting",
      EntityType.Builder.<Painting>of(Painting::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.5F, 0.5F)
         .clientTrackingRange(10)
         .updateInterval(Integer.MAX_VALUE)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> PALE_OAK_BOAT = register(
      "pale_oak_boat",
      EntityType.Builder.of(boatFactory(() -> Items.PALE_OAK_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> PALE_OAK_CHEST_BOAT = register(
      "pale_oak_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.PALE_OAK_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Panda> PANDA = register(
      "panda", EntityType.Builder.of(Panda::new, MobCategory.CREATURE).sized(1.3F, 1.25F).clientTrackingRange(10)
   );
   public static final EntityType<Parrot> PARROT = register(
      "parrot",
      EntityType.Builder.of(Parrot::new, MobCategory.CREATURE).sized(0.5F, 0.9F).eyeHeight(0.54F).passengerAttachments(0.4625F).clientTrackingRange(8)
   );
   public static final EntityType<Phantom> PHANTOM = register(
      "phantom",
      EntityType.Builder.of(Phantom::new, MobCategory.MONSTER)
         .sized(0.9F, 0.5F)
         .eyeHeight(0.175F)
         .passengerAttachments(0.3375F)
         .ridingOffset(-0.125F)
         .clientTrackingRange(8)
   );
   public static final EntityType<Pig> PIG = register(
      "pig", EntityType.Builder.of(Pig::new, MobCategory.CREATURE).sized(0.9F, 0.9F).passengerAttachments(0.86875F).clientTrackingRange(10)
   );
   public static final EntityType<Piglin> PIGLIN = register(
      "piglin",
      EntityType.Builder.of(Piglin::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .eyeHeight(1.79F)
         .passengerAttachments(2.0125F)
         .ridingOffset(-0.7F)
         .clientTrackingRange(8)
   );
   public static final EntityType<PiglinBrute> PIGLIN_BRUTE = register(
      "piglin_brute",
      EntityType.Builder.of(PiglinBrute::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .eyeHeight(1.79F)
         .passengerAttachments(2.0125F)
         .ridingOffset(-0.7F)
         .clientTrackingRange(8)
   );
   public static final EntityType<Pillager> PILLAGER = register(
      "pillager",
      EntityType.Builder.of(Pillager::new, MobCategory.MONSTER)
         .canSpawnFarFromPlayer()
         .sized(0.6F, 1.95F)
         .passengerAttachments(2.0F)
         .ridingOffset(-0.6F)
         .clientTrackingRange(8)
   );
   public static final EntityType<PolarBear> POLAR_BEAR = register(
      "polar_bear", EntityType.Builder.of(PolarBear::new, MobCategory.CREATURE).immuneTo(Blocks.POWDER_SNOW).sized(1.4F, 1.4F).clientTrackingRange(10)
   );
   public static final EntityType<ThrownPotion> POTION = register(
      "potion",
      EntityType.Builder.<ThrownPotion>of(ThrownPotion::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<Pufferfish> PUFFERFISH = register(
      "pufferfish", EntityType.Builder.of(Pufferfish::new, MobCategory.WATER_AMBIENT).sized(0.7F, 0.7F).eyeHeight(0.455F).clientTrackingRange(4)
   );
   public static final EntityType<Rabbit> RABBIT = register(
      "rabbit", EntityType.Builder.of(Rabbit::new, MobCategory.CREATURE).sized(0.4F, 0.5F).clientTrackingRange(8)
   );
   public static final EntityType<Ravager> RAVAGER = register(
      "ravager",
      EntityType.Builder.of(Ravager::new, MobCategory.MONSTER).sized(1.95F, 2.2F).passengerAttachments(new Vec3(0.0, 2.2625, -0.0625)).clientTrackingRange(10)
   );
   public static final EntityType<Salmon> SALMON = register(
      "salmon", EntityType.Builder.of(Salmon::new, MobCategory.WATER_AMBIENT).sized(0.7F, 0.4F).eyeHeight(0.26F).clientTrackingRange(4)
   );
   public static final EntityType<Sheep> SHEEP = register(
      "sheep",
      EntityType.Builder.of(Sheep::new, MobCategory.CREATURE).sized(0.9F, 1.3F).eyeHeight(1.235F).passengerAttachments(1.2375F).clientTrackingRange(10)
   );
   public static final EntityType<Shulker> SHULKER = register(
      "shulker",
      EntityType.Builder.of(Shulker::new, MobCategory.MONSTER).fireImmune().canSpawnFarFromPlayer().sized(1.0F, 1.0F).eyeHeight(0.5F).clientTrackingRange(10)
   );
   public static final EntityType<ShulkerBullet> SHULKER_BULLET = register(
      "shulker_bullet", EntityType.Builder.<ShulkerBullet>of(ShulkerBullet::new, MobCategory.MISC).noLootTable().sized(0.3125F, 0.3125F).clientTrackingRange(8)
   );
   public static final EntityType<Silverfish> SILVERFISH = register(
      "silverfish",
      EntityType.Builder.of(Silverfish::new, MobCategory.MONSTER).sized(0.4F, 0.3F).eyeHeight(0.13F).passengerAttachments(0.2375F).clientTrackingRange(8)
   );
   public static final EntityType<Skeleton> SKELETON = register(
      "skeleton", EntityType.Builder.of(Skeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).ridingOffset(-0.7F).clientTrackingRange(8)
   );
   public static final EntityType<SkeletonHorse> SKELETON_HORSE = register(
      "skeleton_horse",
      EntityType.Builder.of(SkeletonHorse::new, MobCategory.CREATURE)
         .sized(1.3964844F, 1.6F)
         .eyeHeight(1.52F)
         .passengerAttachments(1.31875F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Slime> SLIME = register(
      "slime", EntityType.Builder.of(Slime::new, MobCategory.MONSTER).sized(0.52F, 0.52F).eyeHeight(0.325F).spawnDimensionsScale(4.0F).clientTrackingRange(10)
   );
   public static final EntityType<SmallFireball> SMALL_FIREBALL = register(
      "small_fireball",
      EntityType.Builder.<SmallFireball>of(SmallFireball::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.3125F, 0.3125F)
         .clientTrackingRange(4)
         .updateInterval(10)
   );
   public static final EntityType<Sniffer> SNIFFER = register(
      "sniffer",
      EntityType.Builder.of(Sniffer::new, MobCategory.CREATURE)
         .sized(1.9F, 1.75F)
         .eyeHeight(1.05F)
         .passengerAttachments(2.09375F)
         .nameTagOffset(2.05F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Snowball> SNOWBALL = register(
      "snowball", EntityType.Builder.<Snowball>of(Snowball::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<SnowGolem> SNOW_GOLEM = register(
      "snow_golem",
      EntityType.Builder.of(SnowGolem::new, MobCategory.MISC).immuneTo(Blocks.POWDER_SNOW).sized(0.7F, 1.9F).eyeHeight(1.7F).clientTrackingRange(8)
   );
   public static final EntityType<MinecartSpawner> SPAWNER_MINECART = register(
      "spawner_minecart",
      EntityType.Builder.of(MinecartSpawner::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<SpectralArrow> SPECTRAL_ARROW = register(
      "spectral_arrow",
      EntityType.Builder.<SpectralArrow>of(SpectralArrow::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.5F, 0.5F)
         .eyeHeight(0.13F)
         .clientTrackingRange(4)
         .updateInterval(20)
   );
   public static final EntityType<Spider> SPIDER = register(
      "spider", EntityType.Builder.of(Spider::new, MobCategory.MONSTER).sized(1.4F, 0.9F).eyeHeight(0.65F).passengerAttachments(0.765F).clientTrackingRange(8)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.Boat> SPRUCE_BOAT = register(
      "spruce_boat",
      EntityType.Builder.of(boatFactory(() -> Items.SPRUCE_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<net.minecraft.world.entity.vehicle.ChestBoat> SPRUCE_CHEST_BOAT = register(
      "spruce_chest_boat",
      EntityType.Builder.of(chestBoatFactory(() -> Items.SPRUCE_CHEST_BOAT), MobCategory.MISC)
         .noLootTable()
         .sized(1.375F, 0.5625F)
         .eyeHeight(0.5625F)
         .clientTrackingRange(10)
   );
   public static final EntityType<Squid> SQUID = register(
      "squid", EntityType.Builder.of(Squid::new, MobCategory.WATER_CREATURE).sized(0.8F, 0.8F).eyeHeight(0.4F).clientTrackingRange(8)
   );
   public static final EntityType<Stray> STRAY = register(
      "stray",
      EntityType.Builder.of(Stray::new, MobCategory.MONSTER)
         .sized(0.6F, 1.99F)
         .eyeHeight(1.74F)
         .ridingOffset(-0.7F)
         .immuneTo(Blocks.POWDER_SNOW)
         .clientTrackingRange(8)
   );
   public static final EntityType<Strider> STRIDER = register(
      "strider", EntityType.Builder.of(Strider::new, MobCategory.CREATURE).fireImmune().sized(0.9F, 1.7F).clientTrackingRange(10)
   );
   public static final EntityType<Tadpole> TADPOLE = register(
      "tadpole", EntityType.Builder.of(Tadpole::new, MobCategory.CREATURE).sized(0.4F, 0.3F).eyeHeight(0.19500001F).clientTrackingRange(10)
   );
   public static final EntityType<Display.TextDisplay> TEXT_DISPLAY = register(
      "text_display",
      EntityType.Builder.of(Display.TextDisplay::new, MobCategory.MISC).noLootTable().sized(0.0F, 0.0F).clientTrackingRange(10).updateInterval(1)
   );
   public static final EntityType<PrimedTnt> TNT = register(
      "tnt",
      EntityType.Builder.<PrimedTnt>of(PrimedTnt::new, MobCategory.MISC)
         .noLootTable()
         .fireImmune()
         .sized(0.98F, 0.98F)
         .eyeHeight(0.15F)
         .clientTrackingRange(10)
         .updateInterval(10)
   );
   public static final EntityType<MinecartTNT> TNT_MINECART = register(
      "tnt_minecart",
      EntityType.Builder.of(MinecartTNT::new, MobCategory.MISC).noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
   );
   public static final EntityType<TraderLlama> TRADER_LLAMA = register(
      "trader_llama",
      EntityType.Builder.of(TraderLlama::new, MobCategory.CREATURE)
         .sized(0.9F, 1.87F)
         .eyeHeight(1.7765F)
         .passengerAttachments(new Vec3(0.0, 1.37, -0.3))
         .clientTrackingRange(10)
   );
   public static final EntityType<ThrownTrident> TRIDENT = register(
      "trident",
      EntityType.Builder.<ThrownTrident>of(ThrownTrident::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.5F, 0.5F)
         .eyeHeight(0.13F)
         .clientTrackingRange(4)
         .updateInterval(20)
   );
   public static final EntityType<TropicalFish> TROPICAL_FISH = register(
      "tropical_fish", EntityType.Builder.of(TropicalFish::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.4F).eyeHeight(0.26F).clientTrackingRange(4)
   );
   public static final EntityType<Turtle> TURTLE = register(
      "turtle",
      EntityType.Builder.of(Turtle::new, MobCategory.CREATURE).sized(1.2F, 0.4F).passengerAttachments(new Vec3(0.0, 0.55625, -0.25)).clientTrackingRange(10)
   );
   public static final EntityType<Vex> VEX = register(
      "vex",
      EntityType.Builder.of(Vex::new, MobCategory.MONSTER)
         .fireImmune()
         .sized(0.4F, 0.8F)
         .eyeHeight(0.51875F)
         .passengerAttachments(0.7375F)
         .ridingOffset(0.04F)
         .clientTrackingRange(8)
   );
   public static final EntityType<Villager> VILLAGER = register(
      "villager", EntityType.Builder.<Villager>of(Villager::new, MobCategory.MISC).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10)
   );
   public static final EntityType<Vindicator> VINDICATOR = register(
      "vindicator",
      EntityType.Builder.of(Vindicator::new, MobCategory.MONSTER).sized(0.6F, 1.95F).passengerAttachments(2.0F).ridingOffset(-0.6F).clientTrackingRange(8)
   );
   public static final EntityType<WanderingTrader> WANDERING_TRADER = register(
      "wandering_trader", EntityType.Builder.of(WanderingTrader::new, MobCategory.CREATURE).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10)
   );
   public static final EntityType<Warden> WARDEN = register(
      "warden",
      EntityType.Builder.of(Warden::new, MobCategory.MONSTER)
         .sized(0.9F, 2.9F)
         .passengerAttachments(3.15F)
         .attach(EntityAttachment.WARDEN_CHEST, 0.0F, 1.6F, 0.0F)
         .clientTrackingRange(16)
         .fireImmune()
   );
   public static final EntityType<WindCharge> WIND_CHARGE = register(
      "wind_charge",
      EntityType.Builder.<WindCharge>of(WindCharge::new, MobCategory.MISC)
         .noLootTable()
         .sized(0.3125F, 0.3125F)
         .eyeHeight(0.0F)
         .clientTrackingRange(4)
         .updateInterval(10)
   );
   public static final EntityType<Witch> WITCH = register(
      "witch", EntityType.Builder.of(Witch::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.62F).passengerAttachments(2.2625F).clientTrackingRange(8)
   );
   public static final EntityType<WitherBoss> WITHER = register(
      "wither", EntityType.Builder.of(WitherBoss::new, MobCategory.MONSTER).fireImmune().immuneTo(Blocks.WITHER_ROSE).sized(0.9F, 3.5F).clientTrackingRange(10)
   );
   public static final EntityType<WitherSkeleton> WITHER_SKELETON = register(
      "wither_skeleton",
      EntityType.Builder.of(WitherSkeleton::new, MobCategory.MONSTER)
         .fireImmune()
         .immuneTo(Blocks.WITHER_ROSE)
         .sized(0.7F, 2.4F)
         .eyeHeight(2.1F)
         .ridingOffset(-0.875F)
         .clientTrackingRange(8)
   );
   public static final EntityType<WitherSkull> WITHER_SKULL = register(
      "wither_skull",
      EntityType.Builder.<WitherSkull>of(WitherSkull::new, MobCategory.MISC).noLootTable().sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10)
   );
   public static final EntityType<Wolf> WOLF = register(
      "wolf",
      EntityType.Builder.of(Wolf::new, MobCategory.CREATURE)
         .sized(0.6F, 0.85F)
         .eyeHeight(0.68F)
         .passengerAttachments(new Vec3(0.0, 0.81875, -0.0625))
         .clientTrackingRange(10)
   );
   public static final EntityType<Zoglin> ZOGLIN = register(
      "zoglin",
      EntityType.Builder.of(Zoglin::new, MobCategory.MONSTER).fireImmune().sized(1.3964844F, 1.4F).passengerAttachments(1.49375F).clientTrackingRange(8)
   );
   public static final EntityType<Zombie> ZOMBIE = register(
      "zombie",
      EntityType.Builder.<Zombie>of(Zombie::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .eyeHeight(1.74F)
         .passengerAttachments(2.0125F)
         .ridingOffset(-0.7F)
         .clientTrackingRange(8)
   );
   public static final EntityType<ZombieHorse> ZOMBIE_HORSE = register(
      "zombie_horse",
      EntityType.Builder.of(ZombieHorse::new, MobCategory.CREATURE)
         .sized(1.3964844F, 1.6F)
         .eyeHeight(1.52F)
         .passengerAttachments(1.31875F)
         .clientTrackingRange(10)
   );
   public static final EntityType<ZombieVillager> ZOMBIE_VILLAGER = register(
      "zombie_villager",
      EntityType.Builder.of(ZombieVillager::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .passengerAttachments(2.125F)
         .ridingOffset(-0.7F)
         .eyeHeight(1.74F)
         .clientTrackingRange(8)
   );
   public static final EntityType<ZombifiedPiglin> ZOMBIFIED_PIGLIN = register(
      "zombified_piglin",
      EntityType.Builder.of(ZombifiedPiglin::new, MobCategory.MONSTER)
         .fireImmune()
         .sized(0.6F, 1.95F)
         .eyeHeight(1.79F)
         .passengerAttachments(2.0F)
         .ridingOffset(-0.7F)
         .clientTrackingRange(8)
   );
   public static final EntityType<Player> PLAYER = register(
      "player",
      EntityType.Builder.<Player>createNothing(MobCategory.MISC)
         .noSave()
         .noSummon()
         .sized(0.6F, 1.8F)
         .eyeHeight(1.62F)
         .vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
         .clientTrackingRange(32)
         .updateInterval(2)
   );
   public static final EntityType<FishingHook> FISHING_BOBBER = register(
      "fishing_bobber",
      EntityType.Builder.<FishingHook>of(FishingHook::new, MobCategory.MISC)
         .noLootTable()
         .noSave()
         .noSummon()
         .sized(0.25F, 0.25F)
         .clientTrackingRange(4)
         .updateInterval(5)
   );
   private static final Set<EntityType<?>> OP_ONLY_CUSTOM_DATA = Set.of(FALLING_BLOCK, COMMAND_BLOCK_MINECART, SPAWNER_MINECART);
   private final EntityType.EntityFactory<T> factory;
   private final MobCategory category;
   private final ImmutableSet<Block> immuneTo;
   private final boolean serialize;
   private final boolean summon;
   private final boolean fireImmune;
   private final boolean canSpawnFarFromPlayer;
   private final int clientTrackingRange;
   private final int updateInterval;
   private final String descriptionId;
   @Nullable
   private Component description;
   private final Optional<ResourceKey<LootTable>> lootTable;
   private final EntityDimensions dimensions;
   private final float spawnDimensionsScale;
   private final FeatureFlagSet requiredFeatures;

   protected static double getYOffset(
      LevelReader arg0_m967e597deabf349f, BlockPos arg1_m967e597deabf349f, boolean arg2_m967e597deabf349f, AABB arg3_m967e597deabf349f
   ) {
      AABB local4_1_m967e597deabf349f = new AABB(arg1_m967e597deabf349f);
      if (arg2_m967e597deabf349f) {
         local4_1_m967e597deabf349f = local4_1_m967e597deabf349f.expandTowards(0.0, -1.0, 0.0);
      }

      Iterable<VoxelShape> local5_3_m967e597deabf349f = arg0_m967e597deabf349f.getCollisions(null, local4_1_m967e597deabf349f);
      return 1.0 + Shapes.collide(Direction.Axis.Y, arg3_m967e597deabf349f, local5_3_m967e597deabf349f, arg2_m967e597deabf349f ? -2.0 : -1.0);
   }

   public float getWidth() {
      return this.dimensions.width();
   }

   public boolean fireImmune() {
      return this.fireImmune;
   }

   public boolean is(TagKey<EntityType<?>> arg0_md0f22d97b36e019a) {
      return this.builtInRegistryHolder.is(arg0_md0f22d97b36e019a);
   }

   @Nullable
   public T tryCast(Entity arg0_m9d770f2bf5cc2a00) {
      return (T)(arg0_m9d770f2bf5cc2a00.getType() == this ? arg0_m9d770f2bf5cc2a00 : null);
   }

   public static <T extends Entity> Consumer<T> appendCustomEntityStackConfig(
      Consumer<T> arg0_m052df20cf9bbe51d, Level arg1_m052df20cf9bbe51d, ItemStack arg2_m052df20cf9bbe51d, @Nullable Player arg3_m052df20cf9bbe51d
   ) {
      CustomData local4_1_m052df20cf9bbe51d = arg2_m052df20cf9bbe51d.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY);
      return !local4_1_m052df20cf9bbe51d.isEmpty()
         ? arg0_m052df20cf9bbe51d.andThen(
            arg3_mc812dd6d0861939a -> updateCustomEntityTag(arg1_m052df20cf9bbe51d, arg3_m052df20cf9bbe51d, arg3_mc812dd6d0861939a, local4_1_m052df20cf9bbe51d)
         )
         : arg0_m052df20cf9bbe51d;
   }

   @Nullable
   public T create(Level arg0_m6efba9758e8f440b, EntitySpawnReason arg1_m6efba9758e8f440b) {
      return !this.isEnabled(arg0_m6efba9758e8f440b.enabledFeatures()) ? null : this.factory.create(this, arg0_m6efba9758e8f440b);
   }

   @Nullable
   public static Entity loadEntityRecursive(
      CompoundTag arg0_m40fd35c692c51b96,
      Level arg1_m40fd35c692c51b96,
      EntitySpawnReason arg2_m40fd35c692c51b96,
      Function<Entity, Entity> arg3_m40fd35c692c51b96
   ) {
      return loadStaticEntity(arg0_m40fd35c692c51b96, arg1_m40fd35c692c51b96, arg2_m40fd35c692c51b96)
         .map(arg3_m40fd35c692c51b96)
         .map(
            arg4_m4bd9da776e72086b -> {
               if (arg0_m40fd35c692c51b96.contains("Passengers", 9)) {
                  ListTag local5_1_m4bd9da776e72086b = arg0_m40fd35c692c51b96.getList("Passengers", 10);

                  for (int local6_2_m4bd9da776e72086b = 0; local6_2_m4bd9da776e72086b < local5_1_m4bd9da776e72086b.size(); local6_2_m4bd9da776e72086b++) {
                     Entity local7_3_m4bd9da776e72086b = loadEntityRecursive(
                        local5_1_m4bd9da776e72086b.getCompound(local6_2_m4bd9da776e72086b),
                        arg1_m40fd35c692c51b96,
                        arg2_m40fd35c692c51b96,
                        arg3_m40fd35c692c51b96
                     );
                     if (local7_3_m4bd9da776e72086b != null) {
                        local7_3_m4bd9da776e72086b.startRiding(arg4_m4bd9da776e72086b, true);
                     }
                  }
               }

               return (Entity)arg4_m4bd9da776e72086b;
            }
         )
         .orElse(null);
   }

   private static EntityType.EntityFactory<net.minecraft.world.entity.vehicle.Raft> raftFactory(Supplier<Item> arg0_me89d71fab57a6a7b) {
      return (arg1_m90a77c04c85f71dc, arg2_m90a77c04c85f71dc) -> new net.minecraft.world.entity.vehicle.Raft(arg1_m90a77c04c85f71dc, arg2_m90a77c04c85f71dc, arg0_me89d71fab57a6a7b);
   }

   @Nullable
   public T spawn(ServerLevel arg0_ma33c05e5383884bf, BlockPos arg1_ma33c05e5383884bf, EntitySpawnReason arg2_ma33c05e5383884bf) {
      return this.spawn(arg0_ma33c05e5383884bf, null, arg1_ma33c05e5383884bf, arg2_ma33c05e5383884bf, false, false);
   }

   @Nullable
   public T create(
      ServerLevel arg0_m95507ef3993a77ea,
      @Nullable Consumer<T> arg1_m95507ef3993a77ea,
      BlockPos arg2_m95507ef3993a77ea,
      EntitySpawnReason arg3_m95507ef3993a77ea,
      boolean arg4_m95507ef3993a77ea,
      boolean arg5_m95507ef3993a77ea
   ) {
      T local7_1_m95507ef3993a77ea = this.create(arg0_m95507ef3993a77ea, arg3_m95507ef3993a77ea);
      if (local7_1_m95507ef3993a77ea == null) {
         return null;
      }

      double local8_3_m95507ef3993a77ea;
      if (arg4_m95507ef3993a77ea) {
         local7_1_m95507ef3993a77ea.setPos(arg2_m95507ef3993a77ea.getX() + 0.5, arg2_m95507ef3993a77ea.getY() + 1, arg2_m95507ef3993a77ea.getZ() + 0.5);
         local8_3_m95507ef3993a77ea = getYOffset(
            arg0_m95507ef3993a77ea, arg2_m95507ef3993a77ea, arg5_m95507ef3993a77ea, local7_1_m95507ef3993a77ea.getBoundingBox()
         );
      } else {
         local8_3_m95507ef3993a77ea = 0.0;
      }

      local7_1_m95507ef3993a77ea.moveTo(
         arg2_m95507ef3993a77ea.getX() + 0.5,
         arg2_m95507ef3993a77ea.getY() + local8_3_m95507ef3993a77ea,
         arg2_m95507ef3993a77ea.getZ() + 0.5,
         Mth.wrapDegrees(arg0_m95507ef3993a77ea.random.nextFloat() * 360.0F),
         0.0F
      );
      if (local7_1_m95507ef3993a77ea instanceof Mob local10_6_m95507ef3993a77ea) {
         local10_6_m95507ef3993a77ea.yHeadRot = local10_6_m95507ef3993a77ea.getYRot();
         local10_6_m95507ef3993a77ea.yBodyRot = local10_6_m95507ef3993a77ea.getYRot();
         local10_6_m95507ef3993a77ea.finalizeSpawn(
            arg0_m95507ef3993a77ea, arg0_m95507ef3993a77ea.getCurrentDifficultyAt(local10_6_m95507ef3993a77ea.blockPosition()), arg3_m95507ef3993a77ea, null
         );
      }

      if (arg1_m95507ef3993a77ea != null) {
         arg1_m95507ef3993a77ea.accept(local7_1_m95507ef3993a77ea);
      }

      return local7_1_m95507ef3993a77ea;
   }

   public boolean canSpawnFarFromPlayer() {
      return this.canSpawnFarFromPlayer;
   }

   private static <T extends Entity> EntityType<T> register(String arg0_mf8a41b0bd4e42942, EntityType.Builder<T> arg1_mf8a41b0bd4e42942) {
      return register(vanillaEntityId(arg0_mf8a41b0bd4e42942), arg1_mf8a41b0bd4e42942);
   }

   public Component getDescription() {
      if (this.description == null) {
         this.description = Component.translatable(this.getDescriptionId());
      }

      return this.description;
   }

   @Deprecated
   public Holder.Reference<EntityType<?>> builtInRegistryHolder() {
      return this.builtInRegistryHolder;
   }

   public boolean is(HolderSet<EntityType<?>> arg0_m89c3ccb56826cd5a) {
      return arg0_m89c3ccb56826cd5a.contains(this.builtInRegistryHolder);
   }

   private static ResourceKey<EntityType<?>> vanillaEntityId(String arg0_m57d1d7bb3f4e6834) {
      return ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.withDefaultNamespace(arg0_m57d1d7bb3f4e6834));
   }

   public static void updateCustomEntityTag(
      Level arg0_m116ce5ada8973f03, @Nullable Player arg1_m116ce5ada8973f03, @Nullable Entity arg2_m116ce5ada8973f03, CustomData arg3_m116ce5ada8973f03
   ) {
      MinecraftServer local4_1_m116ce5ada8973f03 = arg0_m116ce5ada8973f03.getServer();
      if (local4_1_m116ce5ada8973f03 != null && arg2_m116ce5ada8973f03 != null) {
         EntityType<?> local5_2_m116ce5ada8973f03 = arg3_m116ce5ada8973f03.parseEntityType(local4_1_m116ce5ada8973f03.registryAccess(), Registries.ENTITY_TYPE);
         if (arg2_m116ce5ada8973f03.getType() == local5_2_m116ce5ada8973f03
            && (
               arg0_m116ce5ada8973f03.isClientSide
                  || !arg2_m116ce5ada8973f03.getType().onlyOpCanSetNbt()
                  || arg1_m116ce5ada8973f03 != null && local4_1_m116ce5ada8973f03.getPlayerList().isOp(arg1_m116ce5ada8973f03.getGameProfile())
            )) {
            arg3_m116ce5ada8973f03.loadInto(arg2_m116ce5ada8973f03);
         }
      }
   }

   public String getDescriptionId() {
      return this.descriptionId;
   }

   private static <T extends Entity> EntityType<T> register(ResourceKey<EntityType<?>> arg0_mac145ddaf93c2313, EntityType.Builder<T> arg1_mac145ddaf93c2313) {
      return Registry.register(BuiltInRegistries.ENTITY_TYPE, arg0_mac145ddaf93c2313, arg1_mac145ddaf93c2313.build(arg0_mac145ddaf93c2313));
   }

   public boolean trackDeltas() {
      return this != PLAYER
         && this != LLAMA_SPIT
         && this != WITHER
         && this != BAT
         && this != ITEM_FRAME
         && this != GLOW_ITEM_FRAME
         && this != LEASH_KNOT
         && this != PAINTING
         && this != END_CRYSTAL
         && this != EVOKER_FANGS;
   }

   public AABB getSpawnAABB(double arg0_m61fbbd552c770cdf, double arg1_m61fbbd552c770cdf, double arg2_m61fbbd552c770cdf) {
      float local7_1_m61fbbd552c770cdf = this.spawnDimensionsScale * this.getWidth() / 2.0F;
      float local8_2_m61fbbd552c770cdf = this.spawnDimensionsScale * this.getHeight();
      return new AABB(
         arg0_m61fbbd552c770cdf - local7_1_m61fbbd552c770cdf,
         arg1_m61fbbd552c770cdf,
         arg2_m61fbbd552c770cdf - local7_1_m61fbbd552c770cdf,
         arg0_m61fbbd552c770cdf + local7_1_m61fbbd552c770cdf,
         arg1_m61fbbd552c770cdf + local8_2_m61fbbd552c770cdf,
         arg2_m61fbbd552c770cdf + local7_1_m61fbbd552c770cdf
      );
   }

   public EntityDimensions getDimensions() {
      return this.dimensions;
   }

   public static Stream<Entity> loadEntitiesRecursive(
      final List<? extends Tag> arg0_mbe773a5cced72991, final Level arg1_mbe773a5cced72991, final EntitySpawnReason arg2_mbe773a5cced72991
   ) {
      final Spliterator<? extends Tag> local3_1_mbe773a5cced72991 = arg0_mbe773a5cced72991.spliterator();
      return StreamSupport.stream(
         new Spliterator<Entity>() {
            @Override
            public boolean tryAdvance(Consumer<? super Entity> var1) {
               return local3_1_mbe773a5cced72991.tryAdvance(
                  var3 -> EntityType.loadEntityRecursive((CompoundTag)var3, arg1_mbe773a5cced72991, arg2_mbe773a5cced72991, var1xx -> {
                     var1.accept(var1xx);
                     return var1xx;
                  })
               );
            }

            @Override
            public Spliterator<Entity> trySplit() {
               return null;
            }

            @Override
            public int characteristics() {
               return 1297;
            }

            @Override
            public long estimateSize() {
               return arg0_mbe773a5cced72991.size();
            }
         },
         false
      );
   }

   public boolean onlyOpCanSetNbt() {
      return OP_ONLY_CUSTOM_DATA.contains(this);
   }

   public MobCategory getCategory() {
      return this.category;
   }

   public static Optional<EntityType<?>> byString(String arg0_m4a0e6491f3c8ba26) {
      return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(arg0_m4a0e6491f3c8ba26));
   }

   public static <T extends Entity> Consumer<T> appendDefaultStackConfig(
      Consumer<T> arg0_m2894f61934d271ed, Level arg1_m2894f61934d271ed, ItemStack arg2_m2894f61934d271ed, @Nullable Player arg3_m2894f61934d271ed
   ) {
      return appendCustomEntityStackConfig(
         appendCustomNameConfig(arg0_m2894f61934d271ed, arg2_m2894f61934d271ed), arg1_m2894f61934d271ed, arg2_m2894f61934d271ed, arg3_m2894f61934d271ed
      );
   }

   private static EntityType.EntityFactory<net.minecraft.world.entity.vehicle.ChestRaft> chestRaftFactory(Supplier<Item> arg0_m8cba2a91e0f22d26) {
      return (arg1_maec4ff50aff9105a, arg2_maec4ff50aff9105a) -> new net.minecraft.world.entity.vehicle.ChestRaft(arg1_maec4ff50aff9105a, arg2_maec4ff50aff9105a, arg0_m8cba2a91e0f22d26);
   }

   public static Optional<Entity> create(CompoundTag arg0_m3152ea3ea22d59fe, Level arg1_m3152ea3ea22d59fe, EntitySpawnReason arg2_m3152ea3ea22d59fe) {
      return Util.ifElse(
         by(arg0_m3152ea3ea22d59fe).map(arg2_me12956f7ec3a36ae -> arg2_me12956f7ec3a36ae.create(arg1_m3152ea3ea22d59fe, arg2_m3152ea3ea22d59fe)),
         arg1_med231459e22b67b4 -> arg1_med231459e22b67b4.load(arg0_m3152ea3ea22d59fe),
         () -> LOGGER.warn("Skipping Entity with id {}", arg0_m3152ea3ea22d59fe.getString("id"))
      );
   }

   public static <T extends Entity> Consumer<T> appendCustomNameConfig(Consumer<T> arg0_m8cdc64caafee88f4, ItemStack arg1_m8cdc64caafee88f4) {
      Component local2_1_m8cdc64caafee88f4 = arg1_m8cdc64caafee88f4.get(DataComponents.CUSTOM_NAME);
      return local2_1_m8cdc64caafee88f4 != null
         ? arg0_m8cdc64caafee88f4.andThen(arg1_mff3263aae8905174 -> arg1_mff3263aae8905174.setCustomName(local2_1_m8cdc64caafee88f4))
         : arg0_m8cdc64caafee88f4;
   }

   private static EntityType.EntityFactory<net.minecraft.world.entity.vehicle.ChestBoat> chestBoatFactory(Supplier<Item> arg0_m1b601b33c36a379a) {
      return (arg1_m76053cfb6678c42a, arg2_m76053cfb6678c42a) -> new net.minecraft.world.entity.vehicle.ChestBoat(arg1_m76053cfb6678c42a, arg2_m76053cfb6678c42a, arg0_m1b601b33c36a379a);
   }

   public boolean isBlockDangerous(BlockState arg0_m420bd481ace4b30b) {
      if (this.immuneTo.contains(arg0_m420bd481ace4b30b.getBlock())) {
         return false;
      } else {
         return !this.fireImmune && NodeEvaluator.isBurningBlock(arg0_m420bd481ace4b30b)
            ? true
            : arg0_m420bd481ace4b30b.is(Blocks.WITHER_ROSE)
               || arg0_m420bd481ace4b30b.is(Blocks.SWEET_BERRY_BUSH)
               || arg0_m420bd481ace4b30b.is(Blocks.CACTUS)
               || arg0_m420bd481ace4b30b.is(Blocks.POWDER_SNOW);
      }
   }

   public static Optional<EntityType<?>> by(CompoundTag arg0_m9fcdbb568ed8b668) {
      return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(arg0_m9fcdbb568ed8b668.getString("id")));
   }

   @Override
   public String toString() {
      return this.getDescriptionId();
   }

   public int updateInterval() {
      return this.updateInterval;
   }

   public String toShortString() {
      int local1_1_m27a07178efaf175c = this.getDescriptionId().lastIndexOf(46);
      return local1_1_m27a07178efaf175c == -1 ? this.getDescriptionId() : this.getDescriptionId().substring(local1_1_m27a07178efaf175c + 1);
   }

   private static EntityType.EntityFactory<net.minecraft.world.entity.vehicle.Boat> boatFactory(Supplier<Item> arg0_mbbd17557a32c06e3) {
      return (arg1_m8c3e4ee9d20e5a1f, arg2_m8c3e4ee9d20e5a1f) -> new net.minecraft.world.entity.vehicle.Boat(arg1_m8c3e4ee9d20e5a1f, arg2_m8c3e4ee9d20e5a1f, arg0_mbbd17557a32c06e3);
   }

   public float getHeight() {
      return this.dimensions.height();
   }

   @Nullable
   public T spawn(
      ServerLevel arg0_me5664d6436dbbc90,
      @Nullable ItemStack arg1_me5664d6436dbbc90,
      @Nullable Player arg2_me5664d6436dbbc90,
      BlockPos arg3_me5664d6436dbbc90,
      EntitySpawnReason arg4_me5664d6436dbbc90,
      boolean arg5_me5664d6436dbbc90,
      boolean arg6_me5664d6436dbbc90
   ) {
      Consumer<T> local8_1_me5664d6436dbbc90;
      if (arg1_me5664d6436dbbc90 != null) {
         local8_1_me5664d6436dbbc90 = createDefaultStackConfig(arg0_me5664d6436dbbc90, arg1_me5664d6436dbbc90, arg2_me5664d6436dbbc90);
      } else {
         local8_1_me5664d6436dbbc90 = arg0_m42015157caaa72f5 -> {};
      }

      return this.spawn(
         arg0_me5664d6436dbbc90, local8_1_me5664d6436dbbc90, arg3_me5664d6436dbbc90, arg4_me5664d6436dbbc90, arg5_me5664d6436dbbc90, arg6_me5664d6436dbbc90
      );
   }

   @Override
   public Class<? extends Entity> getBaseClass() {
      return Entity.class;
   }

   public static ResourceLocation getKey(EntityType<?> arg0_m252ffe2b4be15942) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(arg0_m252ffe2b4be15942);
   }

   public EntityType(
      EntityType.EntityFactory<T> arg0_m41172295f29860da,
      MobCategory arg1_m41172295f29860da,
      boolean arg2_m41172295f29860da,
      boolean arg3_m41172295f29860da,
      boolean arg4_m41172295f29860da,
      boolean arg5_m41172295f29860da,
      ImmutableSet<Block> arg6_m41172295f29860da,
      EntityDimensions arg7_m41172295f29860da,
      float arg8_m41172295f29860da,
      int arg9_m41172295f29860da,
      int arg10_m41172295f29860da,
      String arg11_m41172295f29860da,
      Optional<ResourceKey<LootTable>> arg12_m41172295f29860da,
      FeatureFlagSet arg13_m41172295f29860da
   ) {
      this.factory = arg0_m41172295f29860da;
      this.category = arg1_m41172295f29860da;
      this.canSpawnFarFromPlayer = arg5_m41172295f29860da;
      this.serialize = arg2_m41172295f29860da;
      this.summon = arg3_m41172295f29860da;
      this.fireImmune = arg4_m41172295f29860da;
      this.immuneTo = arg6_m41172295f29860da;
      this.dimensions = arg7_m41172295f29860da;
      this.spawnDimensionsScale = arg8_m41172295f29860da;
      this.clientTrackingRange = arg9_m41172295f29860da;
      this.updateInterval = arg10_m41172295f29860da;
      this.descriptionId = arg11_m41172295f29860da;
      this.lootTable = arg12_m41172295f29860da;
      this.requiredFeatures = arg13_m41172295f29860da;
   }

   public Optional<ResourceKey<LootTable>> getDefaultLootTable() {
      return this.lootTable;
   }

   private static Optional<Entity> loadStaticEntity(CompoundTag arg0_m38c69885e04a36ca, Level arg1_m38c69885e04a36ca, EntitySpawnReason arg2_m38c69885e04a36ca) {
      try {
         return create(arg0_m38c69885e04a36ca, arg1_m38c69885e04a36ca, arg2_m38c69885e04a36ca);
      } catch (RuntimeException local3_3_m38c69885e04a36ca) {
         LOGGER.warn("Exception loading entity: ", local3_3_m38c69885e04a36ca);
         return Optional.empty();
      }
   }

   public boolean canSummon() {
      return this.summon;
   }

   @Nullable
   public T spawn(
      ServerLevel arg0_mb0cc1c36da9fe6be,
      @Nullable Consumer<T> arg1_mb0cc1c36da9fe6be,
      BlockPos arg2_mb0cc1c36da9fe6be,
      EntitySpawnReason arg3_mb0cc1c36da9fe6be,
      boolean arg4_mb0cc1c36da9fe6be,
      boolean arg5_mb0cc1c36da9fe6be
   ) {
      T local7_1_mb0cc1c36da9fe6be = this.create(
         arg0_mb0cc1c36da9fe6be, arg1_mb0cc1c36da9fe6be, arg2_mb0cc1c36da9fe6be, arg3_mb0cc1c36da9fe6be, arg4_mb0cc1c36da9fe6be, arg5_mb0cc1c36da9fe6be
      );
      if (local7_1_mb0cc1c36da9fe6be != null) {
         arg0_mb0cc1c36da9fe6be.addFreshEntityWithPassengers(local7_1_mb0cc1c36da9fe6be);
         if (local7_1_mb0cc1c36da9fe6be instanceof Mob local8_2_mb0cc1c36da9fe6be) {
            local8_2_mb0cc1c36da9fe6be.playAmbientSound();
         }
      }

      return local7_1_mb0cc1c36da9fe6be;
   }

   public int clientTrackingRange() {
      return this.clientTrackingRange;
   }

   @Override
   public FeatureFlagSet requiredFeatures() {
      return this.requiredFeatures;
   }

   public boolean canSerialize() {
      return this.serialize;
   }

   public static <T extends Entity> Consumer<T> createDefaultStackConfig(
      Level arg0_m980f0be24413291e, ItemStack arg1_m980f0be24413291e, @Nullable Player arg2_m980f0be24413291e
   ) {
      return appendDefaultStackConfig(arg0_mbec8403cbacecca2 -> {}, arg0_m980f0be24413291e, arg1_m980f0be24413291e, arg2_m980f0be24413291e);
   }

   public static class Builder<T extends Entity> {
      private final EntityType.EntityFactory<T> factory;
      private final MobCategory category;
      private ImmutableSet<Block> immuneTo = ImmutableSet.of();
      private boolean serialize = true;
      private boolean summon = true;
      private boolean fireImmune;
      private boolean canSpawnFarFromPlayer;
      private int clientTrackingRange = 5;
      private int updateInterval = 3;
      private EntityDimensions dimensions = EntityDimensions.scalable(0.6F, 1.8F);
      private float spawnDimensionsScale = 1.0F;
      private EntityAttachments.Builder attachments = EntityAttachments.builder();
      private FeatureFlagSet requiredFeatures = FeatureFlags.VANILLA_SET;
      private DependantName<EntityType<?>, Optional<ResourceKey<LootTable>>> lootTable = arg0_m9771058ef1997271 -> Optional.of(
         ResourceKey.create(Registries.LOOT_TABLE, arg0_m9771058ef1997271.location().withPrefix("entities/"))
      );
      private DependantName<EntityType<?>, String> descriptionId = arg0_m2dec825ac044e5fa -> Util.makeDescriptionId("entity", arg0_m2dec825ac044e5fa.location());

      public EntityType.Builder<T> immuneTo(Block... arg0_m67f0891174af7ecd) {
         this.immuneTo = ImmutableSet.copyOf(arg0_m67f0891174af7ecd);
         return this;
      }

      public EntityType.Builder<T> noSummon() {
         this.summon = false;
         return this;
      }

      private Builder(EntityType.EntityFactory<T> arg0_mc094fd640a464553, MobCategory arg1_mc094fd640a464553) {
         this.factory = arg0_mc094fd640a464553;
         this.category = arg1_mc094fd640a464553;
         this.canSpawnFarFromPlayer = arg1_mc094fd640a464553 == MobCategory.CREATURE || arg1_mc094fd640a464553 == MobCategory.MISC;
      }

      public EntityType.Builder<T> noSave() {
         this.serialize = false;
         return this;
      }

      public EntityType.Builder<T> updateInterval(int arg0_mabcfc099ef1a8c2a) {
         this.updateInterval = arg0_mabcfc099ef1a8c2a;
         return this;
      }

      public EntityType.Builder<T> canSpawnFarFromPlayer() {
         this.canSpawnFarFromPlayer = true;
         return this;
      }

      public EntityType.Builder<T> passengerAttachments(Vec3... arg0_m1eda9039590f9ec2) {
         for (Vec3 local5_2_m1eda9039590f9ec2 : arg0_m1eda9039590f9ec2) {
            this.attachments = this.attachments.attach(EntityAttachment.PASSENGER, local5_2_m1eda9039590f9ec2);
         }

         return this;
      }

      public EntityType<T> build(ResourceKey<EntityType<?>> arg0_mef6cc30d916abc0b) {
         if (this.serialize) {
            Util.fetchChoiceType(References.ENTITY_TREE, arg0_mef6cc30d916abc0b.location().toString());
         }

         return new EntityType<>(
            this.factory,
            this.category,
            this.serialize,
            this.summon,
            this.fireImmune,
            this.canSpawnFarFromPlayer,
            this.immuneTo,
            this.dimensions.withAttachments(this.attachments),
            this.spawnDimensionsScale,
            this.clientTrackingRange,
            this.updateInterval,
            this.descriptionId.get(arg0_mef6cc30d916abc0b),
            this.lootTable.get(arg0_mef6cc30d916abc0b),
            this.requiredFeatures
         );
      }

      public EntityType.Builder<T> nameTagOffset(float arg0_m9bbdfd45c02c8bcf) {
         return this.attach(EntityAttachment.NAME_TAG, 0.0F, arg0_m9bbdfd45c02c8bcf, 0.0F);
      }

      public EntityType.Builder<T> fireImmune() {
         this.fireImmune = true;
         return this;
      }

      public EntityType.Builder<T> noLootTable() {
         this.lootTable = DependantName.fixed(Optional.empty());
         return this;
      }

      public EntityType.Builder<T> clientTrackingRange(int arg0_m25cc18b130102923) {
         this.clientTrackingRange = arg0_m25cc18b130102923;
         return this;
      }

      public EntityType.Builder<T> spawnDimensionsScale(float arg0_m5276201954408959) {
         this.spawnDimensionsScale = arg0_m5276201954408959;
         return this;
      }

      public EntityType.Builder<T> vehicleAttachment(Vec3 arg0_m8b01162b61aa7b41) {
         return this.attach(EntityAttachment.VEHICLE, arg0_m8b01162b61aa7b41);
      }

      public static <T extends Entity> EntityType.Builder<T> createNothing(MobCategory arg0_mdc9ae4da133f7875) {
         return new EntityType.Builder<>((arg0_mc58290345c55277a, arg1_mc58290345c55277a) -> null, arg0_mdc9ae4da133f7875);
      }

      public EntityType.Builder<T> sized(float arg0_mc2c9f625675dc6f0, float arg1_mc2c9f625675dc6f0) {
         this.dimensions = EntityDimensions.scalable(arg0_mc2c9f625675dc6f0, arg1_mc2c9f625675dc6f0);
         return this;
      }

      public static <T extends Entity> EntityType.Builder<T> of(EntityType.EntityFactory<T> arg0_mfc3aabb6262cbcd4, MobCategory arg1_mfc3aabb6262cbcd4) {
         return new EntityType.Builder<>(arg0_mfc3aabb6262cbcd4, arg1_mfc3aabb6262cbcd4);
      }

      public EntityType.Builder<T> ridingOffset(float arg0_m21d433b3f1c309c2) {
         return this.attach(EntityAttachment.VEHICLE, 0.0F, -arg0_m21d433b3f1c309c2, 0.0F);
      }

      public EntityType.Builder<T> requiredFeatures(FeatureFlag... arg0_m9c49c7f514303f3a) {
         this.requiredFeatures = FeatureFlags.REGISTRY.subset(arg0_m9c49c7f514303f3a);
         return this;
      }

      public EntityType.Builder<T> attach(EntityAttachment arg0_m26767875c8e7a8df, Vec3 arg1_m26767875c8e7a8df) {
         this.attachments = this.attachments.attach(arg0_m26767875c8e7a8df, arg1_m26767875c8e7a8df);
         return this;
      }

      public EntityType.Builder<T> passengerAttachments(float... arg0_m3d6c9d33b6118cb3) {
         for (float local5_2_m3d6c9d33b6118cb3 : arg0_m3d6c9d33b6118cb3) {
            this.attachments = this.attachments.attach(EntityAttachment.PASSENGER, 0.0F, local5_2_m3d6c9d33b6118cb3, 0.0F);
         }

         return this;
      }

      public EntityType.Builder<T> attach(
         EntityAttachment arg0_m528981c650fa8035, float arg1_m528981c650fa8035, float arg2_m528981c650fa8035, float arg3_m528981c650fa8035
      ) {
         this.attachments = this.attachments.attach(arg0_m528981c650fa8035, arg1_m528981c650fa8035, arg2_m528981c650fa8035, arg3_m528981c650fa8035);
         return this;
      }

      public EntityType.Builder<T> eyeHeight(float arg0_m8db0e73733c19096) {
         this.dimensions = this.dimensions.withEyeHeight(arg0_m8db0e73733c19096);
         return this;
      }
   }

   @FunctionalInterface
   public interface EntityFactory<T extends Entity> {
      T create(EntityType<T> var1, Level var2);
   }
}
