import React, { useState, useEffect } from 'react';
import {
  Card,
  Row,
  Col,
  Statistic,
  Spin,
  Typography,
  List,
  Tag,
} from 'antd';
import {
  DashboardOutlined,
  TeamOutlined,
  BankOutlined,
  DollarOutlined,
  RiseOutlined,
} from '@ant-design/icons';
import { advancedReportApi } from '../services/api';

const { Title, Text } = Typography;

const DashboardStats = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboardStats();
  }, []);

  const loadDashboardStats = async () => {
    try {
      setLoading(true);
      const response = await advancedReportApi.getDashboardStats();
      setStats(response.data);
    } catch (err) {
      message.error('加载仪表盘数据失败');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '100px 0' }}>
        <Spin size="large">
          <div style={{ padding: '20px', color: '#666' }}>加载数据中...</div>
        </Spin>
      </div>
    );
  }

  if (!stats) {
    return <Text type="danger">无法加载统计数据</Text>;
  }

  const formatCurrency = (value) => {
    return new Intl.NumberFormat('zh-CN', {
      style: 'currency',
      currency: 'USD',
    }).format(value || 0);
  };

  return (
    <div>
      <Title level={2}>
        <DashboardOutlined style={{ marginRight: 12 }} />
        数据统计仪表板
      </Title>
      <Text type="secondary" style={{ display: 'block', marginBottom: 24 }}>
        实时数据统计和关键指标概览
      </Text>

      {/* 核心指标卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card
            variant="borderless"
            style={{
              background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
              borderRadius: 12,
            }}
          >
            <Statistic
              title={<Text style={{ color: '#fff' }}>总员工数</Text>}
              value={stats.totalEmployees}
              prefix={<TeamOutlined style={{ color: '#fff', fontSize: 28, marginRight: 8 }} />}
              valueStyle={{ color: '#fff', fontSize: 36, fontWeight: 'bold' }}
            />
          </Card>
        </Col>

        <Col xs={24} sm={12} lg={6}>
          <Card
            variant="borderless"
            style={{
              background: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
              borderRadius: 12,
            }}
          >
            <Statistic
              title={<Text style={{ color: '#fff' }}>部门数量</Text>}
              value={stats.totalDepartments}
              prefix={<BankOutlined style={{ color: '#fff', fontSize: 28, marginRight: 8 }} />}
              valueStyle={{ color: '#fff', fontSize: 36, fontWeight: 'bold' }}
            />
          </Card>
        </Col>

        <Col xs={24} sm={12} lg={6}>
          <Card
            variant="borderless"
            style={{
              background: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
              borderRadius: 12,
            }}
          >
            <Statistic
              title={<Text style={{ color: '#fff' }}>平均薪资</Text>}
              value={stats.averageSalary}
              prefix={<DollarOutlined style={{ color: '#fff', fontSize: 28, marginRight: 8 }} />}
              precision={2}
              valueStyle={{ color: '#fff', fontSize: 32, fontWeight: 'bold' }}
              formatter={(value) => formatCurrency(value)}
            />
          </Card>
        </Col>

        <Col xs={24} sm={12} lg={6}>
          <Card
            variant="borderless"
            style={{
              background: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
              borderRadius: 12,
            }}
          >
            <Statistic
              title={<Text style={{ color: '#fff' }}>总薪酬支出</Text>}
              value={stats.totalPayroll}
              prefix={<RiseOutlined style={{ color: '#fff', fontSize: 28, marginRight: 8 }} />}
              precision={2}
              valueStyle={{ color: '#fff', fontSize: 30, fontWeight: 'bold' }}
              formatter={(value) => formatCurrency(value)}
            />
          </Card>
        </Col>
      </Row>

      {/* 部门分布详情 */}
      <Card
        title="📊 部门人员分布详情"
        variant="borderless"
      >
        <Row gutter={[16, 16]}>
          {stats.departmentDistribution && stats.departmentDistribution.map((dept, index) => {
            const colors = ['#1890ff', '#52c41a', '#faad14', '#f5222d', '#722ed1', '#13c2c2', '#eb2f96', '#fa8c16'];
            const deptColor = colors[index % colors.length];

            return (
              <Col xs={24} sm={12} md={12} lg={6} key={index}>
                <Card
                  size="small"
                  style={{
                    backgroundColor: '#fff',
                    borderLeft: `4px solid ${deptColor}`,
                    borderRadius: 8,
                    boxShadow: '0 2px 8px rgba(0,0,0,0.08)',
                  }}
                >
                  <div style={{ marginBottom: 12 }}>
                    <Tag color={deptColor} style={{ fontSize: 14, padding: '4px 12px' }}>
                      {dept.department || `部门 ${index + 1}`}
                    </Tag>
                    <div style={{ marginTop: 8 }}>
                      <Text strong style={{ fontSize: 24, color: '#1890ff' }}>{dept.count || 0}</Text>
                      <Text type="secondary" style={{ marginLeft: 4 }}>人</Text>
                    </div>
                  </div>

                  <List size="small" split={false}>
                    <List.Item style={{ padding: '6px 0', borderBottom: '1px solid #f5f5f5' }}>
                      <div style={{ width: '100%' }}>
                        <Row justify="space-between" align="middle">
                          <Col>
                            <Text type="secondary" style={{ fontSize: 12 }}>平均薪资</Text>
                          </Col>
                          <Col>
                            <Text strong style={{ color: '#52c41a', fontSize: 13 }}>
                              {formatCurrency(dept.avgSalary || 0)}
                            </Text>
                          </Col>
                        </Row>
                      </div>
                    </List.Item>

                    <List.Item style={{ padding: '6px 0' }}>
                      <div style={{ width: '100%' }}>
                        <Row justify="space-between" align="middle">
                          <Col>
                            <Text type="secondary" style={{ fontSize: 12 }}>薪资范围</Text>
                          </Col>
                          <Col>
                            <Text style={{ fontSize: 12 }}>
                              {formatCurrency(dept.minSalary || 0)} - {formatCurrency(dept.maxSalary || 0)}
                            </Text>
                          </Col>
                        </Row>
                      </div>
                    </List.Item>

                    <List.Item style={{ padding: '6px 0' }}>
                      <div style={{ width: '100%', marginTop: 8 }}>
                        <div style={{
                          height: 6,
                          background: '#f0f0f0',
                          borderRadius: 3,
                          overflow: 'hidden',
                          position: 'relative'
                        }}>
                          <div
                            style={{
                              position: 'absolute',
                              left: 0,
                              top: 0,
                              height: '100%',
                              width: `${Math.min(100, ((dept.avgSalary || 0) / (stats.averageSalary || 1)) * 100)}%`,
                              background: `linear-gradient(90deg, ${deptColor}88, ${deptColor})`,
                              borderRadius: 3,
                              transition: 'width 0.3s ease'
                            }}
                          />
                        </div>
                        <Text type="secondary" style={{ fontSize: 11, marginTop: 4, display: 'block' }}>
                          相对平均薪资比例
                        </Text>
                      </div>
                    </List.Item>
                  </List>
                </Card>
              </Col>
            );
          })}
        </Row>

        {(!stats.departmentDistribution || stats.departmentDistribution.length === 0) && (
          <div style={{ textAlign: 'center', padding: '40px 0', color: '#999' }}>
            <TeamOutlined style={{ fontSize: 48, marginBottom: 16 }} />
            <div>暂无部门分布数据</div>
          </div>
        )}
      </Card>
    </div>
  );
};

export default DashboardStats;