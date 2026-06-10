package handler;

import java.awt.Rectangle;
import java.awt.event.MouseEvent;

import model.UMLObject;

abstract class SelectOperation {
	void mouseDragged(MouseEvent e) {}
	void mouseReleased(MouseEvent e) {}
	Rectangle getSelectionRect() { return null; }
	boolean isResizing() { return false; }
	UMLObject getResizeTarget() { return null; }
}
