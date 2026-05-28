import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Layout, Menu, Typography } from 'antd';
import {
  BarChartOutlined,
  FileTextOutlined,
  DashboardOutlined,
  TeamOutlined,
} from '@ant-design/icons';

const { Sider } = Layout;
const { Title } = Typography;

const Navigation = () => {
  const location = useLocation();

  const menuItems = [
    {
      key: '/',
      icon: <BarChartOutlined />,
      label: <Link to="/">报表仪表板</Link>,
    },
    {
      key: '/advanced-reports',
      icon: <FileTextOutlined />,
      label: <Link to="/advanced-reports">高级报表</Link>,
    },
    {
      key: '/dashboard-stats',
      icon: <DashboardOutlined />,
      label: <Link to="/dashboard-stats">数据看板</Link>,
    },
    {
      key: '/employees',
      icon: <TeamOutlined />,
      label: <Link to="/employees">员工目录</Link>,
    },
  ];

  return (
    <Sider
      width={256}
      style={{
        overflow: 'auto',
        height: '100vh',
        position: 'fixed',
        left: 0,
        top: 0,
        bottom: 0,
        backgroundColor: '#001529',
        zIndex: 1001,
      }}
    >
      <div style={{
        height: 64,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '0 16px',
        borderBottom: '1px solid rgba(255,255,255,0.1)',
      }}>
        <BarChartOutlined style={{ fontSize: 24, color: '#fff', marginRight: 8 }} />
        <Title level={4} style={{ color: '#fff', margin: 0, fontSize: 18 }}>
          JasperReports
        </Title>
      </div>
      <Menu
        theme="dark"
        mode="inline"
        selectedKeys={[location.pathname]}
        items={menuItems}
        style={{ borderRight: 0, backgroundColor: '#001529' }}
      />
      <div style={{
        position: 'absolute',
        bottom: 0,
        width: '100%',
        padding: '12px 24px',
        textAlign: 'center',
        color: 'rgba(255,255,255,0.45)',
        fontSize: 12,
        borderTop: '1px solid rgba(255,255,255,0.1)',
      }}>
        v2.0 | Java 21 | Ant Design 5
      </div>
    </Sider>
  );
};

export default Navigation;