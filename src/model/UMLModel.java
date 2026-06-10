package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import model.link.LinkObject;

public class UMLModel {
	private ArrayList<UMLObject> objects;
	
	public UMLModel() {
		objects= new ArrayList<>();
	}
	
	public void add(UMLObject obj) {
		objects.add(obj);
	}
	
	public List<UMLObject> getAll() {
	    // depth 大的先畫（底層），depth 小的後畫（上層）降冪排序
	    return objects.stream()
	        .sorted(Comparator.comparingInt(UMLObject::getDepth).reversed())
	        .collect(Collectors.toList());
	}
	// 收集所有 selected 非 Link 物件，包成 CompositeObject
	public void groupSelected() {
		List<UMLObject> selectedList=new ArrayList<>();
		for(UMLObject obj:objects) {
			if(obj.isSelected() && !(obj instanceof LinkObject)) {
				selectedList.add(obj);
			}
		}
		
		if(selectedList.size()<2) return;
		
		UMLObject composite = new CompositeObject(selectedList);
		objects.removeAll(selectedList);
		objects.add(composite);
		
		composite.setSelected(false);
		for(UMLObject child:selectedList) {
			child.setSelected(false);
		}
	}
	//找到 selected 的 Composite，展開其 children
	public void ungroupSelected() {
		CompositeObject composite=null;
		int totalSelected=0;
		for(UMLObject obj:objects) {
			if(obj.isSelected()) {
				if(obj instanceof CompositeObject) {
					composite = (CompositeObject)obj;
				}
				totalSelected+=1;
			}
		}
		if(composite != null && totalSelected==1) {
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
