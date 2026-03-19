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

package com.discord4j.example.music.command.impl;

import com.discord4j.example.music.command.DiscordCommand;
import com.discord4j.example.music.service.AudioService;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.object.VoiceState;
import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.core.object.entity.PartialMember;
import discord4j.discordjson.json.ApplicationCommandOptionData;
import discord4j.discordjson.json.ApplicationCommandRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PlayCommand extends DiscordCommand {

    private final AudioService audioService;

    @Autowired
    public PlayCommand(AudioService audioService) {
        super("play");

        this.audioService = audioService;
    }

    @Override
    public ApplicationCommandRequest getCommandRequest() {
        return ApplicationCommandRequest.builder()
                .name("play")
                .description("Play music from an url")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("url")
                        .description("The url of the music")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build())
                .build();
    }

    @Override
    public Mono<Void> handle(ChatInputInteractionEvent event) {
        return event.getInteraction()
                .getMember()
                .map(Mono::just)
                .orElse(Mono.empty())
                .flatMap(PartialMember::getVoiceState)
                .flatMap(VoiceState::getChannel)
                .flatMap(audioChannel -> {
                    return audioChannel.join()
                            .withProvider(this.audioService.getAudioProvider());
                })
                .then(Mono.<@Nullable String>fromCallable(() -> {
                    return event.getOptionAsString("url").orElse(null);
                }))
                .delayUntil(url -> event.reply("Playing " + url + "!"))
                .switchIfEmpty(event.reply("Please provide a valid url").then(Mono.empty()))
                .flatMap(this.audioService::play)
                .then();
    }
}
