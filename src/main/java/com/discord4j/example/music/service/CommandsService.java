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

import com.discord4j.example.music.command.DiscordCommand;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ChatInputAutoCompleteEvent;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class CommandsService {

    private static final Logger LOGGER = LogManager.getLogger(CommandsService.class);

    private final List<DiscordCommand> commands;
    private final long guildId;

    @Autowired
    public CommandsService(
            List<DiscordCommand> commands,
            @Value("${discord.guildId}") long guildId
    ) {
        this.commands = commands;
        this.guildId = guildId;
    }

    public Mono<Void> buildCommands(GatewayDiscordClient client) {
        return client.getApplicationInfo()
                .flatMap(applicationInfo -> {
                    return Mono.when(client.getRestClient()
                            .getApplicationService()
                            .bulkOverwriteGuildApplicationCommand(
                                    applicationInfo.getId().asLong(),
                                    this.guildId,
                                    this.commands.stream()
                                            .map(DiscordCommand::getCommandRequest)
                                            .toList()
                            ));
                });
    }

    public Mono<Void> registerCommandExecution(GatewayDiscordClient client) {
        return Mono.when(
                client.on(ChatInputInteractionEvent.class)
                        .flatMap(event -> {
                            String commandName = event.getCommandName();

                            return Flux.fromIterable(this.commands)
                                    .filter(command -> command.getName().equals(commandName))
                                    .flatMap(command -> command.handle(event)
                                            .onErrorResume(error -> {
                                                CommandsService.LOGGER.error("Error handling execution for command '{}': {}", commandName, error.getMessage(), error);
                                                return Mono.empty();
                                            }));
                        })
                        .then(),
                client.on(ChatInputAutoCompleteEvent.class)
                        .flatMap(event -> {
                            String commandName = event.getCommandName();

                            return Flux.fromIterable(this.commands)
                                    .filter(command -> command.getName().equals(commandName))
                                    .flatMap(command -> command.handle(event)
                                            .onErrorResume(error -> {
                                                CommandsService.LOGGER.error("Error handling autocomplete for command '{}': {}", commandName, error.getMessage(), error);
                                                return Mono.empty();
                                            }));
                        })
                        .then()
        );
    }

}
