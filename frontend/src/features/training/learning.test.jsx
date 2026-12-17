import { fireEvent, render, screen, within } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { afterEach, describe, expect, it, vi } from 'vitest'
import BaristaLearningPage from './BaristaLearningPage.jsx'
import { createLearningService } from './learningService.js'
import { trainingReturnPath } from './trainingNavigation.js'

const { request } = vi.hoisted(() => ({ request: vi.fn() }))
vi.mock('../auth/useAuth.js', () => ({ useAuth: () => ({ request, user: { activeRoles: ['BARISTA'] } }) }))

afterEach(() => vi.resetAllMocks())

describe('online learning', () => {
  it('opens theory practice and displays the explanation only after submission', async () => {
    request.mockImplementation(async (path, options) => {
      if (path === '/learning/learner/8/4') return {
        usage: { id: 4, name: 'Espresso essentials', description: 'Measure each dose.' },
        lessons: [{ title: 'Grind and dose', text: 'Weigh the coffee.', sources: [{ page: 1, quote: 'Weigh the coffee.' }] }],
        videoAvailable: false, progress: { lessonsRead: [], videoPosition: 0, videoCompleted: false },
      }
      if (path === '/learning/learner/8/4/attempts?page=0') return { attempts: [], coverage: [], latestScore: null, bestScore: null }
      if (path === '/learning/learner/8/4/attempts' && options.method === 'POST') return {
        id: 40, questions: [{ prompt: 'What measures the dose?', topic: 'Dose', difficulty: 'EASY', options: ['A spoon', 'A scale'] }],
      }
      if (path === '/learning/learner/8/4/attempts/40/submit') return {
        score: 100, explanations: [{ prompt: 'What measures the dose?', options: ['A spoon', 'A scale'], correctChoice: 1,
          choice: 1, explanation: 'A scale measures coffee mass.', sources: [{ page: 1, quote: 'Weigh the coffee.' }] }],
      }
      throw new Error(path)
    })
    render(<MemoryRouter initialEntries={['/training/assigned-programs/8/learning/4']}><Routes>
      <Route path="/training/assigned-programs/:recordId/learning/:usageId" element={<BaristaLearningPage />} />
    </Routes></MemoryRouter>)
    expect(await screen.findByRole('heading', { name: 'Espresso essentials' })).toBeTruthy()
    fireEvent.click(screen.getByRole('button', { name: 'Start practice' }))
    const question = await screen.findByRole('group', { name: '1. What measures the dose?' })
    expect(screen.queryByText('A scale measures coffee mass.')).toBeNull()
    fireEvent.click(within(question).getByRole('radio', { name: 'A scale' }))
    fireEvent.click(screen.getByRole('button', { name: 'Submit quiz' }))
    expect(await screen.findByText('A scale measures coffee mass.')).toBeTruthy()
    expect(request).toHaveBeenCalledWith('/learning/learner/8/4/attempts/40/submit', expect.objectContaining({
      body: JSON.stringify({ choices: [1] }),
    }))
  })

  it('attaches the selected approved version and does not send the latest draft', async () => {
    const service = createLearningService(request)
    await service.attach(8, { id: 12, latestVersion: 9, latestApprovedVersion: 6 })
    expect(request).toHaveBeenCalledWith('/learning/programs/8/usages', expect.objectContaining({
      method: 'POST', body: JSON.stringify({ resourceId: 12, version: 6 }),
    }))
  })

  it('keeps authorized learning deep links after sign-in', () => {
    const learner = '/workspace/barista/training/assigned-programs/8/learning/4'
    const editor = '/workspace/trainer/training/learning-resources/4'
    expect(trainingReturnPath(learner, 'BARISTA')).toBe(learner)
    expect(trainingReturnPath(editor, 'TRAINER')).toBe(editor)
    expect(trainingReturnPath(editor, 'BARISTA')).toBeNull()
    expect(trainingReturnPath('/workspace/barista/training/learning-resources/4')).toBeNull()
  })
})
