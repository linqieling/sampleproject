
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
/**
 * 
 * @ClassName: UpdateContainerSnServiceImpl
 * @Description: 包装作业--修改容器SN
 * @author wangxiang
 * @date 2023-03-01 13:58:36
 * @Description  old 60d19535ed8447e1b950cdca63821553 new b5ffca1f21f843b6804ea0fa7afd45b1
 */
public class UpdateContainerSnServiceImpl  implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			Map<String, String> dataMap = DataUtils.getDataByWeb(context);
			if(dataMap == null || StringUtils.isBlank(DataUtils.getString(dataMap, "oldContainerSn"))
					|| StringUtils.isBlank(DataUtils.getString(dataMap, "newContainerSn"))) {
				return (T) Result.fail("必传参数为空");
			}
			String oldContainerSn = DataUtils.getString(dataMap, "oldContainerSn");
			String newContainerSn = DataUtils.getString(dataMap, "newContainerSn");
			String dataAuth = DataUtils.getString(dataMap, "dataAuth");
			String userId = DataUtils.getString(dataMap, "userId");
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
//			Date date = new Date();
//			SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
//			String dataStr = format.format(date);
//			if(newContainerSn.indexOf(dataStr) == -1) {
//				newContainerSn = dataStr + newContainerSn;
//			}
			String msg = new PackSnInfoDao().updateContainerSn(oldContainerSn, newContainerSn, dataAuth, userId);
			if(!msg.equals("1")) {
				throw new Exception(msg);
			}
			transactionManager.commit(transactionStatus);
			return (T) Result.success("操作成功", newContainerSn);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) { 
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return (T) Result.fail("修改容器SN失败，失败原因为：" + e.getMessage());
		}
	}
}
