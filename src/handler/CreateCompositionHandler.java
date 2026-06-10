package handler;

import model.BasicObject;
import model.UMLModel;
import model.link.CompositionLink;
import model.link.LinkObject;
import view.CanvasPanel;


public class CreateCompositionHandler extends CreateLinkHandler {


    public CreateCompositionHandler(UMLModel model, CanvasPanel canvasPanel) {
        super(model, canvasPanel);
    }

    @Override
    protected LinkObject createLink(BasicObject source, int sourcePort,
                                     BasicObject target, int targetPort) {
        return new CompositionLink(source, sourcePort, target, targetPort);
    }
}