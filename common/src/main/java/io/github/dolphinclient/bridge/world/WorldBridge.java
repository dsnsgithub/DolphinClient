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

package io.github.dolphinclient.bridge.world;

import java.util.List;

import io.github.dolphinclient.bridge.entity.ClientPlayer;
import io.github.dolphinclient.bridge.internal.BridgeUtil;
import io.github.dolphinclient.bridge.internal.RequiresImpl;
import io.github.dolphinclient.bridge.math.Vec3;

public interface WorldBridge {
	@RequiresImpl
	default long br$getTimeOfDay() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default List<? extends ClientPlayer> br$getPlayers() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default String br$getBiomeName(Vec3 pos) {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default boolean br$isOverworld() {
		throw BridgeUtil.noImpl();
	}

	@RequiresImpl
	default boolean br$isNether() {
		throw BridgeUtil.noImpl();
	}
}
