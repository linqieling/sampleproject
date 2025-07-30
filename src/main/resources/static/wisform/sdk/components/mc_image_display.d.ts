/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-12 17:07:42
 * @LastEditors: 王加彬 wangjiabin@morewis.com
 * @LastEditTime: 2024-08-22 11:28:57
 * @FilePath: \wis-form\types\components\mc_input.d.ts
 * @Description: 图片
 */
declare namespace sdk {
  namespace McImageDisplay {
    type ImageItem = { url: string; [key: string]: any };
    export interface API {
      /**
       * @description 图片-删除图片
       */
      deleteImage: (index: number) => void;
      /**
       * @description 图片-添加图片
       */
      appendImage: (image: ImageItem) => void;
      /**
       * @description 图片-图片绑定
       */
      setImage: (iamges: ImageItem[]) => void;
      // setImageTitle: (title: string) => void;
    }
  }
  interface McImageDisplayField extends McImageDisplay.API, FormFieldNode {}
}
