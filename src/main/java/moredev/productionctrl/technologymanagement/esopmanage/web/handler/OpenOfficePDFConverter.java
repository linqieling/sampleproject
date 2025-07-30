package moredev.productionctrl.technologymanagement.esopmanage.web.handler;

import java.io.File;

//import org.jodconverter.JodConverter;
//import org.jodconverter.document.DefaultDocumentFormatRegistry;
//import org.jodconverter.document.DocumentFormat;
//import org.jodconverter.office.LocalOfficeManager;
//import org.jodconverter.office.OfficeManager;
//import org.jodconverter.office.OfficeUtils;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;
//
//public class OpenOfficePDFConverter {
//	private static String officeHome="/home/pro/libreoffice/opt/libreoffice7.2";
//	//private static String officeHome="C:\\Program Files\\LibreOffice";
//	private static int prot = 2002;
//	private static OfficeManager officeManager = null ;
//	/**
//	 * 	获取转换文件
//	 *
//	 * @param filePath 文件路径
//	 * @param format 转换格式
//	 * @return 返回文件扩展名称
//	 */
//	public static String pdfConverter(String filePath) {
//		return pdfConverter(filePath, "");
//	}
//	public static String pdfConverter(String filePath,String format) {
//		//现有文件后缀格式
//		String  fileFormat = filePath.substring(filePath.lastIndexOf(".") + 1);
//		//pdf格式不需要转换
//		if (fileFormat.equals("pdf") || fileFormat.equals("PDF")) {
//			return filePath;
//		}
//		if (StrKit.isBlank(format)) {
//			format="pdf";
//		}
//		String outPath = null;
//	   
//	    try {
//	    	DocumentFormat inDocumentFormat =getOutFormat(fileFormat.toUpperCase());
//	        if (null==inDocumentFormat) {
//	        	return "NG:"+ServiceFacade.getMessageSource().getProText("当前文件%s格式无法被转w换",filePath, "default_module");
//			}
//	        DocumentFormat outDocumentFormat =getOutFormat(format.toUpperCase());
//	        if (null==outDocumentFormat) {
//	        	return "NG:"+ServiceFacade.getMessageSource().getProText("当前%s格式无法转换",format, "default_module");
//			}
//	        File inputFile = new File(filePath);
//	        outPath=filePath.substring(0,filePath.lastIndexOf("."))+"."+format;
//		    File outputFile = new File(outPath);
//	        officeManager = LocalOfficeManager.builder()
//	                .install()
//	                .portNumbers(prot)
//	                .officeHome(officeHome)
//	                .build();
////	        BussLogger.productInfo(new OpenOfficePDFConverter().getClass(),"启动服务。。。。");
//	        officeManager.start();
////	        BussLogger.productInfo(new OpenOfficePDFConverter().getClass(),"开始转换。。。。");
//	        
//	        // Convert
//	        JodConverter
//	                .convert(inputFile)
//	                .as(inDocumentFormat)
//	                .to(outputFile)
//	                .as(outDocumentFormat)
//	                .execute();
////	        BussLogger.productInfo(new OpenOfficePDFConverter().getClass(),"转换完成。。。。");
//	    } catch (Exception ex) {
//			// TODO: handle exception 
//	    	BussLogger.productError(new OpenOfficePDFConverter().getClass(), "=ex=" + ex);
//		} finally {
//	        // Stop the office process
//	        //officeManager.stop();
//	        OfficeUtils.stopQuietly(officeManager);
////	        BussLogger.productInfo(new OpenOfficePDFConverter().getClass(),"停止服务。。。。");
//	    }
//		return outPath;
//		
//	}
//	/**
//	 * 	获取被转换格式
//	 * @param format 被转换格式
//	 * @return 返回文件扩展名称
//	 */
//	public static DocumentFormat getOutFormat(String format) {
//		DocumentFormat documentFormat = null;
//		switch (format) {
//		case "BMP":
//			documentFormat = DefaultDocumentFormatRegistry.BMP;
//			break;
//		case "CSV":
//			documentFormat = DefaultDocumentFormatRegistry.CSV;
//			break;
//		case "DOC":
//			documentFormat = DefaultDocumentFormatRegistry.DOC;
//			break;
//		case "DOCX":
//			documentFormat = DefaultDocumentFormatRegistry.DOCX;
//			break;
//		case "GIF":
//			documentFormat = DefaultDocumentFormatRegistry.GIF;
//			break;
//		case "HTML":
//			documentFormat = DefaultDocumentFormatRegistry.HTML;
//			break;
//		case "PPT":
//			documentFormat = DefaultDocumentFormatRegistry.PPT;
//			break;
//		case "PNG":
//			documentFormat = DefaultDocumentFormatRegistry.PNG;
//			break;
//		case "PPTX":
//			documentFormat = DefaultDocumentFormatRegistry.PPTX;
//			break;
//		case "XLS":
//			documentFormat = DefaultDocumentFormatRegistry.XLS;
//			break;
//		case "XLSX":
//			documentFormat = DefaultDocumentFormatRegistry.XLSX;
//			break;
//		case "WPD":
//			documentFormat = DefaultDocumentFormatRegistry.WPD;
//			break;
//		case "TXT":
//			documentFormat = DefaultDocumentFormatRegistry.TXT;
//			break;
//		case "PDF":
//			documentFormat = DefaultDocumentFormatRegistry.PDF;
//			break;
//		default:
//			break;
//		}
//		return documentFormat;
//	}
//}
