import { createAnalyticsService } from '../analytics/service.js'
import { createTrainingService } from '../training/service.js'
import { createAssessmentService } from '../assessment/service.js'
import { createCertificationService } from '../certification/service.js'
import { formatDisplayDate } from '../../shared/utils/displayDate.js'

const metric = (label, value, detail, error) => ({ label, value: value ?? '—', detail: error ? 'Summary unavailable' : detail })
const percentage = value => value == null ? null : `${value.toFixed(1)}%`
const recordCount = rows => {
  if (!Array.isArray(rows)) throw new TypeError('The server returned an invalid summary response.')
  return rows.length
}

/** Compose existing authorized read contracts; never calculate competency results. */
export function createDashboardService(request) {
  const analytics = createAnalyticsService(request)
  const training = createTrainingService(request)
  const assessment = createAssessmentService(request)
  const certification = createCertificationService(request)
  return {
    async load(role) {
      if (!['BARISTA', 'TRAINER', 'MANAGER'].includes(role)) throw new TypeError('Use a supported workspace role.')
      const readers = {
        programs: () => role === 'BARISTA' ? training.myPrograms({ page: 0, size: 3 }) : training.list({ page: 0, size: 3 }),
        scores: () => role === 'BARISTA' ? analytics.myProfile() : analytics.overview(),
        ...(role === 'TRAINER' ? { pending: async () => recordCount(await assessment.listPending()) } : {}),
        ...(role === 'MANAGER' ? { certificates: async () => recordCount(await certification.listCertificates()) } : {}),
      }
      const entries = Object.entries(readers)
      const results = await Promise.allSettled(entries.map(([, read]) => read()))
      const data = {}, errors = {}
      results.forEach((result, index) => {
        const key = entries[index][0]
        if (result.status === 'fulfilled') data[key] = result.value
        else errors[key] = result.reason
      })
      const score = data.scores
      const metrics = role === 'BARISTA' ? [
        metric('Competency overview', percentage(score?.overallScore), score?.hasData ? 'Latest assessed skills' : 'No completed assessments', errors.scores),
        metric('Training programs', data.programs?.totalElements, 'Your assigned programs', errors.programs),
        metric('Assessed skills', score?.assessedSkillCount, 'Distinct assessed skills', errors.scores),
        metric('Skill gaps', score?.skillGapCount, 'From your competency profile', errors.scores),
      ] : role === 'TRAINER' ? [
        metric('Baristas', score?.baristaCount, 'Within your authorized scope', errors.scores),
        metric('Average competency', percentage(score?.averageScore), 'Latest competency results', errors.scores),
        metric('Skill gaps', score?.skillGapCount, 'Within your authorized scope', errors.scores),
        metric('Pending assessments', data.pending, 'Evidence awaiting review', errors.pending),
      ] : [
        metric('Baristas', score?.baristaCount, 'Within your authorized scope', errors.scores),
        metric('Active programs', data.programs?.statistics?.active, 'Current active programs', errors.programs),
        metric('Skill gaps', score?.skillGapCount, 'From competency analytics', errors.scores),
        metric('Certificates', data.certificates, 'Issued certificates', errors.certificates),
      ]
      return { metrics, errors: Object.keys(errors), items: (data.programs?.items ?? []).map(program => ({
        id: program.id, label: program.name, status: program.status,
        detail: program.targetDate ? `Target ${formatDisplayDate(program.targetDate)}` : 'No target date set',
      })) }
    },
  }
}
