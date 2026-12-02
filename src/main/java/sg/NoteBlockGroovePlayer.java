package sg;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class NoteBlockGroovePlayer {
   private static final int ЬП = 16;
   private static final int Ьэ = -1;
   private static final int Ь1 = 1;
   private static final int ЬО = 2;
   private static final int Ьз = 3;
   private static final boolean[] EVERY_STEP_HAT = new boolean[]{
      true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true
   };
   private static final boolean[] OFFBEAT_HAT = new boolean[]{false, true, false, true, false, true, false, true, false, true, false, true, false, true, false, true};
   private static final boolean[] QUARTER_OFFSET_HAT = new boolean[]{false, false, true, false, false, false, true, false, false, false, true, false, false, false, true, false};
   private static final sg.NoteBlockGroovePlayer.Groove[] GROOVES = new sg.NoteBlockGroovePlayer.Groove[]{
      new sg.NoteBlockGroovePlayer.Groove(
         SoundEvents.NOTE_BLOCK_BIT.value(),
         SoundEvents.NOTE_BLOCK_BASS.value(),
         sg.NoteBlockGroovePlayer.BIT_LEAD_VOLUME,
         new int[]{0, -1, 0, -1, 7, -1, 0, -1, 5, -1, 5, -1, 3, -1, 7, -1},
         new int[]{12, -1, -1, 15, -1, -1, 19, -1, 17, -1, -1, 15, -1, -1, 12, -1},
         new int[]{1, 0, 1, 0, 3, 0, 1, 0, 1, 0, 1, 0, 3, 0, 1, 0},
         OFFBEAT_HAT
      ),
      new sg.NoteBlockGroovePlayer.Groove(
         SoundEvents.NOTE_BLOCK_HARP.value(),
         SoundEvents.NOTE_BLOCK_BASS.value(),
         sg.NoteBlockGroovePlayer.HARP_LEAD_VOLUME,
         new int[]{0, -1, -1, 5, -1, -1, 7, -1, 3, -1, -1, 7, -1, -1, 5, -1},
         new int[]{12, 16, 19, 16, 12, 16, 19, 16, 14, 17, 21, 17, 14, 17, 21, 17},
         new int[]{1, 0, 0, 1, 2, 0, 0, 1, 1, 0, 0, 1, 2, 0, 1, 0},
         EVERY_STEP_HAT
      ),
      new sg.NoteBlockGroovePlayer.Groove(
         SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(),
         SoundEvents.NOTE_BLOCK_BASS.value(),
         sg.NoteBlockGroovePlayer.DIDGERIDOO_LEAD_VOLUME,
         new int[]{0, 0, -1, 0, 3, 3, -1, 3, 0, 0, -1, 0, 5, 5, -1, 5},
         new int[]{0, -1, -1, -1, -1, -1, -1, -1, 3, -1, -1, -1, -1, -1, -1, -1},
         new int[]{1, 0, 1, 0, 2, 0, 1, 0, 1, 0, 1, 0, 2, 0, 1, 1},
         QUARTER_OFFSET_HAT
      ),
      new sg.NoteBlockGroovePlayer.Groove(
         SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value(),
         SoundEvents.NOTE_BLOCK_BASS.value(),
         sg.NoteBlockGroovePlayer.XYLOPHONE_LEAD_VOLUME,
         new int[]{0, 0, 7, 0, 5, 5, 0, 3, 0, 0, 7, 0, 3, 3, 5, 7},
         new int[]{24, -1, 22, -1, 24, -1, 19, -1, 22, -1, 24, -1, 19, -1, 17, -1},
         new int[]{1, 1, 2, 1, 1, 1, 2, 1, 1, 1, 2, 1, 1, 2, 1, 2},
         EVERY_STEP_HAT
      ),
      new sg.NoteBlockGroovePlayer.Groove(
         SoundEvents.NOTE_BLOCK_PLING.value(),
         SoundEvents.NOTE_BLOCK_BASS.value(),
         sg.NoteBlockGroovePlayer.PLING_LEAD_VOLUME,
         new int[]{0, 0, 0, 7, 5, 5, 5, 3, 0, 0, 0, 7, 3, 3, 5, 7},
         new int[]{24, 19, 22, 17, 24, 21, 19, 22, 17, 24, 19, 21, 22, 17, 19, 24},
         new int[]{1, 0, 2, 1, 1, 0, 2, 0, 1, 1, 2, 0, 1, 2, 1, 2},
         EVERY_STEP_HAT
      )
   };
   private int stepIndex;
   private int ticksUntilNextStep;
   private static final float BASS_DRUM_VOLUME = 0.9F;
   private static final float SNARE_VOLUME = 0.7F;
   private static final float HAT_VOLUME = 0.25F;
   private static final float BASS_VOLUME = 0.8F;
   private static final float SUCCESS_ROOT_VOLUME = 0.8F;
   private static final float SUCCESS_THIRD_VOLUME = 0.8F;
   private static final float SUCCESS_FIFTH_VOLUME = 0.8F;
   private static final float SUCCESS_OCTAVE_VOLUME = 0.8F;
   private static final float FAILURE_SNARE_VOLUME = 0.8F;
   private static final double PITCH_RATIO_BASE = 2.0;
   private static final double SEMITONES_PER_OCTAVE = 12.0;
   private static final float BIT_LEAD_VOLUME = 0.45F;
   private static final float HARP_LEAD_VOLUME = 0.4F;
   private static final float DIDGERIDOO_LEAD_VOLUME = 0.55F;
   private static final float XYLOPHONE_LEAD_VOLUME = 0.35F;
   private static final float PLING_LEAD_VOLUME = 0.35F;

   public void playResult(LocalPlayer player, boolean success) {
      if (player != null) {
         if (success) {
            this.playNote(player, SoundEvents.NOTE_BLOCK_BIT.value(), SUCCESS_ROOT_VOLUME, 12);
            this.playNote(player, SoundEvents.NOTE_BLOCK_BIT.value(), SUCCESS_THIRD_VOLUME, 16);
            this.playNote(player, SoundEvents.NOTE_BLOCK_BIT.value(), SUCCESS_FIFTH_VOLUME, 19);
            this.playNote(player, SoundEvents.NOTE_BLOCK_BIT.value(), SUCCESS_OCTAVE_VOLUME, 24);
         } else {
            this.playNote(player, SoundEvents.NOTE_BLOCK_BASS.value(), 1.0F, 0);
            this.playNote(player, SoundEvents.NOTE_BLOCK_SNARE.value(), FAILURE_SNARE_VOLUME, 0);
         }
      }
   }

   public void reset() {
      this.stepIndex = 0;
      this.ticksUntilNextStep = 0;
   }

   public void tick(LocalPlayer player, int grooveIndex, int ticksPerStep) {
      if (player != null && ticksPerStep > 0) {
         if (this.ticksUntilNextStep > 0) {
            this.ticksUntilNextStep--;
         } else {
            this.ticksUntilNextStep = ticksPerStep - 1;
            sg.NoteBlockGroovePlayer.Groove groove = GROOVES[Math.floorMod(grooveIndex, GROOVES.length)];
            int step = this.stepIndex % 16;
            this.stepIndex++;
            int drum = groove.drum()[step];
            if (drum == 1 || drum == 3) {
               this.playNote(player, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), BASS_DRUM_VOLUME, 12);
            }

            if (drum == 2 || drum == 3) {
               this.playNote(player, SoundEvents.NOTE_BLOCK_SNARE.value(), SNARE_VOLUME, 12);
            }

            if (groove.hat()[step]) {
               this.playNote(player, SoundEvents.NOTE_BLOCK_HAT.value(), HAT_VOLUME, 18);
            }

            int bassNote = groove.bass()[step];
            if (bassNote != -1) {
               this.playNote(player, groove.low(), BASS_VOLUME, bassNote);
            }

            int melodyNote = groove.melody()[step];
            if (melodyNote != -1) {
               this.playNote(player, groove.lead(), groove.leadVol(), melodyNote);
            }
         }
      }
   }

   private void playNote(LocalPlayer player, SoundEvent sound, float volume, int semitone) {
      float pitch = (float)Math.pow(PITCH_RATIO_BASE, (semitone - 12) / SEMITONES_PER_OCTAVE);
      player.level()
         .playLocalSound(
            player.getX(),
            player.getY(),
            player.getZ(),
            sound,
            SoundSource.RECORDS,
            volume,
            pitch,
            false
         );
   }

   public static int grooveCount() {
      return GROOVES.length;
   }

   private record Groove(SoundEvent lead, SoundEvent low, float leadVol, int[] bass, int[] melody, int[] drum, boolean[] hat) {
   }
}
