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

public class FloatOption extends NumberOption<Float> {
	public FloatOption(String name, Float value, Float min, Float max) {
		this(name, name + ".tooltip", value, min, max);
	}

	public FloatOption(String name, String tooltip, Float value, Float min, Float max) {
		this(name, tooltip, value, ignored -> {}, min, max);
	}

	public FloatOption(String name, Float value, Consumer<Float> listener, Float min, Float max) {
		this(name, name + ".tooltip", value, listener, min, max);
	}

	public FloatOption(String name, String tooltip, Float value, Consumer<Float> listener, Float min, Float max) {
		super(name, tooltip, value, listener, min, max, n -> (float) n);
	}
}
