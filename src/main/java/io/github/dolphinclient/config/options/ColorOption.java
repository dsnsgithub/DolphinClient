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

import io.github.dolphinclient.config.value.Color;
import java.util.function.Consumer;

public class ColorOption extends OptionBase<Color> {
	public ColorOption(String name, Color value) {
		this(name, name + ".tooltip", value);
	}

	public ColorOption(String name, String tooltip, Color value) {
		this(name, tooltip, value, ignored -> {});
	}

	public ColorOption(String name, Color value, Consumer<Color> listener) {
		this(name, name + ".tooltip", value, listener);
	}

	public ColorOption(String name, String tooltip, Color value, Consumer<Color> listener) {
		super(name, tooltip, value.mutable(), listener);
		this.value = value.mutable();
	}

	@Override
	public void fromSerializedValue(String value) {
		this.value = Color.parse(value);
	}

	@Override
	public Color get() {
		return value.get();
	}

	public Color getOriginal() {
		return value;
	}

	@Override
	public Color getDefault() {
		return super.getDefault().mutable();
	}

	public void updated() {
		changeListener.accept(value);
	}
}
