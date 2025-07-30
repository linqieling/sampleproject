package moredev.productionctrl.technologymanagement.techitem.service;

import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CotechItemVo;

import java.util.List;

public interface TechItemService {
	public void addCotechItem(List<CoTechItem> coTechItems );
	public void addCotechItemSub(List<CoTechItemSub> CotechItemSub);
	public void deleteAllModelCodeId (String modelCodeId ,String productStep,List<String> productSideList,List<String> groupIdList);
	public CoTechItem querytCoTechItem(String modelCodeId);
	public List<CotechItemVo> queryCoTechItemSub(String modelCodeId,String productStep);
	public List<CotechItemVo> queryCoTechItemSub(String modelCodeId,String productStep,List<String> productSideList,List<String>  groupId);

  
 




}
