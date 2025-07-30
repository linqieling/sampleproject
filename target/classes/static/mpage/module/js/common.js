//监听表格头部选择框点击事件，添加行点击选中功能
function addTableAllCheck(className){
    $(document).on("click", className+" .fix-table-header thead tr .layui-form-checkbox", function (e) {
        const classStr=$(this).attr("class");
        if(classStr.includes("layui-form-checked")){
            //选中
            $(className+" table.layui-table tbody  tr .layui-form-checkbox").not(".layui-form-checked").click();
        }else{
            $(className+" table.layui-table tbody  tr .layui-form-checkbox.layui-form-checked").click()
        }

    });
}
// 表格头部固定
function tableHeader(className){
    const copyHtml=$(className+" .actual-table thead").clone();
    copyHtml.find(".layui-form-checkbox").remove();
    $(className+" .fix-table-header table").html(copyHtml);
    if(layui && layui.form && layui.form.render){
        layui.form.render('checkbox');
    }

    resizeTableHeader(className);
}
//表头宽度的改变
function resizeTableHeader(className){
    const headerObj=$(className+" .actual-table thead th");
    const fixHeaderObj=$(className+" .fix-table-header thead th");
    const addWidth=$(className).width()-$(className+" .actual-table thead").width();
    //遍历表头
    for(let i=0;i<headerObj.length;i++){
        let thWidth=headerObj.eq(i).width();
        if(i===headerObj.length-1 && typeof addWidth==="number"){
            thWidth+=addWidth;
        }
        fixHeaderObj.eq(i).removeAttr("width");
        fixHeaderObj.eq(i).width(thWidth+"px");
    }
}
//头部固定表格初始化
function initTable(className) {
    tableHeader(className);
    addTableAllCheck(className);
    $(window).resize(function(){
        resizeTableHeader(className);
    });
}

//表行选择点击事件监听
function addCheckEvent(id,fn) {
    const checkBoxObj=$('#'+id+' input.check-event');
    for(let i=0;i<checkBoxObj.length;i++) {
        const filter = checkBoxObj.eq(i).attr('lay-filter');
        layui.form.on('checkbox(' + filter + ')', function (data) {
            if(fn){
                try{
                    fn(data);
                }catch (e) {
                    console.log(e);
                }
            }
        });
    }
}

/*
 * @LineStart: -------------------------------------------
 * @Copyright:  © 2021, morewis. All rights reserved.
 * @LineEnd: -------------------------------------------
 * @Mode Name: 模块名称
 * @Author: 刘莉
 * @Date: 2022-04-11 16:02:35
 * @Description: 一句话描述
 */
//获取选中的表格数据
function getTableSelData(){
    const data=layui?.table?.checkStatus("tableIns")?.data || [];
    return data;
}
//移除掉选中的
function removeSelTableData(layuiId,tableData) {
    var checkObj=layui?.table?.checkStatus(layuiId);
    var selectTableData=checkObj.data;
    var delIdData=[];
    for(let i=tableData.length-1;i>-1;i--){
        for(let j=0;j<selectTableData.length;j++){
            if(selectTableData[j].id===tableData[i].id){
                delIdData.push(tableData[i].id);
                tableData.splice(i,1);
                break;
            }
        }
    }
    return {
        tableData,
        delIdData
    };

}
//取消选中的数据
function cancelSelect(tableData,cancelId,layuiId) {
    var checkObj=layui?.table?.checkStatus(layuiId);
    var selectTableData=checkObj.data;
    const selIds=[];
    selectTableData.forEach(item=>{
        selIds.push(item.id);
    })
    for(let i=0;i<tableData.length;i++){
        if(cancelId.includes(tableData[i].id)){
            tableData[i].LAY_CHECKED=false;
        }else if(selIds.includes(tableData[i].id)){
            tableData[i].LAY_CHECKED=true;
        }
    }

    return tableData;
}
//监听表格行点击事件，添加行点击选中功能
function addTableRowClickEventlistener(){
    $(document).on("click", ".layui-table-body table.layui-table tbody tr", function (e) {
        if ($(e.target).hasClass("layui-table-col-special") || $(e.target).parent().hasClass("layui-table-col-special")) {
            return false;
        }
        var index = $(this).attr('data-index'), tableBox = $(this).closest('.layui-table-box'),
            tableFixed = tableBox.find(".layui-table-fixed.layui-table-fixed-l"),
            tableBody = tableBox.find(".layui-table-body.layui-table-main"),
            tableDiv = tableFixed.length ? tableFixed : tableBody,
            checkCell = tableDiv.find("tr[data-index=" + index + "]").find("td div.laytable-cell-checkbox div.layui-form-checkbox i"),
            radioCell = tableDiv.find("tr[data-index=" + index + "]").find("td div.laytable-cell-radio div.layui-form-radio i");
        if (checkCell.length) {
            $(checkCell).click();
            const classStr=$('.layui-table-fixed  .layui-table-header table.layui-table thead tr .layui-form-checkbox').attr("class");
            if(classStr.includes("layui-form-checked")){

            }
        }
        if (radioCell.length) {
            $(radioCell).click();
        }
    });
    $(document).on("click", "td div.laytable-cell-checkbox div.layui-form-checkbox,td div.laytable-cell-radio div.layui-form-radio", function (e) {
        e.stopPropagation();
    });
}

