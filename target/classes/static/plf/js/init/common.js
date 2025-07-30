const InitDataConfigFunc = {
    TABLE: "0",
    VIEW: "1",
    PROCEDURE_FUNCTION: "2"
};
// 保存拖动后重新排序的数据
function saveDraggedSortData(obj, params) {
    const tableData = params ? params.tableData : [];
    if(!(tableData && tableData.length)){
        return;
    }
    // 默认按照往下拖的情况处理
    let startIndex = obj.oldIndex;
    let endIndex = obj.newIndex;
    let num = Math.abs(obj.newIndex - obj.oldIndex) + 1;
    let othersRows = tableData.slice(startIndex, endIndex);
    let originRows = [obj.row, ...othersRows];
    let dragRows = [...othersRows, obj.row];
    if(obj.oldIndex > obj.newIndex){
        // 往上拖的情况
        startIndex = obj.newIndex;
        endIndex = obj.oldIndex;
        othersRows = tableData.slice(startIndex + 1, endIndex +1);
        originRows = [...othersRows, obj.row];
        dragRows = [obj.row, ...othersRows];
    }
    const result = originRows.map((row, index) => ({
        sort: row.sort,
        configId: dragRows[index].configId
    }));
    saveSortData(result, params);
}
// 保存排序数据
function saveSortData(result, params){
    const success = params ? params.success : null;
    const error = params ? params.error : null;
    $.ajax({
        url: util.getContextPath() + '/api/v1/module/initData/sort',
        type: "put",
        dataType: "json",
        contentType: "application/json;charset=UTF-8",
        data: JSON.stringify(result),
        success: function (data) {
            if(typeof success === 'function'){
                success(data);
            }else{
                if(typeof reloadTable === 'function'){
                    reloadTable();
                }
                if (!(data.code == "200")) {
                    util.alert(data.msg);
                }
            }
        },
        error: function (data) {
            if(typeof error === 'function'){
                error(data);
            }else{
                util.alert(data.msg);
                if(typeof reloadTable === 'function'){
                    reloadTable();
                }
            }
        }
    })
}
let isDetailsLayerHover = false;
function showDetailsLayer(e, params) {
    if(!($('.details-container') && $('.details-container').length)){
        let container = document.createElement('div');
        container.classList=['details-container'];
        document.body.appendChild(container);

        $('.details-container').hover(function (e) {
            // 鼠标移入
            isDetailsLayerHover = true;
        }, function (e) {
            // 鼠标移出
            isDetailsLayerHover = false;
            setTimeout(hideDetailsLayer, 0);
        })
    }
    let offesetTop = params && typeof params.offesetTop === 'number' ? params.offesetTop : 0;
    let offesetLeft = params && typeof params.offesetLeft === 'number' ? params.offesetLeft : 0;
    $('.details-container').css('left', e.clientX + offesetLeft);
    $('.details-container').css('top', e.clientY + offesetTop);
    $('.details-container').html($(e.target).closest('.details-msg-el').attr('data-msg'));
    $('.details-container').show();
}
function hideDetailsLayer() {
    let couldHideResult = true;
    if(typeof couldHideDetailsLayer === 'function'){
        couldHideResult = couldHideDetailsLayer();
    }
    if(!isDetailsLayerHover && couldHideResult){
        $('.details-container').hide();
    }
}

//给列表文字添加title
function tdTitle() {
    $('th').each(function (index, element) {
        $(element).attr('title', $(element).text());
    });
    $('td').each(function (index, element) {
        $(element).attr('title', $(element).text());
    });
}