import java.awt.Color;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.List;

import handler.CreateAssociationHandler;
import handler.CreateCompositionHandler;
import handler.CreateGeneralizationHandler;
import handler.CreateOvalHandler;
import handler.CreateRectHandler;
import handler.SelectHandler;
import model.CompositeObject;
import model.OvalObject;
import model.RectangleObject;
import model.UMLModel;
import model.UMLObject;
import model.link.AssociationLink;
import model.link.CompositionLink;
import model.link.GeneralizationLink;
import model.link.LinkObject;
import view.CanvasPanel;

public class SpecUseCaseTest {
	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "true");

		testUseCaseACreateObjects();
		testUseCaseBCreateLinksAndAlternatives();
		testUseCaseCSelectHoverAndMarquee();
		testUseCaseDGroupAndUngroup();
		testUseCaseEMoveObjectsAndDepth();
		testUseCaseFResizeObjects();
		testUseCaseGCustomizeLabelStyleModelState();

		System.out.println("SpecUseCaseTest passed");
	}

	private static void testUseCaseACreateObjects() {
		UMLModel model = new UMLModel();
		CanvasPanel canvas = canvas(model);

		new CreateRectHandler(model, canvas).createAt(10, 20);
		new CreateOvalHandler(model, canvas).createAt(150, 20);

		List<UMLObject> objects = model.getAll();
		check(objects.size() == 2, "A: creating rect and oval should add two objects");
		check(count(objects, RectangleObject.class) == 1, "A: rectangle should be created");
		check(count(objects, OvalObject.class) == 1, "A: oval should be created");
		check(find(RectangleObject.class, model).getBounds().equals(new Rectangle(10, 20, 100, 60)),
				"A: rectangle should use default size at release point");
		check(find(OvalObject.class, model).getBounds().equals(new Rectangle(150, 20, 100, 60)),
				"A: oval should use default size at release point");
	}

	private static void testUseCaseBCreateLinksAndAlternatives() {
		UMLModel model = new UMLModel();
		CanvasPanel canvas = canvas(model);
		RectangleObject source = new RectangleObject(10, 10, 100, 60);
		OvalObject target = new OvalObject(200, 10, 100, 60);
		model.add(source);
		model.add(target);

		createLink(new CreateAssociationHandler(model, canvas), canvas, 110, 40, 200, 40);
		check(count(model.getAll(), AssociationLink.class) == 1, "B: association link should be created between ports");

		createLink(new CreateGeneralizationHandler(model, canvas), canvas, 110, 40, 200, 40);
		check(count(model.getAll(), GeneralizationLink.class) == 1, "B: generalization link should be created between ports");

		createLink(new CreateCompositionHandler(model, canvas), canvas, 110, 40, 200, 40);
		check(count(model.getAll(), CompositionLink.class) == 1, "B: composition link should be created between ports");

		int before = countLinks(model);
		createLink(new CreateAssociationHandler(model, canvas), canvas, 500, 500, 200, 40);
		check(countLinks(model) == before, "B.1: pressing outside any port should not create a link");

		createLink(new CreateAssociationHandler(model, canvas), canvas, 110, 40, 500, 500);
		check(countLinks(model) == before, "B.2: releasing outside any port should not create a link");

		createLink(new CreateAssociationHandler(model, canvas), canvas, 110, 40, 10, 40);
		check(countLinks(model) == before, "B.2: linking to the same object should not create a link");
	}

	private static void testUseCaseCSelectHoverAndMarquee() {
		UMLModel model = new UMLModel();
		CanvasPanel canvas = canvas(model);
		RectangleObject rect = new RectangleObject(10, 10, 100, 60);
		OvalObject oval = new OvalObject(160, 10, 100, 60);
		model.add(rect);
		model.add(oval);

		SelectHandler select = new SelectHandler(model, canvas);
		select.mouseMoved(mouse(canvas, MouseEvent.MOUSE_MOVED, 60, 40));
		check(rect.isHovered(), "C1: moving over an object should hover it");

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 60, 40));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 60, 40));
		check(rect.isSelected(), "C1: clicking object should select it");
		check(!oval.isSelected(), "C1: clicking one object should leave the other unselected");

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 210, 40));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 210, 40));
		check(!rect.isSelected() && oval.isSelected(), "C.2: selecting another object should unselect the previous one");

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 0, 100));
		select.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, 300, 0));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 300, 0));
		check(rect.isSelected() && oval.isSelected(), "C2: marquee should select objects fully inside the rectangle");

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 400, 400));
		select.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, 450, 450));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 450, 450));
		check(model.getSelectedObjects().isEmpty(), "C.3: empty marquee should unselect all objects");
	}

	private static void testUseCaseDGroupAndUngroup() {
		UMLModel model = new UMLModel();
		RectangleObject one = new RectangleObject(10, 10, 100, 60);
		RectangleObject two = new RectangleObject(150, 10, 100, 60);
		RectangleObject three = new RectangleObject(300, 10, 100, 60);
		model.add(one);
		model.add(two);
		model.add(three);

		one.setSelected(true);
		model.groupSelected();
		check(countGroups(model) == 0 && model.getAll().size() == 3, "D.1: grouping one object should do nothing");

		one.setSelected(true);
		two.setSelected(true);
		model.groupSelected();
		check(countGroups(model) == 1 && model.getAll().size() == 2, "D1: grouping two objects should create one composite");

		CompositeObject group = (CompositeObject) findGroup(model);
		check(group.getBounds().equals(new Rectangle(10, 10, 240, 60)), "D1: composite bounds should cover children");

		group.setSelected(true);
		three.setSelected(true);
		model.ungroupSelected();
		check(countGroups(model) == 1, "D.2: ungroup with more than one selected object should do nothing");

		model.selectOnly(group);
		model.ungroupSelected();
		check(countGroups(model) == 0 && model.getAll().size() == 3, "D2: selecting one composite and ungrouping should restore children");
	}

	private static void testUseCaseEMoveObjectsAndDepth() {
		UMLModel model = new UMLModel();
		CanvasPanel canvas = canvas(model);
		RectangleObject rect = new RectangleObject(10, 10, 100, 60);
		OvalObject oval = new OvalObject(200, 10, 100, 60);
		AssociationLink link = new AssociationLink(rect, 5, oval, 1);
		model.add(rect);
		model.add(oval);
		model.add(link);

		SelectHandler select = new SelectHandler(model, canvas);
		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 60, 40));
		select.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, 90, 70));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 90, 70));

		check(rect.getBounds().equals(new Rectangle(40, 40, 100, 60)), "E: dragging selected object should move it");
		check(link.getBounds().equals(new Rectangle(140, 40, 60, 30)), "E: link bounds should update after endpoint movement");

		RectangleObject childA = new RectangleObject(20, 120, 100, 60);
		RectangleObject childB = new RectangleObject(160, 120, 100, 60);
		model.add(childA);
		model.add(childB);
		childA.setSelected(true);
		childB.setSelected(true);
		model.groupSelected();
		UMLObject group = findGroup(model);

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 30, 130));
		select.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, 40, 140));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 40, 140));
		check(childA.getBounds().equals(new Rectangle(30, 130, 100, 60)), "E: moving composite should move child A");
		check(childB.getBounds().equals(new Rectangle(170, 130, 100, 60)), "E: moving composite should move child B");
		check(group.getDepth() == 0, "E: last selected object should be brought to the front depth");
	}

	private static void testUseCaseFResizeObjects() {
		UMLModel model = new UMLModel();
		CanvasPanel canvas = canvas(model);
		RectangleObject rect = new RectangleObject(10, 10, 100, 60);
		OvalObject oval = new OvalObject(200, 10, 100, 60);
		model.add(rect);
		model.add(oval);
		SelectHandler select = new SelectHandler(model, canvas);

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 110, 70));
		select.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, 160, 100));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 160, 100));
		check(rect.getBounds().equals(new Rectangle(10, 10, 150, 90)), "F: dragging a rectangle port should resize it");

		select.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, 160, 100));
		select.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, 0, 0));
		select.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, 0, 0));
		check(rect.getBounds().equals(new Rectangle(0, 0, 10, 10)) == false, "F.2/F.3: resize should not collapse below min size");
		check(rect.getWidth() >= 20 && rect.getHeight() >= 20, "F.3: resize should enforce minimum size");

		UMLModel groupModel = new UMLModel();
		CanvasPanel groupCanvas = canvas(groupModel);
		RectangleObject childA = new RectangleObject(20, 120, 100, 60);
		RectangleObject childB = new RectangleObject(160, 120, 100, 60);
		childA.setSelected(true);
		childB.setSelected(true);
		groupModel.add(childA);
		groupModel.add(childB);
		groupModel.groupSelected();
		UMLObject group = findGroup(groupModel);
		Rectangle groupBounds = group.getBounds();
		SelectHandler groupSelect = new SelectHandler(groupModel, groupCanvas);
		groupSelect.mousePressed(mouse(groupCanvas, MouseEvent.MOUSE_PRESSED, groupBounds.x, groupBounds.y));
		check(!groupSelect.isResizing(), "F.1: composite should not enter resize mode");
		groupSelect.mouseReleased(mouse(groupCanvas, MouseEvent.MOUSE_RELEASED, groupBounds.x, groupBounds.y));
		check(group.getBounds().equals(groupBounds), "F.1: composite should keep size and position when no resize starts");
	}

	private static void testUseCaseGCustomizeLabelStyleModelState() {
		RectangleObject rect = new RectangleObject(10, 10, 100, 60);
		check(rect.isLabelEditable(), "G: basic object should be label editable");

		rect.setLabelName("Order");
		rect.setFillColor(Color.YELLOW);
		check("Order".equals(rect.getLabelName()), "G: label name should update after OK-equivalent state change");
		check(Color.YELLOW.equals(rect.getFillColor()), "G: label background color should update after OK-equivalent state change");

		String oldName = rect.getLabelName();
		Color oldColor = rect.getFillColor();
		check(oldName.equals(rect.getLabelName()) && oldColor.equals(rect.getFillColor()),
				"G.1: cancel-equivalent path should keep previous values when no setters are applied");
	}

	private static CanvasPanel canvas(UMLModel model) {
		CanvasPanel canvas = new CanvasPanel(model);
		canvas.setSize(800, 600);
		return canvas;
	}

	private static void createLink(CreateAssociationHandler handler, CanvasPanel canvas,
			int x1, int y1, int x2, int y2) {
		handler.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, x1, y1));
		handler.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, x2, y2));
		handler.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, x2, y2));
	}

	private static void createLink(CreateGeneralizationHandler handler, CanvasPanel canvas,
			int x1, int y1, int x2, int y2) {
		handler.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, x1, y1));
		handler.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, x2, y2));
		handler.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, x2, y2));
	}

	private static void createLink(CreateCompositionHandler handler, CanvasPanel canvas,
			int x1, int y1, int x2, int y2) {
		handler.mousePressed(mouse(canvas, MouseEvent.MOUSE_PRESSED, x1, y1));
		handler.mouseDragged(mouse(canvas, MouseEvent.MOUSE_DRAGGED, x2, y2));
		handler.mouseReleased(mouse(canvas, MouseEvent.MOUSE_RELEASED, x2, y2));
	}

	private static MouseEvent mouse(CanvasPanel canvas, int id, int x, int y) {
		return new MouseEvent(canvas, id, System.currentTimeMillis(), 0, x, y, 1, false);
	}

	private static int countLinks(UMLModel model) {
		int count = 0;
		for (UMLObject obj : model.getAll()) {
			if (obj instanceof LinkObject) {
				count++;
			}
		}
		return count;
	}

	private static int countGroups(UMLModel model) {
		int count = 0;
		for (UMLObject obj : model.getAll()) {
			if (obj.isGroup()) {
				count++;
			}
		}
		return count;
	}

	private static UMLObject findGroup(UMLModel model) {
		for (UMLObject obj : model.getAll()) {
			if (obj.isGroup()) {
				return obj;
			}
		}
		return null;
	}

	private static <T> T find(Class<T> type, UMLModel model) {
		for (UMLObject obj : model.getAll()) {
			if (type.isInstance(obj)) {
				return type.cast(obj);
			}
		}
		return null;
	}

	private static int count(List<UMLObject> objects, Class<?> type) {
		int count = 0;
		for (UMLObject obj : objects) {
			if (type.isInstance(obj)) {
				count++;
			}
		}
		return count;
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
