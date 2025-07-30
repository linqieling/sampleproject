/*
 * @Author: 王加彬 wangjiabin@morewis.com
 * @Date: 2024-08-14 13:59:48
 * @LastEditors: Please set LastEditors
 * @LastEditTime: 2024-10-29 14:23:02
 * @FilePath: \wis-form\types\components\mc_media_viewer.d.ts
 * @Description: 媒体查看器
 */
declare namespace sdk {
  namespace McMediaViewer {
    type MediaType = 'pdf' | 'image' | 'video' | 'office';

    interface McMediaViewerProps {
      style?: React.CSSProperties;
      dataSource?: {
        pdf?: { name: string; url: string }[];
        image?: { name: string; url: string }[];
        video?: { name: string; url: string }[];
        office?: { name: string; url: string }[];
      };
      autoPlay?: boolean;
      showFileTypes?: { type: MediaType; show: boolean }[];
      onDataPreload?: () => Promise<McMediaViewerProps['dataSource']>;
      loop?: boolean;
    }
    export interface API {
      /**
       *@description 媒体查看器-设置当前显示的Tab
       */
      setActiveTab: (activeTab: MediaType) => void;

      /**
       *@description 媒体查看器-设置数据
       */
      setDataSource: (data: McMediaViewerProps['dataSource']) => void;

      /**
       *@description 媒体查看器-获取数据
       */
      getDataSource: () => McMediaViewerProps['dataSource'];
    }
  }

  interface McMediaViewerField extends McMediaViewer.API, BaseFieldNode {}
}
