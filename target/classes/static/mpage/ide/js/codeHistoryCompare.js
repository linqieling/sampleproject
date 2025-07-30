/**渲染代码编辑器 */
function renderCodeView(newText) {
    // 初始化 CodeMirror.MergeView
    const viewDom = document.getElementById("mergeView");
    viewDom.innerHTML = null;
    function getEditorValue  (v){
        return v.endsWith('\n')?v:`${v}\n`;
    };
    CodeMirror.MergeView(viewDom, {
        value: getEditorValue(newText), // 修改后的文本
        orig: getEditorValue(clsCode), // 原始文本
        lineNumbers: true,
        mode: "javascript",
        theme: "darcula",
        highlightDifferences: true, // 高亮差异
        connect: "null", // 对齐线连接差异
        revertButtons: false, // 显示还原按钮
        readOnly: true, // 是否只读
    });
    viewDom.querySelector(".CodeMirror-merge-scrolllock").title = "切换滚动同步";
}

/**请求历史列表 */
function fetchHistoryList() {
    jQuery.ajax({
        type: "GET",
        async:false,
        url: baseUrl+"api/v1/code/history/list",
        data: {"flag":codeflag,"id":id},
        success: function(response){
            if(response.code=="200"){
                if((response.data||[]).length===0){
                    $('.code-history-box').hide();
                    $('.empty-box').show();
                    return false;
                }
                const selectedCls = "history-item-selected";
                // 遍历 data 数据,创建 HTML 元素插入
                $.each(response.data, function (index, item) {
                    let codeId = item.id;
                    // 公用页面传业务id
                    if (codeflag=='commpage') {
                        codeId = item.codeId;
                    } else if (codeflag=='view') {
                        // 视图
                        codeId = id;
                    }
                    $("#history-list-box").append(`
                    <li data-id='${codeId}' data-mcid='${item.mcId}' data-timestr='${item.editTimeStr}' class=${index === 0 ? selectedCls : ""}>
                    <span>${item.name?item.name:noName}</span>
                    <span>${item.editTimeStr}</span>
                    </li>
                    `);
                });
                const firstItem = response.data[0];
                let codeId = firstItem.id;
                // 公用页面、视图传业务id，非源码id
                if (codeflag=='commpage') {
                    codeId = firstItem.codeId;
                } else if (codeflag=='view') {
                    // 视图
                    codeId = id;
                }
                fetchCodeById(codeId, firstItem.editTimeStr, firstItem.mcId);

                /**监听点击事件 */
                $("#history-list-box").on("click", "li", function () {
                    fetchCodeById(this.dataset.id,this.dataset.timestr,this.dataset.mcid);
                    // 移除其他 li 的 selected 类
                    $("#history-list-box li").removeClass(selectedCls);
                    // 为当前点击的 li 添加 selected 类
                    $(this).addClass(selectedCls);
                });
            }else{
                utilsFp.alert(response.msg);
            }
        },
        error: function(msg){

        }
    });

}

/**请求代码 */
function fetchCodeById(id,timestr,mcId) {
    $(".header-left").text(timestr);
    // 原始文本和修改后的文本
    const origText = '';
    jQuery.ajax({
        type: "POST",
        dataType: "text",
        async:false,
        url: baseUrl+"sys/bussModel/loadHisCode",
        data:{"flag":codeflag,"id":id,"idVer":mcId},
        success: function(data){
            renderCodeView(data);
        },
        error: function(msg){

        }
    });
}

/**初始化代码 */
function onMount() {
    fetchHistoryList();
}

$(document).ready(onMount);
