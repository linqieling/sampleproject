
package com.more.mes.base.template.func;

import com.more.fw.api.buss.service.FuncService;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.json.JSONObject;
import org.springframework.ui.Model;

import java.io.OutputStream;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.mes.base.template.dao.BussCodePrintDao;

public class ExportExcel implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	HttpServletResponse response = context.getResponse();
    	String jsonStr = context.getRequestPostData(request);
    	JSONObject jsonObject = new JSONObject(jsonStr);
    	BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
    	try {
			String lableId = jsonObject.optString("labelId");
			String title = jsonObject.optString("title");
			String labelName = bussCodePrintDao.getLabelName(lableId);
			String[] titleSplit = title.split(",");
			//excel文件名
			String fileName = labelName;
			//sheet名
			String sheetName = labelName;
			HSSFWorkbook wb = getHssfWorkbook(sheetName, titleSplit, null);
			//响应到客户端
			this.setResponseHeader(response, fileName);
			OutputStream os = response.getOutputStream();
				
		    response.reset();
		    response.setHeader("Content-disposition",
		            "attachment; filename=" + java.net.URLEncoder.encode(fileName, "UTF-8") + ".xls");
		    response.setContentType("application/msexcel");
		         
		    wb.write(os);//导出模板
		    os.flush();
			os.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
    	
    	//发送响应流方法
        public void setResponseHeader(HttpServletResponse response, String fileName) {
            try {
                try {
                    fileName = new String(fileName.getBytes(),"UTF-8");
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
       
    
    public static HSSFWorkbook getHssfWorkbook(String sheetName,String []title,HSSFWorkbook wb) {
    	//创建一个HSSFWorkbook,对应一个Excel文件
    	if(wb == null) {
    		wb = new HSSFWorkbook();
    	}
    	//在workbook中添加一个sheet，对应EXCEL文件中的sheet
    	HSSFSheet sheet = wb.createSheet("sheet");
    	 // 第三步，在sheet中添加表头第0行,注意老版本poi对Excel的行数列数有限制
        HSSFRow row = sheet.createRow(0);

        // 第四步，创建单元格，并设置值表头 设置表头居中
        HSSFCellStyle style = wb.createCellStyle();

        //声明列对象
        HSSFCell cell = null;

        //创建标题
        for(int i=0;i<title.length;i++){
            cell = row.createCell(i);
            cell.setCellValue(title[i]);
            cell.setCellStyle(style);
        }
        return wb;
    }
}
