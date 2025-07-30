/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-07-31 14:17:55
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-07-31 15:17:03
 * @FilePath: \wis-form\types\param.d.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
declare namespace sdk {
  /** 二开获取到的占位参数节点结构类型 */
  type Model = Record<string, any>;
  /** 不同的控件标识 */
  type ComponentElementId = string;
  /** 页面 id */
  type pageId = string;
  /** 页面实例 id */
  type PageInstanceId = string;
  /** 不同的页面的唯一键 */
  type PageUniqKey = `${pageId}_${PageInstanceId}`;

  // 必要信息
  type RequiredInfo = { pageId: pageId; pageInstanceId: PageInstanceId };

  /** 单页面的控件占位参数类型 */
  interface FullCompParams extends Partial<RequiredInfo> {
    placeholderParams: Record<ComponentElementId, Model>;
  }
  /** 内部存储的控件占位参数数据结构类型 */
  type InternalCompModel = Record<PageUniqKey, FullCompParams>;
  /** 单页面的占位参数类型 */
  interface FullPageParams extends Partial<RequiredInfo> {
    pagePlaceholderParams: Model;
  }
  /** 内部存储的页面占位参数数据结构类型 */
  type InternalPageModel = Record<PageUniqKey, FullPageParams>;

  /** 请求接口时传给服务端的参数结构 */
  type RequestParams = { customPlaceParams?: Model };

  /** 二开能够使用的接口类型 */

  interface Api {
    /** 获取控件的占位参数 */
    getPlaceholderParameters: (
      params: Partial<RequiredInfo> & {
        documentElementId: string;
      },
    ) => Model | InternalCompModel;
    /** 设置控件的占位参数 */
    setPlaceholderParameters: (params?: FullCompParams) => void;
    /** 获取页面的占位参数 */
    getPagePlaceholderParameters: (params: Partial<RequiredInfo>) => Model | InternalPageModel;
    /** 设置页面的占位参数 */
    setPagePlaceholderParameters: (params?: FullPageParams) => void;
  }
}
