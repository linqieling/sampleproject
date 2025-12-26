package moredev.mesinfo.productionplan.productiontasks.dao;

import java.util.List;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonDao;
import moredev.mesinfo.productionplan.productiontasks.model.dto.ProjectMaterialDTO;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectDetail;

/**
 * @author cqf
 * @version 1.0
 * @Description:工单BOM操作
 * @date 2024年9月9日 上午11:21:41
 */
public class ProjectDetailDao extends CommonDao {
	/**
	 * 数据库操作对象
	 */
    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
    
    /**
     * 根据工单信息获取工单BOM
     * @param projectId
     * @return
     */
    public List<ProjectMaterialDTO> getDetailByProjectId(String projectId){
    	
    	String sql = "SELECT tppd.ID, item.ITEM_CODE,item.ID itemCodeId, item.ITEM_NAME, item.ITEM_SPEC, tppd.ITEM_QTY AS singleQty\r\n" + 
    			"FROM T_PM_PROJECT_DETAIL tppd\r\n" + 
    			"LEFT JOIN T_CO_ITEM item ON item.ID = tppd.ITEM_CODE_ID\r\n" + 
    			"WHERE tppd.PROJECT_ID = ? ";
    	
    	return daoSupport.queryForBeanList(sql, new Object[] {projectId}, ProjectMaterialDTO.class);
    }

}