//初始化选择的模块
function initModule(treeId) {
    let chooseModuleData = window.parent.chooseModuleData;
    let treeObj = $.fn.zTree.getZTreeObj(treeId);
    let nodes = treeObj.getNodes();
    if (nodes && nodes.length > 0) {
        for (let i = 0; i < nodes.length; i++) {
            if (chooseModuleData && chooseModuleData.has("module_" + nodes[i].id)) {
                treeObj.checkNode(nodes[i], true, true, true);
            }
        }
        clearCurSelectedNode();
    }
}

//完成关闭模块选择窗口
function finishChooseModule() {
    if ($.isFunction(window.parent.finishChooseModule)) {
        window.parent.finishChooseModule();
    }
}

function clearCurSelectedNode() {
    $("a.curSelectedNode").each((index, value) => {
        $(value).removeClass("curSelectedNode");
    });
}


//------------------导出公用部分 start-----------------------
function getTableData() {
    let data = [];
    for (var key in selectFileInfo) {
        selectFileInfo[key].moduleType = moduleType;
        selectFileInfo[key].dataType ? "" : selectFileInfo[key].dataType = dataType;
        selectFileInfo[key].dataId = key;
        selectFileInfo[key].parentId = moduleType;
        if (typeof convertSelectFileInfo == 'function') {
            convertSelectFileInfo(selectFileInfo[key]);
        }
        data.push(selectFileInfo[key]);
    }
    selectZtreeFunc();
    for (var key in selectZtreeInfo) {
        if (null == selectZtreeInfo[key].name || "" == selectZtreeInfo[key].name
            || "mc_plf" == selectZtreeInfo[key].id) {
            continue;
        }
        if (typeof skipSelectZtreeInfo == 'function') {
            if (skipSelectZtreeInfo(selectZtreeInfo[key])) {
                continue;
            }
        }
        var selectZtree = {};
        selectZtree.dataId = selectZtreeInfo[key].id;
        selectZtree.name = selectZtreeInfo[key].name;
        selectZtree.parentId = selectZtreeInfo[key].upId;
        selectZtree.dataType = "tree";
        var typeStr = selectZtreeInfo[key].type;
        if (typeStr == null || typeStr == "") {
            typeStr = moduleType;
        }
        selectZtree.type = typeStr;
        if ("module" == typeStr) {
            selectZtree.dataId = selectZtreeInfo[key].id + "%" + moduleType;
        }
        selectZtree.moduleType = moduleType;
        selectZtree.moduleId = selectZtreeInfo[key].moduleId;
        selectZtree.moduleName = selectZtreeInfo[key].name;
        selectZtree.moduleCode = selectZtreeInfo[key].moduleCode;
        if (typeof convertSelectZtreeInfo == 'function') {
            convertSelectZtreeInfo(selectZtree)
        }
        data.push(selectZtree);
    }
    return data;
}

function searchNameBtn(_this, e) {
    _this.value = _this.value.trim();
    if (e.keyCode == 13) {
        searchBtn();
    }
}

//模块导出
function pageInit(count, num) {
    if (laypage) {
        laypage.render({
            elem: 'page'
            , limit: num
            , curr: currPage
            , count: count //数据总数，从服务端得到
            , limits: [20, 30, 50, 100],
            layout: ['count', 'prev', 'page', 'next', 'limit', 'skip']
            , jump: function (obj, first) {
                //obj包含了当前分页的所有参数，比如：
                //console.log(obj.curr); //得到当前页，以便向服务端请求对应页的数据。
                //console.log(obj.limit); //得到每页显示的条数
                //首次不执行
                if (!first) {
                    currPage = obj.curr;
                    limit = obj.limit;
                    reloadTable();
                }
            }
        });
    }
}


//移除掉选中的
function removeSel(delIdData) {
    for (let i = 0; i < delIdData.length; i++) {
        delSelFile(delIdData[i], true);
    }
}

//树的多选框 点击事件
function zTreeOnCheck(event, treeId, treeNode) {
    currPage = 1;
    clickId = treeNode.id;
    moduleCode = treeNode.moduleCode;
    //加入选中的树节点数据
    treeNodeChecked(event, treeNode);
    listDataAll(treeNode.checked);

}

//树的点击事件
function zTreeOnClick(event, treeId, treeNode) {
    currPage = 1;
    removeAllCheck();
    clickId = treeNode.id;
    moduleCode = treeNode.moduleCode;
    if (typeof zTreeOnClickCallback == 'function') {
        zTreeOnClickCallback(treeNode);
    }
    //接口请求后调用表格渲染
    reloadTable();
}

//删除已选文件
function delSelFile(id, isReload) {
    if (selectFileInfo[id]) {
        delete selectFileInfo[id];
        if ($("input[value='" + id + "']").length != 0) {
            $("input[value='" + id + "']").removeAttr("checked");
            // layui.form.render('checkbox');
            removeAllCheck();
            if (isReload) {
                layui.form.render('checkbox');
            }
        }
    }
}

function refreshList() {
    closePopWin();
    var parentWindows = $(window.parent.document).contents().find(
        "#" + piframeId)[0].contentWindow;

    parentWindows.document.location.reload();
}

//------------------导出公用部分 end-----------------------