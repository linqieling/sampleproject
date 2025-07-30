package moredev.dockmanagement.mobileterminal.service;

import moredev.dockmanagement.business.model.entity.DockCarAppoint;

/**
 * @Description:字段转换接口
 * @version 1.0
 * @author hqj
 * @date 2023年12月29日 下午2:51:12
 */
public interface TemplateValTranceService {

	public String dataTrance(DockCarAppoint dockCarAppoint, String pushNode);
}

