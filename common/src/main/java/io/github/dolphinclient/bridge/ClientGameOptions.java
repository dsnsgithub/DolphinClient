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

import io.github.dolphinclient.bridge.internal.BridgeUtil;
import io.github.dolphinclient.bridge.internal.RequiresImpl;
import io.github.dolphinclient.bridge.key.ClientKeybinding;

public interface ClientGameOptions {
	@RequiresImpl
	default ClientKeybinding br$getSprintKeybind() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientKeybinding br$getSneakKeybind() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientKeybinding br$getAttackKey() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientKeybinding br$getUseKey() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default ClientPerspective br$getCameraType() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default void br$setCameraType(ClientPerspective perspective) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default boolean br$getSmoothCamera() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default void br$setSmoothCamera(boolean smoothCamera) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default double br$getSensitivity() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default void br$setSensitivity(double sensitivity) {
		throw BridgeUtil.noImpl();
	}
}
