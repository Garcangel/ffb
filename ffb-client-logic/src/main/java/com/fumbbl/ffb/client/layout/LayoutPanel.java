package com.fumbbl.ffb.client.layout;

import com.fumbbl.ffb.client.ClientLayout;
import com.fumbbl.ffb.client.Component;

import javax.swing.JPanel;
import java.awt.Dimension;

public class LayoutPanel extends JPanel {

	private final Component component;
	private Integer widthOverride;
	private Integer heightOverride;

	LayoutPanel() {
		this(null);
	}

	protected LayoutPanel(Component component) {
		this.component = component;
	}

	public Dimension referenceSize(ClientLayout layout) {
		Dimension size = new Dimension(component.dimension(layout));

		if (widthOverride != null) {
			size.width = widthOverride;
		}

		if (heightOverride != null) {
			size.height = heightOverride;
		}

		return size;
	}

	void overrideWidth(int width) {
		widthOverride = width;
	}

	void overrideHeight(int height) {
		heightOverride = height;
	}

	void clearOverrides() {
		widthOverride = null;
		heightOverride = null;
	}

}