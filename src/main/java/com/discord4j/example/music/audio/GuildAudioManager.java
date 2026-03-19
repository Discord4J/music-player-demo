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

import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.playback.NonAllocatingAudioFrameBuffer;
import discord4j.voice.AudioProvider;
import reactor.core.publisher.Mono;

import java.time.Duration;

public final class GuildAudioManager {

    public final AudioPlayerManager audioPlayerManager = new DefaultAudioPlayerManager();
    private final AudioPlayer player;
    private final AudioTrackScheduler scheduler;
    private final LavaPlayerAudioProvider provider;

    public GuildAudioManager() {
        this.audioPlayerManager.getConfiguration().setFrameBufferFactory(NonAllocatingAudioFrameBuffer::new);
        AudioSourceManagers.registerRemoteSources(this.audioPlayerManager);
        AudioSourceManagers.registerLocalSource(this.audioPlayerManager);

        this.player = this.audioPlayerManager.createPlayer();
        this.scheduler = new AudioTrackScheduler(this.player);
        this.provider = new LavaPlayerAudioProvider(this.player);

        this.player.addListener(this.scheduler);
    }

    public AudioProvider getAudioProvider() {
        return this.provider;
    }

    public Mono<PlayRequestResult> play(String url) {
        return Mono.<PlayRequestResult>create(sink -> {
            this.audioPlayerManager.loadItem(url, new AudioLoadResultHandler() {
                @Override
                public void trackLoaded(AudioTrack track) {
                    sink.success(new PlayRequestResult(PlayRequestStatus.TRACK_LOADED, track, null, ""));
                }

                @Override
                public void playlistLoaded(AudioPlaylist playlist) {
                    sink.success(new PlayRequestResult(PlayRequestStatus.PLAYLIST_LOADED, null, playlist, ""));
                }

                @Override
                public void noMatches() {
                    sink.success(new PlayRequestResult(PlayRequestStatus.NO_MATCHES, null, null, ""));
                }

                @Override
                public void loadFailed(FriendlyException exception) {
                    sink.success(new PlayRequestResult(PlayRequestStatus.LOAD_FAILED, null, null, exception.getMessage()));
                }
            });
        }).timeout(Duration.ofSeconds(5), Mono.just(new PlayRequestResult(PlayRequestStatus.LOAD_FAILED, null, null, "An unknown error occured !")));
    }

    public int addToQueue(AudioTrack track, boolean force) {
        if (this.scheduler.play(track, force)) {
            return 0;
        }

        return this.scheduler.getQueue().indexOf(track) + 1;
    }

    public int addToQueue(AudioPlaylist playlist, AudioTrack track, boolean force) {
        if (this.scheduler.play(track, force)) {
            for (AudioTrack tracks : playlist.getTracks()) {
                if (tracks == track) {
                    continue;
                }

                this.scheduler.getQueue().add(tracks);
            }

            return 0;
        }

        for (AudioTrack tracks : playlist.getTracks()) {
            this.scheduler.getQueue().add(tracks);
        }

        return this.scheduler.getQueue().indexOf(track);
    }

    public boolean isPaused() {
        return this.player.isPaused();
    }

    public boolean isStopped() {
        return this.player.isPaused() && this.scheduler.getQueue().isEmpty() && (this.player.getPlayingTrack() == null || this.player.getPlayingTrack().getInfo() == null);
    }

    public AudioPlayer getPlayer() {
        return this.player;
    }

    public AudioTrackScheduler getScheduler() {
        return this.scheduler;
    }

}
