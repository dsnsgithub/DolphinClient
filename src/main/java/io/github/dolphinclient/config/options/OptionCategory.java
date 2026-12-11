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

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Getter;

public final class OptionCategory {
	@Getter private final String name;
	@Getter private final Map<OptionCategory, Boolean> subCategoryMap = new LinkedHashMap<>();
	@Getter private final Map<Option<?>, Boolean> optionMap = new LinkedHashMap<>();

	private OptionCategory(String name) {
		this.name = name;
	}

	public static OptionCategory create(String name) {
		return new OptionCategory(name);
	}

	public Collection<OptionCategory> getSubCategories() {
		return subCategoryMap.keySet();
	}

	public Collection<Option<?>> getOptions() {
		return optionMap.keySet();
	}

	public void add(Option<?>... options) {
		for (var option : options) add(option, true);
	}

	public void add(OptionCategory... categories) {
		for (var category : categories) add(category, true);
	}

	public OptionCategory add(Option<?> option, boolean persistent) {
		optionMap.put(option, persistent);
		return this;
	}

	public OptionCategory add(OptionCategory category, boolean persistent) {
		subCategoryMap.put(category, persistent);
		return this;
	}
}
