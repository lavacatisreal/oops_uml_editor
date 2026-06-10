package handler;

import java.awt.event.MouseEvent;

import model.BasicObject;
import model.UMLObject;
import view.CanvasPanel;

class ResizeOperation extends SelectOperation {
	private BasicObject target;
	private CanvasPanel canvasPanel;
	private int resizePortIndex;
	private int anchorX;
	private int anchorY;

	ResizeOperation(BasicObject target, int resizePortIndex, CanvasPanel canvasPanel) {
		this.target = target;
		this.resizePortIndex = resizePortIndex;
		this.canvasPanel = canvasPanel;
		int oppositeIndex = target.getAnchorIndex(resizePortIndex);
		this.anchorX = target.getPort(oppositeIndex).getX();
		this.anchorY = target.getPort(oppositeIndex).getY();
	}

	@Override
	void mouseDragged(MouseEvent e) {
		target.resizeByAnchor(anchorX, anchorY, e.getX(), e.getY(), resizePortIndex);
		canvasPanel.repaint();
	}

	@Override
	void mouseReleased(MouseEvent e) {
		canvasPanel.repaint();
	}

	@Override
	boolean isResizing() {
		return true;
	}

	@Override
	UMLObject getResizeTarget() {
		return target;
	}
}
