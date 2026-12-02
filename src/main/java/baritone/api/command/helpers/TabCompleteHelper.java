package baritone.api.command.helpers;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import baritone.api.command.manager.ICommandManager;
import baritone.api.utils.SettingsUtil;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

public class TabCompleteHelper {
   private Stream<String> stream;

   public TabCompleteHelper append(String... arg0_m0643a3563f513816) {
      return this.append(Stream.of(arg0_m0643a3563f513816));
   }

   public TabCompleteHelper addToggleableSettings() {
      return this.append(
         BaritoneAPI.getSettings().getAllValuesByType(Boolean.class).stream().map(Settings.Setting::getName).sorted(String.CASE_INSENSITIVE_ORDER)
      );
   }

   public TabCompleteHelper filterPrefix(String arg0_m0167b52be6f37bd8) {
      return this.filter(arg1_m9f83064c5248228b -> arg1_m9f83064c5248228b.toLowerCase(Locale.US).startsWith(arg0_m0167b52be6f37bd8.toLowerCase(Locale.US)));
   }

   public TabCompleteHelper filterPrefixNamespaced(String arg0_m859e8b36edcebad1) {
      ResourceLocation local2_1_m859e8b36edcebad1 = ResourceLocation.tryParse(arg0_m859e8b36edcebad1);
      if (local2_1_m859e8b36edcebad1 == null) {
         this.stream = Stream.empty();
         return this;
      } else {
         return this.filterPrefix(local2_1_m859e8b36edcebad1.toString());
      }
   }

   public TabCompleteHelper prepend(String... arg0_m8912c4306b4d707e) {
      return this.prepend(Stream.of(arg0_m8912c4306b4d707e));
   }

   public TabCompleteHelper prepend(Stream<String> arg0_m4fbb931bba0701a0) {
      this.stream = Stream.concat(arg0_m4fbb931bba0701a0, this.stream);
      return this;
   }

   public TabCompleteHelper addSettings() {
      return this.append(
         BaritoneAPI.getSettings()
            .allSettings
            .stream()
            .filter(arg0_m1d62b620d2946aeb -> !arg0_m1d62b620d2946aeb.isJavaOnly())
            .map(Settings.Setting::getName)
            .sorted(String.CASE_INSENSITIVE_ORDER)
      );
   }

   public TabCompleteHelper addModifiedSettings() {
      return this.append(SettingsUtil.modifiedSettings(BaritoneAPI.getSettings()).stream().map(Settings.Setting::getName).sorted(String.CASE_INSENSITIVE_ORDER));
   }

   public TabCompleteHelper() {
      this.stream = Stream.empty();
   }

   public TabCompleteHelper sortAlphabetically() {
      return this.sort(String.CASE_INSENSITIVE_ORDER);
   }

   public TabCompleteHelper(String[] arg0_m0e9ad97229afcb99) {
      this.stream = Stream.of(arg0_m0e9ad97229afcb99);
   }

   public TabCompleteHelper(List<String> arg0_me180dcc5e51230c8) {
      this.stream = arg0_me180dcc5e51230c8.stream();
   }

   public String[] build() {
      return this.stream.toArray(String[]::new);
   }

   public TabCompleteHelper prepend(Class<? extends Enum<?>> arg0_m6868c76a695ba29e) {
      return this.prepend(Stream.of(arg0_m6868c76a695ba29e.getEnumConstants()).map(Enum::name).map(String::toLowerCase));
   }

   public Stream<String> stream() {
      return this.stream;
   }

   public TabCompleteHelper filter(Predicate<String> arg0_mc06596d194fd3371) {
      this.stream = this.stream.filter(arg0_mc06596d194fd3371);
      return this;
   }

   public TabCompleteHelper addCommands(ICommandManager arg0_m44de607a4b7b4de2) {
      return this.append(
         arg0_m44de607a4b7b4de2.getRegistry().descendingStream().flatMap(arg0_m113cc9885b3fe440 -> arg0_m113cc9885b3fe440.getNames().stream()).distinct()
      );
   }

   public TabCompleteHelper append(Class<? extends Enum<?>> arg0_m4e51f69f1f3a5e9f) {
      return this.append(Stream.of(arg0_m4e51f69f1f3a5e9f.getEnumConstants()).map(Enum::name).map(String::toLowerCase));
   }

   public TabCompleteHelper sort(Comparator<String> arg0_mc95c7516b8dd3c25) {
      this.stream = this.stream.sorted(arg0_mc95c7516b8dd3c25);
      return this;
   }

   public TabCompleteHelper append(Stream<String> arg0_mbfc41549bfd05922) {
      this.stream = Stream.concat(this.stream, arg0_mbfc41549bfd05922);
      return this;
   }

   public TabCompleteHelper map(Function<String, String> arg0_m40979ac80856b1e9) {
      this.stream = this.stream.map(arg0_m40979ac80856b1e9);
      return this;
   }
}
