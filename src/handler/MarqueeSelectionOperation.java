package handler;

import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import model.UMLModel;
import view.CanvasPanel;

class MarqueeSelectionOperation extends SelectOperation {
	private UMLModel model;
	private CanvasPanel canvasPanel;
	private int pressX;
	private int pressY;
	private Rectangle selectionRect;

	MarqueeSelectionOperation(UMLModel model, CanvasPanel canvasPanel, int pressX, int pressY) {
		this.model = model;
		this.canvasPanel = canvasPanel;
		this.pressX = pressX;
		this.pressY = pressY;
	}

	@Override
	void mouseDragged(MouseEvent e) {
		int x = Math.min(pressX, e.getX());
		int y = Math.min(pressY, e.getY());
		int w = Math.abs(e.getX() - pressX);
		int h = Math.abs(e.getY() - pressY);
		selectionRect = new Rectangle(x, y, w, h);
		canvasPanel.repaint();
	}

	@Override
	void mouseReleased(MouseEvent e) {
		if (selectionRect != null) {
			model.selectObjectsInside(selectionRect);
		}
		selectionRect = null;
		canvasPanel.repaint();
	}

	@Override
	Rectangle getSelectionRect() {
		return selectionRect;
	}
}
