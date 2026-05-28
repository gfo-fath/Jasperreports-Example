import {
  CheckSquareOutlined,
  ClockCircleOutlined,
  DollarOutlined,
  DownloadOutlined,
  FileTextOutlined,
  TeamOutlined,
} from '@ant-design/icons';
import {
  Button,
  Card,
  Col,
  DatePicker,
  Form,
  Input,
  InputNumber,
  Row,
  Select,
  Space,
  Tag,
  Typography,
  App,
} from 'antd';
import { useEffect, useState } from 'react';
import { advancedReportApi, employeeApi } from '../services/api';

const { Title, Text, Paragraph } = Typography;
const { RangePicker } = DatePicker;
const { Option } = Select;

const reportTypes = [
  {
    value: 'salary',
    label: '💰 薪资明细报表',
    icon: <DollarOutlined style={{ fontSize: 32 }} />,
    desc: '月度工资明细、基本工资+奖金+加班费-扣款-税金=实发工资',
    color: '#722ed1',
  },
  {
    value: 'attendance',
    label: '⏰ 考勤记录报表',
    icon: <ClockCircleOutlined style={{ fontSize: 32 }} />,
    desc: '每日打卡记录、工作时长、状态标识(正常/迟到/加班)',
    color: '#fa8c16',
  },
  {
    value: 'department',
    label: '🏢 部门统计报表',
    icon: <TeamOutlined style={{ fontSize: 32 }} />,
    desc: '各部门人数、平均薪资、最高/最低薪资统计',
    color: '#13c2c2',
  },
  {
    value: 'employee-summary',
    label: '👥 员工汇总报表',
    icon: <FileTextOutlined style={{ fontSize: 32 }} />,
    desc: '员工综合信息+历史薪资汇总，适合人事档案',
    color: '#52c41a',
  },
];

