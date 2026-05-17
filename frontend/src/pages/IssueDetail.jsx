import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { format } from 'date-fns';
import { Edit2, Trash2, ArrowLeft } from 'lucide-react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import StatusBadge from '../components/StatusBadge';
import AiPanel from '../components/AiPanel';
import toast from 'react-hot-toast';

const IssueDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [issue, setIssue] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [editForm, setEditForm] = useState({});

  useEffect(() => {
    const fetchIssue = async () => {
      try {
        const { data } = await api.get(`/issues/${id}`);
        setIssue(data);
        setEditForm({
          status: data.status,
          severity: data.severity,
          assignedTo: data.assignedTo || '',
          dueDate: data.dueDate || ''
        });
      } finally {
        setLoading(false);
      }
    };
    fetchIssue();
  }, [id]);

  const handleUpdate = async () => {
    try {
      const { data } = await api.put(`/issues/${id}`, editForm);
      setIssue(data);
      setIsEditing(false);
      toast.success('Issue updated');
    } catch (err) {
      // handled by interceptor
    }
  };

  const handleDelete = async () => {
    if (window.confirm('Are you sure you want to delete this issue?')) {
      try {
        await api.delete(`/issues/${id}`);
        toast.success('Issue deleted');
        navigate('/issues');
      } catch (err) {
        // handled by interceptor
      }
    }
  };

  if (loading) return <div className="text-center py-10 text-gray-400">Loading...</div>;
  if (!issue) return <div className="text-center py-10 text-gray-400">Issue not found.</div>;

  return (
    <div className="space-y-6 max-h-screen pb-20">
      <div className="flex items-center justify-between">
        <button onClick={() => navigate('/issues')} className="flex items-center text-gray-400 hover:text-white transition-colors">
          <ArrowLeft className="w-4 h-4 mr-2" /> Back to Issues
        </button>
        <div className="flex gap-2">
          {user?.role === 'ROLE_ADMIN' && (
            <button onClick={handleDelete} className="p-2 text-gray-400 hover:text-red-400 transition-colors bg-surface-card border border-surface-border rounded-md">
              <Trash2 className="w-4 h-4" />
            </button>
          )}
          <button onClick={() => setIsEditing(!isEditing)} className="btn-secondary flex items-center">
            <Edit2 className="w-4 h-4 mr-2" /> {isEditing ? 'Cancel Edit' : 'Edit Issue'}
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Details (Left 2 cols) */}
        <div className="lg:col-span-2 space-y-6">
          <div className="card p-6">
            <div className="flex items-start justify-between mb-4">
              <div>
                <h1 className="text-2xl font-bold text-white mb-2">{issue.title}</h1>
                <div className="flex flex-wrap gap-2 text-sm text-gray-400">
                  <span>ID: #{issue.id}</span>
                  <span>•</span>
                  <span>Created: {format(new Date(issue.createdAt), 'MMM d, yyyy')}</span>
                </div>
              </div>
            </div>

            <div className="prose prose-invert max-w-none mt-6">
              <h3 className="text-sm font-semibold text-gray-400 uppercase tracking-wider mb-2">Description</h3>
              <p className="text-gray-300 whitespace-pre-wrap">{issue.description}</p>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 gap-6 mt-8 pt-6 border-t border-surface-border">
              <div>
                <h4 className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Department</h4>
                <p className="text-white">{issue.department}</p>
              </div>
              <div>
                <h4 className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Category</h4>
                <p className="text-white">{issue.category || 'N/A'}</p>
              </div>
              <div>
                <h4 className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Raised Date</h4>
                <p className="text-white">{issue.raisedDate ? format(new Date(issue.raisedDate), 'MMM d, yyyy') : 'N/A'}</p>
              </div>
              <div>
                <h4 className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Aging</h4>
                <p className={`font-semibold ${issue.agingDays > 30 ? 'text-red-400' : 'text-white'}`}>{issue.agingDays} Days</p>
              </div>
            </div>
          </div>

          {isEditing && (
            <div className="card p-6 bg-surface border-accent">
              <h3 className="text-lg font-medium text-white mb-4">Quick Edit</h3>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
                <div>
                  <label className="block text-sm text-gray-400 mb-1">Status</label>
                  <select className="input-field" value={editForm.status} onChange={e => setEditForm({...editForm, status: e.target.value})}>
                    <option value="Open">Open</option>
                    <option value="In Progress">In Progress</option>
                    <option value="Resolved">Resolved</option>
                    <option value="Closed">Closed</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm text-gray-400 mb-1">Severity</label>
                  <select className="input-field" value={editForm.severity} onChange={e => setEditForm({...editForm, severity: e.target.value})}>
                    <option value="Critical">Critical</option>
                    <option value="High">High</option>
                    <option value="Medium">Medium</option>
                    <option value="Low">Low</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm text-gray-400 mb-1">Assigned To</label>
                  <input type="email" className="input-field" value={editForm.assignedTo} onChange={e => setEditForm({...editForm, assignedTo: e.target.value})} placeholder="email@example.com" />
                </div>
                <div>
                  <label className="block text-sm text-gray-400 mb-1">Due Date</label>
                  <input type="date" className="input-field" value={editForm.dueDate} onChange={e => setEditForm({...editForm, dueDate: e.target.value})} />
                </div>
              </div>
              <button onClick={handleUpdate} className="btn-primary w-full md:w-auto">Save Changes</button>
            </div>
          )}
        </div>

        {/* AI Sidebar (Right col) */}
        <div className="lg:col-span-1 h-full min-h-[600px]">
          <AiPanel 
            issueId={issue.id} 
            initialDescription={issue.aiDescription} 
            isFallback={issue.isFallback}
          />
        </div>
      </div>
    </div>
  );
};

export default IssueDetail;
