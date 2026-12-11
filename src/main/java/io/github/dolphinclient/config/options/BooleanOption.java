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

public class BooleanOption extends OptionBase<Boolean> {
	public BooleanOption(String name, Boolean value) {
		this(name, name + ".tooltip", value);
	}

	public BooleanOption(String name, String tooltip, Boolean value) {
		this(name, tooltip, value, ignored -> {});
	}

	public BooleanOption(String name, Boolean value, Consumer<Boolean> listener) {
		this(name, name + ".tooltip", value, listener);
	}

	public BooleanOption(String name, String tooltip, Boolean value, Consumer<Boolean> listener) {
		super(name, tooltip, value, listener);
	}

	@Override
	public void fromSerializedValue(String value) {
		if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
			throw new IllegalArgumentException("Invalid boolean");
		}
		this.value = Boolean.parseBoolean(value);
	}

	public void toggle() {
		set(!get());
	}
}
