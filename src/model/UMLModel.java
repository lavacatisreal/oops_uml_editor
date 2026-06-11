package model;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class UMLModel {
	private ArrayList<UMLObject> objects;

	public static class PortHit {
		private LinkEndpoint endpoint;
		private int portIndex;

		public PortHit(LinkEndpoint endpoint, int portIndex) {
			this.endpoint = endpoint;
			this.portIndex = portIndex;
		}

		public LinkEndpoint getEndpoint() {
			return endpoint;
		}

		public BasicObject getObject() {
			return (BasicObject) endpoint;
		}

		public int getPortIndex() {
			return portIndex;
		}
	}

	public UMLModel() {
		objects = new ArrayList<>();
	}

	public void add(UMLObject obj) {
		objects.add(obj);
	}

	public List<UMLObject> getAll() {
		return objects.stream()
			.sorted(Comparator.comparingInt(UMLObject::getDepth).reversed())
			.collect(Collectors.toList());
	}

	public UMLObject findTopObjectAt(int x, int y) {
		List<UMLObject> list = getAll();
		for (int i = list.size() - 1; i >= 0; i--) {
			UMLObject obj = list.get(i);
			if (obj.contains(x, y)) {
				return obj;
			}
		}
		return null;
	}

	public UMLObject findTopNonLinkObjectAt(int x, int y) {
		List<UMLObject> list = getAll();
		for (int i = list.size() - 1; i >= 0; i--) {
			UMLObject obj = list.get(i);
			if (!obj.isLink() && obj.contains(x, y)) {
				return obj;
			}
		}
		return null;
	}

	public PortHit findTopPortAt(int x, int y) {
		List<UMLObject> list = getAll();
		for (int i = list.size() - 1; i >= 0; i--) {
			UMLObject obj = list.get(i);
			if (obj instanceof LinkEndpoint) {
				LinkEndpoint endpoint = (LinkEndpoint) obj;
				int portIndex = endpoint.getPortAt(x, y);
				if (portIndex != -1) {
					return new PortHit(endpoint, portIndex);
				}
			}
		}
		return null;
	}

	public void clearSelection() {
		for (UMLObject obj : objects) {
			obj.setSelected(false);
		}
	}
	
	public void clearHover() {
		for (UMLObject obj : objects) {
			obj.setHovered(false);
		}
	}

	public void selectOnly(UMLObject target) {
		clearSelection();
		if (target != null) {
			target.setSelected(true);
		}
	}

	public List<UMLObject> getSelectedObjects() {
		return objects.stream()
			.filter(UMLObject::isSelected)
			.collect(Collectors.toList());
	}

	public void selectObjectsInside(Rectangle area) {
		for (UMLObject obj : objects) {
			if (area.contains(obj.getBounds())) {
				obj.setSelected(true);
			}
		}
	}

	public void groupSelected() {
		List<UMLObject> selectedList = new ArrayList<>();
		for (UMLObject obj : objects) {
			if (obj.isSelected() && !obj.isLink()) {
				selectedList.add(obj);
			}
		}

		if (selectedList.size() < 2) return;

		UMLObject composite = new CompositeObject(selectedList);
		objects.removeAll(selectedList);
		objects.add(composite);

		composite.setSelected(false);
		for (UMLObject child : selectedList) {
			child.setSelected(false);
		}
	}

	public void ungroupSelected() {
		CompositeObject composite = null;
		int totalSelected = 0;
		for (UMLObject obj : objects) {
			if (obj.isSelected()) {
				if (obj.isGroup()) {
					composite = (CompositeObject) obj;
				}
				totalSelected += 1;
			}
		}
		if (composite != null && totalSelected == 1) {
			objects.addAll(composite.getChildren());
			objects.remove(composite);
		}
	}

	public void bringToFront(UMLObject obj) {
		obj.setDepth(Integer.MIN_VALUE);
		normalizeDepths();
	}

	private void normalizeDepths() {
		List<UMLObject> sorted = objects.stream()
			.sorted(Comparator.comparingInt(UMLObject::getDepth))
			.collect(Collectors.toList());
		for (int i = 0; i < sorted.size(); i++) {
			sorted.get(i).setDepth(i);
		}
	}
}
