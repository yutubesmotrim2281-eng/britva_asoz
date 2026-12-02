package britva.client.audio.equalizer;

public record EqualizerPreset(String name, EqualizerProfile profile, boolean builtin) {
   public static EqualizerPreset of(String name, EqualizerProfile profile, boolean builtin) {
      EqualizerProfile normalizedProfile = profile == null ? EqualizerProfile.createDefault() : profile.copy();
      normalizedProfile.normalize();
      return new EqualizerPreset(name == null ? "" : name.trim(), normalizedProfile, builtin);
   }

   public static EqualizerPreset user(String name, EqualizerProfile profile) {
      return of(name, profile, false);
   }
}
