package moredev.productionctrl.empmanage.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.productionctrl.empmanage.dao.EmpDutyInfoDao;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: EmpDutyInfoDaoImpl //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/10 15:42
 */
@Repository
public class EmpDutyInfoDaoImpl extends BaseDaoImpl<EmpDutyInfo> implements EmpDutyInfoDao {
    @Override
    public List<Map<String,Object>> getEmpInfo(String[] numbers, String dataAuth) {
        String sql = "SELECT TO_CHAR(T1.ON_TIME,'yyyy-MM-dd hh24:mi:ss') as 操作时间, \n" +
                "            T2.NAME AS 操作员,A.VALUE AS 状态, \n" +
                "             T1.AREA_SN AS 线别,T1.WORKSTATION_SN AS 工作中心,T4.AREA_NAME  AS 工作中心名称, \n" +
                "            T5.AREA_NAME AS 线别名称 \n" +
                " FROM T_EMP_DUTY_INFO T1  \n" +
                " LEFT JOIN SY_USER T2 ON T2.ID = T1.EMP_ID \n" +
                " LEFT JOIN T_CO_AREA T4 \n" +
                " ON T4.AREA_SN = T1.WORKSTATION_SN AND T4.DATA_AUTH=T1.DATA_AUTH \n" +
                " LEFT JOIN T_CO_AREA T5 \n" +
                " ON T5.AREA_SN = T1.AREA_SN  AND T5.DATA_AUTH=T1.DATA_AUTH  \n" +
                " LEFT JOIN SY_DICT_VAL A \n" +
                " ON A.CODE = T1.STATUS AND A.DICT_CODE='DUTY_STATUS' \n" +
                " WHERE 1=1 \n" +
                " AND T1.DATA_AUTH=:dataAuth AND T1.MO_NUMBER \n" +
                " IN (:numbers)";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        Map paramMap = new HashMap<>();
        paramMap.put("numbers", StringUtils.join(numbers));
        paramMap.put("dataAuth",dataAuth);
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,paramMap);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }
}
