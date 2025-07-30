
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import org.json.JSONObject;

import java.util.HashMap;

/**
 * 查询是否存在条码规则根据半成品料号
 *
 * @author 张庭枫
 * 2023-08-03
 */
public class GetBarcodeRuleListByCodeId implements FuncService {
 
    /**
     * 有效标识
     */
    private final String TRUE = "Y";

    /**
     * 操作功能类源码
     *
     * @return T
     * @context 业务模型相关请求上下文
     */
    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        String requestPostData = context.getRequestPostData();
        JSONObject jsonObject = new JSONObject(requestPostData);
        String itemCodeId = (String) jsonObject.get("itemCodeId");
        IWrapper<CoTechItemRule> coTechItemRuleWrapper = WrapperBuilder
                .create(CoTechItemRule.class)
                .eq(CoTechItemRule::getIsEnabled, TRUE)
                .eq(CoTechItemRule::getItemCodeId, itemCodeId);
        CoTechItemRule coTechItemRule = ServiceFacade.getDaoSupport().find(coTechItemRuleWrapper);
        HashMap<String, String> map = new HashMap<>();
        if (coTechItemRule != null && coTechItemRule.getRuleId() != null) {
            CoBarcodeRule coBarcodeRule = ServiceFacade.getDaoSupport().find(coTechItemRule.getRuleId(), CoBarcodeRule.class);
            map.put("ruleName", coBarcodeRule.getRuleName());
            map.put("ruleId", coTechItemRule.getRuleId());
            return (T) Result.success(map);
        }
        return (T) Result.success("无对应条码规则! ",null);
    }
}
