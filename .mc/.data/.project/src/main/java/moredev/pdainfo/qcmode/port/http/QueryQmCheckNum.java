
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
 * 查询检验结果信息的不良数量
 * @author 李长斌
 * 2023-03-22
 */
public class QueryQmCheckNum implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		HttpServletRequest request = context.getRequest();
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String requestInfo=CommonMethod.paramsString(request,logging);
		
        //检验单号
        String docNo = context.getRequest().getParameter("docNo");
        //SN
        String itemSn = context.getRequest().getParameter("itemSn");
        //检验数量
        String checkNum = context.getRequest().getParameter("checkNum");
        
        boolean res=true;
        StringBuffer message=new StringBuffer();
            try {
                List<Map<String,Object>> allErrorQtyList =dataBaseUtils.queryQmErrorQty(docNo, itemSn, dataAuth);
				BigDecimal bigDecimal1=new BigDecimal(StrKit.toString(allErrorQtyList.get(0).get("SUM_ERROR_QTY")));
				BigDecimal bigDecimal2=new BigDecimal(checkNum);
				if (bigDecimal2.compareTo(bigDecimal1)<0) {
					return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("检验数量不能低于已保存的不良数量总和"));
				}
            }catch(Exception e) {
            	logging.error("===========查询检验结果信息的不良数量异常开始===========");
    			logging.error("e=" + this.getClass(), e);
    			logging.error("===========查询检验结果信息的不良数量异常结束===========");
    			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("查询检验结果信息的不良数量失败"));
            }
		return Result.success("查询成功");
	}
}