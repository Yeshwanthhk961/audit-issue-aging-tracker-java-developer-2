import { Search, Filter } from 'lucide-react';

const SearchFilter = ({ filters, onFilterChange }) => {
  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    onFilterChange({ ...filters, [name]: value });
  };

  return (
    <div className="card p-4 mb-6 flex flex-col md:flex-row gap-4 items-center justify-between">
      <div className="relative w-full md:w-1/3">
        <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
          <Search className="h-5 w-5 text-gray-500" />
        </div>
        <input
          type="text"
          name="q"
          value={filters.q || ''}
          onChange={handleFilterChange}
          placeholder="Search issues..."
          className="input-field pl-10"
        />
      </div>
      
      <div className="flex flex-col md:flex-row gap-4 w-full md:w-auto">
        <div className="flex items-center space-x-2">
          <Filter className="w-5 h-5 text-gray-500" />
          <select 
            name="status" 
            value={filters.status || ''} 
            onChange={handleFilterChange}
            className="input-field"
          >
            <option value="">All Statuses</option>
            <option value="Open">Open</option>
            <option value="In Progress">In Progress</option>
            <option value="Resolved">Resolved</option>
            <option value="Closed">Closed</option>
          </select>
        </div>
        
        <select 
          name="severity" 
          value={filters.severity || ''} 
          onChange={handleFilterChange}
          className="input-field"
        >
          <option value="">All Severities</option>
          <option value="Critical">Critical</option>
          <option value="High">High</option>
          <option value="Medium">Medium</option>
          <option value="Low">Low</option>
        </select>
        
        <select 
          name="department" 
          value={filters.department || ''} 
          onChange={handleFilterChange}
          className="input-field"
        >
          <option value="">All Departments</option>
          <option value="Finance">Finance</option>
          <option value="IT">IT</option>
          <option value="HR">HR</option>
          <option value="Operations">Operations</option>
          <option value="Compliance">Compliance</option>
          <option value="Legal">Legal</option>
        </select>
      </div>
    </div>
  );
};

export default SearchFilter;
