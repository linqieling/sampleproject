package moredev.productionctrl.technologymanagement.processflow.model.vo;
/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月12日 下午4:52:49
 */

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRoute;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteCount;

import java.util.List;
import java.util.Set;

public class TechnicsInfoVo {
	private CoTechnics coTechnics;
	private CoTechnicsRoute coTechnicsRoute;
	private List<CoTechnicsRouteCount> coTechnicsRouteCounts;
	private List<CoTechnicsModelVo> coTechnicsModelVos;
	private Set<String> hasBranchCoItemIdList;
	
	public CoTechnics getCoTechnics() {
		return coTechnics;
	}

	public void setCoTechnics(CoTechnics coTechnics) {
		this.coTechnics = coTechnics;
	}

	public CoTechnicsRoute getCoTechnicsRoute() {
		return coTechnicsRoute;
	}

	public void setCoTechnicsRoute(CoTechnicsRoute coTechnicsRoute) {
		this.coTechnicsRoute = coTechnicsRoute;
	}

	public List<CoTechnicsRouteCount> getCoTechnicsRouteCounts() {
		return coTechnicsRouteCounts;
	}

	public void setCoTechnicsRouteCounts(List<CoTechnicsRouteCount> coTechnicsRouteCounts) {
		this.coTechnicsRouteCounts = coTechnicsRouteCounts;
	}

	public List<CoTechnicsModelVo> getCoTechnicsModelVos() {
		return coTechnicsModelVos;
	}

	public void setCoTechnicsModelVos(List<CoTechnicsModelVo> coTechnicsModelVos) {
		this.coTechnicsModelVos = coTechnicsModelVos;
	}

	public Set<String> getHasBranchCoItemIdList() {
		return hasBranchCoItemIdList;
	}

	public void setHasBranchCoItemIdList(Set<String> hasBranchCoItemIdList) {
		this.hasBranchCoItemIdList = hasBranchCoItemIdList;
	}
}

