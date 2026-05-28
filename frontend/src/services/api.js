import axios from 'axios';
import AppConfig from '../config/appConfig';

const api = axios.create({
  baseURL: AppConfig.api.baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: AppConfig.api.timeout,
});

// 缓存机制 - 避免重复调用相同接口
const cache = {
  data: {},
  timestamps: {},
  TTL: 5 * 60 * 1000, // 5分钟缓存

  get(key) {
    if (this.data[key] && this.timestamps[key]) {
      const age = Date.now() - this.timestamps[key];
      if (age < this.TTL) {
        return Promise.resolve({ data: this.data[key] });
      }
    }
    return null;
  },

  set(key, data) {
    this.data[key] = data;
    this.timestamps[key] = Date.now();
  },

  clear(key) {
    if (key) {
      delete this.data[key];
      delete this.timestamps[key];
    } else {
      this.data = {};
      this.timestamps = {};
    }
  }
};

// Employee API calls
export const employeeApi = {
  getAll: () => api.get('/employees'),
  getByDepartment: (department) => api.get(`/employees/department/${department}`),
  getBySalaryRange: (minSalary, maxSalary) =>
    api.get('/employees/salary-range', { params: { minSalary, maxSalary } }),
  getDepartments: () => {
    const cached = cache.get('departments');
    if (cached) return cached;

    const request = api.get('/employees/departments').then(response => {
      cache.set('departments', response.data);
      return response;
    });

    return request;
  },
  create: (employee) => {
    cache.clear('departments');
    return api.post('/employees/createEmployee', employee);
  },
  update: (id, employee) => {
    return api.put(`/employees/${id}`, employee);
  },
  delete: (id) => {
    cache.clear('departments');
    return api.delete(`/employees/${id}`);
  },
};

// Report API calls
export const reportApi = {
  getSupportedFormats: () => {
    const cached = cache.get('formats');
    if (cached) return cached;

    const request = api.get('/reports/formats').then(response => {
      cache.set('formats', response.data);
      return response;
    });

    return request;
  },
  generateReport: (reportRequest) => {
    return api.post('/reports/generate', reportRequest, {
      responseType: 'blob',
    });
  },
  previewReport: (reportRequest) => {
    return api.post('/reports/preview', reportRequest);
  },
  initializeSampleData: () => api.post('/reports/init-sample-data'),
};

// Advanced Report API calls
export const advancedReportApi = {
  generateSalaryReport: (request) => {
    return api.post('/reports/advanced/salary', request, {
      responseType: 'blob',
    });
  },
  generateAttendanceReport: (request) => {
    return api.post('/reports/advanced/attendance', request, {
      responseType: 'blob',
    });
  },
  generateDepartmentStatsReport: (request) => {
    return api.post('/reports/advanced/department-stats', request, {
      responseType: 'blob',
    });
  },
  generateEmployeeSummaryReport: (request) => {
    return api.post('/reports/advanced/employee-summary', request, {
      responseType: 'blob',
    });
  },
  getDashboardStats: () => {
    const cached = cache.get('dashboardStats');
    if (cached) return cached;

    const request = api.get('/reports/advanced/dashboard/stats').then(response => {
      cache.set('dashboardStats', response.data);
      return response;
    });

    return request;
  },
};

export default api;
export { AppConfig };