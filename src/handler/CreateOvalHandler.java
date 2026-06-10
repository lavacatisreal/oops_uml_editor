package handler;

import model.BasicObject;
import model.OvalObject;
import model.UMLModel;
import view.CanvasPanel;

public class CreateOvalHandler extends CreateObjectHandler {

    public CreateOvalHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected BasicObject createObject(int x, int y) {
        return new OvalObject(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

}