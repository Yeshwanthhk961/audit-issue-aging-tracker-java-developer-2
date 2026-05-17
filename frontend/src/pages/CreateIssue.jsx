import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Loader2, ArrowLeft } from 'lucide-react';
import api from '../services/api';
import toast from 'react-hot-toast';

const CreateIssue = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    department: 'Finance',
    category: '',
    severity: 'Medium',
    assignedTo: '',
    dueDate: ''
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const { data } = await api.post('/issues', formData);
      toast.success('Issue created successfully');
      navigate(`/issues/${data.id}`);
    } catch (err) {
      // Handled by interceptor
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <button onClick={() => navigate('/issues')} className="flex items-center text-gray-400 hover:text-white transition-colors">
        <ArrowLeft className="w-4 h-4 mr-2" /> Back to Issues
      </button>

      <div className="card p-6 md:p-8">
        <div className="mb-8">
          <h1 className="text-2xl font-bold text-white">Log New Audit Issue</h1>
          <p className="text-gray-400 text-sm mt-1">Fill out the details below. Our AI will automatically generate a summary description upon saving.</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-300 mb-1">Issue Title *</label>
            <input
              type="text"
              name="title"
              required
              value={formData.title}
              onChange={handleChange}
              placeholder="Brief summary of the finding"
              className="input-field"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-300 mb-1">Detailed Description *</label>
            <textarea
              name="description"
              required
              rows={4}
              value={formData.description}
              onChange={handleChange}
              placeholder="Provide full context, observed impact, and root cause if known..."
              className="input-field resize-y"
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-300 mb-1">Department *</label>
              <select name="department" required value={formData.department} onChange={handleChange} className="input-field">
                <option value="Finance">Finance</option>
                <option value="IT">IT</option>
                <option value="HR">HR</option>
                <option value="Operations">Operations</option>
                <option value="Compliance">Compliance</option>
                <option value="Legal">Legal</option>
              </select>
            </div>
            
            <div>
              <label className="block text-sm font-medium text-gray-300 mb-1">Category</label>
              <select name="category" value={formData.category} onChange={handleChange} className="input-field">
                <option value="">Select Category...</option>
                <option value="Access Control">Access Control</option>
                <option value="Data Integrity">Data Integrity</option>
                <option value="Process Gap">Process Gap</option>
                <option value="Regulatory">Regulatory</option>
                <option value="Financial Risk">Financial Risk</option>
                <option value="IT Security">IT Security</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-300 mb-1">Severity *</label>
              <select name="severity" required value={formData.severity} onChange={handleChange} className="input-field">
                <option value="Critical">Critical</option>
                <option value="High">High</option>
                <option value="Medium">Medium</option>
                <option value="Low">Low</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-300 mb-1">Due Date</label>
              <input
                type="date"
                name="dueDate"
                value={formData.dueDate}
                onChange={handleChange}
                className="input-field"
              />
            </div>
            
            <div className="md:col-span-2">
              <label className="block text-sm font-medium text-gray-300 mb-1">Assign To (Email)</label>
              <input
                type="email"
                name="assignedTo"
                value={formData.assignedTo}
                onChange={handleChange}
                placeholder="auditor@example.com"
                className="input-field"
              />
            </div>
          </div>

          <div className="pt-4 border-t border-surface-border flex justify-end space-x-3">
            <button type="button" onClick={() => navigate('/issues')} className="btn-secondary">
              Cancel
            </button>
            <button type="submit" disabled={loading} className="btn-primary flex items-center">
              {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : null}
              {loading ? 'Creating...' : 'Log Issue'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateIssue;
