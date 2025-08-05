package wrqcontroller;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
 
public class UserWorkcenterRequest {
    private String userName;
    private String groupCodes; // 以逗号分隔的字符串

    // Getter 和 Setter 方法
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getGroupCodes() {
        return groupCodes;
    }

    public void setGroupCodes(String groupCodes) {
        this.groupCodes = groupCodes;
    }

    // 解析为列表
    public List<String> getGroupCodesAsList() {
        if (groupCodes == null || groupCodes.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(groupCodes.split(", "));
    }
}