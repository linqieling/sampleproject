package moredev.productionctrl.empmanage.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfo;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: EmpDutyInfo //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/10 15:30
 */
public interface EmpDutyInfoDao extends BaseDao<EmpDutyInfo> {
    List<Map<String,Object>> getEmpInfo(String[] numbers, String dataAuth);
}
