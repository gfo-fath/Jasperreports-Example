/**
 * 应用全局配置
 * 统一管理API地址、常量等配置项
 */

const AppConfig = {
  api: {
    baseURL: 'http://localhost:9020/api',
    timeout: 30000,
  },
  app: {
    name: 'JasperReports 报表管理系统',
    version: '1.0.0',
  },
  pagination: {
    defaultPageSize: 10,
    pageSizeOptions: [5, 10, 20, 50, 100],
  }
};

export default AppConfig;
