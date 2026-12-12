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

import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.client.render.TextRenderer;

public class TextFieldWidget extends ClickableWidget {
	private final TextRenderer renderer;
	private net.minecraft.client.gui.widget.TextFieldWidget field;
	private Consumer<String> listener;
	private int maxLength = 256;
	private Predicate<String> filter = value -> true;
	private boolean editable = true;

	public TextFieldWidget(TextRenderer renderer, int x, int y, int width, int height, String label) {
		super(x, y, width, height, label);
		this.renderer = renderer;
		field = createField();
	}

	private net.minecraft.client.gui.widget.TextFieldWidget createField() {
		var next = new net.minecraft.client.gui.widget.TextFieldWidget(0, renderer, x, y, width, height);
		next.setMaxLength(maxLength);
		next.setFilter(filter::test);
		next.setEditable(editable);
		return next;
	}

	@Override
	public void setWidth(int width) {
		width = Math.max(8, width);
		if (this.width == width) return;
		super.setWidth(width);
		var old = field;
		field = createField();
		field.setText(old.getText());
		field.setCursor(old.getCursor());
		field.setSelectionEnd(old.getSelectionEnd());
		field.setFocused(old.isFocused());
	}

	@Override
	protected void drawWidget(int mouseX, int mouseY, float delta) {
		field.x = x;
		field.y = y;
		field.render();
		if (!field.isFocused() && field.getText().isEmpty()) {
			renderer.drawWithShadow(renderer.trim(message, width - 8), x + 4, y + (height - 8) / 2f, 0xA0A0A0);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		field.x = x;
		field.y = y;
		field.mouseClicked((int) mouseX, (int) mouseY, button);
		return button == 0 && isMouseOver(mouseX, mouseY);
	}

	@Override
	public boolean keyPressed(char c, int code) {
		String before = getText();
		boolean used = field.keyPressed(c, code);
		if (listener != null && !before.equals(getText())) listener.accept(getText());
		return used;
	}

	@Override
	public void tick() {
		field.tick();
	}

	@Override
	public void setFocused(boolean focused) {
		field.setFocused(focused);
	}

	public boolean isFocused() {
		return field.isFocused();
	}

	public void setEditable(boolean editable) {
		this.editable = editable;
		field.setEditable(editable);
	}

	public String getText() {
		return field.getText();
	}

	public void setText(String text) {
		field.setText(text);
	}

	public void setChangedListener(Consumer<String> listener) {
		this.listener = listener;
	}

	public void setMaxLength(int maxLength) {
		this.maxLength = maxLength;
		field.setMaxLength(maxLength);
	}

	public void setTextPredicate(Predicate<String> filter) {
		this.filter = filter;
		field.setFilter(filter::test);
	}
}
