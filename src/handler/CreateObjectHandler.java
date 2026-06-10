package handler;

import java.awt.event.MouseEvent;

import model.BasicObject;
import model.UMLModel;
import view.CanvasPanel;

public abstract class CreateObjectHandler implements Handler {

	public static final int DEFAULT_WIDTH = 100;
	public static final int DEFAULT_HEIGHT = 60;

	protected UMLModel model;
	protected CanvasPanel canvasPanel;

	public CreateObjectHandler(UMLModel model, CanvasPanel canvasPanel) {
		this.model = model;
		this.canvasPanel = canvasPanel;
	}

	protected abstract BasicObject createObject(int x, int y);

	public void createAt(int x, int y) {
		BasicObject obj = createObject(x, y);
		model.add(obj);
		canvasPanel.repaint();
	}

	@Override
	public void mousePressed(MouseEvent e) {}

	@Override
	public void mouseReleased(MouseEvent e) {}

	@Override
	public void mouseDragged(MouseEvent e) {}
}
