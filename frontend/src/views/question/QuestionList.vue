<template>
  <div class="page-container">
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar-row">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="题目分类">
            <el-tree-select
              v-model="searchForm.categoryId"
              :data="categoryOptions"
              :props="{ label: 'name', value: 'id', children: 'children' }"
              placeholder="请选择分类"
              clearable
              check-strictly
              :filterable="true"
              :default-expand-all="true"
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="关键词">
            <el-input
              v-model="searchForm.keyword"
              placeholder="请输入题目标题"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="难度">
            <el-select v-model="searchForm.difficulty" placeholder="请选择难度" clearable style="width: 120px">
              <el-option label="简单" :value="1" />
              <el-option label="较易" :value="2" />
              <el-option label="中等" :value="3" />
              <el-option label="较难" :value="4" />
              <el-option label="困难" :value="5" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="toolbar-row action-row">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增题目</el-button>
        <el-button
          type="danger"
          :icon="Delete"
          :disabled="selectedIds.length === 0"
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
        <el-button
          type="success"
          :icon="Download"
          :disabled="selectedIds.length > 0"
          @click="handleExportAll"
        >
          全部导出
        </el-button>
        <el-button
          type="success"
          :icon="Download"
          :disabled="selectedIds.length === 0"
          @click="handleExportSelected"
        >
          选中导出
        </el-button>
        <el-upload
          :show-file-list="false"
          :on-change="handleImport"
          :auto-upload="false"
          accept=".xlsx,.xls"
        >
          <el-button type="warning" :icon="Upload">导入题目</el-button>
        </el-upload>
        <el-button type="info" :icon="Document" @click="handleDownloadTemplate">下载模板</el-button>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>题目列表</span>
          <el-tag type="info" effect="plain">
            共 {{ total }} 条记录，已选择 {{ selectedIds.length }} 条
          </el-tag>
        </div>
      </template>

      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="tableData"
        row-key="id"
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="categoryName" label="分类" width="120" show-overflow-tooltip>
          <template #default="scope">
            <el-tag size="small" effect="plain">{{ scope.row.categoryName || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="题目标题" min-width="250" show-overflow-tooltip>
          <template #default="scope">
            <div v-html="scope.row.title" class="title-content"></div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" size="small">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80" align="center">
          <template #default="scope">
            <el-rate
              v-model="scope.row.difficulty"
              disabled
              :max="5"
              size="small"
              :colors="getDifficultyColors(scope.row.difficulty)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="80" align="center">
          <template #default="scope">
            <span class="score-text">{{ scope.row.score || 0 }} 分</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="(val) => handleStatusChange(scope.row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="220" align="center">
          <template #default="scope">
            <el-button type="primary" link :icon="View" @click="handleView(scope.row)">查看</el-button>
            <el-button type="primary" link :icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无题目数据">
        <el-button type="primary" @click="handleAdd">新增第一个题目</el-button>
      </el-empty>

      <el-pagination
        v-if="tableData.length > 0"
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        :current-page="pagination.current"
        :page-size="pagination.size"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
      @closed="resetForm"
      class="question-dialog"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="question-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="题目分类" prop="categoryId">
              <el-tree-select
                v-model="form.categoryId"
                :data="categoryOptions"
                :props="{ label: 'name', value: 'id', children: 'children' }"
                placeholder="请选择题目分类"
                clearable
                check-strictly
                :filterable="true"
                :default-expand-all="true"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="题目类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
                <el-option label="单选题" value="SINGLE" />
                <el-option label="多选题" value="MULTIPLE" />
                <el-option label="判断题" value="JUDGE" />
                <el-option label="填空题" value="FILL" />
                <el-option label="简答题" value="ESSAY" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="难度">
              <el-rate
                v-model="form.difficulty"
                :max="5"
                show-text
                :texts="['简单', '较易', '中等', '较难', '困难']"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分值">
              <el-input-number v-model="form.score" :min="0" :max="100" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="题目标题" prop="title">
          <div class="editor-container">
            <Toolbar
              :editor="editorRef"
              :defaultConfig="toolbarConfig"
              :mode="mode"
            />
            <Editor
              v-model="form.title"
              :defaultConfig="editorConfig"
              :mode="mode"
              @onCreated="handleCreated"
            />
          </div>
        </el-form-item>

        <el-form-item label="选项" v-if="form.type === 'SINGLE' || form.type === 'MULTIPLE'">
          <div class="options-container">
            <el-table :data="formOptions" border size="small" style="width: 100%">
              <el-table-column label="选项" width="80" align="center">
                <template #default="scope">
                  <el-tag>{{ scope.row.label }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="选项内容" min-width="200">
                <template #default="scope">
                  <el-input
                    v-model="scope.row.content"
                    placeholder="请输入选项内容"
                    @change="handleOptionChange"
                  />
                </template>
              </el-table-column>
              <el-table-column label="是否正确" width="100" align="center">
                <template #default="scope">
                  <el-checkbox
                    v-model="scope.row.isCorrect"
                    @change="handleCorrectChange(scope.row)"
                  >
                    正确
                  </el-checkbox>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center">
                <template #default="scope">
                  <el-button type="danger" link :icon="Delete" @click="handleRemoveOption(scope.$index)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" link :icon="Plus" @click="handleAddOption" class="add-option-btn">
              添加选项
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="答案" prop="answer" v-if="form.type === 'JUDGE'">
          <el-radio-group v-model="form.answer">
            <el-radio value="正确">正确</el-radio>
            <el-radio value="错误">错误</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="答案" prop="answer" v-else-if="form.type === 'FILL' || form.type === 'ESSAY'">
          <el-input
            v-model="form.answer"
            type="textarea"
            :rows="3"
            placeholder="请输入答案"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="解析">
          <div class="editor-container">
            <Toolbar
              :editor="analysisEditorRef"
              :defaultConfig="toolbarConfig"
              :mode="mode"
            />
            <Editor
              v-model="form.analysis"
              :defaultConfig="editorConfig"
              :mode="mode"
              @onCreated="handleAnalysisCreated"
            />
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="viewDialogVisible"
      title="查看题目详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="题目分类">{{ viewQuestion.categoryName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="题目类型">
          <el-tag :type="getTypeTagType(viewQuestion.type)" size="small">
            {{ getTypeText(viewQuestion.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="难度">
          <el-rate v-model="viewQuestion.difficulty" disabled :max="5" size="small" />
        </el-descriptions-item>
        <el-descriptions-item label="分值">{{ viewQuestion.score || 0 }} 分</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewQuestion.status === 1 ? 'success' : 'danger'" effect="plain">
            {{ viewQuestion.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(viewQuestion.createTime) }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">题目标题</el-divider>
      <div class="view-content" v-html="viewQuestion.title"></div>

      <el-divider content-position="left" v-if="viewOptions.length > 0">选项</el-divider>
      <div class="options-list" v-if="viewOptions.length > 0">
        <div v-for="option in viewOptions" :key="option.label" class="option-item">
          <el-tag :type="option.isCorrect ? 'success' : 'info'" size="small">{{ option.label }}</el-tag>
          <span class="option-content">{{ option.content }}</span>
          <el-tag v-if="option.isCorrect" type="success" effect="plain" size="small">正确答案</el-tag>
        </div>
      </div>

      <el-divider content-position="left">答案</el-divider>
      <div class="view-content view-answer">{{ viewQuestion.answer || '-' }}</div>

      <el-divider content-position="left" v-if="viewQuestion.analysis">解析</el-divider>
      <div class="view-content" v-html="viewQuestion.analysis" v-if="viewQuestion.analysis"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, shallowRef, h } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Delete, Download, Upload, Document, View, Edit
} from '@element-plus/icons-vue'
import {
  getQuestionPage, getQuestion, createQuestion, updateQuestion,
  deleteQuestion, batchDeleteQuestions, updateQuestionStatus,
  exportQuestions, importQuestions, downloadTemplate
} from '@/api/question'
import { getCategoryTree } from '@/api/questionCategory'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const router = useRouter()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const formRef = ref(null)
const tableRef = ref(null)

const categoryOptions = ref([])
const tableData = ref([])
const selectedIds = ref([])
const total = ref(0)
const isEdit = ref(false)
const isView = ref(false)

const searchForm = reactive({
  categoryId: null,
  keyword: '',
  difficulty: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10
})

const form = reactive({
  id: null,
  categoryId: null,
  title: '',
  type: 'SINGLE',
  options: '',
  answer: '',
  analysis: '',
  difficulty: 3,
  score: 1,
  status: 1,
  sort: 0
})

const formOptions = ref([])
const viewQuestion = ref({})
const viewOptions = ref([])

const editorRef = shallowRef()
const analysisEditorRef = shallowRef()
const mode = ref('default')

const toolbarConfig = {
  excludeKeys: [
    'insertVideo', 'uploadVideo', 'insertTable',
    'fullScreen', 'readOnly', 'codeBlock', 'bulletedList',
    'insertImage', 'uploadImage', 'blockquote'
  ]
}

const editorConfig = {
  placeholder: '请输入内容...',
  MENU_CONF: {}
}

const rules = {
  categoryId: [
    { required: true, message: '请选择题目分类', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择题目类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入题目标题', trigger: 'blur' }
  ],
  answer: [
    { required: true, message: '请输入答案', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => {
  if (isView.value) return '查看题目'
  return isEdit.value ? '编辑题目' : '新增题目'
})

const optionLabels = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H']

const getTypeText = (type) => {
  const map = {
    'SINGLE': '单选题',
    'MULTIPLE': '多选题',
    'JUDGE': '判断题',
    'FILL': '填空题',
    'ESSAY': '简答题'
  }
  return map[type] || type
}

const getTypeTagType = (type) => {
  const map = {
    'SINGLE': 'primary',
    'MULTIPLE': 'success',
    'JUDGE': 'warning',
    'FILL': 'info',
    'ESSAY': 'danger'
  }
  return map[type] || 'info'
}

const getDifficultyColors = (difficulty) => {
  if (difficulty <= 2) return '#95d475'
  if (difficulty === 3) return '#f7ba1e'
  return '#f56c6c'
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

const fetchCategoryTree = async () => {
  try {
    const res = await getCategoryTree()
    categoryOptions.value = res.data || []
  } catch (error) {
    console.error('获取分类树失败:', error)
  }
}

const fetchQuestionPage = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const res = await getQuestionPage(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取题目列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchQuestionPage()
}

const handleReset = () => {
  searchForm.categoryId = null
  searchForm.keyword = ''
  searchForm.difficulty = null
  searchForm.status = null
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchQuestionPage()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchQuestionPage()
}

const resetForm = () => {
  form.id = null
  form.categoryId = null
  form.title = ''
  form.type = 'SINGLE'
  form.options = ''
  form.answer = ''
  form.analysis = ''
  form.difficulty = 3
  form.score = 1
  form.status = 1
  form.sort = 0
  formOptions.value = []
  formRef.value?.resetFields()
}

const initOptions = () => {
  if (form.type === 'SINGLE' || form.type === 'MULTIPLE') {
    if (formOptions.value.length === 0) {
      formOptions.value = [
        { label: 'A', content: '', isCorrect: false },
        { label: 'B', content: '', isCorrect: false },
        { label: 'C', content: '', isCorrect: false },
        { label: 'D', content: '', isCorrect: false }
      ]
    }
  }
}

const parseOptions = (optionsStr) => {
  if (!optionsStr) return []
  try {
    return JSON.parse(optionsStr)
  } catch (e) {
    return []
  }
}

const optionsToJson = () => {
  return JSON.stringify(formOptions.value.map(item => ({
    label: item.label,
    content: item.content,
    isCorrect: item.isCorrect
  })))
}

const getAnswerFromOptions = () => {
  const correctOptions = formOptions.value.filter(item => item.isCorrect)
  if (correctOptions.length === 0) return ''
  return correctOptions.map(item => item.label).join(',')
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

const handleAnalysisCreated = (editor) => {
  analysisEditorRef.value = editor
}

const handleAddOption = () => {
  const nextIndex = formOptions.value.length
  if (nextIndex >= optionLabels.length) {
    ElMessage.warning('最多只能添加 ' + optionLabels.length + ' 个选项')
    return
  }
  formOptions.value.push({
    label: optionLabels[nextIndex],
    content: '',
    isCorrect: false
  })
}

const handleRemoveOption = (index) => {
  if (formOptions.value.length <= 2) {
    ElMessage.warning('至少保留2个选项')
    return
  }
  formOptions.value.splice(index, 1)
  formOptions.value.forEach((item, idx) => {
    item.label = optionLabels[idx]
  })
}

const handleOptionChange = () => {
  form.options = optionsToJson()
}

const handleCorrectChange = (row) => {
  if (form.type === 'SINGLE' || form.type === 'JUDGE') {
    formOptions.value.forEach(item => {
      item.isCorrect = item.label === row.label
    })
  }
  form.answer = getAnswerFromOptions()
}

const handleAdd = () => {
  isEdit.value = false
  isView.value = false
  resetForm()
  initOptions()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  isView.value = false
  resetForm()
  form.id = row.id
  form.categoryId = row.categoryId
  form.title = row.title || ''
  form.type = row.type || 'SINGLE'
  form.options = row.options || ''
  form.answer = row.answer || ''
  form.analysis = row.analysis || ''
  form.difficulty = row.difficulty || 3
  form.score = row.score || 1
  form.status = row.status == null ? 1 : row.status
  form.sort = row.sort || 0

  formOptions.value = parseOptions(row.options)
  if (formOptions.value.length === 0 && (form.type === 'SINGLE' || form.type === 'MULTIPLE')) {
    initOptions()
  }

  dialogVisible.value = true
}

const handleView = async (row) => {
  try {
    const res = await getQuestion(row.id)
    viewQuestion.value = res.data || {}
    viewOptions.value = parseOptions(viewQuestion.value.options)
    viewDialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除题目 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    fetchQuestionPage()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return

  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 道题目吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await batchDeleteQuestions(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchQuestionPage()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
    }
  }
}

const handleStatusChange = async (row, status) => {
  try {
    await updateQuestionStatus(row.id, status)
    ElMessage.success(status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    console.error('更新状态失败:', error)
    row.status = status === 1 ? 0 : 1
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if ((form.type === 'SINGLE' || form.type === 'MULTIPLE') && formOptions.value.length > 0) {
    form.options = optionsToJson()
    form.answer = getAnswerFromOptions()

    if (!form.answer) {
      ElMessage.warning('请选择正确答案')
      return
    }

    const emptyOptions = formOptions.value.filter(item => !item.content.trim())
    if (emptyOptions.length > 0) {
      ElMessage.warning('请填写所有选项内容')
      return
    }
  }

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateQuestion(form)
      ElMessage.success('更新成功')
    } else {
      await createQuestion(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchQuestionPage()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleExportAll = async () => {
  try {
    const params = { ...searchForm }
    const res = await exportQuestions(params)
    downloadBlob(res, `题目数据_${Date.now()}.xlsx`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

const handleExportSelected = async () => {
  if (selectedIds.value.length === 0) return

  try {
    const params = { ids: selectedIds.value.join(',') }
    const res = await exportQuestions(params)
    downloadBlob(res, `选中题目_${Date.now()}.xlsx`)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

const handleImport = async (file) => {
  try {
    const res = await importQuestions(file.raw)
    ElMessage.success(`成功导入 ${res.data} 道题目`)
    fetchQuestionPage()
  } catch (error) {
    console.error('导入失败:', error)
  }
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadTemplate()
    downloadBlob(res, '题目导入模板.xlsx')
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载模板失败:', error)
  }
}

const downloadBlob = (blob, fileName) => {
  const url = window.URL.createObjectURL(new Blob([blob]))
  const link = document.createElement('a')
  link.href = url
  link.setAttribute('download', fileName)
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

watch(() => form.type, (newType) => {
  if (newType === 'SINGLE' || newType === 'MULTIPLE') {
    if (formOptions.value.length === 0) {
      initOptions()
    }
    form.answer = getAnswerFromOptions()
  } else if (newType === 'JUDGE') {
    if (!form.answer || form.answer !== '正确' && form.answer !== '错误') {
      form.answer = '正确'
    }
  } else {
    if (!form.answer) {
      form.answer = ''
    }
  }
})

onMounted(() => {
  fetchCategoryTree()
  fetchQuestionPage()
})
</script>

<style scoped>
.page-container {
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

.action-row {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.search-form {
  margin-bottom: 0;
}

.table-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-content {
  max-height: 60px;
  overflow: hidden;
  line-height: 1.5;
}

.title-content :deep(*) {
  font-size: 14px;
  margin: 0;
  padding: 0;
}

.score-text {
  color: #e6a23c;
  font-weight: bold;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.editor-container {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.options-container {
  width: 100%;
}

.add-option-btn {
  margin-top: 12px;
}

.view-content {
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
}

.view-content :deep(*) {
  margin: 0;
  padding: 0;
}

.view-answer {
  color: #67c23a;
  font-weight: bold;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.option-content {
  flex: 1;
}

.question-form {
  max-height: 60vh;
  overflow-y: auto;
  padding-right: 10px;
}

.question-form::-webkit-scrollbar {
  width: 6px;
}

.question-form::-webkit-scrollbar-thumb {
  background-color: #c1c1c1;
  border-radius: 3px;
}

:deep(.question-dialog) {
  .el-dialog__body {
    padding-bottom: 0;
  }
}

@media (max-width: 768px) {
  .toolbar-row {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-row .el-input,
  .toolbar-row .el-button,
  .toolbar-row .el-select,
  .toolbar-row .el-tree-select {
    width: 100% !important;
  }

  .search-form .el-form-item {
    margin-bottom: 12px;
  }
}
</style>
