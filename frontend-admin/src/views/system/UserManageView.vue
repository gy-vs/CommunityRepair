<template>
  <div class="user-manage-page">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="showCreateDialog">创建维修人员</el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="角色">
          <el-select v-model="queryParams.role" placeholder="全部角色" clearable style="width: 120px">
            <el-option label="居民" value="RESIDENT" />
            <el-option label="管理员" value="ADMIN" />
            <el-option label="维修人员" value="TECHNICIAN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 100px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="queryParams.keyword" placeholder="姓名/手机号" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table v-loading="loading" :data="users" style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">{{ ROLE_MAP[row.role] }}</template>
        </el-table-column>
        <el-table-column label="技能" min-width="200">
          <template #default="{ row }">
            <template v-if="row.role === 'TECHNICIAN' && parseSkills(row.skills).length > 0">
              <el-tag
                v-for="skill in parseSkills(row.skills)"
                :key="skill"
                size="small"
                type="info"
                class="skill-tag"
              >
                {{ SkillTypeLabels[skill as SkillType] || skill }}
              </el-tag>
            </template>
            <span v-else-if="row.role === 'TECHNICIAN'" class="no-skill">暂无技能</span>
            <span v-else class="not-applicable">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button v-if="row.role === 'TECHNICIAN'" text type="primary" size="small" @click="showEditSkillsDialog(row)">编辑技能</el-button>
              <el-button v-if="row.status === 1" text type="danger" size="small" @click="handleToggleStatus(row, 0)">禁用</el-button>
              <el-button v-else text type="success" size="small" @click="handleToggleStatus(row, 1)">启用</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="queryParams.current" v-model:page-size="queryParams.size" :total="total"
          :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadUsers" @current-change="loadUsers" />
      </div>
    </el-card>

    <el-dialog v-model="createVisible" title="创建维修人员" width="500px">
      <el-form ref="formRef" :model="createForm" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username"><el-input v-model="createForm.username" /></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="createForm.password" type="password" show-password /></el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="createForm.realName" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="createForm.phone" /></el-form-item>
        <el-form-item label="技能" prop="skills">
          <el-select
            v-model="createForm.skills"
            multiple
            placeholder="请选择技能"
            style="width: 100%"
          >
            <el-option
              v-for="item in skillOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editSkillsVisible" title="编辑技能" width="500px">
      <el-form label-width="80px">
        <el-form-item label="维修人员">
          <span>{{ editingUser?.realName }} ({{ editingUser?.username }})</span>
        </el-form-item>
        <el-form-item label="技能">
          <el-checkbox-group v-model="editSkillsForm.skills">
            <el-checkbox
              v-for="item in skillOptions"
              :key="item.value"
              :label="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editSkillsVisible = false">取消</el-button>
        <el-button type="primary" :loading="updatingSkills" @click="handleUpdateSkills">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getUsers, createTechnician, updateUserStatus, updateUserSkills } from '@/api/user'
import { ROLE_MAP, SkillType, SkillTypeLabels, type User } from '@/types'

// 技能选项列表
const skillOptions = Object.entries(SkillTypeLabels).map(([key, label]) => ({
  value: key,
  label: label
}))

const loading = ref(false)
const creating = ref(false)
const updatingSkills = ref(false)
const users = ref<User[]>([])
const total = ref(0)
const createVisible = ref(false)
const editSkillsVisible = ref(false)
const editingUser = ref<User | null>(null)
const formRef = ref<FormInstance>()

const queryParams = reactive({ current: 1, size: 10, role: '', status: undefined as number | undefined, keyword: '' })
const createForm = reactive({ username: '', password: '', realName: '', phone: '', skills: [] as string[] })
const editSkillsForm = reactive({ skills: [] as string[] })

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

// 解析技能为数组（兼容数组和JSON字符串两种格式）
const parseSkills = (skills: string[] | string | undefined): string[] => {
  if (!skills) return []
  if (Array.isArray(skills)) return skills
  try {
    return JSON.parse(skills)
  } catch {
    return []
  }
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await getUsers(queryParams)
    users.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) { console.error('加载用户失败', error) }
  finally { loading.value = false }
}

const handleSearch = () => { queryParams.current = 1; loadUsers() }
const handleReset = () => { Object.assign(queryParams, { current: 1, role: '', status: undefined, keyword: '' }); loadUsers() }

const showCreateDialog = () => {
  Object.assign(createForm, { username: '', password: '', realName: '', phone: '', skills: [] })
  createVisible.value = true
}

const handleCreate = async () => {
  const valid = await formRef.value?.validate()
  if (!valid) return
  creating.value = true
  try {
    await createTechnician({
      username: createForm.username,
      password: createForm.password,
      phone: createForm.phone,
      realName: createForm.realName,
      skills: createForm.skills.length > 0 ? createForm.skills : undefined
    })
    ElMessage.success('创建成功')
    createVisible.value = false
    loadUsers()
  } catch (error: any) { ElMessage.error(error.response?.data?.message || '创建失败') }
  finally { creating.value = false }
}

const showEditSkillsDialog = (user: User) => {
  editingUser.value = user
  editSkillsForm.skills = parseSkills(user.skills)
  editSkillsVisible.value = true
}

const handleUpdateSkills = async () => {
  if (!editingUser.value) return
  updatingSkills.value = true
  try {
    await updateUserSkills(editingUser.value.id, editSkillsForm.skills)
    ElMessage.success('技能更新成功')
    editSkillsVisible.value = false
    loadUsers()
  } catch (error: any) { ElMessage.error(error.response?.data?.message || '更新失败') }
  finally { updatingSkills.value = false }
}

const handleToggleStatus = async (user: User, status: number) => {
  const action = status === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确定要${action}用户 ${user.realName} 吗？`, '提示', { type: 'warning' })
  try {
    await updateUserStatus(user.id, status)
    ElMessage.success(`${action}成功`)
    loadUsers()
  } catch (error: any) { ElMessage.error(error.response?.data?.message || `${action}失败`) }
}

onMounted(() => { loadUsers() })
</script>

<style scoped lang="scss">
.user-manage-page {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }
  .filter-card { margin-bottom: 20px; }
  .pagination { display: flex; justify-content: flex-end; margin-top: 20px; }
  .skill-tag { margin-right: 4px; margin-bottom: 4px; }
  .no-skill { color: #909399; font-size: 12px; }
  .not-applicable { color: #c0c4cc; }
  .action-buttons { display: flex; flex-wrap: nowrap; gap: 4px; }
}
</style>
