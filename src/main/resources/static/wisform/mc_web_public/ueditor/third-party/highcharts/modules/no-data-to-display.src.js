/**
 * @license Highcharts JS v3.0.6 (2013-10-04)
 * Plugin for displaying a message when there is no data
 *     visible in chart.
 *
 * (c) 2010-2013 Highsoft AS
 * Author: Øystein Moseng
 *
 * License:
 *     www.highcharts.com/license
 */
!function(a){var t=a.seriesTypes,o=a.Chart.prototype,n=a.getOptions(),e=a.extend;function i(){return!!this.points.length}function l(){var a=this;a.hasData()?a.hideNoData():a.showNoData()}e(n.lang,{noData:"No data to display"}),n.noData={position:{x:0,y:0,align:"center",verticalAlign:"middle"},attr:{},style:{fontWeight:"bold",fontSize:"12px",color:"#60606a"}},t.pie.prototype.hasData=i,t.gauge&&(t.gauge.prototype.hasData=i),t.waterfall&&(t.waterfall.prototype.hasData=i),a.Series.prototype.hasData=function(){return void 0!==this.dataMax&&void 0!==this.dataMin},o.showNoData=function(a){var t=this,o=t.options,n=a||o.lang.noData,i=o.noData;t.noDataLabel||(t.noDataLabel=t.renderer.label(n,0,0,null,null,null,null,null,"no-data").attr(i.attr).css(i.style).add(),t.noDataLabel.align(e(t.noDataLabel.getBBox(),i.position),!1,"plotBox"))},o.hideNoData=function(){var a=this;a.noDataLabel&&(a.noDataLabel=a.noDataLabel.destroy())},o.hasData=function(){for(var a=this.series,t=a.length;t--;)if(a[t].hasData()&&!a[t].options.isInternal)return!0;return!1},o.callbacks.push((function(t){a.addEvent(t,"load",l),a.addEvent(t,"redraw",l)}))}(Highcharts);