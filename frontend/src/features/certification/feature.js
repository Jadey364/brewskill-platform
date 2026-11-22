import { certifications } from './fixtures.js'
export const certificationFeature = {
  id: 'certification', title: 'Certification Management', owner: 'Trần Nguyễn Minh Cường · UC-07',
  pages: [
    { key: 'certifications', path: 'certifications', title: 'Certifications', kind: 'list', rows: certifications.filter(item => item.status === 'ISSUED'), entityLabel: 'Certificate', createPath: 'certifications/issue', detailPath: 'certifications/:id', columns: [{ key: 'name', label: 'Certificate' }, { key: 'barista', label: 'Barista' }, { key: 'issuedAt', label: 'Issued date' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'certification-eligible', path: 'certifications/eligible', title: 'Eligibility Review', kind: 'list', rows: certifications.filter(item => item.status !== 'ISSUED'), columns: [{ key: 'barista', label: 'Barista' }, { key: 'name', label: 'Certification' }, { key: 'status', label: 'Review status', format: 'status' }, { key: 'comments', label: 'Notes' }] },
    { key: 'certification-detail', path: 'certifications/:recordId', title: 'Certificate details', kind: 'certificate', rows: certifications, fields: [{ key: 'name', label: 'Certificate' }, { key: 'barista', label: 'Barista' }, { key: 'issuedAt', label: 'Issued date' }, { key: 'comments', label: 'Comments' }, { key: 'status', label: 'Status', format: 'status' }] },
    { key: 'certification-issue', path: 'certifications/issue', title: 'Prepare certificate issuance', kind: 'form', entityLabel: 'Certificate', basePath: 'certifications', fields: [{ name: 'barista', label: 'Barista', type: 'select', options: certifications.map(item => item.barista) }, { name: 'certification', label: 'Certification name', required: true }, { name: 'comments', label: 'Optional comments', type: 'textarea' }], notice: 'Issuance and eligibility evaluation are not connected.' },
  ],
}
