package moredev.productionplan.productpointlist.prepartamplate.service;

import moredev.productionplan.productpointlist.prepartamplate.dao.PrepareTemplateItemDao;

/**
 * @ClassName		检查模板业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月1日下午5:40:33
 */
public class PrepareTemplateItemService {
	PrepareTemplateItemDao prepareTemplateItemDao=new PrepareTemplateItemDao();
	public int isExistTemplateName(String templateName, String dataAuth, String id) {
		// TODO Auto-generated method stub
		int count=prepareTemplateItemDao.isExistTemplateName(templateName,dataAuth,id);
		return count;
	}

}
