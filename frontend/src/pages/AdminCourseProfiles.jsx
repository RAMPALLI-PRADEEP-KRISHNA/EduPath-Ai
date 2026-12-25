import React, { useEffect, useState, useCallback } from 'react';
import { ShieldCheck, Plus, RefreshCw, History, CheckCircle2, XCircle, Archive, Send, CopyPlus, Edit3, Unlock } from 'lucide-react';
import { courseProfileAdminApi } from '../services/courseProfileAdminApi';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { ErrorMessage } from '../components/ErrorMessage';
import { PageHeader } from '../components/PageHeader';
import { Card } from '../components/Card';
import { Button } from '../components/Button';

const STATUS_BADGES = {
  DRAFT: 'bg-slate-100 text-slate-700 border-slate-300',
  REVIEW: 'bg-amber-50 text-amber-700 border-amber-300',
  VALIDATED: 'bg-indigo-50 text-indigo-700 border-indigo-300',
  ACTIVE: 'bg-emerald-50 text-emerald-700 border-emerald-300',
  ARCHIVED: 'bg-zinc-100 text-zinc-500 border-zinc-300',
};

export const AdminCourseProfiles = () => {
  const [profiles, setProfiles] = useState([]);
  const [courses, setCourses] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [selectedProfile, setSelectedProfile] = useState(null);
  const [courseHistory, setCourseHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  // Create Draft modal state
  const [showCreate, setShowCreate] = useState(false);
  const [createForm, setCreateForm] = useState({ courseId: '', version: '1.0', source: 'EXPERT_BASELINE' });

  // Edit Draft weights state
  const [showEdit, setShowEdit] = useState(false);
  const [editJson, setEditJson] = useState({
    interestWeights: '{}',
    aptitudeWeights: '{}',
    riasecWeights: '{}',
    studyWeights: '{}',
    situationalWeights: '{}',
  });

  // Review state (no hardcoded reviewer IDs - backend derives from JWT)
  const [reviewForm, setReviewForm] = useState({
    decision: 'APPROVED',
    evidenceMatrixReferences: '',
    relevanceJustifications: '',
  });

  // New version input
  const [newVersionInput, setNewVersionInput] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [allProfiles, allCourses] = await Promise.all([
        courseProfileAdminApi.getAllProfiles(),
        courseProfileAdminApi.getCourses(),
      ]);
      setProfiles(allProfiles);
      setCourses(allCourses);
      if (allCourses.length > 0 && !createForm.courseId) {
        setCreateForm(prev => ({ ...prev, courseId: String(allCourses[0].id) }));
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load CourseProfiles.');
    } finally {
      setLoading(false);
    }
  }, [createForm.courseId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const selectProfile = async (profile) => {
    setError('');
    setSuccessMsg('');
    setShowEdit(false);
    try {
      const [detail, history] = await Promise.all([
        courseProfileAdminApi.getProfile(profile.id),
        courseProfileAdminApi.getCourseHistory(profile.courseId),
      ]);
      setSelectedProfile(detail);
      setCourseHistory(history);
      setEditJson({
        interestWeights: JSON.stringify(detail.interestWeights || {}, null, 2),
        aptitudeWeights: JSON.stringify(detail.aptitudeWeights || {}, null, 2),
        riasecWeights: JSON.stringify(detail.riasecWeights || {}, null, 2),
        studyWeights: JSON.stringify(detail.studyWeights || {}, null, 2),
        situationalWeights: JSON.stringify(detail.situationalWeights || {}, null, 2),
      });
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load profile details.');
    }
  };

  const runAction = async (fn, message) => {
    setActionLoading(true);
    setError('');
    setSuccessMsg('');
    try {
      const updated = await fn();
      setSuccessMsg(message);
      await loadData();
      if (updated && updated.id) {
        await selectProfile(updated);
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Operation failed.');
    } finally {
      setActionLoading(false);
    }
  };

  const handleCreateDraft = async (e) => {
    e.preventDefault();
    await runAction(
      () => courseProfileAdminApi.createDraft({
        courseId: Number(createForm.courseId),
        version: createForm.version,
        source: createForm.source,
      }),
      'Draft CourseProfile created.'
    );
    setShowCreate(false);
  };

  const handleSaveDraft = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        interestWeights: JSON.parse(editJson.interestWeights),
        aptitudeWeights: JSON.parse(editJson.aptitudeWeights),
        riasecWeights: JSON.parse(editJson.riasecWeights),
        studyWeights: JSON.parse(editJson.studyWeights),
        situationalWeights: JSON.parse(editJson.situationalWeights),
      };
      await runAction(
        () => courseProfileAdminApi.updateDraft(selectedProfile.id, payload),
        'Draft weights updated.'
      );
      setShowEdit(false);
    } catch {
      setError('Invalid JSON format in one or more weight fields.');
    }
  };

  const handleReview = async (e) => {
    e.preventDefault();
    const refs = reviewForm.evidenceMatrixReferences
      .split(',')
      .map(s => s.trim())
      .filter(Boolean);
    await runAction(
      () => courseProfileAdminApi.reviewProfile(selectedProfile.id, {
        decision: reviewForm.decision,
        evidenceMatrixReferences: refs,
        relevanceJustifications: reviewForm.relevanceJustifications,
      }),
      `Review decision (${reviewForm.decision}) recorded.`
    );
  };

  const filteredProfiles = statusFilter === 'ALL'
    ? profiles
    : profiles.filter(p => p.status === statusFilter);

  if (loading) return <LoadingSpinner fullScreen />;

  return (
    <div className="space-y-6">
      <PageHeader
        title="Admin CourseProfile Management"
        subtitle="Govern course profiles through DRAFT, REVIEW, ACTIVE, and ARCHIVED lifecycle stages."
        actions={
          <div className="flex gap-2">
            <Button variant="secondary" onClick={loadData}>
              <RefreshCw className="h-4 w-4 mr-2" /> Refresh
            </Button>
            <Button onClick={() => setShowCreate(v => !v)}>
              <Plus className="h-4 w-4 mr-2" /> New Draft
            </Button>
          </div>
        }
      />

      {error && <ErrorMessage message={error} />}
      {successMsg && (
        <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-800">
          {successMsg}
        </div>
      )}

      {showCreate && (
        <Card className="p-5">
          <h3 className="text-base font-semibold text-slate-900 mb-3">Create New DRAFT Profile</h3>
          <form onSubmit={handleCreateDraft} className="grid grid-cols-1 md:grid-cols-4 gap-4 items-end">
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Course</label>
              <select
                value={createForm.courseId}
                onChange={e => setCreateForm({ ...createForm, courseId: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                required
              >
                {courses.map(c => (
                  <option key={c.id} value={c.id}>{c.name} ({c.category})</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Version</label>
              <input
                type="text"
                value={createForm.version}
                onChange={e => setCreateForm({ ...createForm, version: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="e.g. 2.0"
                required
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Source</label>
              <select
                value={createForm.source}
                onChange={e => setCreateForm({ ...createForm, source: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              >
                <option value="EXPERT_BASELINE">EXPERT_BASELINE</option>
                <option value="CURRICULUM_DERIVED">CURRICULUM_DERIVED</option>
                <option value="EMPIRICALLY_CALIBRATED">EMPIRICALLY_CALIBRATED</option>
              </select>
            </div>
            <Button type="submit" disabled={actionLoading}>Create Draft</Button>
          </form>
        </Card>
      )}

      <div className="flex flex-wrap gap-2">
        {['ALL', 'DRAFT', 'REVIEW', 'VALIDATED', 'ACTIVE', 'ARCHIVED'].map(st => (
          <button
            key={st}
            onClick={() => setStatusFilter(st)}
            className={`px-3 py-1.5 rounded-full text-xs font-medium border transition-colors ${
              statusFilter === st
                ? 'bg-blue-600 text-white border-blue-600'
                : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
            }`}
          >
            {st}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Card className="p-4 lg:col-span-1 space-y-3">
          <div className="flex items-center gap-2 text-sm font-semibold text-slate-800">
            <ShieldCheck className="h-4 w-4 text-blue-600" />
            Profiles ({filteredProfiles.length})
          </div>
          {filteredProfiles.length === 0 ? (
            <p className="text-sm text-slate-500 py-6 text-center">No CourseProfiles match this filter.</p>
          ) : (
            <div className="space-y-2 max-h-[600px] overflow-y-auto">
              {filteredProfiles.map(p => (
                <button
                  key={p.id}
                  onClick={() => selectProfile(p)}
                  className={`w-full text-left p-3 rounded-lg border transition-all ${
                    selectedProfile?.id === p.id
                      ? 'border-blue-500 bg-blue-50/50'
                      : 'border-slate-200 hover:border-slate-300 bg-white'
                  }`}
                >
                  <div className="flex justify-between items-start gap-2">
                    <div>
                      <div className="font-medium text-sm text-slate-900">{p.courseName}</div>
                      <div className="text-xs text-slate-500">ID #{p.id} · v{p.version} · {p.source}</div>
                    </div>
                    <span className={`px-2 py-0.5 text-[11px] font-semibold rounded border ${STATUS_BADGES[p.status] || ''}`}>
                      {p.status}
                    </span>
                  </div>
                </button>
              ))}
            </div>
          )}
        </Card>

        <Card className="p-5 lg:col-span-2">
          {!selectedProfile ? (
            <div className="py-16 text-center text-sm text-slate-500">
              Select a CourseProfile from the list to inspect weights, lifecycle actions, and version history.
            </div>
          ) : (
            <div className="space-y-5">
              <div className="flex flex-wrap justify-between items-start gap-3 border-b border-slate-200 pb-4">
                <div>
                  <h2 className="text-lg font-bold text-slate-900">
                    {selectedProfile.courseName} <span className="text-sm font-normal text-slate-500">v{selectedProfile.version}</span>
                  </h2>
                  <p className="text-xs text-slate-500">
                    Profile #{selectedProfile.id} · Course #{selectedProfile.courseId} · Source: {selectedProfile.source}
                  </p>
                </div>
                <span className={`px-2.5 py-1 text-xs font-semibold rounded border ${STATUS_BADGES[selectedProfile.status] || ''}`}>
                  {selectedProfile.status}
                </span>
              </div>

              {/* Lifecycle Action Bar */}
              <div className="flex flex-wrap gap-2">
                {selectedProfile.status === 'DRAFT' && (
                  <>
                    <Button variant="secondary" onClick={() => setShowEdit(v => !v)} disabled={actionLoading}>
                      <Edit3 className="h-4 w-4 mr-1.5" /> {showEdit ? 'Cancel Edit' : 'Edit Draft'}
                    </Button>
                    <Button onClick={() => runAction(() => courseProfileAdminApi.submitForReview(selectedProfile.id), 'Submitted for review.')} disabled={actionLoading}>
                      <Send className="h-4 w-4 mr-1.5" /> Submit for Review
                    </Button>
                  </>
                )}
                {selectedProfile.status === 'REVIEW' && selectedProfile.provenanceMetadata?.reviewDecision === 'REJECTED' && (
                  <Button variant="secondary" onClick={() => runAction(() => courseProfileAdminApi.unlockCorrection(selectedProfile.id), 'Unlocked to DRAFT for correction.')} disabled={actionLoading}>
                    <Unlock className="h-4 w-4 mr-1.5" /> Unlock Correction
                  </Button>
                )}
                {selectedProfile.status === 'REVIEW' && selectedProfile.provenanceMetadata?.reviewDecision === 'APPROVED' && (
                  <Button onClick={() => runAction(() => courseProfileAdminApi.activateProfile(selectedProfile.id), 'Profile activated.')} disabled={actionLoading}>
                    <CheckCircle2 className="h-4 w-4 mr-1.5" /> Activate Profile
                  </Button>
                )}
                {selectedProfile.status === 'ACTIVE' && (
                  <Button variant="secondary" onClick={() => runAction(() => courseProfileAdminApi.archiveProfile(selectedProfile.id), 'Profile archived.')} disabled={actionLoading}>
                    <Archive className="h-4 w-4 mr-1.5" /> Archive Profile
                  </Button>
                )}
                <div className="flex flex-wrap items-center gap-1.5 w-full sm:w-auto sm:ml-auto">
                  <input
                    type="text"
                    value={newVersionInput}
                    onChange={e => setNewVersionInput(e.target.value)}
                    placeholder="New version (e.g. 2.0)"
                    className="rounded-lg border border-slate-300 px-2.5 py-1.5 text-xs flex-1 sm:flex-none sm:w-36"
                  />
                  <Button
                    variant="secondary"
                    disabled={actionLoading || !newVersionInput.trim()}
                    onClick={() => runAction(() => courseProfileAdminApi.createNewVersion(selectedProfile.id, newVersionInput), `Created new DRAFT v${newVersionInput}.`)}
                  >
                    <CopyPlus className="h-4 w-4 mr-1" /> New Version
                  </Button>
                </div>
              </div>

              {showEdit && selectedProfile.status === 'DRAFT' && (
                <form onSubmit={handleSaveDraft} className="space-y-3 bg-slate-50 p-4 rounded-lg border border-slate-200">
                  <h4 className="text-sm font-semibold text-slate-800">Edit DRAFT Weights (JSON)</h4>
                  {['interestWeights', 'aptitudeWeights', 'riasecWeights', 'studyWeights', 'situationalWeights'].map(field => (
                    <div key={field}>
                      <label className="block text-xs font-medium text-slate-600 mb-1">{field}</label>
                      <textarea
                        rows={3}
                        value={editJson[field]}
                        onChange={e => setEditJson({ ...editJson, [field]: e.target.value })}
                        className="w-full font-mono text-xs rounded border border-slate-300 p-2"
                      />
                    </div>
                  ))}
                  <Button type="submit" disabled={actionLoading}>Save Draft Weights</Button>
                </form>
              )}

              {selectedProfile.status === 'REVIEW' && (
                <form onSubmit={handleReview} className="space-y-3 bg-amber-50/50 p-4 rounded-lg border border-amber-200">
                  <h4 className="text-sm font-semibold text-slate-800">Record Expert Review</h4>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-xs font-medium text-slate-600 mb-1">Decision</label>
                      <select
                        value={reviewForm.decision}
                        onChange={e => setReviewForm({ ...reviewForm, decision: e.target.value })}
                        className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
                      >
                        <option value="APPROVED">APPROVED</option>
                        <option value="REJECTED">REJECTED</option>
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-medium text-slate-600 mb-1">Evidence References (comma-separated)</label>
                      <input
                        type="text"
                        value={reviewForm.evidenceMatrixReferences}
                        onChange={e => setReviewForm({ ...reviewForm, evidenceMatrixReferences: e.target.value })}
                        className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
                        placeholder="e.g. SME-MATRIX-01, KARE-CSE-2021"
                        required
                      />
                    </div>
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-slate-600 mb-1">Relevance Justifications</label>
                    <textarea
                      rows={2}
                      value={reviewForm.relevanceJustifications}
                      onChange={e => setReviewForm({ ...reviewForm, relevanceJustifications: e.target.value })}
                      className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
                      placeholder="Enter reviewer rationale..."
                      required
                    />
                  </div>
                  <Button type="submit" disabled={actionLoading}>
                    {reviewForm.decision === 'APPROVED' ? <CheckCircle2 className="h-4 w-4 mr-1.5" /> : <XCircle className="h-4 w-4 mr-1.5" />}
                    Submit Review Decision
                  </Button>
                </form>
              )}

              {/* Provenance & Weights Summary */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
                <div className="p-3 rounded-lg bg-slate-50 border border-slate-200">
                  <div className="font-semibold text-slate-700 mb-1">Provenance</div>
                  <div>Decision: {selectedProfile.provenanceMetadata?.reviewDecision || 'PENDING'}</div>
                  <div>Reviewer: {selectedProfile.provenanceMetadata?.secondaryReviewerId || '—'}</div>
                  <div>Activator: {selectedProfile.provenanceMetadata?.primaryReviewerId || '—'}</div>
                  <div className="mt-1 text-slate-600">{selectedProfile.provenanceMetadata?.relevanceJustifications || 'No rationale'}</div>
                </div>
                <div className="p-3 rounded-lg bg-slate-50 border border-slate-200">
                  <div className="font-semibold text-slate-700 mb-1">RIASEC & Aptitude Weights</div>
                  <div>RIASEC: {JSON.stringify(selectedProfile.riasecWeights || {})}</div>
                  <div className="mt-1">Aptitude: {JSON.stringify(selectedProfile.aptitudeWeights || {})}</div>
                </div>
              </div>

              {/* Historical Versions */}
              <div>
                <div className="flex items-center gap-1.5 text-sm font-semibold text-slate-800 mb-2">
                  <History className="h-4 w-4 text-slate-500" />
                  Course Version History ({courseHistory.length})
                </div>
                <div className="space-y-1.5">
                  {courseHistory.map(h => (
                    <div key={h.id} className="flex justify-between items-center text-xs p-2 rounded border border-slate-200 bg-white">
                      <span>Profile #{h.id} · v{h.version} · {h.source}</span>
                      <span className={`px-2 py-0.5 font-semibold rounded border ${STATUS_BADGES[h.status] || ''}`}>{h.status}</span>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}
        </Card>
      </div>
    </div>
  );
};
