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

package com.discord4j.example.music.listener;

import discord4j.core.event.EventDispatcher;
import discord4j.core.event.domain.Event;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import reactor.core.publisher.Mono;

public abstract class DiscordListener<T extends Event> {

    private static final Logger LOGGER = LogManager.getLogger(DiscordListener.class);

    private final Class<T> eventClass;

    protected DiscordListener(Class<T> eventClass) {
        this.eventClass = eventClass;
    }

    public abstract Mono<Void> handle(T event);

    public Mono<Void> registerEvent(EventDispatcher eventDispatcher) {
        return eventDispatcher.on(this.eventClass, this::handle)
                .onErrorResume(throwable -> Mono.fromRunnable(() -> {
                    DiscordListener.LOGGER.error(throwable);
                }))
                .then();
    }
}
