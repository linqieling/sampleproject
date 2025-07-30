package moredev.productionplan.productpointlist.prepartamplate.dao;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName	检查模板dao层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月1日下午5:40:07
 */
public class PrepareTemplateItemDao {

	public int isExistTemplateName(String templateName, String dataAuth, String id) {
		// TODO Auto-generated method stub
		String sqlWhere="AND ID != ?";
		List<Object> list=new ArrayList<Object>();
		list.add(templateName);
		list.add(dataAuth);
		String sql ="SELECT COUNT(*) FROM T_PM_PREPARE_TEMPLATE   T WHERE T.TEMPLATE_NAME   = ? AND T.DATA_AUTH=? ";
		if (StrKit.isNotBlank(id)) {
			sql +=sqlWhere;
			list.add(id);
		}
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,list.toArray());
		return count;
	}
	

}
