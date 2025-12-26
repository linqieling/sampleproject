package sync;

import com.google.gson.Gson;
import com.kingdee.bos.webapi.entity.RepoRet;
import com.kingdee.bos.webapi.sdk.K3CloudApi;

import bsh.ParseException;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


/**
 * erp获取数据测试类
 * @author suh
 *
 */
public class K3ConnectTest {
	
	@Test
	public void test123() throws java.text.ParseException {
		String dateStr = "2025-12-24T15:54:02.48";
        Date date = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
		// 解析字符串为Date对象
		date = sdf.parse(dateStr);
		System.out.println(date);
	}
	

    @Test
    public void ymlTest() {
        K3CloudApi client = new K3CloudApi();
        int pageIdx = 1;
        int pageSize = 10000;
        List<List<Object>> lists = null;
        try {
            int startPage = (pageIdx - 1) * pageSize;
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"BD_MATERIAL\",");
            sbf.append("\"FieldKeys\":\"FMATERIALID,FNumber,FName,FSpecification,FErpClsID,FCategoryID,FMaterialGroup.FNumber,FMODIFYDATE,FCREATEDATE,FBaseUnitId.FNumber,FMinStock,FMaxStock,FSafeStock,FExpPeriod,FOnlineLife,FMinPackCount,F_PJTS_Remark_tzk,F_PJTS_Text_83g,F_PJTS_Remark_tzk,F_LXVA_TEXT_APV,F_LXVA_TEXT_TZK,F_LXVA_INTEGER_CA9, F_LXVA_TEXT_QTR1\",");
            sbf.append("\"FilterString\": \"FCREATEDATE >= '2025-12-24 15:10:38.016' AND FForbidStatus = 'A' \",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":"+startPage+",");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\"");
            sbf.append(" }");
            System.out.println(sbf.toString());
            //调用接口
            lists = client.executeBillQuery(sbf.toString());
            System.out.println("接口返回结果1: ");
            lists.forEach(obj -> System.out.println(obj));
            System.out.println("行数："+lists.size());
        }catch (Exception e){
        }
    }


    @Test
    public void test() {
        String serverAddress = "192.168.2.223"; // 仪器 IP 地址
        int port = 5025; // 仪器端口号（通常为 5025）
        String scpiCommand = ":calc1:meas1:marker2:Y?"; // SCPI 指令
        System.out.println("[SCPI Client] 正在连接到仪器...");
        try (Socket socket = new Socket(serverAddress, port)) {
            // 设置超时时间
            socket.setSoTimeout(10000); // 10 秒超时
            System.out.println("[SCPI Client] 连接成功！");
            // 创建输出流（发送 SCPI 指令）
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            // 创建输入流（读取仪器响应）
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            // 发送目标 SCPI 指令
            System.out.println("[SCPI Client] 发送 SCPI 指令: " + scpiCommand);
            out.println(scpiCommand);
            // 读取仪器响应
            String response = in.readLine();
            System.out.println("[SCPI Client] 仪器响应: " + response);
        } catch (SocketTimeoutException e) {
            System.err.println("[SCPI Client] 读取超时: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[SCPI Client] 连接或通信错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

	@Test
	public void testSync() {
	    String dateStr = "2025-07-16T00:00:00";
	    Date date = null;
	    try {
	        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
	        // 解析字符串为Date对象
	        date = (Date) sdf.parse(dateStr);
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    System.out.println("date:"+date);
        String str = "\tSELECT\n" +
                "    CASE WHEN COALESCE(T.FMATERIALTYPE, '1') = '1' THEN '' ELSE '替代料' END AS FMATERIALTYPE,\n" +
                "    T.FREPLACEGROUP,\n" +
                "    T.FMEMO1,\n" +
                "    T8.VALUE AS ITEM_TYPE_VAL,\n" +
                "    T7.VALUE AS F_WORKSTATION_VAL,\n" +
                "    T.F_KD_STEP,\n" +
                "    T.FMUSTQTY,\n" +
                "    T.FSTDQTY,\n" +
                "    T.FNUMERATOR,\n" +
                "    T.FDENOMINATOR,\n" +
                "    T.FBILLNO,\n" +
                "    T.ID,\n" +
                "    T5.VALUE AS UNIT_NAME,\n" +
                "    T3.VALUE AS PRODUCT_STEP,\n" +
                "    T.PRODUCT_STEP AS PRODUCT_STEP_VAL,\n" +
                "    T.ITEM_UNIT,\n" +
                "    T.ITEM_CODE,\n" +
                "    T.ITEM_QTY,\n" +
                "    T.POINT_LOCATION,\n" +
                "    T2.ITEM_NAME,\n" +
                "    T2.ITEM_SPEC,\n" +
                "    T4.VALUE AS ITEM_GENRE,\n" +
                "    T.UG_DETAIL_ID,\n" +
                "    T6.VALUE AS UNIT_DESC,\n" +
                "    COALESCE(T5.VALUE :: TEXT, '') AS T5VALUE,\n" +
                "    T2.ID AS ITEM_ID,\n" +
                "    T4.VALUE AS ITEM_UNIT_NAME\n" +
                "FROM\n" +
                "    T_PM_PROJECT_DETAIL T\n" +
                "    LEFT JOIN T_PM_PROJECT_BASE T1 ON T.PROJECT_NO = T1.PROJECT_NO AND T.DATA_AUTH = T1.DATA_AUTH\n" +
                "    LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE = T2.ITEM_CODE AND T2.DATA_AUTH = T.DATA_AUTH\n" +
                "    LEFT JOIN SY_DICT_VAL T3 ON T3.CODE = T.PRODUCT_STEP AND T3.DICT_CODE = 'PRODUCT_STEP'\n" +
                "    LEFT JOIN SY_DICT_VAL T4 ON T4.CODE = T2.ITEM_GENRE AND T4.DICT_CODE = 'ITEM_GENRE'\n" +
                "    LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE = 'CI_UNIT' AND T.ITEM_UNIT = T5.CODE \n" +
                "    LEFT JOIN SY_DICT_VAL T7 ON T7.DICT_CODE = 'ITEM_STATION' AND T2.f_workstation = T7.CODE\n" +
                "    LEFT JOIN SY_DICT_VAL T8 ON T8.DICT_CODE = 'ITEM_TYPE' AND T2.item_type = T8.CODE\n" +
                "    LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE = 'CI_UNIT' AND T.item_unit = T6.CODE\n" +
                "WHERE\n" +
                "    1 = 1\n" +
                "    AND T.PROJECT_NO = ?\n" +
                "    AND T.DATA_AUTH = ?";
    }
	

    @Test
    public void connectK3(){
        try{
            //注意 1：此处不再使用参数形式传入用户名及密码等敏感信息，改为在登录配置文件中设置。
            //注意 2：必须先配置第三方系统登录授权信息后，再进行业务操作，详情参考各语言版本SDK介绍中的登录配置文件说明。
            //读取配置，初始化SDK
            String startTime = "2025-07-17 17:13:14";
            K3CloudApi client = new K3CloudApi();
            //请求参数，要求为json字符串
            StringBuffer sbf = new StringBuffer();
            sbf.append("{ ");
            sbf.append("\"FormId\":\"PRD_MO\",");
            sbf.append("\"FieldKeys\":\"FID,FBillNo,FBillType.FNumber,FMaterialId.FNumber,FSpecification,FMaterialName,FBomId,FMODIFYDATE,FCREATEDATE,FUnitId,FWorkShopID.FName,FQty,FPlanFinishDate,FPlanStartDate,FSaleOrderNo,FBillType.FNUMBER,FDocumentStatus,FBomId.FNUMBER,FEnTrustOrgId,FStatus,FSaleOrderEntrySeq,FReqSrc\",");
//            sbf.append("\"FilterString\": \"FCREATEDATE >= '"+startTime+"'\",");
            //sbf.append("\"FilterString\": \"FMODIFYDATE >= '"+startTime+"'\",");
//            sbf.append("\"FilterString\": \"FMATERIALID.FNumber = 'EPB-0GAC-0060M-001' AND FNumber = 'EPB-0GAC-0060M-001_Z1.0'\",");
            //sbf.append("\"FilterString\": \"FDocumentStatus = 'C' AND FCREATEDATE >= '"+startTime+"' AND FBillTypeID.FNumber IN ('XSDD01_SYS','XSDD02_BPW','XSDD03_BPW')\",");
//            sbf.append("\"FilterString\": \"FMATERIALID. = 'EPB-011-GAC-07'\",");
//            sbf.append("\"FilterString\": \"FBillNo = 'CGSL2025071419' AND FCreatorId != '119884'\",");
            sbf.append("\"FilterString\": \"FBillNo IN('2025年7月EPB半成品报废')  AND (FBillType.FNumber = '01' OR FBillType.FNumber = '02') \",");
//            sbf.append("\"FilterString\": \"FNumber = 'FK0-APTIV-00MCA-029' \",");
//            sbf.append("\"FilterString\": \" FDocumentStatus  = 'C'\",");
            //sbf.append("\"FilterString\":[],");
            sbf.append("\"OrderString\":\"FCREATEDATE\",");
            sbf.append("\"TopRowCount\":0,");
            sbf.append("\"StartRow\":0,");
            sbf.append("\"Limit\":10000,");
            sbf.append("\"SubSystemId\":\"\""); 
            sbf.append(" }");
            //List<List<Object>> lists = client.executeBillQuery(sbf.toString());
            //System.out.println(lists.get(844));
            List<List<Object>> lists = client.executeBillQuery(sbf.toString());
            System.out.println("接口返回结果2: ");
            lists.forEach(obj -> {
//                BigDecimal numerator = new BigDecimal(String.valueOf(obj.get(7)));//分子
//                BigDecimal denominator = new BigDecimal(String.valueOf(obj.get(8)));//分母
                System.out.println(obj);
            });
            System.out.println("行数："+lists.size());
            //System.out.println("行数："+lists.get(0).get(16));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void saveTest(){
        //注意 1：此处不再使用参数形式传入用户名及密码等敏感信息，改为在登录配置文件中设置。
        //注意 2：必须先配置第三方系统登录授权信息后，再进行业务操作，详情参考各语言版本SDK介绍中的登录配置文件说明。
        //读取配置，初始化SDK
        K3CloudApi client = new K3CloudApi();
        String moNumber = "MO3-0231312";
        //请求参数，要求为json字符串
        String jsonData = "{\n" +
                "    \"NeedUpDateFields\": [],\n" +
                "    \"NeedReturnFields\": [],\n" +
                "    \"IsDeleteEntry\": \"true\",\n" +
                "    \"SubSystemId\": \"\",\n" +
                "    \"IsVerifyBaseDataField\": \"true\",\n" +
                "    \"IsEntryBatchFill\": \"true\",\n" +
                "    \"ValidateFlag\": \"true\",\n" +
                "    \"NumberSearch\": \"true\",\n" +
                "    \"IsAutoAdjustField\": \"false\",\n" +
                "    \"InterationFlags\": \"\",\n" +
                "    \"IgnoreInterationFlag\": \"\",\n" +
                "    \"IsControlPrecision\": \"false\",\n" +
                "    \"ValidateRepeatJson\": \"true\",\n" +
                "    \"Model\": {\n" +
                "        \"FID\": 0,\n" +
                "        \"FBillNo\": \""+moNumber+"\",\n" +
                "        \"FBillType\": {\n" +
                "            \"FNUMBER\": \"SCDD01_SYS\"\n" +
                "        },\n" +
                "        \"FDate\": \"2024-07-05 00:00:00\",\n" +
                "        \"FPrdOrgId\": {\n" +
                "            \"FNumber\": \"100\"\n" +
                "        },\n" +
                "        \"FWorkShopID0\": {\n" +
                "            \"FNumber\": \"BM17.03.09\"\n" +
                "        },\n" +
                "        \"FOwnerTypeId\": \"BD_OwnerOrg\",\n" +
                "        \"FIsRework\": false,\n" +
                "        \"FBusinessType\": \"1\",\n" +
                "        \"FTrustteed\": false,\n" +
                "        \"FIsEntrust\": false,\n" +
                "        \"FPPBOMType\": \"1\",\n" +
                "        \"FIssueMtrl\": false,\n" +
                "        \"FIsQCMO\": false,\n" +
                "        \"F_QKBJ_SUMQty\": 10.0,\n" +
                "        \"FTreeEntity\": [\n" +
                "            {\n" +
                "                \"FProductType\": \"1\",\n" +
                "                \"FMaterialId\": {\n" +
                "                    \"FNumber\": \"100.1001.182D.0003\"\n" +
                "                },\n" +
                "                \"FPrdOrgId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                },\n" +
                "                \"FWorkShopID\": {\n" +
                "                    \"FNumber\": \"BM17.03.09\"\n" +
                "                },\n" +
                "                \"FUnitId\": {\n" +
                "                    \"Fid\": \"100411\"\n" +
                "                },\n" +
                "                \"FQty\": 10.0,\n" +
                "                \"FYieldQty\": 10.0,\n" +
                "                \"FPlanStartDate\": \"2024-07-05 00:00:00\",\n" +
                "                \"FPlanFinishDate\": \"2024-07-05 00:00:00\",\n" +
                "                \"FRequestOrgId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                },\n" +
                "                \"FBomId\": {\n" +
                "                    \"FNumber\": \"100.1001.182D.0003_V1.0\"\n" +
                "                },\n" +
                "                \"FISBACKFLUSH\": true,\n" +
                "                \"FStockInOrgId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                },\n" +
                "                \"FBaseYieldQty\": 10.0,\n" +
                "                \"FReqType\": \"1\",\n" +
                "                \"FPriority\": 0,\n" +
                "                \"FSrcBillType\": \"\",\n" +
                "                \"FSTOCKREADY\": 0.0,\n" +
                "                \"FBaseStockReady\": 0.0,\n" +
                "                \"FBaseRepairQty\": 0.0,\n" +
                "                \"FRepairQty\": 0.0,\n" +
                "                \"FBaseStockInScrapSelQty\": 0.0,\n" +
                "                \"FStockInScrapSelQty\": 0.0,\n" +
                "                \"FBaseStockInScrapQty\": 0.0,\n" +
                "                \"FStockInScrapQty\": 0.0,\n" +
                "                \"FBaseRptFinishQty\": 0.0,\n" +
                "                \"FRptFinishQty\": 0.0,\n" +
                "                \"FStockInFailSelAuxQty\": 0.0,\n" +
                "                \"FStockInUlRatio\": 0.0,\n" +
                "                \"FInStockOwnerTypeId\": \"BD_OwnerOrg\",\n" +
                "                \"FBaseStockInLimitH\": 10.0,\n" +
                "                \"FInStockOwnerId\": {\n" +
                "                    \"FNumber\": \"100\"\n" +
                "                },\n" +
                "                \"FSrcBillNo\": \"\",\n" +
                "                \"FStockInLlRatio\": 0.0,\n" +
                "                \"FCheckProduct\": false,\n" +
                "                \"FBaseStockInLimitL\": 10.0,\n" +
                "                \"FBaseUnitQty\": 10.0,\n" +
                "                \"FRepQuaSelAuxQty\": 0.0,\n" +
                "                \"FRepQuaAuxQty\": 0.0,\n" +
                "                \"FRepFailSelAuxQty\": 0.0,\n" +
                "                \"FRepFailAuxQty\": 0.0,\n" +
                "                \"FStockInQuaAuxQty\": 0.0,\n" +
                "                \"FStockInQuaSelAuxQty\": 0.0,\n" +
                "                \"FStockInReMadeSelQty\": 0.0,\n" +
                "                \"FStockInFailAuxQty\": 0.0,\n" +
                "                \"FStockInQuaSelQty\": 0.0,\n" +
                "                \"FStockInQuaQty\": 0.0,\n" +
                "                \"FBaseUnitId\": {\n" +
                "                    \"Fid\": \"100411\"\n" +
                "                },\n" +
                "                \"FStockInFailSelQty\": 0.0,\n" +
                "                \"FStockInFailQty\": 0.0,\n" +
                "                \"FRepQuaSelQty\": 0.0,\n" +
                "                \"FRepQuaQty\": 0.0,\n" +
                "                \"FStockInLimitH\": 10.0,\n" +
                "                \"FRepFailSelQty\": 0.0,\n" +
                "                \"FRepFailQty\": 0.0,\n" +
                "                \"FStockInLimitL\": 10.0,\n" +
                "                \"FOperId\": 0,\n" +
                "                \"FCostRate\": 100.0,\n" +
                "                \"FCreateType\": \"1\",\n" +
                "                \"FYieldRate\": 100.0,\n" +
                "                \"FGroup\": 1,\n" +
                "                \"FNoStockInQty\": 10.0,\n" +
                "                \"FRowExpandType\": 0,\n" +
                "                \"FBaseNoStockInQty\": 10.0,\n" +
                "                \"FScheduleSeq\": 0.0,\n" +
                "                \"FSNQty\": 0.0,\n" +
                "                \"FScheduleProcSplit\": 0,\n" +
                "                \"FReStkQuaQty\": 0.0,\n" +
                "                \"FBaseReStkQuaQty\": 0.0,\n" +
                "                \"FReStkFailQty\": 0.0,\n" +
                "                \"FBaseReStkFailQty\": 0.0,\n" +
                "                \"FReStkScrapQty\": 0.0,\n" +
                "                \"FBaseReStkScrapQty\": 0.0,\n" +
                "                \"FReStkReMadeQty\": 0.0,\n" +
                "                \"FStockInReMadeQty\": 0.0,\n" +
                "                \"FBaseReStkReMadeQty\": 0.0,\n" +
                "                \"FScheduleStatus\": \"1\",\n" +
                "                \"FPickMtrlStatus\": \"1\",\n" +
                "                \"FISNEWLC\": 0,\n" +
                "                \"FSrcSplitSeq\": 0,\n" +
                "                \"FSrcSplitEntryId\": 0,\n" +
                "                \"FSrcSplitId\": 0,\n" +
                "                \"FSRCBOMENTRYID\": 0,\n" +
                "                \"FMOChangeFlag\": false,\n" +
                "                \"FBaseStockInReMadeSelQty\": 0.0,\n" +
                "                \"FIsFirstInspect\": false,\n" +
                "                \"FFirstInspectStatus\": \"A\",\n" +
                "                \"FBaseSampleDamageQty\": 0.0,\n" +
                "                \"FSampleDamageQty\": 0.0,\n" +
                "                \"FISENABLESCHEDULE\": false,\n" +
                "                \"FPPBOMENTRYID\": 0,\n" +
                "                \"FBOMENTRYID\": 0,\n" +
                "                \"FISMRPCAL\": false,\n" +
                "                \"FIsMRP\": false,\n" +
                "                \"FFirstQCControlType\": \"0\",\n" +
                "                \"FIsGenerateOrder\": false,\n" +
                "                \"FBaseDirectStockInQuaQty\": 0.0,\n" +
                "                \"FDirectStockInQuaQty\": 0.0,\n" +
                "                \"FBaseDirectPickMtrlSelQty\": 0.0,\n" +
                "                \"FDirectPickMtrlSelQty\": 0.0\n" +
                "            }\n" +
                "        ]\n" +
                "    }\n" +
                "}";
        try{
            //业务对象标识
            String formId = "PRD_MO";
            //调用接口
            String resultJson = client.save(formId,jsonData);
            //用于记录结果
            Gson gson = new Gson();
            //对返回结果进行解析和校验
            RepoRet repoRet = gson.fromJson(resultJson, RepoRet.class);
            if (repoRet.getResult().getResponseStatus().isIsSuccess()) {
                System.out.printf("接口返回结果: %s%n", gson.toJson(repoRet.getResult()));
                getMoToMes(moNumber);
            } else {
                System.out.println("接口返回结果: " + gson.toJson(repoRet.getResult().getResponseStatus()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getMoToMes(String moNumber){
        //调用存储过程
        String connectionString = "jdbc:sqlserver://192.168.0.92:1433;databaseName=BPWMOM_Test2;user=sa;password=sa;";
        // 存储过程调用信息
        String storedProcedureName = "{call MODownDoMethod(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try {
            // 加载JDBC驱动
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            // 建立连接
            Connection connection = DriverManager.getConnection(connectionString);
            // 创建CallableStatement
            CallableStatement callableStatement = connection.prepareCall(storedProcedureName);
            // 设置输入参数的值
            callableStatement.registerOutParameter(2, Types.NVARCHAR, -1);
            // 设置参数
            callableStatement.setString(1, "APS");
            callableStatement.setString(3, "");
            callableStatement.setString(4, "");
            callableStatement.setString(5, "");
            callableStatement.setString(6, "");
            callableStatement.setString(7, "");
            callableStatement.setString(8, "");
            callableStatement.setString(9, "");
            callableStatement.setString(10, "");
            callableStatement.setString(11, "");
            callableStatement.setString(12, "");
            callableStatement.setString(13, moNumber);
            // 执行存储过程
            callableStatement.execute();
            String returnMessage = callableStatement.getNString(2); // 读取输出参数的值
            System.out.println("【触发MES拉取工单】：拉取成功，工单号："+moNumber +"，返回信息："+returnMessage);
            // 关闭连接
            callableStatement.close();
            connection.close();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    

}
