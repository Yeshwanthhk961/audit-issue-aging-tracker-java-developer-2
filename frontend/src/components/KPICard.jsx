const KPICard = ({ title, value, icon: Icon, colorClass = "text-accent-glow" }) => {
  return (
    <div className="card p-6 flex items-center space-x-4">
      <div className={`p-3 rounded-lg bg-surface-border ${colorClass}`}>
        <Icon className="w-6 h-6" />
      </div>
      <div>
        <p className="text-sm font-medium text-gray-400">{title}</p>
        <p className="text-2xl font-semibold text-white">{value}</p>
      </div>
    </div>
  );
};

export default KPICard;
