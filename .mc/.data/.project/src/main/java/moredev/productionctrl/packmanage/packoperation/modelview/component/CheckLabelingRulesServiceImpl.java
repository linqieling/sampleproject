
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.barcodeconfig.rule.RuleOperation;
import com.more.mes.common.production.scansn.ScanSnResult;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.mes.common.utils.tools.enums.WipBussEnumsContains.OrderResultEnum;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
/**
 * 
 * @ClassName: CheckLabelingRulesServiceImpl
 * @Description: 产品包装--校验容器SN规则
 * @author wangxiang
 * @date 2023-03-01 11:07:53
 * @Description old 7024e9d7bb014ccd888db5ad9ef2d41a new  da15c921c333425bb107adbf70833816
 */
public class CheckLabelingRulesServiceImpl implements FuncService
{
	private static final Log log = LogFactory.getLog(CheckLabelingRulesServiceImpl.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "snCheckRuleId")) || StringUtils.isBlank(DataUtils.getString(dataMap, "containerSn"))) {
				return DataUtils.fail("必传参数为空");
			}
			String containerSn = DataUtils.getString(dataMap, "containerSn");
			String dataAuth = context.getUserPrincipal().getDataAuth();
			ScanSnResult scanSnResult = new RuleOperation(context.getDaoSupport()).checkBarcode(containerSn, DataUtils.getString(dataMap, "snCheckRuleId")
					, context.getUserPrincipal().getUserDetails(), dataAuth);
			String result = scanSnResult.getResult();
			if (Objects.deepEquals(result, OrderResultEnum.OK.getCode())) {
				int num = new PackSnInfoDao().checkContainerSnOrProSn(containerSn, dataAuth);
				if(num != 0) {
					return (T) Result.fail(containerSn + "容器SN已存在");
				}
				return (T) Result.success(containerSn + "，容器SN校验通过");
			}
			log.info(scanSnResult.getMsg());
			return (T) Result.fail("容器SN不符合条码校验规则");
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("校验容器SN失败，失败原因为：" + e.getMessage());
		}
	}
}
