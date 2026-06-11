package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Frame;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.BasicObject;
import model.UMLObject;

public class LabelDialog extends JDialog {
	private UMLObject target;
	private Color currentColor;

	public LabelDialog(Frame parent, BasicObject target) {
		this(parent, (UMLObject) target);
	}

	public LabelDialog(Frame parent, UMLObject target) {
		super(parent, "Customize Label Style", true);
		this.target = target;
		this.currentColor = target.getFillColor();

		JLabel nameLabel = new JLabel("Name");
		JTextField nameField = new JTextField(target.getLabelName(), 15);

		JLabel colorLabel = new JLabel("Color");
		JButton colorButton = new JButton();
		colorButton.setBackground(currentColor);
		colorButton.setOpaque(true);

		JButton okButton = new JButton("OK");
		JButton cancelButton = new JButton("Cancel");

		colorButton.addActionListener(e -> {
			Color chosen = JColorChooser.showDialog(this, "Choose Color", currentColor);
			if (chosen != null) {
				currentColor = chosen;
				colorButton.setBackground(chosen);
			}
		});

		okButton.addActionListener(e -> {
			target.setLabelName(nameField.getText());
			target.setFillColor(currentColor);
			dispose();
		});
		cancelButton.addActionListener(e -> dispose());

		JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
		inputPanel.add(nameLabel);
		inputPanel.add(nameField);
		inputPanel.add(colorLabel);
		inputPanel.add(colorButton);

		JPanel buttonPanel = new JPanel();
		buttonPanel.add(okButton);
		buttonPanel.add(cancelButton);

		add(inputPanel, BorderLayout.CENTER);
		add(buttonPanel, BorderLayout.SOUTH);

		pack();
		setLocationRelativeTo(parent);
		setVisible(true);
	}
}
