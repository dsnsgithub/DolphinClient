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

import java.util.Objects;
import java.util.function.Consumer;

import lombok.Getter;

public abstract class OptionBase<T> implements Option<T> {
	@Getter private final String name;
	@Getter private final String tooltip;
	private final T defaultValue;
	protected final Consumer<T> changeListener;
	protected T value;

	protected OptionBase(String name, T value) {
		this(name, value, ignored -> {});
	}

	protected OptionBase(String name, String tooltip, T value) {
		this(name, tooltip, value, ignored -> {});
	}

	protected OptionBase(String name, T value, Consumer<T> listener) {
		this(name, name + ".tooltip", value, listener);
	}

	protected OptionBase(String name, String tooltip, T value, Consumer<T> listener) {
		this.name = name;
		this.tooltip = tooltip;
		this.defaultValue = value;
		this.value = value;
		this.changeListener = listener;
	}

	public T getDefault() {
		return defaultValue;
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
		changeListener.accept(value);
	}

	public void setDefault() {
		T defaultValue = getDefault();
		if (!Objects.equals(value, defaultValue)) {
			set(defaultValue);
		}
	}

	public String toSerializedValue() {
		return value.toString();
	}
}
