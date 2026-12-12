/*
 * Copyright © 2026 moehreag <moehreag@gmail.com> & Contributors
 *
 * This file is part of AxolotlClient.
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

package io.github.dolphinclient.util;

import java.io.InputStream;
import java.time.Month;
import java.time.MonthDay;
import java.time.ZonedDateTime;
import java.util.Optional;

public class AltIcons {
	public static Optional<InputStream> getAltIcon() {
		var current = MonthDay.from(ZonedDateTime.now());
		if (current.getMonth().equals(Month.JUNE)) {
			return load("badge_pride.png");
		}
		var tvd = MonthDay.of(Month.MARCH, 31);
		var tdor = MonthDay.of(Month.NOVEMBER, 20);
		if (current.equals(tvd) || current.equals(tdor)) {
			return load("badge_trans.png");
		}
		return Optional.empty();
	}

	private static Optional<InputStream> load(String name) {
		return Optional.ofNullable(AltIcons.class.getResourceAsStream("/assets/dolphinclient/textures/gui/" + name));
	}
}
