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

package io.github.dolphinclient.bridge.internal;

import io.github.dolphinclient.config.options.GraphicsOption;
import io.github.dolphinclient.bridge.MinecraftClientBridge;
import io.github.dolphinclient.bridge.ClientPlayerListEntry;
import io.github.dolphinclient.bridge.entity.effect.ClientStatusEffect;
import io.github.dolphinclient.bridge.entity.effect.ClientStatusEffectInstance;
import io.github.dolphinclient.bridge.item.ClientItem;
import io.github.dolphinclient.bridge.item.ClientItemStack;
import io.github.dolphinclient.bridge.key.ClientKey;
import io.github.dolphinclient.bridge.key.ClientKeybinding;
import io.github.dolphinclient.bridge.render.ClientSprite;
import io.github.dolphinclient.bridge.render.ClientWindow;
import io.github.dolphinclient.bridge.scores.ClientTeam;
import io.github.dolphinclient.bridge.util.ClientIdentifier;
import io.github.dolphinclient.bridge.util.ClientProfiler;
import io.github.dolphinclient.bridge.util.ClientText;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Internal implementations for static platform methods.
 */
@SuppressWarnings("unused")
@ApiStatus.Internal
public class PlatformImplInternal {
	@RequiresImpl
	public static @Nullable ClientWindow getWindow() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static MinecraftClientBridge getMinecraftClientInstance() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientProfiler getProfiler() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static String getTranslatedString(String nameKey, Object[] args) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static long getMeasuringTimeMs() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static int getCurrentFps() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static int tickCount() {
		throw BridgeUtil.noImpl();
	}

	// constructors
	@RequiresImpl
	public static ClientItemStack createItemStack(ClientItem item, int count) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientIdentifier createIdentifier(String ns, String path) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientIdentifier parseIdentifier(String id) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientKeybinding createKeyBinding(@Nullable ClientKey defaultKey, String name) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientStatusEffectInstance createStatusEffectInstance(ClientStatusEffect effect, int duration) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientSprite createTexture(GraphicsOption option) {
		throw BridgeUtil.noImpl();
	}

	public static ClientText.Mutable createEmpty() {
		return createLiteral("");
	}

	@RequiresImpl
	public static ClientText.Mutable createLiteral(String text) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static ClientText.Mutable createTranslatable(String key, Object... args) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static String stripText(String text) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static String getTabNameFor(ClientPlayerListEntry player) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static void setTabListHeader(ClientText text) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	public static String getTeamMemberDisplayName(ClientTeam team, String s) {
		throw BridgeUtil.noImpl();
	}
}
