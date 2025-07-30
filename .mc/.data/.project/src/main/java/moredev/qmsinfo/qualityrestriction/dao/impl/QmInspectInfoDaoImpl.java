package moredev.qmsinfo.qualityrestriction.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import moredev.qmsinfo.qualityrestriction.dao.QmInspectInfoDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: QmInspectInfoDaoImpl //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/11 10:21
 */
@Repository
public class QmInspectInfoDaoImpl extends BaseDaoImpl<QmInspectInfo> implements QmInspectInfoDao {
    @Override
    public List<Map<String, Object>> queryInspectMsg(String docNo, String dataAuth) {
        String sql = "SELECT T1.DOC_NO as 检验单号, T2.VALUE AS 检验阶别,T4.VALUE AS 状态,T8.VALUE AS 判定结果,\n" +
                "T1.CONNECT_DOC as 关联单号,t5.NAME as 送检部门,\n" +
                "TO_CHAR(T1.TEST_END_TIME,'YYYY-MM-DD HH24:MI:SS') AS 送检时间, \n" +
                "T6.NAME AS 送检人,TO_CHAR(T1.SEND_END_TIME,'YYYY-MM-DD HH24:MI:SS') AS 检验时间,\n" +
                "T7.NAME AS 检验人 \n" +
                "FROM T_QM_INSPECT_INFO T1 \n" +
                "LEFT JOIN SY_DICT_VAL T2 \n" +
                "ON T1.TEST_STEP = T2.CODE AND T2.DICT_CODE = 'TEST_STEP' \n" +
                "LEFT JOIN SY_DICT_VAL T4 \n" +
                "ON T1.STATUS = T4.CODE  AND T4.DICT_CODE = 'QM_DOC_STATUS' \n" +
                "LEFT JOIN SY_DEPT T5 ON T5.ID = T1.SEND_DEPT \n" +
                "LEFT JOIN SY_USER T6 ON T6.ID = T1.SEND_USER \n" +
                "LEFT JOIN SY_USER T7 ON T7.ID = T1.TEST_USER  \n" +
                "LEFT JOIN SY_DICT_VAL T8 \n" +
                "ON T1.TEST_RESULT = T8.CODE AND T8.DICT_CODE = 'TEST_RESULT' \n" +
                "WHERE T1.DOC_NO =? AND T1.DATA_AUTH=?  ";
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<Map<String,Object>> list = daoSupport.queryForMapList(sql,docNo,dataAuth);
        return CollectionUtils.isNotEmpty(list)?list: ListKit.empty();
    }
}
