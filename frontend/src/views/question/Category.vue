<template>
  <div class="category-container">
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar-row">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入分类名称搜索"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" :icon="Plus" @click="handleAdd(0)">新增一级分类</el-button>
        <el-button :icon="Refresh" @click="fetchCategoryTree">刷新</el-button>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>题目分类管理</span>
          <el-tag type="info" effect="plain">
            提示：拖拽行可调整排序，拖拽到其他行可移动层级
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
        class="category-table"
        @row-drag-start="onDragStart"
        @row-drag-enter="onDragEnter"
        @row-drag-over="onDragOver"
        @row-drag-end="onDragEnd"
        :row-class-name="getRowClassName"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />

        <el-table-column prop="name" label="分类名称" min-width="200">
          <template #default="scope">
            <div class="category-name">
              <el-icon v-if="scope.row.children && scope.row.children.length > 0" class="folder-icon">
                <FolderOpened />
              </el-icon>
              <el-icon v-else class="file-icon">
                <Document />
              </el-icon>
              <span>{{ scope.row.name }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.description || '-' }}
          </template>
        </el-table-column>

        <el-table-column prop="sort" label="排序" width="100" align="center">
          <template #default="scope">
            <el-input-number
              v-model="scope.row.sort"
              :min="0"
              :max="999"
              size="small"
              :disabled="draggingRowId === scope.row.id"
              @change="(val) => handleSortChange(scope.row, val)"
            />
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" effect="plain">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="180" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="280" align="center">
          <template #default="scope">
            <el-button type="primary" link :icon="Plus" @click="handleAdd(scope.row.id)">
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

      <el-empty v-if="!loading && filteredTreeData.length === 0" description="暂无分类数据">
        <el-button type="primary" @click="handleAdd(0)">新增第一个分类</el-button>
      </el-empty>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="上级分类">
          <el-tree-select
            v-model="form.parentId"
            :data="categoryOptions"
            :props="{ label: 'name', value: 'id', children: 'children', disabled: 'disabled' }"
            placeholder="请选择上级分类（不选则为一级分类）"
            clearable
            check-strictly
            :filterable="true"
            :default-expand-all="true"
            style="width: 100%"
          >
            <template #default="{ node, data }">
              <span>{{ data.name }}</span>
            </template>
          </el-tree-select>
        </el-form-item>

        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="分类描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述（可选）"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="moveDialogVisible"
      title="移动分类"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form label-width="100px">
        <el-form-item label="当前分类">
          <el-tag type="primary" effect="plain">{{ movingCategory?.name }}</el-tag>
        </el-form-item>
        <el-form-item label="目标位置">
          <el-radio-group v-model="moveType">
            <el-radio value="before">移到上方</el-radio>
            <el-radio value="after">移到下方</el-radio>
            <el-radio value="inner">作为子分类</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="目标分类">
          <el-tag type="info" effect="plain">{{ targetCategory?.name }}</el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="moveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="moveLoading" @click="confirmMove">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, Refresh, Edit, Delete, FolderOpened, Document
} from '@element-plus/icons-vue'
import {
  getCategoryTree,
  createCategory,
  updateCategory,
  deleteCategory,
  getChildren,
  updateSort,
  moveCategory,
  moveWithPosition
} from '@/api/questionCategory'

const loading = ref(false)
const submitLoading = ref(false)
const moveLoading = ref(false)
const dialogVisible = ref(false)
const moveDialogVisible = ref(false)
const formRef = ref(null)
const tableRef = ref(null)
const searchKeyword = ref('')

const isEdit = ref(false)
const parentIdForAdd = ref(0)
const draggingRowId = ref(null)
const draggingRow = ref(null)
const movingCategory = ref(null)
const targetCategory = ref(null)
const moveType = ref('inner')

const categoryTree = ref([])

const dialogTitle = computed(() => isEdit.value ? '编辑分类' : '新增分类')

const filteredTreeData = computed(() => {
  if (!searchKeyword.value) {
    return categoryTree.value
  }
  return filterTree(categoryTree.value, searchKeyword.value)
})

const categoryOptions = computed(() => {
  const options = [{ id: 0, name: '顶级分类', children: [] }]
  if (isEdit.value && form.value.id) {
    const filtered = filterOutNode(categoryTree.value, form.value.id)
    options[0].children = filtered
  } else {
    options[0].children = JSON.parse(JSON.stringify(categoryTree.value))
  }
  return options
})

