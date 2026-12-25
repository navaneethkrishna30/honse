package dev.honse.whistle;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/** Short melodies of flute notes. Each note is a delay in ticks and a pitch. */
final class Tune {
    static final float[][] CALL = {{0, 1.12F}, {2, 1.5F}, {4, 2}, {5, 2}, {9, 1.68F}, {11, 2}};
    static final float[][] LINK = {{0, 1}, {3, 1.5F}, {6, 2}};

    private static final List<Note> WAITING = new ArrayList<>();

    private record Note(ServerLevel level, ServerPlayer player, int when, float pitch) {}

    static void play(ServerLevel level, ServerPlayer player, float[][] notes) {
        for (float[] note : notes) {
            WAITING.add(new Note(level, player, level.getServer().getTickCount() + (int) note[0], note[1]));
        }
    }

    static void tick(int now) {
        WAITING.removeIf(note -> {
            if (note.when > now) {
                return false;
            }
            Effects.sound(note.level, note.player.position(), "block.note_block.flute", SoundSource.PLAYERS, 2, note.pitch);
            return true;
        });
    }

    static void clear() {
        WAITING.clear();
    }

    private Tune() {}
}
