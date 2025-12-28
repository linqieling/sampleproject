package moredev.productionctrl.packmanage.packoperation.modelview.component;

import com.more.fw.api.buss.view.ModelRequestContext;
import org.eclipse.xtend.lib.annotations.Data;

import java.util.Date;
import java.util.Map;

public class PackResult {
    private boolean success;
    private String message;
    private String errorMessage;
    private Map<String, Object> boxSnMap;
    private String supSn;
    private String autoprint;
    private String taskId;
    private long executionTime;

    public static PackResult success(String message) {
        PackResult result = new PackResult();
        result.success = true;
        result.message = message;
        return result;
    }

    public static PackResult fail(String errorMessage) {
        PackResult result = new PackResult();
        result.success = false;
        result.errorMessage = errorMessage;
        return result;
    }
}

