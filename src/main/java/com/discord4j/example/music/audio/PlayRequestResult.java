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

import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;

public final class PlayRequestResult {

    private final PlayRequestStatus status;
    private final AudioTrack track;
    private final AudioPlaylist playlist;
    private final String errorMessage;

    public PlayRequestResult(PlayRequestStatus status, AudioTrack track, AudioPlaylist playlist, String errorMessage) {
        this.status = status;
        this.track = track;
        this.playlist = playlist;
        this.errorMessage = errorMessage;
    }

    public PlayRequestStatus getStatus() {
        return this.status;
    }

    public AudioTrack getTrack() {
        return this.track;
    }

    public AudioPlaylist getPlaylist() {
        return this.playlist;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }
}
