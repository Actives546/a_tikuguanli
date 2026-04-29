<template>
  <div class="menu-container">
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar-row">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入菜单名称搜索"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" :icon="Plus" @click="handleAdd(0)">新增一级菜单</el-button>
        <el-button :icon="Refresh" @click="fetchMenuTree">刷新</el-button>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <el-tag type="info" effect="plain">
            提示：类型包括目录、菜单、按钮三级，按钮类型需要配置权限标识
          </el-tag>
        </div>
      </template>

      <el-table
        ref="tableRef"
        :data="filteredTreeData"
        row-key="id"
        border
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="true"
        v-loading="loading"
        class="menu-table"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />

        <el-table-column prop="name" label="菜单名称" min-width="180">
          <template #default="scope">
            <div class="menu-name">
              <el-icon v-if="scope.row.type === 1" class="folder-icon">
                <FolderOpened />
              </el-icon>
              <el-icon v-else-if="scope.row.type === 2" class="menu-icon">
                <component :is="scope.row.icon || 'Menu'" />
              </el-icon>
              <el-icon v-else class="button-icon">
                <Operation />
              </el-icon>
              <span>{{ scope.row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" effect="plain" size="small">
              {{ getTypeLabel(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="path" label="路由路径" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.path || '-' }}
          </template>
        </el-table-column>

        <el-table-column prop="component" label="组件路径" min-width="180" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.component || '-' }}
          </template>
        </el-table-column>

        <el-table-column prop="permission" label="权限标识" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <el-tag v-if="scope.row.permission" type="warning" effect="plain" size="small">
              {{ scope.row.permission }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="sort" label="排序" width="80" align="center">
          <template #default="scope">
            {{ scope.row.sort }}
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" effect="plain" size="small">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="280" align="center">
          <template #default="scope">
            <el-button
              v-if="scope.row.type !== 3"
              type="primary"
              link
              :icon="Plus"
              @click="handleAdd(scope.row.id)"
            >
              新增子级
            </el-button>
            <el-button type="primary" link :icon="Edit" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button
              type="danger"
              link
              :icon="Delete"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && filteredTreeData.length === 0" description="暂无菜单数据">
        <el-button type="primary" @click="handleAdd(0)">新增第一个菜单</el-button>
      </el-empty>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="650px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="上级菜单">
              <el-tree-select
                v-model="form.parentId"
                :data="menuOptions"
                :props="{ label: 'name', value: 'id', children: 'children', disabled: 'disabled' }"
                placeholder="请选择上级菜单（不选则为一级菜单）"
                clearable
                check-strictly
                :filterable="true"
                :default-expand-all="true"
                style="width: 100%"
              >
                <template #default="{ node, data }">
                  <span>
                    <el-icon v-if="data.type === 1" class="folder-icon">
                      <FolderOpened />
                    </el-icon>
                    <el-icon v-else class="menu-icon">
                      <component :is="data.icon || 'Menu'" />
                    </el-icon>
                    {{ data.name }}
                  </span>
                </template>
              </el-tree-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单类型" prop="type">
              <el-radio-group v-model="form.type">
                <el-radio :value="1">目录</el-radio>
                <el-radio :value="2">菜单</el-radio>
                <el-radio :value="3">按钮</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="菜单名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入菜单名称" maxlength="50" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="路由路径" prop="path">
              <el-input
                v-model="form.path"
                placeholder="请输入路由路径，如：/system/menu"
                maxlength="255"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组件路径">
              <el-input
                v-model="form.component"
                placeholder="请输入组件路径，如：system/Menu"
                maxlength="255"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="图标">
              <el-popover placement="bottom" width="400" trigger="click">
                <template #reference>
                  <div class="icon-selector">
                    <el-icon v-if="form.icon" :size="24" class="selected-icon">
                      <component :is="form.icon" />
                    </el-icon>
                    <span v-else class="placeholder-text">点击选择图标</span>
                    <el-icon class="arrow-icon"><ArrowDown /></el-icon>
                  </div>
                </template>
                <div class="icon-list">
                  <div
                    v-for="icon in iconList"
                    :key="icon"
                    class="icon-item"
                    :class="{ active: form.icon === icon }"
                    @click="form.icon = icon"
                  >
                    <el-icon :size="20"><component :is="icon" /></el-icon>
                    <span class="icon-name">{{ icon }}</span>
                  </div>
                </div>
              </el-popover>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限标识">
              <el-input
                v-model="form.permission"
                placeholder="请输入权限标识，如：system:menu:add"
                maxlength="100"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, Refresh, Edit, Delete, FolderOpened, Menu, Operation, ArrowDown,
  HomeFilled, Setting, User, Avatar, Document, List, Folder, Tickets,
  Lock, Unlock, View, EditPen, DeleteFilled, PlusFilled, SearchFilled,
  Download, Upload, RefreshRight, Share, Link, Star, Heart,
  Message, Bell, WarnCircle, CircleCheck, CircleClose, InfoFilled,
  ArrowRight, ArrowLeft, ArrowUp, Fold, Expand,
  Connection, Coin, Monitor, Tools, DataAnalysis, OfficeBuilding
} from '@element-plus/icons-vue'
import {
  getMenuTree,
  createMenu,
  updateMenu,
  deleteMenu,
  getMenu
} from '@/api/menu'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const tableRef = ref(null)
const searchKeyword = ref('')

const isEdit = ref(false)
const parentIdForAdd = ref(0)

const menuTree = ref([])

const iconList = ref([
  'HomeFilled', 'Setting', 'User', 'Avatar', 'Document', 'List', 'Folder', 'Tickets',
  'Lock', 'Unlock', 'View', 'EditPen', 'DeleteFilled', 'PlusFilled', 'SearchFilled',
  'Download', 'Upload', 'RefreshRight', 'Share', 'Link', 'Star', 'Heart',
  'Message', 'Bell', 'WarnCircle', 'CircleCheck', 'CircleClose', 'InfoFilled',
  'Menu', 'FolderOpened', 'Operation', 'Connection', 'Coin', 'Monitor', 'Tools',
  'DataAnalysis', 'OfficeBuilding'
])

const dialogTitle = computed(() => isEdit.value ? '编辑菜单' : '新增菜单')

const filteredTreeData = computed(() => {
  if (!searchKeyword.value) {
    return menuTree.value
  }
  return filterTree(menuTree.value, searchKeyword.value)
})

const menuOptions = computed(() => {
  const options = [{ id: 0, name: '顶级菜单', type: 1, icon: 'FolderOpened', children: [] }]
  if (isEdit.value && form.value.id) {
    const filtered = filterOutNodeAndButton(menuTree.value, form.value.id)
    options[0].children = filtered
  } else {
    options[0].children = filterOutButton(JSON.parse(JSON.stringify(menuTree.value)))
  }
  return options
})

const form = reactive({
  id: null,
  parentId: 0,
  name: '',
  type: 2,
  path: '',
  component: '',
  icon: '',
  permission: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { min: 1, max: 50, message: '菜单名称长度在1-50个字符之间', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择菜单类型', trigger: 'change' }
  ],
  path: [
    {
      validator: (rule, value, callback) => {
        if (form.type !== 3 && !value) {
          callback(new Error('请输入路由路径'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const filterTree = (tree, keyword) => {
  if (!tree || tree.length === 0) return []
  
  const result = []
  tree.forEach(node => {
    const matched = node.name && node.name.toLowerCase().includes(keyword.toLowerCase())
    
    let filteredChildren = []
    if (node.children && node.children.length > 0) {
      filteredChildren = filterTree(node.children, keyword)
    }
    
    if (matched || filteredChildren.length > 0) {
      const newNode = { ...node }
      if (filteredChildren.length > 0) {
        newNode.children = filteredChildren
      }
      result.push(newNode)
    }
  })
  
  return result
}

const filterOutNode = (tree, excludeId) => {
  if (!tree || tree.length === 0) return []
  
  const result = []
  tree.forEach(node => {
    if (node.id === excludeId) {
      return
    }
    
    const newNode = { ...node }
    if (node.children && node.children.length > 0) {
      newNode.children = filterOutNode(node.children, excludeId)
    }
    result.push(newNode)
  })
  
  return result
}

const filterOutNodeAndButton = (tree, excludeId) => {
  if (!tree || tree.length === 0) return []
  
  const result = []
  tree.forEach(node => {
    if (node.id === excludeId || node.type === 3) {
      return
    }
    
    const newNode = { ...node }
    if (node.children && node.children.length > 0) {
      newNode.children = filterOutNodeAndButton(node.children, excludeId)
    }
    result.push(newNode)
  })
  
  return result
}

const filterOutButton = (tree) => {
  if (!tree || tree.length === 0) return []
  
  const result = []
  tree.forEach(node => {
    if (node.type === 3) {
      return
    }
    
    const newNode = { ...node }
    if (node.children && node.children.length > 0) {
      newNode.children = filterOutButton(node.children)
    }
    result.push(newNode)
  })
  
  return result
}

const getTypeLabel = (type) => {
  const typeMap = { 1: '目录', 2: '菜单', 3: '按钮' }
  return typeMap[type] || '未知'
}

const getTypeTagType = (type) => {
  const typeMap = { 1: 'primary', 2: 'success', 3: 'warning' }
  return typeMap[type] || 'info'
}

const fetchMenuTree = async () => {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuTree.value = res.data || []
  } catch (error) {
    console.error('获取菜单树失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
}

const resetForm = () => {
  form.id = null
  form.parentId = 0
  form.name = ''
  form.type = 2
  form.path = ''
  form.component = ''
  form.icon = ''
  form.permission = ''
  form.sort = 0
  form.status = 1
  formRef.value?.resetFields()
}

const handleAdd = (parentId = 0) => {
  isEdit.value = false
  parentIdForAdd.value = parentId
  resetForm()
  form.parentId = parentId
  if (parentId > 0) {
    const parent = findNodeById(menuTree.value, parentId)
    if (parent) {
      form.type = parent.type === 1 ? 2 : 3
    }
  }
  dialogVisible.value = true
}

const findNodeById = (tree, id) => {
  if (!tree || tree.length === 0) return null
  
  for (const node of tree) {
    if (node.id === id) {
      return node
    }
    if (node.children && node.children.length > 0) {
      const found = findNodeById(node.children, id)
      if (found) return found
    }
  }
  return null
}

const handleEdit = async (row) => {
  isEdit.value = true
  resetForm()
  
  try {
    const res = await getMenu(row.id)
    const menuData = res.data
    form.id = menuData.id
    form.parentId = menuData.parentId || 0
    form.name = menuData.name
    form.type = menuData.type || 2
    form.path = menuData.path || ''
    form.component = menuData.component || ''
    form.icon = menuData.icon || ''
    form.permission = menuData.permission || ''
    form.sort = menuData.sort || 0
    form.status = menuData.status
    dialogVisible.value = true
  } catch (error) {
    console.error('获取菜单详情失败:', error)
    ElMessage.error('获取菜单详情失败')
  }
}

const handleDelete = async (row) => {
  try {
    const childrenCount = (row.children && row.children.length) || 0

    if (childrenCount > 0) {
      const childNames = row.children.slice(0, 3).map(c => c.name).join('、')
      const moreCount = childrenCount > 3 ? childrenCount - 3 : 0
      const moreText = moreCount > 0 ? ` 等 ${moreCount} 个` : ''

      ElMessage.warning(`菜单 "${row.name}" 下有 ${childrenCount} 个子菜单，请先删除子菜单`)
      return
    }

    await ElMessageBox.confirm(`确定要删除菜单 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    fetchMenuTree()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateMenu(form)
      ElMessage.success('更新成功')
    } else {
      await createMenu(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchMenuTree()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchMenuTree()
})
</script>

<style scoped>
.menu-container {
  width: 100%;
}

.toolbar-card {
  margin-bottom: 20px;
}

.toolbar-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.table-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.menu-name {
  display: flex;
  align-items: center;
  gap: 6px;
}

.folder-icon {
  color: #e6a23c;
}

.menu-icon {
  color: #409eff;
}

.button-icon {
  color: #e6a23c;
}

.menu-table {
  .el-table__row--level-0 {
    background-color: #f5f7fa;
  }
}

.icon-selector {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.icon-selector:hover {
  border-color: #c0c4cc;
}

.selected-icon {
  color: #409eff;
}

.placeholder-text {
  color: #c0c4cc;
}

.arrow-icon {
  color: #c0c4cc;
  font-size: 12px;
}

.icon-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  max-height: 300px;
  overflow-y: auto;
}

.icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.icon-item:hover {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.icon-item.active {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.icon-item .icon-name {
  font-size: 10px;
  color: #909399;
  margin-top: 4px;
  max-width: 56px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 768px) {
  .toolbar-row {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-row .el-input,
  .toolbar-row .el-button {
    width: 100% !important;
  }
}
</style>
