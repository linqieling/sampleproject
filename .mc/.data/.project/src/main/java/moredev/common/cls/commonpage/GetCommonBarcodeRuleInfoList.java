
package moredev.common.cls.commonpage;

import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
import com.more.buss.db.baseinfo.material.CoItemView;
import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.tools.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 视图公用类
 *
 * @author 张庭枫
 * 2023-07-13
 */
public class GetCommonBarcodeRuleInfoList implements FuncService {
    private static final Logger log = LoggerFactory.getLogger(GetCommonBarcodeRuleInfoList.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        //组织机构
        String dataAuth = context.getUserPrincipal().getDataAuth();
        CommModelService commModelService = context.getCommModelService();
        //前端的查询条件对象
        CommSearchDto commSearchDto = commModelService.getCommSearch(context.getRequest());
        //查询条件
        List<WhereDto> list = commSearchDto.getSearchParaList();
        // 分页对象
        McPager page = commSearchDto.getMcPager();
        Map<String, Object> paramMap = new HashMap<String, Object>();
        if (StrKit.isBlank(dataAuth)) {
            dataAuth = context.getUserPrincipal().getDataAuth();
        }
        try {
            String[] titleHeader = {"组织机构", "条码名称", "解析类型", "编码类型", "是否默认"};
            String[] titleField = {"dataAuth", "ruleName", "tbrAnalyticType", "barcodeType", "isDefault"};
            List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < titleHeader.length; i++) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("headerName", titleHeader[i]);
                map.put("field", titleField[i]);
                listMap.add(map);
            }

            StringBuilder sql = new StringBuilder();
            sql.append("SELECT\n")
                    .append("\tT1.ID,\n")
                    .append("\tT1.RULE_NAME,\n")
                    .append("\tT2.VALUE AS ANALYTIC_TYPE,\n")
                    .append("\tT3.VALUE AS BARCODE_TYPE, \n")
                    .append("\tT1.IS_DEFAULT\n")
                    .append("FROM\n")
					.append("\tT_CO_BARCODE_RULE T1\n")
                    .append("\tLEFT JOIN ( SELECT CODE, VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'TBR_ANALYTIC_TYPE' ) T2 ON T2.CODE = T1.ANALYTIC_TYPE\n")
                    .append("\tLEFT JOIN ( SELECT CODE, VALUE FROM SY_DICT_VAL WHERE DICT_CODE = 'BARCODE_TYPE' ) T3 ON T3.CODE = T1.BARCODE_TYPE \n")
                    .append("WHERE\n")
                    .append("\tT1.DATA_AUTH = :dataAuth\n");
            paramMap.put("dataAuth", dataAuth);
            //过滤条件
            if (list != null && list.size() > 0) {
                for (WhereDto whereDto : list) {
                    if (StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
                        if (whereDto.getPageSearchColNo().trim().equals("ruleName")) {
                            if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
                                sql.append(" AND T1.RULE_NAME " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
                            }
                        }
                    }
                }
            }
            PagingResult<CoBarcodeRule> pagingResult = context.getDaoSupport().pageForBeanList(sql.toString(), paramMap, page, CoBarcodeRule.class);
            return (T) DataUtils.resultPage(pagingResult, listMap, null);
        } catch (Exception e) {
            e.printStackTrace();
            log.error(String.valueOf(e));
            return DataUtils.fail("查询条码规则失败" + e.getMessage());
        }
    }

    /**
     * 公用列表控件，在修改查看页面时，通过数据库保存的值获取页面显示值
     *
     * @param value 数据库保存的值
     * @return 页面显示值
     */
    public <T> String getShowValue(T value) {
        return "";
    }

}
