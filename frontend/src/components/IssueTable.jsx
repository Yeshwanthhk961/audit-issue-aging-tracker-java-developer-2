import { format } from 'date-fns';
import { useNavigate } from 'react-router-dom';
import StatusBadge from './StatusBadge';

const IssueTable = ({ issues }) => {
  const navigate = useNavigate();

  return (
    <div className="overflow-x-auto rounded-lg border border-surface-border">
      <table className="min-w-full divide-y divide-surface-border">
        <thead className="bg-surface-card">
          <tr>
            <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">ID</th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">Title</th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">Department</th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">Severity</th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">Status</th>
            <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-400 uppercase tracking-wider">Aging (Days)</th>
          </tr>
        </thead>
        <tbody className="bg-surface divide-y divide-surface-border hover:divide-surface-border/50">
          {issues.map((issue) => (
            <tr 
              key={issue.id} 
              onClick={() => navigate(`/issues/${issue.id}`)}
              className="cursor-pointer hover:bg-surface-card transition-colors"
            >
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-400">#{issue.id}</td>
              <td className="px-6 py-4 text-sm font-medium text-gray-200 truncate max-w-xs">{issue.title}</td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-400">{issue.department}</td>
              <td className="px-6 py-4 whitespace-nowrap">
                <StatusBadge status={issue.severity} />
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <StatusBadge status={issue.status} />
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <span className={`text-sm font-semibold ${issue.agingDays > 30 ? 'text-red-400' : 'text-green-400'}`}>
                  {issue.agingDays}
                </span>
              </td>
            </tr>
          ))}
          {issues.length === 0 && (
            <tr>
              <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                No issues found.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
};

export default IssueTable;
