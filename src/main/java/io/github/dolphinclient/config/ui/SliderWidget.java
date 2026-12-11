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

package io.github.dolphinclient.config.ui;

import io.github.dolphinclient.config.options.NumberOption;

public class SliderWidget<T extends Number> extends ButtonWidget {
	private final NumberOption<T> option;

	public SliderWidget(int x, int y, int width, int height, NumberOption<T> option) {
		super(x, y, width, height, option.toSerializedValue(), ignored -> {});
		this.option = option;
	}

	@Override
	public void onClick(double mouseX, double mouseY) {
		double fraction = Math.max(0, Math.min(1, (mouseX - x) / (width - 1)));
		double min = option.getMin().doubleValue();
		double value = min + (option.getMax().doubleValue() - min) * fraction;
		option.setNumber(option.get() instanceof Integer ? Math.round(value) : value);
		setMessage(option.toSerializedValue());
	}

	@Override
	protected void onDrag(double x, double y, double dx, double dy) {
		onClick(x, y);
	}

	@Override
	protected void drawWidget(int mouseX, int mouseY, float delta) {
		super.drawWidget(mouseX, mouseY, delta);
		double min = option.getMin().doubleValue();
		double range = option.getMax().doubleValue() - min;
		int handle = x + (int) ((width - 4) * (option.get().doubleValue() - min) / range);
		fill(handle, y + height - 4, handle + 4, y + height - 1, 0xFFDDDDDD);
	}
}