const form = reactive({
  id: null,
  parentId: 0,
  name: '',
  description: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 1, max: 100, message: '分类名称长度在1-100个字符之间', trigger: 'blur' }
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

const flattenTree = (tree, level = 0) => {
  const result = []
  tree.forEach(node => {
    result.push({ ...node, level })
    if (node.children && node.children.length > 0) {
      result.push(...flattenTree(node.children, level + 1))
    }
  })
  return result
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const hasChildren = (row) => {
  return row.children && row.children.length > 0
}

const getRowClassName = ({ row }) => {
  if (draggingRowId.value === row.id) {
    return 'dragging-row'
  }
  return ''
}

const fetchCategoryTree = async () => {
  loading.value = true
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data || []
  } catch (error) {
    console.error('获取分类树失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // 搜索逻辑已在 computed 中处理
}

const resetForm = () => {
  form.id = null
  form.parentId = 0
  form.name = ''
  form.description = ''
  form.sort = 0
  form.status = 1
  formRef.value?.resetFields()
}

const handleAdd = (parentId = 0) => {
  isEdit.value = false
  parentIdForAdd.value = parentId
  resetForm()
  form.parentId = parentId
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  resetForm()
  form.id = row.id
  form.parentId = row.parentId || 0
  form.name = row.name
  form.description = row.description || ''
  form.sort = row.sort || 0
  form.status = row.status
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    let cascade = false
    let confirmMessage = ''

    const childrenCount = hasChildren(row) ? row.children.length : 0

    if (childrenCount > 0) {
      const childNames = row.children.slice(0, 3).map(c => c.name).join('、')
      const moreCount = childrenCount > 3 ? childrenCount - 3 : 0
      const moreText = moreCount > 0 ? ` 等 ${moreCount} 个` : ''

      confirmMessage = `确定要删除分类 "${row.name}" 吗？\n\n该分类下有 ${childrenCount} 个子分类：\n${childNames}${moreText}\n\n选择"确定并级联删除"将同时删除所有子分类。`

      const { value } = await ElMessageBox.confirm(confirmMessage, '提示', {
        confirmButtonText: '确定并级联删除',
        cancelButtonText: '取消',
        type: 'warning',
        distinguishCancelAndClose: true
      }).catch(action => {
        if (action === 'cancel') {
          return { value: 'cancel' }
        }
        return { value: 'confirm' }
      })

      if (value === 'cancel') {
        return
      }
      cascade = true
    } else {
      confirmMessage = `确定要删除分类 "${row.name}" 吗？`
      await ElMessageBox.confirm(confirmMessage, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      cascade = false
    }

    await deleteCategory(row.id, cascade)
    ElMessage.success('删除成功')
    fetchCategoryTree()
  } catch (error) {
    if (error !== 'cancel' && error?.value !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleSortChange = async (row, newSort) => {
  try {
    await updateSort(row.id, newSort)
    ElMessage.success('排序更新成功')
  } catch (error) {
    console.error('更新排序失败:', error)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCategory(form)
      ElMessage.success('更新成功')
    } else {
      await createCategory(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchCategoryTree()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const onDragStart = (row, node, raw, event) => {
  draggingRowId.value = row.id
  draggingRow.value = row
}

const onDragEnter = (draggingNode, dropNode, type, event) => {
  // 阻止拖动到自身
  if (draggingNode.data.id === dropNode.data.id) {
    return false
  }
}

const onDragOver = (draggingNode, dropNode, type, event) => {
  // 阻止拖动到自身的子节点
  const isDescendant = checkDescendant(draggingNode.data.id, dropNode.data.id)
  if (isDescendant && type === 'inner') {
    return false
  }
}

const onDragEnd = (draggingNode, dropNode, dropType, event) => {
  draggingRowId.value = null
  draggingRow.value = null

  if (!dropNode || !dropType) return

  const fromId = draggingNode.data.id
  const toId = dropNode.data.id

  if (fromId === toId) return

  if (checkDescendant(fromId, toId) && dropType === 'inner') {
    ElMessage.warning('不能将分类移动到其子分类下')
    fetchCategoryTree()
    return
  }

  movingCategory.value = draggingNode.data
  targetCategory.value = dropNode.data

  if (dropType === 'before' || dropType === 'after') {
    moveType.value = dropType
  } else {
    moveType.value = 'inner'
  }

  moveDialogVisible.value = true
}

const checkDescendant = (ancestorId, targetId) => {
  const check = (tree, ancestorId, targetId) => {
    for (const node of tree) {
      if (node.id === ancestorId) {
        return findInTree([node], targetId)
      }
      if (node.children && node.children.length > 0) {
        if (check(node.children, ancestorId, targetId)) {
          return true
        }
      }
    }
    return false
  }
  return check(categoryTree.value, ancestorId, targetId)
}

const findInTree = (tree, targetId) => {
  for (const node of tree) {
    if (node.id === targetId) {
      return true
    }
    if (node.children && node.children.length > 0) {
      if (findInTree(node.children, targetId)) {
        return true
      }
    }
  }
  return false
}

const confirmMove = async () => {
  if (!movingCategory.value || !targetCategory.value) return

  moveLoading.value = true
  try {
    await moveWithPosition(movingCategory.value.id, targetCategory.value.id, moveType.value)
    
    ElMessage.success('移动成功')
    moveDialogVisible.value = false
    fetchCategoryTree()
  } catch (error) {
    console.error('移动失败:', error)
  } finally {
    moveLoading.value = false
  }
}

onMounted(() => {
  fetchCategoryTree()
})
</script>

<style scoped>
.category-container {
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

.category-name {
  display: flex;
  align-items: center;
  gap: 6px;
}

.folder-icon {
  color: #e6a23c;
}

.file-icon {
  color: #409eff;
}

.category-table {
  .el-table__row--level-0 {
    background-color: #f5f7fa;
  }
}

:deep(.dragging-row) {
  opacity: 0.5;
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
