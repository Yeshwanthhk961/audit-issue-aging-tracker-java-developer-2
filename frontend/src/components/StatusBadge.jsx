const StatusBadge = ({ status }) => {
  let bgColor = 'bg-gray-500/20';
  let textColor = 'text-gray-400';
  let borderColor = 'border-gray-500/30';

  switch (status?.toLowerCase()) {
    case 'open':
      bgColor = 'bg-red-500/20';
      textColor = 'text-red-400';
      borderColor = 'border-red-500/30';
      break;
    case 'in progress':
      bgColor = 'bg-blue-500/20';
      textColor = 'text-blue-400';
      borderColor = 'border-blue-500/30';
      break;
    case 'resolved':
      bgColor = 'bg-yellow-500/20';
      textColor = 'text-yellow-400';
      borderColor = 'border-yellow-500/30';
      break;
    case 'closed':
      bgColor = 'bg-green-500/20';
      textColor = 'text-green-400';
      borderColor = 'border-green-500/30';
      break;
    case 'critical':
      bgColor = 'bg-red-600/20';
      textColor = 'text-red-500';
      borderColor = 'border-red-600/30';
      break;
    case 'high':
      bgColor = 'bg-orange-500/20';
      textColor = 'text-orange-400';
      borderColor = 'border-orange-500/30';
      break;
    case 'medium':
      bgColor = 'bg-yellow-500/20';
      textColor = 'text-yellow-400';
      borderColor = 'border-yellow-500/30';
      break;
    case 'low':
      bgColor = 'bg-green-500/20';
      textColor = 'text-green-400';
      borderColor = 'border-green-500/30';
      break;
  }

  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${bgColor} ${textColor} ${borderColor}`}>
      {status}
    </span>
  );
};

export default StatusBadge;