const AdvancedReportGenerator = () => {
  const { message } = App.useApp();  // ✅ 使用 App.useApp() 获取 message
  const [form] = Form.useForm();
  const [reportType, setReportType] = useState('salary');
  const [reportRequest, setReportRequest] = useState({
    reportName: '高级报表',
    reportType: 'PDF',
    department: '',
    minSalary: null,
    maxSalary: null,
    startDate: null,
    endDate: null,
  });
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadDepartments();
  }, []);

  const loadDepartments = async () => {
    try {
      const response = await employeeApi.getDepartments();
      setDepartments(response.data);
    } catch (err) {
      message.error('加载部门信息失败');
    }
  };

  const handleInputChange = (field, value) => {
    setReportRequest(prev => ({ ...prev, [field]: value }));
  };

  const generateAdvancedReport = async () => {
    try {
      setLoading(true);
      let response;
      switch (reportType) {
        case 'salary':
          response = await advancedReportApi.generateSalaryReport(reportRequest);
          break;
        case 'attendance':
          response = await advancedReportApi.generateAttendanceReport(reportRequest);
          break;
        case 'department':
          response = await advancedReportApi.generateDepartmentStatsReport(reportRequest);
          break;
        case 'employee-summary':
          response = await advancedReportApi.generateEmployeeSummaryReport(reportRequest);
          break;
        default:
          throw new Error('Invalid report type');
      }

      const blob = new Blob([response.data], { type: getContentType(reportRequest.reportType) });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${reportType}_${reportRequest.reportName}.${getFileExtension(reportRequest.reportType)}`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);

      message.success(`${getReportTypeName(reportType)} 生成并下载成功！`);
    } catch (err) {
      message.error(`生成${getReportTypeName(reportType)}失败：` + err.message);
    } finally {
      setLoading(false);
    }
  };

  const getContentType = (format) => {
    const types = {
      PDF: 'application/pdf', HTML: 'text/html', XLS: 'application/vnd.ms-excel', EXCEL: 'application/vnd.ms-excel', CSV: 'text/csv',
    };
    return types[format] || 'application/octet-stream';
  };

  const getFileExtension = (format) => {
    const extensions = { PDF: 'pdf', HTML: 'html', XLS: 'xlsx', EXCEL: 'xlsx', CSV: 'csv' };
    return extensions[format] || 'dat';
  };

  const getReportTypeName = (type) => {
    const names = {
      salary: '薪资报表', attendance: '考勤报表', department: '部门统计报表', 'employee-summary': '员工汇总报表',
    };
    return names[type] || '报表';
  };

  const selectedReport = reportTypes.find(r => r.value === reportType);

  return (
    <div>
      <Title level={2}>
        <FileTextOutlined style={{ marginRight: 12 }} />
        高级报表生成器
      </Title>
      <Paragraph type="secondary" style={{ marginBottom: 24 }}>
        生成薪资、考勤、部门统计、员工汇总等多种报表，支持多格式导出
      </Paragraph>

      {/* 报表类型选择 */}
      <Card title="📋 选择报表类型" style={{ marginBottom: 16 }} variant="borderless">
        <Row gutter={[16, 16]}>
          {reportTypes.map((option) => (
            <Col xs={24} sm={12} md={6} key={option.value}>
              <Card
                hoverable
                style={{
                  cursor: 'pointer',
                  border: reportType === option.value ? `3px solid ${option.color}` : '1px solid #d9d9d9',
                  background: reportType === option.value ? `linear-gradient(135deg, ${option.color}15 0%, ${option.color}05 100%)` : '#fff',
                  transition: 'all 0.3s ease',
                  boxShadow: reportType === option.value ? `0 4px 20px ${option.color}30` : '0 2px 8px rgba(0,0,0,0.06)',
                }}
                onClick={() => {
                  setReportType(option.value);
                  handleInputChange('reportName', option.label);
                }}
              >
                <div style={{ textAlign: 'center', padding: '20px 0' }}>
                  <div style={{ marginBottom: 12, color: reportType === option.value ? option.color : '#666', transition: 'color 0.3s' }}>
                    {option.icon}
                  </div>
                  <Title level={5} style={{ margin: '8px 0', color: reportType === option.value ? option.color : undefined, transition: 'color 0.3s' }}>
                    {option.label}
                  </Title>
                  <Text type="secondary" style={{ fontSize: 12 }}>{option.desc}</Text>
                </div>
              </Card>
            </Col>
          ))}
        </Row>
      </Card>

      <Row gutter={[16, 16]}>
        {/* 报表配置 */}
        <Col xs={24} lg={16}>
          <Card
            title={<span style={{ display: 'flex', alignItems: 'center', gap: 8 }}>{selectedReport?.icon} {selectedReport?.label || '报表'} 配置</span>}
            variant="borderless"
            style={{ background: 'linear-gradient(to bottom right, #ffffff, #fafafa)' }}
          >
            <Form layout="vertical" form={form}>
              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item label="报表名称">
                    <Input
                      value={reportRequest.reportName}
                      onChange={(e) => handleInputChange('reportName', e.target.value)}
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item label="导出格式">
                    <Select
                      value={reportRequest.reportType}
                      onChange={(value) => handleInputChange('reportType', value)}
                    >
                      <Option value="PDF">PDF</Option>
                      <Option value="HTML">HTML</Option>
                      <Option value="XLS">Excel (.xlsx)</Option>
                      <Option value="CSV">CSV</Option>
                    </Select>
                  </Form.Item>
                </Col>
              </Row>

              {(reportType === 'salary' || reportType === 'employee-summary') && (
                <Row gutter={16}>
                  <Col xs={24} sm={12}>
                    <Form.Item label="部门筛选">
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
                    <Form.Item label="最低薪资">
                      <InputNumber
                        style={{ width: '100%' }}
                        placeholder="$0"
                        min={0}
                        value={reportRequest.minSalary}
                        onChange={(value) => handleInputChange('minSalary', value)}
                      />
                    </Form.Item>
                  </Col>
                  <Col xs={12} sm={6}>
                    <Form.Item label="最高薪资">
                      <InputNumber
                        style={{ width: '100%' }}
                        placeholder="$∞"
                        min={0}
                        value={reportRequest.maxSalary}
                        onChange={(value) => handleInputChange('maxSalary', value)}
                      />
                    </Form.Item>
                  </Col>
                </Row>
              )}

              <Form.Item label="日期范围">
                <RangePicker
                  style={{ width: '100%' }}
                  onChange={(dates) => {
                    handleInputChange('startDate', dates?.[0]?.format('YYYY-MM-DD'));
                    handleInputChange('endDate', dates?.[1]?.format('YYYY-MM-DD'));
                  }}
                />
              </Form.Item>

              <Form.Item>
                <Button
                  type="primary"
                  size="large"
                  icon={<DownloadOutlined />}
                  loading={loading}
                  onClick={generateAdvancedReport}
                  block
                  style={{ height: 48, fontSize: 16, fontWeight: 600, borderRadius: 8, background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', border: 'none', boxShadow: '0 4px 14px rgba(76, 175, 80, 0.39)' }}
                >
                  生成{getReportTypeName(reportType)}并下载
                </Button>
              </Form.Item>
            </Form>
          </Card>
        </Col>

        {/* 配置摘要 */}
        <Col xs={24} lg={8}>
          <Card
            title={<><CheckSquareOutlined /> 配置摘要</>}
            variant="borderless"
            style={{
              height: '100%',
              background: 'linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%)',
            }}
          >
            <Space direction="vertical" style={{ width: '100%' }} size="middle">
              <Tag color="blue" style={{ padding: '4px 12px', fontSize: 13 }}>类型：{getReportTypeName(reportType)}</Tag>
              <Tag color="green" style={{ padding: '4px 12px', fontSize: 13 }}>名称：{reportRequest.reportName}</Tag>
              <Tag color="orange" style={{ padding: '4px 12px', fontSize: 13 }}>格式：{reportRequest.reportType}</Tag>
              {reportRequest.department && <Tag color="purple" style={{ padding: '4px 12px', fontSize: 13 }}>部门：{reportRequest.department}</Tag>}
              {(reportRequest.minSalary || reportRequest.maxSalary) && (
                <Tag color="red" style={{ padding: '4px 12px', fontSize: 13 }}>
                  薪资范围：${reportRequest.minSalary || 0} - ${reportRequest.maxSalary || '∞'}
                </Tag>
              )}
              {reportRequest.startDate && (
                <Tag color="cyan" style={{ padding: '4px 12px', fontSize: 13 }}>
                  开始日期：{reportRequest.startDate}
                </Tag>
              )}
              {reportRequest.endDate && (
                <Tag color="cyan" style={{ padding: '4px 12px', fontSize: 13 }}>
                  结束日期：{reportRequest.endDate}
                </Tag>
              )}
            </Space>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default AdvancedReportGenerator; 