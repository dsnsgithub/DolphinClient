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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

public final class FilePickerScreen extends WidgetScreen {
	private final Screen parent;
	private final String extension;
	private final boolean save;
	private final Consumer<List<Path>> onAccept;
	private final Set<Path> selected = new LinkedHashSet<>();
	private Path directory;
	private String filename;
	private String error;
	private TextFieldWidget name;

	public static FilePickerScreen open(Screen parent, String title, Path directory, String extension,
										Consumer<List<Path>> onAccept) {
		return new FilePickerScreen(parent, title, directory, "", extension, false, onAccept);
	}

	public static FilePickerScreen save(Screen parent, String title, Path target, String extension,
										Consumer<Path> onAccept) {
		Path absolute = target.toAbsolutePath().normalize();
		return new FilePickerScreen(parent, title, absolute.getParent(), absolute.getFileName().toString(),
			extension, true, paths -> onAccept.accept(paths.get(0)));
	}

	private FilePickerScreen(Screen parent, String title, Path directory, String filename, String extension,
							 boolean save, Consumer<List<Path>> onAccept) {
		super(title);
		this.parent = parent;
		this.directory = directory.toAbsolutePath().normalize();
		this.filename = filename;
		this.extension = extension;
		this.save = save;
		this.onAccept = onAccept;
	}

	@Override
	public void init() {
		int fieldWidth = Math.max(80, width - 32);
		name = addDrawableChild(new TextFieldWidget(textRenderer, 16, height - 58, fieldWidth, 20,
			I18n.translate("files.path")));
		name.setMaxLength(4096);
		name.setText(filename);
		name.setChangedListener(value -> filename = value);
		var list = addDrawableChild(new FileList());
		try (var paths = Files.list(directory)) {
			paths.filter(path -> Files.isDirectory(path) || accepts(path))
				.sorted(Comparator.comparing((Path path) -> !Files.isDirectory(path))
					.thenComparing(path -> path.getFileName().toString(), String.CASE_INSENSITIVE_ORDER))
				.forEach(list::addPath);
		} catch (IOException | SecurityException e) {
			error = "files.error.directory";
		}
		var up = addDrawableChild(new ButtonWidget(16, 21, 36, 20, "..", button -> changeDirectory(directory.getParent())));
		up.active = directory.getParent() != null;
		addDrawableChild(new ButtonWidget(width / 2 - 100, height - 27, 98, 20,
			I18n.translate(save ? "files.save" : "files.open"), button -> accept()));
		addDrawableChild(new ButtonWidget(width / 2 + 2, height - 27, 98, 20,
			I18n.translate("gui.cancel"), button -> closeScreen()));
	}

	private boolean accepts(Path path) {
		return path.getFileName() != null && path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(extension);
	}

	private void changeDirectory(Path path) {
		directory = path;
		if (!save) filename = "";
		error = null;
		clearAndInit();
	}

	private void accept() {
		try {
			Path path = filename.isBlank() ? null : directory.resolve(filename).normalize();
			if (path != null && Files.isDirectory(path)) {
				if (save) filename = "";
				changeDirectory(path);
				return;
			}
			if (save) {
				if (path == null) {
					error = "files.error.path";
					return;
				}
				if (!accepts(path)) path = path.resolveSibling(path.getFileName() + extension);
				Path target = path;
				if (Files.exists(target)) {
					minecraft.openScreen(new ConfirmScreen((confirmed, id) -> {
						if (confirmed) finish(List.of(target));
						else minecraft.openScreen(this);
					}, I18n.translate("files.overwrite"), target.getFileName().toString(), 0));
				} else {
					finish(List.of(path));
				}
			} else {
				var files = new LinkedHashSet<>(selected);
				if (path != null) files.add(path);
				if (files.isEmpty() || files.stream().anyMatch(file -> !accepts(file) || !Files.isRegularFile(file))) {
					error = "files.error.path";
				} else {
					finish(List.copyOf(files));
				}
			}
		} catch (InvalidPathException | SecurityException e) {
			error = "files.error.path";
		}
	}

	private void finish(List<Path> paths) {
		onAccept.accept(paths);
		closeScreen();
	}

	@Override
	public boolean keyPressed(int code, int scanCode, int modifiers) {
		if (code != Keyboard.KEY_RETURN && code != Keyboard.KEY_NUMPADENTER) return false;
		accept();
		return true;
	}

	@Override
	public void render(int mouseX, int mouseY, float delta) {
		super.render(mouseX, mouseY, delta);
		drawCenteredString(textRenderer, getTitle(), width / 2, 7, -1);
		drawString(textRenderer, textRenderer.trim(directory.toString(), width - 72, true), 60, 27, 0xCCCCCC);
		if (error != null) {
			drawCenteredString(textRenderer, I18n.translate(error), width / 2, height - 68, 0xFF7777);
		}
	}

	@Override
	public void closeScreen() {
		minecraft.openScreen(parent);
	}

	private final class FileList extends ElementListWidget<FileRow> {
		private FileList() {
			super(minecraft, FilePickerScreen.this.width, height, 44, height - 71, 21);
		}

		@Override
		public int getRowWidth() {
			return width - 32;
		}

		private void addPath(Path path) {
			addEntry(new FileRow(path));
		}
	}

	private final class FileRow extends ElementListWidget.Entry<FileRow> {
		private final ButtonWidget button;
		private final Path path;
		private final boolean folder;

		private FileRow(Path path) {
			this.path = path;
			this.folder = Files.isDirectory(path);
			button = new ButtonWidget(0, 0, 0, 19, "", ignored -> {
				if (folder) {
					changeDirectory(path);
				} else if (save) {
					filename = path.getFileName().toString();
					name.setText(filename);
				} else if (!selected.add(path)) {
					selected.remove(path);
				}
			});
		}

		@Override
		public void render(int index, int top, int left, int width, int height,
						   int mouseX, int mouseY, boolean hovered, float delta) {
			button.setPosition(left, top);
			button.setWidth(width);
			String prefix = selected.contains(path) ? "[x] " : "";
			String label = prefix + path.getFileName() + (folder ? "/" : "");
			button.setMessage(textRenderer.trim(label, width - 10));
			button.render(mouseX, mouseY, delta);
		}

		@Override
		public List<? extends Element> children() {
			return List.of(button);
		}
	}
}
