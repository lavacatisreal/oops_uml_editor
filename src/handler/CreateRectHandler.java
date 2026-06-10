package handler;

import model.BasicObject;
import model.RectangleObject;
import model.UMLModel;
import view.CanvasPanel;

public class CreateRectHandler extends CreateObjectHandler {

    public CreateRectHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected BasicObject createObject(int x, int y) {
        return new RectangleObject(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

}