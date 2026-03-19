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

package com.discord4j.example.music.listener.impl;

import com.discord4j.example.music.listener.DiscordListener;
import discord4j.core.event.domain.lifecycle.ReadyEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ReadyListener extends DiscordListener<ReadyEvent> {

    private static final Logger LOGGER = LogManager.getLogger(ReadyListener.class);

    public ReadyListener() {
        super(ReadyEvent.class);
    }

    @Override
    public Mono<Void> handle(ReadyEvent event) {
        return Mono.fromRunnable(() -> {
            ReadyListener.LOGGER.info("Bot ready!");
        });
    }

}
