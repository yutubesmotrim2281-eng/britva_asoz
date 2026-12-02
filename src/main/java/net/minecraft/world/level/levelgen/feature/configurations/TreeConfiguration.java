package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;

public class TreeConfiguration implements FeatureConfiguration {
   public static final Codec<TreeConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_ma1ccf5c728d42ff6 -> arg0_ma1ccf5c728d42ff6.group(
            BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(arg0_m8a528d577464a8b0 -> arg0_m8a528d577464a8b0.trunkProvider),
            TrunkPlacer.CODEC.fieldOf("trunk_placer").forGetter(arg0_me5835b587a9490c1 -> arg0_me5835b587a9490c1.trunkPlacer),
            BlockStateProvider.CODEC.fieldOf("foliage_provider").forGetter(arg0_mefaed794e2c98600 -> arg0_mefaed794e2c98600.foliageProvider),
            FoliagePlacer.CODEC.fieldOf("foliage_placer").forGetter(arg0_m27c7b12bf02a337e -> arg0_m27c7b12bf02a337e.foliagePlacer),
            RootPlacer.CODEC.optionalFieldOf("root_placer").forGetter(arg0_mba0d2e1f9d10fd7a -> arg0_mba0d2e1f9d10fd7a.rootPlacer),
            BlockStateProvider.CODEC.fieldOf("dirt_provider").forGetter(arg0_m28fc2944f76dfe1e -> arg0_m28fc2944f76dfe1e.dirtProvider),
            FeatureSize.CODEC.fieldOf("minimum_size").forGetter(arg0_m187b50c71a4e3b63 -> arg0_m187b50c71a4e3b63.minimumSize),
            TreeDecorator.CODEC.listOf().fieldOf("decorators").forGetter(arg0_m73a0cb1fa349be03 -> arg0_m73a0cb1fa349be03.decorators),
            Codec.BOOL.fieldOf("ignore_vines").orElse(false).forGetter(arg0_m81bd8f869eadf5af -> arg0_m81bd8f869eadf5af.ignoreVines),
            Codec.BOOL.fieldOf("force_dirt").orElse(false).forGetter(arg0_m8bd39b032649eef2 -> arg0_m8bd39b032649eef2.forceDirt)
         )
         .apply(arg0_ma1ccf5c728d42ff6, TreeConfiguration::new)
   );
   public final BlockStateProvider trunkProvider;
   public final BlockStateProvider dirtProvider;
   public final TrunkPlacer trunkPlacer;
   public final BlockStateProvider foliageProvider;
   public final FoliagePlacer foliagePlacer;
   public final Optional<RootPlacer> rootPlacer;
   public final FeatureSize minimumSize;
   public final List<TreeDecorator> decorators;
   public final boolean ignoreVines;
   public final boolean forceDirt;

   protected TreeConfiguration(
      BlockStateProvider arg0_m537c7b393f310489,
      TrunkPlacer arg1_m537c7b393f310489,
      BlockStateProvider arg2_m537c7b393f310489,
      FoliagePlacer arg3_m537c7b393f310489,
      Optional<RootPlacer> arg4_m537c7b393f310489,
      BlockStateProvider arg5_m537c7b393f310489,
      FeatureSize arg6_m537c7b393f310489,
      List<TreeDecorator> arg7_m537c7b393f310489,
      boolean arg8_m537c7b393f310489,
      boolean arg9_m537c7b393f310489
   ) {
      this.trunkProvider = arg0_m537c7b393f310489;
      this.trunkPlacer = arg1_m537c7b393f310489;
      this.foliageProvider = arg2_m537c7b393f310489;
      this.foliagePlacer = arg3_m537c7b393f310489;
      this.rootPlacer = arg4_m537c7b393f310489;
      this.dirtProvider = arg5_m537c7b393f310489;
      this.minimumSize = arg6_m537c7b393f310489;
      this.decorators = arg7_m537c7b393f310489;
      this.ignoreVines = arg8_m537c7b393f310489;
      this.forceDirt = arg9_m537c7b393f310489;
   }

   public static class TreeConfigurationBuilder {
      public final BlockStateProvider trunkProvider;
      private final TrunkPlacer trunkPlacer;
      public final BlockStateProvider foliageProvider;
      private final FoliagePlacer foliagePlacer;
      private final Optional<RootPlacer> rootPlacer;
      private BlockStateProvider dirtProvider;
      private final FeatureSize minimumSize;
      private List<TreeDecorator> decorators = ImmutableList.of();
      private boolean ignoreVines;
      private boolean forceDirt;

      public TreeConfiguration build() {
         return new TreeConfiguration(
            this.trunkProvider,
            this.trunkPlacer,
            this.foliageProvider,
            this.foliagePlacer,
            this.rootPlacer,
            this.dirtProvider,
            this.minimumSize,
            this.decorators,
            this.ignoreVines,
            this.forceDirt
         );
      }

      public TreeConfiguration.TreeConfigurationBuilder forceDirt() {
         this.forceDirt = true;
         return this;
      }

      public TreeConfiguration.TreeConfigurationBuilder dirt(BlockStateProvider var1) {
         this.dirtProvider = var1;
         return this;
      }

      public TreeConfiguration.TreeConfigurationBuilder decorators(List<TreeDecorator> var1) {
         this.decorators = var1;
         return this;
      }

      public TreeConfigurationBuilder(BlockStateProvider var1, TrunkPlacer var2, BlockStateProvider var3, FoliagePlacer var4, FeatureSize var5) {
         this(var1, var2, var3, var4, Optional.empty(), var5);
      }

      public TreeConfiguration.TreeConfigurationBuilder ignoreVines() {
         this.ignoreVines = true;
         return this;
      }

      public TreeConfigurationBuilder(
         BlockStateProvider var1, TrunkPlacer var2, BlockStateProvider var3, FoliagePlacer var4, Optional<RootPlacer> var5, FeatureSize var6
      ) {
         this.trunkProvider = var1;
         this.trunkPlacer = var2;
         this.foliageProvider = var3;
         this.dirtProvider = BlockStateProvider.simple(Blocks.DIRT);
         this.foliagePlacer = var4;
         this.rootPlacer = var5;
         this.minimumSize = var6;
      }
   }
}
