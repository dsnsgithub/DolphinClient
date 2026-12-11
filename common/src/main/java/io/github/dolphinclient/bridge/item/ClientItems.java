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

package io.github.dolphinclient.bridge.item;

import io.github.dolphinclient.bridge.BridgeVersion;
import io.github.dolphinclient.bridge.internal.BridgeUtil;
import io.github.dolphinclient.bridge.internal.RequiresImpl;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unused")
public class ClientItems {
	@RequiresImpl
	public static final ClientItem AIR = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_LEGGINGS = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_CHESTPLATE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_HELMET = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_SWORD = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_BOOTS = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem ARROW = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_INGOT = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem GOLD_INGOT = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem DIAMOND = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem EMERALD = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem STONE_SWORD = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem DIAMOND_SWORD = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem DIAMOND_CHESTPLATE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem DIAMOND_BOOTS = BridgeUtil.noImplValue();

	@RequiresImpl(min = BridgeVersion.V1_20)
	public static final @Nullable ClientItem TIPPED_ARROW = BridgeUtil.noImplValue();

	@RequiresImpl(min = BridgeVersion.V1_20)
	public static final @Nullable ClientItem SPECTRAL_ARROW = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem STONE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem STONE_PICKAXE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem IRON_PICKAXE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem GOLD_PICKAXE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem DIAMOND_PICKAXE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem STONE_AXE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem STONE_SHOVEL = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem STONE_HOE = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem GLOWSTONE_DUST = BridgeUtil.noImplValue();

	@RequiresImpl
	public static final ClientItem ENDER_EYE = BridgeUtil.noImplValue();
}
