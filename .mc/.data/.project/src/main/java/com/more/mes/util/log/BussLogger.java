package com.more.mes.util.log;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.mes.base.barcodeconfig.rule.RuleOperation;

/**
 * @Title log4j日志重新封装
 * @Description 区分日志 (产品、项目、pda接口、云标签接口的日志)
 * @ClassName Loger
 * @Author wxw
 * @Copyright: Copyright © 2011-2020 morewis
 * @ChangeLog: 2020-2-26 wxw 创建类 
 *           
 */
public class BussLogger{
    /**
     * 记录日志的class对象，输出日志时把class对象的路径输出到日志里面
     */
    @SuppressWarnings("rawtypes")
    private Class object;
    
    @SuppressWarnings("rawtypes")
    public Class getObject() {
        return object;
    }

    @SuppressWarnings("rawtypes")
    public void setObject(Class object) {
        this.object = object;
    }

    @SuppressWarnings("rawtypes")
    public BussLogger(Class clazz) {
        this.object=clazz;
    }
    
    /**
     * 产品日志类
     */
    private final static Log productLog = LogFactory.getLog("productLog");
    /**
     * 项目日志类
     */
    private final static Log projectLog = LogFactory.getLog("projectLog");
    /**
	 * 项目日志类
	 */
	private final static Log projectErrorLog = LogFactory.getLog("projectLogError");

    /**
     * 云标签接口日志类
     */
    private final static Log cloudLog = LogFactory.getLog("cloudLog");
    
    private final static Log pdaLog=LogFactory.getLog("pdaLog");
    /**
     * 
     * 返回产品日志类信息
     *
     * @return Log
     */
    private static Log getProductLog() {
        return productLog;
    }
    
	private static Log getProjecttErrorLog() {
		return projectErrorLog;
	}
    
    @SuppressWarnings("rawtypes")
    public static void productDebug(Class clazz,Object msg) {
        getProductLog().debug(clazz.getName());
        getProductLog().debug(msg);
    }
    
