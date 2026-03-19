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

package com.discord4j.example.music.service;

import com.discord4j.example.music.audio.GuildAudioManager;
import com.discord4j.example.music.audio.PlayRequestStatus;
import discord4j.voice.AudioProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class AudioService {

    private static final Logger LOGGER = LogManager.getLogger(AudioService.class);

    private final GuildAudioManager guildAudioManager;

    public AudioService() {
        this.guildAudioManager = new GuildAudioManager();
    }

    public AudioProvider getAudioProvider() {
        return this.guildAudioManager.getAudioProvider();
    }

    public Mono<Void> play(String url) {
        return this.guildAudioManager.play(url)
                .doOnNext(playRequestResult -> {
                    if (playRequestResult.getStatus() == PlayRequestStatus.TRACK_LOADED) {
                        this.guildAudioManager.addToQueue(playRequestResult.getTrack(), true);
                    } else {
                        AudioService.LOGGER.error("Failed to load track: {} ({})", playRequestResult.getStatus().name(), playRequestResult.getErrorMessage());
                    }
                })
                .then();
    }

}
