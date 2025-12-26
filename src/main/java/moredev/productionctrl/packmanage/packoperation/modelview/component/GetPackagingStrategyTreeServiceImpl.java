
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.productionctrl.packmanage.packtacticsset.model.vo.PackTacticsDetailVo;

import java.util.List;
import java.util.Map;
/**
 * 
 * @ClassName: GetPackagingStrategyTreeServiceImpl
 * @Description: 根据产品获取包装策略 2739e7f35283412d8648b43820b69057
 * @author wangxiang
 * @date 2023-02-27 16:33:18
 */
public class GetPackagingStrategyTreeServiceImpl implements FuncService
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
			if(dataMap == null || StrKit.isBlank(DataUtils.getString(dataMap, "modelCodeId"))) {
				return (T)Result.fail("必传参数为空");
			}
			String modelCodeId = DataUtils.getString(dataMap, "modelCodeId");
			String dataAuth = context.getUserPrincipal().getDataAuth();
			return (T)Result.success(getPackagingStrategyTree(modelCodeId, dataAuth)); 
		} catch (Exception e) { 
			e.printStackTrace();
			return (T)Result.fail("查询包装策略失败，失败原因为" + e.getMessage());
		}
	}

	private List<PackTacticsDetailVo> getPackagingStrategyTree(String modelCodeId, String dataAuth) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T.*,T1.LABEL_NAME  AS LABEL_NAME,T2.RULE_NAME AS SN_CHECK_RULE_NAME,T3.CONFIGURE_NAME AS SN_GEN_RULE_NAME ");
		sb.append(" FROM  T_PACK_TACTICS_DETAIL T  ");
		sb.append(" LEFT JOIN  T_CO_LABEL_TEMPLATE T1 ON T.LABEL_ID = T1.ID ");
		sb.append(" LEFT JOIN  T_CO_BARCODE_RULE  T2 ON T.SN_CHECK_RULE = T2.ID ");
		sb.append(" LEFT JOIN  T_CO_SN_CONFIGURE  T3 ON T.SN_GEN_RULE= T3.ID ");
		sb.append(" WHERE EXISTS ( SELECT 1 FROM T_PACK_TACTICS_CONNECT_INFO T4  ");
		sb.append(" 			 WHERE T.TACTICS_ID = T4.TACTICS_ID AND T4.SETTING_TYPE='2' AND T4.MODEL_CODE_ID = ? AND T4.DATA_AUTH = ? ");
		sb.append(" ) ");
        
		// 2024/08/29 lj #39629 增加没有包装策略没有维护校验规则时，取包装默认的校验规则  
		List<PackTacticsDetailVo> list = ServiceFacade.getDaoSupport().queryForBeanList(sb.toString(), new Object[] {modelCodeId,dataAuth}, PackTacticsDetailVo.class);
		String ruleSql = "SELECT ID, RULE_NAME FROM \n" +
						"\tT_CO_BARCODE_RULE\n" +
						"\tWHERE BARCODE_TYPE = '8'\n" +
						"\tAND IS_DEFAULT = 'Y'\n" +
						"\tAND DATA_AUTH = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> ruleMap = daoSupport.queryForMap(ruleSql, new Object[]{dataAuth});
		ruleMap = daoSupport.convertMapKey(ruleMap, MapKeyCaseType.UPPER);
		if(list != null && list.size() > 0) {
			for(PackTacticsDetailVo packContainerInfoTreeVo : list) {
				if(StrKit.isBlank(packContainerInfoTreeVo.getSnGenRule())) {
					packContainerInfoTreeVo.setSnGenRuleFlag("N");
				}else {
					packContainerInfoTreeVo.setSnGenRuleFlag("Y");
				}
				// 判断校验规则为空时且存在默认的包装校验规则时，将默认的包装规则值设置进去
				if (StrKit.isBlank(packContainerInfoTreeVo.getSnCheckRule())
						&& ruleMap != null
						&& StrKit.isNotBlank(String.valueOf(ruleMap.get("ID")))) {
					packContainerInfoTreeVo.setSnCheckRule(String.valueOf(ruleMap.get("ID")));
					packContainerInfoTreeVo.setSnCheckRuleName(String.valueOf(ruleMap.get("RULE_NAME")));
				}
//				if(StrKit.isBlank(packContainerInfoTreeVo.getLabelId())) {
//					packContainerInfoTreeVo.setLabelFlag("N");
//				}else {
//					packContainerInfoTreeVo.setLabelFlag("Y");
//				}
				packContainerInfoTreeVo.setLabelFlag(packContainerInfoTreeVo.getPrintLabel());
			}
		}
		return list;

	}
}
