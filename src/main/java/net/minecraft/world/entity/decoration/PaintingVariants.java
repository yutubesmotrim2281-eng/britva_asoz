package net.minecraft.world.entity.decoration;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class PaintingVariants {
   public static final ResourceKey<PaintingVariant> KEBAB = create("kebab");
   public static final ResourceKey<PaintingVariant> AZTEC = create("aztec");
   public static final ResourceKey<PaintingVariant> ALBAN = create("alban");
   public static final ResourceKey<PaintingVariant> AZTEC2 = create("aztec2");
   public static final ResourceKey<PaintingVariant> BOMB = create("bomb");
   public static final ResourceKey<PaintingVariant> PLANT = create("plant");
   public static final ResourceKey<PaintingVariant> WASTELAND = create("wasteland");
   public static final ResourceKey<PaintingVariant> POOL = create("pool");
   public static final ResourceKey<PaintingVariant> COURBET = create("courbet");
   public static final ResourceKey<PaintingVariant> SEA = create("sea");
   public static final ResourceKey<PaintingVariant> SUNSET = create("sunset");
   public static final ResourceKey<PaintingVariant> CREEBET = create("creebet");
   public static final ResourceKey<PaintingVariant> WANDERER = create("wanderer");
   public static final ResourceKey<PaintingVariant> GRAHAM = create("graham");
   public static final ResourceKey<PaintingVariant> MATCH = create("match");
   public static final ResourceKey<PaintingVariant> BUST = create("bust");
   public static final ResourceKey<PaintingVariant> STAGE = create("stage");
   public static final ResourceKey<PaintingVariant> VOID = create("void");
   public static final ResourceKey<PaintingVariant> SKULL_AND_ROSES = create("skull_and_roses");
   public static final ResourceKey<PaintingVariant> WITHER = create("wither");
   public static final ResourceKey<PaintingVariant> FIGHTERS = create("fighters");
   public static final ResourceKey<PaintingVariant> POINTER = create("pointer");
   public static final ResourceKey<PaintingVariant> PIGSCENE = create("pigscene");
   public static final ResourceKey<PaintingVariant> BURNING_SKULL = create("burning_skull");
   public static final ResourceKey<PaintingVariant> SKELETON = create("skeleton");
   public static final ResourceKey<PaintingVariant> DONKEY_KONG = create("donkey_kong");
   public static final ResourceKey<PaintingVariant> EARTH = create("earth");
   public static final ResourceKey<PaintingVariant> WIND = create("wind");
   public static final ResourceKey<PaintingVariant> WATER = create("water");
   public static final ResourceKey<PaintingVariant> FIRE = create("fire");
   public static final ResourceKey<PaintingVariant> BAROQUE = create("baroque");
   public static final ResourceKey<PaintingVariant> HUMBLE = create("humble");
   public static final ResourceKey<PaintingVariant> MEDITATIVE = create("meditative");
   public static final ResourceKey<PaintingVariant> PRAIRIE_RIDE = create("prairie_ride");
   public static final ResourceKey<PaintingVariant> UNPACKED = create("unpacked");
   public static final ResourceKey<PaintingVariant> BACKYARD = create("backyard");
   public static final ResourceKey<PaintingVariant> BOUQUET = create("bouquet");
   public static final ResourceKey<PaintingVariant> CAVEBIRD = create("cavebird");
   public static final ResourceKey<PaintingVariant> CHANGING = create("changing");
   public static final ResourceKey<PaintingVariant> COTAN = create("cotan");
   public static final ResourceKey<PaintingVariant> ENDBOSS = create("endboss");
   public static final ResourceKey<PaintingVariant> FERN = create("fern");
   public static final ResourceKey<PaintingVariant> FINDING = create("finding");
   public static final ResourceKey<PaintingVariant> LOWMIST = create("lowmist");
   public static final ResourceKey<PaintingVariant> ORB = create("orb");
   public static final ResourceKey<PaintingVariant> OWLEMONS = create("owlemons");
   public static final ResourceKey<PaintingVariant> PASSAGE = create("passage");
   public static final ResourceKey<PaintingVariant> POND = create("pond");
   public static final ResourceKey<PaintingVariant> SUNFLOWERS = create("sunflowers");
   public static final ResourceKey<PaintingVariant> TIDES = create("tides");

   public static void bootstrap(BootstrapContext<PaintingVariant> arg0_me6b57b65021ab870) {
      register(arg0_me6b57b65021ab870, KEBAB, 1, 1);
      register(arg0_me6b57b65021ab870, AZTEC, 1, 1);
      register(arg0_me6b57b65021ab870, ALBAN, 1, 1);
      register(arg0_me6b57b65021ab870, AZTEC2, 1, 1);
      register(arg0_me6b57b65021ab870, BOMB, 1, 1);
      register(arg0_me6b57b65021ab870, PLANT, 1, 1);
      register(arg0_me6b57b65021ab870, WASTELAND, 1, 1);
      register(arg0_me6b57b65021ab870, POOL, 2, 1);
      register(arg0_me6b57b65021ab870, COURBET, 2, 1);
      register(arg0_me6b57b65021ab870, SEA, 2, 1);
      register(arg0_me6b57b65021ab870, SUNSET, 2, 1);
      register(arg0_me6b57b65021ab870, CREEBET, 2, 1);
      register(arg0_me6b57b65021ab870, WANDERER, 1, 2);
      register(arg0_me6b57b65021ab870, GRAHAM, 1, 2);
      register(arg0_me6b57b65021ab870, MATCH, 2, 2);
      register(arg0_me6b57b65021ab870, BUST, 2, 2);
      register(arg0_me6b57b65021ab870, STAGE, 2, 2);
      register(arg0_me6b57b65021ab870, VOID, 2, 2);
      register(arg0_me6b57b65021ab870, SKULL_AND_ROSES, 2, 2);
      register(arg0_me6b57b65021ab870, WITHER, 2, 2, false);
      register(arg0_me6b57b65021ab870, FIGHTERS, 4, 2);
      register(arg0_me6b57b65021ab870, POINTER, 4, 4);
      register(arg0_me6b57b65021ab870, PIGSCENE, 4, 4);
      register(arg0_me6b57b65021ab870, BURNING_SKULL, 4, 4);
      register(arg0_me6b57b65021ab870, SKELETON, 4, 3);
      register(arg0_me6b57b65021ab870, EARTH, 2, 2, false);
      register(arg0_me6b57b65021ab870, WIND, 2, 2, false);
      register(arg0_me6b57b65021ab870, WATER, 2, 2, false);
      register(arg0_me6b57b65021ab870, FIRE, 2, 2, false);
      register(arg0_me6b57b65021ab870, DONKEY_KONG, 4, 3);
      register(arg0_me6b57b65021ab870, BAROQUE, 2, 2);
      register(arg0_me6b57b65021ab870, HUMBLE, 2, 2);
      register(arg0_me6b57b65021ab870, MEDITATIVE, 1, 1);
      register(arg0_me6b57b65021ab870, PRAIRIE_RIDE, 1, 2);
      register(arg0_me6b57b65021ab870, UNPACKED, 4, 4);
      register(arg0_me6b57b65021ab870, BACKYARD, 3, 4);
      register(arg0_me6b57b65021ab870, BOUQUET, 3, 3);
      register(arg0_me6b57b65021ab870, CAVEBIRD, 3, 3);
      register(arg0_me6b57b65021ab870, CHANGING, 4, 2);
      register(arg0_me6b57b65021ab870, COTAN, 3, 3);
      register(arg0_me6b57b65021ab870, ENDBOSS, 3, 3);
      register(arg0_me6b57b65021ab870, FERN, 3, 3);
      register(arg0_me6b57b65021ab870, FINDING, 4, 2);
      register(arg0_me6b57b65021ab870, LOWMIST, 4, 2);
      register(arg0_me6b57b65021ab870, ORB, 4, 4);
      register(arg0_me6b57b65021ab870, OWLEMONS, 3, 3);
      register(arg0_me6b57b65021ab870, PASSAGE, 4, 2);
      register(arg0_me6b57b65021ab870, POND, 3, 4);
      register(arg0_me6b57b65021ab870, SUNFLOWERS, 3, 3);
      register(arg0_me6b57b65021ab870, TIDES, 3, 3);
   }

   private static void register(
      BootstrapContext<PaintingVariant> arg0_mf292875a144a4262,
      ResourceKey<PaintingVariant> arg1_mf292875a144a4262,
      int arg2_mf292875a144a4262,
      int arg3_mf292875a144a4262
   ) {
      register(arg0_mf292875a144a4262, arg1_mf292875a144a4262, arg2_mf292875a144a4262, arg3_mf292875a144a4262, true);
   }

   private static ResourceKey<PaintingVariant> create(String arg0_mfc704782432fb172) {
      return ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.withDefaultNamespace(arg0_mfc704782432fb172));
   }

   private static void register(
      BootstrapContext<PaintingVariant> arg0_me5f7de50addd4a4a,
      ResourceKey<PaintingVariant> arg1_me5f7de50addd4a4a,
      int arg2_me5f7de50addd4a4a,
      int arg3_me5f7de50addd4a4a,
      boolean arg4_me5f7de50addd4a4a
   ) {
      arg0_me5f7de50addd4a4a.register(
         arg1_me5f7de50addd4a4a,
         new PaintingVariant(
            arg2_me5f7de50addd4a4a,
            arg3_me5f7de50addd4a4a,
            arg1_me5f7de50addd4a4a.location(),
            Optional.of(Component.translatable(arg1_me5f7de50addd4a4a.location().toLanguageKey("painting", "title")).withStyle(ChatFormatting.YELLOW)),
            arg4_me5f7de50addd4a4a
               ? Optional.of(Component.translatable(arg1_me5f7de50addd4a4a.location().toLanguageKey("painting", "author")).withStyle(ChatFormatting.GRAY))
               : Optional.empty()
         )
      );
   }
}
