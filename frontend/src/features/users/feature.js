import { users } from './fixtures.js'

const fields = [
  { name: 'name', label: 'Full name', required: true },
  { name: 'email', label: 'Email', type: 'email', required: true },
  { name: 'role', label: 'Role', type: 'select', options: ['BARISTA', 'TRAINER', 'MANAGER'] },
  { name: 'status', label: 'Account status', type: 'select', options: ['ACTIVE', 'INACTIVE', 'LOCKED'] },
]

export const userFeature = {
  id: 'users', title: 'User Management', owner: 'Võ Nguyễn Ngọc Bích · UC-08',
  pages: [
    { key: 'users-list', path: 'users', title: 'Users', kind: 'list', rows: users, entityLabel: 'User', createPath: 'users/new', detailPath: 'users/:id', columns: [{ key: 'name', label: 'Name' }, { key: 'email', label: 'Email' }, { key: 'role', label: 'Role' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'users-new', path: 'users/new', title: 'Create user', kind: 'form', entityLabel: 'User', basePath: 'users', fields },
    { key: 'users-detail', path: 'users/:recordId', title: 'User details', kind: 'detail', rows: users, fields: [{ key: 'name', label: 'Full name' }, { key: 'email', label: 'Email' }, { key: 'role', label: 'Role' }, { key: 'status', label: 'Account status', format: 'status' }], editPath: 'users/:id/edit' },
    { key: 'users-edit', path: 'users/:recordId/edit', title: 'Edit user', kind: 'form', entityLabel: 'User', basePath: 'users', rows: users, fields },
    { key: 'profile', path: 'profile', title: 'My profile', kind: 'detail', rows: users, fixedRecordId: 'user-1', fields: [{ key: 'name', label: 'Full name' }, { key: 'email', label: 'Email' }, { key: 'role', label: 'Role' }, { key: 'status', label: 'Account status', format: 'status' }] },
  ],
}
