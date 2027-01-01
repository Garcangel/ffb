package com.fumbbl.ffb.client.layout;

import javax.swing.GroupLayout;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import java.awt.Dimension;

import static javax.swing.GroupLayout.DEFAULT_SIZE;
import static javax.swing.GroupLayout.PREFERRED_SIZE;

import com.fumbbl.ffb.client.ClientLayout;
import com.fumbbl.ffb.client.layout.ClientLayoutManager.PitchAxis;

/**
 * Builds nested rows and columns using Swing's GroupLayout.
 *
 * During construction, fixed siblings along the pitch's controlling
 * axis contribute to the occupied space used for reference pitch sizing.
 *
 * Components retain their preferred size along the arrangement axis
 * unless marked to expand. Expanding components share the remaining
 * space equally, independently of their preferred size.
 *
 * Expansion applies only to the immediate parent.
 * All components fill the perpendicular axis.
 *
 * Swing handles subsequent positioning and space distribution.
 */

final class LayoutComposition {

	private final Set<LayoutPanel> expanding = new HashSet<>();
	private final LayoutPanel field;
	private final ClientLayout layout;
	private final PitchAxis pitchAxis;
	private int occupiedSpace;

	LayoutComposition(LayoutPanel field, ClientLayout layout, PitchAxis pitchAxis) {
		this.field = field;
		this.layout = layout;
		this.pitchAxis = pitchAxis;
	}

	int occupiedSpace() {
		return occupiedSpace;
	}

	LayoutPanel expand(LayoutPanel component) {
		expanding.add(component);
		return component;
	}

	LayoutPanel arrange(boolean horizontal, LayoutPanel... components) {
		LayoutPanel panel = new LayoutPanel();
		panel.setOpaque(false);
		GroupLayout group = new GroupLayout(panel);
		panel.setLayout(group);

		GroupLayout.SequentialGroup sequence = group.createSequentialGroup();
		GroupLayout.ParallelGroup parallel = group.createParallelGroup();

		boolean measure = horizontal == (pitchAxis == PitchAxis.WIDTH)
				&& Arrays.stream(components).anyMatch(this::containsPitch);

		for (LayoutPanel component : components) {
			if (expanding.remove(component)) {
				sequence.addComponent(component, 0, 0, Short.MAX_VALUE);
			} else {
				sequence.addComponent(component, PREFERRED_SIZE, DEFAULT_SIZE, PREFERRED_SIZE);

				if (measure && !containsPitch(component)) {
					Dimension size = component.referenceSize(layout);
					occupiedSpace += horizontal ? size.width : size.height;
				}
			}

			parallel.addComponent(component, 0, DEFAULT_SIZE, Short.MAX_VALUE);
		}

		group.setHorizontalGroup(horizontal ? sequence : parallel);
		group.setVerticalGroup(horizontal ? parallel : sequence);

		return panel;
	}

	private boolean containsPitch(LayoutPanel component) {
		return component == field || component.isAncestorOf(field);
	}

}