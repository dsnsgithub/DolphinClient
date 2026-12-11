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

package io.github.dolphinclient.bridge;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;

import io.github.dolphinclient.bridge.entity.ClientEntity;
import io.github.dolphinclient.bridge.entity.ClientPlayer;
import io.github.dolphinclient.bridge.internal.BridgeUtil;
import io.github.dolphinclient.bridge.internal.PlatformImplInternal;
import io.github.dolphinclient.bridge.internal.RequiresImpl;
import io.github.dolphinclient.bridge.render.ClientFont;
import io.github.dolphinclient.bridge.resource.ClientResourceManager;
import io.github.dolphinclient.bridge.util.ClientText;
import io.github.dolphinclient.bridge.world.WorldBridge;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public interface MinecraftClientBridge extends Executor {
	static MinecraftClientBridge getInstance() {
		return PlatformImplInternal.getMinecraftClientInstance();
	}

	static int getCurrentFps() {
		return PlatformImplInternal.getCurrentFps();
	}

	@RequiresImpl
	@Contract(pure = true)
	@Nullable
	default ClientPlayer br$getPlayer() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default WorldBridge br$getWorld() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientFont br$getFont() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientGameOptions br$getGameOptions() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientSession br$getSession() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default String br$getServerAddress() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default String br$getServerName() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default boolean br$isLocalServer() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default Collection<? extends ClientPlayerListEntry> br$getOnlinePlayers() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default Optional<ClientPlayerListEntry> br$getOnlinePlayer(UUID uuid) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default Optional<ClientPlayerListEntry> br$getOnlinePlayer(String name) {
		throw BridgeUtil.noImpl();
	}

	/**
	 * Sends a message <i>as</i> the client to the server.
	 *
	 * @param msg the message
	 */
	@RequiresImpl
	default void br$sendToServer(String msg) {
		throw BridgeUtil.noImpl();
	}

	/**
	 * Sends a message to the client.
	 *
	 * @param msg the message
	 */
	@RequiresImpl
	default void br$sendToClient(ClientText msg) {
		throw BridgeUtil.noImpl();
	}

	/**
	 * Re-initializes the current screen
	 */
	@RequiresImpl
	default void br$reinitScreen() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientResourceManager br$getResourceManager() {
		throw BridgeUtil.noImpl();
	}

	/*
	 * Return type is an opaque object because we do not have a gui bridge currently.
	 */
	@RequiresImpl
	default Object br$getScreen() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientEntity br$getCameraEntity() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default void br$notifyLevelRenderer() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default List<String> br$getSidebar() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default String br$getChunkDebugInfo() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default String br$getEntityDebugInfo() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default String br$getParticleDebugInfo() {
		throw BridgeUtil.noImpl();
	}
}
