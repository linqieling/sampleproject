package moredev.dockmanagement.business.dao;

import java.util.List;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateBase;
import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateDetail;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;

/**
 * 描述：车辆预约表Dao接口
 * @author hqj
 * 2023-12-21
 */
public interface DockCarAppointDao extends BaseDao<DockCarAppoint> {

	DockMessageTemplateBase getDockMessageTemplateBase(String tmplId, String dataAuth);

	List<DockMessageTemplateDetail> getDockMessageTemplateDetail(String id, String keyType, String dataAuth);

	void deleteTmplInfo(List<String> baseIdList);

}