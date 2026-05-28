import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { ConfigProvider, App as AntdApp } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import dayjs from 'dayjs';
import 'dayjs/locale/zh-cn';
import ReportDashboard from './pages/ReportDashboard';
import EmployeeList from './pages/EmployeeList';
import AdvancedReportGenerator from './pages/AdvancedReportGenerator';
import DashboardStats from './pages/DashboardStats';
import Navigation from './components/Navigation';

import './App.css';

dayjs.locale('zh-cn');

function App() {
  return (
    <ConfigProvider
      locale={zhCN}
      theme={{
        token: {
          colorPrimary: '#1677ff',
          borderRadius: 8,
        },
      }}
    >
      <AntdApp>
        <Router>
          <div style={{ display: 'flex', minHeight: '100vh' }}>
            <Navigation />
            <main style={{ flex: 1, padding: '24px', overflow: 'auto', backgroundColor: '#f5f5f5', marginLeft: '256px' }}>
              <Routes>
                <Route path="/" element={<ReportDashboard />} />
                <Route path="/employees" element={<EmployeeList />} />
                <Route path="/advanced-reports" element={<AdvancedReportGenerator />} />
                <Route path="/dashboard-stats" element={<DashboardStats />} />
              </Routes>
            </main>
          </div>
        </Router>
      </AntdApp>
    </ConfigProvider>
  );
}

export default App;