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

package io.github.dolphinclient.config.options;

import java.util.Base64;

import io.github.dolphinclient.config.value.Graphics;

public class GraphicsOption extends OptionBase<Graphics> {
	public GraphicsOption(String name, Graphics value) {
		super(name, value.copy());
		this.value = value.copy();
	}

	public GraphicsOption(String name, int width, int height) {
		this(name, new Graphics(width, height));
	}

	public GraphicsOption(String name, int[][] pixels) {
		this(name, new Graphics(pixels));
	}

	@Override
	public Graphics getDefault() {
		return super.getDefault().copy();
	}

	@Override
	public String toSerializedValue() {
		return Base64.getEncoder().encodeToString(value.getPixelData());
	}

	@Override
	public void fromSerializedValue(String encoded) {
		value.setPixelData(Base64.getDecoder().decode(encoded));
	}
}
