
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
/**
 * 
 * @ClassName: GetWorkCenterSelectSourceServiceImpl
 * @Description:  包装操作--获取工作中心下拉框数据  c33d98d15e3748f68636f580a37688ec
 * @author wangxiang
 * @date 2023-02-27 15:16:41
 */
public class  GetWorkCenterSelectSourceServiceImpl implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StrKit.isBlank(DataUtils.getString(dataMap, "areaId"))) {
				return DataUtils.fail("必传参数为空");
			}
			String areaId = DataUtils.getString(dataMap, "areaId");
			String dataAuth = DataUtils.getString(dataMap, "dataAuth");
			return (T)Result.success(getWorkCenterSelectSource(areaId, dataAuth));
		} catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("获取工作中心下拉框数据失败，失败原因为：" + e.getMessage());
		}
	}

	private List<CoArea> getWorkCenterSelectSource(String areaId, String dataAuth) {
		String sql = " SELECT T.ID,T.AREA_SN,T.AREA_NAME FROM T_CO_AREA T "
				+ " LEFT JOIN T_CO_GROUP P ON P.GROUP_CODE = T.GROUP_CODE AND P.DATA_AUTH = T.DATA_AUTH  "
				+ " WHERE T.PARENT_ID = ? AND T.IS_VALID = 'Y' AND T.DATA_AUTH = ? AND P.GROUP_TYPE = '4' ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {areaId,dataAuth}, CoArea.class);
	}
}
