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

package com.discord4j.example.music.bean;

import com.discord4j.example.music.listener.DiscordListener;
import com.discord4j.example.music.service.CommandsService;
import discord4j.core.DiscordClientBuilder;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.EventDispatcher;
import discord4j.core.event.domain.Event;
import discord4j.core.event.domain.lifecycle.ReadyEvent;
import discord4j.core.shard.MemberRequestFilter;
import discord4j.gateway.intent.Intent;
import discord4j.gateway.intent.IntentSet;
import discord4j.rest.RestClient;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;

@Configuration
public class DiscordClientBean {

    @Bean
    public GatewayDiscordClient client(
            @Value("${discord.token}") String token,
            List<DiscordListener<?>> listenerList,
            CommandsService commandsService
    ) {
        return DiscordClientBuilder.create(token)
                .build()
                .gateway()
                .setEnabledIntents(IntentSet.nonPrivileged().or(IntentSet.of(Intent.GUILD_MEMBERS)))
                .setMemberRequestFilter(MemberRequestFilter.none())
                .withEventDispatcher(DiscordClientBean.setupEventHandlers(listenerList, commandsService))
                .login()
                .block();
    }

    private static Function<EventDispatcher, Publisher<?>> setupEventHandlers(
            List<DiscordListener<?>> listenerList,
            CommandsService commandsService
    ) {
        return eventDispatcher -> {
            return Mono.when(
                    eventDispatcher.on(ReadyEvent.class)
                            .map(Event::getClient)
                            .delayUntil(commandsService::buildCommands)
                            .delayUntil(commandsService::registerCommandExecution),
                    Flux.fromIterable(listenerList)
                            .flatMap(discordListener -> discordListener.registerEvent(eventDispatcher))
            );
        };
    }

    @Bean
    RestClient restClient(GatewayDiscordClient gatewayDiscordClient) {
        return gatewayDiscordClient.getRestClient();
    }

}
