
package moredev.common.cls.commonfunction;

import java.io.PrintWriter;
import java.util.Collection;
import java.util.Iterator;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.common.tools.FilePathKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.constants.MCConstants;

/**
 * 
 * @ClassName: UploadImage
 * @Description: 上传图片
 * @author wangxiang
 * @date 2023-02-02 10:31:04
 */
public class UploadImage implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(UploadImage.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
    	
		HttpServletRequest request = context.getRequest();
		HttpServletResponse response=context.getResponse();
		response.setCharacterEncoding("utf-8");
		response.setContentType("text/html;charset=UTF-8");
		
		PrintWriter out = null;
		try {
			Collection<Part> parts = request.getParts();
			out = response.getWriter();
			for (Iterator<Part> iterator = parts.iterator(); iterator.hasNext();) {
			    Part part = iterator.next();  
			    System.out.println("-----类型名称------->"+part.getName());
			    System.out.println("-----类型------->"+part.getContentType());
			    System.out.println("-----提交的类型名称------->"+part.getSubmittedFileName());
			    System.out.println("----流-------->"+part.getInputStream());

			    //重命名地址
			    String fileName = part.getSubmittedFileName();
			    String newfileName = IdKit.fastSimpleUUID() + fileName.substring(fileName.lastIndexOf("."));
			    
			    //保存文件
			    String realPath = ServiceFacade.getStorageService().uploadPublicFile(FilePathKit.join(MCConstants.RES_PHOTO_PATH,newfileName), part.getInputStream(), false);
			    
			    //地址转行,可以在线访问地址
			    String accessUrl = ServiceFacade.getStorageService().getOpenFileUrl(realPath);
			    
			    //完整的 地址
			    String fullPath  = request.getScheme() + "://" + request.getServerName() +":" + request.getServerPort() +"/"+ accessUrl;

			    out.write(fullPath);
			}
		} catch (Exception e) {
			log.error(e.getMessage());
		}finally {
			
			if(out!=null) {
				out.close();
			}
		}
		return null;
      
    }

    

    /**
     * 公用列表控件，在修改查看页面时，通过数据库保存的值获取页面显示值
     * @param value 数据库保存的值
     * @return  页面显示值
     */
    public <T> String getShowValue(T value) {
        return "";
    }

}
