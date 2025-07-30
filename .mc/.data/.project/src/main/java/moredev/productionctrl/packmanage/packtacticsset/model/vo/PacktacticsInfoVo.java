package moredev.productionctrl.packmanage.packtacticsset.model.vo;

import java.util.List;

import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsDetail;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsInfo;

public class PacktacticsInfoVo extends PackTacticsInfo{
	
	//包装策略明细
	List <PackTacticsDetail> detailList ;
	
	/**
	 * 关联关系
	 */
	List<PackTacticsConnectInfoVo> connectInfoList;

	public List<PackTacticsDetail> getDetailList() {
		return detailList;
	}

	public void setDetailList(List<PackTacticsDetail> detailList) {
		this.detailList = detailList;
	}

	public List<PackTacticsConnectInfoVo> getConnectInfoList() {
		return connectInfoList;
	}

	public void setConnectInfoList(List<PackTacticsConnectInfoVo> connectInfoList) {
		this.connectInfoList = connectInfoList;
	}

	

}
