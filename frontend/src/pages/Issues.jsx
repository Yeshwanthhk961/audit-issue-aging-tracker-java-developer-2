import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Plus, Download } from 'lucide-react';
import api from '../services/api';
import IssueTable from '../components/IssueTable';
import SearchFilter from '../components/SearchFilter';

const Issues = () => {
  const [issues, setIssues] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [filters, setFilters] = useState({});
  const [loading, setLoading] = useState(true);

  const fetchIssues = async () => {
    setLoading(true);
    try {
      const endpoint = filters.q ? '/issues/search' : '/issues';
      const { data } = await api.get(endpoint, {
        params: { ...filters, page, size: 10 }
      });
      setIssues(data.content);
      setTotalPages(data.totalPages);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchIssues();
  }, [page, filters]);

  const handleExport = async () => {
    try {
      const response = await api.get('/issues/export', { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'audit_issues.csv');
      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (error) {
      console.error('Export failed:', error);
    }
  };

  return (
    <div>
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Audit Issues</h1>
          <p className="text-gray-400 text-sm mt-1">Manage and track all audit findings.</p>
        </div>
        <div className="flex gap-3 w-full sm:w-auto">
          <button onClick={handleExport} className="btn-secondary flex-1 sm:flex-none flex items-center justify-center">
            <Download className="w-4 h-4 mr-2" /> Export CSV
          </button>
          <Link to="/issues/new" className="btn-primary flex-1 sm:flex-none flex items-center justify-center">
            <Plus className="w-4 h-4 mr-2" /> New Issue
          </Link>
        </div>
      </div>

      <SearchFilter filters={filters} onFilterChange={(f) => { setFilters(f); setPage(0); }} />

      {loading ? (
        <div className="text-center py-10 text-gray-400">Loading issues...</div>
      ) : (
        <>
          <IssueTable issues={issues} />
          
          {totalPages > 1 && (
            <div className="flex justify-between items-center mt-6">
              <button 
                onClick={() => setPage(p => Math.max(0, p - 1))}
                disabled={page === 0}
                className="btn-secondary disabled:opacity-50"
              >
                Previous
              </button>
              <span className="text-sm text-gray-400">
                Page {page + 1} of {totalPages}
              </span>
              <button 
                onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
                disabled={page === totalPages - 1}
                className="btn-secondary disabled:opacity-50"
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default Issues;
