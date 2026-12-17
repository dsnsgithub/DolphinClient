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

package io.github.dolphinclient.config.value;

public final class Colors {
	public static final Color BLACK = new Color(0xFF000000).immutable();
	public static final Color WHITE = new Color(0xFFFFFFFF).immutable();
	public static final Color GRAY = new Color(0xFF7F7F7F).immutable();
	public static final Color DARK_GRAY = new Color(0xFF323232).immutable();
	public static final Color PINK = new Color(0xFFF38DA3).immutable();
	public static final Color ROSE = new Color(0xFFD04363).immutable();
	public static final Color WINE_RED = new Color(0xFFAA2A63).withBrightness(0.25f).immutable();

	private Colors() {}
}
