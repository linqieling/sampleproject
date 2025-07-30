
package moredev.systemmodel.datacollection.port.http;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;

/**
 *
 * N2 Terminal根据Where语句获取ESOP信息
 * @author 张庭枫
 * 2023-07-20
 */
public class GetEsopInfoByWhere implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetEsopInfoByWhere.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
        try {
            Map<String, String[]> paramMap = context.getParamMap();
            LOGGER.info("DCT调用接口==={}, 入参==={}", "GetEsopInfoByWhere", paramMap);
            String sqlWhere = paramMap.get("wherestr")[0];
            LOGGER.info("=======本次GetEsopInfoByWhere输入的sqlWhere语句:{}========", sqlWhere);
            List<Map<String, Object>> dataList = DctService.GetEsopInfoByWhere(sqlWhere);
            LOGGER.info("=======本次GetEsopInfoByWhere输出的dataList数据:{}========", dataList);
            return dataList;
        } catch (Exception e) {
            return new HashMap<>().put("Error", e.toString());
        }
	}

}
