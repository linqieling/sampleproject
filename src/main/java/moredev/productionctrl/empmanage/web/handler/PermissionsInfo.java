package moredev.productionctrl.empmanage.web.handler;

import com.sun.tools.javac.util.List;

import moredev.configinfo.peoplepermissions.model.entity.CoUserCompetence;
import moredev.configinfo.peoplepermissions.model.entity.CoUserWork;


public class PermissionsInfo {

	private List<CoUserCompetence> List;
	
	private List<CoUserWork> tList;

	public List<CoUserCompetence> getList() {
		return List;
	}

	public void setList(List<CoUserCompetence> list) {
		List = list;
	}

	public List<CoUserWork> gettList() {
		return tList;
	}

	public void settList(List<CoUserWork> tList) {
		this.tList = tList;
	}

	public PermissionsInfo(com.sun.tools.javac.util.List<CoUserCompetence> list,
			com.sun.tools.javac.util.List<CoUserWork> tList) {
		super();
		List = list;
		this.tList = tList;
	}
	
}
