/*
 * This file is part of Discord4J.
 *
 * Discord4J is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Discord4J is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Discord4J.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.discord4j.example.music.audio;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public final class AudioTrackScheduler extends AudioEventAdapter {

    private static final Random RANDOM = new SecureRandom();
    private final List<AudioTrack> queue;
    private final AudioPlayer player;
    private LoopMode loopMode = LoopMode.NONE;
    private boolean shuffle = false;

    public AudioTrackScheduler(final AudioPlayer player) {
        this.queue = Collections.synchronizedList(new LinkedList<>());
        this.player = player;
    }

    public List<AudioTrack> getQueue() {
        return this.queue;
    }

    public boolean play(final AudioTrack track) {
        return this.play(track, false);
    }

    public boolean play(final AudioTrack track, final boolean force) {
        final boolean playing = this.player.startTrack(track, !force);

        if (!playing) {
            this.queue.add(track);
        }

        return playing;
    }

    public boolean skip() {
        if (this.queue.isEmpty()) {
            this.player.stopTrack();
            return true;
        }

        AudioTrack audioTrack;

        if (this.loopMode == LoopMode.ONE) {
            audioTrack = this.player.getPlayingTrack();
        } else {
            if (this.shuffle) {
                audioTrack = this.queue.remove(AudioTrackScheduler.RANDOM.nextInt(this.queue.size()));
            } else {
                audioTrack = this.queue.removeFirst();
            }

            if (this.loopMode == LoopMode.ALL) {
                this.queue.add(this.player.getPlayingTrack());
            }
        }

        return this.play(audioTrack, true);
    }

    @Override
    public void onTrackEnd(final AudioPlayer player, final AudioTrack track, final AudioTrackEndReason endReason) {
        if (endReason.mayStartNext) {
            this.skip();
        }
    }

    public LoopMode nextLoopMode() {
        this.loopMode = this.loopMode.next();
        return this.loopMode;
    }

    public boolean toggleShuffle() {
        this.shuffle = !this.shuffle;
        return this.shuffle;
    }
}
