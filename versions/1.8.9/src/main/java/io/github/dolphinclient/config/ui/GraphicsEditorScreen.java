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

import io.github.dolphinclient.config.options.GraphicsOption;
import io.github.dolphinclient.config.value.Color;
import io.github.dolphinclient.util.DrawUtil;
import io.github.dolphinclient.util.notifications.Notifications;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

public final class GraphicsEditorScreen extends WidgetScreen {
	private final Screen parent;
	private final GraphicsOption option;
	private TextFieldWidget paint;
	private int gridX, gridY, pixelSize;
	private int cursorX, cursorY;
	private boolean painting;

	public GraphicsEditorScreen(Screen parent, GraphicsOption option) {
		super(I18n.translate("graphics.editor.title"));
		this.parent = parent;
		this.option = option;
	}

	@Override
	public void init() {
		var image = option.get();
		pixelSize = Math.max(1, Math.min((width - 130) / image.getWidth(), (height - 56) / image.getHeight()));
		gridX = 8;
		gridY = 23;
		cursorX = Math.max(0, Math.min(cursorX, columns() - 1));
		cursorY = Math.max(0, Math.min(cursorY, rows() - 1));
		int controls = width - 118;
		paint = addDrawableChild(new TextFieldWidget(textRenderer, controls, 23, 110, 20, ""));
		paint.setText("#FFFFFFFF");
		addDrawableChild(new ButtonWidget(controls, 47, 110, 20, I18n.translate("graphics.copy_text"),
			button -> setClipboard(option.toSerializedValue())));
		addDrawableChild(new ButtonWidget(controls, 71, 110, 20, I18n.translate("graphics.paste_text"), button -> {
			try {
				option.fromSerializedValue(getClipboard());
				clearAndInit();
			} catch (IllegalArgumentException e) {
				Notifications.getInstance().addStatus("graphics.paste_text.failed", "graphics.paste_text.failed.desc");
			}
		}));
		addDrawableChild(new ButtonWidget(controls, 95, 110, 20, I18n.translate("graphics.editor.clear"), button -> {
			var icon = option.get();
			for (int y = 0; y < icon.getHeight(); y++) {
				for (int x = 0; x < icon.getWidth(); x++) icon.setPixelColor(x, y, 0);
			}
		}));
		addDrawableChild(new ButtonWidget(controls, height - 26, 110, 20, I18n.translate("gui.done"), button -> closeScreen()));
	}

	@Override
	public void render(int mouseX, int mouseY, float delta) {
		super.render(mouseX, mouseY, delta);
		drawCenteredString(textRenderer, getTitle(), width / 2, 7, -1);
		var image = option.get();
		int columns = columns();
		int rows = rows();
		for (int y = 0; y < rows; y++) {
			for (int x = 0; x < columns; x++) {
				int left = gridX + x * pixelSize;
				int top = gridY + y * pixelSize;
				int base = ((x + y) & 1) == 0 ? 0xFFA0A0A0 : 0xFF707070;
				fill(left, top, left + pixelSize, top + pixelSize, base);
				fill(left, top, left + pixelSize, top + pixelSize, image.getPixelColor(x, y));
			}
		}
		if (!paint.isFocused() && columns > 0 && rows > 0) {
			int x = gridX + cursorX * pixelSize;
			int y = gridY + cursorY * pixelSize;
			DrawUtil.outlineRect(x, y, pixelSize, pixelSize, 0xFF54E88C);
		}
		drawString(textRenderer, I18n.translate("graphics.editor.erase"), 8, height - 18, 0xCCCCCC);
	}

	@Override
	protected void mouseClicked(int x, int y, int button) {
		super.mouseClicked(x, y, button);
		painting = inGrid(x, y);
		if (painting) paintAt(x, y, button);
	}

	@Override
	protected void mouseDragged(int x, int y, int button, long time) {
		super.mouseDragged(x, y, button, time);
		if (painting && inGrid(x, y)) paintAt(x, y, button);
	}

	@Override
	protected void mouseReleased(int x, int y, int button) {
		super.mouseReleased(x, y, button);
		painting = false;
	}

	private int columns() {
		return Math.max(0, Math.min(option.get().getWidth(), (width - 130) / pixelSize));
	}

	private int rows() {
		return Math.max(0, Math.min(option.get().getHeight(), (height - 56) / pixelSize));
	}

	private boolean inGrid(int x, int y) {
		return x >= gridX && x < gridX + columns() * pixelSize && y >= gridY && y < gridY + rows() * pixelSize;
	}

	@Override
	public boolean keyPressed(int code, int scanCode, int modifiers) {
		if (paint.isFocused() || columns() == 0 || rows() == 0) return false;
		if (code == Keyboard.KEY_LEFT) {
			cursorX = Math.max(0, cursorX - 1);
		} else if (code == Keyboard.KEY_RIGHT) {
			cursorX = Math.min(columns() - 1, cursorX + 1);
		} else if (code == Keyboard.KEY_UP) {
			cursorY = Math.max(0, cursorY - 1);
		} else if (code == Keyboard.KEY_DOWN) {
			cursorY = Math.min(rows() - 1, cursorY + 1);
		} else if (code == Keyboard.KEY_SPACE || code == Keyboard.KEY_DELETE) {
			paintPixel(code == Keyboard.KEY_DELETE ? 1 : 0);
		} else {
			return false;
		}
		return true;
	}

	private void paintAt(int x, int y, int button) {
		if (button > 1) return;
		cursorX = (x - gridX) / pixelSize;
		cursorY = (y - gridY) / pixelSize;
		paintPixel(button);
	}

	private void paintPixel(int button) {
		try {
			option.get().setPixelColor(cursorX, cursorY, button == 1 ? 0 : Color.parse(paint.getText()).toInt());
		} catch (IllegalArgumentException ignored) {
			// An incomplete hex color can be edited before painting.
		}
	}

	@Override
	public void closeScreen() {
		minecraft.openScreen(parent);
	}
}
