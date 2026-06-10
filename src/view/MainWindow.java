package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import handler.CreateAssociationHandler;
import handler.CreateCompositionHandler;
import handler.CreateGeneralizationHandler;
import handler.CreateOvalHandler;
import handler.CreateRectHandler;
import handler.SelectHandler;
import model.BasicObject;
import model.UMLModel;
import model.UMLObject;

public class MainWindow extends JFrame {
	private UMLModel model;
	private CanvasPanel canvasPanel;
	private JButton activeButton = null;

	private void setActiveButton(JButton button) {
		if (activeButton != null) {
			activeButton.setBackground(null);
			activeButton.setForeground(null);
		}
		activeButton = button;
		if (activeButton != null) {
			activeButton.setBackground(Color.DARK_GRAY);
			activeButton.setForeground(Color.WHITE);
		}
	}

	public MainWindow() {
		model = new UMLModel();
		canvasPanel = new CanvasPanel(model);
		canvasPanel.setBorder(javax.swing.BorderFactory.createLineBorder(Color.GRAY, 1));

		setTitle("Oops UML Editor");
		setSize(800, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel toolPanel = new JPanel();
		toolPanel.setLayout(new BoxLayout(toolPanel, BoxLayout.Y_AXIS));

		JButton btnSelect = new JButton("select");
		JButton btnAssociation = new JButton("association");
		JButton btnGeneralization = new JButton("generalization");
		JButton btnComposition = new JButton("composition");
		JButton btnRect = new JButton("rect");
		JButton btnOval = new JButton("oval");

		btnSelect.addActionListener(e -> {
			canvasPanel.setHandler(new SelectHandler(model, canvasPanel));
			setActiveButton(btnSelect);
		});

		btnAssociation.addActionListener(e -> {
			canvasPanel.setHandler(new CreateAssociationHandler(model, canvasPanel));
			setActiveButton(btnAssociation);
		});

		btnGeneralization.addActionListener(e -> {
			canvasPanel.setHandler(new CreateGeneralizationHandler(model, canvasPanel));
			setActiveButton(btnGeneralization);
		});

		btnComposition.addActionListener(e -> {
			canvasPanel.setHandler(new CreateCompositionHandler(model, canvasPanel));
			setActiveButton(btnComposition);
		});

		ObjectCreationController objectCreationController = new ObjectCreationController(
				canvasPanel,
				() -> activeButton,
				this::setActiveButton);
		btnRect.addMouseListener(objectCreationController.createMouseAdapter(
				btnRect, new CreateRectHandler(model, canvasPanel)));
		btnOval.addMouseListener(objectCreationController.createMouseAdapter(
				btnOval, new CreateOvalHandler(model, canvasPanel)));

		Dimension btnSize = new Dimension(120, 35);
		for (JButton btn : new JButton[] {
				btnSelect, btnAssociation, btnGeneralization,
				btnComposition, btnRect, btnOval }) {
			btn.setPreferredSize(btnSize);
			btn.setMaximumSize(btnSize);
		}

		toolPanel.add(btnSelect);
		toolPanel.add(btnAssociation);
		toolPanel.add(btnGeneralization);
		toolPanel.add(btnComposition);
		toolPanel.add(btnRect);
		toolPanel.add(btnOval);

		JMenuBar menuBar = new JMenuBar();
		JMenu editMenu = new JMenu("Edit");
		JMenuItem groupItem = new JMenuItem("Group");
		JMenuItem ungroupItem = new JMenuItem("Ungroup");
		JMenuItem labelItem = new JMenuItem("Label");

		groupItem.addActionListener(e -> {
			model.groupSelected();
			canvasPanel.repaint();
		});

		ungroupItem.addActionListener(e -> {
			model.ungroupSelected();
			canvasPanel.repaint();
		});

		labelItem.addActionListener(e -> {
			for (UMLObject obj : model.getSelectedObjects()) {
				if (obj instanceof BasicObject) {
					new LabelDialog(this, (BasicObject) obj);
					canvasPanel.repaint();
					break;
				}
			}
		});

		editMenu.add(groupItem);
		editMenu.add(ungroupItem);
		editMenu.add(labelItem);
		menuBar.add(editMenu);
		setJMenuBar(menuBar);

		add(toolPanel, BorderLayout.WEST);
		add(canvasPanel, BorderLayout.CENTER);

		canvasPanel.setHandler(new SelectHandler(model, canvasPanel));
		setActiveButton(btnSelect);

		setVisible(true);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			new MainWindow();
		});
	}
}
