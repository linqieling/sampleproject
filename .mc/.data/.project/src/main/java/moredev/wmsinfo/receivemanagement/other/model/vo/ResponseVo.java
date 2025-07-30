package moredev.wmsinfo.receivemanagement.other.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResponseVo {

    /**
     * 单据号
     */
    @JsonProperty("docNumber")
    private String docNumber;

    /**
     * 回传结果
     */
    @JsonProperty("result")
    private String result;

    /**
     * 回传信息
     */
    @JsonProperty("message")
    private String message;

    public String getDocNumber() {
        return docNumber;
    }

    public void setDocNumber(String docNumber) {
        this.docNumber = docNumber;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ResponseVo{" +
                "docNumber='" + docNumber + '\'' +
                ", result='" + result + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
