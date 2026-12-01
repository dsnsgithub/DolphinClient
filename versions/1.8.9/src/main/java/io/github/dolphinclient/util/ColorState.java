/*
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient.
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

package io.github.dolphinclient.util;

/**
 * Tracks the last colour passed to {@code GlStateManager.color4f}.
 *
 * <p>Minecraft 1.8.9 has no public getter for the fixed-function colour state.
 * The HUD renderer needs it so that rounded shapes respect the same tint as
 * vanilla {@code GuiElement.fill} calls.</p>
 */
public final class ColorState {
	public static float red = 1.0F;
	public static float green = 1.0F;
	public static float blue = 1.0F;
	public static float alpha = 1.0F;

	private ColorState() {
	}
}
