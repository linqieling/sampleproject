package com.more.mes.base.pda.bean;

import java.util.Map;

/**
 * 多语言的bean对象
 * @author lcb
 * @Date 2022年9月15日
 */
public class MulLanguageBean {
	 
    private String CODE;
    
    private Map<String,String> NAME;
    
    public String getCODE() {
        return CODE;
    }
    public void setCODE(String code) {
        CODE = code;
    }
    public Map<String, String> getNAME() {
        return NAME;
    }
    public void setNAME(Map<String, String> name) {
        NAME = name;
    }
}
