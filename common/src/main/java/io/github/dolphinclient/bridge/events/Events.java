/*
 * Copyright © 2025 moehreag <moehreag@gmail.com> & Contributors
 *
 * This file is part of AxolotlClient.
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 *
 * For more information, see the LICENSE file.
 */

package io.github.dolphinclient.bridge.events;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import io.github.dolphinclient.bridge.commands.Commands;
import io.github.dolphinclient.bridge.entity.ClientEntity;
import io.github.dolphinclient.bridge.entity.ClientPlayer;
import io.github.dolphinclient.bridge.events.types.PlayerDirectionChangeEvent;
import io.github.dolphinclient.bridge.events.types.ReceiveChatMessageEvent;
import io.github.dolphinclient.bridge.events.types.ScoreboardRenderEvent;
import io.github.dolphinclient.bridge.events.types.WorldLoadEvent;
import io.github.dolphinclient.bridge.key.ClientKey;
import io.github.dolphinclient.bridge.network.ClientServerData;
import org.jetbrains.annotations.Nullable;

/**
 * Events...
 */
public class Events {
	public static final EventBus<BiConsumer<ClientPlayer, ClientEntity>> PLAYER_ATTACK = EventBus.broadcast2();
	public static final EventBus<BiConsumer<ClientPlayer, @Nullable ClientEntity>> PLAYER_HURT = EventBus.broadcast2();
	public static final EventBus<Consumer<PlayerDirectionChangeEvent>> PLAYER_DIRECTION_CHANGE = EventBus.broadcast1();

	public static final EventBus<Consumer<Long>> UPDATE_TIME = EventBus.broadcast1();
	public static final EventBus<Consumer<ClientKey>> KEY_INPUT = EventBus.broadcast1();

	public static final EventBus<Runnable> CLIENT_START = EventBus.broadcast0();
	public static final EventBus<Runnable> CLIENT_READY = EventBus.broadcast0();
	public static final EventBus<Runnable> CLIENT_STOP = EventBus.broadcast0();
	public static final EventBus<Runnable> TICK = EventBus.broadcast0();
	public static final EventBus<Runnable> END_RESOURCE_RELOAD = EventBus.broadcast0();
	public static final EventBus<Consumer<ClientServerData>> CONNECTION_PLAY_READY = EventBus.broadcast1();

	public static final EventBus<Runnable> DISCONNECT = EventBus.broadcast0();

	public static final EventBus<Consumer<ReceiveChatMessageEvent>> RECEIVE_CHAT_MESSAGE = EventBus.broadcast1();
	public static final EventBus<Consumer<Commands>> COMMAND_REGISTER = EventBus.broadcast1();
	public static final EventBus<Consumer<ScoreboardRenderEvent>> SCOREBOARD_RENDER_EVENT = EventBus.broadcast1();
	public static final EventBus<Consumer<WorldLoadEvent>> WORLD_LOAD_EVENT = EventBus.broadcast1();
}
