import { useState } from 'react';
import { Bot, Sparkles, FileText, AlertCircle, Loader2 } from 'lucide-react';
import api from '../services/api';

const AiPanel = ({ issueId, initialDescription, isFallback }) => {
  const [loadingRecs, setLoadingRecs] = useState(false);
  const [loadingReport, setLoadingReport] = useState(false);
  const [recommendations, setRecommendations] = useState(null);
  const [report, setReport] = useState(null);

  const fetchRecommendations = async () => {
    setLoadingRecs(true);
    try {
      const { data } = await api.post(`/issues/${issueId}/recommend`);
      setRecommendations(data.recommendations);
    } finally {
      setLoadingRecs(false);
    }
  };

  const fetchReport = async () => {
    setLoadingReport(true);
    try {
      const { data } = await api.post(`/issues/${issueId}/report`);
      setReport(data);
    } finally {
      setLoadingReport(false);
    }
  };

  return (
    <div className="card h-full flex flex-col">
      <div className="p-4 border-b border-surface-border flex items-center bg-surface-card/50">
        <Bot className="w-5 h-5 text-accent-glow mr-2" />
        <h3 className="text-lg font-medium text-white">AI Assistant</h3>
      </div>

      <div className="p-4 flex-1 overflow-y-auto space-y-6">
        {/* Description Section */}
        <div>
          <h4 className="text-sm font-medium text-gray-400 mb-2 uppercase tracking-wider">AI Description</h4>
          {isFallback && (
            <div className="flex items-start mb-2 p-2 bg-yellow-500/10 border border-yellow-500/20 rounded-md text-yellow-400/90 text-sm">
              <AlertCircle className="w-4 h-4 mr-2 mt-0.5 flex-shrink-0" />
              <p>AI service was unavailable when this issue was created. Showing fallback.</p>
            </div>
          )}
          <div className="p-4 bg-surface rounded-lg border border-surface-border text-sm text-gray-300 leading-relaxed">
            {initialDescription || "No AI description generated yet."}
          </div>
        </div>

        {/* Recommendations Section */}
        <div>
          <div className="flex items-center justify-between mb-2">
            <h4 className="text-sm font-medium text-gray-400 uppercase tracking-wider">AI Recommendations</h4>
            {!recommendations && (
              <button 
                onClick={fetchRecommendations} 
                disabled={loadingRecs}
                className="text-xs flex items-center text-accent hover:text-accent-glow transition-colors"
              >
                {loadingRecs ? <Loader2 className="w-3 h-3 mr-1 animate-spin" /> : <Sparkles className="w-3 h-3 mr-1" />}
                Generate
              </button>
            )}
          </div>
          
          {recommendations && (
            <div className="space-y-3">
              {recommendations.map((rec, i) => (
                <div key={i} className="p-3 bg-surface rounded-lg border border-surface-border">
                  <div className="flex justify-between items-start mb-1">
                    <span className="text-xs font-semibold text-accent">{rec.action_type}</span>
                    <span className={`text-[10px] uppercase px-1.5 py-0.5 rounded font-bold ${
                      rec.priority === 'High' ? 'bg-red-500/20 text-red-400' :
                      rec.priority === 'Medium' ? 'bg-yellow-500/20 text-yellow-400' :
                      'bg-green-500/20 text-green-400'
                    }`}>
                      {rec.priority}
                    </span>
                  </div>
                  <p className="text-sm text-gray-300">{rec.description}</p>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Report Section */}
        <div>
          <div className="flex items-center justify-between mb-2">
            <h4 className="text-sm font-medium text-gray-400 uppercase tracking-wider">AI Audit Report</h4>
            {!report && (
              <button 
                onClick={fetchReport} 
                disabled={loadingReport}
                className="text-xs flex items-center text-accent hover:text-accent-glow transition-colors"
              >
                {loadingReport ? <Loader2 className="w-3 h-3 mr-1 animate-spin" /> : <FileText className="w-3 h-3 mr-1" />}
                Generate Report
              </button>
            )}
          </div>

          {report && (
            <div className="p-4 bg-surface rounded-lg border border-surface-border space-y-4">
              {report.is_fallback && (
                <div className="flex items-start p-2 bg-yellow-500/10 border border-yellow-500/20 rounded-md text-yellow-400/90 text-sm">
                  <AlertCircle className="w-4 h-4 mr-2 mt-0.5 flex-shrink-0" />
                  <p>AI generated report fallback due to service unavailability.</p>
                </div>
              )}
              <div>
                <h5 className="text-white font-medium mb-1">{report.title}</h5>
                <span className={`text-[10px] uppercase px-1.5 py-0.5 rounded font-bold ${
                  report.risk_rating === 'Critical' ? 'bg-red-600/20 text-red-500' :
                  report.risk_rating === 'High' ? 'bg-orange-500/20 text-orange-400' :
                  report.risk_rating === 'Medium' ? 'bg-yellow-500/20 text-yellow-400' :
                  'bg-green-500/20 text-green-400'
                }`}>
                  Risk: {report.risk_rating}
                </span>
              </div>
              <div>
                <h6 className="text-xs font-semibold text-gray-400 mb-1">Executive Summary</h6>
                <p className="text-sm text-gray-300">{report.executive_summary}</p>
              </div>
              <div>
                <h6 className="text-xs font-semibold text-gray-400 mb-1">Key Findings</h6>
                <ul className="list-disc pl-4 text-sm text-gray-300 space-y-1">
                  {report.key_findings.map((f, i) => <li key={i}>{f}</li>)}
                </ul>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default AiPanel;
