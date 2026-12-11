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

import java.util.Arrays;
import java.util.function.Consumer;

public class StringArrayOption extends OptionBase<String> {
	private final String[] values;

	public StringArrayOption(String name, String... values) {
		this(name, values, values[0]);
	}

	public StringArrayOption(String name, String[] values, String value) {
		this(name, values, value, ignored -> {});
	}

	public StringArrayOption(String name, String[] values, String value, Consumer<String> listener) {
		super(name, value, listener);
		this.values = values.clone();
	}

	public String[] getValues() {
		return values.clone();
	}

	@Override
	public void set(String value) {
		if (Arrays.asList(values).contains(value)) {
			super.set(value);
		}
	}

	@Override
	public void fromSerializedValue(String value) {
		if (!Arrays.asList(values).contains(value)) {
			throw new IllegalArgumentException("Unknown option value: " + value);
		}
		this.value = value;
	}
}
