package handler;

import java.awt.event.MouseEvent;

import model.UMLObject;
import view.CanvasPanel;

class MoveOperation extends SelectOperation {
	private UMLObject target;
	private CanvasPanel canvasPanel;
	private int lastX;
	private int lastY;

	MoveOperation(UMLObject target, CanvasPanel canvasPanel, int startX, int startY) {
		this.target = target;
		this.canvasPanel = canvasPanel;
		this.lastX = startX;
		this.lastY = startY;
	}

	@Override
	void mouseDragged(MouseEvent e) {
		int dx = e.getX() - lastX;
		int dy = e.getY() - lastY;
		target.move(dx, dy);
		lastX = e.getX();
		lastY = e.getY();
		canvasPanel.repaint();
	}
}
