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

import java.util.function.Consumer;

import lombok.Getter;

public class EnumOption<T> extends OptionBase<T> {
	@Getter private final Class<T> clazz;

	public EnumOption(String name, Class<T> clazz) {
		this(name, clazz, clazz.getEnumConstants()[0]);
	}

	public EnumOption(String name, Class<T> clazz, T value) {
		this(name, clazz, value, ignored -> {});
	}

	public EnumOption(String name, Class<T> clazz, T value, Consumer<T> listener) {
		this(name, clazz, name + ".tooltip", value, listener);
	}

	public EnumOption(String name, Class<T> clazz, String tooltip, T value, Consumer<T> listener) {
		super(name, tooltip, value, listener);
		this.clazz = clazz;
	}

	@Override
	public void fromSerializedValue(String value) {
		for (T candidate : clazz.getEnumConstants()) {
			if (candidate.toString().equals(value)) {
				this.value = candidate;
				return;
			}
		}
		throw new IllegalArgumentException("Unknown option value: " + value);
	}
}
