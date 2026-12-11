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
import java.util.function.DoubleFunction;

import lombok.Getter;

public abstract class NumberOption<T extends Number> extends OptionBase<T> {
	@Getter private final T min;
	@Getter private final T max;
	private final DoubleFunction<T> convert;

	protected NumberOption(String name, String tooltip, T value, Consumer<T> listener,
						   T min, T max, DoubleFunction<T> convert) {
		super(name, tooltip, value, listener);
		this.min = min;
		this.max = max;
		this.convert = convert;
	}

	private T bounded(double number) {
		if (!Double.isFinite(number)) {
			throw new IllegalArgumentException("Expected a finite number");
		}
		return convert.apply(Math.max(min.doubleValue(), Math.min(max.doubleValue(), number)));
	}

	public void setNumber(double number) {
		super.set(bounded(number));
	}

	@Override
	public void set(T value) {
		setNumber(value.doubleValue());
	}

	@Override
	public void fromSerializedValue(String value) {
		this.value = bounded(Double.parseDouble(value));
	}
}
