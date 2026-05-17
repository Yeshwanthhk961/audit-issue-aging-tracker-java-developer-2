import { useState, useEffect } from 'react';
import { AlertTriangle, Clock, CheckCircle2, ListTodo } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from 'recharts';
import api from '../services/api';
import KPICard from '../components/KPICard';

const Dashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const { data } = await api.get('/stats');
        setStats(data);
      } finally {
        setLoading(false);
      }
    };
    fetchStats();
  }, []);

  if (loading) return <div className="text-center py-10 text-gray-400">Loading dashboard...</div>;
  if (!stats) return <div className="text-center py-10 text-red-400">Failed to load dashboard statistics. Please try logging out and logging back in.</div>;

  const chartData = [
    { name: 'Critical', value: stats.critical, color: '#ef4444' }, // red-500
    { name: 'High', value: stats.high, color: '#f97316' },     // orange-500
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white mb-2">Dashboard Overview</h1>
        <p className="text-gray-400 text-sm">Real-time metrics and issue status.</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <KPICard title="Total Issues" value={stats.total} icon={ListTodo} colorClass="text-blue-400 bg-blue-500/10" />
        <KPICard title="Open & In Progress" value={stats.open + stats.inProgress} icon={AlertTriangle} colorClass="text-yellow-400 bg-yellow-500/10" />
        <KPICard title="Overdue Issues" value={stats.overdue} icon={Clock} colorClass="text-red-400 bg-red-500/10" />
        <KPICard title="Avg Resolution (Days)" value={stats.avgResolutionDays} icon={CheckCircle2} colorClass="text-green-400 bg-green-500/10" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-8">
        <div className="card p-6">
          <h3 className="text-lg font-medium text-white mb-6">High Priority Exposure</h3>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData} margin={{ top: 20, right: 30, left: 0, bottom: 5 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#334155" vertical={false} />
                <XAxis dataKey="name" stroke="#94a3b8" />
                <YAxis stroke="#94a3b8" allowDecimals={false} />
                <Tooltip 
                  cursor={{fill: '#1e293b'}}
                  contentStyle={{ backgroundColor: '#0f172a', border: '1px solid #334155', borderRadius: '8px' }} 
                />
                <Bar dataKey="value" radius={[4, 4, 0, 0]}>
                  {chartData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
        
        <div className="card p-6">
           <h3 className="text-lg font-medium text-white mb-4">Quick Stats</h3>
           <div className="space-y-4">
             <div className="flex justify-between items-center p-3 rounded-lg bg-surface border border-surface-border">
               <span className="text-gray-400">Open Issues</span>
               <span className="text-xl font-bold text-white">{stats.open}</span>
             </div>
             <div className="flex justify-between items-center p-3 rounded-lg bg-surface border border-surface-border">
               <span className="text-gray-400">Resolved Issues</span>
               <span className="text-xl font-bold text-white">{stats.resolved}</span>
             </div>
             <div className="flex justify-between items-center p-3 rounded-lg bg-surface border border-surface-border">
               <span className="text-gray-400">Closed Issues</span>
               <span className="text-xl font-bold text-white">{stats.closed}</span>
             </div>
           </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
