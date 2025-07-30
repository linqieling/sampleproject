package com.more.mes.util.desutils.sign.secure.encrypt;
/**
 *加密类型
* Created by chenerzhu on 2018/8/2.
*/
public enum SecureType {
    DES("DES"),
    DES3("DESede");

    public enum SignAlgorithm{
        MD5withRSA("MD5withRSA"),
        SHA1WithRSA("SHA1WithRSA"),
        SHA224WithRSA("SHA224WithRSA"),
        SHA256WithRSA("SHA256WithRSA"),
        SHA384WithRSA("SHA384WithRSA"),
        SHA512WithRSA("SHA512WithRSA");
        private String type;

        SignAlgorithm(String type){
            this.type = type;
        }

        public String getType(){
            return type;
        }
    }

    private String type;

    SecureType(String type){
        this.type = type;
    }

    public String getType(){
        return type;
    }
}
