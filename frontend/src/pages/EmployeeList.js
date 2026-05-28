import React, { useState, useEffect } from 'react';
import {
  Card,
  Table,
  Input,
  Select,
  Button,
  Space,
  Modal,
  Typography,
  Row,
  Col,
  Tag,
  App,
  Form,
  DatePicker,
  InputNumber,
} from 'antd';
import {
  SearchOutlined,
  TeamOutlined,
  EyeOutlined,
  ReloadOutlined,
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  LeftOutlined,
  RightOutlined,
  DoubleLeftOutlined,
  DoubleRightOutlined,
} from '@ant-design/icons';
import { employeeApi, AppConfig } from '../services/api';
import dayjs from 'dayjs';

const { Title, Text } = Typography;
const { Option } = Select;

const EmployeeList = () => {
  const { message } = App.useApp();
  const [employees, setEmployees] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [departmentList, setDepartmentList] = useState([]);
  const [filteredEmployees, setFilteredEmployees] = useState([]);
  const [filters, setFilters] = useState({
    department: '',
    minSalary: '',
    maxSalary: '',
    searchTerm: '',
  });
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [formModalOpen, setFormModalOpen] = useState(false);
  const [editingEmployee, setEditingEmployee] = useState(null);
  const [formLoading, setFormLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [jumpPage, setJumpPage] = useState('');

  const [form] = Form.useForm();

  useEffect(() => {
    loadEmployees();
    loadDepartments();
  }, []);

  useEffect(() => {
    applyFilters();
    setCurrentPage(1);
  }, [employees, filters]);

  const loadEmployees = async () => {
    try {
      setLoading(true);
      const response = await employeeApi.getAll();
      setEmployees(response.data);
    } catch (err) {
      message.error('加载员工数据失败：' + err.message);
    } finally {
      setLoading(false);
    }
  };

  const loadDepartments = async () => {
    try {
      const response = await employeeApi.getDepartments();
      setDepartments(response.data);

      const deptListResponse = await fetch(`${AppConfig.api.baseURL}/employees/departments/list`);
      if (deptListResponse.ok) {
        const deptData = await deptListResponse.json();
        setDepartmentList(deptData);
      } else {
        const backupDeptList = response.data.map((name, index) => ({
          id: index + 1,
          name: name
        }));
        setDepartmentList(backupDeptList);
      }
    } catch (err) {
      message.error('加载部门信息失败');
    }
  };

  const applyFilters = () => {
    let filtered = [...employees];

    if (filters.department) {
      filtered = filtered.filter(emp => emp.department === filters.department);
    }

    if (filters.minSalary) {
      filtered = filtered.filter(emp => emp.salary >= parseFloat(filters.minSalary));
    }

    if (filters.maxSalary) {
      filtered = filtered.filter(emp => emp.salary <= parseFloat(filters.maxSalary));
    }

    if (filters.searchTerm) {
      const term = filters.searchTerm.toLowerCase();
      filtered = filtered.filter(emp =>
        emp.name.toLowerCase().includes(term) ||
        emp.email.toLowerCase().includes(term) ||
        emp.position.toLowerCase().includes(term)
      );
    }

    setFilteredEmployees(filtered);
  };

  const handleFilterChange = (field, value) => {
    setFilters(prev => ({ ...prev, [field]: value }));
  };

  const clearFilters = () => {
    setFilters({ department: '', minSalary: '', maxSalary: '', searchTerm: '' });
    setCurrentPage(1);
  };

  const handlePageChange = (page, size) => {
    setCurrentPage(page);
    if (size !== pageSize) {
      setPageSize(size);
      setCurrentPage(1);
    }
  };

  const handlePageSizeChange = (value) => {
    setPageSize(value);
    setCurrentPage(1);
  };

  const goToFirstPage = () => {
    setCurrentPage(1);
  };

  const goToLastPage = () => {
    const totalPages = Math.ceil(filteredEmployees.length / pageSize);
    setCurrentPage(totalPages);
  };

  const goToPrevPage = () => {
    if (currentPage > 1) {
      setCurrentPage(currentPage - 1);
    }
  };

  const goToNextPage = () => {
    const totalPages = Math.ceil(filteredEmployees.length / pageSize);
    if (currentPage < totalPages) {
      setCurrentPage(currentPage + 1);
    }
  };

  const handleJumpToPage = () => {
    const page = parseInt(jumpPage, 10);
    if (!isNaN(page)) {
      const totalPages = Math.ceil(filteredEmployees.length / pageSize);
      if (page >= 1 && page <= totalPages) {
        setCurrentPage(page);
        setJumpPage('');
      } else {
        message.warning(`请输入 1-${totalPages} 之间的页码`);
      }
    } else {
      message.error('请输入有效的页码');
    }
  };

  const getTotalPages = () => {
    return Math.ceil(filteredEmployees.length / pageSize);
  };

  const getPaginatedData = () => {
    const startIndex = (currentPage - 1) * pageSize;
    const endIndex = startIndex + pageSize;
    return filteredEmployees.slice(startIndex, endIndex);
  };

  const viewEmployeeDetails = (employee) => {
    setSelectedEmployee(employee);
    setModalOpen(true);
  };

  const openCreateForm = () => {
    setEditingEmployee(null);
    form.resetFields();
    form.setFieldsValue({
      status: 'ACTIVE',
      salary: 0,
      gender: 'M',
    });
    setFormModalOpen(true);
  };

  const openEditForm = (employee) => {
    setEditingEmployee(employee);
    form.setFieldsValue({
      name: employee.name,
      email: employee.email,
      phone: employee.phone || '',
      gender: employee.gender || '',
      birthDate: employee.birthDate ? dayjs(employee.birthDate) : null,
      departmentId: employee.departmentId,
      position: employee.position,
      salary: employee.salary,
      hireDate: employee.hireDate ? dayjs(employee.hireDate) : null,
      address: employee.address || '',
      status: employee.status || 'ACTIVE',
    });
    setFormModalOpen(true);
  };

  const handleDeleteEmployee = async (employee) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除员工 "${employee.name}" 吗？此操作不可恢复！`,
      okText: '删除',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await employeeApi.delete(employee.id);
          message.success(`员工 "${employee.name}" 已删除`);
          loadEmployees();
        } catch (err) {
          message.error('删除失败：' + err.message);
        }
      },
    });
  };

  const handleSubmitForm = async () => {
    try {
      const values = await form.validateFields();

      setFormLoading(true);

      const employeeData = {
        name: values.name,
        email: values.email,
        phone: values.phone || null,
        gender: values.gender || null,
        birthDate: values.birthDate ? values.birthDate.format('YYYY-MM-DD') : null,
        departmentId: values.departmentId || null,
        position: values.position,
        salary: values.salary,
        hireDate: values.hireDate ? values.hireDate.format('YYYY-MM-DD') : null,
        address: values.address || null,
        status: values.status || 'ACTIVE',
      };

      if (editingEmployee) {
        await employeeApi.update(editingEmployee.id, employeeData);
        message.success(`员工 "${values.name}" 信息已更新`);
      } else {
        await employeeApi.create(employeeData);
        message.success(`员工 "${values.name}" 创建成功`);
      }

      setFormModalOpen(false);
      form.resetFields();
      loadEmployees();
    } catch (err) {
      if (err.errorFields) {
        return;
      }

      let errorMsg = (editingEmployee ? '更新' : '创建') + '失败';

      if (err.response) {
        const status = err.response.status;
        const errorData = err.response.data;

        if (status === 409 && errorData) {
          if (errorData.field === 'email') {
            errorMsg = errorData.message || '邮箱已被使用';
          } else if (errorData.field === 'empNo') {
            errorMsg = errorData.message || '工号已存在';
          } else {
            errorMsg = errorData.message || errorMsg;
          }
        } else if (status === 500 && errorData?.exceptionType === 'DataIntegrityViolationException') {
          errorMsg = '数据重复：邮箱或工号已被使用';
        } else if (errorData?.message) {
          errorMsg += ': ' + errorData.message;
        }
      } else if (err.message) {
        errorMsg += ': ' + err.message;
      }

      message.error(errorMsg, 5);
    } finally {
      setFormLoading(false);
    }
  };

  const formatSalary = (salary) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
    }).format(salary);
  };

  const formatDate = (dateString) => {
    if (!dateString) return '-';
    return new Date(dateString).toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 60,
    },
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
      width: 120,
    },
    {
      title: '部门',
      dataIndex: 'department',
      key: 'department',
      width: 120,
      render: (text) => <Tag color="blue">{text}</Tag>,
    },
    {
      title: '职位',
      dataIndex: 'position',
      key: 'position',
      width: 140,
    },
    {
      title: '薪资',
      dataIndex: 'salary',
      key: 'salary',
      width: 120,
      align: 'right',
      render: (text) => <Text strong style={{ color: '#52c41a' }}>{formatSalary(text)}</Text>,
    },
    {
      title: '入职日期',
      dataIndex: 'hireDate',
      key: 'hireDate',
      width: 120,
      render: (text) => formatDate(text),
    },
    {
      title: '邮箱',
      dataIndex: 'email',
      key: 'email',
      width: 200,
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      fixed: 'right',
      render: (_, record) => (
        <Space size="small">
          <Button type="link" icon={<EyeOutlined />} onClick={() => viewEmployeeDetails(record)}>
            查看
          </Button>
          <Button type="link" icon={<EditOutlined />} onClick={() => openEditForm(record)}>
            编辑
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDeleteEmployee(record)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Title level={2}>
        <TeamOutlined style={{ marginRight: 12 }} />
        员工管理
      </Title>
      <Text type="secondary" style={{ display: 'block', marginBottom: 24 }}>
        查看、创建、编辑和管理员工信息
      </Text>

      <Card style={{ marginBottom: 16 }} variant="borderless">
        <Row gutter={[16, 16]} align="middle">
          <Col xs={24} sm={12} md={6}>
            <Input
              placeholder="搜索姓名、邮箱或职位..."
              prefix={<SearchOutlined />}
              value={filters.searchTerm}
              onChange={(e) => handleFilterChange('searchTerm', e.target.value)}
              allowClear
            />
          </Col>
          <Col xs={12} sm={8} md={4}>
            <Select
              placeholder="部门筛选"
              value={filters.department}
              onChange={(value) => handleFilterChange('department', value)}
              allowClear
              style={{ width: '100%' }}
            >
              {departments.map((dept) => (
                <Option key={dept} value={dept}>{dept}</Option>
              ))}
            </Select>
          </Col>
          <Col xs={12} sm={6} md={3}>
            <Input
              placeholder="最低薪资"
              type="number"
              prefix="$"
              value={filters.minSalary}
              onChange={(e) => handleFilterChange('minSalary', e.target.value)}
            />
          </Col>
          <Col xs={12} sm={6} md={3}>
            <Input
              placeholder="最高薪资"
              type="number"
              prefix="$"
              value={filters.maxSalary}
              onChange={(e) => handleFilterChange('maxSalary', e.target.value)}
            />
          </Col>
          <Col xs={24} sm={24} md={8}>
            <Space>
              <Button type="primary" icon={<PlusOutlined />} onClick={openCreateForm}>
                新建员工
              </Button>
              <Button icon={<ReloadOutlined />} onClick={clearFilters}>
                清除筛选
              </Button>
              <Tag color="blue">
                显示：{filteredEmployees.length} / {employees.length} 人
              </Tag>
            </Space>
          </Col>
        </Row>
      </Card>

      <Card variant="borderless">
        <Table
          columns={columns}
          dataSource={getPaginatedData()}
          rowKey="id"
          loading={loading}
          pagination={false}
          scroll={{ x: 1200 }}
          size="middle"
        />

        <div style={{
          marginTop: 16,
          padding: '16px 0',
          borderTop: '1px solid #f0f0f0',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '12px'
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <Text type="secondary">
              共 {filteredEmployees.length} 条记录，每页
            </Text>
            <Select
              value={pageSize}
              onChange={handlePageSizeChange}
              style={{ width: 80 }}
              size="small"
            >
              <Option value={5}>5 条</Option>
              <Option value={10}>10 条</Option>
              <Option value={20}>20 条</Option>
              <Option value={50}>50 条</Option>
              <Option value={100}>100 条</Option>
            </Select>
            <Text type="secondary">
              第 {currentPage}/{getTotalPages()} 页
            </Text>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
            <Button
              size="small"
              icon={<DoubleLeftOutlined />}
              onClick={goToFirstPage}
              disabled={currentPage === 1}
              title="首页"
            />
            <Button
              size="small"
              icon={<LeftOutlined />}
              onClick={goToPrevPage}
              disabled={currentPage === 1}
              title="上一页"
            />
            <div style={{ display: 'flex', alignItems: 'center', gap: '4px', margin: '0 8px' }}>
              <Input
                size="small"
                value={jumpPage}
                onChange={(e) => setJumpPage(e.target.value)}
                onPressEnter={handleJumpToPage}
                placeholder="跳转"
                style={{ width: 60, textAlign: 'center' }}
              />
              <Button
                size="small"
                onClick={handleJumpToPage}
                type="primary"
                ghost
              >
                跳转
              </Button>
            </div>
            <Button
              size="small"
              icon={<RightOutlined />}
              onClick={goToNextPage}
              disabled={currentPage >= getTotalPages()}
              title="下一页"
            />
            <Button
              size="small"
              icon={<DoubleRightOutlined />}
              onClick={goToLastPage}
              disabled={currentPage >= getTotalPages()}
              title="末页"
            />
          </div>

          <div style={{ color: '#666', fontSize: '13px' }}>
            显示 {(currentPage - 1) * pageSize + 1} - {Math.min(currentPage * pageSize, filteredEmployees.length)} 条，共 {filteredEmployees.length} 条
          </div>
        </div>
      </Card>

      <Modal
        title="👤 员工详情"
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        footer={[
          <Button key="close" onClick={() => setModalOpen(false)}>关闭</Button>,
          <Button key="edit" type="primary" icon={<EditOutlined />} onClick={() => { setModalOpen(false); openEditForm(selectedEmployee); }}>编辑信息</Button>
        ]}
        width={600}
      >
        {selectedEmployee && (
          <Row gutter={[16, 16]}>
            <Col span={12}>
              <Text strong>姓名：</Text>
              <Text>{selectedEmployee.name}</Text>
            </Col>
            <Col span={12}>
              <Text strong>邮箱：</Text>
              <Text>{selectedEmployee.email}</Text>
            </Col>
            <Col span={12}>
              <Text strong>部门：</Text>
              <Tag color="blue">{selectedEmployee.department}</Tag>
            </Col>
            <Col span={12}>
              <Text strong>职位：</Text>
              <Text>{selectedEmployee.position}</Text>
            </Col>
            <Col span={12}>
              <Text strong>薪资：</Text>
              <Text strong style={{ fontSize: 18, color: '#52c41a' }}>{formatSalary(selectedEmployee.salary)}</Text>
            </Col>
            <Col span={12}>
              <Text strong>入职日期：</Text>
              <Text>{formatDate(selectedEmployee.hireDate)}</Text>
            </Col>
            <Col span={24}>
              <Text strong>地址：</Text>
              <Text>{selectedEmployee.address || '未提供'}</Text>
            </Col>
          </Row>
        )}
      </Modal>

      <Modal
        title={editingEmployee ? `✏️ 编辑员工 - ${editingEmployee.name}` : '➕ 新建员工'}
        open={formModalOpen}
        onCancel={() => { setFormModalOpen(false); form.resetFields(); }}
        onOk={handleSubmitForm}
        confirmLoading={formLoading}
        width={700}
        okText={editingEmployee ? '保存修改' : '创建员工'}
        cancelText="取消"
      >
        <Form
          form={form}
          layout="vertical"
          style={{ marginTop: 16 }}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="name" label="姓名" rules={[{ required: true, message: '请输入姓名' }]}>
                <Input placeholder="请输入员工姓名" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="email" label="邮箱" rules={[{ required: true, type: 'email', message: '请输入有效邮箱' }]}>
                <Input placeholder="请输入邮箱地址" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="phone" label="电话">
                <Input placeholder="请输入联系电话" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="gender" label="性别">
                <Select placeholder="请选择性别" allowClear>
                  <Option value="男">男</Option>
                  <Option value="女">女</Option>
                  <Option value="其他">其他</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="birthDate" label="出生日期">
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="hireDate" label="入职日期" rules={[{ required: true, message: '请选择入职日期' }]}>
                <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="departmentId" label="所属部门">
                <Select placeholder="请选择部门" allowClear showSearch optionFilterProp="children">
                  {departmentList.map(dept => (
                    <Option key={dept.id} value={dept.id}>{dept.name}</Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="position" label="职位" rules={[{ required: true, message: '请输入职位' }]}>
                <Input placeholder="请输入职位名称" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="salary" label="薪资" rules={[{ required: true, message: '请输入薪资' }]}>
                <InputNumber
                  style={{ width: '100%' }}
                  placeholder="请输入薪资金额"
                  min={0}
                  precision={2}
                  formatter={(value) => `$${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
                  parser={(value) => value.replace(/\$\s?|(,*)/g, '')}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="status" label="状态" rules={[{ required: true, message: '请选择状态' }]}>
                <Select placeholder="请选择状态">
                  <Option value="ACTIVE">在职</Option>
                  <Option value="INACTIVE">离职</Option>
                  <Option value="ON_LEAVE">休假中</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="address" label="地址">
            <Input.TextArea rows={3} placeholder="请输入详细地址" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default EmployeeList;