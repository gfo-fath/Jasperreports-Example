import React, { useState, useEffect } from 'react';
import {
  Card,
  Form,
  Input,
  Select,
  Button,
  InputNumber,
  DatePicker,
  Space,
  Tag,
  Modal,
  Spin,
  Alert,
  Typography,
  Row,
  Col,
  App,
} from 'antd';
import { BarChartOutlined, EyeOutlined, DownloadOutlined } from '@ant-design/icons';
import { reportApi, employeeApi, AppConfig } from '../services/api';

const { Title, Text } = Typography;
const { RangePicker } = DatePicker;
const { Option } = Select;

const ReportDashboard = () => {
  const { message } = App.useApp();
  const [form] = Form.useForm();
  const [reportRequest, setReportRequest] = useState({
    reportName: '员工综合报表',
    reportType: 'PDF',
    department: undefined,
    minSalary: null,
    maxSalary: null,
    startDate: null,
    endDate: null,
  });
  const [supportedFormats, setSupportedFormats] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [previewOpen, setPreviewOpen] = useState(false);
  const [previewContent, setPreviewContent] = useState('');

  useEffect(() => {
    loadInitialData();
  }, []);

  const loadInitialData = async () => {
    try {
      setLoading(true);
      
      const formatsResponse = await reportApi.getSupportedFormats();
      setSupportedFormats(formatsResponse.data || ['PDF', 'HTML', 'XLS', 'CSV']);

      const departmentsResponse = await employeeApi.getDepartments();
      setDepartments(departmentsResponse.data || []);

      message.success('数据加载成功！');
    } catch (err) {
      
      let errorMsg = '加载数据失败';
      if (err.response) {
        if (err.response.status === 500) {
          const errorData = err.response.data;
          if (errorData && errorData.message) {
            errorMsg = `服务器错误: ${errorData.message}`;
            if (errorData.exceptionType) {
              errorMsg += ` (${errorData.exceptionType})`;
            }
          } else {
            errorMsg = '服务器内部错误 (500)，请检查后端日志';
          }
        } else if (err.response.status === 404) {
          errorMsg = '接口不存在 (404): ' + (err.config?.url || '');
        } else {
          errorMsg = `请求失败 (${err.response.status}): ${err.message}`;
        }
      } else if (err.request) {
        errorMsg = `无法连接到后端服务 (${AppConfig.api.baseURL})，请确认后端已启动`;
      } else {
        errorMsg = '请求配置错误: ' + err.message;
      }
      
      message.error(errorMsg, 10);
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (field, value) => {
    setReportRequest(prev => ({ ...prev, [field]: value }));
  };

  const generateReport = async () => {
    try {
      setLoading(true);

      const response = await reportApi.generateReport(reportRequest);

      if (response.data && response.data.type && response.data.type.includes('application/json')) {
        const text = await response.data.text();
        let errorData;
        try {
          errorData = JSON.parse(text);
        } catch (e) {
          errorData = { message: text };
        }
        throw new Error(errorData.message || '报表生成失败: 服务器返回了错误');
      }
      
      const blob = new Blob([response.data], { type: getContentType(reportRequest.reportType) });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${reportRequest.reportName}.${getFileExtension(reportRequest.reportType)}`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);

      message.success('报表生成并下载成功！');
    } catch (err) {
      
      let errorMsg = '报表生成失败';
      if (err.response) {
        if (err.response.status === 500) {
          const errorData = err.response.data;
          if (errorData instanceof Blob) {
            errorMsg = '服务器内部错误 (500)，请查看浏览器控制台获取详细信息';
          } else if (errorData && errorData.message) {
            errorMsg = `生成失败: ${errorData.message}${errorData.exceptionType ? (' [' + errorData.exceptionType + ']') : ''}`;
          }
        } else {
          errorMsg = `请求失败 (${err.response.status}): ${err.message}`;
        }
      } else if (err.message) {
        errorMsg = err.message;
      }
      
      message.error(errorMsg, 10);
    } finally {
      setLoading(false);
    }
  };

  const previewReport = async () => {
    if (reportRequest.reportType !== 'HTML') {
      message.warning('预览功能仅支持 HTML 格式！');
      return;
    }
    try {
      setLoading(true);
      const response = await reportApi.previewReport(reportRequest);
      setPreviewContent(response.data);
      setPreviewOpen(true);
    } catch (err) {
      message.error('预览失败：' + err.message);
    } finally {
      setLoading(false);
    }
  };

  const getContentType = (format) => {
    const types = {
      PDF: 'application/pdf',
      HTML: 'text/html',
      XLS: 'application/vnd.ms-excel',
      EXCEL: 'application/vnd.ms-excel',
      CSV: 'text/csv',
    };
    return types[format] || 'application/octet-stream';
  };

  const getFileExtension = (format) => {
    const extensions = {
      PDF: 'pdf', HTML: 'html', XLS: 'xlsx', EXCEL: 'xlsx', CSV: 'csv',
    };
    return extensions[format] || 'dat';
  };

  return (
    <div style={{ maxWidth: '100%', margin: '0 auto' }}>
      <Title level={2} style={{ marginBottom: 8 }}>
        <BarChartOutlined style={{ marginRight: 12, color: '#1677ff' }} />
        JasperReports 报表仪表板
      </Title>
      <Text type="secondary" style={{ display: 'block', marginBottom: 24, fontSize: 15 }}>
        使用多种筛选条件和导出格式生成综合员工报表
      </Text>

      <Row gutter={[20, 20]}>
        <Col xs={24} lg={16}>
          <Card 
            title={<span style={{ fontSize: 16, fontWeight: 600 }}>📋 报表配置</span>}
            variant="borderless"
            style={{ boxShadow: '0 2px 8px rgba(0,0,0,0.08)' }}
          >
            <Form layout="vertical" form={form} size="large">
              <Row gutter={[16, 16]}>
                <Col xs={24} sm={12}>
                  <Form.Item label="报表名称" style={{ marginBottom: 16 }}>
                    <Input
                      value={reportRequest.reportName}
                      onChange={(e) => handleInputChange('reportName', e.target.value)}
                      placeholder="请输入报表名称"
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item label="导出格式" style={{ marginBottom: 16 }}>
                    <Select
                      value={reportRequest.reportType}
                      onChange={(value) => handleInputChange('reportType', value)}
                      style={{ width: '100%' }}
                    >
                      {supportedFormats.map((format) => (
                        <Option key={format} value={format}>{format}</Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
              </Row>

              <Row gutter={[16, 16]}>
                <Col xs={24} sm={12}>
                  <Form.Item label="部门筛选" style={{ marginBottom: 16 }}>
                    <Select
                      value={reportRequest.department}
                      onChange={(value) => handleInputChange('department', value)}
                      allowClear
                      placeholder="全部部门"
                      style={{ width: '100%' }}
                    >
                      {departments.map((dept) => (
                        <Option key={dept} value={dept}>{dept}</Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col xs={12} sm={6}>
                  <Form.Item label="最低薪资" style={{ marginBottom: 16 }}>
                    <InputNumber
                      style={{ width: '100%' }}
                      placeholder="0"
                      min={0}
                      prefix="$"
                      value={reportRequest.minSalary}
                      onChange={(value) => handleInputChange('minSalary', value)}
                    />
                  </Form.Item>
                </Col>
                <Col xs={12} sm={6}>
                  <Form.Item label="最高薪资" style={{ marginBottom: 16 }}>
                    <InputNumber
                      style={{ width: '100%' }}
                      placeholder="∞"
                      min={0}
                      prefix="$"
                      value={reportRequest.maxSalary}
                      onChange={(value) => handleInputChange('maxSalary', value)}
                    />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item label="日期范围" style={{ marginBottom: 24 }}>
                <RangePicker
                  style={{ width: '100%' }}
                  format="YYYY-MM-DD"
                  onChange={(dates) => {
                    handleInputChange('startDate', dates?.[0]?.format('YYYY-MM-DD'));
                    handleInputChange('endDate', dates?.[1]?.format('YYYY-MM-DD'));
                  }}
                />
              </Form.Item>

              <Form.Item style={{ marginBottom: 0 }}>
                <Space size="large">
                  <Button
                    type="primary"
                    icon={<DownloadOutlined />}
                    loading={loading}
                    onClick={generateReport}
                    size="large"
                    style={{ minWidth: 180, height: 48, borderRadius: 8 }}
                  >
                    生成并下载报表
                  </Button>
                  <Button
                    icon={<EyeOutlined />}
                    onClick={previewReport}
                    disabled={loading || reportRequest.reportType !== 'HTML'}
                    size="large"
                    style={{ minWidth: 160, height: 48, borderRadius: 8 }}
                  >
                    预览（仅HTML）
                  </Button>
                </Space>
              </Form.Item>
            </Form>
          </Card>
        </Col>

        <Col xs={24} lg={8}>
          <Card 
            title={<span style={{ fontSize: 16, fontWeight: 600 }}>📊 配置摘要</span>}
            variant="borderless"
            style={{ 
              height: '100%',
              boxShadow: '0 2px 8px rgba(0,0,0,0.08)',
              background: 'linear-gradient(to bottom, #fafbfc, #f5f7fa)',
            }}
          >
            <Space direction="vertical" style={{ width: '100%' }} size="middle">
              <Tag color="blue" style={{ padding: '6px 16px', fontSize: 14, borderRadius: 6 }}>
                格式：<strong>{reportRequest.reportType}</strong>
              </Tag>
              <Tag color="green" style={{ padding: '6px 16px', fontSize: 14, borderRadius: 6 }}>
                部门：<strong>{reportRequest.department || '全部'}</strong>
              </Tag>
              {(reportRequest.minSalary || reportRequest.maxSalary) && (
                <Tag color="orange" style={{ padding: '6px 16px', fontSize: 14, borderRadius: 6 }}>
                  薪资范围：<strong>${reportRequest.minSalary || 0} - ${reportRequest.maxSalary || '∞'}</strong>
                </Tag>
              )}
              {reportRequest.startDate && (
                <Tag color="purple" style={{ padding: '6px 16px', fontSize: 14, borderRadius: 6 }}>
                  开始日期：<strong>{reportRequest.startDate}</strong>
                </Tag>
              )}
              {reportRequest.endDate && (
                <Tag color="cyan" style={{ padding: '6px 16px', fontSize: 14, borderRadius: 6 }}>
                  结束日期：<strong>{reportRequest.endDate}</strong>
                </Tag>
              )}
            </Space>
          </Card>
        </Col>
      </Row>

      <Modal
        title="📄 报表预览"
        open={previewOpen}
        onCancel={() => setPreviewOpen(false)}
        footer={[
          <Button key="close" onClick={() => setPreviewOpen(false)} size="large">
            关闭预览
          </Button>
        ]}
        width={1200}
        styles={{ body: { padding: 0 } }}
      >
        <div
          style={{ height: 600, overflow: 'auto', background: '#fff' }}
          dangerouslySetInnerHTML={{ __html: previewContent }}
        />
      </Modal>
    </div>
  );
};

export default ReportDashboard;