    @SuppressWarnings("rawtypes")
    public static void productInfo(Class clazz,Object msg) {
        getProductLog().info(clazz.getName());
        getProductLog().info(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void productInfo(Class clazz,String msg) {
        getProductLog().info(clazz.getName());
        getProductLog().info(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void productWarn(Class clazz,Object msg) {
        getProductLog().warn(clazz.getName());
        getProductLog().warn(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void productError(Class clazz,Object msg) {
        getProductLog().error(clazz.getName());
        getProductLog().error(msg);
    }
    

    public  void productDebug(Object msg) {
        getProductLog().debug(object.getName());
        getProductLog().debug(msg);
    }
    public  void productInfo(Object msg) {
        getProductLog().info(object.getName());
        getProductLog().info(msg);
    }
    public  void productWarn(Object msg) {
        getProductLog().warn(object.getName());
        getProductLog().warn(msg);
    }
    public  void productError(Object msg) {
        getProductLog().error(object.getName());
        getProductLog().error(msg);
    }
    
    /**
     * 
     * 返回项目日志类信息
     *
     * @return Log
     */
    private static Log getProjecttLog() {
        return projectLog;
    }
    
    @SuppressWarnings("rawtypes")
    public static void projectDebug(Class clazz,Object msg) {
        getProjecttLog().debug(clazz.getName());
        getProjecttLog().debug(msg);
    }
    
    @SuppressWarnings("rawtypes")
    public static void projectInfo(Class clazz,Object msg) {
        getProjecttLog().info(clazz.getName());
        getProjecttLog().info(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void projectWarn(Class clazz,Object msg) {
        getProjecttLog().warn(clazz.getName());
        getProjecttLog().warn(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void projectError(Class clazz,Object msg) {
        getProjecttLog().error(clazz.getName());
        getProjecttLog().error(msg);
    }
    
    
    public  void projectDebug(Object msg) {
        getProjecttLog().debug(object.getName());
        getProjecttLog().debug(msg);
    }
    
    public  void projectInfo(Object msg) {
        getProjecttLog().info(object.getName());
        getProjecttLog().info(msg);
    }
    public  void projectWarn(Object msg) {
        getProjecttLog().warn(object.getName());
        getProjecttLog().warn(msg);
    }
    public  void projectError(Object msg) {
        getProjecttLog().error(object.getName());
        getProjecttLog().error(msg);
    }
    
    /**
     * 
     * 返回云标签接口日志类信息
     *
     * @return Log
     */
    private static Log getCloudLog() {
        return cloudLog;
    }
    @SuppressWarnings("rawtypes")
    public static void cloudDebug(Class clazz,Object msg) {
        getCloudLog().debug(clazz.getName());
        getCloudLog().debug(msg);
    }
    
    @SuppressWarnings("rawtypes")
    public static void cloudInfo(Class clazz,Object msg) {
        getCloudLog().info(clazz.getName());
        getCloudLog().info(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void cloudWarn(Class clazz,Object msg) {
        getCloudLog().warn(clazz.getName());
        getCloudLog().warn(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void cloudError(Class clazz,Object msg) {
        getCloudLog().error(clazz.getName());
        getCloudLog().error(msg);
    }
    
    public void cloudDebug(Object msg) {
        getCloudLog().debug(object.getName());
        getCloudLog().debug(msg);
    }
    
    public  void cloudInfo(Object msg) {
        getCloudLog().info(object.getName());
        getCloudLog().info(msg);
    }
    public  void cloudWarn(Object msg) {
        getCloudLog().warn(object.getName());
        getCloudLog().warn(msg);
    }
    public  void cloudError(Object msg) {
        getCloudLog().error(object.getName());
        getCloudLog().error(msg);
    }
    
    /**
     * pda日志
     */
    private static Log getPdaLog() {
        return pdaLog;
    }
    @SuppressWarnings("rawtypes")
    public static void pdaDebug(Class clazz,Object msg) {
        getPdaLog().debug(clazz.getName());
        getPdaLog().debug(msg);
    }
    
    @SuppressWarnings("rawtypes")
    public static void pdaInfo(Class clazz,Object msg) {
        getPdaLog().info(clazz.getName());
        getPdaLog().info(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void pdaWarn(Class clazz,Object msg) {
        getPdaLog().warn(clazz.getName());
        getPdaLog().warn(msg);
    }
    @SuppressWarnings("rawtypes")
    public static void pdaError(Class clazz,Object msg) {
        getPdaLog().error(clazz.getName());
        getPdaLog().error(msg);
    }
    
    public void pdaDebug(Object msg) {
        getPdaLog().debug(object.getName());
        getPdaLog().debug(msg);
    }
    
    public  void pdaInfo(Object msg) {
        getPdaLog().info(object.getName());
        getPdaLog().info(msg);
    }
    public  void pdaWarn(Object msg) {
        getPdaLog().warn(object.getName());
        getPdaLog().warn(msg);
    }
    public  void pdaError(Object msg) {
        getPdaLog().error(object.getName());
        getPdaLog().error(msg);
    }
  
    public static String getStackMsg(Throwable e) {  
      
            StringBuffer sb = new StringBuffer();  
            StackTraceElement[] stackArray = e.getStackTrace();  
            for (int i = 0; i < stackArray.length; i++) {  
                StackTraceElement element = stackArray[i];  
                sb.append(element.toString() + "\n");  
            }  
            return sb.toString();  
    }

	@SuppressWarnings("rawtypes")
	public static void projectInfo(Class clazz, String msg, String... args) {
		String format = msg;
		if(args.length > 0) {
			format = String.format(msg, args);
		}
		getProjecttLog().info(clazz.getName() + ":" + format);
	}
	
	@SuppressWarnings("rawtypes")
	public static void projectError(Class clazz, String msg,Throwable e, String... args) {
		String format = msg;
		if(args.length > 0) {
			format = String.format(msg, args);
		}
		getProjecttErrorLog().error(clazz.getName() + ":" + format, e);
	}
 
}
