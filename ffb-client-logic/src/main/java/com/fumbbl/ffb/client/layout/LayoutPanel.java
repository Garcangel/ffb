package com.fumbbl.ffb.client.layout;

import com.fumbbl.ffb.client.ClientLayout;
import com.fumbbl.ffb.client.Component;

import javax.swing.JPanel;
import java.awt.Dimension;

public class LayoutPanel extends JPanel {

	private final Component component;

	LayoutPanel() {
		this(null);
	}

	protected LayoutPanel(Component component) {
		this.component = component;
	}

	public Dimension referenceSize(ClientLayout layout) {
		return new Dimension(component.dimension(layout));
	}

}