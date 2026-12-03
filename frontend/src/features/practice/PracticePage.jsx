import { useEffect, useState } from 'react';
import {
  Alert,
  Button,
  Card,
  Input,
  PageHeader,
  Select,
  Textarea,
} from '../../components/ui/index.js';
import { useAuth } from '../auth/useAuth.js';
import { createPracticeService } from './service.js';

export default function PracticePage() {
  const { request } = useAuth();
  const service = createPracticeService(request);
  const [skills, setSkills] = useState([]);
  const [loadingSkills, setLoadingSkills] = useState(true);
  const [form, setForm] = useState({
    skillId: '',
    fileUrl: '',
    notes: '',
  });
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    let cancelled = false;
    async function loadSkills() {
      setLoadingSkills(true);
      setError('');
      try {
        const response = await request('/competency/skills');
        const data = response?.data?.data ?? response?.data ?? response;
        const skillList = Array.isArray(data) 
          ? data 
          : data?.skills ?? data?.content ?? [];
          
        if (!Array.isArray(skillList)) {
          throw new Error('The competency API returned an invalid skills list.');
        }
        if (!cancelled) {
          setSkills(skillList);
        }
      } catch (err) {
        if (!cancelled) {
          setError(err.message || 'Failed to load competency skills.');
        }
      } finally {
        if (!cancelled) {
          setLoadingSkills(false);
        }
      }
    }
    loadSkills();
    return () => {
      cancelled = true;
    };
  }, [request]);

  const skillOptions = [
    { value: '', label: 'Select a skill...' },
    ...skills.map(skill => ({
      value: String(skill.id ?? skill.skillId),
      label: skill.name ?? skill.skillName ?? `Skill ${skill.id ?? skill.skillId}`,
    }))
  ];

  async function handleSubmit(e) {
    e.preventDefault();
    if (!form.skillId) {
      setError('Please select a competency skill.');
      return;
    }
    setSubmitting(true);
    setError('');
    setNotice('');
    try {
      await service.submitEvidence({
        ...form,
        skillId: Number(form.skillId),
      });
      setNotice('Evidence submitted successfully. Waiting for Trainer assessment.');
      setForm({
        skillId: '',
        fileUrl: '',
        notes: '',
      });
    } catch (err) {
      setError(err.message || 'Failed to submit practice evidence.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="stack stack-lg">
      <PageHeader
        title="Submit Practice Evidence"
        description="Upload your practice results for assessment."
      />
      {notice && (
        <Alert tone="success" onDismiss={() => setNotice('')}>
          {notice}
        </Alert>
      )}
      {error && (
        <Alert tone="error" onDismiss={() => setError('')}>
          {error}
        </Alert>
      )}
      <Card title="New Submission" headingLevel={2}>
        <form className="stack" onSubmit={handleSubmit}>
          <Select
            label="Competency Skill"
            required
            value={form.skillId}
            options={skillOptions}
            disabled={loadingSkills || skillOptions.length === 0}
            onChange={(e) => setForm({ ...form, skillId: e.target.value })}
            hint={
              loadingSkills
                ? 'Loading available skills...'
                : skillOptions.length === 0
                ? 'No competency skills are currently available.'
                : 'Select the skill you are submitting evidence for.'
            }
          />
          <Input
            label="File URL"
            type="url"
            required
            value={form.fileUrl}
            onChange={e => setForm({ ...form, fileUrl: e.target.value })}
            hint="Link to your video/image evidence."
          />
          <Textarea
            label="Notes"
            value={form.notes}
            onChange={e => setForm({ ...form, notes: e.target.value })}
            placeholder="Optional notes for the trainer..."
          />
          <Button
            type="submit"
            disabled={submitting || loadingSkills || skillOptions.length === 0}
          >
            {submitting ? 'Submitting...' : 'Submit Evidence'}
          </Button>
        </form>
      </Card>
    </div>
  );
}