package handler;

import model.BasicObject;
import model.UMLModel;
import model.link.GeneralizationLink;
import model.link.LinkObject;
import view.CanvasPanel;

public class CreateGeneralizationHandler extends CreateLinkHandler {

    public CreateGeneralizationHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected LinkObject createLink(BasicObject source, int sourcePort,
                                     BasicObject target, int targetPort) {
        return new GeneralizationLink(source, sourcePort, target, targetPort);
    }
}