
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;
/**
 *
 * @author wzy
 * 2024-07-12
 */
public class CheckModelCodeId implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		String requestPostData = context.getRequestPostData();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		JSONObject requestData = new JSONObject(requestPostData);
		String techId = requestData.optString("techId");
		String productStep = requestData.optString("productStep");

		String productSide = requestData.optString("productSide");
		String modelCodeId = requestData.optString("modelCodeId");
		String[] modelCodes = modelCodeId.split(",");
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < modelCodes.length; i++) {
			String sql = "  SELECT COUNT(T4.ID) FROM T_CO_BOM T "
					+ "  LEFT JOIN T_CO_TECHNICS_MODEL T3 ON T.ID = T3.MODEL_CODE_ID "
					+ "  LEFT JOIN T_CO_TECHNICS T4 ON T3.TECH_ID = T4.ID  " + "  WHERE T.ID = ? "
					+ "  AND T4.PRODUCT_STEP = ? " + "  AND T4.PRODUCT_SIDE = ? " + "  AND T4.TECH_TYPE = '0'  ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, new Object[] { modelCodes[i], productStep, productSide });
			BussLogger.productInfo(this.getClass(), count + "------" + modelCodes[i]);
			if (count > 0) {
				list.add(modelCodes[i]);
			}
		}

		return (T) Result.success(list);
	}
}
